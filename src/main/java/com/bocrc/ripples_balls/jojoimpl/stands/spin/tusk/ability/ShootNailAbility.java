package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability;

import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.NailProjectile;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.WormholeEntity;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.powersystem.standpower.type.TuskPowerType;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class ShootNailAbility extends TuskAbility {
    public ShootNailAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ShootNail::new);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 5);
    }

    @Override
    public boolean isNailAttack() {
        return true;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        WormholeEntity arm = WormholeEntity.armOf(context.getUser());
        if (arm != null && arm.getArmNails() <= 0) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.no_nails_through_wormhole"));
        }
        if (!context.getUser().getData(AddonDataAttachmentTypes.NAILS.get()).hasNailToShoot()) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.no_nails"));
        }
        return super.checkSpecificConditions(context);
    }

    public static class ShootNail extends EntityActionInstance {
        public ShootNail(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            shoot(getPowerUser());
            StandPower.addExp(getPowerUser(), 0.5f);
        }

        public static void shoot(LivingEntity user) {
            NailProjectile nail = user.getData(AddonDataAttachmentTypes.NAILS.get()).nailToShoot();
            if (user.level().isClientSide() || nail == null) return;
            WormholeEntity arm = WormholeEntity.armOf(user);
            if (arm != null) {
                arm.useArmNail();
                Vec3 aimAt = WormholeEntity.aimPoint(user, 64);
                Vec3 from = arm.position().add(arm.armDirection().scale(0.8));
                nail.setPos(from);
                nail.shoot(aimAt.x - from.x, aimAt.y - from.y, aimAt.z - from.z, 1, 0);
            } else {
                int act = ActDataStandEffect.currentAct(StandPower.get(user));
                shootFromFinger(user, nail, 1, act == 0 ? 2 : act == 1 ? 1F : .5F);
            }
            user.level().addFreshEntity(nail);
            user.level().playSound(null, user.getX(), user.getEyeY(), user.getZ(),
                    AddonSoundEvents.TUSK_SHOT.get(), user.getSoundSource(), 1, 0.95F + user.getRandom().nextFloat() * 0.1F);
        }

        public static void shootFromFinger(LivingEntity user, NailProjectile nail, float velocity, float inaccuracy) {
            boolean offHand = user.getData(AddonDataAttachmentTypes.NAILS.get()).lastShotFromOffHand;
            Vec3 eye = user.getEyePosition();
            Vec3 look = user.getLookAngle();
            Vec3 right = Vec3.directionFromRotation(0, user.getYRot() + 90);
            Vec3 up = right.cross(look);
            double side = (user.getMainArm() == HumanoidArm.LEFT) != offHand ? -0.33 : 0.33;
            Vec3 finger = eye.add(right.scale(side * user.getScale())).add(up.scale(-0.33 * user.getScale())).add(look.scale(0.7 * user.getScale()));

            Vec3 aimAt = WormholeEntity.aimPoint(user, 64);
            Vec3 from = eye.distanceTo(aimAt) <= eye.distanceTo(finger) + 0.5 ? eye : finger;
            Vec3 dir = aimAt.subtract(from);
            nail.setPos(from.subtract(0, nail.getBbHeight() / 2, 0));
            nail.shoot(dir.x, dir.y, dir.z, velocity, inaccuracy);
        }
    }
}
