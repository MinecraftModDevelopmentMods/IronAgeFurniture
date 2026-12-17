package zone.moddev.mc.ironagefurniture.api.Blocks;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.BeforeClass;
import org.junit.Test;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Bootstrap;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

public class BedFlammabilityTest {
	@BeforeClass public static void bootstrap() { Bootstrap.register(); }

	@Test public void everyWoodenBedPartBurnsLikeAChair() {
		assertBurnsLikeChair(new SingleWoodBed(Material.WOOD, 10, 3));
		assertBurnsLikeChair(new DoubleWoodBed(Material.WOOD, 10, 3));
	}

	@Test public void everyCanopyBedPartBurnsLikeAChair() {
		assertBurnsLikeChair(new SingleCanopyBed(Material.WOOD, 10, 3));
		DoubleCanopyBed owner = new DoubleCanopyBed(Material.WOOD, 10, 3, new net.minecraft.util.ResourceLocation("test:right"));
		assertBurnsLikeChair(owner);
		assertBurnsLikeChair(owner.getBedDefinition().getHiddenBlock("right"));
	}

	private static void assertBurnsLikeChair(Block bed) {
		Chair chair = new Chair(Material.WOOD, "test_chair", 10, 1);
		BlockPos pos = new BlockPos(0, 64, 0);
		for (IBlockState state : bed.getBlockState().getValidStates()) {
			for (EnumFacing face : EnumFacing.values()) {
				assertEquals(state + " / " + face, chair.getFlammability(null, pos, face),
						bed.getFlammability(null, pos, face));
				assertEquals(state + " / " + face, chair.getFireSpreadSpeed(null, pos, face),
						bed.getFireSpreadSpeed(null, pos, face));
				assertTrue(bed.isFlammable(null, pos, face));
			}
		}
	}
}
