package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

public class SpinActionAbility extends EntityActionAbility {
    public SpinActionAbility(AbilityType<?> abilityType, AbilityId abilityId, Function<EntityActionType, ? extends EntityActionInstance> createActionObj) {
        super(abilityType, abilityId, createActionObj);
    }
    protected boolean requireSteelBall(){
        return false;
    }
    @Override
    public ConditionCheck checkConditions(Power<?> context) {
        ItemStack mainHandtem = context.getUser().getMainHandItem();
        ItemStack offHandItem = context.getUser().getOffhandItem();
        if (mainHandtem.getItem() instanceof SteelBallItem || offHandItem.getItem() instanceof SteelBallItem || !requireSteelBall()){
            return ConditionCheck.POSITIVE;
        }
        return ConditionCheck.NEGATIVE;
    }
}
