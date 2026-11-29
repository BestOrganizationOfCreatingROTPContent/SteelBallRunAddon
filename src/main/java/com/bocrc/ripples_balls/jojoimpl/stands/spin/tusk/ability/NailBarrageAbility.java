package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.WormholeEntity;
import com.github.standobyte.jojo.init.ModDamageTypes;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.util.functions.DamageUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;

public class NailBarrageAbility extends TuskAbility {
    public NailBarrageAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, NailBarrage::new);
        setButtonHoldPhase(ActionPhase.PERFORM);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 3);
    }

    @Override
    public boolean isNailAttack() {
        return true;
    }


    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        var suffix = "";
        var user = context.getUser();
        boolean noMain = !LivingBodyPartsData.hasHand(user, InteractionHand.MAIN_HAND);
        boolean noOff = !LivingBodyPartsData.hasHand(user, InteractionHand.OFF_HAND);
        if (noMain && noOff) {
            suffix = "_b";
        } else if (noMain || noOff) {
            HumanoidArm missing = noMain ? user.getMainArm() : user.getMainArm().getOpposite();
            suffix = missing == HumanoidArm.RIGHT ? "_r" : "_l";
        }
        if (!suffix.isEmpty()) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.no_arms" + suffix));
        } else if (!user.getData(AddonDataAttachmentTypes.NAILS.get()).hasNailToShoot()) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.no_nails"));
        }
        return super.checkSpecificConditions(context);
    }

    public static class NailBarrage extends EntityActionInstance {
        public NailBarrage(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {
            if (!level().isClientSide() && getPhase() == ActionPhase.PERFORM && getPhaseTick() >= 2 && (int) getPhaseTick() % 2 == 0) {
                level().playSound(null, getPowerUser().getX(), getPowerUser().getEyeY(), getPowerUser().getZ(),
                        AddonSoundEvents.TUSK_SCRATCH.get(), getPowerUser().getSoundSource(), 0.7F, 0.9F + getPowerUser().getRandom().nextFloat() * 0.3F);
                var targetFromAim = LivingComponentAction.getAim(performer).getTarget();
                if (targetFromAim.getType() == ActionTarget.TargetType.ENTITY && !targetFromAim.isEmpty(level())
                        && targetFromAim.getMainEntity() != getPowerUser()
                        && targetFromAim.getMainEntity().distanceToSqr(getPowerUser()) <= 20.25) {
                    Entity target = LivingComponentAction.getAim(performer).getTarget().getMainEntity();
                    target.invulnerableTime = 0;
                    // closed beta: cast the source to DamageSourceModified to stop hurt sound / camera shake spam
                    // jojo_ripples$setNoHurtSound(true), jojo_ripples$setNoFlinchModelAnim(true), jojo_ripples$setCameraTiltMultiplier(...)
                    target.hurt(new DamageSource(DamageUtil.type(level(), ModDamageTypes.STAND_ATTACK), getPowerUser()), 1f);
                }
            }
        }

        @Override
        public void onButtonStopHold() {
            if (getPhase() != ActionPhase.RECOVERY) {
                setPhaseStart(ActionPhase.RECOVERY);
                syncPhaseChanges();
            }
        }
    }
}
