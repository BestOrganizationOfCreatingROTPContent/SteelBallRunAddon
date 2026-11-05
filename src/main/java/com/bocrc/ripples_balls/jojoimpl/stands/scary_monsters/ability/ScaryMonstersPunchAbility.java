package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability;

import javax.annotation.Nullable;

import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;

public class ScaryMonstersPunchAbility extends EntityActionAbility {
	public boolean fullForm;
	public float damage;
	public double reach;

	public ScaryMonstersPunchAbility(AbilityType<?> abilityType, AbilityId abilityId, boolean fullForm, float damage, double reach) {
		super(abilityType, abilityId, Punch::new);
		this.fullForm = fullForm;
		this.damage = damage;
		this.reach = reach;
		setDefaultPhaseLength(ActionPhase.WINDUP, 1);
		setDefaultPhaseLength(ActionPhase.PERFORM, 1);
		setDefaultPhaseLength(ActionPhase.RECOVERY, fullForm ? 8 : 6);
	}

	@Override
	public boolean isAbilityAvailable(Power<?> context) {
		return super.isAbilityAvailable(context) && ScaryMonstersPlaceholderAbility.isInForm(context, fullForm);
	}

	public static class Punch extends EntityActionInstance {
		public Punch(EntityActionType ability) {
			super(ability);
		}

		@Override
		public void actionPerformStart() {
			if (level().isClientSide()) return;
			ScaryMonstersPunchAbility punch = (ScaryMonstersPunchAbility) ability;
			performer.swing(InteractionHand.MAIN_HAND, true);
			hit(performer, punch.damage, punch.reach, false);
		}
	}


	public static void hit(LivingEntity user, float damage, double reach, boolean ignoreInvulTicks) {
		Entity target = findTarget(user, reach);
		if (target == null) return;

		if (ignoreInvulTicks) {
			target.invulnerableTime = 0;
		}
		DamageSource source = user instanceof Player player ? user.damageSources().playerAttack(player) : user.damageSources().mobAttack(user);
		target.hurt(source, damage);
	}

	@Nullable
	public static Entity findTarget(LivingEntity user, double reach) {
		Vec3 eyePos = user.getEyePosition();
		Vec3 reachVec = user.getLookAngle().scale(reach);
		AABB searchBox = user.getBoundingBox().expandTowards(reachVec).inflate(1);
		EntityHitResult hit = ProjectileUtil.getEntityHitResult(user, eyePos, eyePos.add(reachVec), searchBox,
				entity -> entity.isPickable() && !entity.isSpectator() && !entity.is(user)
						&& !(entity instanceof PartEntity<?> part && part.getParent() == user)
						&& !user.hasPassenger(entity) && entity != user.getVehicle(),
				reach * reach);
		return hit != null ? hit.getEntity() : null;
	}
}
