package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability;

import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.StandUtil;
import com.github.standobyte.jojoimpl.stands._entitybase.StandEntityManualControlToggle;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

public class ActSelectAbility extends TuskAbility {
    private final int act;
    public ActSelectAbility(AbilityType<?> abilityType, AbilityId abilityId, int act) {
        super(abilityType, abilityId, (type) -> new SelectAct(type, act));
        this.act = act;
    }

    public int getAct() {
        return act;
    }

    @Override
    public boolean isAbilityAvailable(Power<?> context) {
        return super.isAbilityAvailable(context) && act <= ((ActedStandType) context.getPowerType()).getMaxAct();
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        LivingEntity user = context.getUser();
        if (user == null) return ConditionCheck.NEGATIVE;
        if (!ActDataStandEffect.canChangeAct(StandPower.get(user))) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.need_spin"));
        }
        if (act > ActDataStandEffect.maxUnlockedAct(StandPower.get(user))) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.act_locked"));
        }
        return super.checkSpecificConditions(context);
    }

    public static class SelectAct extends EntityActionInstance {
        private final int act;
        public SelectAct(EntityActionType ability, int act) {
            super(ability);
            this.act = act;
        }

        @Override
        public void actionPerformStart() {
            ActDataStandEffect actData = ActDataStandEffect.get(StandPower.get(getPowerUser()));
            if (actData != null && act <= actData.getMaxUnlockedAct()) {
                actData.setCurrentAct(act);
                actData.resync();
                if (act != 3 && StandUtil.getSummonedStand(getPowerUser()) != null && StandUtil.getSummonedStand(getPowerUser()).isManuallyControlled()) {
                    StandEntityManualControlToggle.off(level(), StandUtil.getSummonedStand(getPowerUser()), false);
                }
            }
        }
    }
}
