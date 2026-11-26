package com.bocrc.ripples_balls.jojoimpl.simple_navigation;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.Target;

import javax.annotation.Nullable;

public class SwimNodeEvaluator2 extends NodeEvaluator2 {
    private final Long2ObjectMap<PathType> pathTypesByPosCache = new Long2ObjectOpenHashMap<>();
    public boolean allowBreaching;

    public SwimNodeEvaluator2(boolean allowBreaching) {
        this.allowBreaching = allowBreaching;
    }

    @Override
    public void prepare(PathNavigationRegion level, Entity entity) {
        super.prepare(level, entity);
        pathTypesByPosCache.clear();
    }

    @Override
    public void done() {
        super.done();
        pathTypesByPosCache.clear();
    }

    @Override
    public Node getStart() {
        return getNode(Mth.floor(entity.getBoundingBox().minX), Mth.floor(entity.getBoundingBox().minY + 0.5), Mth.floor(entity.getBoundingBox().minZ));
    }

    @Override
    public Target getTarget(double x, double y, double z) {
        return getTargetNodeAt(x, y, z);
    }

    @Override
    public int getNeighbors(Node[] outputArray, Node node) {
        int i = 0;
        Node up = findAcceptedNode(node.x, node.y + 1, node.z);
        Node down = findAcceptedNode(node.x, node.y - 1, node.z);
        Node north = findAcceptedNode(node.x, node.y, node.z - 1);
        Node east = findAcceptedNode(node.x + 1, node.y, node.z);
        Node south = findAcceptedNode(node.x, node.y, node.z + 1);
        Node west = findAcceptedNode(node.x - 1, node.y, node.z);

        if (up != null && !up.closed) {
            outputArray[i++] = up;
        }
        if (down != null && !down.closed) {
            outputArray[i++] = down;
        }
        if (north != null && !north.closed) {
            outputArray[i++] = north;
        }
        if (east != null && !east.closed) {
            outputArray[i++] = east;
        }
        if (south != null && !south.closed) {
            outputArray[i++] = south;
        }
        if (west != null && !west.closed) {
            outputArray[i++] = west;
        }

        if (north != null && north.costMalus >= 0 && east != null && east.costMalus >= 0) {
            Node northEast = findAcceptedNode(node.x + 1, node.y, node.z - 1);
            if (northEast != null && !northEast.closed) {
                outputArray[i++] = northEast;
            }
        }
        if (east != null && east.costMalus >= 0 && south != null && south.costMalus >= 0) {
            Node southEast = findAcceptedNode(node.x + 1, node.y, node.z + 1);
            if (southEast != null && !southEast.closed) {
                outputArray[i++] = southEast;
            }
        }
        if (south != null && south.costMalus >= 0 && west != null && west.costMalus >= 0) {
            Node southWest = findAcceptedNode(node.x - 1, node.y, node.z + 1);
            if (southWest != null && !southWest.closed) {
                outputArray[i++] = southWest;
            }
        }
        if (west != null && west.costMalus >= 0 && north != null && north.costMalus >= 0) {
            Node northWest = findAcceptedNode(node.x - 1, node.y, node.z - 1);
            if (northWest != null && !northWest.closed) {
                outputArray[i++] = northWest;
            }
        }

        return i;
    }


    @Nullable
    protected Node findAcceptedNode(int x, int y, int z) {
        Node node = null;
        PathType type = pathTypesByPosCache.computeIfAbsent(BlockPos.asLong(x, y, z), __ -> getPathType(currentContext, x, y, z));
        if (allowBreaching && type == PathType.BREACH || type == PathType.WATER) {
            float f = getPathfindingMalus(type);
            if (f >= 0.0F) {
                node = getNode(x, y, z);
                node.type = type;
                node.costMalus = Math.max(node.costMalus, f);
                if (currentContext.level.getFluidState(new BlockPos(x, y, z)).isEmpty()) {
                    node.costMalus += 8.0F;
                }
            }
        }
        return node;
    }


    @Override
    public PathType getPathType(PathfindingContext2 context, int x, int y, int z) {
        return getPathTypeOfEntity(context, x, y, z);
    }

    @Override
    public PathType getPathTypeOfEntity(PathfindingContext2 context, int x, int y, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int i = x; i < x + entityWidth; i++) {
            for (int j = y; j < y + entityHeight; j++) {
                for (int k = z; k < z + entityDepth; k++) {
                    BlockState state = context.getBlockState(pos.set(i, j, k));
                    FluidState fluid = state.getFluidState();
                    if (fluid.isEmpty() && state.isPathfindable(PathComputationType.WATER) && state.isAir()) {
                        return PathType.BREACH;
                    }
                    if (!fluid.is(FluidTags.WATER)) {
                        return PathType.BLOCKED;
                    }
                }
            }
        }

        return context.getBlockState(pos).isPathfindable(PathComputationType.WATER) ? PathType.WATER : PathType.BLOCKED;
    }
}
