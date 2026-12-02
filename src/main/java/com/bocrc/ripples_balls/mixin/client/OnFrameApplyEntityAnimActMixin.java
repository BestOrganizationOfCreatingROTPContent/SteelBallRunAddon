package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandEntity;
import com.bocrc.ripples_balls.powersystem.standpower.act.client.ClientActCache;
import com.github.standobyte.jojo.client.entityanim.OnFrameApplyEntityAnim;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = OnFrameApplyEntityAnim.class, remap = false)
public class OnFrameApplyEntityAnimActMixin {
    @WrapOperation(method = "makeEntityPose", at = @At(value = "INVOKE", target = "Lcom/github/standobyte/jojo/client/entityanim/OnFrameApplyEntityAnim;makeLivingPose(Lnet/minecraft/world/entity/LivingEntity;FZ)Lcom/github/standobyte/jojo/client/entityanim/pose/AnimFramePose;"), remap = false)
    private static AnimFramePose ripples_balls$standActPose(LivingEntity living, float partialTick, boolean newFrame, Operation<AnimFramePose> original) {
        if (!(living instanceof ActedStandEntity stand)) return original.call(living, partialTick, newFrame);

        int prevAct = ClientActCache.act;
        ClientActCache.act = stand.getAct();
        try {
            return original.call(living, partialTick, newFrame);
        } finally {
            ClientActCache.act = prevAct;
        }
    }
}
