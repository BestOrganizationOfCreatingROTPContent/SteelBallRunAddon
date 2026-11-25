package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.init.AddonItems;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = StandPower.class, remap = false)
public abstract class StandPowerMixin extends Power<StandPower> {
    public StandPowerMixin(LivingEntity user) {
        super(user);
    }

    @ModifyVariable(method = "consumeStamina(FZ)Z", at = @At("HEAD"), argsOnly = true, remap = false)
    private float reduceStaminaConsumption(float amount) {
        var instance = user.getAttribute(AddonItems.BASE_STAND_STAMINA_COST);

        if (instance != null && amount > 0) {
            amount *= (float) instance.getValue();
        }
        return amount;
    }

    @ModifyVariable(method = "hasStamina", at = @At("HEAD"), argsOnly = true, remap = false)
    private float reduceRequiredStamina(float amount) {
        var instance = user.getAttribute(AddonItems.BASE_STAND_STAMINA_COST);

        if (instance != null && amount > 0) {
            amount *= (float) instance.getValue();
        }
        return amount;
    }
}
