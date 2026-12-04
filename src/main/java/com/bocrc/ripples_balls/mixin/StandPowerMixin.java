package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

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

    @Inject(method = "setStand", at = @At("TAIL"), remap = false)
    private void ripples_balls$randomTotBSkin(StandType stand, CallbackInfo ci) {
        if (stand == AddonStands.TOMB_OF_THE_BOOM.get() && user != null && !user.level().isClientSide()) {
            int i = user.getRandom().nextInt(3); // чек-павук краде телифоны (очко сгорело, когда пытался через StandSkinView на сервере делать)
            ((StandPower) (Object) this).setSelectedSkin(i == 0 ? Optional.empty() // Вот, пожалуйста, чек-пук краде брусчадку (String concat для лохов)
                    : i == 1 ? Optional.of(RipplesAddon.resLoc("tomb_of_the_boom_1"))
                    : Optional.of(RipplesAddon.resLoc("tomb_of_the_boom_2")));
        }
    }
}
