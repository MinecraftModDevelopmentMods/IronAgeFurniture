package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.entity.Seat;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.seating.BenchBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition;

import net.minecraft.block.material.Material;

/**
 * Backless wooden bench with a slatted seat.
 * {@link #FRAME} supplies both the generated model dimensions and the seating geometry.
 */
public class Bench extends BenchBlock {

	public static final SeatFrameDefinition FRAME = SeatFrameDefinition.builder()
		.seatWidthPixels(16)
		.seatDepthPixels(14)
		.seatTopHeightPixels(7)
		.crossRailBottomPixels(2)
		.seatSlats(3)
		.slatGapPixels(1)
		.build();

	public static final SeatDefinition DESIGN = SeatDefinition.builder()
		.frame(FRAME)
		.entityFactory(Seat::new)
		.build();

	public Bench(Material material, float resistance, float hardness) {
		super(material, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public SeatDefinition getSeatDefinition() {
		return DESIGN;
	}
}
