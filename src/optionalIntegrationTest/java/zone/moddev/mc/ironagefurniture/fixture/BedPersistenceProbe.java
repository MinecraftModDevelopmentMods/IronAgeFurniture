package zone.moddev.mc.ironagefurniture.fixture;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.List;

import org.apache.logging.log4j.LogManager;

import zone.moddev.mc.skysfurniturecore.api.bedding.BedDefinition;
import zone.moddev.mc.skysfurniturecore.api.bedding.MultipartBedBlock;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColour;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColourHelper;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraft.world.WorldServer;

/** Seeds with the previous runtime and verifies the saved cells with the candidate, in disposable worlds only. */
final class BedPersistenceProbe {

	private BedPersistenceProbe() { }

	static boolean run(MinecraftServer server) {
		String mode = System.getProperty("iaf.probe.bedPersistence");
		if (mode == null) {
			return false;
		}

		try {
			WorldServer world = server.worldServerForDimension(0);
			if (mode.equals("seed")) {
				seed(world);
			} else if (mode.equals("reload")) {
				reload(world);
			} else {
				throw new IllegalArgumentException("Unknown bed persistence mode: " + mode);
			}
		} catch (Exception failure) {
			throw new IllegalStateException("Bed persistence verification failed", failure);
		} finally {
			server.initiateShutdown();
		}
		return true;
	}

	private static void seed(WorldServer world) throws Exception {
		String[] forms = {"bed_wood_foot_oak", "bed_wood_foot_left_oak", "bed_canopy_foot_lower_oak", "bed_canopy_foot_left_lower_oak"};
		FakePlayer player = FakePlayerFactory.getMinecraft(world);
		NBTTagList cells = new NBTTagList();
		NBTTagList beds = new NBTTagList();

		for (int form = 0; form < forms.length; form++) {
			MultipartBedBlock bed = (MultipartBedBlock)Block.getBlockFromName("ironagefurniture:" + forms[form]);
			for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
				for (int colour = 0; colour < 2; colour++) {
					BlockPos origin = new BlockPos(650 + form * 40 + facing.getHorizontalIndex() * 8, 100, 400 + colour * 12);
					BedDefinition layout = bed.getBedDefinition();
					for (BedDefinition.Cell cell : layout.getCells()) {
						if (cell.needsSupport()) {
							world.setBlockState(origin.add(cell.getOffset(facing)).down(), Blocks.STONE.getDefaultState(), 2);
						}
					}

					ItemStack item = colour == 0 ? new ItemStack(bed) : UpholsteryColourHelper.createStack(bed, 1, UpholsteryColour.PURPLE);
					IBlockState root = layout.getRoot().getState(facing);
					world.setBlockState(origin, root, 3);
					bed.onBlockPlacedBy(world, origin, root, player, item);
					NBTTagCompound savedBed = new NBTTagCompound();
					savedBed.setLong("Origin", origin.toLong());
					NBTTagList positions = new NBTTagList();

					for (BedDefinition.Cell cell : layout.getCells()) {
						BlockPos pos = origin.add(cell.getOffset(facing));
						IBlockState state = world.getBlockState(pos);
						require(state.equals(cell.getState(facing)), "Old runtime did not place a complete bed");
						MultipartBedBlock owner = (MultipartBedBlock)state.getBlock();
						NBTTagCompound saved = new NBTTagCompound();
						saved.setLong("Position", pos.toLong());
						saved.setString("Block", state.getBlock().getRegistryName().toString());
						saved.setInteger("Metadata", state.getBlock().getMetaFromState(state));
						saved.setTag("Tile", world.getTileEntity(pos).writeToNBT(new NBTTagCompound()));
						saved.setTag("Drop", owner.getDrops(world, pos, state, 0).get(0).writeToNBT(new NBTTagCompound()));
						saved.setLong("Sleep", owner.getSleepPosition(pos, state).toLong());
						AxisAlignedBB bounds = owner.getBoundingBox(state, world, pos);
						saved.setDouble("MinX", bounds.minX);
						saved.setDouble("MinY", bounds.minY);
						saved.setDouble("MinZ", bounds.minZ);
						saved.setDouble("MaxX", bounds.maxX);
						saved.setDouble("MaxY", bounds.maxY);
						saved.setDouble("MaxZ", bounds.maxZ);
						cells.appendTag(saved);
						NBTTagCompound position = new NBTTagCompound();
						position.setLong("Position", pos.toLong());
						positions.appendTag(position);
					}

					savedBed.setTag("Cells", positions);
					beds.appendTag(savedBed);
				}
			}
		}

