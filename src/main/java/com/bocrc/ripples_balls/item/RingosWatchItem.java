package com.bocrc.ripples_balls.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class RingosWatchItem extends Item {
    public RingosWatchItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag tooltipFlag) {
//        int sec = RewindConfig.getSecond();
        tooltip.add(Component.translatable("tooltip.ripples_balls.ringos_watch", 6, 6).withStyle(ChatFormatting.RED));
//        ClientUtil.addItemReferenceQuote(tooltip, this);
    }
}