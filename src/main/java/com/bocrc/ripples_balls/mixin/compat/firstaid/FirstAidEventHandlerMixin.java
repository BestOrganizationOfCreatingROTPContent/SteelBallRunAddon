package com.bocrc.ripples_balls.mixin.compat.firstaid;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.bocrc.ripples_balls.jojoimpl.body_parts.SeveredPartEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import ichttt.mods.firstaid.api.distribution.IDamageDistributionAlgorithm;
import ichttt.mods.firstaid.api.enums.EnumPlayerPart;
import ichttt.mods.firstaid.common.damagesystem.distribution.DirectDamageDistributionAlgorithm;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;

@Pseudo
@Mixin(targets = "ichttt.mods.firstaid.common.EventHandler", remap = false)
public class FirstAidEventHandlerMixin {
	@WrapOperation(method = "handleCustomPlayerDamage", at = @At(value = "INVOKE",
			target = "Lichttt/mods/firstaid/common/EventHandler;getForcedDamageDistribution(Lnet/minecraft/world/damagesource/DamageSource;)"
					+ "Lichttt/mods/firstaid/api/distribution/IDamageDistributionAlgorithm;"))
	private static IDamageDistributionAlgorithm ripples_balls$hitSeveredPart(DamageSource source, Operation<IDamageDistributionAlgorithm> original,
			@Local(argsOnly = true) Player player) {
		if (SeveredPartEntity._hurtPart != null && SeveredPartEntity._hurtOwner == player) {
			return new DirectDamageDistributionAlgorithm(EnumPlayerPart.valueOf(SeveredPartEntity._hurtPart.name()), true);
		}
		return original.call(source);
	}
}
