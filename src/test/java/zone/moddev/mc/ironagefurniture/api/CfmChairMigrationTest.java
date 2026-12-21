package zone.moddev.mc.ironagefurniture.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import zone.moddev.mc.ironagefurniture.api.Blocks.BedsideCabinet;
import zone.moddev.mc.ironagefurniture.api.Blocks.Bench;
import zone.moddev.mc.ironagefurniture.api.Blocks.Cabinet;
import zone.moddev.mc.ironagefurniture.api.Blocks.Chair;
import zone.moddev.mc.ironagefurniture.api.Blocks.DiningTable;
import zone.moddev.mc.ironagefurniture.api.Blocks.HalfCabinet;
import zone.moddev.mc.ironagefurniture.api.Blocks.LightSourceCandleFloor;
import zone.moddev.mc.ironagefurniture.api.Blocks.LowTable;
import zone.moddev.mc.ironagefurniture.api.Blocks.StorageCrate;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityBedsideCabinet;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityCrate;
import zone.moddev.mc.skysfurniturecore.api.block.CabinetBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.BenchType;
import zone.moddev.mc.skysfurniturecore.api.storage.CabinetTile;

import org.junit.BeforeClass;
import org.junit.Test;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

public class CfmChairMigrationTest {
	@BeforeClass
	public static void bootstrap() {
		Bootstrap.register();
	}

	@Test
	public void allSixWoodenChairsHaveLikeForLikeTargets() {
		Map<String, String> chairs = CfmChairMigration.chairMappings();
		assertEquals(6, chairs.size());
		assertEquals("chair_wood_ironage_classic_oak", chairs.get("cfm:chair_oak"));
		assertEquals("chair_wood_ironage_classic_spruce", chairs.get("cfm:chair_spruce"));
		assertEquals("chair_wood_ironage_classic_birch", chairs.get("cfm:chair_birch"));
		assertEquals("chair_wood_ironage_classic_jungle", chairs.get("cfm:chair_jungle"));
		assertEquals("chair_wood_ironage_classic_acacia", chairs.get("cfm:chair_acacia"));
		assertEquals("chair_wood_ironage_classic_big_oak", chairs.get("cfm:chair_dark_oak"));
		assertFalse(chairs.containsKey("cfm:chair_big_oak"));
		assertFalse(chairs.containsKey("cfm:chair_stone"));
	}

	@Test
	public void bedsideMigrationPreservesExactInventoryInUpperDrawer() {
		ItemStack book = new ItemStack(net.minecraft.init.Items.BOOK, 3).setStackDisplayName("Night reading");
		NBTTagCompound raw = book.writeToNBT(new NBTTagCompound());
		raw.setByte("cabinetSlot", (byte)8);
		NBTTagCompound cabinet = savedCabinet("cfmBedsideCabinet", raw);

		TileEntityBedsideCabinet converted = new TileEntityBedsideCabinet();
		converted.readFromNBT(CfmStorageMigration.transferInventory(cabinet, true, Collections.emptyMap()));

		assertTrue(ItemStack.areItemStacksEqual(book, converted.getDrawer("upper").getStackInSlot(8)));
		assertEquals(null, converted.getDrawer("lower").getStackInSlot(8));
		assertTrue(raw.hasKey("cabinetSlot"));
		assertFalse(raw.hasKey("Slot"));
	}

	@Test
	public void kitchenCabinetPreservesAllFifteenSlots() {
		assertStoredItems(new Cabinet(Material.WOOD, 1.0F, 1.0F), "cfmCabinetKitchen", "cabinetItems", "cabinetSlot", 15);
	}

	@Test
	public void wallCabinetPreservesAllNineStandardSlots() {
		assertStoredItems(new HalfCabinet(Material.WOOD, "half", 1.0F, 1.0F), "cfmWallCabinet", "Items", "Slot", 9);
	}

