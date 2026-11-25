package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.MagnifyParticlesEffect;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.subsystems.target.ActionTargetAim;
import net.minecraft.world.entity.LivingEntity;

public class CancelMagnifyParticlesAbility extends StandEntityAbility {
    public CancelMagnifyParticlesAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, CancelMagnifyParticles::new);
    }

    @Override
    public boolean isAbilityAvailable(Power<?> context) {
        if (super.isAbilityAvailable(context)) {
            StandPower power = PowerClass.STAND.cast(context);
            return power != null && power.userStandEffects.getEffectOfType(AddonStandEffects.EFFECT_MAGNIFY_PARTICLES.get()).isPresent();
        }
        return false;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if (context instanceof StandPower power) {
            if (power.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_MAGNIFY_PARTICLES.get()).count() >= MagnifyParticlesEffect.ENTITIES_LIMIT) {
                return ConditionCheck.NEGATIVE;
            }
            LivingEntity aiming = power.getSummonedStandEntity() != null ? power.getSummonedStandEntity() : power.getUser();

            ActionTargetAim target = LivingComponentAction.getAim(aiming);
            if (target != null && target.getTarget().getEntity() instanceof LivingEntity livingEntity &&
                    ActionTarget.TargetType.ENTITY.equals(target.getTarget().getType()) &&
                    power.userStandEffects.getEffectTargeting(AddonStandEffects.EFFECT_MAGNIFY_PARTICLES.get(), livingEntity).isPresent()) {
                return super.checkSpecificConditions(context);
            }
        }
        return ConditionCheck.NEGATIVE;
    }

    public static class CancelMagnifyParticles extends EntityActionInstance {
        public CancelMagnifyParticles(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            if (level().isClientSide()) return;
            StandPower power = StandPower.get(getPowerUser());

            if (power != null) {
                LivingEntity aiming = power.getSummonedStandEntity() != null ? power.getSummonedStandEntity() : power.getUser();
                ActionTarget target = LivingComponentAction.getAim(aiming).getTarget();
                if (target.getEntity() instanceof LivingEntity targetEntity) {
                    power.userStandEffects.getEffectTargeting(AddonStandEffects.EFFECT_MAGNIFY_PARTICLES.get(), targetEntity)
                            .ifPresent(MagnifyParticlesEffect::remove);
                }
            }
        }
    }
}
