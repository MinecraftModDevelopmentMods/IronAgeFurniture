package zone.moddev.mc.ironagefurniture.api.Blocks;

import static zone.moddev.mc.ironagefurniture.api.lighting.IafLighting.block;

import zone.moddev.mc.ironagefurniture.api.lighting.LightVariant;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.block.LampBlock.Mount;
import zone.moddev.mc.skysfurniturecore.api.geometry.FurnitureBounds;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition.Link;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightGeometry;
import zone.moddev.mc.skysfurniturecore.api.lighting.SupportedLightBlock;

import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.init.Items;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;

/**
 * Standalone candle and base definition for its wall-mounted and extinguished forms.
 * Subclasses override the mount, geometry and links in {@link #defineLight()}.
 */
public class LightSourceCandleFloor extends SupportedLightBlock {

	static final LightGeometry GEOMETRY = LightGeometry.rotated(EnumFacing.NORTH,
		FurnitureBounds.builder().widthPixels(5).centreXPixels(6.5).depthPixels(7).centreZPixels(7.5).heightPixels(3).build());

	private final LightDefinition lightDefinition;

	public LightSourceCandleFloor(Material material, String name, float resistance, float hardness) {
		super(material, resistance, hardness);
		this.setSoundType(SoundType.CLOTH);
		this.lightDefinition = this.defineLight().build();
		this.setLightLevel(this.lightDefinition.getBrightness() / 15F);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	protected LightDefinition.Builder defineLight() {
		return LightDefinition.builder().geometry(GEOMETRY)
			.mount(Mount.FLOOR).brightness(12)
			.effectKey(new ResourceLocation("ironagefurniture", "candle_floor"))
			.link(Link.ITEM, () -> block(LightVariant.CANDLE_FLOOR))
			.link(Link.WALL, () -> block(LightVariant.CANDLE_WALL))
			.link(Link.LIT, () -> block(LightVariant.CANDLE_FLOOR))
			.link(Link.UNLIT, () -> block(LightVariant.CANDLE_FLOOR_UNLIT))
			.useItem(stack -> stack.getItem() == Items.WATER_BUCKET, Link.UNLIT);
	}

	@Override
	protected LightDefinition getLightDefinition() {
		return this.lightDefinition;
	}
}
