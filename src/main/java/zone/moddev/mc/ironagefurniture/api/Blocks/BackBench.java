package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.entity.Seat;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.seating.BackBenchBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition;

import net.minecraft.block.material.Material;

/** Wooden bench with a backrest and outer armrests; joined sections form a continuous seat. */
public class BackBench extends BackBenchBlock {

	public static final SeatFrameDefinition FRAME = SeatFrameDefinition.builder()
		.seatWidthPixels(14)
		.seatTopHeightPixels(7)
		.crossRailBottomPixels(2)
		.backHeightAboveSeatPixels(9)
		.armHeightAboveSeatPixels(4)
		.armsOutsideSeat()
		.build();

	public static final SeatDefinition DESIGN = SeatDefinition.builder()
		.frame(FRAME)
		.entityFactory(Seat::new)
		.build();

	public BackBench(Material material, float resistance, float hardness) {
		super(material, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public SeatDefinition getSeatDefinition() {
		return DESIGN;
	}
}
