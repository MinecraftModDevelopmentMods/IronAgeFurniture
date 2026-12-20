package zone.moddev.mc.ironagefurniture.api.blocks.lightholder;

import net.minecraft.world.level.block.sounds.BlockSoundSet;

import net.minecraft.resources.ResourceKey;

import zone.moddev.mc.ironagefurniture.api.blocks.base.LightHolderSconce;
import zone.moddev.mc.ironagefurniture.init.ModVanillaLights;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;

import java.util.ArrayList;
import java.util.List;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public class LightHolderSconceFloor extends LightHolderSconce {
	public LightHolderSconceFloor(Properties properties) {
		super(properties);

		this.registerDefaultState(this.defaultBlockState().setValue(DIRECTION, Direction.NORTH).setValue(WATERLOGGED, false));
		this.generateShapes(this.getStateDefinition().getPossibleStates());
	}

	public LightHolderSconceFloor(float hardness, float blastResistance, ResourceKey<BlockSoundSet> sound, String name) {
		super(zone.moddev.mc.ironagefurniture.init.RegistrationProperties.block(Block.Properties.of().strength(hardness, blastResistance).sound(sound), name));

		this.registerDefaultState(this.defaultBlockState().setValue(DIRECTION, Direction.NORTH));
		this.generateShapes(this.getStateDefinition().getPossibleStates());
		//this.setRegistryName(name);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
			Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
		return direction == Direction.DOWN && !this.canSurvive(state, level, pos) ?
			Blocks.AIR.defaultBlockState() :
			super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader levelReader, BlockPos pos) {
		return canSupportCenter(levelReader, pos.below(), Direction.UP);
	}

	@Override
	protected void generateShapes(ImmutableList<BlockState> states) {
		ImmutableMap.Builder<BlockState, VoxelShape> builder = new ImmutableMap.Builder<>();

		for (BlockState state : states) {
			VoxelShape shapes = Shapes.empty();

			shapes = Shapes.joinUnoptimized(shapes, getShapes(rotate(Block.box(5.5, 8, 5.5, 10.5, 9, 10.5), Direction.SOUTH))[state.getValue(DIRECTION).get2DDataValue()], BooleanOp.OR); // sconce holder
			shapes = Shapes.joinUnoptimized(shapes, getShapes(rotate(Block.box(7.5, 0, 5.5, 8.5, 8, 8.5), Direction.SOUTH))[state.getValue(DIRECTION).get2DDataValue()], BooleanOp.OR); // sconce stand

			builder.put(state, shapes.optimize());
		}

		_shapes = builder.build();
	}

	protected Block GetWallVariant() {
		return ModVanillaLights.light_metal_ironage_sconce_wall_empty_iron.get();
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		LevelReader levelReader = context.getLevel();
		BlockPos clickedPos = context.getClickedPos();
		Direction clickedFace = context.getClickedFace();

		if (clickedFace.getAxis().isHorizontal()) {
			BlockState wallState = zone.moddev.mc.ironagefurniture.api.SconceMetalData.transition(GetWallVariant(), defaultBlockState()).setValue(DIRECTION, clickedFace).setValue(WATERLOGGED, levelReader.getFluidState(clickedPos).getType() == Fluids.WATER);
			
			if (wallState.canSurvive(levelReader, clickedPos)) {
				return wallState;
			}
		}

	    if (canSupportCenter(levelReader, clickedPos.below(), Direction.UP)) {
	        return super.getStateForPlacement(context);
	    }
	    
	    return null;
	}


	
	@Override
	public boolean canPlaceLiquid(@Nullable LivingEntity player, BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, FluidState fluid) {
		return fluid.getType() == Fluids.WATER && !blockState.getValue(WATERLOGGED);
	}

	protected Block GetGlowVariant() {
		return ModVanillaLights.light_metal_ironage_sconce_floor_glow_iron.get();
	}

	protected Block GetTorchVariant() {
		return ModVanillaLights.light_metal_ironage_sconce_floor_torch_iron.get();
	}

	protected Block GetLavaVariant() {
		return ModVanillaLights.light_metal_ironage_sconce_floor_lava_iron.get();
	}

	protected Block GetRedTorchVariant() {
		return ModVanillaLights.light_metal_ironage_sconce_floor_redtorch_iron.get();
	}

	protected Block GetSoulTorchVariant() {
		return ModVanillaLights.light_metal_ironage_sconce_floor_soultorch_iron.get();
	}

	protected Block GetRedVariant() {
		return ModVanillaLights.light_metal_ironage_sconce_floor_red_iron.get();
	}

	protected Block GetSoulVariant() {
		return ModVanillaLights.light_metal_ironage_sconce_floor_soultorch_iron.get();
	}

	protected Block GetUnlitTorchVariant() {
		return ModVanillaLights.light_metal_ironage_sconce_floor_torch_iron_unlit.get();
	}

	@Override
	protected InteractionResult ActivateSconce(BlockState state, Level world, BlockPos pos, Player player,
											   InteractionHand hand, BlockHitResult rayTraceResult) {

		ItemStack stackInHand = player.getItemInHand(hand);
        if (zone.moddev.mc.ironagefurniture.init.PhaseFourLighting.insertCandle(state, world, pos, player, hand))
            return InteractionResult.SUCCESS;
        if (zone.moddev.mc.ironagefurniture.init.PhaseFourLighting.insertRockSalt(state, world, pos, player, hand))
            return InteractionResult.SUCCESS;

		if (stackInHand.is(Blocks.TORCH.asItem())) {
			Block torchSconce;

			if (state.getValue(BlockStateProperties.WATERLOGGED))
				torchSconce = GetUnlitTorchVariant();
			else
				torchSconce = GetTorchVariant();

			return getInteractionResult(state, world, pos, player, stackInHand, torchSconce);
		}

		if (stackInHand.is(ModVanillaLights.light_metal_ironage_block_floor_glow_clear.get().asItem()))
			return getInteractionResult(state, world, pos, player, stackInHand, GetGlowVariant());

		if (stackInHand.is(ModVanillaLights.light_metal_ironage_block_floor_lava_clear.get().asItem())) {
			if (state.getValue(BlockStateProperties.WATERLOGGED)) {
				world.playSound(player, pos, SoundEvents.GLASS.breakSound().orElseThrow().value(), SoundSource.BLOCKS, friction, explosionResistance);
				world.playSound(player, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, friction, explosionResistance);
				
				if (!player.isCreative())
					stackInHand.setCount(stackInHand.getCount() - 1);
				
				Block.popResource(world, pos, new ItemStack(ModVanillaLights.obsidian_chunk.get(), 1));
				
				return InteractionResult.CONSUME;
			}
			else
			{
				return getInteractionResult(state, world, pos, player, stackInHand, GetLavaVariant());	
			}
		}
		
		if (stackInHand.is(Blocks.REDSTONE_TORCH.asItem()))
			return getInteractionResult(state, world, pos, player, stackInHand, GetRedTorchVariant());

		if (stackInHand.is(Blocks.SOUL_TORCH.asItem()))
			return getInteractionResult(state, world, pos, player, stackInHand, GetSoulTorchVariant());

		if (stackInHand.is(ModVanillaLights.light_metal_ironage_block_floor_red_clear.get().asItem()))
			return getInteractionResult(state, world, pos, player, stackInHand, GetRedVariant());

		return InteractionResult.FAIL;
	}

	@NotNull
	private static InteractionResult getInteractionResult(BlockState state, Level world, BlockPos pos, Player player, ItemStack stackInHand, Block sconce) {
		world.setBlock(pos, zone.moddev.mc.ironagefurniture.api.SconceMetalData.transition(sconce, state), UPDATE_ALL);

		if (!player.isCreative())
			stackInHand.setCount(stackInHand.getCount() - 1);

		return InteractionResult.CONSUME;
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, Builder builder) {
		List<ItemStack> drops;

		ItemStack stack = zone.moddev.mc.ironagefurniture.api.SconceMetalData.frame(state);
		drops = new ArrayList<>();
		drops.add(stack);

		return drops;
	}
}
