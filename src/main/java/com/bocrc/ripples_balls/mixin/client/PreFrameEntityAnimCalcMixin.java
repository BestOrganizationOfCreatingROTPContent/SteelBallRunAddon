package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.client.renderer.TwentyCenturyBoyPoses;
import com.github.standobyte.jojo.client.entityanim.PreFrameEntityAnimCalc;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PreFrameEntityAnimCalc.class, remap = false)
public class PreFrameEntityAnimCalcMixin {
    @Inject(method = "getLivingPose", at = @At("RETURN"), cancellable = true, remap = false)
    private static void ripples_balls$twentyCenturyBoyPose(LivingEntity living, float partialTick, boolean newFrame,
                                                           CallbackInfoReturnable<AnimFramePose> cir) {
        StandPower power = StandPower.get(living);
        if (power == null || !power.hasPower()
                || power.getPowerType() != AddonStands.TWENTY_CENTURY_BOY.get()
                || !power.isSummoned()) {
            return;
        }

        AnimFramePose pose = TwentyCenturyBoyPoses.armorPose(living, partialTick);
        if (pose != null) {
            cir.setReturnValue(pose);
        }
    }
}