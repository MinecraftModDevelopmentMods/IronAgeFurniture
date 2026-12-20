package zone.moddev.mc.ironagefurniture.api.blocks.lightsource.torch;

import net.minecraft.world.level.block.sounds.BlockSoundSet;

import net.minecraft.resources.ResourceKey;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import zone.moddev.mc.ironagefurniture.init.RegistrationProperties;

/** Unlit torches use the same server-side interaction and power rules as lit ones. */
public class LightSourceSconceTorchFloorUnlit extends LightSourceSconceTorchFloor {
    public LightSourceSconceTorchFloorUnlit(float hardness, float resistance, ResourceKey<BlockSoundSet> sound, String name) {
        super(RegistrationProperties.block(Properties.of().strength(hardness, resistance).sound(sound), name));
    }
    @Override protected boolean isLit() { return false; }
    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) { }
}
