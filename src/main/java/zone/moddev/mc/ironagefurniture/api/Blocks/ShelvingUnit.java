package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityShelvingUnit;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.block.ShelvingUnitBlock;
import zone.moddev.mc.skysfurniturecore.api.surface.ShelfDisplayDefinition;
import zone.moddev.mc.skysfurniturecore.api.surface.ShelvingDefinition;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Half-depth shelving frame with two independently stocked display levels.
 * The display definition sets media capacities and available space; item descriptors supply layouts for the individual contents.
 */
public class ShelvingUnit extends ShelvingUnitBlock {

	public static final ShelvingDefinition DESIGN =
		ShelvingDefinition.builder()
			.depthPixels(8).boardThicknessPixels(1)
			.display(ShelfDisplayDefinition.builder()
				.bottlePickerTitleKey("gui.ironagefurniture.shelving.bottles")
				.books(5).records(10).mediaScale(0.84)
				.availableWidthPixels(13.6).availableDepthPixels(7.68).clearanceHeightPixels(6).itemScale(0.65)
				.bottlesAcross(4).bottleRows(2).bottleSpacingAcrossPixels(3.2).bottleRowSpacingPixels(3.52)
				.bottleWidthPixels(2.8).bottleHeightPixels(6).bottleScale(0.75).build())
			.level("lower").savedTag("LowerShelf").surfaceHeightPixels(1).add()
			.level("upper").savedTag("UpperShelf").surfaceHeightPixels(8.5).add()
			.appearance(FurnitureAppearance.builder()
				.woodTexture("#planks").frameTexture("#log").build())
			.build();

	@Override
	public ShelvingDefinition getShelvingDefinition() {
		return DESIGN;
	}

	public double getUpperShelfHeight() {
		return DESIGN.getLevels().get(1).getSurfaceHeight();
	}

	public ShelvingUnit(Material material, float resistance, float hardness) {
		super(material, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityShelvingUnit();
	}
}
