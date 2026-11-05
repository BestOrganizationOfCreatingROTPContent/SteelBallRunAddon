package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.CreamStarterData;
import com.github.standobyte.jojo.client.sound.ClientsideSoundsHelper;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.ability.input.ActionInputBuffer;
import com.github.standobyte.jojo.powersystem.entityaction.HeldInput;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class GiveMeatMaskAction extends CreamStarterAbility{
    private static int meatNeed = 5;
    public GiveMeatMaskAction(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
        usageGroup = AbilityUsageGroup.UTILITY;
        setDefaultPhaseLength(ActionPhase.RECOVERY, 12);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if(CreamStarterUtil.whichHand(context.getUser()) == InteractionHand.MAIN_HAND){
            return context.getUser().getItemBySlot(EquipmentSlot.OFFHAND).isEmpty()?ConditionCheck.POSITIVE:ConditionCheck.NEGATIVE;

        } else if (CreamStarterUtil.whichHand(context.getUser()) == InteractionHand.OFF_HAND) {
            return context.getUser().getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()?ConditionCheck.POSITIVE:ConditionCheck.NEGATIVE;
        }
        return ConditionCheck.NEGATIVE;
    }

    @Override
    public HeldInput onKeyPress(Level level, LivingEntity user, FriendlyByteBuf extraClientInput, InputMethod inputMethod, float clickHoldResolveTime, ActionInputBuffer.BufferingState bufferingState) {
        if(CreamStarterUtil.whichHand(user) != null){
            InteractionHand hand = CreamStarterUtil.whichHand(user) == InteractionHand.MAIN_HAND?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND;
            ItemStack stack = AddonItems.MEAT_MASK.toStack();
            StandPower standPower = StandPower.get(user);
            if(standPower != null && StandPower.get(user).hasPower()){
                standPower.consumeStamina(100,false);
                if(!level.isClientSide){
                    standPower.addExp(.02F);
                }
            }
            CreamStarterData data = CreamStarterUtil.hasCreamStarterOnHand(user).get(AddonItemComponents.CREAM_STARTER);
            if(data != null){
                data.setMeat(data.getMeat()-GiveMeatMaskAction.meatNeed);
                if(!level.isClientSide){
                    user.setData(AddonDataAttachmentTypes.MEAT,data.getMeat());
                }
            }

            if(!level.isClientSide){
                user.setItemInHand(hand,stack);
            }else {
                user.level().playLocalSound(user,
                        ClientsideSoundsHelper.withStandSkin(AddonSoundEvents.SPRAY.get(), StandPower.get(user)),user.getSoundSource(),1,1);
            }
        }
        return super.onKeyPress(level, user, extraClientInput, inputMethod, clickHoldResolveTime, bufferingState);
    }



    @Override
    public int meatNeeded() {
        return meatNeed;
    }
}
