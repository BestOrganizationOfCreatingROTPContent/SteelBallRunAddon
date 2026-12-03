package com.bocrc.ripples_balls.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.bocrc.ripples_balls.jojoimpl.body_parts.BodyPartType;
import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

@Mixin(HumanoidArmorLayer.class)
public class HumanoidArmorLayerMixin {
	@Inject(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;setPartVisibility(Lnet/minecraft/client/model/HumanoidModel;Lnet/minecraft/world/entity/EquipmentSlot;)V",
			shift = At.Shift.AFTER))
	private void ripples_balls$hideSeveredArmor(PoseStack poseStack, MultiBufferSource buffer, LivingEntity entity, EquipmentSlot slot,
			int packedLight, HumanoidModel<?> model, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
		LivingBodyPartsData data = LivingBodyPartsData.getExisting(entity);
		if (data == null) return;

		switch (slot) {
		case HEAD -> {
			if (!data.hasPart(BodyPartType.HEAD)) {
				model.head.visible = false;
				model.hat.visible = false;
			}
		}
		case CHEST -> {
			if (!data.hasPart(BodyPartType.LEFT_ARM)) model.leftArm.visible = false;
			if (!data.hasPart(BodyPartType.RIGHT_ARM)) model.rightArm.visible = false;
		}
		case LEGS, FEET -> {
			if (!data.hasPart(BodyPartType.LEFT_LEG)) model.leftLeg.visible = false;
			if (!data.hasPart(BodyPartType.RIGHT_LEG)) model.rightLeg.visible = false;
		}
		default -> {}
		}
	}
}
