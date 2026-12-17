package zone.moddev.mc.ironagefurniture.api.tile;

import zone.moddev.mc.ironagefurniture.api.Blocks.ProduceRack;
import zone.moddev.mc.skysfurniturecore.api.storage.ProduceFurnitureTile;

public class TileEntityProduceFurniture extends ProduceFurnitureTile {
	public TileEntityProduceFurniture() { super(ProduceRack.DESIGN.getTrayCount()); }
}
