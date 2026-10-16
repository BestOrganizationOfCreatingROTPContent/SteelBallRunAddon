package com.bocrc.ripples_balls.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client.ReplacePlayerModelWithDino;
import com.github.standobyte.jojo.client.entityrender.replace_player_model.ReplacePlayerModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
	public PlayerRendererMixin(EntityRendererProvider.Context context, PlayerModel<AbstractClientPlayer> model, float shadowRadius) {
		super(context, model, shadowRadius);
	}

	@Inject(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V", at = @At("HEAD"), cancellable = true)
	private void ripples_balls$noLayFlatForDino(AbstractClientPlayer entity, PoseStack poseStack, float bob, float yBodyRot, float partialTick, float scale, CallbackInfo ci) {
		if (ReplacePlayerModelWithDino.usesDioSaurModel(ReplacePlayerModel.get(entity))) {
			if (ReplacePlayerModelWithDino.sleepTurnInPose(entity)) {
				poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - ReplacePlayerModelWithDino.sleepYaw(entity)));
			} else {
				super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale);
			}
			ci.cancel();
		}
	}
}
