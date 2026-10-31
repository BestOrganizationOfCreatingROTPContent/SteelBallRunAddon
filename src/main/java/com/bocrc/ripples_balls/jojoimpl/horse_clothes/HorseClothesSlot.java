package com.bocrc.ripples_balls.jojoimpl.horse_clothes;

import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSlotType;
import net.neoforged.neoforge.items.SlotItemHandler;

public class HorseClothesSlot extends SlotItemHandler {
    public final ClothesSlotType type;
    public boolean shown = false;

    public HorseClothesSlot(HorseClothesInventory inventory, ClothesSlotType type, int x, int y) {
        super(inventory, type.ordinal(), x, y);
        this.type = type;
    }

    @Override
    public boolean isActive() {
        return shown;
    }
}