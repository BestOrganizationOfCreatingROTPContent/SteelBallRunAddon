package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity;

import com.bocrc.ripples_balls.init.AddonDamageType;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.HemispatialNeglectEffect;
import com.github.standobyte.jojo.util.functions.DamageUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class WreckingBallSatellite extends ThrowableItemProjectile {
    public WreckingBallSatellite(EntityType<? extends WreckingBallSatellite> type, Level level) {
        super(type, level);
    }

    public WreckingBallSatellite(LivingEntity owner, Level level) {
        super(AddonEntityTypes.WRECKING_BALL_SATELLITE.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.IRON_NUGGET;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.01;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && tickCount > 30) discard();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (level().isClientSide()) return;
        result.getEntity().hurt(new DamageSource(DamageUtil.type(level(), AddonDamageType.SPIN), this, getOwner()), 2);
        if (result.getEntity() instanceof LivingEntity hit) {
            HemispatialNeglectEffect.apply(hit);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide()) {
            discard();
        }
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
