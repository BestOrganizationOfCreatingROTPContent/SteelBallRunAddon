package com.bocrc.ripples_balls.jojoimpl.simple_navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathTypeCache;

import javax.annotation.Nullable;

public class PathfindingContext2 {
    public final CollisionGetter level;
    public final BlockPos entityPos;
    public final BlockPos.MutableBlockPos currentEvalPos = new BlockPos.MutableBlockPos();
    @Nullable
    private final PathTypeCache _cache;

    public PathfindingContext2(CollisionGetter level, Entity entity) {
        this.level = level;
        this._cache = entity.level() instanceof ServerLevel serverLevel ? serverLevel.getPathTypeCache() : null;
        this.entityPos = entity.blockPosition();
    }

    public PathType getPathTypeFromState(int x, int y, int z) {
        BlockPos pos = currentEvalPos.set(x, y, z);
        return _cache == null ? WalkNodeEvaluator2.getPathTypeFromState(level, pos) : _cache.getOrCompute(level, pos);
    }

    public BlockState getBlockState(BlockPos pos) {
        return level.getBlockState(pos);
    }
}
