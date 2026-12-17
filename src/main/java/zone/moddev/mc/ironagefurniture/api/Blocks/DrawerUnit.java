package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityDrawerUnit;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.block.JoinedStorageBlock;
import zone.moddev.mc.skysfurniturecore.api.geometry.FurnitureBounds;
import zone.moddev.mc.skysfurniturecore.api.storage.DrawerDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageDefinition;

import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Full-depth unit with two drawers that can join matching neighbouring drawers.
 * Joined inventories are views over each block's contents, not a second copy of the stored items.
 */
public class DrawerUnit extends JoinedStorageBlock {

	public static final StorageDefinition DESIGN = StorageDefinition.builder()
		.interiorDepthPixels(16)
		.interiorFrontPixels(16)
		.drawerTravelPixels(6)
		.appearance(FurnitureAppearance.builder()
			.woodTexture("#planks")
			.frameTexture("#log")
			.build())
		.drawer(DrawerDefinition.builder("upper")
			.titleKey("container.ironagefurniture.upper_drawer")
			.inventoryRows(1)
			.frontWidthPixels(13.75)
			.frontBottomPixels(9.125)
			.frontHeightPixels(5.75)
			.interactionBounds(FurnitureBounds.builder().heightPixels(8).bottomPixels(8).build())
			.savedItemsTag("UpperItems").openStateTag("UpperOpen").build())
		.drawer(DrawerDefinition.builder("lower")
			.titleKey("container.ironagefurniture.lower_drawer")
			.inventoryRows(1)
			.frontWidthPixels(13.75)
			.frontBottomPixels(1.125)
			.frontHeightPixels(5.75)
			.interactionBounds(FurnitureBounds.builder().heightPixels(8).build())
			.savedItemsTag("LowerItems").openStateTag("LowerOpen").build())
		.build();

	public DrawerUnit() {
		super(Material.WOOD, 10, 1.5F);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
		this.setSoundType(SoundType.WOOD);
		this.setHarvestLevel("axe", 0);
	}

	@Override
	protected StorageDefinition getStorageDefinition() {
		return DESIGN;
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityDrawerUnit();
	}
}
