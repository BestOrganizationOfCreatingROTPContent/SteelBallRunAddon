package com.bocrc.ripples_balls.jojoimpl.simple_navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public class GroundPathNavigation2 extends PathNavigation2 {
    public boolean avoidSun;

    public GroundPathNavigation2(Entity entity) {
        super(entity, new WalkNodeEvaluator2());
        nodeEvaluator.canPassDoors = true;
    }

    @Override
    public Path createPath(BlockPos pos, int accuracy) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        if (chunk == null) return null;

        if (chunk.getBlockState(pos).isAir()) {
            BlockPos below = pos.below();
            while (below.getY() > level.getMinBuildHeight() && chunk.getBlockState(below).isAir()) {
                below = below.below();
            }
            if (below.getY() > level.getMinBuildHeight()) {
                return super.createPath(below.above(), accuracy);
            }
            while (below.getY() < level.getMaxBuildHeight() && chunk.getBlockState(below).isAir()) {
                below = below.above();
            }
            pos = below;
        }

        if (!chunk.getBlockState(pos).isSolid()) {
            return super.createPath(pos, accuracy);
        }
        BlockPos above = pos.above();
        while (above.getY() < level.getMaxBuildHeight() && chunk.getBlockState(above).isSolid()) {
            above = above.above();
        }
        return super.createPath(above, accuracy);
    }

    @Override
    public Path createPath(Entity target, int accuracy) {
        return createPath(target.blockPosition(), accuracy);
    }

    @Override
    protected void moveTowards(Vec3 pos) {
        Vec3 move = pos.subtract(entity.position());
        Vec3 horizontal = new Vec3(move.x, 0, move.z);
        float speed = getSpeed();
        Vec3 step = horizontal.lengthSqr() > speed * speed ? horizontal.normalize().scale(speed) : horizontal;
        double ySpeed = entity.getDeltaMovement().y;
        if (entity.onGround() && move.y > entity.maxUpStep() && horizontal.lengthSqr() < Math.max(1, entity.getBbWidth())) {
            ySpeed = 0.42;
        }
        entity.setDeltaMovement(step.x, ySpeed, step.z);
        turnTo(move);
    }

    @Override
    protected void stopMoving() {
        entity.setDeltaMovement(0, entity.getDeltaMovement().y, 0);
    }

    @Override
    protected boolean canUpdatePath() {
        return entity.onGround() || entity.isInLiquid() || entity.isPassenger();
    }

    @Override
    protected Vec3 getTempEntityPos() {
        return new Vec3(entity.getX(), getSurfaceY(), entity.getZ());
    }

    private int getSurfaceY() {
        if (!entity.isInWater() || !nodeEvaluator.canFloat) return Mth.floor(entity.getY() + 0.5);

        int y = entity.getBlockY();
        BlockState state = level.getBlockState(BlockPos.containing(entity.getX(), y, entity.getZ()));
        for (int i = 0; state.is(Blocks.WATER); i++) {
            if (i >= 16) return entity.getBlockY();
            state = level.getBlockState(BlockPos.containing(entity.getX(), ++y, entity.getZ()));
        }
        return y;
    }

    @Override
    protected void trimPath() {
        super.trimPath();
        if (!avoidSun || level.canSeeSky(BlockPos.containing(entity.getX(), entity.getY() + 0.5, entity.getZ())))
            return;

        for (int i = 0; i < path.getNodeCount(); i++) {
            Node node = path.getNode(i);
            if (level.canSeeSky(new BlockPos(node.x, node.y, node.z))) {
                path.truncateNodes(i);
                return;
            }
        }
    }
}
