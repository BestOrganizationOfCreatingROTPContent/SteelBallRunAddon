package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom;

import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;

public class CancelEntityMagnetsAbility extends StandEntityAbility {
    public CancelEntityMagnetsAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, CancelEntityMagnets::new);
    }

    public static class CancelEntityMagnets extends EntityActionInstance {
        public CancelEntityMagnets(EntityActionType type) { super(type); }
    }
}
