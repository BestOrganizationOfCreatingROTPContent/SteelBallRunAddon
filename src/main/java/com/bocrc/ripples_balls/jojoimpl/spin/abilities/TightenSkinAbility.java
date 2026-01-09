package com.bocrc.ripples_balls.jojoimpl.spin.abilities;

import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;

public class TightenSkinAbility extends EntityActionAbility {
    public TightenSkinAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, TightenSkinAbility.TightenSkin::new);
    }

    public static class TightenSkin extends EntityActionInstance {
        public TightenSkin(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {
            super.actionTick();

        }
    }
}
