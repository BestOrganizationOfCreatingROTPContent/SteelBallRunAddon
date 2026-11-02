package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public class BurningSource extends MinionSource {
    @Override
    public float hurt(ScaryMonstersMinion minion, DamageSource source, float amount) {
        return source.is(DamageTypeTags.IS_FIRE) ? 0 : amount;
    }

    @Override
    public void hitTarget(ScaryMonstersMinion minion, LivingEntity target) {
        target.igniteForSeconds(4);
    }

    @Override
    public void tick(ScaryMonstersMinion minion) {
        minion.clearFire();
    }
}