	private static void assertStoredItems(Block target, String tileId, String listKey, String slotKey, int slots) {
		NBTTagCompound tile = new NBTTagCompound();
		tile.setString("id", tileId);
		NBTTagList inventory = new NBTTagList();
		ItemStack[] expected = new ItemStack[slots];

		for (int slot = 0; slot < slots; slot++) {
			expected[slot] = new ItemStack(Blocks.WOOL, slot + 1, slot).setStackDisplayName("Colour " + slot);
			NBTTagCompound item = expected[slot].writeToNBT(new NBTTagCompound());
			item.setByte(slotKey, (byte)slot);
			inventory.appendTag(item);
		}

		tile.setTag(listKey, inventory);
		NBTTagCompound original = tile.copy();
		assertTrue(CfmStorageMigration.isStorageTile(tile));
		CabinetTile cabinet = (CabinetTile)CfmStorageMigration.prepareTile(emptyChunk(), BlockPos.ORIGIN,
			target.getDefaultState(), tile, Collections.emptyMap());

		assertEquals(original, tile);
		for (int slot = 0; slot < slots; slot++) {
			assertTrue("Slot " + slot, ItemStack.areItemStacksEqual(expected[slot], cabinet.getStackInSlot(slot)));
		}
		assertEquals(null, cabinet.getStackInSlot(slots));
	}

	@Test
	public void unavailableCabinetStackRetainsOriginalSlotAndNbt() {
		NBTTagCompound raw = new NBTTagCompound();
		raw.setString("id", "cfm:item_crow_bar");
		raw.setByte("Count", (byte)1);
		raw.setShort("Damage", (short)9);
		raw.setByte("cabinetSlot", (byte)14);
		NBTTagCompound custom = new NBTTagCompound();
		custom.setString("Name", "Stored tool");
		raw.setTag("tag", custom);
		NBTTagCompound cabinet = savedCabinet("cfmCabinet", raw);
		CabinetTile converted = new zone.moddev.mc.ironagefurniture.api.tile.TileEntityCabinet();
		converted.readFromNBT(CfmStorageMigration.transferInventory(cabinet, false, Collections.emptyMap()));

		NBTTagCompound retained = converted.getUnresolvedItems().getTagList("ItemsUnresolved", 10).getCompoundTagAt(0);
		NBTTagCompound expected = raw.copy();
		expected.removeTag("cabinetSlot");
		expected.setByte("Slot", (byte)14);
		assertEquals(expected, retained);
		assertEquals(null, converted.getStackInSlot(14));
	}

	@Test
	public void restoredStackDoesNotReplaceAnItemInItsOldSlot() {
		ItemStack recent = new ItemStack(net.minecraft.init.Items.APPLE);
		ItemStack restored = new ItemStack(net.minecraft.init.Items.BOOK).setStackDisplayName("Recovered book");
		NBTTagCompound data = new NBTTagCompound();
		NBTTagList current = new NBTTagList();
		current.appendTag(recent.writeToNBT(new NBTTagCompound()));
		data.setTag("Items", current);
		NBTTagList deferred = new NBTTagList();
		deferred.appendTag(restored.writeToNBT(new NBTTagCompound()));
		data.setTag("ItemsUnresolved", deferred);

		CabinetTile cabinet = new zone.moddev.mc.ironagefurniture.api.tile.TileEntityCabinet();
		cabinet.readFromNBT(data);

		assertTrue(cabinet.hasRestoredItems());
		assertTrue(ItemStack.areItemStacksEqual(recent, cabinet.getStackInSlot(0)));
		assertTrue(ItemStack.areItemStacksEqual(restored, cabinet.getStackInSlot(1)));
		assertTrue(cabinet.getUnresolvedItems().hasNoTags());
	}

