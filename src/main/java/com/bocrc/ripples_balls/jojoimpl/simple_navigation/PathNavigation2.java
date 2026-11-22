package com.bocrc.ripples_balls.jojoimpl.simple_navigation;

import com.google.common.collect.ImmutableSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Set;

public abstract class PathNavigation2 {
    public final Entity entity;
    public final NodeEvaluator2 nodeEvaluator;
    protected final Level level;
    protected final PathFinder2 pathFinder;
    public float range = 32; // we don't have follow range for all living entities 😔
    public float speed;
    public double speedModifier = 1;
    public float maxVisitedNodesMultiplier = 1;
    @Nullable
    public BlockPos targetPos;
    public int reachRange;
    public boolean isStuck;
    @Nullable
    protected Path path;
    protected int tick;
    protected int lastStuckCheck;
    protected Vec3 lastStuckCheckPos = Vec3.ZERO;
    protected Vec3i timeoutCachedNode = Vec3i.ZERO;
    protected long timeoutTimer;
    protected long lastTimeoutCheck;
    protected double timeoutLimit;
    protected float maxDistanceToWaypoint = 0.5F;
    protected boolean hasDelayedRecomputation;
    protected long timeLastRecompute;

    public PathNavigation2(Entity entity, NodeEvaluator2 nodeEvaluator) {
        this.entity = entity;
        this.level = entity.level();
        this.nodeEvaluator = nodeEvaluator;
        this.pathFinder = new PathFinder2(nodeEvaluator);
        this.speed = entity instanceof LivingEntity living && living.getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED)
                ? (float) living.getAttributeValue(Attributes.MOVEMENT_SPEED) : 0.25F;
    }

    public float getSpeed() {
        return (float) (speed * speedModifier);
    }

    public void recomputePath() {
        if (level.getGameTime() - timeLastRecompute <= 20) {
            hasDelayedRecomputation = true;
            return;
        }
        if (targetPos != null) {
            path = null;
            path = createPath(targetPos, reachRange);
            timeLastRecompute = level.getGameTime();
            hasDelayedRecomputation = false;
        }
    }

    @Nullable
    public Path createPath(double x, double y, double z, int accuracy) {
        return createPath(BlockPos.containing(x, y, z), accuracy);
    }

    @Nullable
    public Path createPath(Set<BlockPos> positions, int accuracy) {
        return createPath(positions, 8, false, accuracy);
    }

    @Nullable
    public Path createPath(BlockPos pos, int accuracy) {
        return createPath(ImmutableSet.of(pos), 8, false, accuracy);
    }

    @Nullable
    public Path createPath(Entity target, int accuracy) {
        return createPath(ImmutableSet.of(target.blockPosition()), 16, true, accuracy);
    }

    @Nullable
    protected Path createPath(Set<BlockPos> targets, int regionOffset, boolean offsetUpward, int accuracy) {
        if (targets.isEmpty() || entity.getY() < level.getMinBuildHeight() || !canUpdatePath()) return null;
        if (path != null && !path.isDone() && targets.contains(targetPos)) return path;

        level.getProfiler().push("pathfind");
        BlockPos from = offsetUpward ? entity.blockPosition().above() : entity.blockPosition();
        int radius = (int) (range + regionOffset);
        PathNavigationRegion region = new PathNavigationRegion(level, from.offset(-radius, -radius, -radius), from.offset(radius, radius, radius));
        Path newPath = pathFinder.findPath(region, entity, targets, range, accuracy, maxVisitedNodesMultiplier);
        level.getProfiler().pop();
        if (newPath != null && newPath.getTarget() != null) {
            targetPos = newPath.getTarget();
            reachRange = accuracy;
            resetStuckTimeout();
        }
        return newPath;
    }

    public boolean moveTo(double x, double y, double z, double speedModifier) {
        return moveTo(createPath(x, y, z, 1), speedModifier);
    }

    public boolean moveTo(Entity target, double speedModifier) {
        Path newPath = createPath(target, 1);
        return newPath != null && moveTo(newPath, speedModifier);
    }

    public boolean moveTo(@Nullable Path newPath, double speedModifier) {
        if (newPath == null) {
            path = null;
            return false;
        }
        if (!newPath.sameAs(path)) {
            path = newPath;
        }
        if (isDone()) return false;

        trimPath();
        if (path.getNodeCount() <= 0) return false;

        this.speedModifier = speedModifier;
        lastStuckCheck = tick;
        lastStuckCheckPos = getTempEntityPos();
        return true;
    }

    @Nullable
    public Path getPath() {
        return path;
    }

    public void tick() {
        tick++;
        if (hasDelayedRecomputation) {
            recomputePath();
        }
        if (isDone()) return;

        if (canUpdatePath()) {
            followThePath();
        } else if (path != null && !path.isDone()) {
            Vec3 pos = getTempEntityPos();
            Vec3 next = path.getNextEntityPos(entity);
            if (pos.y > next.y && !entity.onGround() && Mth.floor(pos.x) == Mth.floor(next.x) && Mth.floor(pos.z) == Mth.floor(next.z)) {
                path.advance();
            }
        }

        if (isDone()) {
            stopMoving();
            return;
        }
        Vec3 next = path.getNextEntityPos(entity);
        moveTowards(new Vec3(next.x, getGroundY(next), next.z));
    }

    protected abstract void moveTowards(Vec3 pos);

    protected abstract void stopMoving();

    protected void turnTo(Vec3 move) {
        if (move.horizontalDistanceSqr() < 0.0001) return;
        float yRot = (float) (Mth.atan2(move.z, move.x) * Mth.RAD_TO_DEG) - 90;
        entity.setYRot(yRot);
        entity.setYHeadRot(yRot);
        if (entity instanceof LivingEntity living) {
            living.setYBodyRot(yRot);
        }
    }

    protected double getGroundY(Vec3 pos) {
        BlockPos blockPos = BlockPos.containing(pos);
        return level.getBlockState(blockPos.below()).isAir() ? pos.y : WalkNodeEvaluator2.getFloorLevel(level, blockPos);
    }

    protected void followThePath() {
        Vec3 pos = getTempEntityPos();
        float width = entity.getBbWidth();
        maxDistanceToWaypoint = width > 0.75F ? width / 2 : 0.75F - width / 2;
        Vec3i next = path.getNextNodePos();
        double dx = Math.abs(entity.getX() - (next.getX() + ((int) (width + 1)) / 2D));
        double dy = Math.abs(entity.getY() - next.getY());
        double dz = Math.abs(entity.getZ() - (next.getZ() + ((int) (width + 1)) / 2D));
        boolean reached = dx <= maxDistanceToWaypoint && dz <= maxDistanceToWaypoint && dy < 1;
        if (reached || canCutCorner(path.getNextNode().type) && shouldTargetNextNodeInDirection(pos)) {
            path.advance();
        }
        doStuckDetection(pos);
    }

    private boolean shouldTargetNextNodeInDirection(Vec3 pos) {
        if (path.getNextNodeIndex() + 1 >= path.getNodeCount()) return false;
        Vec3 next = Vec3.atBottomCenterOf(path.getNextNodePos());
        if (!pos.closerThan(next, 2)) return false;
        if (canMoveDirectly(pos, path.getNextEntityPos(entity))) return true;

        Vec3 afterNext = Vec3.atBottomCenterOf(path.getNodePos(path.getNextNodeIndex() + 1));
        Vec3 toNext = next.subtract(pos);
        Vec3 toAfterNext = afterNext.subtract(pos);
        double toNextSqr = toNext.lengthSqr();
        if (toAfterNext.lengthSqr() >= toNextSqr && toNextSqr >= 0.5) return false;
        return toAfterNext.normalize().dot(toNext.normalize()) < 0;
    }

    protected void doStuckDetection(Vec3 pos) {
        float speed = getSpeed();
        if (tick - lastStuckCheck > 100) {
            float minDistance = (speed >= 1 ? speed : speed * speed) * 100 * 0.25F;
            isStuck = pos.distanceToSqr(lastStuckCheckPos) < minDistance * minDistance;
            if (isStuck) {
                stop();
            }
            lastStuckCheck = tick;
            lastStuckCheckPos = pos;
        }

        if (path != null && !path.isDone()) {
            Vec3i next = path.getNextNodePos();
            long time = level.getGameTime();
            if (next.equals(timeoutCachedNode)) {
                timeoutTimer += time - lastTimeoutCheck;
            } else {
                timeoutCachedNode = next;
                double distance = pos.distanceTo(Vec3.atBottomCenterOf(timeoutCachedNode));
                timeoutLimit = speed > 0 ? distance / speed * 20 : 0;
            }
            if (timeoutLimit > 0 && timeoutTimer > timeoutLimit * 3) {
                timeoutPath();
            }
            lastTimeoutCheck = time;
        }
    }

    public void timeoutPath() {
        resetStuckTimeout();
        stop();
    }

    public void resetStuckTimeout() {
        timeoutCachedNode = Vec3i.ZERO;
        timeoutTimer = 0;
        timeoutLimit = 0;
        isStuck = false;
    }

    public boolean isDone() {
        return path == null || path.isDone();
    }

    public boolean isInProgress() {
        return !isDone();
    }

    public void stop() {
        path = null;
        stopMoving();
    }

    protected abstract Vec3 getTempEntityPos();

    protected abstract boolean canUpdatePath();

    protected void trimPath() {
        if (path == null) return;
        for (int i = 0; i < path.getNodeCount(); i++) {
            Node node = path.getNode(i);
            if (level.getBlockState(new BlockPos(node.x, node.y, node.z)).is(BlockTags.CAULDRONS)) {
                path.replaceNode(i, node.cloneAndMove(node.x, node.y + 1, node.z));
                Node nextNode = i + 1 < path.getNodeCount() ? path.getNode(i + 1) : null;
                if (nextNode != null && node.y >= nextNode.y) {
                    path.replaceNode(i + 1, node.cloneAndMove(nextNode.x, node.y + 1, nextNode.z));
                }
            }
        }
    }

    protected boolean canMoveDirectly(Vec3 from, Vec3 to) {
        return false;
    }

    protected boolean isClearForMovementBetween(Vec3 from, Vec3 to, boolean allowSwimming) {
        Vec3 target = new Vec3(to.x, to.y + entity.getBbHeight() * 0.5, to.z);
        return level.clip(new ClipContext(from, target, ClipContext.Block.COLLIDER, allowSwimming ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE, entity))
                .getType() == HitResult.Type.MISS;
    }

    public boolean canCutCorner(PathType type) {
        return type != PathType.DANGER_FIRE && type != PathType.DANGER_OTHER && type != PathType.WALKABLE_DOOR;
    }

    public boolean isStableDestination(BlockPos pos) {
        BlockPos below = pos.below();
        return level.getBlockState(below).isSolidRender(level, below);
    }

    public boolean shouldRecomputePath(BlockPos pos) {
        if (hasDelayedRecomputation || path == null || path.isDone() || path.getNodeCount() == 0) return false;
        Node end = path.getEndNode();
        Vec3 middle = new Vec3((end.x + entity.getX()) / 2, (end.y + entity.getY()) / 2, (end.z + entity.getZ()) / 2);
        return pos.closerToCenterThan(middle, path.getNodeCount() - path.getNextNodeIndex());
    }
}
