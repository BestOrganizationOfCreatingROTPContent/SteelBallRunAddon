package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.MagnetBindingEffect;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.subsystems.target.ActionTargetAim;
import net.minecraft.world.entity.LivingEntity;

import java.util.stream.Stream;

public class CancelMagnetBindingAbility extends StandEntityAbility {
    public CancelMagnetBindingAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, CancelMagnetBinding::new);
    }

    @Override
    public boolean isAbilityAvailable(Power<?> context) {
        if (super.isAbilityAvailable(context)) {
            StandPower power = PowerClass.STAND.cast(context);
            return power != null && power.userStandEffects.getEffectOfType(AddonStandEffects.EFFECT_MAGNET_BINDING.get()).isPresent();
        }
        return false;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if (context instanceof StandPower power) {
            LivingEntity aiming = power.getSummonedStandEntity() != null ? power.getSummonedStandEntity() : power.getUser();

            ActionTargetAim target = LivingComponentAction.getAim(aiming);
            if (target != null && target.getTarget().getEntity() instanceof LivingEntity livingEntity &&
                    ActionTarget.TargetType.ENTITY.equals(target.getTarget().getType())) {
                boolean targetIsAffected = power.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_MAGNET_BINDING.get())
                        .anyMatch(e -> e.target == livingEntity || e.chainedWith == livingEntity);
                return !targetIsAffected? ConditionCheck.NEGATIVE: super.checkSpecificConditions(context);
            }
        }
        return ConditionCheck.NEGATIVE;
    }

    public static class CancelMagnetBinding extends EntityActionInstance {
        public CancelMagnetBinding(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            if (level().isClientSide()) return;
            StandEntity stand = performer instanceof StandEntity s ? s : null;
            StandPower power = stand.getUserPower();

            ActionTarget target = LivingComponentAction.getAim(performer).getTarget();
            if (target.getEntity() instanceof LivingEntity targetEntity) {
                Stream<MagnetBindingEffect> effects = power.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_MAGNET_BINDING.get());
                effects.filter(e -> e.target == targetEntity || e.chainedWith == targetEntity).forEach(StandEffectInstance::remove);
            }
        }
    }
}
