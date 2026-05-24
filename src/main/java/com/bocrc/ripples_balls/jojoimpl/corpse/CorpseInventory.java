package com.bocrc.ripples_balls.jojoimpl.corpse;

import com.bocrc.ripples_balls.item.CorpsePartItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.Objects;
import java.util.function.BiConsumer;

public class CorpseInventory extends ItemStackHandler implements IItemHandlerModifiable {
    private final CorpseData data;
    public CorpseInventory(CorpseData data, int size) {
        super(size);
        this.data = data;
    }

    public void putPart(ItemStack part) {
        if (((CorpsePartItem) part.getItem()).getType() == CorpseParts.ANY) {
            this.setStackInSlot(getFreeSlot(), part);
        } else this.setStackInSlot(getSlot(((CorpsePartItem) part.getItem()).getType()), part);
    }

    public boolean clearPart(CorpseParts slotType) {
        if (!this.getStackInSlot(getSlot(slotType)).isEmpty()) {
            this.setStackInSlot(getSlot(slotType), ItemStack.EMPTY);
            return true;
        }
        return false;
    }

    public ItemStack getPart(CorpseParts partType) {
        return this.getStackInSlot(getSlot(partType));
    }

    public int getSlot(CorpseParts partType) {
        return Math.max(0, partType.ordinal() - 1);
    }

    public boolean isEmpty() {
        return this.stacks.isEmpty();
    }

    public boolean isFull() {
        return this.stacks.stream().toList().stream().noneMatch(ItemStack::isEmpty);
    }

    public int getFreeSlot() {
        if (!isFull())
            for (int i = 0; i < this.stacks.size(); i++) {
                if (this.stacks.get(i).isEmpty()) return i;
            }
        return -1;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return stack.getItem() instanceof CorpsePartItem &&
                (((CorpsePartItem) stack.getItem()).getType().equals(CorpseParts.values()[slot + 1]) ||
                ((CorpsePartItem) stack.getItem()).getType().equals(CorpseParts.ANY));
    }

    public void forEach(BiConsumer<CorpseParts, ItemStack> action) {
        Objects.requireNonNull(action);
        for (int i = 0; i < this.stacks.size(); i++) {
            action.accept(CorpseParts.values()[i+1], getStackInSlot(i));
        }
    }

    public void copyFrom(CorpseInventory inventory) {
        for (int i = 0; i < this.stacks.size(); i++) {
            this.stacks.set(i, inventory.getStackInSlot(i));
        }
    }

    public enum CorpseParts {
        ANY,
        SKULL,
        EYES,
        BODY,
        SPINE,
        HEART,
        RIGHT_ARM,
        LEFT_ARM,
        RIGHT_LEG,
        LEFT_LEG
    }
}
