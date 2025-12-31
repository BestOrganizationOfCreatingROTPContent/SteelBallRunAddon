package com.bocrc.ripples_balls.jojoimp.stands.cream_starter;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.init.SteelComponents;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.item.component.CreamStarterData;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class CreamStarterUtil {

    public static void giveCreamStarter(LivingEntity user, StandPower standPower){
        ItemStack creamStarter = new ItemStack(AddonItems.CREAM_STARTER.asItem());
        CreamStarterData data = new CreamStarterData();
        data.setUser(Optional.of(user.getUUID()));
        data.setMeat(user.getData(AddonDataAttachmentTypes.MEAT));
        creamStarter.set(SteelComponents.CREAM_STARTER,data);
        if(!user.getItemInHand(InteractionHand.MAIN_HAND).isEmpty()){
            if(user.getItemInHand(InteractionHand.OFF_HAND).isEmpty()){
                user.setItemInHand(InteractionHand.OFF_HAND,creamStarter);
            }else {
                ItemStack itemStack = user.getItemInHand(InteractionHand.MAIN_HAND);
                ItemEntity item = new ItemEntity(user.level(),user.getX(),user.getY(),user.getZ(),itemStack);
                user.level().addFreshEntity(item);
                user.setItemInHand(InteractionHand.MAIN_HAND,creamStarter);
            }
        }else {
            user.setItemInHand(InteractionHand.MAIN_HAND,creamStarter);
        }
    }

    public static ItemStack hasCreamStarterOnHand(LivingEntity user){
        CreamStarterData mainData = user.getItemInHand(InteractionHand.MAIN_HAND).get(SteelComponents.CREAM_STARTER);
        if(mainData != null && mainData.getUser().isPresent() && mainData.getUser().equals(Optional.of(user.getUUID()))){
            return user.getItemInHand(InteractionHand.MAIN_HAND);
        }
        CreamStarterData offData = user.getItemInHand(InteractionHand.OFF_HAND).get(SteelComponents.CREAM_STARTER);
        if(offData != null && offData.getUser().isPresent() && offData.getUser().equals(Optional.of(user.getUUID()))){
            return user.getItemInHand(InteractionHand.OFF_HAND);
        }
        return ItemStack.EMPTY;
    }

    @Nullable
    public static InteractionHand whichHand(LivingEntity user){
        CreamStarterData mainData = user.getItemInHand(InteractionHand.MAIN_HAND).get(SteelComponents.CREAM_STARTER);
        if(mainData != null && mainData.getUser().isPresent() && mainData.getUser().equals(Optional.of(user.getUUID()))){
            return InteractionHand.MAIN_HAND;
        }
        CreamStarterData offData = user.getItemInHand(InteractionHand.OFF_HAND).get(SteelComponents.CREAM_STARTER);
        if(offData != null && offData.getUser().isPresent() && offData.getUser().equals(Optional.of(user.getUUID()))){
            return InteractionHand.OFF_HAND;
        }
        return null;
    }

    public static boolean isLeft(LivingEntity user){
        if(user.getMainArm() == HumanoidArm.LEFT){
            return user.getItemInHand(InteractionHand.MAIN_HAND).get(SteelComponents.CREAM_STARTER) != null;
        }
        return user.getItemInHand(InteractionHand.MAIN_HAND).get(SteelComponents.CREAM_STARTER) == null;
    }

    public static void updateMeat(LivingEntity user, int meatNeeded){
        if(!user.level().isClientSide){
            int curMeat = user.getData(AddonDataAttachmentTypes.MEAT)- meatNeeded;
            user.setData(AddonDataAttachmentTypes.MEAT,curMeat);
            ItemStack creamStarter = CreamStarterUtil.hasCreamStarterOnHand(user);
            CreamStarterData data = creamStarter.get(SteelComponents.CREAM_STARTER);
            if(data != null){
                data.setMeat(curMeat);
            }
        }

    }

}
