package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client.DinoMotionVision;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client.DinoUnseenRender;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Inject(method = "render(Lnet/minecraft/world/entity/Entity;DDDFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void ripples_balls$dinoCantSeeIt(E entity, double x, double y, double z, float rotationYaw, float partialTicks,
                                                                PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        if (DinoMotionVision.getUnseen(entity, partialTicks) >= 1) ci.cancel();
    }

    @ModifyVariable(method = "render(Lnet/minecraft/world/entity/Entity;DDDFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), argsOnly = true)
    private <E extends Entity> MultiBufferSource ripples_balls$dinoUnseen(MultiBufferSource buffer, E entity, double x, double y, double z,
                                                                          float rotationYaw, float partialTicks, PoseStack poseStack, MultiBufferSource __, int packedLight) {
        float unseen = DinoMotionVision.getUnseen(entity, partialTicks);
        return unseen >= 0 ? DinoUnseenRender.wrap(buffer, unseen) : buffer;
    }
}
