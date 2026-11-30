package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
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

public class NailScratchAbility extends TuskAbility {
    public NailScratchAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, NailScratch::new);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 7);
    }

    @Override
    public boolean isNailAttack() {
        return true;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if (!context.getUser().getData(AddonDataAttachmentTypes.NAILS.get()).hasNailToShoot()) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.no_nails"));
        }
        return super.checkSpecificConditions(context);
    }

    public static class NailScratch extends EntityActionInstance {
        public NailScratch(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            getPowerUser().swing(InteractionHand.MAIN_HAND, true);
            if (!level().isClientSide()) {
                level().playSound(null, getPowerUser().getX(), getPowerUser().getEyeY(), getPowerUser().getZ(),
                        AddonSoundEvents.TUSK_SCRATCH.get(), getPowerUser().getSoundSource(), 1, 0.9F + getPowerUser().getRandom().nextFloat() * 0.2F);
                var targetFromAim = LivingComponentAction.getAim(performer).getTarget();
                if (targetFromAim.getType() == ActionTarget.TargetType.ENTITY && !targetFromAim.isEmpty(level())
                        && targetFromAim.getMainEntity() != getPowerUser()
                        && targetFromAim.getMainEntity().distanceToSqr(getPowerUser()) <= 20.25) {
                    Entity target = targetFromAim.getMainEntity();
                    target.invulnerableTime = 0;
                    target.hurt(new DamageSource(DamageUtil.type(level(), ModDamageTypes.STAND_ATTACK), getPowerUser()), 2.0F);
                }
            }
        }
    }

}
