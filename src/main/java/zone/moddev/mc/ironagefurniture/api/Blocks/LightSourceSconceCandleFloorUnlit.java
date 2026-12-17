package zone.moddev.mc.ironagefurniture.api.Blocks;

import static zone.moddev.mc.ironagefurniture.api.lighting.IafLighting.block;

import zone.moddev.mc.ironagefurniture.api.lighting.IafLightAppearance;
import zone.moddev.mc.ironagefurniture.api.lighting.IafLighting;
import zone.moddev.mc.ironagefurniture.api.lighting.LightVariant;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightAppearance;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition.Link;
import zone.moddev.mc.skysfurniturecore.api.lighting.ClusterLightMountBlock;

import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;

/**
 * Extinguished standing sconce, registered once for each candle count.
 * A held candle acts as an igniter here; the lit form handles adding or removing candles.
 */
public class LightSourceSconceCandleFloorUnlit extends ClusterLightMountBlock {

	private final LightDefinition lightDefinition;

	public LightSourceSconceCandleFloorUnlit(Material materialIn, String name, float resistance, float hardness, int candleCount) {
		super(materialIn, name, resistance, Math.max(4.0F, hardness));
		this.setSoundType(SoundType.METAL);
		this.setHarvestLevel("pickaxe", 1);
		this.lightDefinition = this.createLightDefinition(candleCount);
		this.setLightLevel(this.lightDefinition.getBrightness() / 15F);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	private LightDefinition createLightDefinition(int candleCount) {
		return LightDefinition.builder().geometry(LightSourceSconceCandleFloor.GEOMETRY)
			.effectKey(new ResourceLocation("ironagefurniture", "sconce_floor_candle_unlit"))
			.brightness(0)
			.contentCount(candleCount)
			.link(Link.ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.HOLDER_ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.EMPTY, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.CONTENT, () -> block(LightVariant.CANDLE_FLOOR))
			.link(Link.WALL, () -> IafLighting.wallCandles(candleCount, false))
			.link(Link.LIT, () -> IafLighting.floorCandles(candleCount, true))
			.link(Link.UNLIT, () -> IafLighting.floorCandles(candleCount, false))
			.countVariants(IafLighting::floorCandles)
			.wallCountVariants(IafLighting::wallCandles)
			.capacity(4)
			.holderItems(IafLighting::isHolder)
			.sourceItems(IafLighting::isLightSource)
			.useItem(IafLighting::isFlameIgniter, Link.LIT)
			.useTool(stack -> stack.getItem() == Items.FLINT_AND_STEEL, Link.LIT, 1)
			.poweredTransition(Link.LIT, 2)
			.useItem(stack -> stack.getItem() == Items.WATER_BUCKET, Link.UNLIT)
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
