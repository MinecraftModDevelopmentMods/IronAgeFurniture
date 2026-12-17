package zone.moddev.mc.ironagefurniture.fixture;

import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.require;

import java.util.List;

import org.apache.logging.log4j.LogManager;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Check the results of the smoke world's ZenScript against the actual crafting and machine registries. */
final class CraftTweakerProbe {
	private static final String API = "zone.moddev.mc.ironagebrewing.api.";

	static void verify(World world) {
		try {
			checkRecipes(world);
			Class.forName("minetweaker.MineTweakerImplementationAPI").getMethod("reload").invoke(null);
			checkRecipes(world);
			LogManager.getLogger().info("IAF CRAFTTWEAKER PASSED: crafting, HarvestCraft, brewing, distilling and reload");
		} catch (ReflectiveOperationException error) {
			throw new IllegalStateException("Cannot inspect the scripted recipes", error);
		}
	}

	private static void checkRecipes(World world) throws ReflectiveOperationException {
		Item barrel = Item.getByNameOrId("ironagefurniture:barrel_wood_ironage_oak");
		Item foudre = Item.getByNameOrId("ironagebrewing:foudre_wood_ironage_oak");
		InventoryCrafting grid = new InventoryCrafting(new Container() {
			@Override public boolean canInteractWith(EntityPlayer player) { return false; }
		}, 3, 3);

		grid.setInventorySlotContents(0, new ItemStack(Blocks.CHEST));
		grid.setInventorySlotContents(1, new ItemStack(Items.IRON_INGOT));
		require(craft(world, grid) == barrel, "Scripted Furniture recipe missing");
		grid.setInventorySlotContents(0, new ItemStack(barrel));
		grid.setInventorySlotContents(1, new ItemStack(Items.SIGN));
		require(craft(world, grid) == foudre, "Scripted foudre recipe missing");

		for (int i = 0; i < 9; i++) grid.setInventorySlotContents(i, new ItemStack(Blocks.PLANKS));
		grid.setInventorySlotContents(4, new ItemStack(Items.SIGN));
		require(craft(world, grid) != foudre, "Removed foudre crafting recipe still matches");

		Class<?> brewing = Class.forName(API + "FoudreBrewingRegistry");
		int matches = 0;

		for (Object recipe : (List<?>)brewing.getMethod("getRecipes").invoke(null)) {
			String id = (String)recipe.getClass().getMethod("getId").invoke(recipe);
			require(!"mead".equals(id) && !"gin_mash_harvestcraft_barley_spice_ginger".equals(id),
				"Removed brewing recipe still present " + id);
			if ("pack_spiced_mead".equals(id)) matches++;
		}

		require(matches == 1, "Expected exactly one scripted mead recipe");
		ItemStack[] slots = { new ItemStack(Item.getByNameOrId("harvestcraft:applepieitem"), 2),
			new ItemStack(Items.WHEAT, 2), null, null };
		FluidStack water = new FluidStack(FluidRegistry.WATER, 128000);
		java.lang.reflect.Method find = brewing.getMethod("findMatchingRecipe", FluidStack.class, ItemStack[].class, int.class);
		require(find.invoke(null, water, slots, water.amount) == null, "Too little wheat should not brew");

		slots[2] = new ItemStack(Items.WHEAT);
		Object batch = find.invoke(null, water, slots, water.amount);
		require(batch != null && "pack_spiced_mead".equals(batch.getClass().getMethod("getId").invoke(batch)),
			"HarvestCraft pie and split ore dictionary stacks did not match");
		FluidStack mead = (FluidStack)brewing.getMethod("createBrewedFluid", batch.getClass(), FluidStack.class, int.class)
			.invoke(null, batch, water, water.amount);
		require(mead.getFluid() == FluidRegistry.getFluid("ironagefurniture_mead") && mead.amount == water.amount,
			"Scripted mead changed the batch volume or fluid");

		Class<?> still = Class.forName(API + "PotStillDistillingRegistry");
		Object result = still.getMethod("findResult", FluidStack.class, int.class).invoke(null, mead, 24000);
		require(result != null && result.getClass().getMethod("getOutput").invoke(result) == FluidRegistry.getFluid("ironagefurniture_rum"),
			"Scripted pot still recipe missing");
	}

	private static Item craft(World world, InventoryCrafting grid) {
		ItemStack result = CraftingManager.getInstance().findMatchingRecipe(grid, world);
		return result == null ? null : result.getItem();
	}
}
