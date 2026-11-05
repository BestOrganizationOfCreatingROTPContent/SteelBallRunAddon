package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class FreezingSource extends MinionSource {
    @Override
    public float hurt(ScaryMonstersMinion minion, DamageSource source, float amount) {
        if (source.is(DamageTypes.FREEZE)) return 0;
        return source.is(DamageTypeTags.IS_FIRE) ? amount * 2 : amount;
    }

    @Override
    public void hitTarget(ScaryMonstersMinion minion, LivingEntity target) {
        if (target.canFreeze()) {
            target.setTicksFrozen(Math.min(target.getTicksFrozen() + 100, target.getTicksRequiredToFreeze() + 100));
        }
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), minion);
    }
}
