package zone.moddev.mc.ironagefurniture.api.Blocks;

import static org.junit.Assert.*;

import java.lang.reflect.Field;

import zone.moddev.mc.ironagefurniture.IronAgeFurnitureConfiguration;

import org.junit.BeforeClass;
import org.junit.Test;

import net.minecraft.block.material.Material;
import net.minecraft.init.Bootstrap;
import net.minecraft.util.math.BlockPos;

public class SconceHarvestTest {
	@BeforeClass public static void bootstrap() {
		Bootstrap.register();
		IronAgeFurnitureConfiguration.INTEGRATION_BASEMETALS = false;
	}

	@Test public void handsAndWrongToolsMustStillRecoverEverySconceFamily() {
		net.minecraft.block.Block[] blocks = {
			new LightHolderSconceFloor(Material.IRON, "test", 10, 4),
			new LightHolderSconceWall(Material.IRON, "test", 10, 4),
			new LightSourceSconceTorchFloorTwin(Material.IRON, "test", 10, 4),
			new LightSourceSconceTorchWallTwinUnlit(Material.IRON, "test", 10, 4),
			new LightSourceSconceCandleFloorUnlit(Material.IRON, "test", 10, 4, 4),
			new LightSourceSconceCandleWall(Material.IRON, "test", 10, 4, 4),
			new LightSourceSconceLavaFloor(Material.IRON, "test", 10, 4),
			new LightSourceSconceLavaWall(Material.IRON, "test", 10, 4),
			new LightSourceSconceRockSaltFloor(Material.IRON, "test", 10, 4)
		};
		for (net.minecraft.block.Block block : blocks) {
			assertTrue(block.getClass().getName(), block.canHarvestBlock(null, BlockPos.ORIGIN, null));
			assertEquals("pickaxe", block.getHarvestTool(block.getDefaultState()));
			assertEquals(1, block.getHarvestLevel(block.getDefaultState()));
		}
	}

	@Test
	public void extractingTheLightBaseKeepsTheOriginalIronHardness() throws Exception {
		Field hardness = net.minecraft.block.Block.class.getDeclaredField("blockHardness");
		hardness.setAccessible(true);
		assertEquals(4.0F, hardness.getFloat(new LightHolderSconceFloor(Material.IRON, "test", 10, 2)), 0.0F);
		assertEquals(6.0F, hardness.getFloat(new LightHolderSconceWall(Material.IRON, "test", 10, 6)), 0.0F);
	}
}
