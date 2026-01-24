package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;

public class DisarmingThrowAbility extends SpinActionAbility {
    public DisarmingThrowAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, DisarmingThrowAbility.DisarmingThrow::new);
    }
    public static class DisarmingThrow extends EntityActionInstance {
        public DisarmingThrow(EntityActionType ability) {
            super(ability);
        }
    }
}
