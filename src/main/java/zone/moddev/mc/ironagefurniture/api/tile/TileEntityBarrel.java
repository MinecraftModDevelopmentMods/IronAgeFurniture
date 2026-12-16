package zone.moddev.mc.ironagefurniture.api.tile;

import zone.moddev.mc.ironagefurniture.api.Blocks.StorageBarrel;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageBarrelTile;
import zone.moddev.mc.skysfurniturecore.api.vessel.VesselDefinition;

public class TileEntityBarrel extends StorageBarrelTile {

	public TileEntityBarrel() {
		super(StorageBarrel.DESIGN);
	}

	protected TileEntityBarrel(int capacity) {
		super(VesselDefinition.builder()
			.fluidCapacityMb(capacity)
			.titleKey("container.ironagefurniture.barrel")
			.bulkStorageTitleKey("gui.ironagefurniture.bulk_barrel.title")
			.build());
	}
}
