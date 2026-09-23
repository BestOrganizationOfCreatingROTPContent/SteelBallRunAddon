package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.unlockableskill.ClLearnSkillPacket;
import com.llamalad7.mixinextras.sugar.Local;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClLearnSkillPacket.Handler.class, remap = false)
public abstract class ActedStandUnlockActByUnlockingAllSkills {
    @Inject(method = "handle(Lcom/github/standobyte/jojo/powersystem/unlockableskill/ClLearnSkillPacket;Lnet/neoforged/neoforge/network/handling/IPayloadContext;)V",
    at = @At(value = "INVOKE", target = "Lcom/github/standobyte/jojo/powersystem/PowerData;syncUnlockedSkills(Lnet/minecraft/world/entity/LivingEntity;)V"))
    public void unlockActs(ClLearnSkillPacket payload, IPayloadContext context, CallbackInfo ci,
                           @Local(name = "power") Power<?> power) {
        if (power.getPowerType() instanceof ActedStandType && power instanceof StandPower standPower) {
            ActDataStandEffect actData = ActDataStandEffect.get(standPower);
            if (actData != null)
                actData.setMaxUnlockedAct(actData.getMaxAct()); // ts doesn't work cus userPower is null
        }
    }
}
