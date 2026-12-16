package zone.moddev.mc.ironagefurniture.api.Blocks;

import static zone.moddev.mc.ironagefurniture.api.lighting.IafLighting.block;

import zone.moddev.mc.ironagefurniture.api.lighting.IafLightAppearance;
import zone.moddev.mc.ironagefurniture.api.lighting.IafLighting;
import zone.moddev.mc.ironagefurniture.api.lighting.LightVariant;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.lighting.ExternalLampSconceFloorBlock;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightAppearance;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition.Link;

import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;

/** Standing sconce for Mineralogy's rock-salt lamp; registered only when that lamp is available. */
public class LightSourceSconceRockSaltFloor extends ExternalLampSconceFloorBlock {

	private final LightDefinition lightDefinition;

	public LightSourceSconceRockSaltFloor(Material materialIn, String name, float resistance, float hardness) {
		super(materialIn, name, resistance, Math.max(4.0F, hardness));
		this.setSoundType(SoundType.METAL);
		this.setHarvestLevel("pickaxe", 1);
		this.lightDefinition = this.createLightDefinition();
		this.setLightLevel(this.lightDefinition.getBrightness() / 15F);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	private LightDefinition createLightDefinition() {
		return LightDefinition.builder().geometry(LightSourceSconceGlowFloor.GEOMETRY)
			.effectKey(new ResourceLocation("ironagefurniture", "sconce_floor_rocksalt"))
			.brightness(15)
			.link(Link.ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.HOLDER_ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.EMPTY, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.CONTENT, () -> block(LightVariant.ROCK_SALT))
			.link(Link.WALL, () -> block(LightVariant.SCONCE_WALL_ROCKSALT))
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
