package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.abilities;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.BNRWKItemBombComponent;
import com.github.standobyte.jojo.init.ModItemDataComponents;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracker;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.UUID;

public class BNRWKPlaceBombOnItemAbility extends StandEntityAbility {
    public BNRWKPlaceBombOnItemAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, BNRWKPlaceBombOnItem::new);
    }

    public static void plantBombOnStack(Player player, ItemStack stack) {
        ItemTracking trackingSystem = ItemTracking.getItemTracking(player.level());
        ItemTracker bombTracker = ItemTracking.isProbablyTracked(stack) ? trackingSystem.clComputeIfAbsent(stack.get(ModItemDataComponents.TRACKER_ID)) : trackingSystem.startTracking(stack, (ServerLevel) player.level(), Mth.createInsecureUUID());
        bombTracker.context = "bnrwk_bomb";
        bombTracker.setTrackedByPlayer(player);
        BNRWKItemBombComponent bombComponent = getOrCreateStackBombComponent(stack, bombTracker.trackerId);
        if (bombComponent.bombs.size() < 5) {
            bombComponent.addBomb(player.getUUID());
        }
    }

    private static BNRWKItemBombComponent getOrCreateStackBombComponent(ItemStack stack, UUID trackerUUID) {
        BNRWKItemBombComponent stackSpinCharge = stack.get(AddonItemComponents.BNRWK_BOMBS.get());
        if (stackSpinCharge == null && stack.getCount() == 1) {
            stack.set(AddonItemComponents.BNRWK_BOMBS.get(), new BNRWKItemBombComponent(trackerUUID, new  ArrayList<>()));
        }
        return stack.get(AddonItemComponents.BNRWK_BOMBS.get());
    }

    public static class BNRWKPlaceBombOnItem extends EntityActionInstance {
        public BNRWKPlaceBombOnItem(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            if (level().isClientSide()) return;
            ItemStack stack = getPowerUser().getItemInHand(InteractionHand.OFF_HAND);
            if (!stack.isEmpty() && stack.getCount() == 1 && getPowerUser() instanceof Player player) {
                ItemStack stackCopy = stack.copyAndClear(); // yobani mojang
                plantBombOnStack(player, stackCopy);
                getPowerUser().setItemSlot(EquipmentSlot.OFFHAND, stackCopy);
            }
        }
    }
}
