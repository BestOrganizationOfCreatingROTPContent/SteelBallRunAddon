package com.bocrc.ripples_balls.jojoimpl.spin.abilities;

import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;

public class ChargeSpinAbility extends EntityActionAbility {
    public ChargeSpinAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ChargeSpin::new);
    }

    public static class ChargeSpin extends EntityActionInstance {
        public ChargeSpin(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
        }
    }
}
