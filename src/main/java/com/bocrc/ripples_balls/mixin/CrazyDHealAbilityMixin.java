package com.bocrc.ripples_balls.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.bocrc.ripples_balls.jojoimpl.body_parts.SeveredPartEntity;
import com.github.standobyte.jojo.powersystem.standpower.StandUtil;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojoimpl.stands.crazydiamond.CrazyDHealAbility;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

@Mixin(value = CrazyDHealAbility.HealingAction.class, remap = false)
public class CrazyDHealAbilityMixin {
	@Inject(method = "healLivingEntity", at = @At("HEAD"), cancellable = true)
	private void ripples_balls$healSeveredPart(Level level, LivingEntity entity, StandEntity crazyDiamond,
			CrazyDHealAbility.HealingAction.HealResult result, CallbackInfoReturnable<CrazyDHealAbility.HealingAction.HealResult> cir) {
		if (!(entity instanceof SeveredPartEntity part)) return;
		// closed beta: HealResult.Synched.isHealing is renamed to restoringHealth (+ new field stayAtTarget)
		result.synched.isHealing = true;
		if (!level.isClientSide()) {
			part.startReturning();
			result.hpForExp = 1;
		}
		cir.setReturnValue(result);
	}

	@Inject(method = "healLivingEntity", at = @At("RETURN"))
	private void ripples_balls$healBodyParts(Level level, LivingEntity entity, StandEntity crazyDiamond,
			CrazyDHealAbility.HealingAction.HealResult result, CallbackInfoReturnable<CrazyDHealAbility.HealingAction.HealResult> cir) {
		if (entity.deathTime > 0) return;
		LivingBodyPartsData bodyParts = LivingBodyPartsData.getExisting(StandUtil.getStandUser(entity));
		if (bodyParts == null || !bodyParts.hasMissingParts()) return;

		result.synched.isHealing = true;
		// closed beta: synched.isHealing -> synched.restoringHealth, barrageVisuals moved into HealResult itself (result.barrageVisuals)
		result.synched.barrageVisuals = true;
		if (!level.isClientSide() && bodyParts.heal()) {
			result.hpForExp += 1;
		}
	}
}
