package com.bocrc.ripples_balls.jojoimpl.horse_clothes;

import com.bocrc.ripples_balls.init.AddonContainers;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSlotType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class PigClothesMenu extends AbstractContainerMenu {
    public final Pig pig;

    public PigClothesMenu(int containerId, Inventory inventory, Pig pig) {
        super(AddonContainers.PIG_CLOTHES.get(), containerId);
        this.pig = pig;
        HorseClothesInventory clothes = pig.getData(AddonDataAttachmentTypes.HORSE_CLOTHES);
        for (ClothesSlotType type : HorseClothesInventory.SLOTS) {
            HorseClothesSlot slot = new HorseClothesSlot(clothes, type, 80, 18 + type.ordinal() * 18);
            slot.shown = true;
            addSlot(slot);
        }
        HorseClothesSlot plateSlot = new HorseClothesSlot(clothes, 152, 54);
        plateSlot.shown = true;
        addSlot(plateSlot);
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 142));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack item = slot.getItem();
        ItemStack moved = item.copy();
        int clothesSlots = HorseClothesInventory.SIZE;
        boolean didMove = false;
        if (index < clothesSlots) {
            didMove = moveItemStackTo(item, clothesSlots, slots.size(), true);
        }
        else {
            for (int i = 0; i < clothesSlots && !didMove; i++) {
                if (slots.get(i).mayPlace(item) && !slots.get(i).hasItem()) {
                    didMove = moveItemStackTo(item, i, i + 1, false);
                }
            }
        }
        if (!didMove) return ItemStack.EMPTY;
        if (item.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return moved;
    }

    @Override
    public boolean stillValid(Player player) {
        return pig.isAlive() && player.distanceToSqr(pig) <= 64;
    }
}