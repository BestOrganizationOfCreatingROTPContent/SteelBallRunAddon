package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;

public class TuskAbility extends StandEntityAbility {
    public TuskAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
    }

    public int requiredAct(){
        return 0;
    }

    @Override
    public boolean isAbilityAvailable(Power<?> context) {
        StandPower power = StandPower.get(context.getUser());
        int currAct = power.userStandEffects.getOrCreateEffect(AddonStandEffects.ACT_DATA.get()).getCurrentAct();
        return super.isAbilityAvailable(context) && (currAct == requiredAct() || requiredAct() == -1);
    }
}
