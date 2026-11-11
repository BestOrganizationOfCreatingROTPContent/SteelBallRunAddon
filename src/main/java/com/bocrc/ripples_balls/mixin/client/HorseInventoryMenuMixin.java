package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.HorseChestSlot;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.HorseClothesInventory;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.HorseClothesSlot;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSlotType;
import net.minecraft.world.Container;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HorseInventoryMenu.class)
public abstract class HorseInventoryMenuMixin extends AbstractContainerMenu {
    protected HorseInventoryMenuMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void ripples_balls$addClothesSlots(int containerId, Inventory inventory, Container horseContainer, AbstractHorse horse, int columns, CallbackInfo ci) {
        if (HorseClothesInventory.getClothesTag(horse) == null) return;
        HorseClothesInventory clothes = horse.getData(AddonDataAttachmentTypes.HORSE_CLOTHES);
        HorseClothesSlot firstClothesSlot = null;
        for (ClothesSlotType type : HorseClothesInventory.SLOTS) {
            HorseClothesSlot clothesSlot = new HorseClothesSlot(clothes, type, 80, 18 + type.ordinal() * 18);
            addSlot(clothesSlot);
            if (firstClothesSlot == null) firstClothesSlot = clothesSlot;
        }
        addSlot(new HorseClothesSlot(clothes, 152, 54));
        for (int i = 0; i < slots.size(); i++) {
            Slot slot = slots.get(i);
            if (slot.getClass() == Slot.class && slot.container == horseContainer) {
                slots.set(i, new HorseChestSlot(slot, firstClothesSlot));
            }
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        boolean toggled = false;
        for (Slot slot : slots) {
            if (slot instanceof HorseClothesSlot clothesSlot) {
                clothesSlot.shown = !clothesSlot.shown;
                toggled = true;
            }
        }
        return toggled;
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void ripples_balls$quickMoveClothes(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
        Slot slot = slots.get(index);
        ItemStack item = slot.getItem();
        if (slot instanceof HorseClothesSlot) {
            if (item.isEmpty()) return;
            ItemStack moved = item.copy();
            int clothesStart = slots.size() - HorseClothesInventory.SIZE;
            cir.setReturnValue(moveItemStackTo(item, 2, clothesStart, true) ? moved : ItemStack.EMPTY);
            if (item.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            return;
        }

        if (!AddonItems.isHorseClothes(item) && !item.is(AddonItems.NUMBER_PLATE)) return;
        for (Slot target : slots) {
            if (target instanceof HorseClothesSlot clothesSlot && clothesSlot.shown && clothesSlot.mayPlace(item) && !clothesSlot.hasItem()) {
                ItemStack moved = item.copy();
                moveItemStackTo(item, target.index, target.index + 1, false);
                slot.setByPlayer(ItemStack.EMPTY);
                cir.setReturnValue(moved);
                return;
            }
        }
    }
}