package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffect;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectsTarget;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import net.minecraft.world.entity.LivingEntity;

public class CancelEntityMagnetsAbility extends StandEntityAbility {
    public CancelEntityMagnetsAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, CancelEntityMagnets::new);
    }

    public static class CancelEntityMagnets extends EntityActionInstance {
        public CancelEntityMagnets(EntityActionType type) { super(type); }

        @Override
        public void actionPerformStart() {
            if (!performer.level().isClientSide()) {
                ActionTarget target = LivingComponentAction.getAim(performer).getTarget();
                if (target.getEntity() instanceof LivingEntity targetEntity) {
                    StandEffectsTarget.getEffectsReadOnly(targetEntity)
                            .filter(e -> e.effectType == AddonStandEffects.EFFECT_ENTITY_MAGNETS.get())
                            // todo fix ts being not removing markers on use
                            .forEach(EntityCustomEffect::remove);
                }
            }
        }
    }
}
