package zone.moddev.mc.ironagefurniture.api.Blocks;

import static zone.moddev.mc.ironagefurniture.api.lighting.IafLighting.block;

import zone.moddev.mc.ironagefurniture.api.lighting.IafLightAppearance;
import zone.moddev.mc.ironagefurniture.api.lighting.IafLighting;
import zone.moddev.mc.ironagefurniture.api.lighting.LightVariant;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightAppearance;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition.Link;
import zone.moddev.mc.skysfurniturecore.api.lighting.SignalLampBlock;

import net.minecraft.block.material.Material;
import net.minecraft.util.ResourceLocation;

/**
 * Redstone-filled vial with a separate block registration for each brightness level.
 * Forge 1.10 uses the registered block's light value, so signal strength selects a block rather than a metadata value.
 */
public class LightSourceRed extends SignalLampBlock {

	private final LightDefinition lightDefinition;

	public LightSourceRed(Material materialIn, String name, float resistance, float hardness, int lightLevel) {
		super(materialIn, name, resistance, hardness, lightLevel);
		this.lightDefinition = this.createLightDefinition(lightLevel);
		this.setLightLevel(this.lightDefinition.getBrightness() / 15F);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	private LightDefinition createLightDefinition(int lightLevel) {
		return LightDefinition.builder().geometry(LightSourceGlowdust.GEOMETRY)
			.effectKey(new ResourceLocation("ironagefurniture", "block_floor_red"))
			.brightness(lightLevel)
			.contentCount(lightLevel)
			.link(Link.ITEM, () -> block(LightVariant.BLOCK_FLOOR_RED))
			.signalVariants(IafLighting::signalLamp)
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
