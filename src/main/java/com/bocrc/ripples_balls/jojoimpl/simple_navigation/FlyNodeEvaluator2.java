package com.bocrc.ripples_balls.jojoimpl.simple_navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.List;

public class FlyNodeEvaluator2 extends WalkNodeEvaluator2 {
    @Override
    public Node getStart() {
        int y;
        if (canFloat && entity.isInWater()) {
            y = entity.getBlockY();
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(entity.getX(), y, entity.getZ());
            for (BlockState state = currentContext.getBlockState(pos); state.is(Blocks.WATER); state = currentContext.getBlockState(pos)) {
                pos.set(entity.getX(), ++y, entity.getZ());
            }
        } else {
            y = Mth.floor(entity.getY() + 0.5);
        }

        BlockPos start = BlockPos.containing(entity.getX(), y, entity.getZ());
        if (!canStartAt(start)) {
            for (BlockPos pos : startCandidates()) {
                if (canStartAt(pos)) return getStartNode(pos);
            }
        }
        return getStartNode(start);
    }

    @Override
    protected boolean canStartAt(BlockPos pos) {
        return getPathfindingMalus(getCachedPathType(pos.getX(), pos.getY(), pos.getZ())) >= 0;
    }

    private Iterable<BlockPos> startCandidates() {
        AABB aabb = entity.getBoundingBox();
        if (aabb.getSize() >= 1) {
            return List.of(
                    BlockPos.containing(aabb.minX, entity.getBlockY(), aabb.minZ),
                    BlockPos.containing(aabb.minX, entity.getBlockY(), aabb.maxZ),
                    BlockPos.containing(aabb.maxX, entity.getBlockY(), aabb.minZ),
                    BlockPos.containing(aabb.maxX, entity.getBlockY(), aabb.maxZ));
        }
        AABB inflated = aabb.inflate(
                Math.max(0, 1.1F - aabb.getXsize()),
                Math.max(0, 1.1F - aabb.getYsize()),
                Math.max(0, 1.1F - aabb.getZsize()));
        return BlockPos.randomBetweenClosed(entity.getRandom(), 10,
                Mth.floor(inflated.minX), Mth.floor(inflated.minY), Mth.floor(inflated.minZ),
                Mth.floor(inflated.maxX), Mth.floor(inflated.maxY), Mth.floor(inflated.maxZ));
    }

    @Nullable
    protected Node findAcceptedNode(int x, int y, int z) {
        PathType type = getCachedPathType(x, y, z);
        float malus = getPathfindingMalus(type);
        if (malus < 0) return null;

        Node node = getNode(x, y, z);
        node.type = type;
        node.costMalus = Math.max(node.costMalus, malus);
        if (type == PathType.OPEN) {
            node.costMalus++;
        }
        return node;
    }

    private static int index(int dx, int dy, int dz) {
        return (dx + 1) * 9 + (dy + 1) * 3 + (dz + 1);
    }

    @Override
    public int getNeighbors(Node[] outputArray, Node origin) {
        Node[] neighbors = new Node[27];
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    neighbors[index(dx, dy, dz)] = findAcceptedNode(origin.x + dx, origin.y + dy, origin.z + dz);
                }
            }
        }

        int count = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    Node candidate = neighbors[index(dx, dy, dz)];
                    if (candidate != null && !candidate.closed && projectionsAllowed(neighbors, dx, dy, dz)) {
                        outputArray[count++] = candidate;
                    }
                }
            }
        }
        return count;
    }

    private boolean projectionsAllowed(Node[] neighbors, int dx, int dy, int dz) {
        int axes = (dx != 0 ? 1 : 0) | (dy != 0 ? 2 : 0) | (dz != 0 ? 4 : 0);
        for (int subset = 1; subset < axes; subset++) {
            if ((subset & axes) != subset) continue;

            Node projection = neighbors[index(
                    (subset & 1) != 0 ? dx : 0,
                    (subset & 2) != 0 ? dy : 0,
                    (subset & 4) != 0 ? dz : 0)];
            if (projection == null || projection.costMalus < 0) return false;
        }
        return true;
    }
}
