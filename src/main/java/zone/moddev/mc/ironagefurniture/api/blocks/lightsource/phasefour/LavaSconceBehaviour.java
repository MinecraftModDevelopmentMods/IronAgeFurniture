package zone.moddev.mc.ironagefurniture.api.blocks.lightsource.phasefour;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import zone.moddev.mc.ironagefurniture.api.SconceMetalData;
import zone.moddev.mc.ironagefurniture.api.blocks.base.FurnitureBlock;
import zone.moddev.mc.ironagefurniture.api.entity.ReleasedLavaLamp;
import zone.moddev.mc.ironagefurniture.init.ModVanillaLights;

/** Mining, power and support loss share one ownership policy for the lamp. */
public final class LavaSconceBehaviour {
    public static boolean silk(Level level, net.minecraft.world.item.ItemInstance tool) {
        return EnchantmentHelper.getItemEnchantmentLevel(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SILK_TOUCH), tool) > 0;
    }
    public static List<ItemStack> drops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = new ArrayList<>();
        drops.add(SconceMetalData.frame(state));
        var tool = params.getOptionalParameter(LootContextParams.TOOL);
        if (tool != null && silk(params.getLevel(), tool)) drops.add(new ItemStack(ModVanillaLights.light_metal_ironage_block_floor_lava_clear.get()));
        return drops;
    }
    public static boolean release(Level level, BlockPos pos, BlockState state, boolean wall, boolean preserve) {
        double x = pos.getX() + .5, z = pos.getZ() + .5;
        if (wall) {
            Direction outward = state.getValue(FurnitureBlock.DIRECTION);
            x -= .25 * outward.getStepX();
            z -= .25 * outward.getStepZ();
        }
        return level.addFreshEntity(new ReleasedLavaLamp(level, x, pos.getY() + .3125, z, pos.getY(), preserve));
    }
    public static void shatter(Level level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.GLASS.breakSound().orElseThrow().value(), SoundSource.BLOCKS, 1, 1);
        level.setBlockAndUpdate(pos, Blocks.FIRE.defaultBlockState());
    }
    public static boolean water(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid, boolean wall) {
        if (state.getValue(FurnitureBlock.WATERLOGGED) || !fluid.is(Fluids.WATER)) return false;
        if (!level.isClientSide()) {
            level.setBlock(pos, SconceMetalData.empty(state, wall).setValue(FurnitureBlock.WATERLOGGED, true), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.GLASS.breakSound().orElseThrow().value(), SoundSource.BLOCKS, 1, 1);
            level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, .5F, 2.6F);
            if (level instanceof ServerLevel server) Block.popResource(server, pos, new ItemStack(ModVanillaLights.obsidian_chunk.get()));
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return true;
    }
    public static void releasePowered(BlockState state, ServerLevel level, BlockPos pos, boolean wall) {
        if (!level.hasNeighborSignal(pos) || !level.isEmptyBlock(pos.below()) || !state.canSurvive(level, pos)) return;
        var nearest = level.getNearestPlayer(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, -1, false);
        if (release(level, pos, state, wall, nearest != null && nearest.isCreative()))
            level.setBlockAndUpdate(pos, SconceMetalData.empty(state, wall));
    }
    private LavaSconceBehaviour() { }
}
