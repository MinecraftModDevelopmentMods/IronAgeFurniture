package zone.moddev.mc.ironagefurniture.api.tile;

import zone.moddev.mc.ironagefurniture.api.Blocks.ShelvingUnit;
import zone.moddev.mc.skysfurniturecore.api.storage.ShelvingUnitTile;

public class TileEntityShelvingUnit extends ShelvingUnitTile {

	public TileEntityShelvingUnit() {
		super(ShelvingUnit.DESIGN);
	}

	public ShelfLevel getLevel(boolean upper) {
		return this.getLevel(upper ? "upper" : "lower");
	}
}
