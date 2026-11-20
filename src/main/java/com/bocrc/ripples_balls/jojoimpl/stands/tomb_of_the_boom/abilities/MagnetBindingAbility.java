package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.MagnetBindingEffect;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import net.minecraft.world.entity.LivingEntity;

public class MagnetBindingAbility extends StandEntityAbility {
    public MagnetBindingAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, MagnetBinding::new);
    }

    public static class MagnetBinding extends EntityActionInstance {
        public MagnetBinding(EntityActionType ability) { super(ability); }

        @Override
        public void actionPerformStart() {
            if (!level().isClientSide()) {
                StandEntity stand = performer instanceof StandEntity s? s: null;
                StandPower power = stand.getUserPower();

                ActionTarget target = LivingComponentAction.getAim(performer).getTarget();
                if (target.getEntity() instanceof LivingEntity targetEntity) {
                    MagnetBindingEffect effect = power.userStandEffects.getOrCreateEffect(AddonStandEffects.EFFECT_MAGNET_BINDING.get(), targetEntity);
                    effect.withStand(power);
                }
            }
        }
    }
}
