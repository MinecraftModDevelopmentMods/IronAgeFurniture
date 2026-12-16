package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.entity.Seat;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.seating.ChairBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition.BackAlignment;

import net.minecraft.block.material.Material;


public class Chair extends ChairBlock {

	public static final SeatFrameDefinition FRAME = SeatFrameDefinition.builder()
		.seatWidthPixels(14)
		.seatDepthPixels(12)
		.seatTopHeightPixels(8)
		.backHeightAboveSeatPixels(20)
		.backThicknessPixels(2)
		.backAlignment(BackAlignment.CENTRED)
		.armHeightAboveSeatPixels(5)
		.armWidthPixels(2)
		.armFrontOverhangPixels(2)
		.riderInsetPixels(3.2)
		.modelFacesSouth()
		.build();

	public static final SeatDefinition DESIGN = SeatDefinition.builder()
		.frame(FRAME)
		.entityFactory(Seat::new)
		.build();

	private final SeatDefinition seat;

	protected Chair(Material material, float resistance, float hardness, SeatDefinition seat) {
		super(material, resistance, hardness);
		this.seat = seat;
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	public Chair(Material material, String name, float resistance, double seatHeight, float hardness) {
		this(material, resistance, hardness, SeatDefinition.builder()
			.frame(FRAME)
			.seatHeightPixels(seatHeight * 16)
			.entityFactory(Seat::new)
			.build());
	}

	public Chair(Material material, String name, float resistance, float hardness) {
		this(material, resistance, hardness, DESIGN);
	}

	@Override
	public SeatDefinition getSeatDefinition() {
		return this.seat;
	}
}
