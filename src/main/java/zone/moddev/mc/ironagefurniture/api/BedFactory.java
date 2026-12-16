package zone.moddev.mc.ironagefurniture.api;

import zone.moddev.mc.ironagefurniture.api.Blocks.SingleCanopyBed;
import zone.moddev.mc.ironagefurniture.api.Blocks.DoubleCanopyBed;
import zone.moddev.mc.ironagefurniture.api.Blocks.SingleWoodBed;
import zone.moddev.mc.ironagefurniture.api.Blocks.DoubleWoodBed;
import zone.moddev.mc.ironagefurniture.BlockObjectHolder;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.recipe.BedRecolourRecipe;
import zone.moddev.mc.skysfurniturecore.api.recipe.MatchingUpholsteryRecipe;
import zone.moddev.mc.skysfurniturecore.api.recipe.UpholsteryUpgradeRecipe;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColour;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.ShapelessOreRecipe;

public final class BedFactory {

	private BedFactory() {
	}

	public static Block CreateSingleCanopyBed(String suffix) {
		String name = "bed_canopy_foot_lower_" + suffix;
		return FurnitureRegistration.registerBlock(new SingleCanopyBed(Material.WOOD, 10, 3), name, 1);
	}

	public static Block[] CreateDoubleCanopyBed(String suffix) {
		String leftName = "bed_canopy_foot_left_lower_" + suffix;
		String rightName = "bed_canopy_foot_right_lower_" + suffix;

		DoubleCanopyBed leftBed = new DoubleCanopyBed(Material.WOOD, 10, 6,
			new ResourceLocation(Ironagefurniture.MODID, rightName));

		Block leftBlock = FurnitureRegistration.registerBlock(leftBed, leftName, 1);
		leftBed.getBedDefinition().registerHiddenBlocks(block ->
			Ironagefurniture.BlockRegistry.put(block.getRegistryName().getResourcePath(), block));
		Block rightBlock = leftBed.getBedDefinition().getHiddenBlock("right");

		return new Block[] { leftBlock, rightBlock };
	}

	public static Block CreateSingleWoodBed(String suffix) {
		String name = "bed_wood_foot_" + suffix;
		return FurnitureRegistration.registerBlock(new SingleWoodBed(Material.WOOD, 10, 3), name, 1);
	}

	public static Block CreateDoubleWoodBed(String suffix) {
		String name = "bed_wood_foot_left_" + suffix;
		return FurnitureRegistration.registerBlock(new DoubleWoodBed(Material.WOOD, 10, 6), name, 1);
	}

	public static void AddSingleCanopyBedRecipe(ItemStack planks, Block bed) {
		String wood = bed.getRegistryName().getResourcePath().substring("bed_canopy_foot_lower_".length());
		AddSingleCanopyBedRecipe(planks, BlockObjectHolder.bed_wood_single.get(wood), bed);
	}

	public static void AddSingleCanopyBedRecipe(ItemStack planks, Block woodenBed, Block bed) {
		for (UpholsteryColour colour : UpholsteryColour.values()) {
			GameRegistry.addRecipe(new UpholsteryUpgradeRecipe(woodenBed, bed, planks, colour));
		}
	}

	public static void AddDoubleCanopyBedRecipe(Block singleBed, Block doubleBed) {
		GameRegistry.addRecipe(new MatchingUpholsteryRecipe(singleBed, doubleBed));
	}

	public static void AddSingleWoodBedRecipe(ItemStack planks, Block bed) {
		GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(bed, 1), Items.BED, planks));
	}

	public static void AddDoubleWoodBedRecipe(Block singleBed, Block doubleBed) {
		GameRegistry.addRecipe(new MatchingUpholsteryRecipe(singleBed, doubleBed));
	}

	public static void AddBedRecolourRecipe(Block bed) {
		GameRegistry.addRecipe(new BedRecolourRecipe(bed));
	}
}
