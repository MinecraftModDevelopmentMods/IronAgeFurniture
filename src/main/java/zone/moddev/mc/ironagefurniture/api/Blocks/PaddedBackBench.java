package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.entity.Seat;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityPaddedBench;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.seating.PaddedBackBenchBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Cushioned bench with a backrest and armrests; its colour is stored in the same tile format as the backless padded bench. */
public class PaddedBackBench extends PaddedBackBenchBlock {

	public static final SeatFrameDefinition FRAME = SeatFrameDefinition.builder()
		.seatWidthPixels(14)
		.seatTopHeightPixels(7)
		.crossRailBottomPixels(2)
		.backHeightAboveSeatPixels(9)
		.armHeightAboveSeatPixels(4)
		.armsOutsideSeat()
		.cushionThicknessPixels(1)
		.riderInsetPixels(4)
		.build();

	public static final SeatDefinition DESIGN = SeatDefinition.builder()
		.frame(FRAME)
		.entityFactory(Seat::new)
		.build();

	public PaddedBackBench(Material material, float resistance, float hardness) {
		super(material, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public SeatDefinition getSeatDefinition() {
		return DESIGN;
	}
	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityPaddedBench();
	}
}
