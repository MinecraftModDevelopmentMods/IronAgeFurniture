package zone.moddev.mc.ironagefurniture.api.Blocks;

import static zone.moddev.mc.ironagefurniture.api.lighting.IafLighting.block;

import zone.moddev.mc.ironagefurniture.api.lighting.IafLighting;
import zone.moddev.mc.ironagefurniture.api.lighting.LightVariant;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition.Link;

import net.minecraft.block.material.Material;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;

/**
 * Extinguished standing candle with flame-item, flint-and-steel and redstone ignition.
 * The candle item places the lit form; water switches it to this block.
 */
public class LightSourceCandleFloorUnlit extends LightSourceCandleFloor {

	public LightSourceCandleFloorUnlit(Material material, String name, float resistance, float hardness) {
		super(material, name, resistance, hardness);
	}

	@Override
	protected LightDefinition.Builder defineLight() {
		return super.defineLight().brightness(0)
			.effectKey(new ResourceLocation("ironagefurniture", "candle_floor_unlit"))
			.link(Link.WALL, () -> block(LightVariant.CANDLE_WALL_UNLIT))
			.useTool(stack -> stack.getItem() == Items.FLINT_AND_STEEL, Link.LIT, 1)
			.useItem(IafLighting::isFlameIgniter, Link.LIT)
			.poweredTransition(Link.LIT, 2);
	}
}
