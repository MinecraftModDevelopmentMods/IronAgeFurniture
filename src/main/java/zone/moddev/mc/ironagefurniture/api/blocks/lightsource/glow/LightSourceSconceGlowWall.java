package zone.moddev.mc.ironagefurniture.api.blocks.lightsource.glow;

import net.minecraft.world.level.block.sounds.BlockSoundSet;

import net.minecraft.resources.ResourceKey;

import zone.moddev.mc.ironagefurniture.api.blocks.base.FurnitureBlock;
import zone.moddev.mc.ironagefurniture.api.blocks.lightsource.torch.LightSourceSconceTorchWall;
import zone.moddev.mc.ironagefurniture.init.ModVanillaLights;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;

public class LightSourceSconceGlowWall extends LightSourceSconceTorchWall {
	public LightSourceSconceGlowWall(BlockBehaviour.Properties properties) {
		super(properties);

		this.registerDefaultState(this.defaultBlockState().setValue(FurnitureBlock.DIRECTION, Direction.NORTH).setValue(FurnitureBlock.WATERLOGGED, false));
		this.generateShapes(this.getStateDefinition().getPossibleStates());
	}

	@Override
	protected boolean HasFlame() {
		return false;
	}

	@Override
	protected boolean CanEx() {
		return false;
	}

	@Override
	protected Block LightDrop() {
		return ModVanillaLights.light_metal_ironage_block_floor_glow_clear.get();
	}

	@Override
	protected void generateShapes(ImmutableList<BlockState> states) {
		ImmutableMap.Builder<BlockState, VoxelShape> builder = new ImmutableMap.Builder<>();
		for (BlockState state : states) {
			VoxelShape shapes = Shapes.empty();

			shapes = Shapes.joinUnoptimized(shapes, FurnitureBlock.getShapes(FurnitureBlock.rotate(Block.box(6, 9, 9, 10, 10, 16), Direction.SOUTH))[state.getValue(FurnitureBlock.DIRECTION).get2DDataValue()], BooleanOp.OR); // sconce holder
			shapes = Shapes.joinUnoptimized(shapes, FurnitureBlock.getShapes(FurnitureBlock.rotate(Block.box(6, 5, 9, 10, 11, 13), Direction.SOUTH))[state.getValue(FurnitureBlock.DIRECTION).get2DDataValue()], BooleanOp.OR); // torch

			builder.put(state, shapes.optimize());
		}

		_shapes = builder.build();
	}

	public LightSourceSconceGlowWall(float hardness, float blastResistance, ResourceKey<BlockSoundSet> sound, String name) {
		super(zone.moddev.mc.ironagefurniture.init.RegistrationProperties.block(Block.Properties.of().strength(hardness, blastResistance).sound(sound).lightLevel((p_50886_) -> 14), name));

		this.registerDefaultState(this.defaultBlockState().setValue(FurnitureBlock.DIRECTION, Direction.NORTH));
		this.generateShapes(this.getStateDefinition().getPossibleStates());
		//this.setRegistryName(name);
	}
}
