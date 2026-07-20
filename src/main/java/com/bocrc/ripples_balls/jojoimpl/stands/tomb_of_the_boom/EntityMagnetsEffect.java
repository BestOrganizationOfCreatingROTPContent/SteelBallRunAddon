package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom;

import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import org.jetbrains.annotations.NotNull;

public class EntityMagnetsEffect extends StandEffectInstance {
    public EntityMagnetsEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        needsTarget = true;
    }

    @Override
    protected void start() {

    }

    @Override
    protected void tick() {

    }

    @Override
    protected void stop() {

    }
}
