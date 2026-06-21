package com.bocrc.ripples_balls.jojoimpl.stands.mandom.data;

import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

public record ContainerSnapshot(int tick, @Nullable CompoundTag nbt) {
    public ContainerSnapshot {
        nbt = nbt == null ? null : nbt.copy();
    }
}
