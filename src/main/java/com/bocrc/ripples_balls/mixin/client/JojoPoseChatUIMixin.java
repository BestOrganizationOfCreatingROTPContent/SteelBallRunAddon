package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer.DisguiseLayer;
import com.github.standobyte.jojo.mechanics.jojopose.RenderModelWithPose;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.github.standobyte.jojo.mechanics.jojopose.ClientJojoPoseChatUI$JojoPoseWidget", remap = false)
public class JojoPoseChatUIMixin {
    @WrapOperation(method = "lambda$renderWidget$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/PlayerModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V"), remap = false)
    private static void ripples_balls$renderMobDisguise(PlayerModel<?> model, PoseStack poseStack, VertexConsumer buffer, int packedLight, int overlay, Operation<Void> original, @Local(argsOnly = true) MultiBufferSource buffers) {
        if (!DisguiseLayer.renderMobInGui(Minecraft.getInstance().player, model, RenderModelWithPose.reusedState, poseStack, buffers, packedLight)) {
            original.call(model, poseStack, buffer, packedLight, overlay);
        }
    }
}
