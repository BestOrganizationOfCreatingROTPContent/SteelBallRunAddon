package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability;

import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class ScaryMonstersBarrageAbility extends EntityActionAbility {
	public boolean fullForm;
	public float damage;
	public double reach;

	public ScaryMonstersBarrageAbility(AbilityType<?> abilityType, AbilityId abilityId, boolean fullForm, float damage, double reach) {
		super(abilityType, abilityId, Barrage::new);
		this.fullForm = fullForm;
		this.damage = damage;
		this.reach = reach;
		setButtonHoldPhase(ActionPhase.PERFORM);
		setDefaultPhaseLength(ActionPhase.RECOVERY, 5);
	}

	@Override
	public boolean isAbilityAvailable(Power<?> context) {
		return super.isAbilityAvailable(context) && ScaryMonstersPlaceholderAbility.isInForm(context, fullForm);
	}

	public static class Barrage extends EntityActionInstance {
		public Barrage(EntityActionType ability) {
			super(ability);
		}

		@Override
		public void actionTick() {
			if (level().isClientSide() || getPhase() != ActionPhase.PERFORM || curPhaseTick % 3 != 0) return;
			ScaryMonstersBarrageAbility barrage = (ScaryMonstersBarrageAbility) ability;
			ScaryMonstersPunchAbility.hit(performer, null, barrage.damage, 0.5F, barrage.reach, true);
		}

		@Override
		public void onButtonStopHold() {
			if (getPhase() != ActionPhase.RECOVERY) {
				setPhaseStart(ActionPhase.RECOVERY);
				syncPhaseChanges();
			}
		}
	}

	public static float barrageTime(LivingEntity entity, float partialTick) {
		if (LivingComponentAction.getCurEntityAction(entity) instanceof Barrage barrage && barrage.getPhase() == ActionPhase.PERFORM) {
			return barrage.curPhaseTick + partialTick;
		}
		return -1;
	}

	public static float swingProgress(float barrageTime, boolean rightArm) {
		float progress = barrageTime / 3 + (rightArm ? 0 : 0.5F);
		return progress - Mth.floor(progress);
	}
}
