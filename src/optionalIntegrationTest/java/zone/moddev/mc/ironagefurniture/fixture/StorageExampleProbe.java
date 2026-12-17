package zone.moddev.mc.ironagefurniture.fixture;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import zone.moddev.mc.ironagefurniture.api.Blocks.StorageExampleWardrobe;
import zone.moddev.mc.ironagefurniture.init.StorageExampleInitialiser;
import zone.moddev.mc.skysfurniturecore.api.block.GridStorageBlock;
import zone.moddev.mc.skysfurniturecore.api.container.ContainerStorageCell;
import zone.moddev.mc.skysfurniturecore.api.storage.DrawerDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.GridStorageTile;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageCellDefinition;

import org.apache.logging.log4j.LogManager;

import net.minecraft.block.Block;
import net.minecraft.block.BlockHopper;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

final class StorageExampleProbe {

	private static final BlockPos SAVED = new BlockPos(120, 120, 500);
	private StorageExampleProbe() { }

	static void verify(WorldServer world, FakePlayer player, BlockPos origin) {
		// Forge's ordinary FakePlayer intentionally discards openGui; exercise the real handler explicitly.
		FakePlayer actor = new FakePlayer(world, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "StorageLayoutProbe")) {
			@Override
			public void openGui(Object mod, int id, net.minecraft.world.World target, int x, int y, int z) {
				this.closeScreen();
				Object menu = new zone.moddev.mc.skysfurniturecore.api.storage.StorageGuiHandler()
					.getServerGuiElement(id, this, target, x, y, z);
				require(menu instanceof ContainerStorageCell, "Real GUI handler rejected the example");
				this.openContainer = (ContainerStorageCell)menu;
			}
		};
		actor.connection = player.connection;
		actor.interactionManager.setGameType(net.minecraft.world.GameType.SURVIVAL);
		player = actor;
		StorageExampleWardrobe block = StorageExampleInitialiser.WARDROBE;
		require(block != null && Item.getItemFromBlock(StorageExampleInitialiser.PART) == null, "Example or hidden part registration is wrong");
		require(CraftingManager.getInstance().getRecipeList().stream().noneMatch(recipe -> recipe.getRecipeOutput() != null
			&& recipe.getRecipeOutput().getItem() == Item.getItemFromBlock(block)), "Storage example unexpectedly has a recipe");
		for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
			BlockPos pos = origin.east(facing.getHorizontalIndex() * 12);
			floor(world, block, pos, facing);
			player.setPosition(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
			player.rotationYaw = facing.getOpposite().getHorizontalAngle();
			ItemStack placement = new ItemStack(block, 2);
			player.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, placement);
			BlockPos blocked = GridStorageBlock.partPosition(pos, facing, 2, 2);
			world.setBlockState(blocked, Blocks.STONE.getDefaultState());
			require(placement.onItemUse(player, world, pos.down(), net.minecraft.util.EnumHand.MAIN_HAND, EnumFacing.UP, 0.5F, 1, 0.5F)
				== net.minecraft.util.EnumActionResult.FAIL && placement.stackSize == 2 && world.isAirBlock(pos)
				&& world.getBlockState(blocked).getBlock() == Blocks.STONE, "Blocked placement changed the footprint");
			world.setBlockToAir(blocked);
			require(placement.onItemUse(player, world, pos.down(), net.minecraft.util.EnumHand.MAIN_HAND, EnumFacing.UP, 0.5F, 1, 0.5F)
				== net.minecraft.util.EnumActionResult.SUCCESS && placement.stackSize == 1, "Example item placement failed: " + facing);
			GridStorageTile tile = (GridStorageTile)world.getTileEntity(pos);
			player.setPosition(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
			player.inventory.clear();
			for (int column = 0; column < 3; column++) for (int level = 0; level < 3; level++) {
				BlockPos part = GridStorageBlock.partPosition(pos, facing, column, level);
				require(GridStorageBlock.owner(world, part) == tile, "Part lost its inventory owner: " + part);
				IItemHandler handler = world.getTileEntity(part).getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, EnumFacing.UP);
				require(handler != null && handler.getSlots() == 216, "Part does not expose the shared 216 slots");
			}
			for (DrawerDefinition definition : tile.getStorageDefinition().getDrawers()) {
				IInventory inventory = tile.getDrawer(definition.getKey());
				for (int slot = 0; slot < inventory.getSizeInventory(); slot++) inventory.setInventorySlotContents(slot, sample(definition.getKey(), slot));
				require(!tile.getUpdateTag().hasKey(definition.getSavedItemsTag()), "Private cell contents leaked into a visual update");
			}

