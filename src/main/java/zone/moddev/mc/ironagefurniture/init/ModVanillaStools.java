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
import zone.moddev.mc.ironagefurniture.api.blocks.furniture.Stool;
import zone.moddev.mc.ironagefurniture.api.blocks.furniture.StoolNether;

import java.util.function.Supplier;

public class ModVanillaStools {
	public static final DeferredRegister<Block> REGISTER = DeferredRegister.create(ForgeRegistries.BLOCKS, Ironagefurniture.MODID);
	
	private static RegistryObject<Block> register(String name, Supplier<Block> block) {
		return register(name, block, new Item.Properties()); 
	}
	
	private static RegistryObject<Block> register(String name, Supplier<Block> block, Item.Properties properties) {
		RegistryObject<Block> registryObject = REGISTER.register(name, block);
		
		ModItems.REGISTER.register(name, () -> new BlockItem(registryObject.get(), RegistrationProperties.item(properties, name).useBlockDescriptionPrefix()));
		
		return registryObject; 
	}
	
	public static RegistryObject<Block> chair_wood_ironage_stool_short_oak = register("chair_wood_ironage_stool_short_oak", () -> new Stool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_short_oak"));
	public static RegistryObject<Block> chair_wood_ironage_stool_short_spruce = register("chair_wood_ironage_stool_short_spruce", () -> new Stool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_short_spruce"));
	public static RegistryObject<Block> chair_wood_ironage_stool_short_birch = register("chair_wood_ironage_stool_short_birch", () -> new Stool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_short_birch"));
	public static RegistryObject<Block> chair_wood_ironage_stool_short_jungle = register("chair_wood_ironage_stool_short_jungle", () -> new Stool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_short_jungle"));
	public static RegistryObject<Block> chair_wood_ironage_stool_short_acacia = register("chair_wood_ironage_stool_short_acacia", () -> new Stool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_short_acacia"));
	public static RegistryObject<Block> chair_wood_ironage_stool_short_dark_oak = register("chair_wood_ironage_stool_short_dark_oak", () -> new Stool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_short_dark_oak"));
	public static RegistryObject<Block> chair_wood_ironage_stool_short_mangrove = register("chair_wood_ironage_stool_short_mangrove", () -> new Stool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_short_mangrove"));
	public static RegistryObject<Block> chair_wood_ironage_stool_short_cherry = register("chair_wood_ironage_stool_short_cherry", () -> new Stool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_short_cherry"));
	public static RegistryObject<Block> chair_wood_ironage_stool_short_bamboo = register("chair_wood_ironage_stool_short_bamboo", () -> new Stool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_short_bamboo"));
	public static RegistryObject<Block> chair_wood_ironage_stool_short_pale_oak = register("chair_wood_ironage_stool_short_pale_oak", () -> new Stool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_short_pale_oak"));
	public static RegistryObject<Block> chair_wood_ironage_stool_short_poplar = register("chair_wood_ironage_stool_short_poplar", () -> new Stool(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_short_poplar"));
	public static RegistryObject<Block> chair_wood_ironage_stool_short_crimson = register("chair_wood_ironage_stool_short_crimson", () -> new StoolNether(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_short_crimson"));
	public static RegistryObject<Block> chair_wood_ironage_stool_short_warped = register("chair_wood_ironage_stool_short_warped", () -> new StoolNether(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_stool_short_warped"));
}
