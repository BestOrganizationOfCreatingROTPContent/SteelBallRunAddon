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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PowerData.class, remap = false)
public abstract class ActedStandUnlockAct implements INBTSerializable<CompoundTag> {
    @Inject(method = "unlockSkill", at = @At("HEAD"))
    public void onSkillUnlocked(Power<?> userPower, String skillName, CallbackInfoReturnable<Boolean> cir) {
        if (userPower.getPowerType() instanceof ActedStandType && userPower instanceof StandPower standPower) {
            if (skillName.toLowerCase().contains("act")) {
                ActDataStandEffect actData = ActDataStandEffect.get(standPower);
                if (actData != null) {
                    String actString = skillName.toLowerCase().replace("act", "");
                    actString = actString.replace("_", ""); // <- anti-no-brainer
                    int act = Integer.parseInt(actString) - 1; // <- no-brainer

                    actData.setMaxUnlockedAct(Math.max(actData.getMaxUnlockedAct(), act));
                }
            }
        }
    }

    @Inject(method = "resetUnlockedSkills", at = @At("HEAD"))
    public void onSkillUnlocked(Power<?> userPower, CallbackInfo ci) {
        if (userPower.getPowerType() instanceof ActedStandType && userPower instanceof StandPower standPower) {
            ActDataStandEffect actData = ActDataStandEffect.get(standPower);
            if (actData != null) {
                actData.setMaxUnlockedAct(0);
                actData.setCurrentAct(0);
            }
        }
    }
}
