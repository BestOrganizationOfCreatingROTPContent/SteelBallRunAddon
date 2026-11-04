package com.bocrc.ripples_balls.item;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class CigarettePackItem extends Item {
    public CigarettePackItem(Properties properties) {
        super(properties);
    }

    private static int count(ItemStack pack) {
        return pack.getOrDefault(AddonItemComponents.CIGARETTE_COUNT.get(), 0);
    }

    private static boolean fits(ItemStack pack, ItemStack cigarette) {
        return count(pack) < 16 && cigarette.is(AddonItems.CIGARETTE) && !CigaretteItem.isLit(cigarette);
    }

    private static void change(ItemStack pack, int by, Player player) {
        pack.set(AddonItemComponents.CIGARETTE_COUNT.get(), count(pack) + by);
        player.playSound(by > 0 ? SoundEvents.BUNDLE_INSERT : SoundEvents.BUNDLE_REMOVE_ONE, 0.8f, 1.2f);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack pack = player.getItemInHand(hand);
        if (count(pack) <= 0) {
            return InteractionResultHolder.fail(pack);
        }

        if (!level.isClientSide()) {
            change(pack, -1, player);
            ItemStack cigarette = AddonItems.CIGARETTE.toStack();
            if (!player.addItem(cigarette)) {
                player.drop(cigarette, false);
            }
        }
        return InteractionResultHolder.sidedSuccess(pack, level.isClientSide());
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack pack, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) return false;
        ItemStack inSlot = slot.getItem();
        if (inSlot.isEmpty()) {
            if (count(pack) <= 0) {
                return false;
            }
            change(pack, -1, player);
            slot.safeInsert(AddonItems.CIGARETTE.toStack());
            return true;
        }
        if (!fits(pack, inSlot)) {
            return false;
        }
        change(pack, 1, player);
        inSlot.shrink(1);
        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack pack, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) return false;
        if (other.isEmpty()) {
            if (count(pack) <= 0) {
                return false;
            }
            change(pack, -1, player);
            access.set(AddonItems.CIGARETTE.toStack());
            return true;
        }
        if (!fits(pack, other)) {
            return false;
        }
        change(pack, 1, player);
        other.shrink(1);
        return true;
    }

    @Override
    public void appendHoverText(ItemStack pack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.ripples_balls.cigarette_pack.count", count(pack), 16)
                .withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isBarVisible(ItemStack pack) {
        return count(pack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack pack) {
        return Math.round(13f * count(pack) / 16);
    }

    @Override
    public int getBarColor(ItemStack pack) {
        return 0xE6E6E5;
    }
}
