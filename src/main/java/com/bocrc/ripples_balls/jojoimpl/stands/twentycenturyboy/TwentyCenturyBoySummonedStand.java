package com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy;

import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.netcode.SyncType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.SummonedStand.SyncableSummonedStand;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class TwentyCenturyBoySummonedStand extends SyncableSummonedStand {

	@Override
	public void setUserAndPower(LivingEntity user, StandPower power) {
		super.setUserAndPower(user, power);
		Level level = user.level();
		if (!level.isClientSide()) {
			if (power.getAbility("20thcb_defense") instanceof EntityActionAbility ability) {
				EntityActionInstance action = ability.initActionOnAbilityUse(level, user, user, null);
				LivingComponentAction.getComponent(user).setAction(action, SyncType.TRACKING_AND_SELF);
			}
		}
	}
}
