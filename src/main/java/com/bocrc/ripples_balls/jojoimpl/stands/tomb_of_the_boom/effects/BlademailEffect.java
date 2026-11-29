package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities.BlademailAbility;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public class BlademailEffect extends StandEffectInstance {
    public BlademailEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        needsTarget = true;
    }

    public BlademailEffect() { this(AddonStandEffects.EFFECT_BLADEMAIL.get()); }

    @Override
    protected void start() {

    }

    @Override
    protected void tick() {
        if (!level.isClientSide() && this.getTarget() != null) {
            level.getEntitiesOfClass(LivingEntity.class, this.getTarget().getBoundingBox().inflate(0.3)).forEach(e -> {
                if (e != this.getTarget()) {
                    if (e.hurt(level.damageSources().thorns(this.getTarget()), BlademailAbility.THORNS_CONTACT_DAMAGE.getAsFloat()))
                        if (userPower != null) userPower.addExp(0.03f);
                }
            });
        }
    }

    @Override
    protected void stop() {
        if (this.getTarget() != null) {

        }
    }
}
