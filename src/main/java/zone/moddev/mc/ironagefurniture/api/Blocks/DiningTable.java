package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityDiningTable;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.block.TableBlock;
import zone.moddev.mc.skysfurniturecore.api.block.TableTile;
import zone.moddev.mc.skysfurniturecore.api.surface.TableDefinition;

import net.minecraft.block.material.Material;

/** Matching tables share a continuous top; the tile also remembers edges explicitly separated by sneak-placement. */
public class DiningTable extends TableBlock {

	public static final TableDefinition DESIGN = TableDefinition.builder()
		.topWidthPixels(14)
		.topHeightPixels(16)
		.topThicknessPixels(3)
		.cornerLegWidthPixels(2)
		.legInsetPixels(2)
		.appearance(FurnitureAppearance.builder()
			.woodTexture("#planks")
			.frameTexture("#log")
			.build())
		.build();

	@Override
	public TableDefinition getTableDefinition() {
		return DESIGN;
	}

	public DiningTable(Material material, float resistance, float hardness) {
		super(material, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	protected TableTile createTableTile() {
		return new TileEntityDiningTable();
	}
}
