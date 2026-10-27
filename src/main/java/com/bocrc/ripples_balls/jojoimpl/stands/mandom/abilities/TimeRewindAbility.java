package com.bocrc.ripples_balls.jojoimpl.stands.mandom.abilities;

import com.bocrc.ripples_balls.init.AddonAchievements;
import com.bocrc.ripples_balls.jojoimpl.stands.mandom.data.RewindContext;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

public class TimeRewindAbility extends EntityActionAbility {
    public TimeRewindAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
        this.usageGroup = AbilityUsageGroup.UTILITY;
    }

    @Override
    public EntityActionInstance createActionObj() {
        return new TimeRewindAction(this);
    }

    public static class TimeRewindAction extends EntityActionInstance {
        private boolean rewound; // past simple

        public TimeRewindAction(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {
            if (rewound || !(level() instanceof ServerLevel serverLevel)) {
                return;
            }

            rewound = true;
            Entity powerUser = getPowerUser();
            RewindContext.get(serverLevel).rewind(serverLevel, powerUser);
            AddonAchievements.grant(powerUser, "first_rewind");
        }
    }
}