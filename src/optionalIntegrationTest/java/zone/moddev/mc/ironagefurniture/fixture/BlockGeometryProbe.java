package zone.moddev.mc.ironagefurniture.fixture;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.google.gson.GsonBuilder;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;

/** Run the same independent probe with old and new runtime JARs, in separate disposable worlds. */
final class BlockGeometryProbe {

	private BlockGeometryProbe() { }

	static boolean run(MinecraftServer server) {
		String destination = System.getProperty("iaf.probe.blockGeometry");
		if (destination == null) {
			return false;
		}

		try {
			WorldServer world = server.worldServerForDimension(0);
			BlockPos origin = new BlockPos(900, 150, 900);
			Map<String, Object> inventory = new TreeMap<>();
			for (Block block : Block.REGISTRY) {
				if (!block.getRegistryName().getResourceDomain().equals("ironagefurniture")) {
					continue;
				}

				List<Map<String, Object>> states = new ArrayList<>();
				for (int metadata = 0; metadata < 16; metadata++) {
					Map<String, Object> entry = new TreeMap<>();
					try {
						IBlockState state = block.getStateFromMeta(metadata);
						entry.put("metadata", block.getMetaFromState(state));
						entry.put("blockId", Block.getIdFromBlock(block));
						entry.put("stateId", Block.getStateId(state));
						entry.put("itemId", net.minecraft.item.Item.getIdFromItem(net.minecraft.item.Item.getItemFromBlock(block)));
						Map<String, String> properties = new TreeMap<>();
						state.getProperties().forEach((key, value) -> properties.put(key.getName(), value.toString()));
						entry.put("properties", properties);
						entry.put("outline", box(block.getBoundingBox(state, world, origin)));
						List<AxisAlignedBB> collisions = new ArrayList<>();
						block.addCollisionBoxToList(state, world, origin,
							new AxisAlignedBB(origin).expand(8, 8, 8), collisions, null);
						List<List<Double>> local = new ArrayList<>();
						for (AxisAlignedBB collision : collisions) {
							local.add(box(collision.offset(-origin.getX(), -origin.getY(), -origin.getZ())));
						}
						entry.put("collision", local);
						entry.put("hardness", block.getBlockHardness(state, world, origin));
						entry.put("resistance", block.getExplosionResistance(null));
						entry.put("fullCube", block.isFullCube(state));
						entry.put("opaque", block.isOpaqueCube(state));
					} catch (RuntimeException unsupportedMetadata) {
						entry.put("unsupported", unsupportedMetadata.getClass().getName());
					}
					states.add(entry);
				}
				inventory.put(block.getRegistryName().toString(), states);
			}

			if (inventory.size() < 100) {
				throw new IllegalStateException("Furniture registry was not fully populated");
			}
			Files.write(Paths.get(destination), new GsonBuilder().setPrettyPrinting().create()
				.toJson(inventory).getBytes(StandardCharsets.UTF_8));
			org.apache.logging.log4j.LogManager.getLogger("BlockGeometryProbe")
				.info("IAF BLOCK GEOMETRY PASSED: {} blocks, {} metadata cases", inventory.size(), inventory.size() * 16);
		} catch (Exception failure) {
			throw new IllegalStateException("Block geometry export failed", failure);
		} finally {
			server.initiateShutdown();
		}
		return true;
	}

	private static List<Double> box(AxisAlignedBB box) {
		return box == null ? null : Arrays.asList(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
	}
}
