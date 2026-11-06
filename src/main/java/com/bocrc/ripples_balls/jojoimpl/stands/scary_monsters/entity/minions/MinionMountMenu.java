package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions;

import com.bocrc.ripples_balls.init.AddonContainers;
import com.bocrc.ripples_balls.item.KamikazeBeltItem;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class MinionMountMenu extends AbstractContainerMenu {
    public final ScaryMonstersWalkableMinion minion;
    public final int columns;
    private final Container _chest;

    public MinionMountMenu(int containerId, Inventory inventory, ScaryMonstersWalkableMinion minion, Container chest) {
        super(AddonContainers.MINION_MOUNT.get(), containerId);
        this.minion = minion;
        this._chest = chest;
        this.columns = chest.getContainerSize() / 3;
        chest.startOpen(inventory.player);
        Container gear = new Gear(minion);
        addSlot(new Slot(gear, 0, 8, 18) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.SADDLE);
            }
        });
        addSlot(new Slot(gear, 1, 8, 36) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof KamikazeBeltItem;
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < columns; column++) {
                addSlot(new Slot(chest, column + row * columns, 80 + column * 18, 18 + row * 18));
            }
        }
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
        int minionSlots = 2 + _chest.getContainerSize();
        boolean didMove;
        if (index < minionSlots) {
            didMove = moveItemStackTo(item, minionSlots, slots.size(), true);
        }
        else if (slots.get(0).mayPlace(item) && !slots.get(0).hasItem()) {
            didMove = moveItemStackTo(item, 0, 1, false);
        }
        else if (slots.get(1).mayPlace(item) && !slots.get(1).hasItem()) {
            didMove = moveItemStackTo(item, 1, 2, false);
        }
        else {
            didMove = moveItemStackTo(item, 2, minionSlots, false);
        }
        if (!didMove) return ItemStack.EMPTY;
        if (item.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return moved;
    }

    @Override
    public boolean stillValid(Player player) {
        return minion.isInReach(player) && minion.rideable;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        _chest.stopOpen(player);
    }

    private static class Gear implements Container {
        private final ScaryMonstersWalkableMinion _minion;

        private Gear(ScaryMonstersWalkableMinion minion) {
            _minion = minion;
        }

        @Override
        public int getContainerSize() {
            return 2;
        }

        @Override
        public boolean isEmpty() {
            return !_minion.isSaddled() && _minion.getItemBySlot(EquipmentSlot.CHEST).isEmpty();
        }

        @Override
        public ItemStack getItem(int slot) {
            if (slot == 0) return _minion.isSaddled() ? new ItemStack(Items.SADDLE) : ItemStack.EMPTY;
            return _minion.getItemBySlot(EquipmentSlot.CHEST);
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            return removeItemNoUpdate(slot);
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack item = getItem(slot);
            setItem(slot, ItemStack.EMPTY);
            return item;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            if (slot == 0) {
                if (!_minion.isSaddled() && !stack.isEmpty() && !_minion.level().isClientSide()) {
                    _minion.playSound(SoundEvents.HORSE_SADDLE, 0.5F, 1.0F);
                }
                _minion.setSaddled(!stack.isEmpty());
                return;
            }
            _minion.setItemSlot(EquipmentSlot.CHEST, stack);
            _minion.setDropChance(EquipmentSlot.CHEST, 2.0F);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean stillValid(Player player) {
            return _minion.isInReach(player);
        }

        @Override
        public void clearContent() {
        }
    }
}
