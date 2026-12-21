package zone.moddev.mc.ironagefurniture.api;

import java.util.HashMap;
import java.util.Map;

import zone.moddev.mc.ironagefurniture.api.Blocks.BedsideCabinet;
import zone.moddev.mc.ironagefurniture.api.Blocks.HalfCabinet;
import zone.moddev.mc.ironagefurniture.api.Blocks.StorageCrate;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityBedsideCabinet;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityCrate;
import zone.moddev.mc.skysfurniturecore.api.block.CabinetBlock;
import zone.moddev.mc.skysfurniturecore.api.storage.CabinetTile;
import zone.moddev.mc.skysfurniturecore.api.storage.CrateTile;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;

/** Translates CFM 4.1.2 storage without invoking the old block's drop logic. */
final class CfmStorageMigration {
	static final String CRATE_ITEM = "cfm:crate";
	static final String CRATE_TARGET = "crate_wood_ironage_big_oak";

	private CfmStorageMigration() { }

	static Map<BlockPos, NBTTagCompound> sourceTiles(NBTTagCompound rawChunk) {
		Map<BlockPos, NBTTagCompound> storage = new HashMap<>();
		NBTTagList tiles = rawChunk.getCompoundTag("Level").getTagList("TileEntities", 10);
		for (int index = 0; index < tiles.tagCount(); index++) {
			NBTTagCompound tile = tiles.getCompoundTagAt(index);
			if (isStorageTile(tile)) {
				storage.put(new BlockPos(tile.getInteger("x"), tile.getInteger("y"), tile.getInteger("z")), tile);
			}
		}
		return storage;
	}

	static boolean isStorageTile(NBTTagCompound tile) {
		String id = tile.getString("id");
		return "cfmCabinet".equals(id) || "cfmCabinetKitchen".equals(id) || "cfmWallCabinet".equals(id)
			|| "cfmBedsideCabinet".equals(id) || "cfmCrate".equals(id);
	}

	static void saveRestoredInventories(Chunk chunk) {
		for (TileEntity tile : chunk.getTileEntityMap().values()) {
			if (tile instanceof CabinetTile && ((CabinetTile)tile).hasRestoredItems()
					|| tile instanceof TileEntityBedsideCabinet && ((TileEntityBedsideCabinet)tile).hasRestoredItems()
					|| tile instanceof CrateTile && ((CrateTile)tile).hasRestoredItems()) {
				// TileEntity.markDirty would recursively load the chunk at this point.
				chunk.setModified(true);
				return;
			}
		}
	}

	static TileEntity prepareTile(Chunk chunk, BlockPos pos, IBlockState target, NBTTagCompound raw,
			Map<String, String> itemIds) {
		boolean bedside = target.getBlock() instanceof BedsideCabinet;
		boolean crate = target.getBlock() instanceof StorageCrate;
		if (!bedside && !crate && !(target.getBlock() instanceof CabinetBlock)) {
			return null;
		}

		NBTTagCompound source = raw;
		if (source == null) {
			TileEntity current = chunk.getTileEntityMap().get(pos);
			if (current != null) {
				source = current.writeToNBT(new NBTTagCompound());
			}
		}

		TileEntity destination = target.getBlock().createTileEntity(chunk.getWorld(), target);
		if (source != null) {
			if (crate || target.getBlock() instanceof HalfCabinet) {
				// Wall cabinets and crates already use Minecraft's Items list and Slot numbers.
				requireTile(source, crate ? "cfmCrate" : "cfmWallCabinet");
				NBTTagCompound data = source.copy();
				CfmChairMigration.rewriteItemStacks(data, itemIds);
				destination.readFromNBT(data);
			} else {
				destination.readFromNBT(transferInventory(source, bedside, itemIds));
			}
		}

		if (crate) {
			// A placed CFM crate has no front. Packed crates get a direction when placed as usual.
			((TileEntityCrate)destination).awaitFirstUse();
		}
		return destination;
	}

	static void migrateCrateItemTag(NBTTagCompound stack) {
		NBTTagCompound tag = stack.getCompoundTag("tag");
		if (!tag.hasKey("Items", 9) && !tag.hasKey("Sealed", 1)) {
			return;
		}

		// Packed CFM crates stored the inventory and seal directly on the item tag.
		NBTTagCompound tile = tag.getCompoundTag("BlockEntityTag");
		if (tag.hasKey("Items", 9)) {
			tile.setTag("Items", tag.getTag("Items"));
			tag.removeTag("Items");
		}
		if (tag.hasKey("Sealed", 1)) {
			tile.setBoolean("Sealed", tag.getBoolean("Sealed"));
			tag.removeTag("Sealed");
		}
		tag.setTag("BlockEntityTag", tile);
	}

	static NBTTagCompound transferInventory(NBTTagCompound source, boolean bedside, Map<String, String> itemIds) {
		if (bedside) {
			requireTile(source, "cfmBedsideCabinet");
		} else {
			requireTile(source, "cfmCabinet", "cfmCabinetKitchen");
		}

		NBTTagCompound data = source.copy();
		NBTTagList oldItems = data.getTagList("cabinetItems", 10);
		NBTTagList newItems = new NBTTagList();
		for (int index = 0; index < oldItems.tagCount(); index++) {
			NBTTagCompound stack = oldItems.getCompoundTagAt(index).copy();
			stack.setByte("Slot", stack.getByte("cabinetSlot"));
			stack.removeTag("cabinetSlot");
			CfmChairMigration.rewriteItemStacks(stack, itemIds);
			newItems.appendTag(stack);
		}

		data.removeTag("cabinetItems");
		// The CFM bedside cabinet had one nine-slot inventory. Keep its slot numbers in the upper drawer.
		String destination = bedside ? BedsideCabinet.DEFINITION.getDrawer("upper").getSavedItemsTag() : "Items";
		data.setTag(destination, newItems);
		return data;
	}

	private static void requireTile(NBTTagCompound source, String... allowedIds) {
		String id = source.getString("id");
		for (String allowed : allowedIds) {
			if (allowed.equals(id)) return;
		}

		throw new IllegalStateException("Unexpected CFM storage tile " + id
			+ " at " + source.getInteger("x") + "," + source.getInteger("y") + "," + source.getInteger("z"));
	}
}
