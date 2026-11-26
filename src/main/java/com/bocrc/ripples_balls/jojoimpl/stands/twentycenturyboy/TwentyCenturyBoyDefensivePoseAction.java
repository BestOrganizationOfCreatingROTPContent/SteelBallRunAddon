package com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy;

import javax.annotation.Nullable;

import com.bocrc.ripples_balls.client.entityanim._animbase.FirstPersonParts;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.client.entityanim.LivingAnimState;
import com.github.standobyte.jojo.client.entityanim.LivingAnimState.AnimSource;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.SummonedStand;
import com.github.standobyte.jojo.powersystem.standpower.type.SummonedStand.SyncableSummonedStand;

import net.minecraft.world.entity.LivingEntity;

public class TwentyCenturyBoyDefensivePoseAction extends EntityActionAbility implements FirstPersonParts {
	public TwentyCenturyBoyDefensivePoseAction(AbilityType<?> abilityType, AbilityId abilityId) {
		super(abilityType, abilityId, TwentiethCBDefenseAction::new);
		setDefaultPhaseLength(ActionPhase.WINDUP, 4);
		setButtonHoldPhase(ActionPhase.PERFORM);
		setDefaultPhaseLength(ActionPhase.RECOVERY, 4);
	}

	public static class TwentiethCBDefenseAction extends EntityActionInstance {
		public TwentiethCBDefenseAction(EntityActionType ability) {
			super(ability);
			userWalkSpeed = 0;
		}

		@Override
		public void extractAnim(LivingAnimState animVariables, LivingEntity performer, float partialTick) {
			super.extractAnim(animVariables, performer, partialTick);
			animVariables.animSource = AnimSource.STAND_SKIN;
		}

		@Override
		public void actionTick() {
			if (!level().isClientSide() && getPhase() == ActionPhase.PERFORM) {
				StandPower standPower = StandPower.get(performer);
				boolean stopAction = standPower == null
						|| standPower.getPowerType() != AddonStands.TWENTY_CENTURY_BOY.get();
				if (!stopAction) {
					SummonedStand stand = standPower.getSummonedStand();
					stopAction = !(stand instanceof SyncableSummonedStand summonedStand) || summonedStand.isBeingUnsummoned();
				}
				if (stopAction) {
					startRecovery();
					syncPhaseChanges();
				}
			}
		}

		@Override
		public boolean canBeCancelledInto(@Nullable EntityActionType cancellingAbility) {
			return false;
		}

	}
}
