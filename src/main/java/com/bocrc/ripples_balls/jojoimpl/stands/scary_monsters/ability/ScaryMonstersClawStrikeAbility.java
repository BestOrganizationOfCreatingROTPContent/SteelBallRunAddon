package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability;

import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;


// todo add this this for hybrid forn
public class ScaryMonstersClawStrikeAbility extends ScaryMonstersPunchAbility {
	public ScaryMonstersClawStrikeAbility(AbilityType<?> abilityType, AbilityId abilityId) {
		super(abilityType, abilityId, true, 14, 4.5, 2);
		setDefaultPhaseLength(ActionPhase.WINDUP, 10);
		setDefaultPhaseLength(ActionPhase.PERFORM, 1);
		setDefaultPhaseLength(ActionPhase.RECOVERY, 15);
	}

	@Override
	public boolean isAbilityAvailable(Power<?> context) {
		LivingEntity user = context.getUser();
		return super.isAbilityAvailable(context) && user.getMainHandItem().isEmpty() && user.getOffhandItem().isEmpty();
	}

	@Override
	protected void onHit(LivingEntity user, Entity target) {
		if (target instanceof LivingEntity living) {
			Vec3 look = user.getLookAngle();
			living.knockback(1.2, -look.x, -look.z);
			living.hurtMarked = true;
		}
	}
}
