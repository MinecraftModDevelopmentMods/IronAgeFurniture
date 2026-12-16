package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.entity.Seat;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityStorageBench;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.block.StorageBenchBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.ContainerDefinition;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Clicks below the seat open storage; clicks on the seat keep the normal sitting interaction. */
public class StorageBench extends StorageBenchBlock {

	public static final ContainerDefinition STORAGE = ContainerDefinition.builder("container.ironagefurniture.storage_bench")
		.inventoryRows(3)
		.widthPixels(14).depthPixels(14).centreZPixels(8).heightPixels(8)
		.accessBottomPixels(2).accessHeightPixels(5)
		.pairHorizontally().pairedTitleKey("container.ironagefurniture.double_storage_bench")
		.appearance(FurnitureAppearance.builder()
			.woodTexture("#planks")
			.frameTexture("#log")
			.build())
		.build();

	public static final SeatDefinition SEAT = SeatDefinition.builder()
		.outline(STORAGE.getBody()).cushionThicknessPixels(1).entityFactory(Seat::new).build();

	@Override
	public ContainerDefinition getContainerDefinition() {
		return STORAGE;
	}

	@Override
	public SeatDefinition getSeatDefinition() {
		return SEAT;
	}

	public StorageBench(String name) {
		super(Material.WOOD, 10, 1.5F);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityStorageBench();
	}

}
