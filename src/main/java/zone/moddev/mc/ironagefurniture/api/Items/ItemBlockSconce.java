package zone.moddev.mc.ironagefurniture.api.Items;

import zone.moddev.mc.skysfurniturecore.api.item.FireResistantItemEntity;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Metal sconce frames use a dropped-item entity that can lie in a shattered lamp's fire. */
public class ItemBlockSconce extends ItemBlockMetalVariant {

	public ItemBlockSconce(Block block) {
		super(block);
	}

	@Override
	public boolean hasCustomEntity(ItemStack stack) {
		return true;
	}

	@Override
	public Entity createEntity(World world, Entity location, ItemStack stack) {
		return new FireResistantItemEntity(world, (EntityItem)location);
	}
}
