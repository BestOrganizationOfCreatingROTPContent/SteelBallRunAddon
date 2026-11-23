package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;

public class BlademailAbility extends StandEntityAbility {
    public BlademailAbility(AbilityType<?> abilityType, AbilityId abilityId) { super(abilityType, abilityId); }

    public static class BladeMail extends EntityActionInstance {
        public BladeMail(EntityActionType ability) { super(ability); }
    }
}
