package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;

public class MagnetBindingAbility extends StandEntityAbility {
    public MagnetBindingAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, MagnetBinding::new);
    }

    public static class MagnetBinding extends EntityActionInstance {
        public MagnetBinding(EntityActionType ability) { super(ability); }
    }
}
