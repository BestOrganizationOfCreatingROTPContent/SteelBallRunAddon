package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.powersystem.standpower.type.TuskPowerType;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.network.chat.Component;

public class CreateWormholeAbility extends TuskAbility {
    public CreateWormholeAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, CreateWormhole::new);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 5);
    }

    @Override
    public int requiredAct() {
        return 2;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if (!TuskPowerType.hasSpin(context.getUser())) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.need_spin"));
        }
        if (!context.getUser().getData(AddonDataAttachmentTypes.NAILS.get()).hasNailToShoot()) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.no_nails"));
        }
        return super.checkSpecificConditions(context);
    }

    public static class CreateWormhole extends EntityActionInstance {
        public CreateWormhole(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            getPowerUser().getData(AddonDataAttachmentTypes.NAILS.get()).chargeNextWithGoldenRatio(1);
            ShootNailAbility.ShootNail.shoot(getPowerUser());
        }
    }
}
