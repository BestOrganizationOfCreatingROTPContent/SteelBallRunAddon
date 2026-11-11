package com.bocrc.ripples_balls.jojoimpl.stands.silent_way;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;

import java.util.Optional;

public class SilentAbility extends EntityActionAbility {

    public SilentAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
    }


    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        StandPower standPower = PowerClass.STAND.cast(context);
        if(standPower != null){
            Optional<OwnSoundEffect> effectOptional = standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get());
            if(effectOptional.isPresent()){
                OwnSoundEffect effect = effectOptional.get();
                if(effect.getCurrAmount()>0){
                    return super.checkSpecificConditions(context);
                }
            }
        }
        return ConditionCheck.NEGATIVE;
    }
}