package com.bocrc.ripples_balls.jojoimpl.stands.wired.ability;

import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.AbilityUsageContext;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;

public class WiredAbility extends Ability {
    public int slot;
    public boolean isSubAbility;

    public WiredAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
    }

    @Override
    public ConditionCheck checkConditions(AbilityUsageContext context) {
        if(!(context.power instanceof StandPower stand) || !stand.isSummoned()){
            return ConditionCheck.NEGATIVE;
        }
        return super.checkConditions(context);
    }
}
