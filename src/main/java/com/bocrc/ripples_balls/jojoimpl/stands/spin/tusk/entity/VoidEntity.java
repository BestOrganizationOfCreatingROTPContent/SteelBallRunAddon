package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.customobjects.entity_projectile.DamagingEntity;
import com.github.standobyte.jojo.subsystems.target.HitResultUtil;
import com.github.standobyte.jojo.util.functions.MathUtil;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class VoidEntity extends DamagingEntity {
    private static final EntityDataAccessor<Integer> FACE = SynchedEntityData.defineId(VoidEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CLOSING = SynchedEntityData.defineId(VoidEntity.class, EntityDataSerializers.BOOLEAN);
    private static final double SPEED = .3;
    private @Nullable LivingEntity target;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    public double traveled;
    private @Nullable Vec3 lastPos;
    private int lastFace;
    public Long2ObjectOpenHashMap<VoidPixel> voidPixels = new Long2ObjectOpenHashMap<>();
    public int closeTicks;

    public VoidEntity(@Nullable LivingEntity owner, Level level, Vec3 spawnedAt, Direction face) {
        super(AddonEntityTypes.VOID.get(),owner,level);
        moveTo(spawnedAt);
        if (face != null) {
            this.entityData.set(FACE, face.get3DDataValue());
            setPos(spawnedAt.add(Vec3.atLowerCornerOf(face.getNormal()).scale(.02)));
        }

        this.target = level.getNearestEntity(LivingEntity.class, TargetingConditions.forCombat().range(16).selector(this::canHitEntity),
                null, spawnedAt.x, spawnedAt.y, spawnedAt.z, new AABB(spawnedAt, spawnedAt).inflate(16));
        standSkin = new StandSkinPath(AddonStands.TUSK.getId(), Optional.empty());
    }

    public VoidEntity(EntityType<VoidEntity> entityType, Level level) {
        super(entityType,level);
        this.noCulling = true;
        standSkin = new StandSkinPath(AddonStands.TUSK.getId(), Optional.empty());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FACE, -1);
        builder.define(CLOSING, false);
    }

    public int getFace() {
        return this.entityData.get(FACE);
    }

    public boolean isClosing() {
        return this.entityData.get(CLOSING);
    }

    public void close() {
        if (isClosing()) return;
        this.entityData.set(CLOSING, true);
        level().playSound(null, getX(), getY(), getZ(), AddonSoundEvents.TUSK_WORMHOLE_CLOSE.get(), getSoundSource(), 1, 1);
    }

    @Override
    public void tick() {
        super.tick();

        if (level().isClientSide()) {
            if (lerpSteps > 0) {
                setPos(getX() + (lerpX - getX()) / lerpSteps, getY() + (lerpY - getY()) / lerpSteps, getZ() + (lerpZ - getZ()) / lerpSteps);
                lerpSteps--;
            }

            if (getFace() != -1 && position().distanceToSqr(xo, yo, zo) > .0025) {
                if (lastPos != null && lastPos.distanceToSqr(position()) < 2.25) {
                    double dist = traveled + lastPos.distanceTo(position());
                    if (lastFace == getFace()) {
                        this.dig(lastPos, position(), getFace(), traveled, dist);
                    } else {
                        Vec3 lastNormal = Vec3.atLowerCornerOf(Direction.from3DDataValue(lastFace).getNormal());
                        Vec3 normal = Vec3.atLowerCornerOf(Direction.from3DDataValue(getFace()).getNormal());
                        this.dig(lastPos, position().subtract(lastNormal.scale(position().subtract(lastPos).dot(lastNormal))), lastFace, traveled, dist);
                        this.dig(lastPos.subtract(normal.scale(lastPos.subtract(position()).dot(normal))), position(), getFace(), traveled, dist);
                    }
                    traveled = dist;
                }
                lastPos = position();
                lastFace = getFace();
            }
        } else if (!isClosing()) {
            this.huntTarget();
        }

        if (isClosing()) {
            closeTicks++;
            if (!level().isClientSide() && closeTicks > 24) this.discard();
        } else if (!level().isClientSide() && tickCount > ticksLifespan()) {
            this.close();
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide() && reason.shouldDestroy() && !isClosing()) {
            level().playSound(null, getX(), getY(), getZ(), AddonSoundEvents.TUSK_WORMHOLE_CLOSE.get(), getSoundSource(), 1, 1);
        }
        super.remove(reason);
    }

    public void dig(Vec3 from, Vec3 to, int face, double fromDist, double toDist) {
        Vec3 normal = Vec3.atLowerCornerOf(Direction.from3DDataValue(face).getNormal());
        double rise = to.subtract(from).dot(normal);
        Vec3 along = to.subtract(from).subtract(normal.scale(rise));
        Vec3 side = along.lengthSqr() > .000001? along.normalize().cross(normal): Vec3.ZERO;

        AABB box = new AABB(from, from.add(along)).inflate(.2 * (1 - Math.abs(normal.x)), .2 * (1 - Math.abs(normal.y)), .2 * (1 - Math.abs(normal.z)));
        for (int x = Mth.floor(box.minX * 16); x <= Mth.floor(box.maxX * 16); x++) {
            for (int y = Mth.floor(box.minY * 16); y <= Mth.floor(box.maxY * 16); y++) {
                for (int z = Mth.floor(box.minZ * 16); z <= Mth.floor(box.maxZ * 16); z++) {
                    Vec3 cell = new Vec3((x + .5) / 16, (y + .5) / 16, (z + .5) / 16);
                    cell = cell.subtract(normal.scale(cell.subtract(from).dot(normal)));
                    double t = along.lengthSqr() > .000001? Mth.clamp(cell.subtract(from).dot(along) / along.lengthSqr(), 0, 1): 0;
                    if (cell.distanceTo(from.add(along.scale(t))) > .19) continue;

                    Vec3 start = cell.add(normal.scale(rise * t + .5));
                    BlockHitResult hit = HitResultUtil.clipBlocks(new ClipContext(start, start.subtract(normal), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, this), level());
                    if (hit.getType() != HitResult.Type.BLOCK || hit.isInside() || hit.getDirection().get3DDataValue() != face) continue;

                    Vec3 pos = hit.getLocation().add(normal.scale(.002));
                    voidPixels.putIfAbsent(((long) face << 48) | ((long) (Mth.floor(pos.x * 16) & 0xFFFF) << 32) | ((long) (Mth.floor(pos.y * 16) & 0xFFFF) << 16) | (Mth.floor(pos.z * 16) & 0xFFFF),
                            new VoidPixel(pos, face, Mth.lerp(t, fromDist, toDist), cell.subtract(from.add(along.scale(t))).dot(side), side));
                }
            }
        }
    }

    protected void huntTarget() {
        if (target == null || !target.isAlive() || level().getEntity(target.getId()) == null) {
            this.close();
            return;
        }

        if (getFace() != -1) {
            this.walk(target.position().subtract(this.position()));
            return;
        }

        Vec3 next = target.position().distanceTo(position()) < 1.5? MathUtil.moveTowards(position(), target.position(), SPEED * speedFactor): position().subtract(0, .5, 0);
        BlockHitResult hit = clip(position(), next);
        if (hit.getType() == HitResult.Type.MISS || hit.isInside()) {
            hit = clip(next.add(0, .05, 0), next.subtract(0, .15, 0));
        }

        if (hit.getType() == HitResult.Type.BLOCK && !hit.isInside()) {
            this.entityData.set(FACE, hit.getDirection().get3DDataValue());
            setPos(hit.getLocation().add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(.02)));
        } else {
            setPos(next);
        }
    }

    protected void walk(Vec3 toTarget) {
        Direction face = Direction.from3DDataValue(getFace());
        Vec3 normal = Vec3.atLowerCornerOf(face.getNormal());
        double behind = toTarget.dot(normal);
        Vec3 flat = toTarget.subtract(normal.scale(behind));
        Vec3 along = face.getAxis().isHorizontal() && behind < 0? new Vec3(0, 64, 0)
                : face.getAxis().isHorizontal() && toTarget.y < .5? flat.subtract(0, behind, 0)
                : flat;
        if (face != Direction.UP && behind > 0 && along.length() < .3) {
            this.entityData.set(FACE, -1);
            return;
        }
        if (along.length() < .0001) return;

        Vec3 dir = along.normalize();
        double step = Math.min(SPEED * speedFactor, along.length());
        Vec3 from = position().add(normal.scale(.05));
        BlockHitResult wall = clip(from, from.add(dir.scale(step + .4)));
        if (wall.getType() == HitResult.Type.BLOCK && !wall.isInside() && along.length() > wall.getLocation().distanceTo(from) - .05
                && clip(from.add(normal.scale(.6)), from.add(normal.scale(.6)).add(dir.scale(step + .4))).getType() == HitResult.Type.BLOCK) {
            if (face.getAxis().isHorizontal() && behind < 0 && wall.getDirection() == Direction.DOWN) {
                dir = flat.multiply(1, 0, 1);
                if (dir.length() < .05) return;
                step = Math.min(SPEED * speedFactor, dir.length());
                dir = dir.normalize();
                wall = clip(from, from.add(dir.scale(step + .4)));
            }

            Vec3 wallNormal = Vec3.atLowerCornerOf(wall.getDirection().getNormal());
            if (wall.getType() == HitResult.Type.BLOCK && !wall.isInside() && (face == Direction.DOWN && toTarget.y < 0
                    || face.getAxis().isHorizontal() && wall.getDirection().getAxis().isHorizontal() && toTarget.dot(wallNormal) < 0)) {
                dir = dir.subtract(wallNormal.scale(dir.dot(wallNormal)));
                if (dir.length() < .05) return;
                dir = dir.normalize();
                wall = clip(from, from.add(dir.scale(step + .4)));
            }
        }

        if (wall.isInside()) {
            this.entityData.set(FACE, -1);
            return;
        }

        if (wall.getType() == HitResult.Type.BLOCK && along.length() > wall.getLocation().distanceTo(from) - .05) {
            Vec3 inside = wall.getLocation().subtract(Vec3.atLowerCornerOf(wall.getDirection().getNormal()).scale(.05));
            BlockHitResult top = clip(inside.add(normal.scale(.6)), inside);
            if (clip(from, from.add(normal.scale(.6))).getType() == HitResult.Type.MISS
                    && clip(from.add(normal.scale(.6)), inside.add(normal.scale(.6))).getType() == HitResult.Type.MISS
                    && top.getType() == HitResult.Type.BLOCK && !top.isInside() && top.getDirection() == face) {
                if (wall.getLocation().distanceTo(from) <= step) {
                    setPos(top.getLocation().add(normal.scale(.02)));
                    return;
                }
            } else {
                Vec3 onWall = wall.getLocation().add(normal.scale(.33));
                BlockHitResult check = clip(onWall.add(Vec3.atLowerCornerOf(wall.getDirection().getNormal()).scale(.05)), onWall.subtract(Vec3.atLowerCornerOf(wall.getDirection().getNormal()).scale(.05)));
                if (check.getType() == HitResult.Type.BLOCK && !check.isInside() && check.getDirection() == wall.getDirection()) {
                    setPos(onWall.add(Vec3.atLowerCornerOf(wall.getDirection().getNormal()).scale(.02)));
                } else {
                    setPos(wall.getLocation().add(Vec3.atLowerCornerOf(wall.getDirection().getNormal()).scale(.02)));
                }
                this.entityData.set(FACE, wall.getDirection().get3DDataValue());
                return;
            }
        }

        Vec3 next = position().add(dir.scale(step));
        Vec3 ahead = next.add(dir.scale(.4));
        BlockHitResult past = clip(ahead.add(normal.scale(.05)), ahead.subtract(normal.scale(.6)));
        if (past.getType() == HitResult.Type.MISS) {
            Vec3 under = ahead.subtract(normal.scale(.1));
            BlockHitResult side = clip(under, under.subtract(dir.scale(step + .5)));
            if (side.getType() == HitResult.Type.BLOCK && !side.isInside()
                    && along.length() > side.getLocation().add(normal.scale(.08)).subtract(position()).dot(dir) - .05) {
                if (toTarget.y < 0 && (face == Direction.DOWN || side.getDirection() == Direction.DOWN)) {
                    this.entityData.set(FACE, -1);
                    return;
                }
                if (face == Direction.UP && toTarget.y > -.5) {
                    this.entityData.set(FACE, -1);
                    setPos(side.getLocation().add(Vec3.atLowerCornerOf(side.getDirection().getNormal()).scale(.05)));
                    return;
                }

                Vec3 onSide = side.getLocation().subtract(normal.scale(.32));
                BlockHitResult check = clip(onSide.add(Vec3.atLowerCornerOf(side.getDirection().getNormal()).scale(.05)), onSide.subtract(Vec3.atLowerCornerOf(side.getDirection().getNormal()).scale(.05)));
                if (check.getType() == HitResult.Type.BLOCK && !check.isInside() && check.getDirection() == side.getDirection()) {
                    setPos(onSide.add(Vec3.atLowerCornerOf(side.getDirection().getNormal()).scale(.02)));
                } else setPos(side.getLocation().add(Vec3.atLowerCornerOf(side.getDirection().getNormal()).scale(.02)));
                this.entityData.set(FACE, side.getDirection().get3DDataValue());
                return;
            }
        }

        BlockHitResult ground = clip(next.add(normal.scale(.05)), next.subtract(normal.scale(.6)));
        if (ground.getType() == HitResult.Type.BLOCK && !ground.isInside()) {
            this.entityData.set(FACE, ground.getDirection().get3DDataValue());
            setPos(ground.getLocation().add(Vec3.atLowerCornerOf(ground.getDirection().getNormal()).scale(.02)));
        } else if (past.getType() == HitResult.Type.BLOCK) {
            setPos(next);
        } else this.entityData.set(FACE, -1);
    }

    private BlockHitResult clip(Vec3 from, Vec3 to) {
        return HitResultUtil.clipBlocks(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this) {
            @Override
            public VoxelShape getBlockShape(BlockState state, BlockGetter level, BlockPos pos) {
                VoxelShape shape = super.getBlockShape(state, level, pos);
                return shape.max(Direction.Axis.Y) > 1? Shapes.join(shape, Shapes.block(), BooleanOp.AND): shape;
            }
        }, level());
    }

    @Override
    protected void checkHit() {
        if (isClosing()) return;

        Vec3 normal = getFace() == -1? new Vec3(0, 1, 0): Vec3.atLowerCornerOf(Direction.from3DDataValue(getFace()).getNormal());
        for (LivingEntity colliding : this.level().getEntitiesOfClass(LivingEntity.class, AABB.ofSize(position().add(normal.scale(.1)),
                .7 - Math.abs(normal.x) * .4, .7 - Math.abs(normal.y) * .4, .7 - Math.abs(normal.z) * .4), this::canHitEntity)) {
            onHit(new EntityHitResult(colliding));
            if (isClosing()) return;
        }
    }

    @Override
    protected void afterEntityHit(EntityHitResult entityRayTraceResult, boolean entityHurt) {
        if (entityHurt) this.close();
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
        this.lerpSteps = 3;
    }

    @Override
    public double lerpTargetX() {
        return this.lerpSteps > 0? this.lerpX: this.getX();
    }

    @Override
    public double lerpTargetY() {
        return this.lerpSteps > 0? this.lerpY: this.getY();
    }

    @Override
    public double lerpTargetZ() {
        return this.lerpSteps > 0? this.lerpZ: this.getZ();
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 4096;
    }

    @Override
    public int ticksLifespan() {
        return 1400;
    }

    @Override
    protected float getBaseDamage() {
        return 20;
    }

    @Override
    protected float getMaxHardnessBreakable() {
        return 0;
    }

    @Override
    public boolean standDamage() {
        return true;
    }

    public record VoidPixel(Vec3 pos, int face, double dist, double fromMiddle, Vec3 side) {
    }
}
