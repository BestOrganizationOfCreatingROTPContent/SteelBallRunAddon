package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.powersystem.ability.StaminaBasedAbility;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Ability.class, remap = false)
public abstract class AbilityMixin {
    @Inject(method = "checkSpecificConditions", at = @At("HEAD"), cancellable = true)
    public void checkStaminaCost(Power<?> context, CallbackInfoReturnable<ConditionCheck> cir) {
        if (this instanceof StaminaBasedAbility staminaBased) {
            var instance = context.getUser().getAttribute(AddonItems.BASE_STAND_STAMINA_COST);

            float affect = 1.0f;
            if (instance != null)
                affect = (float) instance.getValue();
            float stamina = context instanceof StandPower p? p.getStamina(): Float.MAX_VALUE;
            if (staminaBased.requiresUseStamina() && staminaBased.getStaminaCost() * affect > stamina) {
                cir.setReturnValue(ConditionCheck.NEGATIVE);
                cir.cancel();
            }
        }
    }
}
