package com.bocrc.ripples_balls.jojoimpl.body_parts;

import javax.annotation.Nullable;

import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandOffsetFromUser;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.subsystems.target.AimingEntity;
import com.github.standobyte.jojo.subsystems.target.HitResultUtil;
import com.github.standobyte.jojoimpl.stands._entitybase.StandEntityPunchAbility;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

// TODO delete
public class ZipUnzipAbility extends StandEntityAbility {
	public ZipUnzipAbility(AbilityType<?> abilityType, AbilityId abilityId) {
		super(abilityType, abilityId, ZipUnzipAction::new);
		setDefaultPhaseLength(ActionPhase.WINDUP, 4);
		setDefaultPhaseLength(ActionPhase.PERFORM, 2);
		setDefaultPhaseLength(ActionPhase.RECOVERY, 6);
	}

	public static class ZipUnzipAction extends EntityActionInstance {

		public ZipUnzipAction(EntityActionType ability) {
			super(ability);
		}

		@Override
		public void onActionSet(EntityActionInstance prevAction) {
			setStandOffset(0, 1.5, StandOffsetFromUser.Rotations.HEAD_XY, false);
			aimAs = AimingEntity.STAND;
		}

		@Override
		public void actionPerformStart() {
			Level level = level();
			if (level.isClientSide() || !(performer instanceof StandEntity standEntity)) return;
			LivingEntity user = standEntity.getUser();
			if (user == null) return;

			ActionTarget target = user.isShiftKeyDown() ? ActionTarget.EMPTY : HitResultUtil.clipEntityLook(standEntity,
					entity -> !entity.is(user) && StandEntityPunchAbility.canStandHit(standEntity, entity), 0);
			Entity targetEntity = target.getType() == ActionTarget.TargetType.ENTITY ? target.getMainEntity() : null;

			if (targetEntity instanceof SeveredPartEntity part) {
				part.reattach();
			}
			else if (targetEntity instanceof LivingEntity targetLiving) {
				BodyPartType partType = choosePart(targetLiving, target.getClipPos().orElse(targetLiving.getEyePosition()));
				if (partType == null) return;

				SeveredPartEntity part = LivingBodyPartsData.get(targetLiving).detach(partType, true, true);
				if (part != null) {
					Vec3 look = standEntity.getLookAngle();
					part.setDeltaMovement(look.x * 0.45, 0.3, look.z * 0.45);
					part.hasImpulse = true;
				}
				level.playSound(null, targetLiving.getX(), targetLiving.getY(), targetLiving.getZ(),
						SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 1.2F, 0.8F);
			}
			else if (targetEntity == null) {
				LivingBodyPartsData.get(user).recallParts();
				level.playSound(null, user.getX(), user.getY(), user.getZ(),
						SoundEvents.ARMOR_EQUIP_GENERIC.value(), SoundSource.PLAYERS, 1, 1.2F);
			}
		}

		@Nullable
		private static BodyPartType choosePart(LivingEntity target, Vec3 hitPos) {
			double height = target.getBbHeight();
			double relY = height > 0 ? (hitPos.y - target.getY()) / height : 0.5;

			BodyPartType[] order;
			if (relY > 0.7) {
				order = new BodyPartType[] { BodyPartType.HEAD };
			}
			else if (relY < 0.35) {
				order = new BodyPartType[] { BodyPartType.LEFT_LEG, BodyPartType.RIGHT_LEG };
			}
			else {
				order = new BodyPartType[] { BodyPartType.RIGHT_ARM, BodyPartType.LEFT_ARM };
			}
			for (BodyPartType type : order) {
				if (LivingBodyPartsData.canDetach(target, type)) return type;
			}
			for (BodyPartType type : BodyPartType.values()) {
				if (LivingBodyPartsData.canDetach(target, type)) return type;
			}
			return null;
		}
	}
}
