package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityBarrel;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.block.HorizontalVesselBlock;
import zone.moddev.mc.skysfurniturecore.api.geometry.FurnitureBounds;
import zone.moddev.mc.skysfurniturecore.api.storage.FurnitureLabel;
import zone.moddev.mc.skysfurniturecore.api.storage.LabelDefinition;
import zone.moddev.mc.skysfurniturecore.api.vessel.VesselDefinition;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** The sideways barrel shares the fluid tile and capacity, but does not accept loose dry goods. */
public class SideBarrel extends HorizontalVesselBlock {

	public static final VesselDefinition DESIGN = VesselDefinition.builder()
		.titleKey("container.ironagefurniture.barrel")
		.bulkStorageTitleKey("gui.ironagefurniture.bulk_barrel.title")
		.label(LabelDefinition.builder().heightPixels(7.2).distanceFromCentrePixels(8).flankDistancePixels(8 - 1.92 + FurnitureLabel.BOARD.maxZ * 0.72 * 16).scale(0.72).build())
		.fluidCapacityBuckets(16).emptyStackLimit(16)
		.body(FurnitureBounds.builder().widthPixels(14).build())
		.appearance(FurnitureAppearance.builder()
			.woodTexture("#planks")
			.frameTexture("#log")
			.build())
		.build();

	public SideBarrel(Material materialIn, String name, float resistance, float hardness) {
		super(materialIn, name, resistance, hardness, DESIGN);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityBarrel();
	}
}
