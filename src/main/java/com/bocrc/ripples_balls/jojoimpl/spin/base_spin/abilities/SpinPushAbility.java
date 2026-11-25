package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.SpinRotatedCustomEffect;
import com.github.standobyte.jojo.powersystem.PowerData;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public class SpinPushAbility extends SpinActionAbility {
    public SpinPushAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, SpinPushAbility.SpinPush::new);
        cooldown = 60;
        setDefaultPhaseLength(ActionPhase.WINDUP, 4);
        setDefaultPhaseLength(ActionPhase.PERFORM, 2);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 20);
    }

    @Override
    public ActionAnimIdentifier getEntityAnim(EntityActionInstance action) {
        LivingEntity user = action.getPowerUser();
        if (user == null) return super.getEntityAnim(action);
        return sideAnim(user.getMainArm() == HumanoidArm.RIGHT);
    }

    public static class SpinPush extends SpinAction {
        public SpinPush(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            if (level().isClientSide()) return;

            ActionTarget aimTarget;
            if (performer instanceof Player) {
                aimTarget = LivingComponentAction.getAim(performer).getTarget();
            } else if (performer instanceof Mob mob) {
                if (mob.getTarget() == null || mob.distanceToSqr(mob.getTarget()) > 4 * 4) return;
                aimTarget = new ActionTarget(mob.getTarget());
            } else {
                return;
            }
            if (aimTarget.getType() == ActionTarget.TargetType.ENTITY) {
                Entity target = aimTarget.getEntity();
                if (target instanceof LivingEntity livingTarget) {
                    if (livingTarget.isPassenger()) livingTarget.stopRiding();
                    livingTarget.knockback(2.0D, performer.getX() - livingTarget.getX(), performer.getZ() - livingTarget.getZ());
                    livingTarget.hurtMarked = true;
                    ((SpinActionAbility) this.ability).gainSpinMastery(performer, 2f);
                    PlayerPower power = PlayerPower.get(getPowerUser());
                    if (power == null || power.getPowerType() != AddonPlayerPowers.SPIN.get()) return;

                    PowerData spinData = power.getCurTypeData();
                    if (spinData != null && spinData.isSkillUnlocked("spin_rotate_enemy")) {
                        SpinRotatedCustomEffect.spinRotate(livingTarget, livingTarget.getYRot() + 90 + livingTarget.getRandom().nextFloat() * 180);
                    }
                }
            }
        }
    }
}
