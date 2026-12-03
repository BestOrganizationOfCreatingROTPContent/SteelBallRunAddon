package com.bocrc.ripples_balls.jojoimpl.stands.wired.entity;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredPortalEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredUtil;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

public class WiredPotHookEntity extends Entity {
    private static final EntityDataAccessor<Vector3f> ANCHOR = SynchedEntityData.defineId(WiredPotHookEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> TARGET = SynchedEntityData.defineId(WiredPotHookEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(WiredPotHookEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> POT = SynchedEntityData.defineId(WiredPotHookEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> BAIT = SynchedEntityData.defineId(WiredPotHookEntity.class, EntityDataSerializers.INT);

    public WiredPortalEffect portal;
    public float ropeLength;
    public Vec3 aimTargetPos;
    public Entity trackedEntity;
    public Entity hookedEntity;
    public Entity ignoredEntity;
    public int ignoredTicks;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private BlockPos lastActivatedBlock;

    public WiredPotHookEntity(EntityType<? extends WiredPotHookEntity> type, Level level) {
        super(type, level);
        this.noCulling = true;
    }

    public WiredPotHookEntity(WiredPortalEffect portal) {
        this(AddonEntityTypes.WIRED_POT_HOOK.get(), portal.level);
        this.portal = portal;
        setPos(portal.hookExitPos);
        this.entityData.set(ANCHOR, portal.hookExitPos.toVector3f());
        this.entityData.set(BAIT, portal.exitEntity != null? portal.exitEntity.getId(): -1);
        LivingEntity owner = portal.getStandUser();
        this.entityData.set(OWNER, owner != null? owner.getId(): -1);
        this.entityData.set(POT, portal.pos);
    }

    public void aimAt(Vec3 targetPos, Entity trackedEntity) {
        this.aimTargetPos = targetPos;
        this.trackedEntity = trackedEntity;
        this.ropeLength = (float) Mth.clamp(getAnchor().distanceTo(targetPos) + 0.5, 1, 44);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
        this.lerpSteps = 3;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() && lerpSteps > 0) {
            setPos(getX() + (lerpX - getX()) / lerpSteps, getY() + (lerpY - getY()) / lerpSteps, getZ() + (lerpZ - getZ()) / lerpSteps);
            lerpSteps--;
        }
        Vec3 toHook = position().subtract(getLarpedAnchor(1));
        if (toHook.lengthSqr() > 0.0001) {
            WiredUtil.faceAlong(this, toHook);
        } else setXRot(90);
        if (level().isClientSide()) return;

        LivingEntity user = portal != null? portal.getStandUser(): null;
        if (portal == null || portal.isStopped() || user == null) {
            discard();
            return;
        }

        Vec3 anchor = portal.hookExitPos;
        this.entityData.set(ANCHOR, anchor.toVector3f());
        this.entityData.set(BAIT, portal.exitEntity != null? portal.exitEntity.getId(): -1);
        if (ignoredTicks > 0) ignoredTicks--;

        if (hookedEntity != null) {
            if (!hookedEntity.isAlive() || hookedEntity.level() != level()) {
                release();
                return;
            }

            Entity rootEntity = hookedEntity.getRootVehicle();
            StandPower power = StandPower.get(user);
            float hitbox = rootEntity.getBbWidth() * rootEntity.getBbWidth() * rootEntity.getBbHeight();
            if (power != null && !power.consumeStamina(1.5f + hitbox * 4, true)) {
                release();
                return;
            }
            if (power != null && hookedEntity instanceof LivingEntity) power.addExp(.002f * hitbox);

            setPos(WiredUtil.getAttachPos(hookedEntity));

            boolean isBaitEntity = portal.exitEntity == rootEntity;
            double distance = anchor.distanceTo(rootEntity.position());
            if (this.ropeLength < 0.6f && (distance < 2.2 || isBaitEntity)) {
                Vec3 outPos = WiredUtil.getCauldronWaterCenter(level(), portal.pos).add(0, 0.2, 0);
                level().playSound(null, BlockPos.containing(anchor), SoundEvents.FISHING_BOBBER_RETRIEVE, getSoundSource(), 0.9f, 0.8f);
                rootEntity.teleportTo(outPos.x, outPos.y, outPos.z);
                rootEntity.setDeltaMovement((user.getX() - outPos.x) * 0.08, 0.45, (user.getZ() - outPos.z) * 0.08);
                rootEntity.hurtMarked = true;
                rootEntity.resetFallDistance();
                if (power != null)
                    power.addExp(rootEntity instanceof LivingEntity? .2f: .05f);
                ((ServerLevel) level()).sendParticles(ParticleTypes.SPLASH, outPos.x, outPos.y, outPos.z, 30, 0.3, 0.1, 0.3, 0);
                level().playSound(null, portal.pos, SoundEvents.PLAYER_SPLASH, getSoundSource(), 0.9f, 1);
                discard();
                return;
            }

            if (distance > this.ropeLength && !isBaitEntity) {
                rootEntity.setDeltaMovement(anchor.subtract(rootEntity.position()).normalize().scale(Mth.clamp((distance - this.ropeLength) * 0.45, 0.15, 1.2)).add(0, 0.06, 0));
                rootEntity.hurtMarked = true;
                rootEntity.resetFallDistance();
            }
            return;
        }

        if (this.ropeLength <= 0.05f && position().distanceTo(anchor) < 0.6) {
            discard();
            return;
        }

        if (trackedEntity != null) {
            if (!trackedEntity.isAlive() || trackedEntity.level() != level()) {
                trackedEntity = null;
            } else {
                aimAt(WiredUtil.predictTargetPos(trackedEntity, position(), 1.0), trackedEntity);
            }
        }

        if (aimTargetPos != null) {
            Vec3 dest = aimTargetPos;
            if (aimTargetPos.distanceTo(anchor) > ropeLength) {
                dest = anchor.add(aimTargetPos.subtract(anchor).normalize().scale(ropeLength));
            }
            Vec3 delta = dest.subtract(position());
            move(MoverType.SELF, delta.lengthSqr() > 1? delta.normalize(): delta);
            if (position().distanceTo(anchor) > ropeLength + 0.3) {
                setPos(anchor.add(position().subtract(anchor).normalize().scale(ropeLength)));
            }
        }

        List<Entity> touching = level().getEntities(this, getBoundingBox().inflate(0.35),
                e -> e != user && e.isAlive() && !e.isSpectator() && (e instanceof LivingEntity || e instanceof ItemEntity)
                        && !(ignoredTicks > 0 && e == ignoredEntity)
                        && !(portal.exitEntity == e && e != trackedEntity)
                        && !(portal.leftHook != null && portal.leftHook.hookedEntity == e)
                        && !(portal.rightHook != null && portal.rightHook.hookedEntity == e));
        if (!touching.isEmpty()) {
            attachTo(touching.getFirst());
            this.trackedEntity = null;
            return;
        }
        if (trackedEntity != null && position().distanceTo(WiredUtil.getAttachPos(trackedEntity)) < 1.4) {
            attachTo(trackedEntity);
            this.trackedEntity = null;
        }

        BlockState state = level().getBlockState(blockPosition());
        if (!blockPosition().equals(lastActivatedBlock)) {
            if (state.getBlock() instanceof LeverBlock lever) {
                lever.pull(state, level(), blockPosition(), null);
                this.lastActivatedBlock = blockPosition();
            } else if (state.getBlock() instanceof ButtonBlock button && !state.getValue(ButtonBlock.POWERED)) {
                button.press(state, level(), blockPosition(), null);
                this.lastActivatedBlock = blockPosition();
            }
        }

        if (isInWater() && this.random.nextInt(400) == 0 && level() instanceof ServerLevel serverLevel) {
            ItemEntity fish = WiredHookEntity.tryFish(serverLevel, position(), user);
            if (fish != null) attachTo(fish);
        }
    }

    private void attachTo(Entity entity) {
        this.hookedEntity = entity;
        this.entityData.set(TARGET, entity.getId());
        if (portal != null) {
            this.ropeLength = Math.min(this.ropeLength, (float) entity.position().distanceTo(portal.hookExitPos) + 0.5f);
        }
        level().playSound(null, blockPosition(), SoundEvents.CHAIN_HIT, getSoundSource(), 0.8f, 1.15f);
    }

    public void release() {
        this.ignoredEntity = this.hookedEntity;
        this.ignoredTicks = 30;
        this.hookedEntity = null;
        this.trackedEntity = null;
        this.aimTargetPos = position();
        this.entityData.set(TARGET, -1);
    }

    public Vec3 getAnchor() {
        return new Vec3(this.entityData.get(ANCHOR));
    }

    public Vec3 getLarpedAnchor(float partialTick) {
        Entity bait = level().getEntity(this.entityData.get(BAIT));
        return bait != null? WiredUtil.getBaitAttachPos(bait, partialTick): getAnchor();
    }

    public boolean isHooked() {
        return this.entityData.get(TARGET) >= 0;
    }

    public Entity getOwner() {
        return level().getEntity(this.entityData.get(OWNER));
    }

    public BlockPos getPotPos() {
        return this.entityData.get(POT);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ANCHOR, new Vector3f());
        builder.define(TARGET, -1);
        builder.define(OWNER, -1);
        builder.define(POT, BlockPos.ZERO);
        builder.define(BAIT, -1);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }
}
