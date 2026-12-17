package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityWallShelf;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.block.WallShelfBlock;
import zone.moddev.mc.skysfurniturecore.api.surface.WallShelfDefinition;

import zone.moddev.mc.ironagefurniture.api.surface.ShelfAttachmentState;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceAttachmentStates;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Wall-mounted shelf with a free-placement surface and built-in lamp, flower-pot, book and record arrangements. */
public class WallShelf extends WallShelfBlock {
	public static final WallShelfDefinition DESIGN = WallShelfDefinition.builder().depthPixels(10).surfaceHeightPixels(13).boardThicknessPixels(3).displayOffsetPixels(2)
			.embeddedSlots(9).build();

	@Override
	public WallShelfDefinition getWallShelfDefinition() {
		return DESIGN;
	}

	public WallShelf(Material materialIn, String name, float resistance, float hardness) {
		super(materialIn, name, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityWallShelf();
	}

	@Override
	protected SurfaceAttachmentStates<?> getAttachmentStates() {
		return ShelfAttachmentState.STATES;
	}
}
