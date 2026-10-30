package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.github.standobyte.jojo.adventure.npc.ai.inventory.ItemData;
import com.github.standobyte.jojo.adventure.npc.ai.inventory.ItemManageAI;
import com.github.standobyte.jojo.mixin.entity_like_player.npc.InventoryAccessor;
import net.minecraft.core.NonNullList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.ThrowablePotionItem;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;

// TODO фикс синхронизации поворотов шаров в руках NPC
public class SpinItemManageAI extends ItemManageAI {

    public SpinItemManageAI() {

    }

    public ArrayList<ItemStack> findSuitableWeapons(Inventory inventory) {
        NonNullList<ItemStack> innerStorage = ((InventoryAccessor) inventory).getCompartments().getFirst();
        ArrayList<ItemStack> suitableItems = new ArrayList<>();
        for (ItemStack itemStack : innerStorage) {
            if (itemStack.getItem() instanceof ProjectileItem) {
                suitableItems.add(itemStack);
            }
        }
        suitableItems.sort((itemStack1, itemStack2) -> {
            if ((itemStack1.getItem() instanceof SteelBallItem) && (itemStack2.getItem() instanceof SteelBallItem))
                return 0;
            if (itemStack1.getItem() instanceof SteelBallItem) return -1;
            return 1;
        });
        return suitableItems;
    }

    @Override
    public void customServerAiStep(Mob mob, Player playerWrapper) {
        super.customServerAiStep(mob, playerWrapper);
        ArrayList<ItemStack> throwables = findSuitableWeapons(playerWrapper.getInventory());
        for (InteractionHand hand : InteractionHand.values()) {
            if (throwables.isEmpty()) continue;
            if (mob.getItemInHand(hand).isEmpty()) {
                ItemStack stack = throwables.getFirst();
                if (hand == InteractionHand.OFF_HAND) playerWrapper.getInventory().offhand.set(0, stack.copy());
                else playerWrapper.getInventory().items.set(0, stack.copy());
                stack.shrink(1);
                if (stack.isEmpty()) throwables.removeFirst();
            }
        }
    }
}
