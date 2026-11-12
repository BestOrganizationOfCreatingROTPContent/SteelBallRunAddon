package com.bocrc.ripples_balls.jojoimpl.stands.mandom.abilities;

import com.bocrc.ripples_balls.init.AddonAchievements;
import com.bocrc.ripples_balls.jojoimpl.stands.mandom.data.RewindContext;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.ability.condition.AbilityUsageContext;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.ability.cooldown.AbilityCooldownTracker;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.server.level.ServerLevel;

public class TimeRewindAbility extends EntityActionAbility {
    public TimeRewindAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
        this.usageGroup = AbilityUsageGroup.UTILITY;
    }

    @Override
    public EntityActionInstance createActionObj() {
        return new TimeRewindAction(this);
    }

    @Override
    public ConditionCheck checkConditions(AbilityUsageContext context) {
        if (!(context.power instanceof StandPower stand) || !stand.isSummoned()) return ConditionCheck.NEGATIVE;
        return super.checkConditions(context);
    }

    public static class TimeRewindAction extends EntityActionInstance {
        private boolean rewound; // past simple

        public TimeRewindAction(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {
            if (!rewound && !level().isClientSide) {
                rewound = true;
                if (RewindContext.get((ServerLevel) level()).rewind((ServerLevel) level(), getPowerUser())) {
                    AbilityCooldownTracker.setCooldown(getPowerUser(), ability.getAbilityId(), 120);
                    AddonAchievements.grant(getPowerUser(), "first_rewind");
                }
            }
        }
    }
}