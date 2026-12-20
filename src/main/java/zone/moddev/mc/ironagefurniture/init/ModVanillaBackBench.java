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
import zone.moddev.mc.ironagefurniture.api.blocks.furniture.BackBench;
import zone.moddev.mc.ironagefurniture.api.blocks.furniture.BackBenchNether;

import java.util.function.Supplier;

public class ModVanillaBackBench {
	public static final DeferredRegister<Block> REGISTER = DeferredRegister.create(ForgeRegistries.BLOCKS, Ironagefurniture.MODID);
	
	private static RegistryObject<Block> register(String name, Supplier<Block> block) {
		return register(name, block, new Item.Properties()); 
	}
	
	private static RegistryObject<Block> register(String name, Supplier<Block> block, Item.Properties properties) {
		RegistryObject<Block> registryObject = REGISTER.register(name, block);
		
		ModItems.REGISTER.register(name, () -> new BlockItem(registryObject.get(), RegistrationProperties.item(properties, name).useBlockDescriptionPrefix()));
		
		return registryObject; 
	}
	
	public static RegistryObject<Block> chair_wood_ironage_bench_back_single_oak = register("chair_wood_ironage_bench_back_single_oak", () -> new BackBench(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_bench_back_single_oak"));
	public static RegistryObject<Block> chair_wood_ironage_bench_back_single_spruce = register("chair_wood_ironage_bench_back_single_spruce", () -> new BackBench(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_bench_back_single_spruce"));
	public static RegistryObject<Block> chair_wood_ironage_bench_back_single_birch = register("chair_wood_ironage_bench_back_single_birch", () -> new BackBench(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_bench_back_single_birch"));
	public static RegistryObject<Block> chair_wood_ironage_bench_back_single_jungle = register("chair_wood_ironage_bench_back_single_jungle", () -> new BackBench(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_bench_back_single_jungle"));
	public static RegistryObject<Block> chair_wood_ironage_bench_back_single_acacia = register("chair_wood_ironage_bench_back_single_acacia", () -> new BackBench(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_bench_back_single_acacia"));
	public static RegistryObject<Block> chair_wood_ironage_bench_back_single_dark_oak = register("chair_wood_ironage_bench_back_single_dark_oak", () -> new BackBench(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_bench_back_single_dark_oak"));
	public static RegistryObject<Block> chair_wood_ironage_bench_back_single_mangrove = register("chair_wood_ironage_bench_back_single_mangrove", () -> new BackBench(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_bench_back_single_mangrove"));
	public static RegistryObject<Block> chair_wood_ironage_bench_back_single_cherry = register("chair_wood_ironage_bench_back_single_cherry", () -> new BackBench(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_bench_back_single_cherry"));
	public static RegistryObject<Block> chair_wood_ironage_bench_back_single_bamboo = register("chair_wood_ironage_bench_back_single_bamboo", () -> new BackBench(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_bench_back_single_bamboo"));
	public static RegistryObject<Block> chair_wood_ironage_bench_back_single_pale_oak = register("chair_wood_ironage_bench_back_single_pale_oak", () -> new BackBench(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_bench_back_single_pale_oak"));
	public static RegistryObject<Block> chair_wood_ironage_bench_back_single_poplar = register("chair_wood_ironage_bench_back_single_poplar", () -> new BackBench(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_bench_back_single_poplar"));
	public static RegistryObject<Block> chair_wood_ironage_bench_back_single_crimson = register("chair_wood_ironage_bench_back_single_crimson", () -> new BackBenchNether(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_bench_back_single_crimson"));
	public static RegistryObject<Block> chair_wood_ironage_bench_back_single_warped = register("chair_wood_ironage_bench_back_single_warped", () -> new BackBenchNether(1, 10, BlockSoundSets.WOOD, "chair_wood_ironage_bench_back_single_warped"));
}
