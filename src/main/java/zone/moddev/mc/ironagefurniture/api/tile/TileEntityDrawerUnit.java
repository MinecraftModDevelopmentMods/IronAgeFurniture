package zone.moddev.mc.ironagefurniture.api.tile;

import zone.moddev.mc.ironagefurniture.api.Blocks.DrawerUnit;
import zone.moddev.mc.skysfurniturecore.api.storage.JoinedStorageTile;

import net.minecraft.inventory.IInventory;

public class TileEntityDrawerUnit extends JoinedStorageTile {

	public TileEntityDrawerUnit() {
		super(DrawerUnit.DESIGN);
	}

	public IInventory getDrawer(boolean upper) {
		return this.getDrawer(upper ? "upper" : "lower");
	}

	public boolean isDrawerOpen(boolean upper) {
		return this.isDrawerOpen(upper ? "upper" : "lower");
	}
}
