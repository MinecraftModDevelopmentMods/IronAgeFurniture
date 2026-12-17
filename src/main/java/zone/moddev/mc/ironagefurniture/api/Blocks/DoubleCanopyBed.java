package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.ironagefurniture.api.Enumerations.CanopyBedPart;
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
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/**
 * Double-width canopy bed made from two columns of four parts.
 * Facing and part consume all four metadata bits, so the right column uses a separate itemless block managed by the bed definition.
 */
public class DoubleCanopyBed extends MultipartBedBlock {

	public static final PropertyEnum<CanopyBedPart> PART = PropertyEnum.create("part", CanopyBedPart.class);

	public static final BedFrameDefinition FRAME = BedFrameDefinition.builder()
		.widthPixels(16)
		.mattressBottomPixels(5)
		.mattressThicknessPixels(3)
		.pillowThicknessPixels(2)
		.canopyThicknessPixels(3)
		.build();

	static final BedStateDefinition STATES = BedStateDefinition.builder()
		.parts(PART)
		.build();

	private final BedDefinition bed;

	public DoubleCanopyBed(Material material, float resistance, float hardness, ResourceLocation rightHalfId) {
		super(material, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);

		this.bed = BedDefinition.builder(this).frame(FRAME).root("0_foot_lower")
			.hiddenBlock("right", rightHalfId)
			.column("0").widthPart(WidthPart.LEFT)
				.foot(() -> this.getDefaultState().withProperty(PART, CanopyBedPart.FOOT_LOWER))
				.head(() -> this.getDefaultState().withProperty(PART, CanopyBedPart.HEAD_LOWER))
				.upperFoot(() -> this.getDefaultState().withProperty(PART, CanopyBedPart.FOOT_UPPER))
				.upperHead(() -> this.getDefaultState().withProperty(PART, CanopyBedPart.HEAD_UPPER))
				.add()
			.column("1").rightBlocks(1).widthPart(WidthPart.RIGHT).hiddenBlock("right")
				.foot(() -> this.getDefaultState().withProperty(PART, CanopyBedPart.FOOT_LOWER))
				.head(() -> this.getDefaultState().withProperty(PART, CanopyBedPart.HEAD_LOWER))
				.upperFoot(() -> this.getDefaultState().withProperty(PART, CanopyBedPart.FOOT_UPPER))
				.upperHead(() -> this.getDefaultState().withProperty(PART, CanopyBedPart.HEAD_UPPER))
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
