package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability;

import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;

public class Act4ModeAbility extends TuskAbility {
    public Act4ModeAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, Act4Mode::new);
    }

    @Override
    public int requiredAct() {
        return 3;
    }

    @Override
    public String getSpriteName(Power<?> context) {
        return context.getUser() != null && isAct4ShootMode(context.getUser()) ? "act4_shoot" : "act4_fight";
    }

    public static class Act4Mode extends EntityActionInstance {
        public Act4Mode(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            if (level().isClientSide()) return;
            ActDataStandEffect actData = ActDataStandEffect.get(StandPower.get(getPowerUser()));
            if (actData == null) return;

            actData.act4ShootMode = !actData.act4ShootMode;
            actData.resync();

            EntityActionInstance userAction = LivingComponentAction.getCurEntityAction(getPowerUser());
            if (userAction != null && userAction.ability instanceof TuskAbility) {
                userAction.forceStop();
                userAction.syncPhaseChanges();
            }
        }
    }
}
