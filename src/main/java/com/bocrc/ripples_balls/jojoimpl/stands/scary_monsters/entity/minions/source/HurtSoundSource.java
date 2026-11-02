package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;

public class HurtSoundSource extends MinionSource {
    private final SoundEvent _sound;

    public HurtSoundSource(SoundEvent sound) {
        _sound = sound;
    }

    @Override
    public float hurt(ScaryMonstersMinion minion, DamageSource source, float amount) {
        minion.playSound(_sound, 2, 1);
        return amount;
    }
}
