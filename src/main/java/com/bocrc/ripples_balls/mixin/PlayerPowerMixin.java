package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.init.AddonItems;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = PlayerPower.class, remap = false)
public abstract class PlayerPowerMixin extends Power<PlayerPower> {
    public PlayerPowerMixin(LivingEntity user) {
        super(user);
    }

    @ModifyVariable(method = "addEnergy", at = @At("HEAD"), argsOnly = true, remap = false)
    public float reduceEnergyConsumption(float amount) {
        if (amount < 0f) {
            var instance = this.user.getAttribute(AddonItems.BASE_POWER_ENERGY_COST);

            if (instance != null) {
                amount *= (float) instance.getValue();
            }
        }
        return amount;
    }
}
