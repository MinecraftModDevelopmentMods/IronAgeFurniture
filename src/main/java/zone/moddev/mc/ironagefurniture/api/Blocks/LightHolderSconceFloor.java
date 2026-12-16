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
import zone.moddev.mc.skysfurniturecore.api.lighting.LightMountBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.HorizontalFurnitureBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.Rotation;

import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;

/**
 * Empty standing sconce and inventory representation of the metal frame.
 * Wall-mounted and filled forms have no inventory items of their own; their frame drops use this block's item.
 */
public class LightHolderSconceFloor extends LightMountBlock {

	static final LightGeometry GEOMETRY = createGeometry();

	private final LightDefinition lightDefinition;

	public LightHolderSconceFloor(Material materialIn, String name, float resistance, float hardness) {
		super(materialIn, name, resistance, Math.max(4.0F, hardness));
		this.setSoundType(SoundType.METAL);
		this.setHarvestLevel("pickaxe", 1);
		this.lightDefinition = this.createLightDefinition();
		this.setLightLevel(this.lightDefinition.getBrightness() / 15F);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	private LightDefinition createLightDefinition() {
		return LightDefinition.builder().geometry(GEOMETRY)
			.effectKey(new ResourceLocation("ironagefurniture", "sconce_floor_empty"))
			.brightness(0)
			.link(Link.ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.HOLDER_ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.EMPTY, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.WALL, () -> block(LightVariant.SCONCE_WALL_EMPTY))
			.holderItems(IafLighting::isHolder)
			.insert(stack -> LightDefinition.matches(stack, Blocks.TORCH), () -> block(LightVariant.SCONCE_FLOOR_TORCH))
			.insert(stack -> LightDefinition.matches(stack, Blocks.REDSTONE_TORCH), () -> block(LightVariant.SCONCE_FLOOR_REDTORCH))
			.insert(stack -> LightDefinition.matches(stack, block(LightVariant.BLOCK_FLOOR_GLOW)), () -> block(LightVariant.SCONCE_FLOOR_GLOW))
			.insert(stack -> LightDefinition.matches(stack, block(LightVariant.BLOCK_FLOOR_LAVA)), () -> block(LightVariant.SCONCE_FLOOR_LAVA))
			.insert(stack -> LightDefinition.matches(stack, block(LightVariant.BLOCK_FLOOR_RED)), () -> block(LightVariant.SCONCE_FLOOR_RED))
			.insert(stack -> LightDefinition.matches(stack, block(LightVariant.CANDLE_FLOOR)), () -> block(LightVariant.SCONCE_FLOOR_CANDLE))
			.insert(stack -> LightDefinition.matches(stack, block(LightVariant.ROCK_SALT)), () -> block(LightVariant.SCONCE_FLOOR_ROCKSALT))
			.build();
	}

	private static LightGeometry createGeometry() {
		AxisAlignedBB outline = FurnitureBounds.builder().widthPixels(5).depthPixels(5).heightPixels(9).build();
		AxisAlignedBB ring = FurnitureBounds.builder().widthPixels(5).depthPixels(5).bottomPixels(8).heightPixels(1).build();
		AxisAlignedBB stand = FurnitureBounds.builder().widthPixels(1).depthPixels(3).centreZPixels(7).heightPixels(8).build();
		LightGeometry.Builder geometry = LightGeometry.builder();
		for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
			Rotation turn = facing == EnumFacing.NORTH ? Rotation.Ninty : facing == EnumFacing.SOUTH ? Rotation.OneEighty
				: facing == EnumFacing.WEST ? Rotation.TwoSeventy : null;
			// The stand and ring collide separately, leaving the space inside the selection outline open.
			geometry.facing(facing).outline(outline).collision(turn == null ? stand : HorizontalFurnitureBlock.RotateBB(turn, stand),
				turn == null ? ring : HorizontalFurnitureBlock.RotateBB(turn, ring)).add();
		}
		return geometry.build();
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
