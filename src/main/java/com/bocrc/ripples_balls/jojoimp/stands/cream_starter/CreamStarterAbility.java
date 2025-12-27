package com.bocrc.ripples_balls.jojoimp.stands.cream_starter;

import com.bocrc.ripples_balls.init.SteelComponents;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.item.component.CreamStarterData;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class CreamStarterAbility extends EntityActionAbility {


    public CreamStarterAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);

    }

    @Override
    public ConditionCheck checkConditions(Power<?> context) {
        LivingEntity user = context.getUser();
        if (user != null) {
            ItemStack cream = CreamStarterUtil.hasCreamStarterOnHand(user);
            if (!cream.isEmpty()) {
                CreamStarterData data = cream.get(SteelComponents.CREAM_STARTER);
                if (data != null) {
                    return data.getMeat() >= meatNeeded() ? ConditionCheck.POSITIVE : ConditionCheck.NEGATIVE;
                }
            }
        }
        return ConditionCheck.NEGATIVE;
    }


    public int meatNeeded() {
        return 0;
    }
}