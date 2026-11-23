package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.MagnetBindingEffect;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import net.minecraft.world.entity.LivingEntity;

import java.util.stream.Stream;

public class CancelMagnetBindingAbility extends StandEntityAbility {
    public CancelMagnetBindingAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, CancelMagnetBinding::new);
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
