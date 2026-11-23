package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class CoverItemInBloodAbility extends StandEntityAbility {
    public CoverItemInBloodAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, CoverItemInBloodAbility.CoverItemInBlood::new);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> power) {
        LivingEntity user = power.getUser();
        if (user.getHealth() >= user.getMaxHealth()
                && !(user instanceof Player player && player.getAbilities().invulnerable)) {
            return ConditionCheck.createNegative("full_health");
        }
        return super.checkSpecificConditions(power);
    }

    public static class CoverItemInBlood extends EntityActionInstance {
        public CoverItemInBlood(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            if (!level().isClientSide()) {
                ItemStack offHandItem = performer.getOffhandItem();
                if (!ItemTracking.isProbablyTracked(offHandItem)) {
                    ItemTracking.getItemTracking(level()).startTracking(offHandItem, (ServerLevel) level());
                }
                if (performer instanceof Player player) {
                    ItemTracking.getItemTracker(offHandItem, level()).setTrackedByPlayer(player);

                }
            }
        }
    }
}
