package zone.moddev.mc.ironagefurniture.fixture;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityBarrel;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityShelvingUnit;
import zone.moddev.mc.skysfurniturecore.api.block.ProduceFurnitureBlock;
import zone.moddev.mc.skysfurniturecore.api.block.WallShelfBlock.ShelfContentKind;
import zone.moddev.mc.skysfurniturecore.api.container.ContainerBulkBarrel;
import zone.moddev.mc.skysfurniturecore.api.container.ContainerShelfMedia;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockCrate;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockProduceFurniture;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockStorageBench;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockUpholsteredFurniture;
import zone.moddev.mc.skysfurniturecore.api.storage.CrateTile;
import zone.moddev.mc.skysfurniturecore.api.storage.ProduceTray;
import zone.moddev.mc.skysfurniturecore.api.upholstery.PaddedBenchColour;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColour;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColourHelper;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Untranslated sentinel keys distinguish the supplied text from Core's identical English defaults. */
@SideOnly(Side.CLIENT)
final class ContentLanguageClientProbe {

	private ContentLanguageClientProbe() { }

	static void verify() {
		ItemBlockUpholsteredFurniture seat = new ItemBlockUpholsteredFurniture(Blocks.PLANKS)
			.colourNamePrefix("fixture.content_colour.");
		ItemStack colouredSeat = UpholsteryColourHelper.setColour(new ItemStack(seat), UpholsteryColour.PURPLE);
		require(colouredSeat.getDisplayName().startsWith("fixture.content_colour.purple "), "Upholstery colour key");

		ItemBlockStorageBench bench = new ItemBlockStorageBench(Blocks.PLANKS)
			.colourNamePrefix("fixture.content_colour.").paddedNameKey("fixture.padded_name");
		ItemStack paddedBench = new ItemStack(bench, 1, ItemBlockStorageBench.colourMetadata(PaddedBenchColour.BLUE));
		require("fixture.padded_name".equals(paddedBench.getDisplayName()), "Padded furniture name key");

		ItemBlockCrate crate = new ItemBlockCrate(Blocks.PLANKS).packedTooltipKey("fixture.packed_crate");
		ItemStack packedCrate = new ItemStack(crate);
		NBTTagCompound data = new NBTTagCompound();
		data.setBoolean(CrateTile.SEALED_TAG, true);
		NBTTagCompound itemData = new NBTTagCompound();
		itemData.setTag("BlockEntityTag", data);
		packedCrate.setTagCompound(itemData);
		List<String> tooltip = new ArrayList<>();
		crate.addInformation(packedCrate, null, tooltip, false);
		require(tooltip.size() == 1 && "fixture.packed_crate".equals(tooltip.get(0)), "Packed crate tooltip key");

		ProduceFurnitureBlock trayBlock = (ProduceFurnitureBlock)Block.getBlockFromName("ironagefurniture:produce_tray");
		ItemBlockProduceFurniture tray = new ItemBlockProduceFurniture(trayBlock)
			.unavailableContentsTooltipKey("fixture.missing_produce");
		ItemStack unavailableTray = new ItemStack(tray);
		NBTTagCompound missing = new NBTTagCompound();
		missing.setString("id", "removed_fixture:produce");
		missing.setByte("Count", (byte)1);
		itemData = new NBTTagCompound();
		itemData.setTag(ProduceTray.CONTENTS_TAG, missing);
		unavailableTray.setTagCompound(itemData);
		tooltip.clear();
		tray.addInformation(unavailableTray, null, tooltip, false);
		require(tooltip.size() == 1 && "fixture.missing_produce".equals(tooltip.get(0)), "Unavailable produce tooltip key");

		TileEntityBarrel barrel = new TileEntityBarrel();
		require("container.ironagefurniture.barrel".equals(barrel.getContainerNameKey()), "IAF barrel title");
		require("gui.ironagefurniture.bulk_barrel.title".equals(new ContainerBulkBarrel(barrel).getTitleKey()),
			"IAF bulk storage title");
		ContainerShelfMedia bottles = new ContainerShelfMedia(null, null, new TileEntityShelvingUnit(), 0, ShelfContentKind.BOTTLES);
		require("gui.ironagefurniture.shelving.bottles".equals(bottles.getTitleKey()), "IAF bottle picker title");

		LogManager.getLogger().info("IAF CONTENT LANGUAGE PROBE PASSED: seven inherited name, tooltip and title paths");
	}

	private static void require(boolean pass, String description) {
		if (!pass) throw new IllegalStateException("Content language routing failed: " + description);
	}
}
