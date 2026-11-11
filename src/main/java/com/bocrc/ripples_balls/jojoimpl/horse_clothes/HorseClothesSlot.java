package com.bocrc.ripples_balls.jojoimpl.horse_clothes;

import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSlotType;
import net.neoforged.neoforge.items.SlotItemHandler;

import javax.annotation.Nullable;

public class HorseClothesSlot extends SlotItemHandler {
    @Nullable
    public final ClothesSlotType type;
    public boolean shown = false;

    public HorseClothesSlot(HorseClothesInventory inventory, ClothesSlotType type, int x, int y) {
        super(inventory, type.ordinal(), x, y);
        this.type = type;
    }

    public HorseClothesSlot(HorseClothesInventory inventory, int x, int y) {
        super(inventory, HorseClothesInventory.PLATE_SLOT, x, y);
        this.type = null;
    }

    @Override
    public boolean isActive() {
        return shown;
    }
}