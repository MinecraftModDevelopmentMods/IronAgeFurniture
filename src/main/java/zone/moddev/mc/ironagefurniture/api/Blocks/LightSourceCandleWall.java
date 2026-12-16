package zone.moddev.mc.ironagefurniture.api.Blocks;

import static zone.moddev.mc.ironagefurniture.api.lighting.IafLighting.block;

import zone.moddev.mc.ironagefurniture.api.lighting.LightVariant;
import zone.moddev.mc.skysfurniturecore.api.block.LampBlock.Mount;
import zone.moddev.mc.skysfurniturecore.api.geometry.FurnitureBounds;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition.Link;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightGeometry;

import net.minecraft.block.material.Material;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;

/**
 * Side-mounted form of the standalone candle.
 * It uses the standing candle's inventory item, with a wall bracket and wall-specific lit/unlit links.
 */
public class LightSourceCandleWall extends LightSourceCandleFloor {

	static final LightGeometry GEOMETRY = LightGeometry.rotated(EnumFacing.SOUTH,
		FurnitureBounds.builder().widthPixels(5).centreXPixels(7.5).depthPixels(4).centreZPixels(2).bottomPixels(5).heightPixels(5).build());

	public LightSourceCandleWall(Material material, String name, float resistance, float hardness) {
		super(material, name, resistance, hardness);
	}

	@Override
	protected LightDefinition.Builder defineLight() {
		return super.defineLight().geometry(GEOMETRY).mount(Mount.WALL)
			.effectKey(new ResourceLocation("ironagefurniture", "candle_wall"))
			.link(Link.WALL, () -> block(LightVariant.CANDLE_WALL))
			.link(Link.LIT, () -> block(LightVariant.CANDLE_WALL))
			.link(Link.UNLIT, () -> block(LightVariant.CANDLE_WALL_UNLIT));
	}
}