	@Test
	public void onlyPlacedCfmCratesWaitForAFront() {
		StorageCrate block = new StorageCrate();
		TileEntityCrate placed = (TileEntityCrate)block.createTileEntity(null, block.getDefaultState());
		assertFalse(placed.needsFront());

		NBTTagCompound legacy = new NBTTagCompound();
		legacy.setString("id", "cfmCrate");
		legacy.setBoolean("Sealed", true);
		TileEntityCrate converted = (TileEntityCrate)CfmStorageMigration.prepareTile(
				emptyChunk(), BlockPos.ORIGIN, block.getDefaultState(), legacy, Collections.emptyMap());
		assertTrue(converted.needsFront());
		assertTrue(converted.isSealed());
		assertFalse(converted.writeDropData().hasKey("CfmNeedsFront"));

		// A crate converted by a previous release looks just like any other placed crate.
		converted.readFromNBT(legacy);
		assertFalse(converted.needsFront());
		assertTrue(converted.isSealed());
	}

	@Test
	public void packedCrateMigrationPreservesSealAndNestedStackData() {
		NBTTagCompound crate = new NBTTagCompound();
		crate.setString("id", "cfm:crate");
		crate.setByte("Count", (byte)1);
		NBTTagCompound tag = new NBTTagCompound();
		tag.setBoolean("Sealed", true);
		tag.setString("CustomProof", "kept on the item");
		NBTTagList items = new NBTTagList();
		NBTTagCompound sample = new ItemStack(net.minecraft.init.Items.BOOK, 11)
				.setStackDisplayName("Cargo manifest").writeToNBT(new NBTTagCompound());
		sample.setByte("Slot", (byte)15);
		items.appendTag(sample);
		tag.setTag("Items", items);
		crate.setTag("tag", tag);
		Map<String, String> ids = Collections.singletonMap("cfm:crate",
				"ironagefurniture:crate_wood_ironage_big_oak");

		assertEquals(1, CfmChairMigration.rewriteItemStacks(crate, ids));
		assertEquals("ironagefurniture:crate_wood_ironage_big_oak", crate.getString("id"));
		NBTTagCompound packed = crate.getCompoundTag("tag").getCompoundTag("BlockEntityTag");
		assertTrue(packed.getBoolean("Sealed"));
		assertEquals(sample, packed.getTagList("Items", 10).getCompoundTagAt(0));
		assertEquals("kept on the item", tag.getString("CustomProof"));
		assertFalse(tag.hasKey("Items"));
		assertEquals(0, CfmChairMigration.rewriteItemStacks(crate, ids));
	}

	private static NBTTagCompound savedCabinet(String id, NBTTagCompound item) {
		NBTTagCompound data = new NBTTagCompound();
		data.setString("id", id);
		NBTTagList inventory = new NBTTagList();
		inventory.appendTag(item);
		data.setTag("cabinetItems", inventory);
		return data;
	}

	@Test
	public void forcedConversionRequiresBothCfmAndTheOptIn() {
		assertTrue(CfmChairMigration.forcedMappings(false, false, false).isEmpty());
		assertTrue(CfmChairMigration.forcedMappings(false, true, true).isEmpty());
		assertTrue(CfmChairMigration.forcedMappings(true, false, false).isEmpty());
		assertEquals(CfmChairMigration.chairMappings(), CfmChairMigration.forcedMappings(true, false, true));

		Map<String, String> all = CfmChairMigration.forcedMappings(true, true, false);
		assertEquals("chair_wood_ironage_bench_single_oak", all.get("cfm:bench"));
		assertEquals("cabinet_wood_ironage_oak", all.get("cfm:cabinet_kitchen"));
		assertEquals("half_cabinet_wood_ironage_oak", all.get("cfm:wall_cabinet"));
		assertEquals("light_metal_ironage_candle_floor", all.get("cfm:candle"));
		assertEquals(all, CfmChairMigration.forcedMappings(true, true, true));
	}

	@Test
	public void chairRotationSurvivesChunkConversion() {
		Chair target = new Chair(Material.WOOD, "target", 1.0f, 1.0f);
		ExtendedBlockStorage section = forceAllFacings(target);

		for (int facing = 0; facing < 4; ++facing) {
			assertEquals(target, section.get(facing, 0, 0).getBlock());
			assertEquals(facing, target.getMetaFromState(section.get(facing, 0, 0)));
		}
	}

