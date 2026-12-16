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
import zone.moddev.mc.skysfurniturecore.api.lighting.WallClusterLightMountBlock;

import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.init.Items;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;

/**
 * Wall sconce holding one to four candles.
 * Adding or removing candles selects another count variant; removing all candles leaves the empty wall frame.
 */
public class LightSourceSconceCandleWall extends WallClusterLightMountBlock {

	static final LightGeometry GEOMETRY = LightGeometry.rotated(EnumFacing.SOUTH,
		FurnitureBounds.builder().widthPixels(6).depthPixels(7).centreZPixels(3.5).bottomPixels(9).heightPixels(2).build());

	private final LightDefinition lightDefinition;

	public LightSourceSconceCandleWall(Material materialIn, String name, float resistance, float hardness, int candleCount) {
		super(materialIn, name, resistance, Math.max(4.0F, hardness));
		this.setSoundType(SoundType.METAL);
		this.setHarvestLevel("pickaxe", 1);
		this.lightDefinition = this.createLightDefinition(candleCount);
		this.setLightLevel(this.lightDefinition.getBrightness() / 15F);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	private LightDefinition createLightDefinition(int candleCount) {
		return LightDefinition.builder().geometry(GEOMETRY)
			.effectKey(new ResourceLocation("ironagefurniture", "sconce_wall_candle"))
			.brightness(11 + candleCount)
			.contentCount(candleCount)
			.link(Link.ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.HOLDER_ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.EMPTY, () -> block(LightVariant.SCONCE_WALL_EMPTY))
			.link(Link.CONTENT, () -> block(LightVariant.CANDLE_FLOOR))
			.link(Link.WALL, () -> IafLighting.wallCandles(candleCount, true))
			.link(Link.LIT, () -> IafLighting.wallCandles(candleCount, true))
			.link(Link.UNLIT, () -> IafLighting.wallCandles(candleCount, false))
			.countVariants(IafLighting::wallCandles)
			.wallCountVariants(IafLighting::wallCandles)
			.capacity(4)
			.holderItems(IafLighting::isHolder)
			.sourceItems(IafLighting::isLightSource)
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
