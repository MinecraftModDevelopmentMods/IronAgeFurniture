package zone.moddev.mc.ironagefurniture.client.render;

import static zone.moddev.mc.skysfurniturecore.api.seating.HorizontalFurnitureBlock.FACING;

import java.util.Locale;
import java.util.Random;

import zone.moddev.mc.ironagefurniture.api.lighting.LightVariant;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightEffectPosition;
import zone.moddev.mc.skysfurniturecore.client.particle.FlameEffect;
import zone.moddev.mc.skysfurniturecore.client.particle.FlameParticle;
import zone.moddev.mc.skysfurniturecore.client.particle.LightEffectRegistry;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Registers block particle effects with positions taken from each light's model and candle count. */
@SideOnly(Side.CLIENT)
public final class IafLightEffects {
	private IafLightEffects() {
	}

	public static void register() {
		registerFlame(LightVariant.CANDLE_FLOOR, LightEffectPosition.builder().xPixels(6.5).heightPixels(6.7).zPixels(6.5).build());
		registerFlame(LightVariant.CANDLE_WALL, LightEffectPosition.builder().xPixels(7.5).heightPixels(14.6).zPixels(1.5).modelFacing(EnumFacing.SOUTH).build());
		register(LightVariant.SCONCE_FLOOR_ROCKSALT, new ExternalLampSconceFloorBlock());
		register(LightVariant.SCONCE_WALL_ROCKSALT, new ExternalLampSconceWallBlock());
		register(LightVariant.BLOCK_FLOOR_GLOW, new FallingLampBlock());
		register(LightVariant.BLOCK_FLOOR_RED, new SignalLampBlock());
		register(LightVariant.SCONCE_FLOOR_CANDLE, new ClusterLightMountBlock());
		register(LightVariant.SCONCE_FLOOR_CANDLE_UNLIT, new UnlitClusterLightMountBlock());
		register(LightVariant.SCONCE_WALL_CANDLE, new WallClusterLightMountBlock());
		register(LightVariant.SCONCE_WALL_CANDLE_UNLIT, new WallUnlitClusterLightMountBlock());
		register(LightVariant.SCONCE_FLOOR_EMPTY, new LightMountBlock());
		register(LightVariant.SCONCE_FLOOR_GLOW, new SealedLightMountBlock());
		register(LightVariant.SCONCE_WALL_GLOW, new WallSealedLightMountBlock());
		register(LightVariant.SCONCE_FLOOR_RED, new SignalLightMountBlock());
		register(LightVariant.SCONCE_FLOOR_REDTORCH, new SconceRedTorchFloorBlock());
		register(LightVariant.SCONCE_FLOOR_REDTORCH_UNLIT, new SconceRedTorchFloorUnlitBlock());
		register(LightVariant.SCONCE_WALL_REDTORCH, new SconceRedTorchWallBlock());
		register(LightVariant.SCONCE_WALL_REDTORCH_UNLIT, new SconceRedTorchWallUnlitBlock());
		register(LightVariant.SCONCE_WALL_RED, new WallSignalLightMountBlock());
		register(LightVariant.SCONCE_FLOOR_TORCH, new RemovableLightMountBlock());
		register(LightVariant.SCONCE_FLOOR_TORCH_TWIN, new GroupedLightMountBlock());
		register(LightVariant.SCONCE_FLOOR_TORCH_TWIN_UNLIT, new UnlitGroupedLightMountBlock());
		register(LightVariant.SCONCE_FLOOR_TORCH_UNLIT, new UnlitLightMountBlock());
		register(LightVariant.SCONCE_WALL_TORCH, new WallRemovableLightMountBlock());
		register(LightVariant.SCONCE_WALL_TORCH_TWIN, new WallGroupedLightMountBlock());
		register(LightVariant.SCONCE_WALL_TORCH_TWIN_UNLIT, new WallUnlitGroupedLightMountBlock());
		register(LightVariant.SCONCE_WALL_TORCH_UNLIT, new WallUnlitLightMountBlock());
		register(LightVariant.SCONCE_WALL_EMPTY, new WallLightMountBlock());
	}

