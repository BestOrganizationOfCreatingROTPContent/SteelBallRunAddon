package com.bocrc.ripples_balls.jojoimpl.simple_navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public class FlyingPathNavigation2 extends PathNavigation2 {
    public FlyingPathNavigation2(Entity entity) {
        super(entity, new FlyNodeEvaluator2());
        nodeEvaluator.canPassDoors = true;
        nodeEvaluator.canFloat = true;
    }

    @Override
    public Path createPath(Entity target, int accuracy) {
        return createPath(target.blockPosition(), accuracy);
    }

    @Override
    public void tick() {
        tick++;
        if (hasDelayedRecomputation) {
            recomputePath();
        }
        if (isDone()) return;

        if (canUpdatePath()) {
            followThePath();
        } else if (path != null && !path.isDone()) {
            Vec3 next = path.getNextEntityPos(entity);
            if (entity.getBlockX() == Mth.floor(next.x) && entity.getBlockY() == Mth.floor(next.y) && entity.getBlockZ() == Mth.floor(next.z)) {
                path.advance();
            }
        }

        if (isDone()) {
            stopMoving();
            return;
        }
        moveTowards(path.getNextEntityPos(entity));
    }

    @Override
    protected void moveTowards(Vec3 pos) {
        Vec3 move = pos.subtract(entity.position());
        float speed = getSpeed();
        Vec3 motion = move.lengthSqr() > speed * speed ? move.normalize().scale(speed) : move;
        if (entity.horizontalCollision) {
            motion = new Vec3(motion.x, Math.max(motion.y, speed), motion.z);
        }
        entity.setDeltaMovement(motion);
        turnTo(move);
    }

    @Override
    protected void stopMoving() {
        entity.setDeltaMovement(Vec3.ZERO);
    }

    @Override
    protected boolean canMoveDirectly(Vec3 from, Vec3 to) {
        return isClearForMovementBetween(from, to, true);
    }

    @Override
    protected boolean canUpdatePath() {
        return nodeEvaluator.canFloat && entity.isInLiquid() || !entity.isPassenger();
    }

    @Override
    protected Vec3 getTempEntityPos() {
        return entity.position();
    }

    @Override
    public boolean isStableDestination(BlockPos pos) {
        return level.getBlockState(pos).entityCanStandOn(level, pos, entity);
    }
}