		NBTTagCompound receipt = new NBTTagCompound();
		receipt.setTag("Cells", cells);
		receipt.setTag("Beds", beds);
		try (FileOutputStream stream = new FileOutputStream(System.getProperty("iaf.probe.bedManifest"))) {
			CompressedStreamTools.writeCompressed(receipt, stream);
		}
		LogManager.getLogger().info("IAF BED SAVE SEED PASSED: {} beds, {} cells", beds.tagCount(), cells.tagCount());
	}

	private static void reload(WorldServer world) throws Exception {
		NBTTagCompound receipt;
		try (FileInputStream stream = new FileInputStream(System.getProperty("iaf.probe.bedManifest"))) {
			receipt = CompressedStreamTools.readCompressed(stream);
		}
		NBTTagList cells = receipt.getTagList("Cells", 10);
		require(cells.tagCount() == 144, "Bed fixture cell count changed");
		for (int index = 0; index < cells.tagCount(); index++) {
			NBTTagCompound saved = cells.getCompoundTagAt(index);
			BlockPos pos = BlockPos.fromLong(saved.getLong("Position"));
			IBlockState state = world.getBlockState(pos);
			require(state.getBlock() instanceof MultipartBedBlock && state.getBlock().getRegistryName().toString().equals(saved.getString("Block"))
				&& state.getBlock().getMetaFromState(state) == saved.getInteger("Metadata"), "Saved bed identity or facing changed at " + pos);
			MultipartBedBlock owner = (MultipartBedBlock)state.getBlock();
			TileEntity tile = world.getTileEntity(pos);
			require(tile != null && saved.getCompoundTag("Tile").equals(tile.writeToNBT(new NBTTagCompound())), "Saved bed tile/colour NBT changed at " + pos);
			List<ItemStack> drops = owner.getDrops(world, pos, state, 0);
			require(drops.size() == 1 && ItemStack.areItemStacksEqual(drops.get(0), ItemStack.loadItemStackFromNBT(saved.getCompoundTag("Drop"))),
				"Saved bed drop changed at " + pos);
			require(owner.getSleepPosition(pos, state).toLong() == saved.getLong("Sleep"), "Saved sleeping target changed");
			AxisAlignedBB expected = new AxisAlignedBB(saved.getDouble("MinX"), saved.getDouble("MinY"), saved.getDouble("MinZ"),
				saved.getDouble("MaxX"), saved.getDouble("MaxY"), saved.getDouble("MaxZ"));
			require(expected.equals(owner.getBoundingBox(state, world, pos)), "Saved bed collision changed at " + pos);
		}

		FakePlayer player = FakePlayerFactory.getMinecraft(world);
		NBTTagList beds = receipt.getTagList("Beds", 10);
		for (int index = 0; index < beds.tagCount(); index++) {
			NBTTagList positions = beds.getCompoundTagAt(index).getTagList("Cells", 10);
			BlockPos pos = BlockPos.fromLong(positions.getCompoundTagAt(positions.tagCount() - 1).getLong("Position"));
			IBlockState state = world.getBlockState(pos);
			Block block = state.getBlock();
			ItemStack expected = block.getDrops(world, pos, state, 0).get(0);
			TileEntity tile = world.getTileEntity(pos);
			AxisAlignedBB area = new AxisAlignedBB(pos).expandXyz(3);
			int before = world.getEntitiesWithinAABB(EntityItem.class, area).size();
			require(block.removedByPlayer(state, world, pos, player, true), "Saved bed could not be harvested");
			block.harvestBlock(world, player, pos, state, tile, new ItemStack(Items.IRON_AXE));
			List<EntityItem> drops = world.getEntitiesWithinAABB(EntityItem.class, area);
			require(drops.size() == before + 1 && drops.stream().anyMatch(drop -> ItemStack.areItemStacksEqual(expected, drop.getEntityItem())),
				"Saved bed lost or duplicated its harvest drop");
			for (int part = 0; part < positions.tagCount(); part++) {
				BlockPos cell = BlockPos.fromLong(positions.getCompoundTagAt(part).getLong("Position"));
				require(world.isAirBlock(cell) && world.getTileEntity(cell) == null, "Harvest left a saved bed fragment");
			}
		}
		LogManager.getLogger().info("IAF BED SAVE RELOAD PASSED: {} exact cells and {} coloured harvests, IDs, metadata, NBT, bounds and sleeping targets preserved",
			cells.tagCount(), beds.tagCount());
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new IllegalStateException(message);
		}
	}
}