			for (StorageCellDefinition cell : tile.getLayout().getCells()) {
				DrawerDefinition definition = tile.getStorageDefinition().getDrawer(cell.getKey());
				AxisAlignedBB body = definition.getBody(tile.getStorageDefinition());
				double x = cell.getKey().equals("wide_cupboard") ? 0.5 : (body.minX + body.maxX) / 2;
				double y = (body.minY + body.maxY) / 2;
				AxisAlignedBB point = GridStorageBlock.rotateBounds(new AxisAlignedBB(x, y, 15.0 / 16, x, y, 15.0 / 16), facing);
				BlockPos part = GridStorageBlock.partPosition(pos, facing, (int)Math.floor(x), (int)Math.floor(y));
				require(block.activatePart(world, part, player, new Vec3d(pos).addVector(point.minX, point.minY, point.minZ)), "Could not click cell: " + cell.getKey());
				require(player.openContainer instanceof ContainerStorageCell, "Wrong cell menu: " + cell.getKey());
				ContainerStorageCell menu = (ContainerStorageCell)player.openContainer;
				require(menu.getStorageSize() == definition.getSlots() && tile.isDrawerOpen(cell.getKey()), "Wrong capacity or open state");
				for (StorageCellDefinition other : tile.getLayout().getCells()) {
					require(tile.isDrawerOpen(other.getKey()) == other.getKey().equals(cell.getKey()), "A different cell opened too");
				}
				if (definition.getSlots() == 108) {
					require(menu.getPageCount() == 2 && !menu.enchantItem(player, -1) && !menu.enchantItem(player, 2), "Invalid inventory page accepted");
					require(menu.enchantItem(player, 1) && ItemStack.areItemStacksEqual(sample(cell.getKey(), 107), menu.getSlot(53).getStack()), "Page two is mapped incorrectly");
					require(ItemStack.areItemStacksEqual(sample(cell.getKey(), 107), menu.transferStackInSlot(player, 53))
						&& tile.getDrawer(cell.getKey()).getStackInSlot(107) == null
						&& ItemStack.areItemStacksEqual(sample(cell.getKey(), 0), tile.getDrawer(cell.getKey()).getStackInSlot(0)), "Paged shift-click lost NBT or touched page one");
				}
				if (definition.getSlots() == 108) {
					FakePlayer visitor = net.minecraftforge.common.util.FakePlayerFactory.get(world,
						new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "StorageVisitor"));
					ContainerStorageCell secondView = new ContainerStorageCell(tile, cell.getKey(), visitor);
					player.closeScreen();
					require(tile.isDrawerOpen(cell.getKey()), "Closing one player closed the other player's doors");
					secondView.onContainerClosed(visitor);
				} else {
					player.closeScreen();
				}
				require(!tile.isDrawerOpen(cell.getKey()), "Cell stayed open after closing its last viewer");
			}

			NBTTagCompound saved = tile.writeToNBT(new NBTTagCompound());
			TileEntity reloaded = TileEntity.create(world, saved);
			require(reloaded instanceof GridStorageTile && saved.equals(reloaded.writeToNBT(new NBTTagCompound())), "Example NBT changed on reload");
			world.setTileEntity(pos, reloaded);
			tile = (GridStorageTile)reloaded;
			IItemHandler feed = world.getTileEntity(GridStorageBlock.partPosition(pos, facing, 2, 2))
				.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, EnumFacing.UP);
			require(feed.insertItem(107, new ItemStack(Items.STICK), false) == null
				&& feed.extractItem(107, 1, false).getItem() == Items.STICK, "Far part automation did not reach the same inventory");

			BlockPos hopperPos = GridStorageBlock.partPosition(pos, facing, 1, 2).up();
			world.setBlockState(hopperPos, Blocks.HOPPER.getDefaultState().withProperty(BlockHopper.FACING, EnumFacing.DOWN));
			TileEntityHopper hopper = (TileEntityHopper)world.getTileEntity(hopperPos);
			hopper.setInventorySlotContents(0, sample("hopper", 0));
			hopper.update();
			require(hopper.getStackInSlot(0) == null && tile.getDrawer("wide_cupboard").getStackInSlot(107) != null, "Real hopper could not insert through a top part");
			world.setBlockToAir(hopperPos);
			Map<String, Integer> expected = contents(tile);
			BlockPos broken = GridStorageBlock.partPosition(pos, facing, 2, 2);
			player.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, new ItemStack(Items.DIAMOND_AXE));
			require(player.interactionManager.tryHarvestBlock(broken), "Could not break a remote part");
			for (int column = 0; column < 3; column++) for (int level = 0; level < 3; level++) {
				require(world.isAirBlock(GridStorageBlock.partPosition(pos, facing, column, level)), "Breaking left an orphan part");
			}
			Map<String, Integer> actual = drops(world, pos, block);
			require(actual.remove("__unit") == 1 && actual.equals(expected), "Structure or stored stacks were lost/duplicated: " + actual.size() + "/" + expected.size());
		}

		for (boolean creative : new boolean[] {false, true}) {
			BlockPos pos = origin.south(12).east(creative ? 12 : 0);
			floor(world, block, pos, EnumFacing.SOUTH);
			require(block.placeStructure(world, pos, EnumFacing.SOUTH, player, new ItemStack(block)), "Removal fixture did not place");
			GridStorageTile tile = (GridStorageTile)world.getTileEntity(pos);
			tile.getDrawer("lower_middle").setInventorySlotContents(8, sample("removal", 8));
			BlockPos remote = pos.east(2).up(2);
			NBTTagCompound pointer = world.getTileEntity(remote).writeToNBT(new NBTTagCompound());
			if (creative) {
				player.interactionManager.setGameType(net.minecraft.world.GameType.CREATIVE);
				require(player.interactionManager.tryHarvestBlock(remote), "Creative part break failed");
				player.interactionManager.setGameType(net.minecraft.world.GameType.SURVIVAL);
			} else {
				world.setBlockToAir(remote);
			}
			require(world.isAirBlock(pos), "External or creative part removal left its owner");
			Map<String, Integer> actual = drops(world, pos, block);
			require(actual.getOrDefault("__unit", 0) == (creative ? 0 : 1)
				&& actual.getOrDefault(stackKey(sample("removal", 8)), 0) == 1, "External/creative removal lost or duplicated drops");
			world.setBlockState(remote, block.getPartBlock().getDefaultState());
			world.setTileEntity(remote, TileEntity.create(world, pointer));
			block.getPartBlock().updateTick(world, remote, world.getBlockState(remote), world.rand);
			require(world.isAirBlock(remote), "Reloaded orphan did not remove itself");
			Map<String, Integer> orphanDrops = drops(world, pos, block);
			require(orphanDrops.isEmpty(), "Reloaded orphan created live drops: " + orphanDrops);
		}

		BlockPos recoveryPos = origin.south(26);
		floor(world, block, recoveryPos, EnumFacing.SOUTH);
		String inventoryTag = block.getLayoutDefinition().getStorage().getDrawer("lower_middle").getSavedItemsTag();
		NBTTagCompound unknown = new NBTTagCompound();
		unknown.setString("id", "iaf_fixture_missing_mod:keepsake");
		unknown.setByte("Count", (byte)3);
		unknown.setShort("Damage", (short)7);
		unknown.setByte("Slot", (byte)8);
		net.minecraft.nbt.NBTTagList unknownItems = new net.minecraft.nbt.NBTTagList();
		unknownItems.appendTag(unknown);
		NBTTagCompound blockData = new NBTTagCompound();
		blockData.setTag(inventoryTag, unknownItems);
		ItemStack recovery = new ItemStack(block);
		recovery.setTagInfo("BlockEntityTag", blockData);
		require(block.placeStructure(world, recoveryPos, EnumFacing.SOUTH, player, recovery), "NBT-bearing unit did not place");
		GridStorageTile recovered = (GridStorageTile)world.getTileEntity(recoveryPos);
		NBTTagCompound preserved = recovered.getUnresolvedItems();
		require(preserved.getTagList(inventoryTag + "Unresolved", 10).tagCount() == 1, "Missing-provider stack was discarded on placement");
		ItemStack carried = block.getDrops(world, recoveryPos, world.getBlockState(recoveryPos), 0).get(0);
		block.dismantle(world, recoveryPos, false);
		require(block.placeStructure(world, recoveryPos, EnumFacing.SOUTH, player, carried)
			&& preserved.equals(((GridStorageTile)world.getTileEntity(recoveryPos)).getUnresolvedItems()), "Unresolved item data did not survive a dropped-item replacement");
		block.dismantle(world, recoveryPos, false);

		floor(world, block, SAVED, EnumFacing.WEST);
		require(block.placeStructure(world, SAVED, EnumFacing.WEST, player, new ItemStack(block)), "Could not place saved example");
		GridStorageTile saved = (GridStorageTile)world.getTileEntity(SAVED);
		saved.getDrawer("wide_cupboard").setInventorySlotContents(107, sample("saved_wide", 107));
		saved.getDrawer("tall_cupboard").setInventorySlotContents(53, sample("saved_tall", 53));
		saved.getDrawer("upper_right").setInventorySlotContents(8, sample("saved_drawer", 8));
		LogManager.getLogger().info("IAF STORAGE LAYOUT PROBE PASSED: four facings, blocked placement, eight cells, 108-slot paging, exact NBT, shared hoppers and one-time drops");
	}

	static void verifyReload(WorldServer world) {
		TileEntity tile = world.getTileEntity(SAVED);
		if (!(tile instanceof GridStorageTile)) return;
		GridStorageTile saved = (GridStorageTile)tile;
		require(ItemStack.areItemStacksEqual(sample("saved_wide", 107), saved.getDrawer("wide_cupboard").getStackInSlot(107))
			&& ItemStack.areItemStacksEqual(sample("saved_tall", 53), saved.getDrawer("tall_cupboard").getStackInSlot(53))
			&& ItemStack.areItemStacksEqual(sample("saved_drawer", 8), saved.getDrawer("upper_right").getStackInSlot(8)), "Saved example lost a compartment");
		for (int column = 0; column < 3; column++) for (int level = 0; level < 3; level++) {
			require(GridStorageBlock.owner(world, GridStorageBlock.partPosition(SAVED, EnumFacing.WEST, column, level)) == saved, "Saved part lost its owner");
		}
		LogManager.getLogger().info("IAF STORAGE LAYOUT RELOAD PASSED: exact distant slots and all nine saved parts");
	}

	static ItemStack sample(String key, int slot) {
		ItemStack item = new ItemStack(key.equals("wide_cupboard") && slot == 106 ? Items.DIAMOND_SWORD : Items.PAPER)
			.setStackDisplayName(key + ":" + slot);
		if (item.getItem() == Items.DIAMOND_SWORD) {
			item.setItemDamage(43);
			item.addEnchantment(net.minecraft.init.Enchantments.UNBREAKING, 2);
		}
		item.getTagCompound().setInteger("ExactData", slot + 731);
		return item;
	}

	private static void floor(WorldServer world, StorageExampleWardrobe block, BlockPos origin, EnumFacing facing) {
		for (int column = 0; column < 3; column++) world.setBlockState(GridStorageBlock.partPosition(origin, facing, column, 0).down(), Blocks.STONE.getDefaultState());
	}

	private static Map<String, Integer> contents(GridStorageTile tile) {
		Map<String, Integer> items = new HashMap<>();
		for (DrawerDefinition definition : tile.getStorageDefinition().getDrawers()) {
			IInventory inventory = tile.getDrawer(definition.getKey());
			for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
				ItemStack item = inventory.getStackInSlot(slot);
				if (item != null) items.merge(stackKey(item), item.stackSize, Integer::sum);
			}
		}
		return items;
	}

	private static Map<String, Integer> drops(WorldServer world, BlockPos pos, Block block) {
		Map<String, Integer> items = new HashMap<>();
		List<EntityItem> entities = world.getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(pos).expand(5, 5, 5));
		for (EntityItem entity : entities) {
			if (entity.isDead) continue;
			ItemStack item = entity.getEntityItem();
			String key = item.getItem() == Item.getItemFromBlock(block) ? "__unit" : stackKey(item);
			items.merge(key, item.stackSize, Integer::sum);
			entity.setDead();
		}
		return items;
	}

	private static String stackKey(ItemStack item) {
		NBTTagCompound saved = item.writeToNBT(new NBTTagCompound());
		saved.removeTag("Count");
		return saved.toString();
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new IllegalStateException(message);
		}
	}
}
