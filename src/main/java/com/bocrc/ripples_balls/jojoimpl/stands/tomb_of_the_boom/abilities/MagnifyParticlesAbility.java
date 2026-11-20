package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.MagnifyParticlesEffect;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.subsystems.target.ActionTargetAim;
import net.minecraft.world.entity.LivingEntity;

import java.util.Optional;

public class MagnifyParticlesAbility extends StandEntityAbility {
    public MagnifyParticlesAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, MagnifyParticles::new);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if (context instanceof StandPower power) {
            Optional<MagnifyParticlesEffect> effect =
                    power.userStandEffects.getEffectOfType(AddonStandEffects.EFFECT_MAGNIFY_PARTICLES.get());
            if (effect.isPresent() && effect.get().isEntitiesLimitReached()) {
                return ConditionCheck.NEGATIVE;
            }
            LivingEntity aiming = power.getSummonedStandEntity() != null? power.getSummonedStandEntity(): power.getUser();

            ActionTargetAim target = LivingComponentAction.getAim(aiming);
            if (target != null && target.getTarget().getEntity() instanceof LivingEntity livingEntity &&
                    ActionTarget.TargetType.ENTITY.equals(target.getTarget().getType()) &&
                    !effect.map(e -> e.getTargets().contains(livingEntity)).orElse(false)) {
                return super.checkSpecificConditions(context);
            }
        }
        return ConditionCheck.NEGATIVE;
    }

    public static class MagnifyParticles extends EntityActionInstance {

        public MagnifyParticles(EntityActionType ability) { super(ability); }
        @Override
        public void actionPerformStart() {
            // I need to rewrite with spread (multiple) stand effects (or not?)
            // not sure if it doesn't need "if (!level.isClientSide())"
            // IT NEEDS IN ORDER TO CREATE ONLY ONE STAND EFFECT INSTANCE!
            //if (!level().isClientSide()) { // todo uncomment after effect rewrite
                StandEntity stand = performer instanceof StandEntity s ? s : null;
                StandPower power = stand.getUserPower();

                LivingEntity aiming = power.getSummonedStandEntity();

                ActionTarget target = LivingComponentAction.getAim(aiming).getTarget();
                if (target.getEntity() instanceof LivingEntity targetEntity) {
                    MagnifyParticlesEffect effect = power.userStandEffects.getOrCreateEffect(AddonStandEffects.EFFECT_MAGNIFY_PARTICLES.get());
                    effect.withStand(power);
                    effect.addTarget(targetEntity);
                }
            //}
        }
    }
}
