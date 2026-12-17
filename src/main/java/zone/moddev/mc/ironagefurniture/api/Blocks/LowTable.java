package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityDiningTable;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.block.LowTableBlock;
import zone.moddev.mc.skysfurniturecore.api.block.TableTile;
import zone.moddev.mc.skysfurniturecore.api.surface.TableDefinition;

import zone.moddev.mc.ironagefurniture.api.surface.TableAttachmentState;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceAttachmentStates;

import net.minecraft.block.material.Material;

/**
 * Low wooden table with a lower shelf and a surface for displayed items.
 * The table definition sets the display height; {@link TableAttachmentState} selects the built-in lamp and flower-pot models.
 */
public class LowTable extends LowTableBlock {

	public static final TableDefinition DESIGN = TableDefinition.builder().topWidthPixels(14).topHeightPixels(9).topThicknessPixels(2).cornerLegWidthPixels(2).legInsetPixels(2)
			.lowerShelfHeightPixels(4).lowerShelfInsetPixels(3).appearance(FurnitureAppearance.builder().woodTexture("#planks").frameTexture("#log").build()).build();

	@Override
	public TableDefinition getTableDefinition() {
		return DESIGN;
	}

	public LowTable(Material materialIn, String name, float resistance, float hardness) {
		super(materialIn, name, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	protected TableTile createTableTile() {
		return new TileEntityDiningTable();
	}

	@Override
	protected SurfaceAttachmentStates<?> getAttachmentStates() {
		return TableAttachmentState.STATES;
	}
}