	@Test
	public void onlyAdjacentConvertedBenchesJoin() {
		Bench target = new Bench(Material.WOOD, 1.0F, 1.0F);
		Block source = new Chair(Material.WOOD, "source", 1.0F, 1.0F);
		Chunk chunk = emptyChunk();
		ExtendedBlockStorage section = chunk.getBlockStorageArray()[0];
		int north = EnumFacing.NORTH.getHorizontalIndex();
		section.set(0, 0, 0, target.getStateFromMeta(north));
		for (int x = 1; x <= 3; x++) {
			section.set(x, 0, 0, source.getStateFromMeta(north));
		}
		section.set(4, 0, 0, source.getStateFromMeta(EnumFacing.EAST.getHorizontalIndex()));

		assertEquals(4, CfmChairMigration.migrateLoadedBlocks(chunk, new NBTTagCompound(),
			Collections.singletonMap(source, target), Collections.emptyMap()));

		assertEquals(BenchType.SINGLE, section.get(0, 0, 0).getValue(Bench.TYPE));
		assertEquals(BenchType.LEFT, section.get(1, 0, 0).getValue(Bench.TYPE));
		assertEquals(BenchType.MIDDLE, section.get(2, 0, 0).getValue(Bench.TYPE));
		assertEquals(BenchType.RIGHT, section.get(3, 0, 0).getValue(Bench.TYPE));
		assertEquals(BenchType.SINGLE, section.get(4, 0, 0).getValue(Bench.TYPE));
	}

	@Test
	public void benchFacingAndLitFloorCandleSurviveBothConversionPaths() {
		Bench bench = new Bench(Material.WOOD, 1.0F, 1.0F);
		LightSourceCandleFloor candle = new LightSourceCandleFloor(Material.CLOTH, "candle", 1.0F, 1.0F);

		for (ExtendedBlockStorage section : new ExtendedBlockStorage[] { forceAllFacings(bench), recoverAllFacings(bench) }) {
			for (int meta = 0; meta < 4; meta++) {
				assertEquals(bench.getStateFromMeta(meta), section.get(meta, 0, 0));
			}
		}

		assertEquals(12, candle.getLightValue(candle.getDefaultState()));
		assertEquals(candle.getDefaultState(), forceAllFacings(candle).get(0, 0, 0));
		assertEquals(candle.getDefaultState(), recoverAllFacings(candle).get(0, 0, 0));
	}

	@Test
	public void forcedConversionKeepsCabinetDoorsAndDrawersFacingThePlayer() {
		for (Block target : cabinetTypes()) {
			assertCabinetFronts(target, forceAllFacings(target));
		}
	}

	@Test
	public void missingModRecoveryKeepsCabinetDoorsAndDrawersFacingThePlayer() {
		for (Block target : cabinetTypes()) {
			assertCabinetFronts(target, recoverAllFacings(target));
		}
	}

	private static Block[] cabinetTypes() {
		return new Block[] {
			new Cabinet(Material.WOOD, 1.0F, 1.0F),
			new HalfCabinet(Material.WOOD, "half", 1.0F, 1.0F),
			new BedsideCabinet(Material.WOOD, 1.0F, 1.0F)
		};
	}

	private static void assertCabinetFronts(Block target, ExtendedBlockStorage section) {
		// In CFM 4.1.2, metadata 0 through 3 means the player looked south, west, north and east.
		EnumFacing[] fronts = { EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST };

		for (int meta = 0; meta < fronts.length; meta++) {
			IBlockState state = section.get(meta, 0, 0);
			assertEquals(target, state.getBlock());
			assertEquals(fronts[meta], state.getValue(target instanceof BedsideCabinet ? BedsideCabinet.FACING : CabinetBlock.FACING));
			assertEquals(state, target.getStateFromMeta(target.getMetaFromState(state)));
		}
	}

