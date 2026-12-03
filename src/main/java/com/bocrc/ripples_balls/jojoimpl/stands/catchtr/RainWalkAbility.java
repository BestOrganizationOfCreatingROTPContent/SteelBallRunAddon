package com.bocrc.ripples_balls.jojoimpl.stands.catchtr;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.jojoimpl.stands.catchtr.CatchTheAbility;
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

public class RainWalkAbility extends CatchTheAbility {


    public RainWalkAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, RainWalking::new);
        this.usageGroup = AbilityUsageGroup.UTILITY;
        setDefaultPhaseLength(ActionPhase.BUTTON_CHARGE,10);
        setDefaultPhaseLength(ActionPhase.PERFORM,2);
        setDefaultPhaseLength(ActionPhase.RECOVERY,6);
    }


    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        StandPower standPower = PowerClass.STAND.cast(context);
        if(standPower != null && standPower.userStandEffects.getEffectsOfType(AddonStandAbilities.RAIN_WALKING.get()).findAny().isPresent()){
            return ConditionCheck.GREEN_HIGHLIGHT;
        }
        return super.checkSpecificConditions(context);
    }

    public static class RainWalking extends EntityActionInstance{
        boolean active;
        public RainWalking(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void onSetPhase(ActionPhase newPhase) {
            if(newPhase == ActionPhase.WINDUP || newPhase == ActionPhase.BUTTON_CHARGE){
                StandPower standPower = StandPower.get(performer);
                if(standPower != null){
                    active = standPower.userStandEffects.getEffectsOfType(AddonStandAbilities.RAIN_WALKING.get()).findAny().isPresent();
                }else {
                    active =false;
                }
            }
        }

        @Override
        public void actionPerformStart() {
            if (level().isClientSide()) return;
            StandPower power = StandPower.get(performer);
            if(power != null){
                if(active){
                    power.userStandEffects.getEffectsOfType(AddonStandAbilities.RAIN_WALKING.get()).forEach(RainWalkingEffect::remove);

                }else {
                    RainWalkingEffect walkingEffect = AddonStandAbilities.RAIN_WALKING.get().create(level());
                    power.userStandEffects.addEffect(walkingEffect);
                }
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
