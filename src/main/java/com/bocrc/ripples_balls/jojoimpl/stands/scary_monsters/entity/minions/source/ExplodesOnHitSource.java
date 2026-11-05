package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;

public class ExplodesOnHitSource extends MinionSource {
    protected final float _power;

    public ExplodesOnHitSource(float power) {
        _power = power;
    }

    @Override
    public float hurt(ScaryMonstersMinion minion, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            minion.discard();
        } else {
            bang(minion);
        }
        return 0;
    }

    protected void bang(ScaryMonstersMinion minion) {
        minion.explode(_power);
    }
}
