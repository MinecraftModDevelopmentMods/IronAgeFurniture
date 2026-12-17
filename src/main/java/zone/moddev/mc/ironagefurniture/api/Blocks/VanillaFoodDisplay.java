package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityVanillaFoodDisplay;
import zone.moddev.mc.ironagefurniture.IronAgeFurnitureConfiguration;
import zone.moddev.mc.skysfurniturecore.api.surface.KnownFoodDisplayBlock;
import zone.moddev.mc.skysfurniturecore.api.surface.VanillaFoodPlacement;

import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Invisible host for food placed on vanilla surfaces; the placement handler honours the config switch. */
public final class VanillaFoodDisplay extends KnownFoodDisplayBlock {

	public VanillaFoodDisplay() {
		VanillaFoodPlacement.register(this, () -> IronAgeFurnitureConfiguration.VANILLA_FOOD_SURFACES);
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityVanillaFoodDisplay();
	}
}
