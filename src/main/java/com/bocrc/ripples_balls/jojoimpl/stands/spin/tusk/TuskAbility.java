package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk;

import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;

import java.util.function.Function;

public class TuskAbility extends StandEntityAbility {
    public TuskAbility(AbilityType<?> abilityType, AbilityId abilityId, Function<EntityActionType, ? extends EntityActionInstance> createActionObj) {
        super(abilityType, abilityId, createActionObj);
    }

    public int requiredAct(){
        return -1;
    }

    public boolean notInAct4() {
        return false;
    }

    @Override
    public ActionAnimIdentifier getEntityAnim(EntityActionInstance action) {
        return null;
    }

    @Override
    public boolean isAbilityAvailable(Power<?> context) {
        if (notInAct4()) {
            return super.isAbilityAvailable(context) && ActDataStandEffect.currentAct(StandPower.get(context.getUser())) < 3;
        }
        if (requiredAct() == -1) return super.isAbilityAvailable(context);

        int currAct = ActDataStandEffect.currentAct(StandPower.get(context.getUser()));
        return super.isAbilityAvailable(context) && currAct == requiredAct();
    }
}
