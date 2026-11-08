package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability;

import javax.annotation.Nullable;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
	public float minionDamage;

	public ScaryMonstersPunchAbility(AbilityType<?> abilityType, AbilityId abilityId, boolean fullForm, float damage, double reach, float minionDamage) {
		super(abilityType, abilityId, Punch::new);
		this.fullForm = fullForm;
		this.damage = damage;
		this.reach = reach;
		this.minionDamage = minionDamage;
		setDefaultPhaseLength(ActionPhase.WINDUP, fullForm ? 3 : 1);
		setDefaultPhaseLength(ActionPhase.PERFORM, 1);
		setDefaultPhaseLength(ActionPhase.RECOVERY, fullForm ? 8 : 6);
	}

	@Override
	public boolean isAbilityAvailable(Power<?> context) {
		return super.isAbilityAvailable(context) && ScaryMonstersPlaceholderAbility.isInForm(context, fullForm);
	}

	protected boolean swingsArm() {
		return !fullForm;
	}

	protected void onHit(LivingEntity user, Entity target) {}

	public static class Punch extends EntityActionInstance {
		private int _targetId = -1;

		public Punch(EntityActionType ability) {
			super(ability);
		}

		@Override
		public void extraClientInput(FriendlyByteBuf input) {
			if (input.readableBytes() >= 4) _targetId = input.readInt();
		}

		@Override
		public void actionPerformStart() {
			if (level().isClientSide()) return;
			ScaryMonstersPunchAbility punch = (ScaryMonstersPunchAbility) ability;
			if (punch.swingsArm()) {
				performer.swing(InteractionHand.MAIN_HAND, true);
			}
			Entity hitEntity = hit(performer, _targetId >= 0 ? level().getEntity(_targetId) : null, punch.damage, punch.minionDamage, punch.reach, false);
			if (hitEntity != null){
				punch.onHit(performer, hitEntity);
			}
		}
	}


	@Nullable
	public static Entity hit(LivingEntity user, @Nullable Entity target, float damage, float minionDamage, double reach, boolean ignoreInvulTicks) {
		double userReach = reach(user, reach);
		if (target == null || !target.isAlive() || user.distanceTo(target) - (target.getBbWidth() + user.getBbWidth()) / 2 > userReach) {
			target = findTarget(user, userReach);
		}
		if (target == null) return null;

		if (ignoreInvulTicks) {
			target.invulnerableTime = 0;
		}
		return hurt(user, target, user instanceof ScaryMonstersMinion ? (float) user.getAttributeValue(Attributes.ATTACK_DAMAGE) * minionDamage : damage) ? target : null;
	}

	public static boolean hurt(LivingEntity user, Entity target, float damage) {
		DamageSource source = user instanceof Player player ? user.damageSources().playerAttack(player) : user.damageSources().mobAttack(user);
		if (!target.hurt(source, damage)) return false;
		if (target instanceof LivingEntity living) {
			user.setLastHurtMob(living);
			if (user instanceof ScaryMonstersMinion minion){
				minion.getSource().hitTarget(minion, living);
			}
		}
		return true;
	}

	public static double reach(LivingEntity user, double reach) {
		return user instanceof ScaryMonstersMinion ? reach * user.getScale() / 3 : reach;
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
