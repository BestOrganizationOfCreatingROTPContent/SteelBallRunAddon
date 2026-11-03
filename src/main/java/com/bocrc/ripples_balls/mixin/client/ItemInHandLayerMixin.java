package com.bocrc.ripples_balls.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.bocrc.ripples_balls.jojoimpl.body_parts.BodyPartType;
import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

@Mixin(ItemInHandLayer.class)
public class ItemInHandLayerMixin {

	@Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
	private void ripples_balls$noItemWithoutArm(LivingEntity entity, ItemStack stack, ItemDisplayContext displayContext, HumanoidArm arm,
			PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
		if (!LivingBodyPartsData.hasPart(entity, BodyPartType.fromArm(arm))) {
			ci.cancel();
		}
	}
}
