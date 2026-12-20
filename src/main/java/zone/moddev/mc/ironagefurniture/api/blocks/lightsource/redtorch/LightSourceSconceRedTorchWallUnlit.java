package zone.moddev.mc.ironagefurniture.api.blocks.lightsource.redtorch;

import net.minecraft.world.level.block.sounds.BlockSoundSet;

import net.minecraft.resources.ResourceKey;

import zone.moddev.mc.ironagefurniture.api.blocks.base.FurnitureBlock;
import zone.moddev.mc.ironagefurniture.init.ModVanillaLights;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;

import java.util.List;
import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;
import org.jetbrains.annotations.Nullable;

public class LightSourceSconceRedTorchWallUnlit extends LightSourceSconceRedTorchWall {
	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
		//
	}

	@Override
	public int getSignal(BlockState p_55694_, BlockGetter p_55695_, BlockPos p_55696_, Direction p_55697_) {
		return 0;
	}

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rnd) {
		List<LightSourceSconceRedTorchWallUnlit.Toggle> list = RECENT_TOGGLES.get(level);

		while (list != null && !list.isEmpty() && level.getGameTime() - (list.get(0)).when > 60L)
			list.remove(0);

		level.setBlock(pos,
				zone.moddev.mc.ironagefurniture.api.SconceMetalData.transition(ModVanillaLights.light_metal_ironage_sconce_wall_redtorch_iron.get(), state),
				Block.UPDATE_ALL);
	}

	@Override
	public boolean isSignalSource(BlockState p_55730_) {
		return true;
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block p_55702_, @Nullable Orientation orientation,
								boolean p_55704_) {
		if (!this.hasNeighborSignal(level, pos, state) && !level.getBlockTicks().willTickThisTick(pos, this))
			level.scheduleTick(pos, this, 2);
	}

	public LightSourceSconceRedTorchWallUnlit(float hardness, float blastResistance, ResourceKey<BlockSoundSet> sound, String name) {
		super(zone.moddev.mc.ironagefurniture.init.RegistrationProperties.block(Block.Properties.of().strength(hardness, blastResistance).sound(sound)
				.lightLevel((p_50886_) -> 0), name));

		this.registerDefaultState(this.defaultBlockState().setValue(FurnitureBlock.DIRECTION, Direction.NORTH));
		this.generateShapes(this.getStateDefinition().getPossibleStates());
		//this.setRegistryName(name);
		this.flameParticle = ParticleTypes.FLAME;
	}
}