	@Test
	public void cfmTableFacingCannotBecomeTheLowTablesLazyDataBit() {
		for (Block target : new Block[] {
				new DiningTable(Material.WOOD, 1.0F, 1.0F),
				new LowTable(Material.WOOD, "low", 1.0F, 1.0F) }) {
			ExtendedBlockStorage section = recoverAllFacings(target);

			for (int facing = 0; facing < 4; facing++) {
				assertEquals(target.getDefaultState(), section.get(facing, 0, 0));
			}
		}
	}

	@Test
	public void missingModMigrationReadsOldNumericIdsBeforeForgeReusesThem() {
		Chair target = new Chair(Material.WOOD, "target", 1.0f, 1.0f);
		ExtendedBlockStorage section = recoverAllFacings(target);
		for (int facing = 0; facing < 4; ++facing) {
			assertEquals(target, section.get(facing, 0, 0).getBlock());
			assertEquals(facing, target.getMetaFromState(section.get(facing, 0, 0)));
		}
	}

	private static Chunk emptyChunk() {
		Chunk chunk = new Chunk(null, 0, 0) {
			// addTileEntity looks up the new block. There is no World to query for debug terrain here.
			@Override
			public IBlockState getBlockState(BlockPos pos) {
				return getBlockStorageArray()[0].get(pos.getX(), pos.getY(), pos.getZ());
			}
		};
		chunk.getBlockStorageArray()[0] = new ExtendedBlockStorage(0, true);
		return chunk;
	}

	private static ExtendedBlockStorage forceAllFacings(Block target) {
		Chunk chunk = emptyChunk();
		ExtendedBlockStorage section = chunk.getBlockStorageArray()[0];

		// The chair uses the same horizontal metadata as CFM's BlockFurniture.
		Block source = new Chair(Material.WOOD, "source", 1.0F, 1.0F);
		for (int meta = 0; meta < 4; meta++) {
			section.set(meta, 0, 0, source.getStateFromMeta(meta));
		}

		Map<Block, Block> replacements = Collections.singletonMap(source, target);
		NBTTagCompound raw = new NBTTagCompound();
		assertEquals(4, CfmChairMigration.migrateLoadedBlocks(chunk, raw, replacements, Collections.emptyMap()));
		assertEquals(0, CfmChairMigration.migrateLoadedBlocks(chunk, raw, replacements, Collections.emptyMap()));
		return section;
	}

	private static ExtendedBlockStorage recoverAllFacings(Block target) {
		Chunk chunk = emptyChunk();
		NBTTagCompound raw = new NBTTagCompound();
		NBTTagCompound level = new NBTTagCompound();
		NBTTagList sections = new NBTTagList();
		NBTTagCompound section = new NBTTagCompound();
		section.setByte("Y", (byte)0);
		byte[] blocks = new byte[4096];
		byte[] add = new byte[2048];
		byte[] data = new byte[2048];
		for (int facing = 0; facing < 4; ++facing) {
			blocks[facing] = (byte)0x2c;
			add[facing >> 1] |= (byte)(1 << ((facing & 1) * 4));
			data[facing >> 1] |= (byte)(facing << ((facing & 1) * 4));
		}
		section.setByteArray("Blocks", blocks);
		section.setByteArray("Add", add);
		section.setByteArray("Data", data);
		sections.appendTag(section);
		level.setTag("Sections", sections);
		raw.setTag("Level", level);
		Map<Integer, Block> targets = Collections.singletonMap(300, target);

		assertEquals(4, CfmChairMigration.migrateMissingBlocks(chunk, raw, targets, Collections.emptyMap()));
		return chunk.getBlockStorageArray()[0];
	}

