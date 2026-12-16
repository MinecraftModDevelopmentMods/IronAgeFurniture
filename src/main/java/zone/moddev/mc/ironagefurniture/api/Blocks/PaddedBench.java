package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.entity.Seat;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityPaddedBench;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.seating.PaddedBenchBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Backless cushioned bench; cushion colour is tile data, while facing and joins use block metadata. */
public class PaddedBench extends PaddedBenchBlock {

	public static final SeatFrameDefinition FRAME = SeatFrameDefinition.builder()
		.seatWidthPixels(16)
		.seatDepthPixels(14)
		.seatTopHeightPixels(7)
		.crossRailBottomPixels(2)
		.cushionThicknessPixels(1)
		.riderInsetPixels(4)
		.build();

	public static final SeatDefinition DESIGN = SeatDefinition.builder()
		.frame(FRAME)
		.entityFactory(Seat::new)
		.build();

	public PaddedBench(Material material, float resistance, float hardness) {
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
