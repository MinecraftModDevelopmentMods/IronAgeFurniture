package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.ironagefurniture.api.entity.Seat;
import zone.moddev.mc.skysfurniturecore.api.seating.ChairBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition;

import net.minecraft.block.material.Material;

public class TallStool extends ChairBlock {

	public static final SeatDefinition DESIGN = SeatDefinition.builder()
		.frame(SeatFrameDefinition.builder()
			.seatWidthPixels(10)
			.seatTopHeightPixels(13)
			.riderInsetPixels(3.4)
			.modelFacesSouth()
			.build())
		.entityFactory(Seat::new)
		.build();

	public TallStool(Material material, float resistance, float hardness) {
		super(material, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public SeatDefinition getSeatDefinition() {
		return DESIGN;
	}
}
