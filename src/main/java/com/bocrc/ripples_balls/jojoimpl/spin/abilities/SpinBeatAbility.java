package com.bocrc.ripples_balls.jojoimpl.spin.abilities;

import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;

public class SpinBeatAbility extends EntityActionAbility {
    public SpinBeatAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, SpinOverdriveBeat::new);
        setDefaultPhaseLength(ActionPhase.WINDUP, 5);
        setDefaultPhaseLength(ActionPhase.PERFORM, 3);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 2);
    }

    public static class SpinOverdriveBeat extends EntityActionInstance {
        public SpinOverdriveBeat(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
        }
    }
}
