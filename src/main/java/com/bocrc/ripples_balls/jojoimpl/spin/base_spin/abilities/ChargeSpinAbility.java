package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.NailData;
import com.bocrc.ripples_balls.network.toClient.AnimIDPacket;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

public class ChargeSpinAbility extends SpinActionAbility {
    public ChargeSpinAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ChargeSpin::new);
        usageGroup = AbilityUsageGroup.SPECIAL;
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
                boolean rightHanded = performer.getMainArm() == HumanoidArm.RIGHT;
                SpinData spin = PlayerPower.getPowerData(getPowerUser(), AddonPlayerPowers.SPIN).orElse(null);
                ItemStack mainHandBall = performer.getItemInHand(InteractionHand.MAIN_HAND);
                ItemStack offHandBall = performer.getItemInHand(InteractionHand.OFF_HAND);
                ItemSpinCharge mainHandBallSpinCharge = getOrCreateStackSpinCharge(mainHandBall);
                ItemSpinCharge offHandBallSpinCharge = getOrCreateStackSpinCharge(offHandBall);
                if(!level().isClientSide){
                    if((mainHandBallSpinCharge != null && mainHandBallSpinCharge.canCharge()) && (offHandBallSpinCharge != null &&offHandBallSpinCharge.canCharge())){
                        PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer,new AnimIDPacket(performer.getId(),3));
                    } else if (mainHandBallSpinCharge != null && mainHandBallSpinCharge.canCharge()) {
                        int animID = rightHanded? 1:2;
                        PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer,new AnimIDPacket(performer.getId(),animID));
                    } else if (offHandBallSpinCharge != null && offHandBallSpinCharge.canCharge()) {
                        int animID = rightHanded? 2:1;
                        PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer,new AnimIDPacket(performer.getId(),animID));
                    }
                }
                
                if (mainHandBallSpinCharge != null && mainHandBallSpinCharge.canCharge()){
                    mainHandBallSpinCharge.consumeSpinCharge(-0.5F);
                }
                if (offHandBallSpinCharge != null && offHandBallSpinCharge.canCharge()){
                    offHandBallSpinCharge.consumeSpinCharge(-0.5F);
                }
                if (!(mainHandBallSpinCharge != null && mainHandBallSpinCharge.canCharge()) || !(offHandBallSpinCharge != null && offHandBallSpinCharge.canCharge())) spin.consumeBodySpin(-0.5F);
                // Charge Tusk nails
                //Zeml Here, may it should be another class, for the animations
                NailData nails = getPowerUser().getData(AddonDataAttachmentTypes.NAILS.get());
                for (NailData.Nail nail : nails.getNails()){
                    if (nail.getSpinCharge() < NailData.NAIL_MAX_SPIN_CHARGE){
                        nail.consumeSpinCharge(-1);
                        break;
                    }
                }
            }
            if(getActionTicksLeft() == 0){
                if(!level().isClientSide){
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer,new AnimIDPacket(performer.getId(),0));
                }
            }
        }

        private ItemSpinCharge getOrCreateStackSpinCharge(ItemStack stack){
            ItemSpinCharge stackSpinCharge = stack.get(AddonItemComponents.SPIN_CHARGE.get());
            if (stackSpinCharge == null && stack.getCount() == 1) {
                stack.set(AddonItemComponents.SPIN_CHARGE.get(), new ItemSpinCharge());
            }
            return stack.get(AddonItemComponents.SPIN_CHARGE.get());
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
