package zone.moddev.mc.ironagefurniture.init;

import java.util.Map;

import zone.moddev.mc.skysfurniturecore.api.block.JoinedStorageBlock;
import zone.moddev.mc.ironagefurniture.client.model.UpholsteryModels;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockPaddedBench;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockStorageBench;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockUpholsteredFurniture;
import zone.moddev.mc.skysfurniturecore.api.upholstery.PaddedBenchColour;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColour;
import zone.moddev.mc.skysfurniturecore.client.FurnitureClient;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class ClientModelInitialiser {

	private static boolean registered;

	private ClientModelInitialiser() {
		throw new IllegalAccessError("This class cannot be instantiated");
	}

	public static void registerPaddedBenchModels() {
		if (registered) {
			return;
		}
		registered = true;
		UpholsteryModels.register();
	}

	public static void registerDrawerModels() {
		for (Block block : Ironagefurniture.BlockRegistry.values()) {
			if (block instanceof JoinedStorageBlock) {
				FurnitureClient.registerMultipartModel(block);
			}
		}
	}

	public static void registerPaddedBenchItemModels() {
		for (Map.Entry<String, Item> entry : Ironagefurniture.ItemRegistry.entrySet()) {
			if (!(entry.getValue() instanceof ItemBlockPaddedBench)) {
				continue;
			}
			for (PaddedBenchColour colour : PaddedBenchColour.values()) {
				ModelLoader.setCustomModelResourceLocation(entry.getValue(), colour.getItemMetadata(),
						new ModelResourceLocation(Ironagefurniture.MODID + ":padded/"
								+ colour.getSerializedName() + "/" + entry.getKey(), "inventory"));
			}
		}
	}

	public static void registerStorageBenchItemModels() {
		for (Map.Entry<String, Item> entry : Ironagefurniture.ItemRegistry.entrySet()) {
			if (!(entry.getValue() instanceof ItemBlockStorageBench)) {
				continue;
			}

			ModelLoader.setCustomModelResourceLocation(entry.getValue(), 0,
				new ModelResourceLocation(Ironagefurniture.MODID + ":" + entry.getKey(), "inventory"));
			for (PaddedBenchColour colour : PaddedBenchColour.values()) {
				ModelLoader.setCustomModelResourceLocation(entry.getValue(), ItemBlockStorageBench.colourMetadata(colour),
					new ModelResourceLocation(Ironagefurniture.MODID + ":padded/" + colour.getSerializedName()
						+ "/" + entry.getKey() + "_padded", "inventory"));
			}
		}
	}

	public static void registerUpholsteryItemModels() {
		for (Map.Entry<String, Item> entry : Ironagefurniture.ItemRegistry.entrySet()) {
			if (!(entry.getValue() instanceof ItemBlockUpholsteredFurniture)) continue;
			for (UpholsteryColour colour : UpholsteryColour.values()) {
				ModelLoader.setCustomModelResourceLocation(entry.getValue(), colour.getItemMetadata(),
					new ModelResourceLocation(Ironagefurniture.MODID + ":upholstered/"
						+ colour.getSerializedName() + "/" + entry.getKey(), "inventory"));
			}
		}
	}
}
