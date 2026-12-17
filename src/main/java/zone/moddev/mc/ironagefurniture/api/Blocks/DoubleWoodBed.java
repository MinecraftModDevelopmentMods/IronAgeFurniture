package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.ironagefurniture.api.Enumerations.WoodBedPart;
import zone.moddev.mc.ironagefurniture.api.Enumerations.WoodBedSide;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityUpholstery;
import zone.moddev.mc.skysfurniturecore.api.bedding.BedDefinition;
import zone.moddev.mc.skysfurniturecore.api.bedding.BedFrameDefinition;
import zone.moddev.mc.skysfurniturecore.api.bedding.BedFrameDefinition.WidthPart;
import zone.moddev.mc.skysfurniturecore.api.bedding.BedStateDefinition;
import zone.moddev.mc.skysfurniturecore.api.bedding.MultipartBedBlock;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Double-width wooden bed; facing, foot/head and left/right occupy the four metadata bits of a single block registration. */
public class DoubleWoodBed extends MultipartBedBlock {

	public static final PropertyEnum<WoodBedPart> PART = PropertyEnum.create("part", WoodBedPart.class);
	public static final PropertyEnum<WoodBedSide> SIDE = PropertyEnum.create("side", WoodBedSide.class);

	public static final BedFrameDefinition FRAME = BedFrameDefinition.builder()
		.widthPixels(16)
		.mattressBottomPixels(5)
		.mattressThicknessPixels(3)
		.pillowThicknessPixels(2)
		.build();

	static final BedStateDefinition STATES = BedStateDefinition.builder()
		.parts(PART).sides(SIDE)
		.build();

	private final BedDefinition bed;

	public DoubleWoodBed(Material material, float resistance, float hardness) {
		super(material, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);

		this.bed = BedDefinition.builder().frame(FRAME).root("left_foot").itemBlock(() -> this)
			.column("left").widthPart(WidthPart.LEFT)
				.foot(() -> this.getDefaultState().withProperty(PART, WoodBedPart.FOOT).withProperty(SIDE, WoodBedSide.LEFT))
				.head(() -> this.getDefaultState().withProperty(PART, WoodBedPart.HEAD).withProperty(SIDE, WoodBedSide.LEFT))
				.add()
			.column("right").rightBlocks(1).widthPart(WidthPart.RIGHT)
				.foot(() -> this.getDefaultState().withProperty(PART, WoodBedPart.FOOT).withProperty(SIDE, WoodBedSide.RIGHT))
				.head(() -> this.getDefaultState().withProperty(PART, WoodBedPart.HEAD).withProperty(SIDE, WoodBedSide.RIGHT))
				.add()
			.build();
	}

	@Override
	protected BedStateDefinition getBedStateDefinition() {
		return STATES;
	}

	@Override
	public BedDefinition getBedDefinition() {
		return this.bed;
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityUpholstery();
	}
}
