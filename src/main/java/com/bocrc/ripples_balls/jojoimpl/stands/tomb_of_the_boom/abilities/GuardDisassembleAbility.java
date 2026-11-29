package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.GuardDisassembleEffect;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.AbilityUsageContext;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.ability.input.ActionInputBuffer;
import com.github.standobyte.jojo.powersystem.entityaction.HeldInput;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.effect.UserStandEffects;
import com.github.standobyte.jojoimpl.stands._entitybase.StandEntityGuardAbility;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.Optional;

public class GuardDisassembleAbility extends StandEntityGuardAbility {
    public GuardDisassembleAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
    }

    @Override
    public boolean isAbilityAvailable(Power<?> context) {
        boolean isGuardActive = context instanceof StandPower power && StandEntityGuardAbility.isGuardActive(power);
        return super.isAbilityAvailable(context) && !isGuardActive;
    }

    @Override
    public ConditionCheck checkConditions(AbilityUsageContext context) {
        ConditionCheck check = super.checkConditions(context);
        if (check.positive() && isGuardActive(PowerClass.STAND.cast(context.power))) {
            check = ConditionCheck.GREEN_HIGHLIGHT;
        }
        return check;
    }

    @Override
    public HeldInput onKeyPress(Level level, LivingEntity user, FriendlyByteBuf extraClientInput, InputMethod inputMethod, float clickHoldResolveTime, ActionInputBuffer.BufferingState bufferingState) {
        if (!level.isClientSide()) {
            StandPower standPower = StandPower.get(user);
            if (standPower != null) {
                UserStandEffects userEffects = standPower.userStandEffects;
                var toggleEffectType = AddonStandEffects.EFFECT_GUARD_DISASSEMBLE.get();

                Optional<GuardDisassembleEffect> guardEnabled = userEffects.getEffectOfType(toggleEffectType);
                if (guardEnabled.isEmpty()) {
                    GuardToggle guardEnable = toggleEffectType.create(level);
                    userEffects.addEffect(guardEnable);
                    //return guardEnable; // for when it was a held ability
                }
                else {
                    guardEnabled.get().remove();
                }
            }
        }

        return null;
    }

    public static boolean isGuardActive(StandPower standPower) {
        return standPower != null && standPower.userStandEffects.getEffectOfType(AddonStandEffects.EFFECT_GUARD_DISASSEMBLE.get()).isPresent();
    }
}
