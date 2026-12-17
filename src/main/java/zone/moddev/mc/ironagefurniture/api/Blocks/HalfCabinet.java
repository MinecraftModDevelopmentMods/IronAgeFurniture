package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityHalfCabinet;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.storage.ContainerDefinition;
import zone.moddev.mc.skysfurniturecore.api.block.CabinetBlock;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Half-depth cupboard with an eighteen-slot inventory and a usable display surface on top. */
public class HalfCabinet extends CabinetBlock {

	public static final ContainerDefinition DESIGN = ContainerDefinition.builder("container.ironagefurniture.half_cabinet")
		.inventoryRows(2)
		.depthPixels(8)
		.surfaceAtTop()
		.pairHorizontally()
		.pairVertically()
		.appearance(FurnitureAppearance.builder()
			.woodTexture("#planks")
			.frameTexture("#log")
			.build())
		.build();

	@Override
	public ContainerDefinition getContainerDefinition() {
		return DESIGN;
	}

	public HalfCabinet(Material materialIn, String name, float resistance, float hardness) {
		super(materialIn, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityHalfCabinet();
	}
}
