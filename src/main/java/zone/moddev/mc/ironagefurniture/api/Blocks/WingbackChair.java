package zone.moddev.mc.ironagefurniture.api.Blocks;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.ironagefurniture.api.entity.Seat;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityUpholstery;
import zone.moddev.mc.skysfurniturecore.api.seating.MultiPartChairBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.UpholsteredSeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.BackrestDefinition;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.World;
import net.minecraft.util.math.AxisAlignedBB;

public class WingbackChair extends MultiPartChairBlock<WingbackChair.Part> {

	public enum Part implements IStringSerializable {
		LOWER(0),
		// Middle is a saved part value even though this chair's placement uses only lower and upper parts.
		MIDDLE(1),
		UPPER(1);

		private final int height;

		Part(int height) {
			this.height = height;
		}

		@Override
		public String getName() {
			return this.name().toLowerCase(java.util.Locale.ROOT);
		}

		@Override
		public String toString() {
			return this.getName();
		}
	}

	public static final PropertyEnum<Part> PART = PropertyEnum.create("part", Part.class);

	public static final UpholsteredSeatDefinition FRAME = UpholsteredSeatDefinition.builder()
		.seatWidthPixels(14)
		.seatDepthPixels(13)
		.seatTopHeightPixels(8)
		.centreZPixels(8.5)
		.armWidthPixels(2)
		.armHeightAboveSeatPixels(5)
		.backHeightAboveSeatPixels(8)
		.riderInsetPixels(3.2)
		.build();

	public static final SeatDefinition SEAT = SeatDefinition.builder()
		.outline(FRAME.getOutline())
		.seatHeightPixels(FRAME.getSittingHeight() * 16)
		.entityFactory(Seat::new)
		.collision(FRAME.getCollisionBoxes())
		.build();

	private static final List<Part> PARTS = Collections.unmodifiableList(Arrays.asList(Part.LOWER, Part.UPPER));

	public static final BackrestDefinition UPPER = BackrestDefinition.builder()
		.heightPixels(12)
		.depthPixels(8)
		.build();

	public WingbackChair(Material materialIn, String name, float resistance, float hardness) {
		super(materialIn, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	protected List<Part> getChairParts() {
		return PARTS;
	}

	@Override
	protected AxisAlignedBB getUpperPartBoundingBox(Part part) {
		return UPPER.getOutline();
	}

	@Override
	protected AxisAlignedBB[] getUpperPartCollisionBoxes(Part part) {
		return UPPER.getCollisionBoxes();
	}

	@Override
	protected PropertyEnum<Part> getChairPartProperty() {
		return PART;
	}

	@Override
	public SeatDefinition getSeatDefinition() {
		return SEAT;
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityUpholstery();
	}

	@Override
	protected int getPartOffset(Part part) {
		return part.height;
	}
}