	@Test
	public void oldNumericIdsSurviveUntilUnopenedChunksAreMigrated() {
		CfmChairMigrationData original = new CfmChairMigrationData(CfmChairMigrationData.NAME);
		Map<Integer, String> ids = new HashMap<>();
		ids.put(233, "chair_wood_ironage_classic_oak");
		ids.put(301, "chair_wood_ironage_classic_big_oak");
		original.setBlockIds(ids);
		CfmChairMigrationData reloaded = new CfmChairMigrationData(CfmChairMigrationData.NAME);
		reloaded.readFromNBT(original.writeToNBT(new NBTTagCompound()));
		assertEquals(ids, reloaded.getBlockIds());
	}

	@Test
	public void nestedChairStacksKeepCountAndTags() {
		NBTTagCompound root = new NBTTagCompound();
		NBTTagList items = new NBTTagList();
		NBTTagCompound chair = new NBTTagCompound();
		chair.setString("id", "cfm:chair_dark_oak");
		chair.setByte("Count", (byte) 3);
		chair.setShort("Damage", (short) 2);
		NBTTagCompound custom = new NBTTagCompound();
		custom.setString("display", "keep me");
		chair.setTag("tag", custom);
		items.appendTag(chair);
		root.setTag("Items", items);
		Map<String, String> ids = new HashMap<>();
		ids.put("cfm:chair_dark_oak", "ironagefurniture:chair_wood_ironage_classic_big_oak");

		assertEquals(1, CfmChairMigration.rewriteItemStacks(root, ids));
		assertEquals("ironagefurniture:chair_wood_ironage_classic_big_oak", chair.getString("id"));
		assertEquals(3, chair.getByte("Count"));
		assertEquals(0, chair.getShort("Damage"));
		assertEquals("keep me", chair.getCompoundTag("tag").getString("display"));
		assertEquals(0, CfmChairMigration.rewriteItemStacks(root, ids));
	}

	@Test
	public void forcedPlayerInventoryConversionFindsNestedChairsAndIsIdempotent() {
		ItemStack chest = new ItemStack(Item.getItemFromBlock(Blocks.CHEST));
		NBTTagCompound chair = new NBTTagCompound();
		chair.setString("id", "cfm:chair_oak");
		chair.setByte("Count", (byte) 2);
		chair.setShort("Damage", (short) 3);
		NBTTagList contents = new NBTTagList();
		contents.appendTag(chair);
		NBTTagCompound blockEntity = new NBTTagCompound();
		blockEntity.setTag("Items", contents);
		NBTTagCompound tag = new NBTTagCompound();
		tag.setTag("BlockEntityTag", blockEntity);
		chest.setTagCompound(tag);
		InventoryBasic inventory = new InventoryBasic("test", false, 2);
		inventory.setInventorySlotContents(0, chest);
		ItemStack looseChair = new ItemStack(Blocks.DIRT, 3, 2);
		NBTTagCompound looseTag = new NBTTagCompound();
		looseTag.setString("Owner", "keep me");
		looseChair.setTagCompound(looseTag);
		inventory.setInventorySlotContents(1, looseChair);
		Map<String, String> ids = new HashMap<>();
		ids.put("cfm:chair_oak", "minecraft:stone");
		ids.put("minecraft:dirt", "minecraft:stone");

		assertEquals(2, CfmChairMigration.migrateInventory(inventory, ids));
		ItemStack migrated = inventory.getStackInSlot(0);
		assertEquals(chest.getItem(), migrated.getItem());
		NBTTagCompound converted = migrated.getTagCompound().getCompoundTag("BlockEntityTag")
				.getTagList("Items", 10).getCompoundTagAt(0);
		assertEquals("minecraft:stone", converted.getString("id"));
		assertEquals(2, converted.getByte("Count"));
		assertEquals(0, converted.getShort("Damage"));
		ItemStack migratedLoose = inventory.getStackInSlot(1);
		assertEquals(Item.getItemFromBlock(Blocks.STONE), migratedLoose.getItem());
		assertEquals(3, migratedLoose.stackSize);
		assertEquals(0, migratedLoose.getItemDamage());
		assertEquals("keep me", migratedLoose.getTagCompound().getString("Owner"));
		assertEquals(0, CfmChairMigration.migrateInventory(inventory, ids));
	}
}
