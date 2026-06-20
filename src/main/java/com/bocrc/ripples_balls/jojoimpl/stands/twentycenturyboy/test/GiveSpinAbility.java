package com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.test;

import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import org.jetbrains.annotations.Nullable;

public class GiveSpinAbility extends StandEntityAbility {

    public GiveSpinAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, GiveSpinAbility.GiveSpin::new);
    }

    public static class GiveSpin extends EntityActionInstance {
        public GiveSpin(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void onActionSet(@Nullable EntityActionInstance prevAction) {
            PlayerPower power = PowerClass.PLAYER_POWER.get(powerUser.getEntityLiving(level()));
            if (power != null) {
                power.setPowerType(AddonPlayerPowers.SPIN.get());
            }
        }
    }
}
