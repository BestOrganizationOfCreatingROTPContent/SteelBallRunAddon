package com.bocrc.ripples_balls.mixin.client;

import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import net.minecraft.client.model.Model;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RotpAnimDefinition.class, remap = false)
public class RotpAnimDefinitionMixin {
	// TODO: delete this after fix by Stando
	@Inject(
			method = "animate(Lnet/minecraft/client/model/Model;Lcom/github/standobyte/jojo/client/entityanim/pose/AnimFramePose;)V",
			at = @At("HEAD"), cancellable = true, remap = false)
	private static void ripples_balls$skipNullPose(Model model, AnimFramePose pose, CallbackInfo ci) {
		if (pose == null) ci.cancel();
	}
}
