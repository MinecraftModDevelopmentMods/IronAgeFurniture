package zone.moddev.mc.ironagefurniture.api.Blocks;

import static org.junit.Assert.*;

import org.junit.BeforeClass;
import org.junit.Test;

import zone.moddev.mc.skysfurniturecore.api.block.LampBlock.Mount;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition.Link;
import zone.moddev.mc.ironagefurniture.api.lighting.IafLighting;

import net.minecraft.block.material.Material;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

public class CandleDefinitionTest {

	@BeforeClass
	public static void bootstrap() {
		Bootstrap.register();
	}

	@Test
	public void wallAndUnlitFormsInheritOnlyTheirSharedCandleRules() {
		LightSourceCandleFloor floor = new LightSourceCandleFloor(Material.CIRCUITS, "floor", 1, .1F);
		LightSourceCandleFloorUnlit unlit = new LightSourceCandleFloorUnlit(Material.CIRCUITS, "unlit", 1, .1F);
		LightSourceCandleWall wall = new LightSourceCandleWall(Material.CIRCUITS, "wall", 1, .1F);
		LightSourceCandleWallUnlit wallUnlit = new LightSourceCandleWallUnlit(Material.CIRCUITS, "wallUnlit", 1, .1F);

		assertDesign(floor, Mount.FLOOR, 12, false);
		assertDesign(unlit, Mount.FLOOR, 0, true);
		assertDesign(wall, Mount.WALL, 12, false);
		assertDesign(wallUnlit, Mount.WALL, 0, true);
		assertEquals(0, floor.getLightDefinition().getGeometry().get(EnumFacing.NORTH).outline.minY, 0);
		assertEquals(5D / 16, wall.getLightDefinition().getGeometry().get(EnumFacing.SOUTH).outline.minY, 0);
	}

	@Test
	public void flameSourcesRequireAnActualFlameItem() {
		assertTrue(IafLighting.isFlameIgniter(new ItemStack(Blocks.TORCH)));
		assertFalse(IafLighting.isFlameIgniter(new ItemStack(Blocks.TORCH, 0)));
		assertFalse(IafLighting.isFlameIgniter(new ItemStack(Blocks.REDSTONE_TORCH)));
		assertFalse(IafLighting.isFlameIgniter(new ItemStack(Items.STICK)));
		assertFalse(IafLighting.isFlameIgniter(null));
	}

	@Test
	public void variantInheritanceRetainsFacingOnlyMetadata() {
		LightSourceCandleFloor[] forms = {
			new LightSourceCandleFloor(Material.CIRCUITS, "floor", 1, .1F),
			new LightSourceCandleFloorUnlit(Material.CIRCUITS, "unlit", 1, .1F),
			new LightSourceCandleWall(Material.CIRCUITS, "wall", 1, .1F),
			new LightSourceCandleWallUnlit(Material.CIRCUITS, "wallUnlit", 1, .1F)
		};

		for (LightSourceCandleFloor form : forms) {
			assertEquals(1, form.getBlockState().getProperties().size());

			for (int meta = 0; meta < 16; meta++) {
				assertEquals(meta & 3, form.getMetaFromState(form.getStateFromMeta(meta)));
			}
		}
	}

	private static void assertDesign(LightSourceCandleFloor block, Mount mount, int brightness, boolean unlit) {
		LightDefinition definition = block.getLightDefinition();
		assertSame(mount, definition.getMount());
		assertEquals(brightness, block.getLightValue(block.getDefaultState(), null, BlockPos.ORIGIN));
		assertSame(Link.UNLIT, definition.getUse(new ItemStack(Items.WATER_BUCKET)).getTarget());
		assertNull(definition.getUse(null));
		assertNull(definition.getUse(new ItemStack(Items.STICK)));

		if (unlit) {
			assertSame(Link.LIT, definition.getUse(new ItemStack(Blocks.TORCH)).getTarget());
			assertEquals(0, definition.getUse(new ItemStack(Blocks.TORCH)).getToolDamage());
			assertSame(Link.LIT, definition.getUse(new ItemStack(Items.FLINT_AND_STEEL)).getTarget());
			assertEquals(1, definition.getUse(new ItemStack(Items.FLINT_AND_STEEL)).getToolDamage());
			assertSame(Link.LIT, definition.getPoweredTarget());
			assertEquals(2, definition.getPowerDelayTicks());
		} else {
			assertNull(definition.getUse(new ItemStack(Blocks.TORCH)));
			assertNull(definition.getUse(new ItemStack(Items.FLINT_AND_STEEL)));
			assertNull(definition.getPoweredTarget());
		}
	}
}
