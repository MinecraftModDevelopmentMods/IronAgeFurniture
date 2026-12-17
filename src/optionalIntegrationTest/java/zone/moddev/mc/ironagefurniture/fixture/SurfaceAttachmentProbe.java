package zone.moddev.mc.ironagefurniture.fixture;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.google.gson.GsonBuilder;

import zone.moddev.mc.ironagefurniture.Ironagefurniture;

import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;

/** Uses only stable Minecraft APIs so the same probe can read the old and new packaged saves. */
final class SurfaceAttachmentProbe {

	private static final String[] WOODS = {"oak", "spruce", "birch", "jungle", "acacia", "big_oak"};
	private static final String[] SOURCES = {"light_metal_ironage_block_floor_glow_clear",
		"light_metal_ironage_block_floor_lava_clear", "light_metal_ironage_candle_floor"};

	private SurfaceAttachmentProbe() { }

	static boolean run(MinecraftServer server) {
		String output = System.getProperty("iaf.probe.surfaceAttachments");
		if (output == null) return false;
		WorldServer world = server.worldServerForDimension(0);
		FakePlayer player = FakePlayerFactory.getMinecraft(world);
		boolean reload = Boolean.getBoolean("iaf.probe.surfaceAttachmentsReload");
		List<Map<String, Object>> rows = new ArrayList<>();

		try {
			int index = 0;
			for (String wood : WOODS) {
				for (boolean wall : new boolean[] {false, true}) {
					for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
						for (String source : SOURCES) {
							Block host = block((wall ? "shelf_wall_" : "table_low_") + wood);
							BlockPos pos = new BlockPos(1280 + index % 16 * 6, 110, 1280 + index / 16 * 6);
							world.getChunkFromBlockCoords(pos);
							ItemStack item = new ItemStack(block(source));
							item.setStackDisplayName("Attachment " + index);
							NBTTagCompound custom = new NBTTagCompound();
							custom.setInteger("Sequence", index);
							item.getTagCompound().setTag("FixtureData", custom);

							if (!reload) {
								world.setBlockState(pos.down(), Blocks.STONE.getDefaultState(), 2);
								if (wall) world.setBlockState(pos.offset(facing.getOpposite()), Blocks.STONE.getDefaultState(), 2);
								IBlockState state = wall ? host.getDefaultState().withProperty(BlockHorizontal.FACING, facing) : host.getDefaultState();
								world.setBlockState(pos, state, 3);
								if (!wall) world.setBlockState(pos.offset(facing), host.getDefaultState(), 3);
								place(world, pos, player, item, index % 2 == 0);
							}

							require(world.getBlockState(pos).getBlock() == host, "Host changed after loading");
							TileEntity tile = world.getTileEntity(pos);
							require(tile != null, "Attachment tile missing");
							NBTTagCompound saved = tile.writeToNBT(new NBTTagCompound());
							String expected = source.contains("glow") ? "glow" : source.contains("lava") ? "lava" : "candle";
							require(expected.equals(saved.getString(wall ? "EmbeddedKind" : "EmbeddedContent")), "Saved state name changed");
							IBlockState actual = world.getBlockState(pos).getActualState(world, pos);
							Map<String, Object> row = new TreeMap<>();
							row.put("index", index++);
							row.put("state", actual.toString());
							row.put("metadata", host.getMetaFromState(world.getBlockState(pos)));
							row.put("light", host.getLightValue(actual, world, pos));
							row.put("nbt", saved.toString());
							rows.add(row);

							player.inventory.clear();
							player.capabilities.isCreativeMode = false;
							player.setHeldItem(EnumHand.MAIN_HAND, null);
							require(click(world, pos, player, null), "Empty-hand pickup failed");
							int returned = 0;
							for (int slot = 0; slot < player.inventory.getSizeInventory(); slot++) {
								ItemStack found = player.inventory.getStackInSlot(slot);
								if (found != null) {
									require(ItemStack.areItemStacksEqual(item, found), "Pickup changed item data");
									returned += found.stackSize;
								}
							}
							require(returned == 1 && world.getBlockState(pos).getBlock() == host, "Pickup lost or duplicated an attachment or its host");
							place(world, pos, player, item, false);
						}
					}
				}
			}

			if (Boolean.getBoolean("iaf.probe.deferredLegacyAttachment")) verifyDeferredLegacy(world);
			Files.write(Paths.get(output), new GsonBuilder().setPrettyPrinting().create().toJson(rows).getBytes(StandardCharsets.UTF_8));
			org.apache.logging.log4j.LogManager.getLogger().info("IAF SURFACE ATTACHMENTS PASSED: {} saved arrangements and exact pickups", rows.size());
		} catch (Exception failure) {
			throw new IllegalStateException("Surface attachment qualification failed", failure);
		} finally {
			server.initiateShutdown();
		}
		return true;
	}

	private static void verifyDeferredLegacy(WorldServer world) throws Exception {
		Block shelf = block("shelf_wall_oak");
		int offset = 0;
		for (String legacy : new String[] {"glow", "lava"}) {
			BlockPos pos = new BlockPos(1400 + offset++ * 3, 110, 1400);
			world.setBlockState(pos.south(), Blocks.STONE.getDefaultState(), 2);
			world.setBlockState(pos, shelf.getDefaultState().withProperty(BlockHorizontal.FACING, EnumFacing.NORTH), 3);
			TileEntity original = world.getTileEntity(pos);
			NBTTagCompound tag = original.writeToNBT(new NBTTagCompound());
			tag.setString("EmbeddedLamp", legacy);
			TileEntity unbound = original.getClass().newInstance();
			unbound.readFromNBT(tag);
			require(legacy.equals(unbound.writeToNBT(new NBTTagCompound()).getString("EmbeddedLamp")), "Unbound read discarded the old tag");
			world.setTileEntity(pos, unbound);
			unbound.onLoad();
			NBTTagCompound converted = unbound.writeToNBT(new NBTTagCompound());
			require(legacy.equals(converted.getString("EmbeddedKind")) && !converted.hasKey("EmbeddedLamp"), "Old state-only attachment did not resolve");
			require(converted.getTagList("EmbeddedItems", 10).tagCount() == 1, "Old attachment item count changed");
		}
	}

	private static void place(WorldServer world, BlockPos pos, FakePlayer player, ItemStack item, boolean creative) {
		player.capabilities.isCreativeMode = creative;
		ItemStack held = item.copy();
		held.stackSize = 3;
		player.setHeldItem(EnumHand.MAIN_HAND, held);
		require(click(world, pos, player, held) && held.stackSize == (creative ? 3 : 2), "Placement changed consumption");
	}

	private static boolean click(WorldServer world, BlockPos pos, FakePlayer player, ItemStack held) {
		IBlockState state = world.getBlockState(pos);
		return state.getBlock().onBlockActivated(world, pos, state, player, EnumHand.MAIN_HAND, held, EnumFacing.UP, .5F, .5F, .5F);
	}

	private static Block block(String name) {
		Block block = Ironagefurniture.BlockRegistry.get(name);
		require(block != null, "Missing block " + name);
		return block;
	}

	private static void require(boolean result, String message) {
		if (!result) throw new IllegalStateException(message);
	}
}
