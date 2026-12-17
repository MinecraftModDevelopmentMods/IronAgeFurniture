package zone.moddev.mc.ironagefurniture.api;

import static org.junit.Assert.*;

import org.junit.BeforeClass;
import org.junit.Test;

import net.minecraft.init.Bootstrap;

import zone.moddev.mc.ironagefurniture.api.Blocks.StorageExampleWardrobe;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance.Part;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageLayoutDefinition;

public class StorageExampleDefinitionTest {

	@BeforeClass
	public static void bootstrap() {
		Bootstrap.register();
	}

	@Test
	public void wardrobeHasTheRequestedFootprintAndIndependentCapacities() {
		StorageLayoutDefinition layout = StorageExampleWardrobe.Design.LAYOUT;
		assertEquals(3, layout.getColumns());
		assertEquals(3, layout.getHeightBlocks());
		assertEquals(8, layout.getCells().size());
		assertEquals("minecraft:blocks/planks_oak", layout.getAppearance().getTexture(Part.WOOD));
		assertEquals("minecraft:blocks/planks_oak", layout.getAppearance().getTexture(Part.FRAME));
		assertEquals("minecraft:blocks/iron_block", layout.getAppearance().getTexture(Part.HANDLE));
		assertEquals(108, layout.getStorage().getDrawer("wide_cupboard").getSlots());
		assertEquals(54, layout.getStorage().getDrawer("tall_cupboard").getSlots());
		for (String row : new String[] {"upper", "lower"}) {
			for (String column : new String[] {"left", "middle", "right"}) {
				assertEquals(9, layout.getStorage().getDrawer(row + "_" + column).getSlots());
			}
		}
		assertEquals(4, new StorageExampleWardrobe().getBlockState().getValidStates().size());
	}
}
