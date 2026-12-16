package zone.moddev.mc.ironagefurniture.api.Blocks;

import static zone.moddev.mc.ironagefurniture.api.lighting.IafLighting.block;

import zone.moddev.mc.ironagefurniture.api.lighting.IafLightAppearance;
import zone.moddev.mc.ironagefurniture.api.lighting.IafLighting;
import zone.moddev.mc.ironagefurniture.api.lighting.LightVariant;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightAppearance;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition.Link;
import zone.moddev.mc.skysfurniturecore.api.lighting.WallSignalLightMountBlock;

import net.minecraft.block.material.Material;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;

/** Wall-mounted redstone-vial sconce whose brightness follows power from its supporting wall. */
public class LightSourceSconceRedWall extends WallSignalLightMountBlock {

	private final LightDefinition lightDefinition;

	public LightSourceSconceRedWall(Material materialIn, String name, float resistance, float hardness, int lightLevel) {
		super(materialIn, name, resistance, Math.max(4.0F, hardness), lightLevel);
		this.lightDefinition = this.createLightDefinition(lightLevel);
		this.setLightLevel(this.lightDefinition.getBrightness() / 15F);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	private LightDefinition createLightDefinition(int lightLevel) {
		return LightDefinition.builder().geometry(LightSourceSconceGlowWall.GEOMETRY)
			.effectKey(new ResourceLocation("ironagefurniture", "sconce_wall_red"))
			.brightness(lightLevel)
			.contentCount(lightLevel)
			.link(Link.ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.HOLDER_ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.EMPTY, () -> block(LightVariant.SCONCE_WALL_EMPTY))
			.link(Link.CONTENT, () -> block(LightVariant.BLOCK_FLOOR_RED))
			.link(Link.WALL, () -> block(LightVariant.SCONCE_WALL_RED))
			.holderItems(IafLighting::isHolder)
			.sourceItems(IafLighting::isLightSource)
			.signalVariants(IafLighting::wallSignalLamp)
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
