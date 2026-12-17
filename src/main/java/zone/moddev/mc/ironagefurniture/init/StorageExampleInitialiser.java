package zone.moddev.mc.ironagefurniture.init;

import zone.moddev.mc.ironagefurniture.api.Blocks.StorageExampleWardrobe;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityStorageExample;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.block.StoragePartBlock;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockGridStorage;

import net.minecraft.block.material.Material;
import net.minecraftforge.fml.common.registry.GameRegistry;

/** Registers the recipe-free wardrobe used to exercise the storage layout API in game. */
public final class StorageExampleInitialiser {

	public static StoragePartBlock PART;
	public static StorageExampleWardrobe WARDROBE;
	public static final String WARDROBE_ID = "cabinet_storage_example_wardrobe";
	public static final String PART_ID = "cabinet_storage_example_part";

	private StorageExampleInitialiser() { }

	static void register() {
		PART = new StoragePartBlock(Material.WOOD, 10, 1.5F);
		GameRegistry.register(PART.setRegistryName(Ironagefurniture.MODID, PART_ID));
		Ironagefurniture.BlockRegistry.put(PART_ID, PART);

		WARDROBE = new StorageExampleWardrobe();
		WARDROBE.setCreativeTab(FurnitureCreativeTabs.STORAGE);
		WARDROBE.setUnlocalizedName(Ironagefurniture.MODID + "." + WARDROBE_ID);
		GameRegistry.register(WARDROBE.setRegistryName(Ironagefurniture.MODID, WARDROBE_ID));
		Ironagefurniture.BlockRegistry.put(WARDROBE_ID, WARDROBE);
		ItemInitialiser.RegisterItem(new ItemBlockGridStorage(WARDROBE).setMaxStackSize(16), WARDROBE_ID);
		GameRegistry.registerTileEntity(TileEntityStorageExample.class, Ironagefurniture.MODID + ":storage_example_wardrobe");
	}
}
