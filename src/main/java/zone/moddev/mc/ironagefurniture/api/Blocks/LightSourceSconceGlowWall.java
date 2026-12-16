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
import zone.moddev.mc.skysfurniturecore.api.lighting.WallSealedLightMountBlock;

import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.init.Items;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;

/** Wall-mounted glowstone holder; its vial and frame drop as separate items. */
public class LightSourceSconceGlowWall extends WallSealedLightMountBlock {

	static final LightGeometry GEOMETRY = LightGeometry.rotated(EnumFacing.EAST,
		FurnitureBounds.builder().widthPixels(6.5).centreXPixels(3.25).depthPixels(5).bottomPixels(5).heightPixels(6).build());

	private final LightDefinition lightDefinition;

	public LightSourceSconceGlowWall(Material materialIn, String name, float resistance, float hardness) {
		super(materialIn, name, resistance, Math.max(4.0F, hardness));
		this.setSoundType(SoundType.METAL);
		this.setHarvestLevel("pickaxe", 1);
		this.lightDefinition = this.createLightDefinition();
		this.setLightLevel(this.lightDefinition.getBrightness() / 15F);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	private LightDefinition createLightDefinition() {
		return LightDefinition.builder().geometry(GEOMETRY)
			.effectKey(new ResourceLocation("ironagefurniture", "sconce_wall_glow"))
			.brightness(14)
			.link(Link.ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.HOLDER_ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.EMPTY, () -> block(LightVariant.SCONCE_WALL_EMPTY))
			.link(Link.CONTENT, () -> block(LightVariant.BLOCK_FLOOR_GLOW))
			.link(Link.WALL, () -> block(LightVariant.SCONCE_WALL_GLOW))
			.holderItems(IafLighting::isHolder)
			.sourceItems(IafLighting::isLightSource)
			.ignoreItems(stack -> stack.getItem() == Items.WATER_BUCKET)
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
