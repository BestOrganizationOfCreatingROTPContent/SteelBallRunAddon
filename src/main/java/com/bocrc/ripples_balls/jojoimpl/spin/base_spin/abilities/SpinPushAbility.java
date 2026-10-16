package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class SpinPushAbility extends SpinActionAbility {
    public SpinPushAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, SpinPushAbility.SpinPush::new);
        setDefaultPhaseLength(ActionPhase.WINDUP, 4);
        setDefaultPhaseLength(ActionPhase.PERFORM, 2);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 20);
    }

    public static class SpinPush extends EntityActionInstance {
        public SpinPush(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            ActionTarget aimTarget = LivingComponentAction.getAim(performer).getTarget();
            if (aimTarget.getType() == ActionTarget.TargetType.ENTITY){
                Entity target = aimTarget.getEntity();
                if (target instanceof LivingEntity livingTarget){
                    livingTarget.knockback(2.0D, performer.getX() - livingTarget.getX(), performer.getZ() - livingTarget.getZ());
                    ((SpinActionAbility) this.ability).gainSpinMastery(performer, 1f);
                }
            }
        }
    }
}
