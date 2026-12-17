package zone.moddev.mc.ironagefurniture.tools;

import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.GsonBuilder;
import net.minecraft.init.Bootstrap;
import net.minecraft.util.math.AxisAlignedBB;
import zone.moddev.mc.ironagefurniture.api.Blocks.DrawerUnit;
import zone.moddev.mc.ironagefurniture.api.Blocks.Bench;
import zone.moddev.mc.ironagefurniture.api.Blocks.SingleWoodBed;
import zone.moddev.mc.ironagefurniture.api.Blocks.DoubleWoodBed;
import zone.moddev.mc.ironagefurniture.api.Blocks.SingleCanopyBed;
import zone.moddev.mc.ironagefurniture.api.Blocks.DoubleCanopyBed;
import zone.moddev.mc.ironagefurniture.api.Blocks.BackBench;
import zone.moddev.mc.ironagefurniture.api.Blocks.PaddedBench;
import zone.moddev.mc.ironagefurniture.api.Blocks.PaddedBackBench;
import zone.moddev.mc.ironagefurniture.api.Blocks.Chair;
import zone.moddev.mc.ironagefurniture.api.Blocks.DiningChair;
import zone.moddev.mc.ironagefurniture.api.Blocks.ShortStool;
import zone.moddev.mc.ironagefurniture.api.Blocks.TallStool;
import zone.moddev.mc.ironagefurniture.api.Blocks.HalfDrawerUnit;
import zone.moddev.mc.ironagefurniture.api.Blocks.ShelvingUnit;
import zone.moddev.mc.ironagefurniture.api.Blocks.ToolRack;
import zone.moddev.mc.skysfurniturecore.api.storage.DrawerDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.BenchType;
import zone.moddev.mc.skysfurniturecore.api.bedding.BedFrameDefinition;

/** Build-only bridge from the actual content definitions to the conventional JSON model generator. */
public final class FurnitureDefinitionExporter {

	public static void main(String[] args) throws Exception {
		Bootstrap.register();
		Map<String, Object> geometry = new LinkedHashMap<>();
		geometry.put("drawers", drawers(DrawerUnit.DESIGN));
		geometry.put("halfDrawers", drawers(HalfDrawerUnit.DESIGN));
		Map<String, Object> shelving = new LinkedHashMap<>();
		shelving.put("depth", ShelvingUnit.DESIGN.getDepth() * 16);
		shelving.put("thickness", ShelvingUnit.DESIGN.getBoardThickness() * 16);
		Map<String, Double> levels = new LinkedHashMap<>();
		ShelvingUnit.DESIGN.getLevels().forEach(level -> levels.put(level.getKey(), level.getSurfaceHeight() * 16));
		shelving.put("levels", levels);
		geometry.put("shelving", shelving);
		Map<String, Object> rack = new LinkedHashMap<>(box(ToolRack.DESIGN.getFrame()));
		java.util.ArrayList<Double> pegs = new java.util.ArrayList<>();
		for (int index = 0; index < ToolRack.DESIGN.getSlots(); index++) pegs.add(ToolRack.DESIGN.getX(index) * 16);
		java.util.Collections.sort(pegs);
		rack.put("pegs", pegs);
		geometry.put("toolRack", rack);
		Map<String, Object> seating = new LinkedHashMap<>();
		seating.put("bench", seating(Bench.FRAME));
		seating.put("bench_back", seating(BackBench.FRAME));
		seating.put("bench_padded", seating(PaddedBench.FRAME));
		seating.put("bench_back_padded", seating(PaddedBackBench.FRAME));
		seating.put("classic", seating(Chair.FRAME));
		seating.put("dining", seating(DiningChair.FRAME));
		seating.put("stool_short", seating(ShortStool.DESIGN.getFrame()));
		seating.put("stool_tall", seating(TallStool.DESIGN.getFrame()));
		geometry.put("seating", seating);
		Map<String, Object> beds = new LinkedHashMap<>();
		beds.put("wood", bed(SingleWoodBed.FRAME));
		beds.put("wood_double", bed(DoubleWoodBed.FRAME));
		beds.put("canopy", bed(SingleCanopyBed.FRAME));
		beds.put("canopy_double", bed(DoubleCanopyBed.FRAME));
		geometry.put("beds", beds);
		// Build-only variation proves dimensions affect the generated artwork without changing registered content.
		BedFrameDefinition alternative = SingleWoodBed.FRAME.toBuilder()
			.widthPixels(14).depthPixels(14).mattressBottomPixels(6).build();
		Map<String, Object> bedDimensionProbe = new LinkedHashMap<>();
		bedDimensionProbe.put("wood", bed(alternative));
		bedDimensionProbe.put("wood_double", bed(alternative));
		bedDimensionProbe.put("canopy", bed(alternative.toBuilder().canopyThicknessPixels(2).build()));
		bedDimensionProbe.put("canopy_double", bed(alternative.toBuilder().canopyThicknessPixels(2).build()));
		geometry.put("bedDimensionProbe", bedDimensionProbe);
		geometry.put("construction", ConstructionModelDefinitions.export());
		Path destination = Paths.get(args[0]);
		Files.createDirectories(destination.getParent());
		try (Writer writer = Files.newBufferedWriter(destination, StandardCharsets.UTF_8)) {
			new GsonBuilder().setPrettyPrinting().create().toJson(geometry, writer);
		}
	}

