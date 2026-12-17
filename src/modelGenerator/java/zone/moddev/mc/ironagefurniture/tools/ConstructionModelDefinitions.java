package zone.moddev.mc.ironagefurniture.tools;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import zone.moddev.mc.ironagefurniture.api.Blocks.BottleRack;
import zone.moddev.mc.ironagefurniture.api.Blocks.Cabinet;
import zone.moddev.mc.ironagefurniture.api.Blocks.Chair;
import zone.moddev.mc.ironagefurniture.api.Blocks.DiningChair;
import zone.moddev.mc.ironagefurniture.api.Blocks.DiningTable;
import zone.moddev.mc.ironagefurniture.api.Blocks.GlassVaseBlock;
import zone.moddev.mc.ironagefurniture.api.Blocks.HalfCabinet;
import zone.moddev.mc.ironagefurniture.api.Blocks.LowTable;
import zone.moddev.mc.ironagefurniture.api.Blocks.ObsideanLump;
import zone.moddev.mc.ironagefurniture.api.Blocks.ProduceTray;
import zone.moddev.mc.ironagefurniture.api.Blocks.ProduceRack;
import zone.moddev.mc.ironagefurniture.api.Blocks.SideBarrel;
import zone.moddev.mc.ironagefurniture.api.Blocks.ShortStool;
import zone.moddev.mc.ironagefurniture.api.Blocks.TallStool;
import zone.moddev.mc.ironagefurniture.api.Blocks.StorageBarrel;
import zone.moddev.mc.ironagefurniture.api.Blocks.StorageBench;
import zone.moddev.mc.ironagefurniture.api.Blocks.StorageCrate;
import zone.moddev.mc.ironagefurniture.api.Blocks.ThroneChair;
import zone.moddev.mc.ironagefurniture.api.Blocks.WallShelf;
import zone.moddev.mc.ironagefurniture.api.Blocks.WingbackChair;
import zone.moddev.mc.skysfurniturecore.api.seating.BenchType;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition;
import zone.moddev.mc.skysfurniturecore.api.surface.TableDefinition;

import net.minecraft.util.math.AxisAlignedBB;

/** Build-only views of the actual content definitions; artwork chooses materials and decorative construction. */
final class ConstructionModelDefinitions {

	private ConstructionModelDefinitions() { }

	static Map<String, Object> export() {
		Map<String, Object> result = new LinkedHashMap<>();
		result.put("vase", profile(GlassVaseBlock.DESIGN.getShape().getBounds(), GlassVaseBlock.DESIGN.getShape().getModelParts()));
		result.put("wingback_seat", profile(WingbackChair.FRAME.getOutline(), WingbackChair.FRAME.getModelParts()));
		result.put("throne_seat", profile(ThroneChair.FRAME.getOutline(), ThroneChair.FRAME.getModelParts()));
		result.put("wingback_upper", profile(WingbackChair.UPPER.getOutline(), WingbackChair.UPPER.getModelParts()));
		result.put("throne_middle", profile(ThroneChair.MIDDLE.getOutline(), ThroneChair.MIDDLE.getModelParts()));
		result.put("throne_upper", profile(ThroneChair.UPPER.getOutline(), ThroneChair.UPPER.getModelParts()));
		result.put("cabinet", profile(Cabinet.DESIGN.getBody()));
		result.put("half_cabinet", profile(HalfCabinet.DESIGN.getBody()));
		result.put("crate", profile(StorageCrate.DESIGN.getBody()));
		result.put("storage_bench", profile(StorageBench.STORAGE.getBody()));
		result.put("barrel", profile(StorageBarrel.DESIGN.getBody()));
		result.put("side_barrel", profile(SideBarrel.DESIGN.getBody()));
		result.put("obsidian", profile(ObsideanLump.SHAPE));
		result.put("classic", seating(Chair.FRAME));
		result.put("dining", seating(DiningChair.FRAME));
		result.put("diningTuckDistance", DiningChair.DESIGN.getTuckDistance() * 16);
		result.put("stool_short", seating(ShortStool.DESIGN.getFrame()));
		result.put("stool_tall", seating(TallStool.DESIGN.getFrame()));

		AxisAlignedBB tray = ProduceTray.DESIGN.getTrayBounds();
		result.put("produce_tray", profile(tray.offset(0.5, 0, 0.5)));
		AxisAlignedBB rack = ProduceRack.DESIGN.getFrameBounds();
		Map<String, Object> rackProfile = profile(rack.setMaxY(rack.maxY * 2));
		List<Double> sockets = new ArrayList<>();
		for (int index = 0; index < ProduceRack.DESIGN.getTrayCount(); index++) {
			sockets.add(ProduceRack.DESIGN.height(index) * 16);
		}
		rackProfile.put("heights", sockets);
		result.put("produce_rack", rackProfile);

		double depth = BottleRack.DESIGN.getDepth();
		result.put("bottle_wall", profile(new AxisAlignedBB(0, 0, 1 - depth, 1, 1, 1)));
		result.put("bottle_standing", profile(new AxisAlignedBB(0, 0, (1 - depth) / 2, 1, 1, (1 + depth) / 2)));
		result.put("shelf_straight", profile(WallShelf.DESIGN.getStraightBoard()));
		result.put("shelf_inner", profile(WallShelf.DESIGN.getInnerBoard()));
		result.put("shelf_outer", profile(WallShelf.DESIGN.getOuterBoard()));
		for (int mask = 0; mask < 16; mask++) {
			result.put("table_dining_" + mask, table(DiningTable.DESIGN, mask));
			result.put("table_low_" + mask, table(LowTable.DESIGN, mask));
		}
		return result;
	}

	private static Map<String, Object> seating(SeatFrameDefinition frame) {
		return profile(frame.getModelOutline(BenchType.SINGLE), frame.getModelParts());
	}

	private static Map<String, Object> table(TableDefinition definition, int mask) {
		Map<String, AxisAlignedBB> parts = new LinkedHashMap<>();
		parts.put("top", TableDefinition.joinedPanel(definition.getTop(), mask));
		if (definition.getLowerShelf() != null) {
			parts.put("lower_shelf", TableDefinition.joinedPanel(definition.getLowerShelf(), mask));
		}
		List<AxisAlignedBB> supports = definition.getSupports(mask);
		for (int index = 0; index < supports.size(); index++) {
			parts.put("support_" + index, supports.get(index));
		}
		return profile(parts.get("top"), parts);
	}

	private static Map<String, Object> profile(AxisAlignedBB body) {
		return profile(body, java.util.Collections.emptyMap());
	}

	private static Map<String, Object> profile(AxisAlignedBB body, Map<String, AxisAlignedBB> parts) {
		Map<String, Object> result = new LinkedHashMap<>();
		result.put("body", FurnitureDefinitionExporter.box(body));
		Map<String, Object> pieces = new LinkedHashMap<>();
		parts.forEach((name, bounds) -> pieces.put(name, FurnitureDefinitionExporter.box(bounds)));
		result.put("parts", pieces);
		return result;
	}
}
