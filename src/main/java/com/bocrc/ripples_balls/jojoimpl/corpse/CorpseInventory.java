package com.bocrc.ripples_balls.jojoimpl.corpse;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.item.CorpsePartItem;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.AttributeUtil;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

public class CorpseInventory extends ItemStackHandler implements IItemHandlerModifiable {
    private final CorpseData data;
    private final ItemStack[] cache = new ItemStack[getSlots()];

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
    protected void onContentsChanged(int slot) {
        ItemStack oldStack = cache[slot];
        ItemStack newStack = this.stacks.get(slot);

        updateAttributesAt(slot, oldStack, newStack);

        cache[slot] = newStack.copy();
        super.onContentsChanged(slot);

        if (!data.player.level().isClientSide && !data.tempStand.equals("") && newStack.isEmpty()) {
            StandPower standPower = StandPower.get(data.player);
            if (standPower == null || standPower.getPowerType() == null || !standPower.getPowerType().getId().toString().equals(data.tempStand)
                    || standPower.getPowerType() == AddonStands.TUSK.get() && ActDataStandEffect.maxUnlockedAct(standPower) >= 1) {
                data.tempStand = "";
            } else if (stacks.stream().noneMatch(stack -> stack.getItem() instanceof CorpsePartItem part && CorpsePartItem.canGiveStand(data.player, part.getType(), standPower.getPowerType()))) {
                standPower.setStand(null);
                data.tempStand = "";
                data.player.displayClientMessage(Component.translatable("ripples_balls.message.corpse_stand_lost"), true);
            }
        }
        if (data.player instanceof ServerPlayer serverPlayer) {
            data.syncToPlayer(serverPlayer);
        }
    }

    private void updateAttributesAt(int slot, @Nullable ItemStack oldStack, ItemStack newStack) {
        removeAttributesAt(slot, oldStack);
        addAttributesAt(slot, newStack);
    }

    private void addAttributesAt(int slot, ItemStack newStack) {
        CorpseParts part = CorpseParts.values()[slot+1];
        EquipmentSlotGroup group = part.getGroup();

        if (!newStack.isEmpty()) {
            AttributeUtil.getSortedModifiers(newStack, group).forEach((attr, modifier) -> {
                AttributeInstance instance = data.player.getAttribute(attr);
                if (instance != null) {
                    instance.addOrUpdateTransientModifier(slotBasedModifier(modifier, slot));
                }
            });
        }
    }

    private void removeAttributesAt(int slot, @Nullable ItemStack oldStack) {
        CorpseParts part = CorpseParts.values()[slot+1];
        EquipmentSlotGroup group = part.getGroup();

        if (oldStack != null && !oldStack.isEmpty()) {
            AttributeUtil.getSortedModifiers(oldStack, group).forEach((attr, modifier) -> {
                AttributeInstance instance = data.player.getAttribute(attr);
                if (instance != null) {
                    instance.removeModifier(slotBasedModifier(modifier, slot));
                }
            });
        }
    }

    private void refreshAttributes() {
        for (int i = 0; i < getSlots(); i++) {
            addAttributesAt(i, this.getStackInSlot(i));
        }
    }

    private static AttributeModifier slotBasedModifier(AttributeModifier modifier, int slot) {
        return new AttributeModifier(RipplesAddon.resLoc(modifier.id().getPath() + "_" + slot),
                modifier.amount(), modifier.operation());
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return stack.getItem() instanceof CorpsePartItem &&
                (((CorpsePartItem) stack.getItem()).getType().equals(CorpseParts.values()[slot + 1]) ||
                ((CorpsePartItem) stack.getItem()).getType().equals(CorpseParts.ANY));
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        super.deserializeNBT(provider, nbt);
        refreshAttributes();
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

    public List<ItemStack> copyItems() {
        List<ItemStack> items = new ArrayList<>(getSlots());
        for (int i = 0; i < getSlots(); i++) {
            items.add(getStackInSlot(i).copy());
        }
        return items;
    }

    public enum CorpseParts {
        ANY(EquipmentSlotGroup.ANY),
        SKULL(EquipmentSlotGroup.HEAD),
        EYES(EquipmentSlotGroup.HEAD),
        BODY(EquipmentSlotGroup.CHEST),
        SPINE(EquipmentSlotGroup.CHEST),
        HEART(EquipmentSlotGroup.CHEST),
        RIGHT_ARM(EquipmentSlotGroup.MAINHAND),
        LEFT_ARM(EquipmentSlotGroup.OFFHAND),
        RIGHT_LEG(EquipmentSlotGroup.LEGS),
        LEFT_LEG(EquipmentSlotGroup.LEGS);

        private final EquipmentSlotGroup group;

        CorpseParts(EquipmentSlotGroup group) { this.group = group; }

        public EquipmentSlotGroup getGroup() { return group; }
    }
}
