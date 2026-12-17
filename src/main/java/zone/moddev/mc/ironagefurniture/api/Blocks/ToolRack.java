package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityToolRack;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.block.ToolRackBlock;
import zone.moddev.mc.skysfurniturecore.api.geometry.FurnitureBounds;
import zone.moddev.mc.skysfurniturecore.api.storage.DisplayGridDefinition;
import zone.moddev.mc.skysfurniturecore.api.surface.ShelfLayout;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceContentRegistry;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;

/** Three tool positions share a continuous wall rail; shields use a thinner, wider selection shape. */
public class ToolRack extends ToolRackBlock {

	public static final DisplayGridDefinition DESIGN = DisplayGridDefinition.builder()
		.columnCentresPixels(11.5, 4.5)
		.frame(FurnitureBounds.builder().widthPixels(14).heightPixels(2).bottomPixels(11)
			.depthPixels(3.5).centreZPixels(14.25).build())
		.accepts(ToolRackBlock::isTool)
		.build();

	@Override
	public DisplayGridDefinition getDisplayGrid() {
		return DESIGN;
	}

	@Override
	public AxisAlignedBB getToolBounds(int slot, ItemStack stack) {
		FurnitureBounds.Builder shape = FurnitureBounds.builder().widthPixels(6)
			.centreXPixels(DESIGN.getX(slot) * 16);

		if (stack.getItem() == Items.SHIELD) {
			return shape.bottomPixels(1.25).heightPixels(11).depthPixels(0.5).centreZPixels(12.25).build();
		}

		ShelfLayout layout = SurfaceContentRegistry.describe(stack).getShelfLayout();
		boolean compact = layout == ShelfLayout.COMPACT_TOOL || layout == ShelfLayout.FLINT_AND_STEEL_ROW;
		double bottom = compact ? 6 : 1;
		return shape.bottomPixels(bottom).heightPixels(12.5 - bottom).depthPixels(1.125).centreZPixels(12.0625).build();
	}

	public ToolRack() {
		super();
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityToolRack();
	}
}
