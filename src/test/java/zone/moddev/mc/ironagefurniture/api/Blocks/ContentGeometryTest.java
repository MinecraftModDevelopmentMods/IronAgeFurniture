package zone.moddev.mc.ironagefurniture.api.Blocks;

import static org.junit.Assert.*;

import org.junit.Test;

import net.minecraft.util.math.AxisAlignedBB;

public class ContentGeometryTest {

	@Test
	public void vaseBodyAndStemRetainTheirOriginalDimensions() {
		assertEquals(box(5.75, 0, 5.75, 10.25, 6, 10.25), GlassVaseBlock.DESIGN.getBounds());
		assertEquals(box(6.25, 0, 5.75, 9.75, 6, 6.5), GlassVaseBlock.DESIGN.getShape().getModelParts().get("front"));
		assertEquals(3, GlassVaseBlock.DESIGN.getStems().size());
		assertBox(new AxisAlignedBB(-0.012, 0.14, -0.012, 0.012, 0.4, 0.012), GlassVaseBlock.DESIGN.getStems().get(0));
		assertBox(new AxisAlignedBB(-0.075, 0.23, -0.008, -0.012, 0.29, 0.008), GlassVaseBlock.DESIGN.getStems().get(1));
		assertBox(new AxisAlignedBB(0.012, 0.31, -0.008, 0.07, 0.37, 0.008), GlassVaseBlock.DESIGN.getStems().get(2));
	}

	@Test
	public void multipartChairsKeepTheirPublishedSelectionAndCollisionShapes() {
		assertEquals(box(1, 6, 2, 15, 8, 15), WingbackChair.FRAME.getOutline());
		assertEquals(box(0, 0, 2, 2, 13, 15), WingbackChair.FRAME.getCollisionBoxes()[1]);
		assertEquals(box(2, 0, 14, 14, 16, 16), WingbackChair.FRAME.getCollisionBoxes()[3]);
		assertEquals(box(1, 0, 8, 15, 12, 16), WingbackChair.UPPER.getOutline());
		assertEquals(box(1, 0, 10, 15, 16, 16), ThroneChair.MIDDLE.getOutline());
		assertEquals(box(0, 0, 9, 2, 16, 16), ThroneChair.MIDDLE.getCollisionBoxes()[0]);
		assertEquals(box(1, 0, 8, 15, 15, 16), ThroneChair.UPPER.getOutline());
		assertEquals(box(2, 13, 0, 14, 15, 15), ThroneChair.UPPER.getModelParts().get("crown"));
	}

	@Test
	public void produceRackRetainsItsTrayClearanceAndClickBands() {
		assertEquals(box(-7, 0, -7, 7, 8, 7), ProduceTray.DESIGN.getTrayBounds());
		assertSame(ProduceTray.DESIGN.getTrayBounds(), ProduceRack.DESIGN.getTrayBounds());
		assertEquals(box(0.125, 0, 0.25, 15.875, 16, 15.75), ProduceRack.DESIGN.getFrameBounds());
		assertEquals(box(-7, -1, -7, 7, 2, 7), ProduceRack.DESIGN.getEmptySocketBounds());
		assertEquals(0, ProduceRack.DESIGN.slotAt(11.99 / 16));
		assertEquals(1, ProduceRack.DESIGN.slotAt(12D / 16));
		assertEquals(2, ProduceRack.DESIGN.slotAt(22.5 / 16));
	}

	private static void assertBox(AxisAlignedBB expected, AxisAlignedBB actual) {
		assertEquals(expected.minX, actual.minX, 1E-14);
		assertEquals(expected.minY, actual.minY, 1E-14);
		assertEquals(expected.minZ, actual.minZ, 1E-14);
		assertEquals(expected.maxX, actual.maxX, 1E-14);
		assertEquals(expected.maxY, actual.maxY, 1E-14);
		assertEquals(expected.maxZ, actual.maxZ, 1E-14);
	}

	private static AxisAlignedBB box(double x, double y, double z, double right, double top, double front) {
		return new AxisAlignedBB(x / 16, y / 16, z / 16, right / 16, top / 16, front / 16);
	}
}
