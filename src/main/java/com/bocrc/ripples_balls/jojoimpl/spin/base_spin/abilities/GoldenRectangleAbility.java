package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.world.item.ItemStack;

public class GoldenRectangleAbility extends SpinActionAbility {
    public GoldenRectangleAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, GoldenRectangleAbility.GoldenRectangle::new);
    }

    @Override
    protected boolean requireSteelBall() {
        return true;
    }

    public static class GoldenRectangle extends EntityActionInstance {
        public GoldenRectangle(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {

            ItemStack mainHandItem = performer.getMainHandItem();
            ItemStack offHandItem = performer.getOffhandItem();
            if (mainHandItem.getItem() instanceof SteelBallItem){
                ItemSpinCharge spinCharge = mainHandItem.get(AddonItemComponents.SPIN_CHARGE.get());
                if (spinCharge != null) spinCharge.setGoldenRectangle(true);
            }
            else if (offHandItem.getItem() instanceof SteelBallItem) {
                ItemSpinCharge spinCharge = offHandItem.get(AddonItemComponents.SPIN_CHARGE.get());
                if (spinCharge != null) spinCharge.setGoldenRectangle(true);
            }
        }
    }
}
