package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityBottleRack;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.block.BottleRackBlock;
import zone.moddev.mc.skysfurniturecore.api.storage.DisplayGridDefinition;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** The nine bottle slots use different depths for wall-mounted and freestanding placement. */
public class BottleRack extends BottleRackBlock {

	public static final DisplayGridDefinition DESIGN = DisplayGridDefinition.builder()
		.columnCentresPixels(3.525, 8, 12.475)
		.rowCentresPixels(12.144, 7.168, 2.24)
		.frameDepthPixels(6)
		.wallItemDepthPixels(11.44)
		.standingItemDepthPixels(6.48)
		.itemScale(1.16)
		.accepts(BottleRackBlock::isValidBottleItem)
		.build();

	@Override
	public DisplayGridDefinition getDisplayGrid() {
		return DESIGN;
	}

	public BottleRack(Material materialIn, String name, float resistance, float hardness) {
		super(materialIn, name, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityBottleRack();
	}
}
