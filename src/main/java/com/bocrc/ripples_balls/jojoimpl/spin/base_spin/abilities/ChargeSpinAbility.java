package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.bocrc.ripples_balls.network.toClient.AnimIDPacket;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.v1_21_4_stuff.missingmethods.ARGB;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.FastColor;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class ChargeSpinAbility extends SpinActionAbility {
    public ChargeSpinAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ChargeSpin::new);
        usageGroup = AbilityUsageGroup.SPECIAL;
        setButtonHoldPhase(ActionPhase.PERFORM);
    }


    @Override
    public void renderAbilityIcon(Power<?> context, GuiGraphics guiGraphics, TextureAtlasSprite sprite, float x, float y, int color) {
        LivingEntity user = context.getUser();
        int alpha = FastColor.ARGB32.alpha(color);
        if (checkSpecificConditions(context) == ConditionCheck.POSITIVE) {
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack itemToThrow = user.getItemInHand(hand);
                if (!itemToThrow.isEmpty()) {
                    guiGraphics.renderItem(itemToThrow, (int) x, (int) y, 0, 20);
                    break;
                }
            }
        }
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0, 0, 250);
        super.renderAbilityIcon(context, guiGraphics, sprite, x, y, color);
        guiGraphics.pose().popPose();
    }



    @Override
    public String getSpriteName(Power<?> context) {

        LivingEntity user = context.getUser();
        if(checkSpecificConditions(context) == ConditionCheck.POSITIVE){
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack itemToThrow = user.getItemInHand(hand);
                if(!itemToThrow.isEmpty()){
                    if(itemToThrow.getItem() instanceof SteelBallItem){
                        return spriteName.concat("_a");
                    }else {
                        return spriteName.concat("_b");
                    }
                }
            }
        }
        return super.getSpriteName(context);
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
                if (!level().isClientSide) {
                    if ((mainHandBallSpinCharge != null && mainHandBallSpinCharge.canCharge()) && (offHandBallSpinCharge != null &&offHandBallSpinCharge.canCharge())) {
                        PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer, new AnimIDPacket(performer.getId(), 3));
                    } else if (mainHandBallSpinCharge != null && mainHandBallSpinCharge.canCharge()) {
                        int animID = rightHanded ? 1 : 2;
                        PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer, new AnimIDPacket(performer.getId(), animID));
                    } else if (offHandBallSpinCharge != null && offHandBallSpinCharge.canCharge()) {
                        int animID = rightHanded ? 2 : 1;
                        PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer, new AnimIDPacket(performer.getId(), animID));
                    }
                }

                if (mainHandBallSpinCharge != null && mainHandBallSpinCharge.canCharge()) {
                    mainHandBallSpinCharge.consumeSpinCharge(-0.5F);
                }
                if (offHandBallSpinCharge != null && offHandBallSpinCharge.canCharge()) {
                    offHandBallSpinCharge.consumeSpinCharge(-0.5F);
                }
                if (!(mainHandBallSpinCharge != null && mainHandBallSpinCharge.canCharge()) || !(offHandBallSpinCharge != null && offHandBallSpinCharge.canCharge())) spin.consumeBodySpin(-0.5F);
            }
            if (getActionTicksLeft() == 0) {
                if (!level().isClientSide) {
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer, new AnimIDPacket(performer.getId(),0));
                }
            }
        }

        private ItemSpinCharge getOrCreateStackSpinCharge(ItemStack stack) {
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
