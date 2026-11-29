package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.NailData;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.NailProjectile;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.network.chat.Component;

public class InfiniteRotationNailAbility extends TuskAbility {
    public InfiniteRotationNailAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, InfiniteRotationNail::new);
    }

    @Override
    public int requiredAct() {
        return 3;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if (ActDataStandEffect.get(StandPower.get(context.getUser())) == null || !ActDataStandEffect.get(StandPower.get(context.getUser())).infiniteRotationCharge) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.no_infinite_rotation"));
        }
        if (!context.getUser().getData(AddonDataAttachmentTypes.NAILS.get()).hasNailToShoot()) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.no_nails"));
        }
        return super.checkSpecificConditions(context);
    }


    public static class InfiniteRotationNail extends EntityActionInstance {
        public InfiniteRotationNail(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            if (!level().isClientSide()) {
                ActDataStandEffect actData = ActDataStandEffect.get(StandPower.get(getPowerUser()));
                if (actData == null || !actData.infiniteRotationCharge) return;
                NailProjectile nail = getPowerUser().getData(AddonDataAttachmentTypes.NAILS.get()).nailToShoot();
                if (nail == null) return;

                actData.infiniteRotationCharge = false;
                actData.resync();
                nail.infiniteRotation = true;
                nail.setSpinCharge(NailData.NAIL_MAX_SPIN_CHARGE);
                ShootNailAbility.ShootNail.shootFromFinger(getPowerUser(), nail, 1.5F, 0.0f);
                level().addFreshEntity(nail);
            }
        }
    }
}