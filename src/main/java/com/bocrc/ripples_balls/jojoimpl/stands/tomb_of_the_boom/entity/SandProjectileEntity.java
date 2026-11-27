package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.entity;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.EntityMagnetsEffect;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.sidecontent.item.tommygun.BulletEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

public class SandProjectileEntity extends BulletEntity {
    public SandProjectileEntity(LivingEntity shooter, Level level) {
        super(AddonEntityTypes.SAND_PROJECTILE.get(), level);
        setOwner(shooter);
        setLivingOwner(shooter);
        setShootingPosOf(shooter);
        setNoGravity(true);
    }

    public SandProjectileEntity(EntityType<? extends SandProjectileEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        applyGravity();
    }

    @Override
    protected void onHitEntity(EntityHitResult entityRayTraceResult) {
        if (entityRayTraceResult.getEntity() instanceof LivingEntity livingEntity && livingEntity.isAlive()) {
            if (livingEntityOwner != null) {
                StandPower power = StandPower.get(livingEntityOwner);
                if (power == null) return;
                EntityMagnetsEffect effect = new EntityMagnetsEffect(AddonStandEffects.EFFECT_ENTITY_MAGNETS.get());
                effect.withTarget(livingEntity);
                effect.withStand(power);
            }
        }
        super.onHitEntity(entityRayTraceResult);
    }

    @Override
    protected float knockbackMultiplier() {
        return 0.1f;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.05;
    }
}
