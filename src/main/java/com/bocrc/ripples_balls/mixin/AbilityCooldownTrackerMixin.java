package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.init.AddonItems;
import com.github.standobyte.jojo.powersystem.ability.cooldown.AbilityCooldownTracker;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = AbilityCooldownTracker.class, remap = false)
public abstract class AbilityCooldownTrackerMixin {
    @ModifyVariable(method = "setCooldown(Lnet/minecraft/world/entity/LivingEntity;Lcom/github/standobyte/jojo/powersystem/ability/AbilityId;I)V",
    at = @At(value = "HEAD"), argsOnly = true, remap = false)
    private static int reduceCooldowns(int ticks, LivingEntity nonCreativeUser) {
        var instance = nonCreativeUser.getAttribute(AddonItems.BASE_ABILITY_COOLDOWN);
        if (instance != null) {
            ticks = (int) (ticks * instance.getValue());
        }
        return ticks;
    }
}