	private static Map<String, Object> bed(BedFrameDefinition frame) {
		Map<String, Object> result = new LinkedHashMap<>();
		result.put("railThickness", frame.getRailThicknessPixels());
		result.put("postWidth", frame.getPostWidthPixels());
		for (BedFrameDefinition.End end : BedFrameDefinition.End.values()) {
			Map<String, Object> widths = new LinkedHashMap<>();
			for (BedFrameDefinition.WidthPart width : BedFrameDefinition.WidthPart.values()) {
				Map<String, Object> levels = new LinkedHashMap<>();
				for (BedFrameDefinition.Level level : BedFrameDefinition.Level.values()) {
					if (level == BedFrameDefinition.Level.UPPER && !frame.hasCanopy()) {
						continue;
					}
					Map<String, Object> parts = new LinkedHashMap<>();
					frame.getModelParts(end, width, level).forEach((name, shape) -> parts.put(name, box(shape)));
					levels.put(level.name().toLowerCase(java.util.Locale.ROOT), parts);
				}
				widths.put(width.name().toLowerCase(java.util.Locale.ROOT), levels);
			}
			result.put(end.name().toLowerCase(java.util.Locale.ROOT), widths);
		}
		return result;
	}

	private static Map<String, Object> seating(SeatFrameDefinition frame) {
		Map<String, Object> variants = new LinkedHashMap<>();
		for (BenchType type : BenchType.values()) {
			Map<String, Object> parts = new LinkedHashMap<>();
			frame.getModelParts(type).forEach((name, shape) -> parts.put(name, box(shape)));
			Map<String, Object> variant = new LinkedHashMap<>();
			variant.put("parts", parts);
			variant.put("outline", box(frame.getModelOutline(type)));
			variants.put(type.getName(), variant);
		}
		return variants;
	}

	private static Map<String, Object> drawers(StorageDefinition definition) {
		Map<String, Object> drawers = new LinkedHashMap<>();
		for (DrawerDefinition drawer : definition.getDrawers()) {
			Map<String, Object> part = new LinkedHashMap<>(box(drawer.getBody(definition)));
			part.put("travel", drawer.getTravel(definition) * 16);
			drawers.put(drawer.getKey(), part);
		}
		return drawers;
	}

	static Map<String, List<Double>> box(AxisAlignedBB bounds) {
		Map<String, List<Double>> box = new LinkedHashMap<>();
		box.put("from", Arrays.asList(bounds.minX * 16, bounds.minY * 16, bounds.minZ * 16));
		box.put("to", Arrays.asList(bounds.maxX * 16, bounds.maxY * 16, bounds.maxZ * 16));
		return box;
	}
}
