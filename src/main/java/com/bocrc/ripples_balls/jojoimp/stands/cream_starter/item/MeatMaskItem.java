package com.bocrc.ripples_balls.jojoimp.stands.cream_starter.item;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.SteelComponents;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.item.component.MeatMaskComponent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MeatMaskItem extends Item {

    public MeatMaskItem(Properties properties) {
        super(properties.stacksTo(1));

    }
    @Override
    public @NotNull InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity interactionTarget, InteractionHand usedHand) {
        MeatMaskComponent data = stack.get(SteelComponents.MEAT_MASK.get());
        if(stack.get(DataComponents.PROFILE) == null && data == null){
            boolean side = player.level().isClientSide;
            if(!side){
                String displayName = "item.ripples_balls.meat_mask_used";
                if(interactionTarget instanceof Player target){
                    ResolvableProfile profile = new ResolvableProfile(target.getGameProfile());
                    ItemStack newStack = stack.copyAndClear();
                    newStack.set(DataComponents.PROFILE,profile);
                    player.setItemInHand(usedHand,newStack);
                    newStack.set(DataComponents.ITEM_NAME, Component.translatable(displayName, target.getDisplayName()));
                }else {
                    MeatMaskComponent meatMaskComponent = new MeatMaskComponent(interactionTarget.getType().getDescriptionId(),interactionTarget.getClassification(false)==MobCategory.MONSTER);
                    ItemStack newStack = stack.copyAndClear();
                    newStack.set(SteelComponents.MEAT_MASK.get(),meatMaskComponent);
                    player.setItemInHand(usedHand,newStack);
                    newStack.set(DataComponents.ITEM_NAME, Component.translatable(displayName, interactionTarget.getDisplayName()));

                }
            }
            return InteractionResult.sidedSuccess(side);
        }
        return super.interactLivingEntity(stack, player, interactionTarget, usedHand);
    }



    @Override
    public @Nullable EquipmentSlot getEquipmentSlot(ItemStack stack) {
        return EquipmentSlot.HEAD;
    }

}
