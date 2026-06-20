package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItemDataComponents;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.NailData;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public class ChargeSpinAbility extends SpinActionAbility {
    public ChargeSpinAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ChargeSpin::new);
        setButtonHoldPhase(ActionPhase.PERFORM);
    }

    @Override
    protected boolean requireSteelBall() {
        return false;
    }

    public static class ChargeSpin extends EntityActionInstance {
        public ChargeSpin(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {
            if (performer != null && PlayerPower.get(performer) != null && PlayerPower.get(performer).getPowerType() == AddonPlayerPowers.SPIN.get()) {
                // Charge steel balls
                SpinData spin = PlayerPower.getPowerData(getPowerUser(), AddonPlayerPowers.SPIN).orElse(null);
                ItemStack mainHandBall = performer.getItemInHand(InteractionHand.MAIN_HAND);
                ItemStack offHandBall = performer.getItemInHand(InteractionHand.OFF_HAND);
                ItemSpinCharge mainHandBallSpinCharge = getOrCreateStackSpinCharge(mainHandBall);
                ItemSpinCharge offHandBallSpinCharge = getOrCreateStackSpinCharge(offHandBall);
                if (mainHandBallSpinCharge != null && mainHandBallSpinCharge.canCharge()){
                    mainHandBallSpinCharge.consumeSpinCharge(-0.5F);
                }
                if (offHandBallSpinCharge != null && offHandBallSpinCharge.canCharge()){
                    offHandBallSpinCharge.consumeSpinCharge(-0.5F);
                }
                if (!(mainHandBallSpinCharge != null && mainHandBallSpinCharge.canCharge()) || !(offHandBallSpinCharge != null && offHandBallSpinCharge.canCharge())) spin.consumeBodySpin(-0.5F);
                // Charge Tusk nails
                NailData nails = getPowerUser().getData(AddonDataAttachmentTypes.NAILS.get());
                for (NailData.Nail nail : nails.getNails()){
                    if (nail.getSpinCharge() < NailData.NAIL_MAX_SPIN_CHARGE){
                        nail.consumeSpinCharge(-1);
                        break;
                    }
                }
            }
        }

        private ItemSpinCharge getOrCreateStackSpinCharge(ItemStack stack){
            ItemSpinCharge stackSpinCharge = stack.get(AddonItemDataComponents.SPIN_CHARGE.get());
            if (stackSpinCharge == null && stack.getCount() == 1) {
                stack.set(AddonItemDataComponents.SPIN_CHARGE.get(), new ItemSpinCharge());
            }
            return stack.get(AddonItemDataComponents.SPIN_CHARGE.get());
        }

        @Override
        public void onButtonStopHold() {
            if (getPhase() != ActionPhase.RECOVERY) {
                setPhaseStart(ActionPhase.RECOVERY);
                syncPhaseChanges();
            }
        }
    }
}
