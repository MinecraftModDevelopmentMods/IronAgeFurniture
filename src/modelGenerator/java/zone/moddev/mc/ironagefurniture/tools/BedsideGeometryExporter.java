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

import zone.moddev.mc.ironagefurniture.api.Blocks.BedsideCabinet;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance.Part;
import zone.moddev.mc.skysfurniturecore.api.storage.DrawerDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageDefinition;

import net.minecraft.util.math.AxisAlignedBB;

/** Build-only export of the actual content definition. Never included in a mod JAR. */
public final class BedsideGeometryExporter {

	public static void main(String[] args) throws Exception {
		StorageDefinition definition = BedsideCabinet.Design.STORAGE;
		Map<String, Object> geometry = new LinkedHashMap<>();
		Map<String, String> appearance = new LinkedHashMap<>();
		for (Part part : Part.values()) {
			appearance.put(part.name().toLowerCase(java.util.Locale.ROOT), definition.getAppearance().getTexture(part));
		}
		geometry.put("appearance", appearance);

		Map<String, Object> frame = new LinkedHashMap<>();
		definition.getFrameParts().forEach((name, bounds) -> frame.put(name, box(bounds)));
		geometry.put("frame", frame);
		geometry.put("panelThickness", definition.getFrame().getPanelThicknessPixels());
		geometry.put("front", definition.getFrame().getFrontPixels());

		Map<String, Object> drawers = new LinkedHashMap<>();
		for (DrawerDefinition drawer : definition.getDrawers()) {
			Map<String, Object> details = new LinkedHashMap<>(box(drawer.getBody(definition)));
			details.put("travel", drawer.getTravel(definition) * 16);
			drawers.put(drawer.getKey(), details);
		}
		geometry.put("drawers", drawers);

		Path destination = Paths.get(args[0]);
		Files.createDirectories(destination.getParent());
		try (Writer writer = Files.newBufferedWriter(destination, StandardCharsets.UTF_8)) {
			new GsonBuilder().setPrettyPrinting().create().toJson(geometry, writer);
		}
	}

	private static Map<String, List<Double>> box(AxisAlignedBB bounds) {
		Map<String, List<Double>> box = new LinkedHashMap<>();
		box.put("from", Arrays.asList(bounds.minX * 16, bounds.minY * 16, bounds.minZ * 16));
		box.put("to", Arrays.asList(bounds.maxX * 16, bounds.maxY * 16, bounds.maxZ * 16));
		return box;
	}
}
