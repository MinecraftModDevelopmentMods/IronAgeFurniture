package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityProduceFurniture;
import zone.moddev.mc.skysfurniturecore.api.block.ProduceFurnitureBlock;
import zone.moddev.mc.skysfurniturecore.api.display.ProduceFurnitureDefinition;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/** Half-block produce tray; two stacked trays share a block position but have separate contents and click regions. */
public class ProduceTray extends ProduceFurnitureBlock {

	public static final String ID = "produce_tray";

	public static final ProduceFurnitureDefinition DESIGN = ProduceFurnitureDefinition.trayStack()
		.trayWidthPixels(14)
		.trayHeightPixels(8)
		.trayModelPrefix(new ResourceLocation("ironagefurniture:produce_tray_"))
		.build();

	public ProduceTray() {
		super(DESIGN);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	protected Block getTrayBlock() {
		return this;
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityProduceFurniture();
	}
}
