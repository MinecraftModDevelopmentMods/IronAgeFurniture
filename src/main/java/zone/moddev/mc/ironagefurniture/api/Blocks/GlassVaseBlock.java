package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityGlassVase;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.block.FlowerContainerBlock;
import zone.moddev.mc.skysfurniturecore.api.geometry.HollowVesselDefinition;
import zone.moddev.mc.skysfurniturecore.api.surface.FlowerContainerDefinition;
import zone.moddev.mc.skysfurniturecore.api.surface.PlantStemDefinition;
import zone.moddev.mc.skysfurniturecore.api.surface.PlantStemDefinition.Side;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Glass colour uses all sixteen metadata values; the flower is stored separately in the tile. */
public class GlassVaseBlock extends FlowerContainerBlock {

	public static final FlowerContainerDefinition DESIGN = FlowerContainerDefinition.builder()
		.vanillaDyeColours()
		.shape(HollowVesselDefinition.builder()
			.widthPixels(4.5)
			.heightPixels(6)
			.wallThicknessPixels(0.75)
			.panelOverlapPixels(0.25)
			.build())
		.displayScale(0.83F)
		.plantScale(0.56F)
		.flowerHeightPixels(6.4)
		.plantedWidthPixels(8.96)
		.plantedHeightPixels(10.88)
		.stem(PlantStemDefinition.builder()
			.widthPixels(0.384)
			.bottomPixels(2.24)
			.topPixels(6.4)
			.leaf(Side.LEFT)
				.bottomPixels(3.68).topPixels(4.64).reachFromCentrePixels(1.2).add()
			.leaf(Side.RIGHT)
				.bottomPixels(4.96).topPixels(5.92).reachFromCentrePixels(1.12).add()
			.build())
		.build();

	@Override
	public FlowerContainerDefinition getFlowerContainerDefinition() {
		return DESIGN;
	}

	public GlassVaseBlock(Material material, String name, float resistance, float hardness) {
		super(material, name, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityGlassVase();
	}
}
