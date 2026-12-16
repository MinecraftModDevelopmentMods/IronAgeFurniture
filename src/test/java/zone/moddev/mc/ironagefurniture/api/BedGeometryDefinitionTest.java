package zone.moddev.mc.ironagefurniture.api;

import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.BeforeClass;
import org.junit.Test;

import zone.moddev.mc.ironagefurniture.api.Blocks.SingleWoodBed;
import zone.moddev.mc.ironagefurniture.api.Blocks.DoubleWoodBed;
import zone.moddev.mc.ironagefurniture.api.Blocks.SingleCanopyBed;
import zone.moddev.mc.ironagefurniture.api.Blocks.DoubleCanopyBed;
import zone.moddev.mc.skysfurniturecore.api.bedding.BedDefinition;
import zone.moddev.mc.skysfurniturecore.api.bedding.BedFrameDefinition;
import zone.moddev.mc.skysfurniturecore.api.bedding.BedFrameDefinition.End;
import zone.moddev.mc.skysfurniturecore.api.bedding.BedFrameDefinition.Level;
import zone.moddev.mc.skysfurniturecore.api.bedding.BedFrameDefinition.WidthPart;
import zone.moddev.mc.skysfurniturecore.api.bedding.MultipartBedBlock;
import zone.moddev.mc.skysfurniturecore.api.geometry.FurnitureBounds;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Bootstrap;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

public class BedGeometryDefinitionTest {

	@BeforeClass
	public static void bootstrap() {
		Bootstrap.register();
	}

	@Test
	public void everyBedCellKeepsItsLegacyBoundsAndMetadataInAllFacings() {
		SingleCanopyBed single = new SingleCanopyBed(Material.WOOD, 10, 2);
		DoubleCanopyBed left = new DoubleCanopyBed(Material.WOOD, 10, 2, new net.minecraft.util.ResourceLocation("test:right"));
		MultipartBedBlock right = (MultipartBedBlock)left.getBedDefinition().getHiddenBlock("right");
		MultipartBedBlock[] beds = {new SingleWoodBed(Material.WOOD, 10, 2),
			new DoubleWoodBed(Material.WOOD, 10, 2), single, left, right};
		int[] sizes = {2, 4, 4, 8, 8};

		for (int index = 0; index < beds.length; index++) {
			MultipartBedBlock bed = beds[index];
			assertEquals(sizes[index], bed.getBedDefinition().getCells().size());
			for (BedDefinition.Cell cell : bed.getBedDefinition().getCells()) {
				boolean upper = cell.getKey().endsWith("upper");
				boolean head = cell.getKey().contains("head");
				AxisAlignedBB legacy = upper ? new AxisAlignedBB(0, 13D / 16, 0, 1, 1, 1)
					: new AxisAlignedBB(0, 5D / 16, head ? 1D / 16 : 0, 1, 10D / 16, head ? 1 : 15D / 16);

				for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
					IBlockState state = cell.getState(facing);
					MultipartBedBlock owner = (MultipartBedBlock)state.getBlock();
					assertEquals(FurnitureBounds.rotate(legacy, facing), owner.getBoundingBox(state, null, BlockPos.ORIGIN));
					assertEquals(state, owner.getStateFromMeta(owner.getMetaFromState(state)));
					int part = head ? 1 : 0;
					int expected = facing.getHorizontalIndex();
					if (owner instanceof SingleWoodBed || owner instanceof DoubleWoodBed) {
						expected += part * 4 + (cell.getKey().startsWith("right") ? 8 : 0);
					} else {
						expected += (part * 2 + (upper ? 1 : 0)) * 4;
					}
					assertEquals(expected, owner.getMetaFromState(state));
				}
			}
		}
	}

	@Test
	public void actualModelsUseTheSameConstructionPiecesAsTheBlockBounds() throws Exception {
		JsonObject artwork = read("gradle/furniture-assets/bed-models.json").getAsJsonObject("parts");
		for (Map.Entry<String, com.google.gson.JsonElement> entry : artwork.entrySet()) {
			JsonObject part = entry.getValue().getAsJsonObject();
			BedFrameDefinition frame;
			switch (part.get("frame").getAsString()) {
			case "wood": frame = SingleWoodBed.FRAME; break;
			case "wood_double": frame = DoubleWoodBed.FRAME; break;
			case "canopy": frame = SingleCanopyBed.FRAME; break;
			case "canopy_double": frame = DoubleCanopyBed.FRAME; break;
			default: throw new AssertionError("Unknown bed frame");
			}
			End end = End.valueOf(part.get("end").getAsString().toUpperCase(java.util.Locale.ROOT));
			WidthPart width = WidthPart.valueOf(part.get("side").getAsString().toUpperCase(java.util.Locale.ROOT));
			Level level = Level.valueOf(part.get("level").getAsString().toUpperCase(java.util.Locale.ROOT));
			Map<String, AxisAlignedBB> pieces = frame.getModelParts(end, width, level);
			JsonObject model = read("src/main/resources/assets/ironagefurniture/models/block/template_" + entry.getKey() + ".json");

			for (Map.Entry<String, com.google.gson.JsonElement> role : part.getAsJsonObject("roles").entrySet()) {
				JsonObject cube = model.getAsJsonArray("elements").get(role.getValue().getAsInt()).getAsJsonObject();
				AxisAlignedBB expected = pieces.get(role.getKey());
				assertEquals(entry.getKey() + ": " + role.getKey(), expected,
					new AxisAlignedBB(cube.getAsJsonArray("from").get(0).getAsDouble() / 16,
						cube.getAsJsonArray("from").get(1).getAsDouble() / 16, cube.getAsJsonArray("from").get(2).getAsDouble() / 16,
						cube.getAsJsonArray("to").get(0).getAsDouble() / 16, cube.getAsJsonArray("to").get(1).getAsDouble() / 16,
						cube.getAsJsonArray("to").get(2).getAsDouble() / 16));
			}
			if (level == Level.LOWER) {
				assertEquals(pieces.get("mattress").minY, frame.getBounds(end, width).minY, 0);
				if (end == End.HEAD) {
					assertEquals(pieces.get("pillow").maxY, frame.getBounds(end, width).maxY, 0);
				}
			}
		}
	}

	private static JsonObject read(String path) throws Exception {
		try (java.io.Reader reader = Files.newBufferedReader(Paths.get(path), StandardCharsets.UTF_8)) {
			return new JsonParser().parse(reader).getAsJsonObject();
		}
	}
}
