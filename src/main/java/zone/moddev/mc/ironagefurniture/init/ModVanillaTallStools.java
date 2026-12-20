package zone.moddev.mc.ironagefurniture.init;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.ironagefurniture.ModItems;
import zone.moddev.mc.ironagefurniture.api.blocks.furniture.TallStool;
import zone.moddev.mc.ironagefurniture.api.blocks.furniture.TallStoolNether;

import java.util.function.Supplier;

public class ModVanillaTallStools {
	public static final DeferredRegister<Block> REGISTER = DeferredRegister.create(ForgeRegistries.BLOCKS, Ironagefurniture.MODID);
	
	private static RegistryObject<Block> register(String name, Supplier<Block> block) {
		return register(name, block, new Item.Properties()); 
	}
	
	private static RegistryObject<Block> register(String name, Supplier<Block> block, Item.Properties properties) {
		RegistryObject<Block> registryObject = REGISTER.register(name, block);
		
		ModItems.REGISTER.register(name, () -> new BlockItem(registryObject.get(), RegistrationProperties.item(properties, name).useBlockDescriptionPrefix()));
		
		return registryObject; 
	}
	
	public static RegistryObject<Block> chair_wood_ironage_stool_tall_oak = register("chair_wood_ironage_stool_tall_oak", () -> new TallStool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_tall_oak"));
	public static RegistryObject<Block> chair_wood_ironage_stool_tall_spruce = register("chair_wood_ironage_stool_tall_spruce", () -> new TallStool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_tall_spruce"));
	public static RegistryObject<Block> chair_wood_ironage_stool_tall_birch = register("chair_wood_ironage_stool_tall_birch", () -> new TallStool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_tall_birch"));
	public static RegistryObject<Block> chair_wood_ironage_stool_tall_jungle = register("chair_wood_ironage_stool_tall_jungle", () -> new TallStool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_tall_jungle"));
	public static RegistryObject<Block> chair_wood_ironage_stool_tall_acacia = register("chair_wood_ironage_stool_tall_acacia", () -> new TallStool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_tall_acacia"));
	public static RegistryObject<Block> chair_wood_ironage_stool_tall_dark_oak = register("chair_wood_ironage_stool_tall_dark_oak", () -> new TallStool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_tall_dark_oak"));
	public static RegistryObject<Block> chair_wood_ironage_stool_tall_mangrove = register("chair_wood_ironage_stool_tall_mangrove", () -> new TallStool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_tall_mangrove"));
	public static RegistryObject<Block> chair_wood_ironage_stool_tall_cherry = register("chair_wood_ironage_stool_tall_cherry", () -> new TallStool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_tall_cherry"));
	public static RegistryObject<Block> chair_wood_ironage_stool_tall_bamboo = register("chair_wood_ironage_stool_tall_bamboo", () -> new TallStool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_tall_bamboo"));
	public static RegistryObject<Block> chair_wood_ironage_stool_tall_pale_oak = register("chair_wood_ironage_stool_tall_pale_oak", () -> new TallStool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_tall_pale_oak"));
	public static RegistryObject<Block> chair_wood_ironage_stool_tall_poplar = register("chair_wood_ironage_stool_tall_poplar", () -> new TallStool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_tall_poplar"));
	public static RegistryObject<Block> chair_wood_ironage_stool_tall_crimson = register("chair_wood_ironage_stool_tall_crimson", () -> new TallStoolNether(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_tall_crimson"));
	public static RegistryObject<Block> chair_wood_ironage_stool_tall_warped = register("chair_wood_ironage_stool_tall_warped", () -> new TallStoolNether(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_tall_warped"));
}
