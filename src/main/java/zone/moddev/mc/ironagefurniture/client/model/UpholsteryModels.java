package zone.moddev.mc.ironagefurniture.client.model;

import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.client.model.PaddedBenchModelLoader;
import zone.moddev.mc.skysfurniturecore.client.model.UpholsteryModelLoader;

/** Selects whole-bed and whole-chair inventory models from the item IDs of their placeable parts. */
public final class UpholsteryModels {

	private UpholsteryModels() {
	}

	public static void register() {
		PaddedBenchModelLoader.register(Ironagefurniture.MODID);
		UpholsteryModelLoader.register(Ironagefurniture.MODID, UpholsteryModels::inventoryModelName);
	}

	public static String inventoryModelName(String itemName) {
		if (itemName.startsWith("bed_wood_foot_left_"))
			return "bed_wood_double_inventory_" + itemName.substring("bed_wood_foot_left_".length());
		if (itemName.startsWith("bed_wood_foot_"))
			return "bed_wood_single_inventory_" + itemName.substring("bed_wood_foot_".length());
		if (itemName.startsWith("bed_canopy_foot_left_lower_"))
			return "bed_canopy_double_inventory_" + itemName.substring("bed_canopy_foot_left_lower_".length());
		if (itemName.startsWith("bed_canopy_foot_lower_"))
			return "bed_canopy_single_inventory_" + itemName.substring("bed_canopy_foot_lower_".length());
		if (itemName.startsWith("chair_wood_ironage_wingback_")
				|| itemName.startsWith("chair_wood_ironage_throne_"))
			return itemName + "_inventory";
		throw new IllegalArgumentException("Unknown upholstered item: " + itemName);
	}
}
