package com.bocrc.ripples_balls.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.bocrc.ripples_balls.jojoimpl.body_parts.client.BodyPartsClient;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
	@Shadow protected EntityModel<?> model;

	@Inject(method = "render", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/model/EntityModel;setupAnim(Lnet/minecraft/world/entity/Entity;FFFFF)V",
			shift = At.Shift.AFTER))
	private void ripples_balls$hideSeveredBodyParts(LivingEntity entity, float entityYaw, float partialTick,
			PoseStack poseStack, MultiBufferSource bufferSource, int light, CallbackInfo ci) {
		if (model instanceof HumanoidModel) return;
		BodyPartsClient.hideDetachedParts(model, entity);
		BodyPartsClient.setCarryingArmPose(model, entity);
	}

	@Inject(method = "setupRotations", at = @At("TAIL"))
	private void ripples_balls$lieDownWithoutLegs(LivingEntity entity, PoseStack poseStack, float bob, float yBodyRot, float partialTick, float scale, CallbackInfo ci) {
		BodyPartsClient.setupLyingDown(entity, model, poseStack, partialTick);
	}
}
