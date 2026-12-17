package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.entity.Seat;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.block.DiningChairBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition.BackAlignment;

import net.minecraft.block.material.Material;

public class DiningChair extends DiningChairBlock {

	public static final SeatFrameDefinition FRAME = SeatFrameDefinition.builder()
		.seatWidthPixels(12)
		.seatDepthPixels(14)
		.seatTopHeightPixels(8)
		.centreZPixels(9)
		.backHeightAboveSeatPixels(17)
		.backThicknessPixels(2)
		.backWidthPixels(14)
		.backAlignment(BackAlignment.INSIDE)
		.riderInsetPixels(3.2)
		.modelFacesSouth()
		.build();

	public static final SeatDefinition DESIGN = SeatDefinition.builder()
		.frame(FRAME)
		.tuckDistancePixels(10)
		.entityFactory(Seat::new)
		.build();

	public DiningChair(Material material, String name, float resistance, float hardness) {
		super(material, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public SeatDefinition getSeatDefinition() {
		return DESIGN;
	}
}
