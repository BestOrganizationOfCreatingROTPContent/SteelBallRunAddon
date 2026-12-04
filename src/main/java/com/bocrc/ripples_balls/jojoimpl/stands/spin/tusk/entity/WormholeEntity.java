package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.body_parts.BodyPartType;
import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.bocrc.ripples_balls.jojoimpl.body_parts.SeveredPartEntity;
import com.github.standobyte.jojo.customobjects.EntityWithStandSkin;
import com.github.standobyte.jojo.init.ModEntityAttributes;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.StandUtil;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.subsystems.target.HitResultUtil;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class WormholeEntity extends Entity implements EntityWithStandSkin {
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(WormholeEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> FACE = SynchedEntityData.defineId(WormholeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PAIR = SynchedEntityData.defineId(WormholeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ENTER = SynchedEntityData.defineId(WormholeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ARM_NAILS = SynchedEntityData.defineId(WormholeEntity.class, EntityDataSerializers.INT);
    private static final StandSkinPath SKIN = new StandSkinPath(AddonStands.TUSK.getId(), Optional.empty());

    public long createdAt;
    public int lifeLeft = 1200;

    public WormholeEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public WormholeEntity(LivingEntity owner, Vec3 pos, Direction face) {
        this(AddonEntityTypes.WORMHOLE.get(), owner.level());
        entityData.set(OWNER, Optional.of(owner.getUUID()));
        entityData.set(FACE, face.get3DDataValue());
        this.createdAt = owner.level().getGameTime();
        moveTo(pos.x, pos.y, pos.z, face.getAxis().isHorizontal() ? face.toYRot() : 0, face == Direction.UP ? 0 : face == Direction.DOWN ? 180 : 90);
    }

    public static void openWormhole(LivingEntity owner, Vec3 pos, Direction face) {
        WormholeEntity wormhole = new WormholeEntity(owner, pos, face);
        List<WormholeEntity> holes = holesOf(owner);
        WormholeEntity enter = holes.isEmpty() ? null : holes.getLast();

        if (enter != null) {
            if (enter.pair() != null) enter.pair().entityData.set(PAIR, -1);
            enter.entityData.set(PAIR, -1);
            enter.releaseParts();
            enter.entityData.set(ENTER, true);
            enter.entityData.set(ARM_NAILS, 0);
            enter.lifeLeft = Math.max(enter.lifeLeft, 1200);
        }
        holes.stream().filter(hole -> hole != enter).forEach(Entity::discard);

        wormhole.entityData.set(ENTER, enter == null);
        owner.level().addFreshEntity(wormhole);
        if (enter != null) {
            enter.entityData.set(PAIR, wormhole.getId());
            wormhole.entityData.set(PAIR, enter.getId());
        }
        owner.level().playSound(null, wormhole.getX(), wormhole.getY(), wormhole.getZ(), AddonSoundEvents.TUSK_WORMHOLE_OPEN.get(), wormhole.getSoundSource(), 1, 1);
    }

    public static List<WormholeEntity> holesOf(LivingEntity owner) {
        List<WormholeEntity> holes = new ArrayList<>(owner.level().getEntitiesOfClass(WormholeEntity.class, owner.getBoundingBox().inflate(128),
                wormhole -> wormhole.isOwnedBy(owner) && !wormhole.isRemoved()));
        holes.sort(Comparator.comparingLong((WormholeEntity wormhole) -> wormhole.createdAt).thenComparingInt(Entity::getId));
        return holes;
    }

    public static WormholeEntity armOf(LivingEntity owner) {
        for (WormholeEntity wormhole : holesOf(owner)) {
            for (Entity passenger : wormhole.getPassengers()) {
                if (passenger instanceof SeveredPartEntity severed && severed.getPartType() == BodyPartType.fromArm(owner.getMainArm())) {
                    return wormhole;
                }
            }
        }
        return null;
    }

    public static SeveredPartEntity partThrough(LivingEntity owner, BodyPartType part) {
        for (WormholeEntity wormhole : holesOf(owner)) {
            for (Entity passenger : wormhole.getPassengers()) {
                if (passenger instanceof SeveredPartEntity severed && severed.getPartType() == part) {
                    return severed;
                }
            }
        }
        return null;
    }

    public static WormholeEntity aimedHole(LivingEntity owner) {
        SeveredPartEntity head = partThrough(owner, BodyPartType.HEAD);
        Vec3 eye = head != null ? head.getEyePosition() : owner.getEyePosition();
        WormholeEntity aimed = null;
        double closest = Double.MAX_VALUE;

        for (WormholeEntity wormhole : holesOf(owner)) {
            double along = wormhole.position().subtract(eye).dot(owner.getLookAngle());
            double off = wormhole.position().subtract(eye).subtract(owner.getLookAngle().scale(along)).length();
            if (along < 0 || along > 32 || off > 1 + along * .05 || off >= closest
                    || HitResultUtil.clipBlocks(new ClipContext(eye, wormhole.position().add(Vec3.atLowerCornerOf(wormhole.getFace().getNormal()).scale(.1)),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner), owner.level()).getType() != HitResult.Type.MISS)
                continue;

            closest = off;
            aimed = wormhole;
        }
        return aimed;
    }

    public static Vec3 aimPoint(LivingEntity owner, double reach) {
        SeveredPartEntity head = partThrough(owner, BodyPartType.HEAD);
        Vec3 eye = head != null ? head.getEyePosition() : owner.getEyePosition();
        StandEntity ownStand = StandUtil.getSummonedStand(owner);
        ActionTarget aimed = HitResultUtil.clip(eye, owner.getLookAngle(), reach, reach, owner.level(),
                entity -> entity != owner && entity != head && entity != ownStand
                        && !entity.isSpectator() && entity.isPickable()
                        && !(entity instanceof Projectile) && !(entity instanceof WormholeEntity) && !(entity.getVehicle() instanceof WormholeEntity)
                        && !(entity instanceof StandEntity stand && stand.getUser() == owner),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, head != null ? head : owner, owner.getAttributeValue(ModEntityAttributes.STAND_PRECISION));
        return aimed.getClipPos().orElse(eye.add(owner.getLookAngle().scale(reach)));
    }

    public boolean isOwnedBy(LivingEntity owner) {
        return entityData.get(OWNER).isPresent() && entityData.get(OWNER).get().equals(owner.getUUID());
    }

    public WormholeEntity pair() {
        return level().getEntity(entityData.get(PAIR)) instanceof WormholeEntity pair && !pair.isRemoved() ? pair : null;
    }

    public boolean hasPair() {
        return entityData.get(PAIR) != -1;
    }

    public boolean isEnter() {
        return entityData.get(ENTER);
    }

    public Direction getFace() {
        return Direction.from3DDataValue(entityData.get(FACE));
    }

    public int getArmNails() {
        return entityData.get(ARM_NAILS);
    }

    public void useArmNail() {
        entityData.set(ARM_NAILS, Math.max(0, getArmNails() - 1));
    }

    public void sendThrough(SeveredPartEntity part) {
        WormholeEntity exit = pair();
        if (exit == null) return;

        if (!isEnter()) {
            this.entityData.set(ENTER, true);
            exit.entityData.set(ENTER, false);
            for (Entity passenger : new ArrayList<>(getPassengers())) {
                passenger.startRiding(exit, true);
            }
            exit.entityData.set(ARM_NAILS, getArmNails());
        }

        if (part.startRiding(exit, true)) {
            exit.lifeLeft = Math.max(exit.lifeLeft, 600);
            this.lifeLeft = Math.max(this.lifeLeft, 600);
            if (part.getPartType() != BodyPartType.HEAD) exit.entityData.set(ARM_NAILS, 5);
        }
    }

    public Vec3 armDirection() {
        Vec3 normal = Vec3.atLowerCornerOf(getFace().getNormal());
        if (this.entityData.get(OWNER).isEmpty() || level().getPlayerByUUID(this.entityData.get(OWNER).get()) == null)
            return normal;

        Vec3 dir = aimPoint(level().getPlayerByUUID(this.entityData.get(OWNER).get()), 64).subtract(position());
        if (dir.lengthSqr() < .0001) return normal;

        dir = dir.normalize();
        Vec3 along = dir.subtract(normal.scale(dir.dot(normal)));
        return dir.dot(normal) >= .4 ? dir
                : along.lengthSqr() < .0001 ? normal
                : along.normalize().scale(Math.sqrt(1 - .4 * .4)).add(normal.scale(.4));
    }

    @Override
    public Vec3 getLightProbePosition(float partialTicks) {
        return getPosition(partialTicks).add(Vec3.atLowerCornerOf(getFace().getNormal()).scale(.25));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;

        lifeLeft--;
        if (lifeLeft <= 0 || this.entityData.get(OWNER).isEmpty() || ((ServerLevel) level()).getEntity(this.entityData.get(OWNER).get()) == null
                || hasPair() && pair() == null
                || getPassengers().stream().anyMatch(passenger -> passenger instanceof SeveredPartEntity part && part.isReturning())) {
            this.discard();
            return;
        }
        if (!isEnter() || pair() == null) return;

        WormholeEntity exit = pair();
        Vec3 normal = Vec3.atLowerCornerOf(exit.getFace().getNormal());
        level().getEntities(this, getBoundingBox().inflate(.4),
                entity -> entity instanceof ItemEntity
                        || entity instanceof Player player && player.isShiftKeyDown() && !player.isSpectator()
        ).forEach(entity -> {
            Vec3 out = exit.getFace() == Direction.UP ? exit.position().add(0, .05, 0)
                    : exit.getFace() == Direction.DOWN ? exit.position().subtract(0, entity.getBbHeight() + .1, 0)
                    : exit.position().add(normal.scale(entity.getBbWidth() / 2 + .1)).subtract(0, entity.getBbHeight() * .5, 0);
            entity.teleportTo(out.x, out.y, out.z);
            entity.setDeltaMovement(normal.scale(Math.max(entity.getDeltaMovement().length(), .2)));
            entity.hurtMarked = true;

            if (entity instanceof LivingEntity living && !(StandPower.get(living) != null && StandPower.get(living).getPowerType() == AddonStands.TUSK.get())) {
                living.hurt(level().damageSources().magic(), living.getMaxHealth() * .5F);
            }
            level().playSound(null, out.x, out.y, out.z, AddonSoundEvents.TUSK_WORMHOLE_OPEN.get(), getSoundSource(), .6F, 1.4F);
        });
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        float scale = passenger instanceof SeveredPartEntity part && part.getOwner() != null ? part.getOwner().getScale() : 1;
        if (passenger instanceof SeveredPartEntity part && part.getPartType() == BodyPartType.HEAD) {
            Vec3 normal = Vec3.atLowerCornerOf(getFace().getNormal());
            callback.accept(passenger, getX() + normal.x * .3 * scale, getY() + normal.y * .3 * scale - .25 * scale, getZ() + normal.z * .3 * scale);
            if (this.entityData.get(OWNER).isPresent() && level().getPlayerByUUID(this.entityData.get(OWNER).get()) != null) {
                passenger.setYRot(level().getPlayerByUUID(this.entityData.get(OWNER).get()).getYRot());
                passenger.setXRot(level().getPlayerByUUID(this.entityData.get(OWNER).get()).getXRot());
                passenger.setYHeadRot(level().getPlayerByUUID(this.entityData.get(OWNER).get()).getYHeadRot());
            }
            return;
        }

        Vec3 dir = armDirection();
        double d0 = getX() + dir.x * .375 * scale;
        double d1 = getY() + dir.y * .375 * scale - .375 * scale;
        double d2 = getZ() + dir.z * .375 * scale;
        callback.accept(passenger, d0, d1, d2);
        passenger.setYRot((float) (Mth.atan2(-dir.x, dir.z) * Mth.RAD_TO_DEG));
        passenger.setXRot((float) (-Mth.atan2(dir.y, dir.horizontalDistance()) * Mth.RAD_TO_DEG));
        passenger.setYHeadRot((float) (Mth.atan2(-dir.x, dir.z) * Mth.RAD_TO_DEG));
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide()) {
            if (reason.shouldDestroy()) {
                level().playSound(null, getX(), getY(), getZ(), AddonSoundEvents.TUSK_WORMHOLE_CLOSE.get(), getSoundSource(), 1, 1);
            }
            releaseParts();

            WormholeEntity pair = pair();
            entityData.set(PAIR, -1);
            if (pair != null) {
                pair.entityData.set(PAIR, -1);
                pair.discard();
            }
        }
        super.remove(reason);
    }

    private void releaseParts() {
        Player owner = this.entityData.get(OWNER).isPresent() ? level().getServer().getPlayerList().getPlayer(this.entityData.get(OWNER).get()) : null;
        for (Entity passenger : new ArrayList<>(getPassengers())) {
            if (passenger instanceof SeveredPartEntity part) {
                if (owner != null) LivingBodyPartsData.get(owner).reattach(part.getPartType());
                part.discard();
            }
        }
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(2);
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof SeveredPartEntity;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER, Optional.empty());
        builder.define(FACE, Direction.UP.get3DDataValue());
        builder.define(PAIR, -1);
        builder.define(ENTER, false);
        builder.define(ARM_NAILS, 0);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {

    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {

    }

    @Override
    public @Nullable StandSkinPath getStandSkinId() {
        return SKIN;
    }

    @Override
    public void setStandSkinId(StandSkinPath skin) {

    }
}
