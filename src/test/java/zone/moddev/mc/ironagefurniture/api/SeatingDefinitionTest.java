package zone.moddev.mc.ironagefurniture.api;

import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.BeforeClass;
import org.junit.Test;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import zone.moddev.mc.ironagefurniture.api.Blocks.BackBench;
import zone.moddev.mc.ironagefurniture.api.Blocks.Bench;
import zone.moddev.mc.ironagefurniture.api.Blocks.Chair;
import zone.moddev.mc.ironagefurniture.api.Blocks.DiningChair;
import zone.moddev.mc.ironagefurniture.api.Blocks.PaddedBackBench;
import zone.moddev.mc.ironagefurniture.api.Blocks.PaddedBench;
import zone.moddev.mc.ironagefurniture.api.Blocks.ShortStool;
import zone.moddev.mc.ironagefurniture.api.Blocks.TallStool;
import zone.moddev.mc.skysfurniturecore.api.seating.ChairBlock;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Bootstrap;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

public class SeatingDefinitionTest {

	private static final Path ASSETS = Paths.get("src/main/resources/assets/ironagefurniture");

	@BeforeClass
	public static void bootstrap() {
		Bootstrap.register();
	}

	@Test
	public void runtimeBoundsFollowActualModelsAndTheirBlockstateRotations() throws Exception {
		check(new Bench(Material.WOOD, 10, 1), "chair_wood_ironage_bench_single_oak");
		check(new BackBench(Material.WOOD, 10, 1), "chair_wood_ironage_bench_back_single_oak");
		check(new PaddedBench(Material.WOOD, 10, 1), "chair_wood_ironage_bench_padded_single_oak");
		check(new PaddedBackBench(Material.WOOD, 10, 1), "chair_wood_ironage_bench_back_padded_single_oak");
		check(new Chair(Material.WOOD, "test", 10, 1), "chair_wood_ironage_classic_oak");
		check(new DiningChair(Material.WOOD, "test", 10, 1), "chair_wood_ironage_dining_oak");
		check(new ShortStool(Material.WOOD, 10, 1), "chair_wood_ironage_stool_short_oak");
		check(new TallStool(Material.WOOD, 10, 1), "chair_wood_ironage_stool_tall_oak");
	}

	@Test
	public void namedFramesRetainExistingRiderHeights() {
		assertEquals(0.25, Bench.DESIGN.getHeight(false), 0.000000001);
		assertEquals(0.25, BackBench.DESIGN.getHeight(false), 0.000000001);
		assertEquals(0.25, PaddedBench.DESIGN.getHeight(false), 0.000000001);
		assertEquals(0.25, PaddedBackBench.DESIGN.getHeight(false), 0.000000001);
		assertEquals(0.3, Chair.DESIGN.getHeight(false), 0.000000001);
		assertEquals(0.3, DiningChair.DESIGN.getHeight(false), 0.000000001);
		assertEquals(0.25, ShortStool.DESIGN.getHeight(false), 0.000000001);
		assertEquals(0.6, TallStool.DESIGN.getHeight(false), 0.000000001);
	}

	private static void check(ChairBlock block, String name) throws Exception {
		JsonObject variants = read(ASSETS.resolve("blockstates/" + name + ".json")).getAsJsonObject("variants");
		for (IBlockState state : block.getBlockState().getValidStates()) {
			String key = variantKey(state);
			JsonObject variant = variants.getAsJsonObject(key);
			assertNotNull(name + ": " + key, variant);
			JsonObject model = model(variant.get("model").getAsString());
			double angle = Math.toRadians(variant.has("y") ? variant.get("y").getAsDouble() : 0);
			double[] min = {Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
			double[] max = {Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY};
			for (JsonElement entry : model.getAsJsonArray("elements")) {
				JsonObject element = entry.getAsJsonObject();
				for (int corner = 0; corner < 8; corner++) {
					double[] point = new double[3];
					for (int axis = 0; axis < 3; axis++) {
						point[axis] = element.getAsJsonArray((corner & 1 << axis) == 0 ? "from" : "to").get(axis).getAsDouble() / 16;
					}
					double x = point[0] - 0.5, z = point[2] - 0.5;
					point[0] = 0.5 + x * Math.cos(angle) - z * Math.sin(angle);
					point[2] = 0.5 + x * Math.sin(angle) + z * Math.cos(angle);
					for (int axis = 0; axis < 3; axis++) {
						min[axis] = Math.min(min[axis], point[axis]);
						max[axis] = Math.max(max[axis], point[axis]);
					}
				}
			}
			AxisAlignedBB actual = block.getBoundingBox(state, null, BlockPos.ORIGIN);
			double[] found = {actual.minX, actual.minY, actual.minZ, actual.maxX, actual.maxY, actual.maxZ};
			assertArrayEquals(name + ": " + key,
				new double[]{min[0], min[1], min[2], max[0], max[1], max[2]}, found, 0.0000001);
			assertEquals(block.getMetaFromState(state), block.getMetaFromState(block.getStateFromMeta(block.getMetaFromState(state))));
		}
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static String variantKey(IBlockState state) {
		List<String> parts = new ArrayList<>();
		state.getProperties().forEach((key, value) -> parts.add(key.getName() + "=" + ((IProperty)key).getName(value)));
		Collections.sort(parts);
		return String.join(",", parts);
	}

	private static JsonObject model(String reference) throws Exception {
		String path = reference.substring(reference.indexOf(':') + 1).replace("padded/", "");
		JsonObject model = read(ASSETS.resolve("models/" + (path.startsWith("block/") ? "" : "block/") + path + ".json"));
		return model.has("elements") ? model : model(model.get("parent").getAsString());
	}

	private static JsonObject read(Path path) throws Exception {
		try (java.io.Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
			return new JsonParser().parse(reader).getAsJsonObject();
		}
	}
}
