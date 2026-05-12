package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk;

import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;

public class BNRWKPlaceBombAbility extends StandEntityAbility {

    public BNRWKPlaceBombAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, BokuNoRhythmWoKiitekurePlaceBomb::new);
    }

    public static class BokuNoRhythmWoKiitekurePlaceBomb extends EntityActionInstance {

        public BokuNoRhythmWoKiitekurePlaceBomb(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            BNRWKBombEntity bombEntity = new BNRWKBombEntity(level(), 20, getPowerUser());
            bombEntity.moveTo(getPowerUser().position());
            level().addFreshEntity(bombEntity);
        }
    }
}
