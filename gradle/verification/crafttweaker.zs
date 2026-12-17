import mods.ironagebrewing.Foudre;
import mods.ironagebrewing.PotStill;

// A cooper can upgrade an oak barrel with a sign.
recipes.remove(<ironagebrewing:foudre_wood_ironage_oak>);
recipes.addShapeless(<ironagebrewing:foudre_wood_ironage_oak>, [<ironagefurniture:barrel_wood_ironage_oak>, <minecraft:sign>]);
recipes.addShapeless(<ironagefurniture:barrel_wood_ironage_oak>, [<minecraft:chest>, <minecraft:iron_ingot>]);

// Replace the honey recipe and one of the HarvestCraft gin recipes for this test pack.
Foudre.removeRecipe("mead");
Foudre.removeRecipe("gin_mash_harvestcraft_barley_spice_ginger");
Foudre.addRecipe("pack_spiced_mead", <liquid:water>, <liquid:ironagefurniture_mead>, 24000,
    [<harvestcraft:applepieitem> * 2, <ore:cropWheat> * 3]);

PotStill.removeRecipe(<liquid:ironagefurniture_mead>);
PotStill.addRecipe(<liquid:ironagefurniture_mead>, <liquid:ironagefurniture_rum>);
