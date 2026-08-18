package com.bocrc.ripples_balls.jojoimpl.stands.wired.entity;

import com.github.standobyte.jojo.util.functions.JojoModUtil;
import org.jetbrains.annotations.Nullable;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredPortalTargeting;
import com.github.standobyte.jojo.customobjects.entity_projectile.ModdedProjectileEntity;
import com.github.standobyte.jojo.subsystems.target.ActionTarget.TargetType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class WiredHookEntity extends ModdedProjectileEntity {
    private static final EntityDataAccessor<Boolean> LATCHED = SynchedEntityData.defineId(WiredHookEntity.class, EntityDataSerializers.BOOLEAN);
    // BlockPos.ZERO = no portal, nobody's gonna fish through 0 0 0
    private static final EntityDataAccessor<BlockPos> ANCHOR = SynchedEntityData.defineId(WiredHookEntity.class, EntityDataSerializers.BLOCK_POS);

    public int maxAge = 40;
    public int avoidId = -1;
    @Nullable
    public LivingEntity target;
    @Nullable
    public BlockPos openedChest;
    private BlockPos stuckPos;
    private Vec3 near;
    private Vec3 far;
    private boolean send;

    public WiredHookEntity(EntityType<? extends WiredHookEntity> type, Level level) {
        super(type, level);
        noCulling = true;
    }

    public WiredHookEntity(LivingEntity owner, Level level) {
        this(AddonEntityTypes.WIRED_HOOK.get(), level);
        setOwner(owner);
    }

    public void fire(Vec3 from, Vec3 dir, float speed) {
        setPos(from);
        shoot(dir.x, dir.y, dir.z, speed, 0);
        maxAge = 14;
    }

    public void ambush(LivingEntity victim, Vec3 near, Vec3 far) {
        setPos(far);
        Vec3 aim = victim.position().add(0, victim.getBbHeight() * 0.5, 0).subtract(far);
        if (aim.length() < 0.01) aim = new Vec3(0, 1, 0);
        shoot(aim.x, aim.y, aim.z, 1.6F, 0);
        maxAge = 20;
        portal(near, far, false);
    }

    public void sendAway(LivingEntity victim, Vec3 near, Vec3 far) {
        latch(victim);
        portal(near, far, true);
    }

    private void portal(Vec3 near, Vec3 far, boolean send) {
        this.near = near;
        this.far = far;
        this.send = send;
        entityData.set(ANCHOR, BlockPos.containing(send ? near : far));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || isRemoved()) return;

        LivingEntity owner = getOwner();
        if (owner == null) {
            discard();
            return;
        }

        if (far != null) relayProjectiles(owner);
        if (target != null) reel(owner);
        else if (stuckPos != null && level().getBlockState(stuckPos).isAir()) discard();
    }

    @Override
    protected void moveProjectile() {
        if (!isLatched()) super.moveProjectile();
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return !isLatched() && entity instanceof LivingEntity && entity.getId() != avoidId && super.canHitEntity(entity);
    }

    @Override
    protected void breakProjectile(TargetType type, HitResult hit) {
        if (level().isClientSide()) return;

        if (hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity living) {
            latch(living);
            level().playSound(null, blockPosition(), SoundEvents.CHAIN_HIT, getSoundSource(), 0.7F, 1.15F);
        }
        else if (hit instanceof BlockHitResult blockHit) {
            Vec3 pos = blockHit.getLocation();
            setPos(pos);
            stuckPos = blockHit.getBlockPos().immutable();
            entityData.set(LATCHED, true);
            setDeltaMovement(Vec3.ZERO);
            maxAge = tickCount + 12;
            level().playSound(null, blockPosition(), SoundEvents.CHAIN_PLACE, getSoundSource(), 0.45F, 1.1F);
        }
        else {
            super.breakProjectile(type, hit);
        }
    }

    private void latch(LivingEntity victim) {
        target = victim;
        entityData.set(LATCHED, true);
        setDeltaMovement(Vec3.ZERO);
        setPos(attachPoint(victim));
        maxAge = tickCount + 80;
    }

    private void reel(LivingEntity owner) {
        if (!target.isAlive()) {
            discard();
            return;
        }

        Entity dragged = target.getRootVehicle();
        setPos(attachPoint(dragged));

        if (far != null) {
            Vec3 toIn = (send ? near : far).subtract(dragged.position());
            if (toIn.length() < 1.6) {
                Vec3 out = send ? far : near;
                dragged.teleportTo(out.x, out.y, out.z);
                pull(dragged, Vec3.ZERO);
                damage(2);
                level().playSound(null, BlockPos.containing(out), SoundEvents.FISHING_BOBBER_SPLASH, getSoundSource(), 0.9F, 1.0F);
                discard();
                return;
            }
            pull(dragged, toIn.normalize().scale(Mth.clamp(toIn.length() * 0.5, 0.5, 2)));
            return;
        }

        Vec3 toOwner = owner.position().add(0, owner.getBbHeight() * 0.5, 0).subtract(dragged.position());
        double dist = toOwner.length();
        if (dist < 2.3) {
            damage(2);
            level().playSound(null, owner.blockPosition(), SoundEvents.CHAIN_BREAK, getSoundSource(), 0.5F, 1.0F);
            discard();
            return;
        }

        pull(dragged, toOwner.normalize().scale(Mth.clamp(dist * 0.2, 0.6, 2)).add(0, 0.1, 0));
        if (tickCount % 10 == 0) damage(1);
    }

    private void damage(float amount) {
        hurtTarget(target, getDamageSource(getOwner()), amount);
    }

    private static void pull(Entity entity, Vec3 velocity) {
        entity.setDeltaMovement(velocity);
        entity.hurtMarked = true;
        entity.resetFallDistance();
    }

    private void relayProjectiles(LivingEntity owner) {
        ServerLevel level = (ServerLevel) level();
        double radius = 1.25;
        for (Projectile projectile : level.getEntitiesOfClass(Projectile.class, new AABB(far, far).inflate(radius))) {
            if (!projectile.isAlive() || projectile.getOwner() == owner) continue;

            double distSqr = projectile.position().distanceToSqr(far);
            double prevDistSqr = new Vec3(projectile.xo, projectile.yo, projectile.zo).distanceToSqr(far);
            if (distSqr < radius * radius && distSqr < prevDistSqr) relay(level, owner, projectile);
        }

        if (tickCount % 6 == 0) level.sendParticles(ParticleTypes.BUBBLE_POP, far.x, far.y, far.z, 3, 0.12, 0.12, 0.12, 0);
    }

    private void relay(ServerLevel level, LivingEntity owner, Projectile projectile) {
        Vec3 dir = owner.position().add(0, owner.getBbHeight() * 0.5, 0).subtract(near);
        if (dir.length() < 0.01) dir = new Vec3(0, -1, 0);
        dir = dir.normalize();
        double speed = projectile.getDeltaMovement().length();
        if (speed < 0.15) speed = 0.8;

        Vec3 pos = near.add(dir.scale(0.35));
        projectile.teleportTo(pos.x, pos.y, pos.z);
        projectile.setDeltaMovement(dir.scale(speed));
        projectile.hurtMarked = true;
        level.sendParticles(ParticleTypes.SPLASH, pos.x, pos.y, pos.z, 6, 0.15, 0.15, 0.15, 0);
        level.playSound(null, BlockPos.containing(pos), SoundEvents.FISHING_BOBBER_SPLASH, getSoundSource(), 0.8F, 1.3F);
        level.playSound(null, BlockPos.containing(far), SoundEvents.FISHING_BOBBER_RETRIEVE, getSoundSource(), 0.6F, 0.9F);
    }

    private static Vec3 attachPoint(Entity entity) {
        return entity.position().add(0, entity.getBbHeight() * 0.55, 0);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (openedChest != null && !level().isClientSide()) {
            WiredPortalTargeting.animateChest(level(), openedChest, false);
            openedChest = null;
        }
        super.remove(reason);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LATCHED, false);
        builder.define(ANCHOR, BlockPos.ZERO);
    }

    @Override public int ticksLifespan() { return maxAge; }
    @Override protected float getBaseDamage() { return 3; }
    @Override protected float getMaxHardnessBreakable() { return -1; }
    @Override public boolean standDamage() { return false; }
    @Override public boolean isPickable() { return false; }
    @Override public boolean shouldRenderAtSqrDistance(double distance) { return true; }

    public boolean isLatched() { return entityData.get(LATCHED); }
    public boolean isPortal() { return !entityData.get(ANCHOR).equals(BlockPos.ZERO); }
    public BlockPos getAnchor() { return entityData.get(ANCHOR); }
}
