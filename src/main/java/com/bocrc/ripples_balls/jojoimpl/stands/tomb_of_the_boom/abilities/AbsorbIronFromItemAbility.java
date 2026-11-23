package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;

public class AbsorbIronFromItemAbility extends StandEntityAbility {
    public AbsorbIronFromItemAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, AbsorbIronFromItemAbility.AbsorbIronFromItem::new);
        usageGroup = AbilityUsageGroup.INVENTORY;
    }

    public static class AbsorbIronFromItem extends EntityActionInstance {
        public AbsorbIronFromItem(EntityActionType ability) {
            super(ability);
        }
    }

}
