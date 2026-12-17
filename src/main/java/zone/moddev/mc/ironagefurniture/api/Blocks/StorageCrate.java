package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityCrate;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.block.CrateBlock;
import zone.moddev.mc.skysfurniturecore.api.storage.ContainerDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.LabelDefinition;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Sealable crate with a sixteen-slot inventory; packing it stores its contents and label on the item. */
public class StorageCrate extends CrateBlock {

	public static final ContainerDefinition DESIGN = ContainerDefinition.builder("container.ironagefurniture.crate")
		.label(LabelDefinition.builder().heightPixels(6.5).distanceFromCentrePixels(6.75).scale(0.78).build())
		.inventoryRows(4)
		.inventoryColumns(4)
		.widthPixels(14).depthPixels(14).centreZPixels(8)
		.appearance(FurnitureAppearance.builder()
			.woodTexture("#planks")
			.frameTexture("#log")
			.build())
		.build();

	@Override
	public ContainerDefinition getContainerDefinition() {
		return DESIGN;
	}

	public StorageCrate() {
		super(Material.WOOD, 10, 1.5F);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityCrate();
	}
}
