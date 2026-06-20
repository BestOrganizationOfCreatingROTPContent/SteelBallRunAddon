package com.bocrc.ripples_balls.jojoimpl.stands.mandom.data;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public record BlockChangeRecord(BlockPos pos, int tick, BlockState oldState, @Nullable CompoundTag oldBlockEntityNbt) {
    public BlockChangeRecord {
        pos = pos.immutable();
        oldBlockEntityNbt = oldBlockEntityNbt == null ? null : oldBlockEntityNbt.copy();
    }
}
