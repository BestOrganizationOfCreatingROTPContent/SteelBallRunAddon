package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.MagnifyParticlesEffect;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import net.minecraft.world.entity.LivingEntity;

public class CancelMagnifyParticlesAbility extends StandEntityAbility {
    public CancelMagnifyParticlesAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, CancelMagnifyParticles::new);
    }

    @Override
    public boolean isAbilityAvailable(Power<?> context) {
        if (super.isAbilityAvailable(context)) {
            StandPower power = PowerClass.STAND.cast(context);
            if (power != null && power.userStandEffects.getEffectOfType(AddonStandEffects.EFFECT_MAGNIFY_PARTICLES.get()).isPresent()) {
                return true;
            }
        }
        return false;
    }

    public static class CancelMagnifyParticles extends EntityActionInstance {
        public CancelMagnifyParticles(EntityActionType ability) { super(ability); }

        @Override
        public void actionPerformStart() {
            if (level().isClientSide()) return;
            StandPower power = StandPower.get(getPowerUser());

            if (power != null) {
                LivingEntity aiming = power.getSummonedStandEntity() != null? power.getSummonedStandEntity(): power.getUser();
                ActionTarget target = LivingComponentAction.getAim(aiming).getTarget();
                if (target.getEntity() instanceof LivingEntity targetEntity) {
                    power.userStandEffects.getEffectTargeting(AddonStandEffects.EFFECT_MAGNIFY_PARTICLES.get(), targetEntity)
                            .ifPresent(MagnifyParticlesEffect::remove);
                }
            }
        }
    }
}
