package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.EntityMagnetsEffect;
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

public class EntityMagnetsAbility extends StandEntityAbility {
    public EntityMagnetsAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, EntityMagnets::new);
    }

    public static class EntityMagnets extends EntityActionInstance {
        public EntityMagnets(EntityActionType type) {
            super(type);
        }

        @Override
        public void actionPerformStart() {
            if (!level().isClientSide()) {
                StandEntity stand = performer instanceof StandEntity s ? s : null;
                StandPower power = stand.getUserPower();

                ActionTarget target = LivingComponentAction.getAim(performer).getTarget();
                if (target.getEntity() instanceof LivingEntity targetEntity) {
                    EntityMagnetsEffect effect = power.userStandEffects.getOrCreateEffect(AddonStandEffects.EFFECT_ENTITY_MAGNETS.get(), targetEntity);
                    effect.withStand(power);
                }
            }
        }
    }
}
