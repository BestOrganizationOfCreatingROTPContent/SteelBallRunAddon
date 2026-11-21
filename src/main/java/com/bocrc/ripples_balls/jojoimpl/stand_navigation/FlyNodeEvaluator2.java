package com.bocrc.ripples_balls.jojoimpl.stand_navigation;

import com.github.standobyte.jojo.adventure.npc.ai.player_crutch.WalkNodeEvaluator2;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.List;

public class FlyNodeEvaluator2 extends WalkNodeEvaluator2 {
    public FlyNodeEvaluator2() {
    }

    public Node getStart() {
        int i;
        if (this.canFloat() && this.entity.isInWater()) {
            i = this.entity.getBlockY();
            BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos(this.entity.getX(), (double) i, this.entity.getZ());

            for (BlockState blockstate = this.currentContext.getBlockState(blockpos$mutableblockpos); blockstate.is(Blocks.WATER); blockstate = this.currentContext.getBlockState(blockpos$mutableblockpos)) {
                double var10001 = this.entity.getX();
                ++i;
                blockpos$mutableblockpos.set(var10001, (double) i, this.entity.getZ());
            }
        } else {
            i = Mth.floor(this.entity.getY() + (double) 0.5F);
        }

        BlockPos blockpos1 = BlockPos.containing(this.entity.getX(), (double) i, this.entity.getZ());
        if (!this.canStartAt(blockpos1)) {
            for (BlockPos blockpos : this.iteratePathfindingStartNodeCandidatePositions(this.entity)) {
                if (this.canStartAt(blockpos)) {
                    return super.getStartNode(blockpos);
                }
            }
        }

        return super.getStartNode(blockpos1);
    }

    protected boolean canStartAt(BlockPos pos) {
        PathType pathtype = this.getCachedPathType(pos.getX(), pos.getY(), pos.getZ());
        return pathtype.getMalus() >= 0.0F;
    }

    @Nullable
    protected Node findAcceptedNode(int x, int y, int z) {
        Node node = null;
        PathType pathtype = this.getCachedPathType(x, y, z);
        float f = pathtype.getMalus();
        if (f >= 0.0F) {
            node = this.getNode(x, y, z);
            node.type = pathtype;
            node.costMalus = Math.max(node.costMalus, f);
            if (pathtype == PathType.WALKABLE) {
                ++node.costMalus;
            }
        }

        return node;
    }

    private boolean hasMalus(@Nullable Node node) {
        return node != null && node.costMalus >= 0.0F;
    }

    private boolean isOpen(@Nullable Node node) {
        return node != null && !node.closed;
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

                    neighbors[index(dx, dy, dz)] = findAcceptedNode(
                            origin.x + dx,
                            origin.y + dy,
                            origin.z + dz);
                }
            }
        }

        int count = 0;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;

                    Node candidate = neighbors[index(dx, dy, dz)];

                    if (isOpen(candidate)
                            && projectionsAllowed(neighbors, dx, dy, dz)) {
                        outputArray[count++] = candidate;
                    }
                }
            }
        }

        return count;
    }

    private boolean projectionsAllowed(Node[] neighbors, int dx, int dy, int dz) {
        int axes = (dx != 0 ? 1 : 0)
                | (dy != 0 ? 2 : 0)
                | (dz != 0 ? 4 : 0);

        for (int subset = 1; subset < axes; subset++) {
            if ((subset & axes) != subset) continue;

            int px = (subset & 1) != 0 ? dx : 0;
            int py = (subset & 2) != 0 ? dy : 0;
            int pz = (subset & 4) != 0 ? dz : 0;

            if (!hasMalus(neighbors[index(px, py, pz)])) {
                return false;
            }
        }

        return true;
    }

    private Iterable<BlockPos> iteratePathfindingStartNodeCandidatePositions(LivingEntity livingEntity) {
        AABB aabb = livingEntity.getBoundingBox();
        boolean flag = aabb.getSize() < (double) 1.0F;
        if (!flag) {
            return List.of(BlockPos.containing(aabb.minX, (double) livingEntity.getBlockY(), aabb.minZ), BlockPos.containing(aabb.minX, (double) livingEntity.getBlockY(), aabb.maxZ), BlockPos.containing(aabb.maxX, (double) livingEntity.getBlockY(), aabb.minZ), BlockPos.containing(aabb.maxX, (double) livingEntity.getBlockY(), aabb.maxZ));
        } else {
            double d0 = Math.max((double) 0.0F, (double) 1.1F - aabb.getZsize());
            double d1 = Math.max((double) 0.0F, (double) 1.1F - aabb.getXsize());
            double d2 = Math.max((double) 0.0F, (double) 1.1F - aabb.getYsize());
            AABB aabb1 = aabb.inflate(d1, d2, d0);
            return BlockPos.randomBetweenClosed(livingEntity.getRandom(), 10, Mth.floor(aabb1.minX), Mth.floor(aabb1.minY), Mth.floor(aabb1.minZ), Mth.floor(aabb1.maxX), Mth.floor(aabb1.maxY), Mth.floor(aabb1.maxZ));
        }
    }
}
