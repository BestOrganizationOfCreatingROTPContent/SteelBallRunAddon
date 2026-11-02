package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public class HitEffectSource extends MinionSource {
    private final Holder<MobEffect> _effect;
    private final int _duration;
    private final int _amplifier;

    public HitEffectSource(Holder<MobEffect> effect, int duration, int amplifier) {
        _effect = effect;
        _duration = duration;
        _amplifier = amplifier;
    }

    @Override
    public void hitTarget(ScaryMonstersMinion minion, LivingEntity target) {
        target.addEffect(new MobEffectInstance(_effect, _duration, _amplifier), minion);
    }
}
