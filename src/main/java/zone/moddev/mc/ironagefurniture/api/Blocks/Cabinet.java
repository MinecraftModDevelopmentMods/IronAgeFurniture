package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityCabinet;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.block.CabinetBlock;
import zone.moddev.mc.skysfurniturecore.api.storage.ContainerDefinition;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Full-depth cabinets can join horizontally or vertically while keeping each block's saved inventory separate. */
public class Cabinet extends CabinetBlock {

	public static final ContainerDefinition DESIGN = ContainerDefinition.builder("container.ironagefurniture.cabinet")
		.inventoryRows(3)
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

	public Cabinet(Material materialIn, float resistance, float hardness) {
		super(materialIn, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityCabinet();
	}
}
