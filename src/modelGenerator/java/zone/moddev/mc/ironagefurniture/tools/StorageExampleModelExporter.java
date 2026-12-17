package zone.moddev.mc.ironagefurniture.tools;

import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.GsonBuilder;

import zone.moddev.mc.ironagefurniture.api.Blocks.StorageExampleWardrobe;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance.Part;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageCellDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageLayoutDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.StoragePanel;

import net.minecraft.util.math.AxisAlignedBB;

/** The inventory icon is a scaled copy of the actual closed panel geometry. */
public final class StorageExampleModelExporter {

	public static void main(String[] args) throws Exception {
		StorageLayoutDefinition layout = StorageExampleWardrobe.Design.LAYOUT;
		double divisor = Math.max(layout.getColumns(), layout.getHeightBlocks());
		List<StoragePanel> panels = new ArrayList<>(layout.getFramePanels());
		for (StorageCellDefinition cell : layout.getCells()) panels.addAll(layout.getCellPanels(cell.getKey(), false));
		Map<String, Object> model = new LinkedHashMap<>();
		Map<String, String> textures = new LinkedHashMap<>();
		for (Part part : Part.values()) {
			if (panels.stream().anyMatch(panel -> panel.texture == part)) {
				textures.put(part.name().toLowerCase(java.util.Locale.ROOT), layout.getAppearance().getTexture(part));
			}
		}
		textures.put("particle", layout.getAppearance().getTexture(Part.WOOD));
		model.put("textures", textures);
		List<Object> elements = new ArrayList<>();
		for (StoragePanel panel : panels) {
			AxisAlignedBB bounds = panel.getBounds();
			Map<String, Object> element = new LinkedHashMap<>();
			double centreDepth = 8 - 8 / divisor;
			element.put("from", Arrays.asList(bounds.minX * 16 / divisor, bounds.minY * 16 / divisor, centreDepth + bounds.minZ * 16 / divisor));
			element.put("to", Arrays.asList(bounds.maxX * 16 / divisor, bounds.maxY * 16 / divisor, centreDepth + bounds.maxZ * 16 / divisor));
			Map<String, Object> faces = new LinkedHashMap<>();
			for (String face : Arrays.asList("north", "south", "east", "west", "up", "down")) {
				Map<String, Object> data = new LinkedHashMap<>();
				data.put("uv", Arrays.asList(0, 0, 16, 16));
				data.put("texture", "#" + panel.texture.name().toLowerCase(java.util.Locale.ROOT));
				faces.put(face, data);
			}
			element.put("faces", faces);
			elements.add(element);
		}
		model.put("elements", elements);
		Map<String, Object> gui = new LinkedHashMap<>();
		gui.put("rotation", Arrays.asList(20, 225, 0));
		gui.put("translation", Arrays.asList(0, 0, 0));
		gui.put("scale", Arrays.asList(0.9, 0.9, 0.9));
		Map<String, Object> display = new LinkedHashMap<>();
		display.put("gui", gui);
		model.put("display", display);
		Path destination = Paths.get(args[0]);
		Files.createDirectories(destination.getParent());
		try (Writer writer = Files.newBufferedWriter(destination, StandardCharsets.UTF_8)) {
			new GsonBuilder().setPrettyPrinting().create().toJson(model, writer);
		}
	}
}
