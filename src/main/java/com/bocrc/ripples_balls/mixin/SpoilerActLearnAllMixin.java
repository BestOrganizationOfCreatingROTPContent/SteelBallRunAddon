package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.powersystem.PowerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.github.standobyte.jojo.powersystem.unlockableskill.ClLearnSkillPacket$Handler", remap = false)
public class SpoilerActLearnAllMixin {
    @Redirect(method = "handle", at = @At(value = "INVOKE", target = "Lcom/github/standobyte/jojo/powersystem/PowerData;_setSkillUnlocked(Ljava/lang/String;Z)Z"), remap = false)
    private boolean ripples_balls$skipSpoilerSkills(PowerData powerData, String skillName, boolean unlocked) {
        if (powerData.getPowerType() instanceof ActedStandType actedStand && actedStand.isSpoilerSkill(skillName)) {
            return false;
        }
        return powerData._setSkillUnlocked(skillName, unlocked);
    }
}
