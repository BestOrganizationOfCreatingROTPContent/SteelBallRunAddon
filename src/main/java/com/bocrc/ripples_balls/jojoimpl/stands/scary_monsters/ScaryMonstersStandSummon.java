package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters;

import java.util.Optional;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.SummonedStand.SyncableSummonedStand;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class ScaryMonstersStandSummon extends SyncableSummonedStand {

	@Override
	public void setUserAndPower(LivingEntity user, StandPower power) {
		super.setUserAndPower(user, power);
		Level level = user.level();
		if (!level.isClientSide()) {
			var effectType = AddonStandAbilities.EFFECT_SM_SELF_FULL_TRANSFORM.get();
			Optional<ScaryMonstersFullSelfTransformEffect> curTransformation = power.userStandEffects.getEffectOfType(effectType);
			if (curTransformation.isEmpty()) {
				ScaryMonstersFullSelfTransformEffect transformation = effectType.create(level);
				transformation.withTarget(user);
				power.userStandEffects.addEffect(transformation);
			}
		}
	}
	
	@Override
	public boolean unsummonCommand() {
		if (!user.level().isClientSide()) {
			power.userStandEffects
			.getEffectOfType(AddonStandAbilities.EFFECT_SM_SELF_FULL_TRANSFORM.get())
			.ifPresent(ScaryMonstersFullSelfTransformEffect::remove);
		}
		return true;
	}
}
