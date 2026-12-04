package com.bocrc.ripples_balls.entity.projectile;

import com.bocrc.ripples_balls.init.AddonDamageType;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.TotBUtil;
import com.github.standobyte.jojo.customobjects.entity_projectile.ModdedProjectileEntity;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracker;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracking;
import com.github.standobyte.jojo.subsystems.itemtracking.KnownItemState;
import com.github.standobyte.jojo.util.functions.DamageUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class ExplosiveProjectile extends ModdedProjectileEntity implements ItemSupplier {
    private static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK = SynchedEntityData.defineId(ExplosiveProjectile.class, EntityDataSerializers.ITEM_STACK);

    private boolean beenInWater;
    protected int ticksLifespan = 90;

    public ExplosiveProjectile(EntityType<? extends ModdedProjectileEntity> type, Level level) {
        super(type, level);
    }

    public ExplosiveProjectile(LivingEntity shooter, Level level, ItemStack itemStack) {
        super(AddonEntityTypes.EXPLOSIVE.get(), shooter, level);
        beenInWater = false;

        this.setItem(itemStack);
        this.setNoGravity(false);
        this.noPhysics = false;
    }

    public ExplosiveProjectile(LivingEntity shooter, Level level, ItemStack itemStack, int ticksLifespan) {
        this(shooter, level, itemStack);

        this.ticksLifespan = ticksLifespan;
    }

    @Override
    public void tick() {
        super.tick();
        this.applyGravity();

        if (this.isInWaterRainOrBubble())
            this.beenInWater = true;
        if (this.getDeltaMovement().lengthSqr() < 0.005 || beenInWater) {
            tickCount++;
        }
        if (tickCount >= ticksLifespan() - 1) {
            this.tryExplode();
        }
        if (level().isClientSide() && this.random.nextInt(100) < 20) {
            level().addParticle(ParticleTypes.SMOKE, position().x, position().y + this.getBbHeight() * 2, position().z, 0.0, 0.0, 0.0);
        }
    }

    protected void tryExplode() {
        if (!this.beenInWater && !level().isClientSide()) {
            DamageSource damageSource = new DamageSource(DamageUtil.type(level(), AddonDamageType.EXPLOSION), this, getOwner(), this.position());
            Explosion explosion = level().explode(this, damageSource, new DamageCalculator(),
                    position(), 2.0f, false, Level.ExplosionInteraction.NONE);
            explosion.finalizeExplosion(true);
            discard();
        }
    }

    public static class DamageCalculator extends ExplosionDamageCalculator {
        @Override
        public float getKnockbackMultiplier(Entity entity) {
            return 0.1f;
        }

        @Override
        public float getEntityDamageAmount(Explosion explosion, Entity entity) {
            if (explosion.getDirectSourceEntity() instanceof Projectile projectile)
                TotBUtil.addMagnetism(entity, projectile);

            float force = explosion.radius();
            Vec3 center = explosion.center();
            AABB box = entity.getBoundingBox();
            Vec3 closest = new Vec3(Mth.clamp(center.x, box.minX, box.maxX), Mth.clamp(center.y, box.minY, box.maxY), Mth.clamp(center.z, box.minZ, box.maxZ));
            double damageFactor = closest.distanceTo(center) / force;
            double damage = (1 - damageFactor) * Explosion.getSeenPercent(center, entity);
            return (float)((damage * damage + damage) / 2.0 * 7.0 * force + 1);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult entityRayTraceResult) {
        if (entityRayTraceResult.getEntity() instanceof LivingEntity)
            this.tryExplode();
    }

    @Override
    protected void onHitBlock(BlockHitResult blockRayTraceResult) {
        Vec3 normal = Vec3.atLowerCornerOf(blockRayTraceResult.getDirection().getNormal());
        double dif = this.getDeltaMovement().dot(normal);
        if (dif < 0) {
            Vec3 pos = position();
            this.setPos(pos.add(normal.scale(blockRayTraceResult.getLocation().subtract(pos).dot(normal))));
            if (Math.abs(dif) * 0.6 < 0.05) {
                Vec3 slide = getDeltaMovement().subtract(normal.scale(dif)).scale(0.5f);
                this.setDeltaMovement(slide);
                return;
            }
            Vec3 deflection = this.getDeltaMovement().subtract(normal.scale(1.6 * dif));
            this.setDeltaMovement(deflection);
            if (!level().isClientSide()) {
                this.hasImpulse = true;
                this.setIsDeflected(deflection, this.position());

                this.onDeflection(null, false);
            }
        }
    }

    @Override
    public int ticksLifespan() {
        return ticksLifespan;
    }

    @Override
    protected float getBaseDamage() {
        return 0;
    }

    @Override
    protected float getMaxHardnessBreakable() {
        return 0;
    }

    @Override
    public boolean standDamage() {
        return false;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.02;
    }

    @Override
    protected double getInertia() {
        return 0.9;
    }

    @Override
    protected boolean constVelocity() {
        return false;
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    private ItemStack getDefaultItem() {
        return new ItemStack(AddonItems.EXPLOSIVE.get());
    }

    public void setItem(ItemStack stack) {
        this.getEntityData().set(DATA_ITEM_STACK, stack);
        Level level = level();
        if (!level.isClientSide()) {
            ItemStack item = getItem();
            ItemTracker tracker = ItemTracking.getItemTracker(item, level);
            if (tracker != null) {
                tracker.setAtEntity(item, this.getId(), level, KnownItemState.ENTITY_IS_ITEM, null);
            }
        }
    }

    @Override @NotNull
    public ItemStack getItem() {
        return this.getEntityData().get(DATA_ITEM_STACK);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ITEM_STACK, this.getDefaultItem());
    }
}
