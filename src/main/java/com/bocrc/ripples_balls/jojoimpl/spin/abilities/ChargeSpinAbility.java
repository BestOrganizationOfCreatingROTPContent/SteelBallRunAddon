package com.bocrc.ripples_balls.jojoimpl.spin.abilities;

import com.bocrc.ripples_balls.init.AddonItemDataComponents;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.SpinData;
import com.bocrc.ripples_balls.jojoimpl.spin.SpinPowerType;
import com.github.standobyte.jojo.powersystem.PowerData;
import com.github.standobyte.jojo.powersystem.PowerType;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPowerType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public class ChargeSpinAbility extends EntityActionAbility {
    public ChargeSpinAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ChargeSpin::new);
    }

    public static class ChargeSpin extends EntityActionInstance {
        public ChargeSpin(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {
            super.actionTick();
            if (performer != null && PlayerPower.get(performer) != null && PlayerPower.get(performer).getPowerType() == AddonPlayerPowers.SPIN.get()) {
                SpinData spin = (SpinData) PlayerPower.get(performer).getPowerTypeData(AddonPlayerPowers.SPIN.get());
                ItemStack mainHandBall = performer.getItemInHand(InteractionHand.MAIN_HAND);
                ItemStack offHandBall = performer.getItemInHand(InteractionHand.OFF_HAND);
                ItemSpinCharge mainHandBallSpinCharge = mainHandBall.get(AddonItemDataComponents.SPIN_CHARGE.get());
                ItemSpinCharge offHandBallSpinCharge = offHandBall.get(AddonItemDataComponents.SPIN_CHARGE.get());
                if (mainHandBallSpinCharge != null && mainHandBallSpinCharge.canCharge()) mainHandBallSpinCharge.consumeSpinCharge(-0.5F);
                if (offHandBallSpinCharge != null && offHandBallSpinCharge.canCharge()) offHandBallSpinCharge.consumeSpinCharge(-0.5F);
                if (!(mainHandBallSpinCharge != null && mainHandBallSpinCharge.canCharge()) || !(offHandBallSpinCharge != null && offHandBallSpinCharge.canCharge())) spin.consumeBodySpin(-0.5F);
            }
        }
    }
}
