package zone.moddev.mc.ironagefurniture.api.tile;

import zone.moddev.mc.ironagefurniture.api.Blocks.StorageExampleWardrobe;
import zone.moddev.mc.skysfurniturecore.api.storage.GridStorageTile;

public final class TileEntityStorageExample extends GridStorageTile {

	public TileEntityStorageExample() {
		super(StorageExampleWardrobe.Design.LAYOUT);
	}
}
