package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.ironagefurniture.api.Enumerations.CanopyBedPart;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityUpholstery;
import zone.moddev.mc.skysfurniturecore.api.bedding.BedDefinition;
import zone.moddev.mc.skysfurniturecore.api.bedding.BedFrameDefinition;
import zone.moddev.mc.skysfurniturecore.api.bedding.BedStateDefinition;
import zone.moddev.mc.skysfurniturecore.api.bedding.MultipartBedBlock;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Single-width canopy bed with lower and upper parts at both foot and head; part and facing share one block's metadata. */
public class SingleCanopyBed extends MultipartBedBlock {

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

	public SingleCanopyBed(Material material, float resistance, float hardness) {
		super(material, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);

		this.bed = BedDefinition.builder().frame(FRAME).root("0_foot_lower").itemBlock(() -> this)
			.column("0")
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
