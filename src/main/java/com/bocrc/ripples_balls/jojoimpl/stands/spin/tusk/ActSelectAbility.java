package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;

public class ActSelectAbility extends TuskAbility {
    private final int act;
    public ActSelectAbility(AbilityType<?> abilityType, AbilityId abilityId, int act) {
        super(abilityType, abilityId);
        this.act = act;
    }

    @Override
    public int requiredAct() {
        return -1;
    }
    public int getAct() {
        return act;
    }
    @Override
    public EntityActionInstance createActionObj() {
        return new ActSelectAbility.SelectAct(this, act);
    }

    public static class SelectAct extends EntityActionInstance {
        private final int act;
        public SelectAct(EntityActionType ability, int act) {
            super(ability);
            this.act = act;
        }

        @Override
        public void actionPerformStart() {
            StandPower standPower = StandPower.get(getPowerUser());
            if (standPower != null && standPower.getPowerType() instanceof ActedStandType){
                standPower.userStandEffects.getOrCreateEffect(AddonStandEffects.ACT_DATA.get()).setCurrentAct(act);
            }
        }
    }
}
