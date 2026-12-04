package com.bocrc.ripples_balls.jojoimpl.stands.wired.entity;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredUtil;
import com.github.standobyte.jojo.customobjects.entity_projectile.ModdedProjectileEntity;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.util.functions.FriendlyFireCheck;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.*;

import java.util.List;

public class WiredHookEntity extends ModdedProjectileEntity {
    private static final EntityDataAccessor<Boolean> LATCHED = SynchedEntityData.defineId(WiredHookEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<BlockPos> ANCHOR = SynchedEntityData.defineId(WiredHookEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> SLOT = SynchedEntityData.defineId(WiredHookEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TARGET = SynchedEntityData.defineId(WiredHookEntity.class, EntityDataSerializers.INT);

    public int lifeSpan = Integer.MAX_VALUE;
    public float ropeLength = 5;
    public Entity hookedEntity;
    public boolean isFlying;
    public BlockPos stuckBlockPos;
    public Vec3 aimTargetPos;
    public Entity trackedEntity;
    public int slapTicks;
    public float slapStartAngle;
    public float slapEndAngle;
    public float slapStartRadius;
    public float slapStartY;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private Vec3 portalEntryPos;
    private Vec3 portalExitPos;

    public WiredHookEntity(EntityType<? extends WiredHookEntity> type, Level level) {
        super(type, level);
        this.noCulling = true;
    }

    public WiredHookEntity(LivingEntity owner, Level level) {
        this(AddonEntityTypes.WIRED_HOOK.get(), level);
        setOwner(owner);
    }

    public static Vec3 getMouthOrigin(LivingEntity owner) {
        return owner.getEyePosition().subtract(0, 0.14, 0);
    }

    public static boolean canHookEntity(Entity entity, LivingEntity owner) {
        return (entity instanceof LivingEntity || entity instanceof ItemEntity) && entity != owner && entity.isAlive() && !entity.isSpectator() && entity != owner.getVehicle();
    }

    public static ItemEntity tryFish(ServerLevel serverLevel, Vec3 pos, Entity owner) {
        LootParams.Builder lootBuilder = new LootParams.Builder(serverLevel).withParameter(LootContextParams.ORIGIN, pos).withParameter(LootContextParams.TOOL, new ItemStack(Items.FISHING_ROD));
        if (owner != null) lootBuilder.withOptionalParameter(LootContextParams.THIS_ENTITY, owner);

        List<ItemStack> loot = serverLevel.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING).getRandomItems(lootBuilder.create(LootContextParamSets.FISHING));
        if (loot.isEmpty()) return null;

        ItemEntity fishEntity = new ItemEntity(serverLevel, pos.x, pos.y, pos.z, loot.get(0));
        serverLevel.addFreshEntity(fishEntity);
        serverLevel.sendParticles(ParticleTypes.FISHING, pos.x, pos.y + 0.3, pos.z, 12, 0.2, 0.05, 0.2, 0);
        serverLevel.playSound(null, BlockPos.containing(pos), SoundEvents.FISHING_BOBBER_SPLASH, SoundSource.PLAYERS, 0.8F, 1);
        return fishEntity;
    }

    public void throwHook(Vec3 startPos, Vec3 direction) {
        release();
        setPos(startPos);
        setDeltaMovement(direction.scale(1.8));
        this.isFlying = true;
        this.ropeLength = 32;
    }

    public void release() {
        this.hookedEntity = null;
        this.stuckBlockPos = null;
        this.aimTargetPos = null;
        this.trackedEntity = null;
        this.isFlying = false;
        this.slapTicks = 0;
        this.entityData.set(LATCHED, false);
        this.entityData.set(TARGET, -1);
    }

    public void aimAt(Vec3 targetPos, Entity trackedEntity) {
        release();
        this.aimTargetPos = targetPos;
        this.trackedEntity = trackedEntity;
        this.ropeLength = getOwner() != null? (float) Math.min(getMouthOrigin(getOwner()).distanceTo(targetPos) + 0.5, 32): 32;
    }

    private void attachTo(Entity entity) {
        release();
        this.hookedEntity = entity;
        this.entityData.set(LATCHED, true);
        this.entityData.set(TARGET, entity.getId());
        setDeltaMovement(Vec3.ZERO);
        setPos(WiredUtil.getAttachPos(entity));
        LivingEntity owner = getOwner();
        this.ropeLength = owner != null ? Math.max((float) entity.position().distanceTo(owner.position()), 1) : 5;
        level().playSound(null, blockPosition(), SoundEvents.CHAIN_HIT, getSoundSource(), 0.7F, 1.15F);
    }

    public void startSlap(boolean leftHook) {
        LivingEntity owner = getOwner();
        if (owner == null) return;

        release();
        Vec3 lookVec = Vec3.directionFromRotation(Mth.clamp(owner.getXRot(), -70, 70), owner.getYRot());
        Vec3 rightVec = Vec3.directionFromRotation(0, owner.getYRot() + 90);
        Vec3 upVec = rightVec.cross(lookVec);
        Vec3 offset = position().subtract(getMouthOrigin(owner));
        double sideways = offset.dot(rightVec);
        double forward = offset.dot(lookVec);
        this.slapStartRadius = (float) Math.hypot(sideways, forward);
        this.slapStartY = (float) offset.dot(upVec);
        this.slapStartAngle = slapStartRadius > 0.5 ? (float) Math.toDegrees(Math.atan2(sideways, forward)) : leftHook ? -30 : 30;
        this.slapEndAngle = slapStartAngle > 0 ? -80 : 80;
        this.slapTicks = 8;
        if (this.ropeLength < 4) this.ropeLength = 5;
    }

    public void dragThroughPot(LivingEntity target, Vec3 portalEntryPos, Vec3 portalExitPos) {
        this.hookedEntity = target;
        this.entityData.set(LATCHED, true);
        this.entityData.set(TARGET, target.getId());
        setPos(WiredUtil.getAttachPos(target));
        this.lifeSpan = this.tickCount + 80;
        this.portalEntryPos = portalEntryPos;
        this.portalExitPos = portalExitPos;
        this.entityData.set(ANCHOR, BlockPos.containing(portalEntryPos));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() && lerpSteps > 0) {
            setPos(getX() + (lerpX - getX()) / lerpSteps, getY() + (lerpY - getY()) / lerpSteps, getZ() + (lerpZ - getZ()) / lerpSteps);
            lerpSteps--;
        }
        LivingEntity owner = getOwner();
        if (!hasPortalAnchor() && owner != null) {
            Vec3 lookDir = position().subtract(xo, yo, zo);
            if (lookDir.lengthSqr() <= 0.04) {
                lookDir = position().subtract(getMouthOrigin(owner));
            }
            if (lookDir.lengthSqr() > 0.0001) WiredUtil.faceAlong(this, lookDir);
        }
        if (level().isClientSide() || isRemoved()) return;

        if (owner == null) {
            discard();
            return;
        }

        if (portalExitPos != null) {
            if (hookedEntity == null || !hookedEntity.isAlive()) {
                discard();
                return;
            }
            Entity rootEntity = hookedEntity.getRootVehicle();
            setPos(WiredUtil.getAttachPos(rootEntity));
            Vec3 toPortal = portalEntryPos.subtract(rootEntity.position());
            if (toPortal.length() < 1.6) {
                rootEntity.teleportTo(portalExitPos.x, portalExitPos.y, portalExitPos.z);
                rootEntity.setDeltaMovement(Vec3.ZERO);
                StandPower.addExp(owner, .2F);
                rootEntity.hurtMarked = true;
                rootEntity.resetFallDistance();
                level().playSound(null, BlockPos.containing(portalExitPos), SoundEvents.FISHING_BOBBER_SPLASH, getSoundSource(), 0.9F, 1);
                discard();
                return;
            }
            rootEntity.setDeltaMovement(toPortal.normalize().scale(Mth.clamp(toPortal.length() * 0.5, 0.5, 2)));
            rootEntity.hurtMarked = true;
            rootEntity.resetFallDistance();
            return;
        }

        if (!WiredUtil.isWiredSummoned(owner) || owner.level() != level() || distanceTo(owner) > 64) {
            discard();
            return;
        }

        Vec3 mouthPos = getMouthOrigin(owner);
        if (this.ropeLength < 0.4F && position().distanceTo(mouthPos) < 1) {
            level().playSound(null, owner.blockPosition(), SoundEvents.CHAIN_PLACE, getSoundSource(), 0.5F, 1.3F);
            discard();
            return;
        }

        if (hookedEntity != null && (!hookedEntity.isAlive() || hookedEntity.level() != level())) {
            release();
        }

        if (slapTicks > 0) {
            slapTicks--;
            float progress = 1 - slapTicks / 8F;
            progress = progress * progress * (3 - 2 * progress);
            float angle = Mth.lerp(progress, slapStartAngle, slapEndAngle) * Mth.DEG_TO_RAD;
            Vec3 lookVec = Vec3.directionFromRotation(Mth.clamp(owner.getXRot(), -70, 70), owner.getYRot());
            Vec3 rightVec = Vec3.directionFromRotation(0, owner.getYRot() + 90);
            Vec3 upVec = rightVec.cross(lookVec);
            float radiusProgress = Math.min(progress * 2, 1);
            Vec3 prevPos = position();
            setPos(mouthPos);
            move(MoverType.SELF, lookVec.scale(Mth.cos(angle)).add(rightVec.scale(Mth.sin(angle))).scale(Mth.lerp(radiusProgress, slapStartRadius, Math.min(this.ropeLength, 7))).add(upVec.scale(Mth.lerp(radiusProgress, slapStartY, -0.3F))));

            Vec3 swingDir = rightVec.scale(Mth.cos(angle)).subtract(lookVec.scale(Mth.sin(angle)));
            if (slapEndAngle < slapStartAngle) swingDir = swingDir.reverse();
            DamageSource damageSource = owner instanceof Player player ? damageSources().playerAttack(player) : damageSources().mobAttack(owner);
            for (LivingEntity hitTarget : level().getEntitiesOfClass(LivingEntity.class, new AABB(prevPos, position()).inflate(0.6), e -> canHookEntity(e, owner) && FriendlyFireCheck.isAllowedToHurt(owner, e))) {
                if (hitTarget.hurt(damageSource, 4)) {
                    hitTarget.knockback(0.7, -swingDir.x, -swingDir.z);
                    StandPower.addExp(owner, .1F);
                    level().playSound(null, hitTarget.blockPosition(), SoundEvents.CHAIN_HIT, getSoundSource(), 0.9F, 0.9F);
                }
            }

            setDeltaMovement(swingDir.scale(0.6));
            if (slapTicks == 0) {
                level().playSound(null, blockPosition(), SoundEvents.CHAIN_FALL, getSoundSource(), 0.4F, 1.4F);
            }
            return;
        }

        if (aimTargetPos != null) {
            if (trackedEntity != null && (!trackedEntity.isAlive() || trackedEntity.level() != level())) trackedEntity = null;
            Vec3 fromPos = position();
            Vec3 dest = trackedEntity != null? WiredUtil.getAttachPos(trackedEntity): aimTargetPos;
            boolean arrives = dest.distanceTo(fromPos) <= 1;
            Vec3 toPos = arrives? dest: fromPos.add(dest.subtract(fromPos).normalize());
            BlockHitResult blockHit = level().clip(new ClipContext(fromPos, toPos.add(dest.subtract(fromPos).normalize().scale(0.1)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (blockHit.getType() == HitResult.Type.BLOCK) toPos = blockHit.getLocation();

            EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(level(), this, fromPos, toPos, getBoundingBox().expandTowards(toPos.subtract(fromPos)).inflate(0.5), e -> canHookEntity(e, owner));
            if (entityHit != null) {
                attachTo(entityHit.getEntity());
                return;
            }

            setPos(toPos);
            setDeltaMovement(Vec3.ZERO);
            if (blockHit.getType() == HitResult.Type.BLOCK) {
                release();
                this.stuckBlockPos = blockHit.getBlockPos();
                this.entityData.set(LATCHED, true);
                this.ropeLength = Math.max((float) position().distanceTo(mouthPos), 1);
                level().playSound(null, blockPosition(), SoundEvents.CHAIN_PLACE, getSoundSource(), 0.6F, 1.1F);
            } else if (arrives) release();
            return;
        }

        if (isFlying) {
            Vec3 fromPos = position();
            Vec3 nextMotion = getDeltaMovement().add(0, -0.05, 0);
            Vec3 toPos = fromPos.add(nextMotion);
            BlockHitResult blockHit = level().clip(new ClipContext(fromPos, toPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (blockHit.getType() == HitResult.Type.BLOCK) toPos = blockHit.getLocation();

            EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(level(), this, fromPos, toPos, getBoundingBox().expandTowards(nextMotion).inflate(0.5), e -> canHookEntity(e, owner));
            if (entityHit != null) {
                attachTo(entityHit.getEntity());
                return;
            }

            setPos(toPos);
            if (blockHit.getType() == HitResult.Type.BLOCK) {
                release();
                this.stuckBlockPos = blockHit.getBlockPos();
                this.entityData.set(LATCHED, true);
                setDeltaMovement(Vec3.ZERO);
                this.ropeLength = Math.max((float) position().distanceTo(mouthPos), 1);
                level().playSound(null, blockPosition(), SoundEvents.CHAIN_PLACE, getSoundSource(), 0.6F, 1.1F);
                return;
            }

            if (isInWater() || position().distanceTo(mouthPos) > 32) {
                this.isFlying = false;
                this.ropeLength = Math.min((float) position().distanceTo(mouthPos), 32);
                setDeltaMovement(nextMotion.scale(0.2));
                if (isInWater()) {
                    level().playSound(null, blockPosition(), SoundEvents.FISHING_BOBBER_SPLASH, getSoundSource(), 0.6F, 1.2F);
                }
                return;
            }
            setDeltaMovement(nextMotion.scale(0.99));
            return;
        }

        if (hookedEntity != null) {
            Entity rootEntity = hookedEntity.getRootVehicle();
            StandPower power = StandPower.get(owner);
            float hitbox = rootEntity.getBbWidth() * rootEntity.getBbWidth() * rootEntity.getBbHeight();
            if (power != null && !power.consumeStamina(1.5F + hitbox * 4, true)) {
                release();
                return;
            }
            if (power != null && hookedEntity instanceof LivingEntity) {
                power.addExp(.002F * hitbox);
            }

            setPos(WiredUtil.getAttachPos(rootEntity));
            Vec3 toOwner = owner.position().subtract(rootEntity.position());
            double distance = toOwner.length();
            if (this.ropeLength < 1 && distance < 2.3) {
                if (hookedEntity instanceof ItemEntity item) {
                    item.setPos(owner.getX(), owner.getY() + 0.3, owner.getZ());
                    item.setNoPickUpDelay();
                }
                level().playSound(null, owner.blockPosition(), SoundEvents.CHAIN_PLACE, getSoundSource(), 0.5F, 1.3F);
                discard();
                return;
            }
            if (distance > this.ropeLength) {
                Vec3 normalize = toOwner.normalize();
                double clamp = Mth.clamp((distance - this.ropeLength) * 0.3, 0.1, 1);
                double dot = rootEntity.getDeltaMovement().dot(normalize);
                if (dot < clamp)
                    rootEntity.setDeltaMovement(rootEntity.getDeltaMovement().add(normalize.scale(clamp - dot)));
                rootEntity.hurtMarked = true;
                rootEntity.resetFallDistance();
            }
            return;
        }

        if (stuckBlockPos != null) {
            if (!level().getBlockState(stuckBlockPos).isAir() && position().distanceTo(mouthPos) <= this.ropeLength + 0.5)
                return;
            release();
        }

        Vec3 motion = getDeltaMovement();
        motion = isInWater() ? motion.scale(0.8).add(0, 0.03, 0) : motion.add(0, -0.06, 0).scale(0.98);
        if (onGround()) motion = motion.multiply(0.6, 1, 0.6);
        move(MoverType.SELF, motion);

        Vec3 toHook = position().subtract(mouthPos);
        if (toHook.length() > this.ropeLength) {
            Vec3 dir = toHook.normalize();
            move(MoverType.SELF, mouthPos.add(dir.scale(this.ropeLength)).subtract(position()));
            if (motion.dot(dir) > 0) motion = motion.subtract(dir.scale(motion.dot(dir)));
        }
        setDeltaMovement(motion);

        if (isInWater() && this.random.nextInt(400) == 0 && level() instanceof ServerLevel serverLevel) {
            ItemEntity fish = tryFish(serverLevel, position(), owner);
            if (fish != null) attachTo(fish);
        }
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
        return this.lerpSteps > 0 ? this.lerpX : this.getX();
    }

    @Override
    public double lerpTargetY() {
        return this.lerpSteps > 0 ? this.lerpY : this.getY();
    }

    @Override
    public double lerpTargetZ() {
        return this.lerpSteps > 0 ? this.lerpZ : this.getZ();
    }

    @Override
    protected void checkHit() {
    }

    @Override
    protected void moveProjectile() {
    }

    @Override
    protected boolean hurtTarget(Entity target, LivingEntity owner) {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LATCHED, false);
        builder.define(ANCHOR, BlockPos.ZERO);
        builder.define(SLOT, 0);
        builder.define(TARGET, -1);
    }

    @Override
    public int ticksLifespan() {
        return lifeSpan;
    }

    @Override
    protected float getBaseDamage() {
        return 0;
    }

    @Override
    protected float getMaxHardnessBreakable() {
        return -1;
    }

    @Override
    public boolean standDamage() {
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

    public boolean isHooked() {
        return entityData.get(LATCHED);
    }

    public boolean hasHookedEntity() {
        return entityData.get(TARGET) >= 0;
    }

    public boolean hasPortalAnchor() {
        return !entityData.get(ANCHOR).equals(BlockPos.ZERO);
    }

    public BlockPos getAnchor() {
        return entityData.get(ANCHOR);
    }

    public int getSlot() {
        return entityData.get(SLOT);
    }

    public void setSlot(int slot) {
        entityData.set(SLOT, slot);
    }
}
