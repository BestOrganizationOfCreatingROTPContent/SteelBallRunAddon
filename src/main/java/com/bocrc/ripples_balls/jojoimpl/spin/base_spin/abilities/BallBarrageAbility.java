package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;

public class BallBarrageAbility extends SpinActionAbility{
    public BallBarrageAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, BallBarrageAbility.BallBarrage::new);
    }
    public static class BallBarrage extends EntityActionInstance {
        public BallBarrage(EntityActionType ability) {
            super(ability);
        }
    }
}
