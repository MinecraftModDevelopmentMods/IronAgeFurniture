package zone.moddev.mc.ironagefurniture.fixture;

import org.apache.logging.log4j.LogManager;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerWorkbench;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;

/** Checks recipes after the real mod lifecycle has populated the crafting registry. */
final class StorageRecipeProbe {

	private static final String[] WOODS = {"oak", "spruce", "birch", "jungle", "acacia", "big_oak"};

	private StorageRecipeProbe() { }

	static void openWorkbench(EntityPlayerMP player, BlockPos pos) {
		World world = player.world;
		world.setBlockState(pos, Blocks.CRAFTING_TABLE.getDefaultState());
		player.setPositionAndUpdate(pos.getX() + .5, pos.getY() + 1, pos.getZ() - 1);
		Blocks.CRAFTING_TABLE.onBlockActivated(world, pos, world.getBlockState(pos), player,
			EnumHand.MAIN_HAND, null, EnumFacing.UP, .5F, 1, .5F);
		ContainerWorkbench container = (ContainerWorkbench)player.openContainer;
		container.craftMatrix.setInventorySlotContents(4, new ItemStack(Blocks.PLANKS, 17));
		container.craftMatrix.setInventorySlotContents(7, new ItemStack(Blocks.CHEST, 64));
		if (Boolean.getBoolean("iaf.probe.storageIcons")) {
			String[] families = {"bedside_cabinet", "drawer_unit", "half_drawer_unit"};
			for (int row = 0; row < families.length; row++) {
				for (int wood = 0; wood < WOODS.length; wood++) {
					Item item = Item.getByNameOrId("ironagefurniture:" + families[row] + "_wood_ironage_" + WOODS[wood]);
					player.inventory.setInventorySlotContents(9 + row * 9 + wood, new ItemStack(item));
				}
			}
		}
		container.detectAndSendChanges();
	}

	static int verify(World world) {
		int cases = 0;
		for (int wood = 0; wood < WOODS.length; wood++) {
			Block cabinet = Block.getBlockFromName("ironagefurniture:cabinet_wood_ironage_" + WOODS[wood]);
			if (cabinet == null) throw new IllegalStateException("Missing cabinet " + WOODS[wood]);
			Item expected = Item.getItemFromBlock(cabinet);
			for (int width : new int[]{2, 3}) {
				for (int layout = 0; layout < 3; layout++) {
					InventoryCrafting grid = new InventoryCrafting(new Container() {
						@Override public boolean canInteractWith(EntityPlayer player) { return false; }
					}, width, width);
					int chestSlot = layout == 0 ? 0 : width * width - 1;
					int plankSlot = layout == 0 ? width * width - 1 : 0;
					if (layout == 2) {
						chestSlot = width == 3 ? 7 : 3;
						plankSlot = width == 3 ? 4 : 1;
					}
					grid.setInventorySlotContents(chestSlot, new ItemStack(Blocks.CHEST, layout == 2 ? 64 : 1));
					grid.setInventorySlotContents(plankSlot, new ItemStack(Blocks.PLANKS, layout == 2 ? 17 : 1, wood));
					ItemStack result = CraftingManager.getInstance().findMatchingRecipe(grid, world);
					if (result == null || result.getItem() != expected || result.stackSize != 1) {
						int registered = 0;
						for (IRecipe recipe : CraftingManager.getInstance().getRecipeList()) {
							if (recipe.matches(grid, world)) {
								LogManager.getLogger().error("MATCHED RECIPE: {} -> {}", recipe.getClass().getName(), recipe.getCraftingResult(grid));
							}
							ItemStack output = recipe.getRecipeOutput();
							if (output != null && output.getItem() == expected) {
								registered++;
								LogManager.getLogger().error("CABINET RECIPE: {} size={} matches={}", recipe.getClass().getName(),
									recipe.getRecipeSize(), recipe.matches(grid, world));
							}
						}
						throw new IllegalStateException("Chest + " + WOODS[wood] + " plank in " + width + "x" + width
							+ " produced " + result + "; registered cabinet recipes=" + registered);
					}
					cases++;
				}
			}
		}
		LogManager.getLogger().info("IAF STORAGE RECIPE PROBE PASSED: {} vanilla cabinet crafts in player and workbench grids", cases);
		return cases;
	}
}
