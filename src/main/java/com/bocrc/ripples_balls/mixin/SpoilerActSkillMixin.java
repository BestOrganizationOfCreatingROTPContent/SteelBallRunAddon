package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerData;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.standpower.StandInstance;
import com.github.standobyte.jojo.powersystem.unlockableskill.UnlockableSkill;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = UnlockableSkill.class, remap = false)
public class SpoilerActSkillMixin {
    @Shadow
    @Final
    public String skillName;

    @Inject(method = "canUnlockFromMenu", at = @At("HEAD"), cancellable = true, remap = false)
    private void ripples_balls$canUnlockFromMenu(Power<?> userPower, PowerData data, CallbackInfoReturnable<ConditionCheck> cir) {
        if (data.getPowerType() instanceof ActedStandType actedStand && actedStand.isSpoilerSkill(skillName)) {
            cir.setReturnValue(ConditionCheck.createNegative(Component.translatable("ripples_balls.spoiler_warning.creative_tab")));
        }
    }

    @Inject(method = "getSkillName", at = @At("RETURN"), remap = false)
    private void ripples_balls$getSkillName(StandInstance standWithSkin, CallbackInfoReturnable<MutableComponent> cir) {
        if (ripples_balls$isSpoiler(standWithSkin)) {
            cir.getReturnValue().withStyle(ChatFormatting.OBFUSCATED);
        }
    }

    @Inject(method = "getSkillDescription", at = @At("HEAD"), cancellable = true, remap = false)
    private void ripples_balls$getSkillDescription(StandInstance standWithSkin, CallbackInfoReturnable<MutableComponent> cir) {
        if (ripples_balls$isSpoiler(standWithSkin)) {
            cir.setReturnValue(Component.translatable("ripples_balls.spoiler_warning.skill.desc"));
        }
    }

    @Inject(method = "getSkillControlsHint", at = @At("HEAD"), cancellable = true, remap = false)
    private void ripples_balls$getSkillControlsHint(StandInstance standWithSkin, CallbackInfoReturnable<MutableComponent> cir) {
        if (ripples_balls$isSpoiler(standWithSkin)) {
            cir.setReturnValue(Component.empty());
        }
    }

    @Unique
    private boolean ripples_balls$isSpoiler(StandInstance stand) {
        return stand.getStandType() instanceof ActedStandType actedStand && actedStand.isSpoilerSkill(skillName);
    }
}
