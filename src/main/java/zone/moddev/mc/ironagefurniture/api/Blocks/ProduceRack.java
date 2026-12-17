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

/**
 * Freestanding frame with three removable produce trays.
 * Each socket supplies its tray's height, tilt and click region; the tray definition supplies the shape and contents layout.
 */
public class ProduceRack extends ProduceFurnitureBlock {

	public static final String ID = "produce_rack";

	public static final ProduceFurnitureDefinition DESIGN = ProduceFurnitureDefinition.rack()
		.trayDefinition(ProduceTray.DESIGN)
		.frameWidthPixels(15.75)
		.frameDepthPixels(15.5)
		.emptySocketBottomPixels(-1)
		.emptySocketHeightPixels(3)
		.frameModelPrefix(new ResourceLocation("ironagefurniture:produce_rack_"))
		.socket().heightPixels(2.5).tiltDegrees(-10).clickBottomPixels(0).add()
		.socket().heightPixels(13).tiltDegrees(-10).clickBottomPixels(12).add()
		.socket().heightPixels(23.5).clickBottomPixels(22.5).add()
		.build();

	public ProduceRack() {
		super(DESIGN);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	protected Block getTrayBlock() {
		return Block.REGISTRY.getObject(new ResourceLocation("ironagefurniture", ProduceTray.ID));
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityProduceFurniture();
	}
}
