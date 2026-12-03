package com.bocrc.ripples_balls.jojoimpl.stands.catchtr;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;

public class CatchTheHealthAbility extends CatchTheAbility{


    public CatchTheHealthAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, CatchingHealing::new);
        usageGroup= AbilityUsageGroup.SPECIAL;
        setDefaultPhaseLength(ActionPhase.BUTTON_CHARGE,12);
        setDefaultPhaseLength(ActionPhase.PERFORM,1);
        setDefaultPhaseLength(ActionPhase.RECOVERY,10);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        StandPower standPower = PowerClass.STAND.cast(context);
        if(standPower != null){
            if(standPower.userStandEffects.getEffectsOfType(AddonStandAbilities.RAIN_OVER_HEALING.get()).findAny().isEmpty()) {
                return super.checkSpecificConditions(context);
            }
        }
       return ConditionCheck.NEGATIVE;
    }

    public static class CatchingHealing extends EntityActionInstance{

        public CatchingHealing(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            if (level().isClientSide()) return;
            StandPower standPower = StandPower.get(performer);
            if(standPower != null){
                RainHealthEffect healthEffect = AddonStandAbilities.RAIN_OVER_HEALING.get().create(level());
                standPower.userStandEffects.addEffect(healthEffect);
            }
        }

        @Override
        public void onButtonStopHold() {
            if (getPhase() != ActionPhase.BUTTON_CHARGE) return;
            forceStop();
            syncPhaseChanges();
        }
    }
}