	private static void registerFlame(LightVariant style, LightEffectPosition position) {
		LightEffectRegistry.register(new ResourceLocation("ironagefurniture", style.name().toLowerCase(Locale.ROOT)),
				FlameEffect.builder().position(position).flameScale(0.45F).smokeChance(3).smokeRisePixels(0.64).build());
	}

	private static void register(LightVariant style, BaseEffect effect) {
		LightEffectRegistry.register(new ResourceLocation("ironagefurniture", style.name().toLowerCase(Locale.ROOT)), (definition, state, world, pos, random) -> {
			effect.candleCount = definition.getContentCount();
			effect.lightLevel = definition.getContentCount();
			effect.randomDisplayTick(state, world, pos, random);
		});
	}

	private static class BaseEffect {
		protected int candleCount, lightLevel;
		protected void spawnTorchFlame(World world, double x, double y, double z) {
			world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, x, y, z, 0.0D, 0.0D, 0.0D);
			world.spawnParticle(EnumParticleTypes.FLAME, x, y, z, 0.0D, 0.0D, 0.0D);
		}

		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random random) {
		}
	}

	private static class ExternalLampSconceFloorBlock extends SealedLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
			world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, pos.getX() + 0.5D, pos.getY() + 0.72D, pos.getZ() + 0.5D, 0.0D, 0.0D, 0.0D);
		}
	}

	private static class ExternalLampSconceWallBlock extends WallSealedLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
			EnumFacing opposite = state.getValue(FACING).getOpposite();
			world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, pos.getX() + 0.5D + 0.27D * opposite.getFrontOffsetX(), pos.getY() + 0.92D,
					pos.getZ() + 0.5D + 0.27D * opposite.getFrontOffsetZ(), 0.0D, 0.0D, 0.0D);
		}
	}

	private static class FallingLampBlock extends BaseEffect {
	}

	private static class SignalLampBlock extends FallingLampBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
			if (GetLightLevel() <= 0) {
				return;
			}

			double x = pos.getX() + 0.5D + (rand.nextDouble() - 0.5D) * 0.2D;
			double y = pos.getY() + 0.25D + (rand.nextDouble() - 0.5D) * 0.2D;
			double z = pos.getZ() + 0.5D + (rand.nextDouble() - 0.5D) * 0.2D;
			world.spawnParticle(EnumParticleTypes.REDSTONE, x, y, z, 0.0D, 0.0D, 0.0D);
		}

		protected int GetLightLevel() {
			return this.lightLevel;
		}
	}

	private static class ClusterLightMountBlock extends RemovableLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
			for (int i = 0; i < candleCount; i++) {
				double[] offset = getFloorFlameOffset(i, candleCount);
				double[] rotated = rotateFloorPoint(state.getValue(FACING), offset[0], offset[2]);
				spawnFlame(world, rand, pos.getX() + rotated[0], pos.getY() + offset[1], pos.getZ() + rotated[1]);
			}
		}

		protected void spawnFlame(World world, Random rand, double x, double y, double z) {
			if (rand.nextInt(3) == 0) {
				world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, x, y + 0.04D, z, 0.0D, 0.0D, 0.0D);
			}

			FlameParticle.spawn(world, x, y, z, 0.45F);
		}

		protected double[] getFloorFlameOffset(int index, int count) {
			if (count == 1) {
				return new double[]{7.5D / 16.0D, 15.6D / 16.0D, 7.5D / 16.0D};
			}
			if (count == 2) {
				return index == 0 ? new double[]{6.5D / 16.0D, 15.6D / 16.0D, 7.5D / 16.0D} : new double[]{9.5D / 16.0D, 15.6D / 16.0D, 8.5D / 16.0D};
			}
			if (count == 3) {
				switch (index) {
					case 0 :
						return new double[]{6.5D / 16.0D, 15.6D / 16.0D, 6.5D / 16.0D};
					case 1 :
						return new double[]{9.5D / 16.0D, 15.6D / 16.0D, 7.5D / 16.0D};
					default :
						return new double[]{6.5D / 16.0D, 14.6D / 16.0D, 9.5D / 16.0D};
				}
			}

			switch (index) {
				case 0 :
					return new double[]{6.5D / 16.0D, 15.6D / 16.0D, 6.5D / 16.0D};
				case 1 :
					return new double[]{9.5D / 16.0D, 15.6D / 16.0D, 9.5D / 16.0D};
				case 2 :
					return new double[]{9.5D / 16.0D, 13.6D / 16.0D, 6.5D / 16.0D};
				default :
					return new double[]{6.5D / 16.0D, 14.6D / 16.0D, 9.5D / 16.0D};
			}
		}

		protected double[] rotateFloorPoint(EnumFacing facing, double x, double z) {
			switch (facing) {
				case EAST :
					return new double[]{1.0D - z, x};
				case SOUTH :
					return new double[]{1.0D - x, 1.0D - z};
				case WEST :
					return new double[]{z, 1.0D - x};
				default :
					return new double[]{x, z};
			}
		}

		protected boolean HasFlame() {
			return true;
		}

		protected int CandleCount() {
			return candleCount;
		}
	}

	private static class UnlitClusterLightMountBlock extends ClusterLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
		}

		protected boolean HasFlame() {
			return false;
		}
	}

	private static class WallClusterLightMountBlock extends ClusterLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
			EnumFacing facing = state.getValue(FACING);

			for (int i = 0; i < CandleCount(); i++) {
				double[] offset = getWallFlameOffset(i, CandleCount());
				double[] rotated = rotateWallPoint(facing, offset[0], offset[2]);
				spawnFlame(world, rand, pos.getX() + rotated[0], pos.getY() + offset[1], pos.getZ() + rotated[1]);
			}
		}

		protected double[] getWallFlameOffset(int index, int count) {
			if (count == 1) {
				return new double[]{7.5D / 16.0D, 15.6D / 16.0D, 4.5D / 16.0D};
			}
			if (count == 2) {
				return index == 0 ? new double[]{9.5D / 16.0D, 15.6D / 16.0D, 2.5D / 16.0D} : new double[]{6.5D / 16.0D, 13.6D / 16.0D, 5.5D / 16.0D};
			}
			if (count == 3) {
				switch (index) {
					case 0 :
						return new double[]{9.5D / 16.0D, 15.6D / 16.0D, 2.5D / 16.0D};
					case 1 :
						return new double[]{9.5D / 16.0D, 14.6D / 16.0D, 5.5D / 16.0D};
					default :
						return new double[]{6.5D / 16.0D, 13.6D / 16.0D, 5.5D / 16.0D};
				}
			}

			switch (index) {
				case 0 :
					return new double[]{9.5D / 16.0D, 15.6D / 16.0D, 2.5D / 16.0D};
				case 1 :
					return new double[]{9.5D / 16.0D, 14.6D / 16.0D, 5.5D / 16.0D};
				case 2 :
					return new double[]{6.5D / 16.0D, 16.25D / 16.0D, 2.5D / 16.0D};
				default :
					return new double[]{6.5D / 16.0D, 13.6D / 16.0D, 5.5D / 16.0D};
			}
		}

		protected double[] rotateWallPoint(EnumFacing facing, double x, double z) {
			switch (facing) {
				case WEST :
					return new double[]{1.0D - z, x};
				case NORTH :
					return new double[]{1.0D - x, 1.0D - z};
				case EAST :
					return new double[]{z, 1.0D - x};
				default :
					return new double[]{x, z};
			}
		}
	}

	private static class WallUnlitClusterLightMountBlock extends WallClusterLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
		}

		protected boolean HasFlame() {
			return false;
		}
	}

	private static class LightMountBlock extends BaseEffect {
	}

	private static class SealedLightMountBlock extends RemovableLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
			// Glow lamps emit steady light but have no flame or smoke particles.
		}

		protected boolean HasFlame() {
			return false;
		}
	}

	private static class WallSealedLightMountBlock extends WallRemovableLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
			// Glow lamps emit steady light but have no flame or smoke particles.
		}

		protected boolean HasFlame() {
			return false;
		}
	}

	private static class SignalLightMountBlock extends SealedLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
			if (GetLightLevel() <= 0) {
				return;
			}

			double x = pos.getX() + 0.5D + (rand.nextDouble() - 0.5D) * 0.2D;
			double y = pos.getY() + 0.25D + (rand.nextDouble() - 0.5D) * 0.2D;
			double z = pos.getZ() + 0.5D + (rand.nextDouble() - 0.5D) * 0.2D;
			world.spawnParticle(EnumParticleTypes.REDSTONE, x, y, z, 0.0D, 0.0D, 0.0D);
		}

		protected int GetLightLevel() {
			return this.lightLevel;
		}
	}

	private static class SconceRedTorchFloorBlock extends RemovableLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
			if (!IsLit()) {
				return;
			}

			double x = pos.getX() + 0.5D + (rand.nextDouble() - 0.5D) * 0.2D;
			double y = pos.getY() + 0.7D + (rand.nextDouble() - 0.5D) * 0.2D;
			double z = pos.getZ() + 0.5D + (rand.nextDouble() - 0.5D) * 0.2D;
			world.spawnParticle(EnumParticleTypes.REDSTONE, x, y, z, 0.0D, 0.0D, 0.0D);
		}

		protected boolean IsLit() {
			return true;
		}
	}

	private static class SconceRedTorchFloorUnlitBlock extends SconceRedTorchFloorBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
		}

		protected boolean IsLit() {
			return false;
		}
	}

	private static class SconceRedTorchWallBlock extends WallRemovableLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
			if (!IsLit()) {
				return;
			}

			EnumFacing facing = state.getValue(FACING);
			double baseX;
			double baseZ;

			switch (facing) {
				case WEST :
					baseX = 0.4D;
					baseZ = 0.5D;
					break;
				case NORTH :
					baseX = 0.5D;
					baseZ = 0.4D;
					break;
				case SOUTH :
					baseX = 0.5D;
					baseZ = 0.6D;
					break;
				default :
					baseX = 0.6D;
					baseZ = 0.5D;
					break;
			}

			EnumFacing opposite = facing.getOpposite();
			double x = pos.getX() + baseX + (0.27D * opposite.getFrontOffsetX());
			double y = pos.getY() + 1.02D;
			double z = pos.getZ() + baseZ + (0.27D * opposite.getFrontOffsetZ());

			world.spawnParticle(EnumParticleTypes.REDSTONE, x, y, z, 0.0D, 0.0D, 0.0D);
		}

		protected boolean IsLit() {
			return true;
		}
	}

	private static class SconceRedTorchWallUnlitBlock extends SconceRedTorchWallBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
		}

		protected boolean IsLit() {
			return false;
		}
	}

	private static class WallSignalLightMountBlock extends WallSealedLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
			if (GetLightLevel() <= 0) {
				return;
			}

			EnumFacing facing = state.getValue(FACING);
			double baseX;
			double baseZ;

			switch (facing) {
				case WEST :
					baseX = 0.4D;
					baseZ = 0.5D;
					break;
				case NORTH :
					baseX = 0.5D;
					baseZ = 0.4D;
					break;
				case SOUTH :
					baseX = 0.5D;
					baseZ = 0.6D;
					break;
				default :
					baseX = 0.6D;
					baseZ = 0.5D;
					break;
			}

			EnumFacing opposite = facing.getOpposite();
			double x = pos.getX() + baseX + (0.27D * opposite.getFrontOffsetX());
			double y = pos.getY() + 1.02D;
			double z = pos.getZ() + baseZ + (0.27D * opposite.getFrontOffsetZ());

			world.spawnParticle(EnumParticleTypes.REDSTONE, x, y, z, 0.0D, 0.0D, 0.0D);
		}

		protected int GetLightLevel() {
			return this.lightLevel;
		}
	}

	private static class RemovableLightMountBlock extends LightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
			double x = pos.getX() + 0.5D;
			double y = pos.getY() + 0.9D;
			double z = pos.getZ() + 0.5D;
			world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, x, y, z, 0.0D, 0.0D, 0.0D);
			world.spawnParticle(EnumParticleTypes.FLAME, x, y, z, 0.0D, 0.0D, 0.0D);
		}

		protected boolean HasFlame() {
			return true;
		}
	}

	private static class GroupedLightMountBlock extends RemovableLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
			for (int i = 0; i < candleCount; i++) {
				double[] offset = getFloorFlameOffset(i);
				double[] rotated = rotateFloorPoint(state.getValue(FACING), offset[0], offset[2]);
				spawnTorchFlame(world, pos.getX() + rotated[0], pos.getY() + offset[1], pos.getZ() + rotated[1]);
			}
		}

		protected double[] getFloorFlameOffset(int index) {
			return index == 0 ? new double[]{6.1D / 16.0D, 15.6D / 16.0D, 6.8D / 16.0D} : new double[]{9.9D / 16.0D, 15.6D / 16.0D, 9.2D / 16.0D};
		}

		protected double[] rotateFloorPoint(EnumFacing facing, double x, double z) {
			switch (facing) {
				case EAST :
					return new double[]{1.0D - z, x};
				case SOUTH :
					return new double[]{1.0D - x, 1.0D - z};
				case WEST :
					return new double[]{z, 1.0D - x};
				default :
					return new double[]{x, z};
			}
		}
	}

	private static class UnlitGroupedLightMountBlock extends GroupedLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
		}
	}

	private static class UnlitLightMountBlock extends RemovableLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
		}
	}

	private static class WallRemovableLightMountBlock extends RemovableLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
			if (HasFlame()) {
				EnumFacing facing = state.getValue(FACING);
				double baseX;
				double baseZ;

				switch (facing) {
					case WEST :
						baseX = 0.4D;
						baseZ = 0.5D;
						break;
					case NORTH :
						baseX = 0.5D;
						baseZ = 0.4D;
						break;
					case SOUTH :
						baseX = 0.5D;
						baseZ = 0.6D;
						break;
					default :
						baseX = 0.6D;
						baseZ = 0.5D;
						break;
				}

				EnumFacing opposite = facing.getOpposite();
				double x = pos.getX() + baseX + (0.27D * opposite.getFrontOffsetX());
				double y = pos.getY() + 1.02D;
				double z = pos.getZ() + baseZ + (0.27D * opposite.getFrontOffsetZ());

				world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, x, y, z, 0.0D, 0.0D, 0.0D);
				world.spawnParticle(EnumParticleTypes.FLAME, x, y, z, 0.0D, 0.0D, 0.0D);
			}
		}
	}

	private static class WallGroupedLightMountBlock extends GroupedLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
			for (int i = 0; i < 2; i++) {
				double[] offset = getWallFlameOffset(i);
				double[] rotated = rotateWallPoint(state.getValue(FACING), offset[0], offset[2]);
				spawnTorchFlame(world, pos.getX() + rotated[0], pos.getY() + offset[1], pos.getZ() + rotated[1]);
			}
		}

		protected double[] getWallFlameOffset(int index) {
			return index == 0 ? new double[]{4.5D / 16.0D, 15.6D / 16.0D, 10.5D / 16.0D} : new double[]{3.5D / 16.0D, 15.6D / 16.0D, 5.5D / 16.0D};
		}

		protected double[] rotateWallPoint(EnumFacing facing, double x, double z) {
			switch (facing) {
				case SOUTH :
					return new double[]{1.0D - z, x};
				case WEST :
					return new double[]{1.0D - x, 1.0D - z};
				case NORTH :
					return new double[]{z, 1.0D - x};
				default :
					return new double[]{x, z};
			}
		}
	}

	private static class WallUnlitGroupedLightMountBlock extends WallGroupedLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
		}
	}

	private static class WallUnlitLightMountBlock extends WallRemovableLightMountBlock {
		protected void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
		}
	}

	private static class WallLightMountBlock extends LightMountBlock {
	}

}
