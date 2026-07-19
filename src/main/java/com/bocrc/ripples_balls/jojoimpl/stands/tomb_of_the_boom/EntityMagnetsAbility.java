package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom;

import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;

public class EntityMagnetsAbility extends StandEntityAbility {
    public EntityMagnetsAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, EntityMagnets::new);
    }

    public static class EntityMagnets extends EntityActionInstance {
        public EntityMagnets(EntityActionType type) { super(type); }
    }
}
