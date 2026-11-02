package com.bocrc.ripples_balls.jojoimpl.horse_clothes;

import net.minecraft.world.inventory.Slot;

public class HorseChestSlot extends Slot {
    private final HorseClothesSlot clothesSlot;

    public HorseChestSlot(Slot original, HorseClothesSlot clothesSlot) {
        super(original.container, original.getContainerSlot(), original.x, original.y);
        this.index = original.index;
        this.clothesSlot = clothesSlot;
    }

    @Override
    public boolean isActive() {
        return !clothesSlot.shown;
    }
}