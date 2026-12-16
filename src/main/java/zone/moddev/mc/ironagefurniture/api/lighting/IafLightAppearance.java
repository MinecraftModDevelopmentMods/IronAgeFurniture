package zone.moddev.mc.ironagefurniture.api.lighting;

import java.util.Arrays;

import zone.moddev.mc.ironagefurniture.api.MetalVariantHelper;
import zone.moddev.mc.ironagefurniture.api.MetalVariantHelper.MetalVariant;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityMetalVariant;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightAppearance;

import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Reads and writes sconce metal data for light-state transitions and metal-specific frame drops. */
public final class IafLightAppearance implements LightAppearance {

	public static final IafLightAppearance INSTANCE = new IafLightAppearance();

	private IafLightAppearance() {
	}

	@Override
	public BlockStateContainer states(Block block, IProperty<?>... properties) {
		IProperty<?>[] all = Arrays.copyOf(properties, properties.length + 1);
		all[properties.length] = MetalVariantHelper.METAL;
		return new BlockStateContainer(block, all);
	}

	@Override
	public IBlockState initial(IBlockState state) {
		return state.withProperty(MetalVariantHelper.METAL, MetalVariant.IRON);
	}

	@Override
	public IBlockState withVariant(IBlockState state, IBlockAccess world, BlockPos pos) {
		return MetalVariantHelper.withMetal(state, world, pos);
	}

	@Override
	public boolean hasTile() {
		return true;
	}

	@Override
	public TileEntity createTile() {
		return new TileEntityMetalVariant();
	}

	@Override
	public float hardness(IBlockAccess world, BlockPos pos, float base) {
		return MetalVariantHelper.getHardness(world, pos, base);
	}

	@Override
	public float resistance(IBlockAccess world, BlockPos pos, float base) {
		return MetalVariantHelper.getResistance(world, pos, base);
	}

	@Override
	public ItemStack drop(Block block, IBlockAccess world, BlockPos pos, int count) {
		return MetalVariantHelper.getDrop(block, world, pos, count);
	}

	@Override
	public boolean replace(World world, BlockPos pos, IBlockState state, int flags) {
		return MetalVariantHelper.replaceBlockPreservingMetal(world, pos, state, flags);
	}
}
