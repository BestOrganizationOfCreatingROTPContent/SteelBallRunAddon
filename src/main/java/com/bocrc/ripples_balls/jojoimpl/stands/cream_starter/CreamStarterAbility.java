package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter;

import com.bocrc.ripples_balls.client.entityanim._animbase.FirstPersonParts;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.CreamStarterData;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

public class CreamStarterAbility extends EntityActionAbility implements FirstPersonParts {


    public CreamStarterAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);

    }

    public CreamStarterAbility (AbilityType<?> abilityType, AbilityId abilityId,
                         Function<EntityActionType, ? extends EntityActionInstance> createActionObj){
        super(abilityType, abilityId, createActionObj);

    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        LivingEntity user = context.getUser();
        if (user != null) {
            ItemStack cream = CreamStarterUtil.hasCreamStarterOnHand(user);
            if (!cream.isEmpty()) {
                CreamStarterData data = cream.get(AddonItemComponents.CREAM_STARTER);
                if(meatNeeded() <= 0){
                    return ConditionCheck.POSITIVE;
                }
                return data.getMeat() >= meatNeeded() ? ConditionCheck.POSITIVE : ConditionCheck.NEGATIVE;
            }
        }
        return ConditionCheck.NEGATIVE;
    }

    @Override
    public ActionAnimIdentifier getEntityAnim(EntityActionInstance action) {
        if(action.getPowerUser() instanceof LivingEntity livingEntity && CreamStarterUtil.isLeft(livingEntity)){
            return ActionAnimIdentifier.getOrCreate(abilityId.nameInMoveset().concat("_l"),false);
        }
        return super.getEntityAnim(action);
    }

    public int meatNeeded() {
        return 0;
    }
}
