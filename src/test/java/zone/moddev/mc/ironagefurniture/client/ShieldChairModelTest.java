package zone.moddev.mc.ironagefurniture.client;

import static org.junit.Assert.*;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.Test;

/** The in-world shield is rendered from its ItemStack, never from fixed banner geometry. */
public class ShieldChairModelTest {

	private JsonObject resource(String path) throws Exception {
		try (Reader reader = Files.newBufferedReader(Paths.get(
				"src/main/resources/assets/ironagefurniture", path), StandardCharsets.UTF_8)) {
			return new JsonParser().parse(reader).getAsJsonObject();
		}
	}

	@Test public void blockModelContainsOnlySeatAndSupportFrame() throws Exception {
		JsonArray elements = resource("models/block/template_chair_wood_ironage_shield.json")
				.getAsJsonArray("elements");
		assertEquals(12, elements.size());
		for (JsonElement element : elements) {
			JsonObject faces = element.getAsJsonObject().getAsJsonObject("faces");
			for (Map.Entry<String, JsonElement> face : faces.entrySet())
				assertNotEquals("#2", face.getValue().getAsJsonObject().get("texture").getAsString());
		}
	}

	@Test public void filledInventoryRestoresOriginalShieldGeometryForEveryWood() throws Exception {
		JsonArray original = resource("models/block/template_chair_wood_ironage_shield_inventory.json")
				.getAsJsonArray("elements");
		assertEquals(21, original.size());
		boolean shieldFace = false;
		for (JsonElement element : original) {
			JsonObject faces = element.getAsJsonObject().getAsJsonObject("faces");
			for (Map.Entry<String, JsonElement> face : faces.entrySet())
				shieldFace |= "#2".equals(face.getValue().getAsJsonObject().get("texture").getAsString());
		}
		assertTrue(shieldFace);

		int count = 0;
		try (DirectoryStream<Path> items = Files.newDirectoryStream(Paths.get(
				"src/main/resources/assets/ironagefurniture/models/item"), "chair_wood_ironage_shield_*.json")) {
			for (Path item : items) {
				String name = item.getFileName().toString();
				assertEquals("ironagefurniture:block/" + name.substring(0, name.length() - 5),
					resource("models/item/" + name).get("parent").getAsString());

				JsonObject filled = resource("models/item/shield_chair_filled/" + name);
				assertEquals("ironagefurniture:block/template_chair_wood_ironage_shield_inventory",
					filled.get("parent").getAsString());
				assertEquals(resource("models/block/" + name).getAsJsonObject("textures"),
					filled.getAsJsonObject("textures"));
				count++;
			}
		}
		assertEquals(65, count);
	}
}
