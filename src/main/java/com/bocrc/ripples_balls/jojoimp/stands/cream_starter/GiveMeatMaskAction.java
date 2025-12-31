package com.bocrc.ripples_balls.jojoimp.stands.cream_starter;

import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.github.standobyte.jojo.client.sound.ClientsideSoundsHelper;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.entityaction.HeldInput;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class GiveMeatMaskAction extends CreamStarterAbility{

    public GiveMeatMaskAction(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);

    }

    @Override
    public ConditionCheck checkConditions(Power<?> context) {
        if(super.checkConditions(context) == ConditionCheck.POSITIVE){
            if(CreamStarterUtil.whichHand(context.getUser()) == InteractionHand.MAIN_HAND){
                return context.getUser().getItemBySlot(EquipmentSlot.OFFHAND).isEmpty()?ConditionCheck.POSITIVE:ConditionCheck.NEGATIVE;

            } else if (CreamStarterUtil.whichHand(context.getUser()) == InteractionHand.OFF_HAND) {
                return context.getUser().getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()?ConditionCheck.POSITIVE:ConditionCheck.NEGATIVE;
            }
        }
        return ConditionCheck.NEGATIVE;
    }

    @Override
    public HeldInput onKeyPress(Level level, LivingEntity user, FriendlyByteBuf extraClientInput, InputMethod inputMethod, float clickHoldResolveTime) {
        if(CreamStarterUtil.whichHand(user) != null){
            InteractionHand hand = CreamStarterUtil.whichHand(user) == InteractionHand.MAIN_HAND?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND;
            ItemStack stack = AddonItems.MEAT_MASK.toStack();
            if(!level.isClientSide){
                user.setItemInHand(hand,stack);
                CreamStarterUtil.updateMeat(user,this.meatNeeded());
            }else {
                user.level().playLocalSound(user,
                        ClientsideSoundsHelper.withStandSkin(AddonSoundEvents.SPRAY.get(), StandPower.get(user)),user.getSoundSource(),1,1);
            }

        }
        return super.onKeyPress(level, user, extraClientInput, inputMethod, clickHoldResolveTime);
    }

    @Override
    public int meatNeeded() {
        return 5;
    }
}
