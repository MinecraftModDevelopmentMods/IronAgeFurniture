package zone.moddev.mc.ironagefurniture.api.lighting;

import java.util.EnumMap;
import java.util.function.Supplier;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Lookup of registered light blocks by their role in the lighting family.
 * Suppliers defer block access until the linked variant has been registered.
 */
public final class LightingFamily {

	private final Map<LightVariant, Supplier<Block>> variants = new EnumMap<>(LightVariant.class);

	public LightingFamily bind(LightVariant variant, Supplier<Block> block) {
		if (this.variants.putIfAbsent(variant, block) != null) {
			throw new IllegalArgumentException("Duplicate light variant: " + variant);
		}
		return this;
	}

	public Block get(LightVariant variant) {
		Supplier<Block> supplier = this.variants.get(variant);
		return supplier == null ? null : supplier.get();
	}

	public boolean matches(ItemStack stack, LightVariant variant) {
		return stack != null && stack.stackSize > 0 && this.matches(stack.getItem(), variant);
	}

	public boolean matches(Item item, LightVariant variant) {
		Block block = this.get(variant);
		return block != null && item == Item.getItemFromBlock(block);
	}
}
