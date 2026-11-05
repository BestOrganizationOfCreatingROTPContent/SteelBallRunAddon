package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;

public class ThornySource extends MinionSource {
    private final float _damage;

    public ThornySource(float damage) {
        _damage = damage;
    }

    @Override
    public float hurt(ScaryMonstersMinion minion, DamageSource source, float amount) {
        if (!source.is(DamageTypes.THORNS) && source.getDirectEntity() instanceof LivingEntity attacker) {
            attacker.hurt(minion.damageSources().thorns(minion), _damage);
        }
        return amount;
    }
}
