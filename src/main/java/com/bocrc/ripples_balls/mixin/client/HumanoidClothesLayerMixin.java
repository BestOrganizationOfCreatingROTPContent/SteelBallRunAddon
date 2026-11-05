package com.bocrc.ripples_balls.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.bocrc.ripples_balls.jojoimpl.body_parts.client.BodyPartsClient;
import com.github.standobyte.jojo.mechanics.clothes.client.layer.HumanoidClothesLayer;
import com.github.standobyte.jojo.mechanics.clothes.client.layer.HumanoidClothesModel;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.world.entity.LivingEntity;

@Mixin(value = HumanoidClothesLayer.class, remap = false)
public class HumanoidClothesLayerMixin {

	@WrapOperation(method = "render(Lnet/minecraft/client/model/HumanoidModel;Lnet/minecraft/world/entity/LivingEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
			at = @At(value = "INVOKE", target = "Lcom/github/standobyte/jojo/UglyCrutchesClient;adjustClothesWithVanillaAnim("
					+ "Lcom/github/standobyte/jojo/mechanics/clothes/client/layer/HumanoidClothesModel;Lnet/minecraft/world/entity/LivingEntity;F)V"))
	private static void ripples_balls$hideSeveredClothes(HumanoidClothesModel clothesModel, LivingEntity entity, float partialTick, Operation<Void> original) {
		original.call(clothesModel, entity, partialTick);
		BodyPartsClient.hideDetachedParts(clothesModel, entity);
	}
}
