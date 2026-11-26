package com.bocrc.ripples_balls.jojoimpl.simple_navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class WallClimberNavigation2 extends GroundPathNavigation2 {
    public float climbSpeed = 0.2F;
    @Nullable
    private BlockPos pathToPosition;

    public WallClimberNavigation2(Entity entity) {
        super(entity);
    }

    @Override
    public Path createPath(BlockPos pos, int accuracy) {
        pathToPosition = pos;
        return super.createPath(pos, accuracy);
    }

    @Override
    public boolean moveTo(double x, double y, double z, double speedModifier) {
        return moveDirectlyIfNoPath(createPath(x, y, z, 1), BlockPos.containing(x, y, z), speedModifier);
    }

    @Override
    public boolean moveTo(Entity target, double speedModifier) {
        return moveDirectlyIfNoPath(createPath(target, 0), target.blockPosition(), speedModifier);
    }

    private boolean moveDirectlyIfNoPath(@Nullable Path newPath, BlockPos pos, double speedModifier) {
        if (newPath != null) return moveTo(newPath, speedModifier);

        pathToPosition = pos;
        this.speedModifier = speedModifier;
        return true;
    }

    @Override
    public void tick() {
        if (!isDone()) {
            super.tick();
            return;
        }
        if (pathToPosition == null) return;

        double reach = Math.max(entity.getBbWidth(), 1);
        if (pathToPosition.closerToCenterThan(entity.position(), reach)
                || entity.getY() > pathToPosition.getY() && BlockPos.containing(pathToPosition.getX(), entity.getY(), pathToPosition.getZ()).closerToCenterThan(entity.position(), reach)) {
            pathToPosition = null;
            stopMoving();
            return;
        }
        moveTowards(Vec3.atBottomCenterOf(pathToPosition));
    }

    @Override
    protected void moveTowards(Vec3 pos) {
        super.moveTowards(pos);
        if (!entity.horizontalCollision) return;

        Vec3 motion = entity.getDeltaMovement();
        entity.setDeltaMovement(motion.x, pos.y > entity.getY() ? climbSpeed : Math.max(motion.y, -0.15), motion.z);
        entity.resetFallDistance();
    }

    @Override
    protected boolean canUpdatePath() {
        return super.canUpdatePath() || entity.horizontalCollision;
    }

    @Override
    public void stop() {
        pathToPosition = null;
        super.stop();
    }
}
