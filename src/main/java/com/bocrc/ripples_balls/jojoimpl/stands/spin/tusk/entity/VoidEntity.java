package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.customobjects.entity_projectile.DamagingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

// Damaging wormhole
public class VoidEntity extends DamagingEntity {
    private static double SPEED = 0.3;
    private @Nullable LivingEntity target;

    public VoidEntity(@Nullable LivingEntity owner, Level level, Vec3 spawnedAt) {
        super(AddonEntityTypes.VOID.get(), owner, level);
        moveTo(spawnedAt);
        this.target = level.getNearestEntity(LivingEntity.class, TargetingConditions.forCombat().range(16).selector(this::canHitEntity),
                null, spawnedAt.x, spawnedAt.y, spawnedAt.z, new AABB(spawnedAt, spawnedAt).inflate(16));
        standSkin = new StandSkinPath(AddonStands.TUSK.getId(), Optional.empty());
    }

    public VoidEntity(EntityType<VoidEntity> entityType, Level level) {
        super(entityType, level);
        this.target = null;
        standSkin = new StandSkinPath(AddonStands.TUSK.getId(), Optional.empty());
    }

    @Override
    public void tick() {
        super.tick();

        this.huntTarget();
        this.walk();

        if (ticksLifespan() < tickCount) {
            this.remove(RemovalReason.DISCARDED);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide() && reason.shouldDestroy()) {
            level().playSound(null, getX(), getY(), getZ(), AddonSoundEvents.TUSK_WORMHOLE_CLOSE.get(), getSoundSource(), 1, 1);
        }
        super.remove(reason);
    }

    protected void huntTarget() {
        if (target != null && level().getEntity(target.getId()) != null) {
            Vec3 deltaMovement = getDeltaMovement()
                    .add(target.position().subtract(this.position()))
                    .normalize()
                    .scale(SPEED)
                    .scale(speedFactor);

            this.setDeltaMovement(deltaMovement);
        } else this.setDeltaMovement(Vec3.ZERO);
    }
    // haha, funny naming for carnivorous black hole
    protected void walk() {
        Vec3 walksTo = position().add(getDeltaMovement());
        setPos(walksTo);
    }

    @Override
    protected void checkHit() {
        for (LivingEntity colliding : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox(), this::canHitEntity)) {
            HitResult hitResult = new EntityHitResult(colliding);
            onHit(hitResult);
        }
    }

    @Override
    public int ticksLifespan() {
        return 140;
    }

    @Override
    protected float getBaseDamage() {
        return 4;
    }

    @Override
    protected float getMaxHardnessBreakable() {
        return 0;
    }

    @Override
    public boolean standDamage() {
        return true;
    }
}
