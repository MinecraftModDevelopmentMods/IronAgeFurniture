package zone.moddev.mc.ironagefurniture.init;

import zone.moddev.mc.ironagefurniture.api.MineralogyCompat;
import zone.moddev.mc.ironagefurniture.BlockObjectHolder;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.display.FurnitureWoods;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceAttachments;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceAttachmentDefinition;
import net.minecraft.block.Block;

/** Registers IAF wood variants and light attachments with Core; called after their blocks and items exist. */
final class FurnitureCoreBindings {

	private FurnitureCoreBindings() {
	}

	static void register() {
		FurnitureWoods.register(Ironagefurniture.MODID, WoodVariantHelper.getEnabledWoodSuffixes());

		register(SurfaceAttachmentDefinition.builder("glow").lightLevel(15).allowEmbedding().restoreLegacyItem(), BlockObjectHolder.light_metal_ironage_block_floor_glow_clear);
		register(SurfaceAttachmentDefinition.builder("lava").lightLevel(15).allowEmbedding().restoreLegacyItem(), BlockObjectHolder.light_metal_ironage_block_floor_lava_clear);
		register(SurfaceAttachmentDefinition.builder("red").lightLevel(15), BlockObjectHolder.light_metal_ironage_block_floor_red_clear);
		register(SurfaceAttachmentDefinition.builder("candle").lightLevel(12).allowEmbedding(), BlockObjectHolder.light_metal_ironage_candle_floor);
		register(SurfaceAttachmentDefinition.builder("rock_salt").lightLevel(15).allowEmbedding(), MineralogyCompat.getRockSaltLampBlock());
	}

	private static void register(SurfaceAttachmentDefinition.Builder definition, Block block) {
		if (block != null)
			SurfaceAttachments.register(Ironagefurniture.MODID, definition.item(block).build());
	}
}
