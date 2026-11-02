package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.init.AddonBlocks;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class RedstoneSource extends MinionSource {
    private final int _signal;

    public RedstoneSource(int signal) {
        _signal = signal;
    }

    @Override
    public int redstoneSignal(ScaryMonstersMinion minion) {
        return _signal;
    }

    @Override
    public void tick(ScaryMonstersMinion minion) {
        int signal = redstoneSignal(minion);
        if (signal == 0) return;

        BlockPos feet = minion.blockPosition();
        if (minion.level().getBlockState(feet).isAir()) {
            minion.level().setBlockAndUpdate(feet, AddonBlocks.MINION_SIGNAL.get().defaultBlockState().setValue(BlockStateProperties.POWER, signal));
        }
        if (minion.tickCount % 5 == 0 && minion.level() instanceof ServerLevel level) {
            level.sendParticles(DustParticleOptions.REDSTONE, minion.getX(), minion.getY(0.5), minion.getZ(), 2, 0.2, 0.2, 0.2, 0);
        }
    }
}
