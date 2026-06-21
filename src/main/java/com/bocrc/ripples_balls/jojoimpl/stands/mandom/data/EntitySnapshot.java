package com.bocrc.ripples_balls.jojoimpl.stands.mandom.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public record EntitySnapshot(int tick, UUID uuid, String entityTypeId, CompoundTag serializedNbt, Vec3 position, boolean removed) {
    public EntitySnapshot {
        serializedNbt = serializedNbt.copy();
    }
}
