package zone.moddev.mc.ironagefurniture.api;

import static org.junit.Assert.*;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.DirectoryStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;

import org.junit.BeforeClass;
import org.junit.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import zone.moddev.mc.ironagefurniture.api.Blocks.BedsideCabinet;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance.Part;
import zone.moddev.mc.skysfurniturecore.api.storage.DrawerDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageDefinition;

import net.minecraft.init.Bootstrap;
import net.minecraft.util.math.AxisAlignedBB;

public class BedsideCabinetDefinitionTest {

	@BeforeClass
	public static void bootstrap() {
		Bootstrap.register();
	}

	@Test
	public void drawersUseTheRegisteredGeometryAndCoreDefaults() {
		StorageDefinition definition = BedsideCabinet.DEFINITION;
		DrawerDefinition upper = definition.getDrawers()[0];
		DrawerDefinition lower = definition.getDrawers()[1];
		AxisAlignedBB previousLower = new AxisAlignedBB(3.125D / 16, 3.125D / 16, 7.0D / 16,
			12.875D / 16, 6.125D / 16, 14.5D / 16);

		assertEquals(previousLower, lower.getBody(definition));
		assertEquals(previousLower.offset(0, 3.75D / 16, 0), upper.getBody(definition));
		assertEquals(1.5D / 16, lower.getTravel(definition), 0);
		assertEquals(1.5D / 16, upper.getTravel(definition), 0);
		assertEquals("lower_open", lower.getOpenProperty().getName());
		assertEquals("upper_open", upper.getOpenProperty().getName());
		assertEquals(lower.getBody(definition), lower.getInteractionBounds(definition));
		assertEquals(upper.getBody(definition), upper.getInteractionBounds(definition));
		assertEquals("Drawer:upper", upper.getSavedItemsTag());
		assertEquals("Drawer:lower", lower.getSavedItemsTag());
		assertEquals("Open:upper", upper.getOpenStateTag());
		assertEquals("Open:lower", lower.getOpenStateTag());
	}

	@Test
	public void inferredFrameAndTopKeepTheExistingShape() {
		AxisAlignedBB[] previousFrame = {
			pixels(1, 10.5, 1, 15, 12, 15),
			pixels(2, 2, 2, 14, 3, 14),
			pixels(2, 3, 2, 3, 10.5, 14),
			pixels(13, 3, 2, 14, 10.5, 14),
			pixels(3, 3, 2, 13, 10.5, 3),
			pixels(3, 6.25, 3, 13, 6.75, 14),
			pixels(2, 0, 2, 4, 2, 4),
			pixels(12, 0, 2, 14, 2, 4),
			pixels(2, 0, 12, 4, 2, 14),
			pixels(12, 0, 12, 14, 2, 14)
		};

		assertEquals(new HashSet<>(Arrays.asList(previousFrame)),
			new HashSet<>(BedsideCabinet.DEFINITION.getFrameParts().values()));
		assertEquals(pixels(1, 12, 1, 15, 12, 15), BedsideCabinet.TOP.getBounds());
		assertEquals(9, BedsideCabinet.DEFINITION.getDrawer("upper").getSlots());
		assertEquals(9, BedsideCabinet.DEFINITION.getDrawer("lower").getSlots());
	}

	@Test
	public void appearanceKeepsEveryWoodBindingAndTheExistingMaterialRoles() throws Exception {
		FurnitureAppearance appearance = BedsideCabinet.Design.STORAGE.getAppearance();
		assertEquals("#planks", appearance.getTexture(Part.WOOD));
		assertEquals("#planks", appearance.getTexture(Part.FRAME));
		assertEquals("#log", appearance.getTexture(Part.FEET));
		assertEquals("#log", appearance.getTexture(Part.HANDLE));

		String prefix = "bedside_cabinet_wood_ironage_";
		try (DirectoryStream<Path> models = Files.newDirectoryStream(Paths.get(
				"src/main/resources/assets/ironagefurniture/models/block"), prefix + "*_closed.json")) {
			int woods = 0;

			for (Path path : models) {
				String model = path.getFileName().toString();
				String wood = model.substring(prefix.length(), model.length() - "_closed.json".length());
				try (Reader chairReader = Files.newBufferedReader(Paths.get(
						"src/main/resources/assets/ironagefurniture/models/block/chair_wood_ironage_classic_" + wood + ".json"), StandardCharsets.UTF_8)) {
					JsonObject chair = new JsonParser().parse(chairReader).getAsJsonObject().getAsJsonObject("textures");
					for (String state : new String[] {"closed", "lower_open", "upper_open", "both_open"}) {
						JsonObject textures = model(prefix + wood + "_" + state + ".json").getAsJsonObject("textures");
						assertEquals(wood, chair.get("0"), textures.get("log"));
						assertEquals(wood, chair.get("1"), textures.get("planks"));
					}
				}
				woods++;
			}

			assertEquals("Keep the full existing wood catalogue", 65, woods);
		}
	}

	@Test
	public void existingModelsMatchTheSharedFrameAndMovingDrawerBounds() throws Exception {
		for (String state : new String[] { "closed", "lower_open", "upper_open", "both_open" }) {
			JsonArray elements = model("template_bedside_cabinet_wood_ironage_" + state + ".json")
				.getAsJsonArray("elements");
			int index = 0;
			for (Map.Entry<String, AxisAlignedBB> part : BedsideCabinet.DEFINITION.getFrameParts().entrySet()) {
				assertEquals(part.getValue(), bounds(elements.get(index++).getAsJsonObject()));
			}

			for (String key : new String[] { "lower", "upper" }) {
				DrawerDefinition drawer = BedsideCabinet.DEFINITION.getDrawer(key);
				AxisAlignedBB modelBounds = bounds(elements.get(index++).getAsJsonObject());
				for (int part = 1; part < 6; part++) {
					modelBounds = modelBounds.union(bounds(elements.get(index++).getAsJsonObject()));
				}

				boolean open = state.equals("both_open") || state.equals(key + "_open");
				AxisAlignedBB body = drawer.getBody(BedsideCabinet.DEFINITION);
				assertEquals(open ? body.offset(0, 0, drawer.getTravel(BedsideCabinet.DEFINITION)) : body, modelBounds);
			}
		}
	}

	private static JsonObject model(String name) throws Exception {
		try (Reader reader = Files.newBufferedReader(Paths.get(
				"src/main/resources/assets/ironagefurniture/models/block", name), StandardCharsets.UTF_8)) {
			return new JsonParser().parse(reader).getAsJsonObject();
		}
	}

	private static AxisAlignedBB bounds(JsonObject element) {
		JsonArray from = element.getAsJsonArray("from");
		JsonArray to = element.getAsJsonArray("to");
		return pixels(from.get(0).getAsDouble(), from.get(1).getAsDouble(), from.get(2).getAsDouble(),
			to.get(0).getAsDouble(), to.get(1).getAsDouble(), to.get(2).getAsDouble());
	}

	private static AxisAlignedBB pixels(double x, double y, double z, double maxX, double maxY, double maxZ) {
		return new AxisAlignedBB(x / 16, y / 16, z / 16, maxX / 16, maxY / 16, maxZ / 16);
	}
}
