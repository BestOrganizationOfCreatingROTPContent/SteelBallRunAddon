package com.bocrc.ripples_balls.jojoimpl.simple_navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;

public class WaterBoundPathNavigation2 extends PathNavigation2 {
    public boolean allowBreaching;

    public WaterBoundPathNavigation2(Entity entity) {
        this(entity, entity.getType() == EntityType.DOLPHIN);
    }

    public WaterBoundPathNavigation2(Entity entity, boolean allowBreaching) {
        super(entity, new SwimNodeEvaluator2(allowBreaching));
        this.allowBreaching = allowBreaching;
    }

    @Override
    protected void moveTowards(Vec3 pos) {
        Vec3 move = pos.subtract(entity.position());
        if (entity.isInWater()) {
            Vec3 step = move.lengthSqr() > getSpeed() * getSpeed() ? move.normalize().scale(getSpeed()) : move;
            entity.setDeltaMovement(step.x, step.y + 0.005f, step.z);
        } else if (allowBreaching && move.y > 0 && entity.getDeltaMovement().y > -0.1) {
            Vec3 step = new Vec3(move.x, 0, move.z).normalize().scale(getSpeed());
            entity.setDeltaMovement(step.x, entity.getDeltaMovement().y, step.z);
        } else {
            Vec3 step = new Vec3(move.x, 0, move.z).normalize().scale(getSpeed() * 0.2F);
            entity.setDeltaMovement(step.x, entity.getDeltaMovement().y, step.z);
        }
        turnTo(move);
    }

    @Override
    protected void stopMoving() {
        if (entity.isInWater()) {
            entity.setDeltaMovement(entity.getDeltaMovement().scale(0.5));
        } else {
            entity.setDeltaMovement(0, entity.getDeltaMovement().y, 0);
        }
    }

    @Override
    protected boolean canUpdatePath() {
        return allowBreaching || entity.isInLiquid();
    }

    @Override
    protected Vec3 getTempEntityPos() {
        return new Vec3(entity.getX(), entity.getY(0.5), entity.getZ());
    }

    @Override
    protected double getGroundY(Vec3 pos) {
        return pos.y;
    }

    @Override
    protected boolean canMoveDirectly(Vec3 from, Vec3 to) {
        return isClearForMovementBetween(from, to, false);
    }

    @Override
    public boolean isStableDestination(BlockPos pos) {
        return !level.getBlockState(pos).isSolidRender(level, pos);
    }
}
