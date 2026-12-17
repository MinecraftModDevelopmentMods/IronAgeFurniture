package zone.moddev.mc.ironagefurniture.api.Blocks;

import static zone.moddev.mc.ironagefurniture.api.lighting.IafLighting.block;

import zone.moddev.mc.ironagefurniture.api.lighting.IafLightAppearance;
import zone.moddev.mc.ironagefurniture.api.lighting.IafLighting;
import zone.moddev.mc.ironagefurniture.api.lighting.LightVariant;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.geometry.FurnitureBounds;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightAppearance;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition.Link;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightGeometry;
import zone.moddev.mc.skysfurniturecore.api.lighting.WallLightMountBlock;

import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;

/** Itemless wall form of the frame; placement and drops use the public floor-sconce item. */
public class LightHolderSconceWall extends WallLightMountBlock {

	static final LightGeometry GEOMETRY = LightGeometry.rotated(EnumFacing.EAST,
		FurnitureBounds.builder().widthPixels(5).centreXPixels(4).depthPixels(5).bottomPixels(9).heightPixels(1).build(),
		FurnitureBounds.builder().widthPixels(6.5).centreXPixels(3.25).depthPixels(5).bottomPixels(2).heightPixels(9).build());

	private final LightDefinition lightDefinition;

	public LightHolderSconceWall(Material materialIn, String name, float resistance, float hardness) {
		super(materialIn, name, resistance, Math.max(4.0F, hardness));
		this.setSoundType(SoundType.METAL);
		this.setHarvestLevel("pickaxe", 1);
		this.lightDefinition = this.createLightDefinition();
		this.setLightLevel(this.lightDefinition.getBrightness() / 15F);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	private LightDefinition createLightDefinition() {
		return LightDefinition.builder().geometry(GEOMETRY)
			.effectKey(new ResourceLocation("ironagefurniture", "sconce_wall_empty"))
			.brightness(0)
			.link(Link.ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.HOLDER_ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.EMPTY, () -> block(LightVariant.SCONCE_WALL_EMPTY))
			.link(Link.WALL, () -> block(LightVariant.SCONCE_WALL_EMPTY))
			.holderItems(IafLighting::isHolder)
			.insert(stack -> LightDefinition.matches(stack, Blocks.TORCH), () -> block(LightVariant.SCONCE_WALL_TORCH))
			.insert(stack -> LightDefinition.matches(stack, Blocks.REDSTONE_TORCH), () -> block(LightVariant.SCONCE_WALL_REDTORCH))
			.insert(stack -> LightDefinition.matches(stack, block(LightVariant.BLOCK_FLOOR_GLOW)), () -> block(LightVariant.SCONCE_WALL_GLOW))
			.insert(stack -> LightDefinition.matches(stack, block(LightVariant.BLOCK_FLOOR_LAVA)), () -> block(LightVariant.SCONCE_WALL_LAVA))
			.insert(stack -> LightDefinition.matches(stack, block(LightVariant.BLOCK_FLOOR_RED)), () -> block(LightVariant.SCONCE_WALL_RED))
			.insert(stack -> LightDefinition.matches(stack, block(LightVariant.CANDLE_FLOOR)), () -> block(LightVariant.SCONCE_WALL_CANDLE))
			.insert(stack -> LightDefinition.matches(stack, block(LightVariant.ROCK_SALT)), () -> block(LightVariant.SCONCE_WALL_ROCKSALT))
			.build();
	}

	@Override
	protected LightDefinition getLightDefinition() {
		return this.lightDefinition;
	}

	@Override
	protected LightAppearance getLightAppearance() {
		return IafLightAppearance.INSTANCE;
	}
}
