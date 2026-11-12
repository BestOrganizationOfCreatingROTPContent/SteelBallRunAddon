package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerData;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PowerData.class, remap = false)
public abstract class ActedStandUnlockAct implements INBTSerializable<CompoundTag> {
    @Inject(method = "resetUnlockedSkills", at = @At("HEAD"))
    public void onSkillUnlocked(Power<?> userPower, CallbackInfo ci) {
        if (userPower.getPowerType() instanceof ActedStandType && userPower instanceof StandPower standPower) {
            ActDataStandEffect actData = ActDataStandEffect.get(standPower);
            if (actData != null) {
                actData.setCurrentAct(0);
                actData.resync();
            }
        }
    }
}
