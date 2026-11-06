package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.phys.Vec3;

public class WitherSource extends MinionSource {
    @Override
    public float hurt(ScaryMonstersMinion minion, DamageSource source, float amount) {
        if (source.is(DamageTypes.WITHER) || source.is(DamageTypes.WITHER_SKULL) || source.is(DamageTypeTags.IS_EXPLOSION)) {
            return 0;
        }
        return amount;
    }

    @Override
    public void hitTarget(ScaryMonstersMinion minion, LivingEntity target) {
        target.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 1), minion);
    }

    @Override
    public void tick(ScaryMonstersMinion minion) {
        minion.removeEffect(MobEffects.WITHER);
        LivingEntity target = minion.getTarget();
        if (target == null || minion.tickCount % 40 != 0) return;
        if (minion.distanceToSqr(target) < 3 * 3 || !minion.hasLineOfSight(target)) return;

        double d0 = minion.getX();
        double d1 = minion.getEyeY() + 0.3;
        double d2 = minion.getZ();
        double d3 = target.getX() - d0;
        double d4 = target.getY() + target.getEyeHeight() * 0.5 - d1;
        double d5 = target.getZ() - d2;
        Vec3 vec3 = new Vec3(d3, d4, d5);
        WitherSkull witherskull = new WitherSkull(minion.level(), minion, vec3.normalize());
        witherskull.setOwner(minion);
        if (minion.getRandom().nextFloat() < 0.001F) {
            witherskull.setDangerous(true);
        }
        witherskull.setPosRaw(d0, d1, d2);
        minion.level().addFreshEntity(witherskull);
        minion.level().levelEvent(null, 1024, minion.blockPosition(), 0);
    }
}