package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.ChaseTargetEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.MagnifyParticlesEffect;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import net.minecraft.world.entity.LivingEntity;

public class ChaseEntityAbility extends StandEntityAbility {
    public ChaseEntityAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ChaseEntityAbility.ChaseEntity::new);
    }
    public static class ChaseEntity extends EntityActionInstance {
        public ChaseEntity(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            StandPower stand = StandPower.get(powerUser.getEntityLiving(level()));
            if (stand == null) return;
            ActionTarget target = LivingComponentAction.getAim(getPerformer()).getTarget();
            if (target.getEntity() instanceof LivingEntity targetEntity) {
                ChaseTargetEffect effect = stand.userStandEffects.getOrCreateEffect(AddonStandEffects.EFFECT_CHASE.get());
                effect.withStand(stand);
                effect.setTargetEntity(targetEntity);
            }
        }
    }
}
