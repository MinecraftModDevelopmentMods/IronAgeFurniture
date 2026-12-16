package zone.moddev.mc.ironagefurniture.fixture;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.google.gson.GsonBuilder;

import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition.Link;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Compares the effective light contracts against the old packaged runtime, without requiring the old factory. */
public final class LightingDefinitionProbe {

	private LightingDefinitionProbe() { }

	public static void write() {
		String output = System.getProperty("iaf.probe.lightingDefinitions");
		if (output == null) return;

		try {
			Map<String, Object> results = new TreeMap<>();

			for (Block block : Block.REGISTRY) {
				if (!"ironagefurniture".equals(block.getRegistryName().getResourceDomain())) continue;
				String type = block.getClass().getSimpleName();
				if (!type.startsWith("LightSource") && !type.startsWith("LightHolder")) continue;
				LightDefinition definition = definition(block);
				Map<String, Object> contract = new TreeMap<>();
				contract.put("brightness", definition.getBrightness());
				contract.put("effect", definition.getEffectKey().toString());
				contract.put("contentCount", definition.getContentCount());
				List<Link> roles = new ArrayList<>(Arrays.asList(Link.ITEM));

				if (type.contains("Sconce")) {
					roles.addAll(Arrays.asList(Link.HOLDER_ITEM, Link.WALL));
					contract.put("capacity", definition.getCapacity());
					contract.put("sourceItems", matchingItems(definition, "source"));
					contract.put("holderItems", matchingItems(definition, "holder"));

					if (type.startsWith("LightSource")) roles.addAll(Arrays.asList(Link.EMPTY, Link.CONTENT));
					if (type.contains("Torch") || type.contains("Candle")) {
						roles.addAll(Arrays.asList(Link.LIT, Link.UNLIT));
					}
					if (type.contains("Torch")) roles.add(Link.EXTRA);
					if (type.contains("Candle")) {
						List<String> counts = new ArrayList<>();

						for (int count = 1; count <= 4; count++) {
							for (boolean lit : new boolean[] {false, true}) {
								counts.add(id(definition.forCount(count, lit)));
								counts.add(id(definition.wallForCount(count, lit)));
							}
						}

						contract.put("countVariants", counts);
					}
				} else if (type.contains("Candle")) {
					roles.addAll(Arrays.asList(Link.WALL, Link.LIT, Link.UNLIT));
				}

				if (type.endsWith("RedFloor") || type.endsWith("RedWall") || type.equals("LightSourceRed")) {
					List<String> signals = new ArrayList<>();
					for (int level = 0; level <= 15; level++) signals.add(id(definition.forSignal(level)));
					contract.put("signalVariants", signals);
				}

				for (Link role : roles) contract.put(role.name(), id(definition.get(role)));
				results.put(block.getRegistryName().toString(), contract);
			}

			Files.write(Paths.get(output), new GsonBuilder().setPrettyPrinting().create().toJson(results).getBytes(StandardCharsets.UTF_8));
		} catch (ReflectiveOperationException | java.io.IOException exception) {
			throw new IllegalStateException("Cannot inspect registered light contracts", exception);
		}
	}

	private static LightDefinition definition(Block block) throws ReflectiveOperationException {
		for (Class<?> type = block.getClass(); type != null; type = type.getSuperclass()) {
			try {
				Method method = type.getDeclaredMethod("getLightDefinition");
				method.setAccessible(true);
				return (LightDefinition) method.invoke(block);
			} catch (NoSuchMethodException ignored) {
				// The concrete block may inherit its definition accessor.
			}
		}

		throw new NoSuchMethodException(block.getClass().getName());
	}

	private static List<String> matchingItems(LightDefinition definition, String role) {
		List<String> matches = new ArrayList<>();

		for (Item item : Item.REGISTRY) {
			ItemStack stack = new ItemStack(item);
			boolean accepted = role.equals("source") ? definition.isSource(stack) : definition.isHolder(stack);
			if (accepted) matches.add(item.getRegistryName().toString());
		}

		return matches;
	}

	private static String id(Block block) {
		return block == null ? "absent" : block.getRegistryName().toString();
	}
}
