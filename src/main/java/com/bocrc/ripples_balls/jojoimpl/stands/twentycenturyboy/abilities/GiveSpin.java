package com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.abilities;

import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.SpinPowerType;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;

import javax.annotation.Nullable;

public class GiveSpin extends StandEntityAbility {

    public GiveSpin(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, GiveSpin.GiveSpinAction::new);
    }

    public static class GiveSpinAction extends EntityActionInstance {

        public GiveSpinAction(EntityActionType ability) {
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
