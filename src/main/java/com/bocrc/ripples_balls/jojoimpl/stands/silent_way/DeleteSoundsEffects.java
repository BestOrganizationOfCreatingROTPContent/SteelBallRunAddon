package com.bocrc.ripples_balls.jojoimpl.stands.silent_way;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.ability.input.ActionInputBuffer;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.HeldInput;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class DeleteSoundsEffects extends EntityActionAbility {
    public DeleteSoundsEffects(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
        setDefaultPhaseLength(ActionPhase.RECOVERY,20);
        usageGroup = AbilityUsageGroup.UTILITY;
    }


    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        StandPower power = PowerClass.STAND.cast(context);
        if(power != null){
            if(power.userStandEffects.getEffectOfType(AddonStandEffects.SILENT_WAY.get()).isPresent()){
                return super.checkSpecificConditions(context);
            }
        }
        return ConditionCheck.NEGATIVE;
    }

    @Override
    public HeldInput onKeyPress(Level level, LivingEntity user, FriendlyByteBuf extraClientInput, InputMethod inputMethod, float clickHoldResolveTime, ActionInputBuffer.BufferingState bufferingState) {
        StandPower standPower = StandPower.get(user);
        if(standPower != null){
            standPower.userStandEffects.getEffectsOfType(AddonStandEffects.SILENT_WAY.get()).forEach(SoundCloudEffect::remove);
        }
        return super.onKeyPress(level, user, extraClientInput, inputMethod, clickHoldResolveTime, bufferingState);
    }
}