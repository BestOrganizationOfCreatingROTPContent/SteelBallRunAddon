package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability;

import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import net.minecraft.world.entity.LivingEntity;

public class ScaryMonstersBiteAbility extends ScaryMonstersPunchAbility {
	public ScaryMonstersBiteAbility(AbilityType<?> abilityType, AbilityId abilityId) {
		super(abilityType, abilityId, true, 10, 4.5, 1);
		setDefaultPhaseLength(ActionPhase.WINDUP, 9);
		setDefaultPhaseLength(ActionPhase.PERFORM, 1);
		setDefaultPhaseLength(ActionPhase.RECOVERY, 20);
	}

	@Override
	protected boolean swingsArm() {
		return false;
	}

	public static float biteTicks(LivingEntity entity, float partialTick) {
		EntityActionInstance action = LivingComponentAction.getCurEntityAction(entity);
		if (action == null || !(action.ability instanceof ScaryMonstersBiteAbility) || action.getPhase() == null) return -1;
		return action.calcFullTicks(action.getPhase(), action.curPhaseTick + partialTick);
	}
}
