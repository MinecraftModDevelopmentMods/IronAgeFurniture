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
 * Half-depth unit with two nine-slot drawers.
 * Full- and half-depth units share the upper/lower inventory format; this definition sets the shallower fronts and opening distance.
 */
public class HalfDrawerUnit extends JoinedStorageBlock {

	public static final StorageDefinition DESIGN = StorageDefinition.builder()
		.interiorDepthPixels(8)
		.interiorFrontPixels(8)
		.drawerTravelPixels(3)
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

	public HalfDrawerUnit() {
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
