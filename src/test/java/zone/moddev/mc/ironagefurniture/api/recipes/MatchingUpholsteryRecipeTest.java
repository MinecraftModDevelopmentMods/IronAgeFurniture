package zone.moddev.mc.ironagefurniture.api.recipes;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import zone.moddev.mc.skysfurniturecore.api.recipe.MatchingUpholsteryRecipe;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColour;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColourHelper;

import org.junit.BeforeClass;
import org.junit.Test;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;

public class MatchingUpholsteryRecipeTest {
	@BeforeClass public static void bootstrap() { Bootstrap.register(); }

	private InventoryCrafting inventory(UpholsteryColour first, UpholsteryColour second) {
		InventoryCrafting inventory = new InventoryCrafting(new Container() {
			@Override public boolean canInteractWith(EntityPlayer player) { return false; }
		}, 2, 1);
		inventory.setInventorySlotContents(0, UpholsteryColourHelper.createStack(Blocks.PLANKS, 1, first));
		inventory.setInventorySlotContents(1, UpholsteryColourHelper.createStack(Blocks.PLANKS, 1, second));
		return inventory;
	}

	@Test public void matchingColoursSurviveDoubleBedRecipe() {
		MatchingUpholsteryRecipe recipe = new MatchingUpholsteryRecipe(Blocks.PLANKS, Blocks.BRICK_BLOCK);
		for (UpholsteryColour colour : UpholsteryColour.values()) {
			InventoryCrafting inventory = inventory(colour, colour);
			assertTrue(recipe.matches(inventory, null));
			assertSame(colour, UpholsteryColourHelper.getColour(recipe.getCraftingResult(inventory)));
		}
	}

	@Test public void mixedColoursCannotLoseAColourSilently() {
		MatchingUpholsteryRecipe recipe = new MatchingUpholsteryRecipe(Blocks.PLANKS, Blocks.BRICK_BLOCK);
		assertFalse(recipe.matches(inventory(UpholsteryColour.BLUE, UpholsteryColour.RED), null));
	}
}
