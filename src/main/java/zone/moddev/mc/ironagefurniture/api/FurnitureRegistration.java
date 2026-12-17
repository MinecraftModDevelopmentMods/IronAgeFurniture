package zone.moddev.mc.ironagefurniture.api;

import zone.moddev.mc.ironagefurniture.api.Blocks.BedsideCabinet;
import zone.moddev.mc.ironagefurniture.api.Blocks.BottleRack;
import zone.moddev.mc.skysfurniturecore.api.block.JoinedStorageBlock;
import zone.moddev.mc.ironagefurniture.api.Blocks.GlassVaseBlock;
import zone.moddev.mc.ironagefurniture.api.Blocks.LightSourceLava;
import zone.moddev.mc.ironagefurniture.api.Blocks.LightHolderSconceFloor;
import zone.moddev.mc.skysfurniturecore.api.bedding.MultipartBedBlock;
import zone.moddev.mc.skysfurniturecore.api.block.ProduceFurnitureBlock;
import zone.moddev.mc.ironagefurniture.api.Blocks.ShelvingUnit;
import zone.moddev.mc.ironagefurniture.api.Blocks.StorageBench;
import zone.moddev.mc.ironagefurniture.api.Blocks.StorageCrate;
import zone.moddev.mc.ironagefurniture.api.Blocks.ToolRack;
import zone.moddev.mc.ironagefurniture.api.Blocks.WallShelf;
import zone.moddev.mc.ironagefurniture.api.Items.ItemBlockBottleRack;
import zone.moddev.mc.ironagefurniture.api.Items.ItemBlockGlassVase;
import zone.moddev.mc.ironagefurniture.api.Items.ItemBlockMetalVariant;
import zone.moddev.mc.ironagefurniture.api.Items.ItemBlockSconce;
import zone.moddev.mc.ironagefurniture.api.Items.ItemBlockThrowableLavaLamp;
import zone.moddev.mc.ironagefurniture.init.FurnitureCreativeTabs;
import zone.moddev.mc.ironagefurniture.init.ItemInitialiser;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.block.CabinetBlock;
import zone.moddev.mc.skysfurniturecore.api.block.StorageBarrelBlock;
import zone.moddev.mc.skysfurniturecore.api.block.TableBlock;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockBarrel;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockCrate;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockPaddedBench;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockProduceFurniture;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockRack;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockStorageBench;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockUpholsteredFurniture;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockWallShelf;
import zone.moddev.mc.skysfurniturecore.api.seating.MultiPartChairBlock;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.fml.common.registry.GameRegistry;

final class FurnitureRegistration {

	private FurnitureRegistration() {
	}

	static Block registerBlock(Block block, String name, int maxStackSize, boolean registerItem) {
		GameRegistry.register(block.setRegistryName(Ironagefurniture.MODID, name));
		block.setUnlocalizedName(Ironagefurniture.MODID + "." + name);
		block.setCreativeTab(registerItem ? FurnitureCreativeTabs.forName(name) : null);

		if (registerItem) {
			ItemBlock itemBlock = createItemBlock(block);
			itemBlock.setMaxStackSize(maxStackSize);
			ItemInitialiser.RegisterItem(itemBlock, name);
		}

		Ironagefurniture.BlockRegistry.put(name, block);

		if (block instanceof TableBlock || block instanceof CabinetBlock || block instanceof BedsideCabinet || block instanceof WallShelf
				|| block instanceof StorageBarrelBlock || block instanceof StorageCrate || block instanceof BottleRack
				|| block instanceof ShelvingUnit || block instanceof JoinedStorageBlock || block instanceof StorageBench
				|| block instanceof ToolRack || block instanceof ProduceFurnitureBlock) {
			Blocks.FIRE.setFireInfo(block, 5, 20);
		}

		return block;
	}

	private static ItemBlock createItemBlock(Block block) {
		if (block instanceof ProduceFurnitureBlock) {
			return new ItemBlockProduceFurniture((ProduceFurnitureBlock)block)
				.unavailableContentsTooltipKey("item.ironagefurniture.produce_tray.unavailable");
		}

		if (block instanceof StorageBench) {
			return new ItemBlockStorageBench(block)
				.colourNamePrefix("item.ironagefurniture.upholstery.")
				.paddedNameKey("item.ironagefurniture.padded_storage_bench");
		}

		if (block instanceof StorageBarrelBlock) {
			return new ItemBlockBarrel(block);
		}

		if (block instanceof StorageCrate) {
			return new ItemBlockCrate(block)
				.packedTooltipKey("item.ironagefurniture.crate.packed");
		}

		if (block instanceof BottleRack) {
			return new ItemBlockBottleRack(block);
		}

		if (block instanceof ShelvingUnit) {
			return new ItemBlockRack(block);
		}

		if (block instanceof GlassVaseBlock) {
			return new ItemBlockGlassVase(block);
		}

		if (block instanceof MultipartBedBlock || block instanceof MultiPartChairBlock) {
			return new ItemBlockUpholsteredFurniture(block)
				.colourNamePrefix("item.ironagefurniture.upholstery.");
		}

		if (block instanceof LightHolderSconceFloor) {
			return new ItemBlockSconce(block);
		}

		if (MetalVariantHelper.isMetalVariantBlock(block)) {
			return new ItemBlockMetalVariant(block);
		}

		if (block instanceof WallShelf) {
			return new ItemBlockWallShelf(block);
		}

		if (block instanceof LightSourceLava) {
			return new ItemBlockThrowableLavaLamp(block);
		}

		return new ItemBlock(block);
	}

	static Block registerPaddedBlock(Block block, String name) {
		GameRegistry.register(block.setRegistryName(Ironagefurniture.MODID, name));
		block.setUnlocalizedName(Ironagefurniture.MODID + "." + name);
		block.setCreativeTab(Ironagefurniture.ironagefurnitureTab);

		ItemBlock itemBlock = new ItemBlockPaddedBench(block);
		itemBlock.setMaxStackSize(16);
		ItemInitialiser.RegisterItem(itemBlock, name);

		Ironagefurniture.BlockRegistry.put(name, block);
		return block;
	}

	static Block registerBlockWithoutItem(Block block, String name) {
		return registerBlock(block, name, 16, false);
	}

	static Block registerBlock(Block block, String name, int maxStackSize) {
		return registerBlock(block, name, maxStackSize, true);
	}

	static Block registerBlock(Block block, String name) {
		return registerBlock(block, name, 16);
	}
}
