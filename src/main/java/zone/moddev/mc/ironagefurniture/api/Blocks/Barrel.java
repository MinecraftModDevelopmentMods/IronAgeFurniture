package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityBarrel;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.block.FurnitureBarrelBlock;
import zone.moddev.mc.skysfurniturecore.api.geometry.FurnitureBounds;
import zone.moddev.mc.skysfurniturecore.api.storage.LabelDefinition;
import zone.moddev.mc.skysfurniturecore.api.vessel.VesselDefinition;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** A fluid-only vessel; the craftable upright storage barrel opts into dry-goods storage separately. */
public class Barrel extends FurnitureBarrelBlock {

	public static final VesselDefinition DESIGN = VesselDefinition.builder()
		.titleKey("container.ironagefurniture.barrel")
		.bulkStorageTitleKey("gui.ironagefurniture.bulk_barrel.title")
		.label(LabelDefinition.builder().heightPixels(7.2).distanceFromCentrePixels(8).scale(0.72).build())
		.fluidCapacityBuckets(16).emptyStackLimit(16)
		.body(FurnitureBounds.builder().widthPixels(14).depthPixels(14).build())
		.build();

	public Barrel(Material material, String name, float resistance, float hardness) {
		super(material, name, resistance, hardness, DESIGN);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityBarrel();
	}
}
