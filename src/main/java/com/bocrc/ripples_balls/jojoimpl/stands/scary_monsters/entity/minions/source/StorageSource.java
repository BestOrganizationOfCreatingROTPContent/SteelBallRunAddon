package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public class StorageSource extends MinionSource {
    private final int _size;
    private final StorageMenu _menu;
    private final SoundEvent _openSound;

    public StorageSource(int size, StorageMenu menu, SoundEvent openSound) {
        _size = size;
        _menu = menu;
        _openSound = openSound;
    }

    @Override
    public InteractionResult use(ScaryMonstersMinion minion, Player player, InteractionHand hand) {
        if (minion.level().isClientSide()) return InteractionResult.SUCCESS;

        SimpleContainer container = getContainer(minion);
        minion.playSound(_openSound, 1, 1);
        openMenu(minion, player, (id, inventory, __) -> _menu.create(id, inventory, container));
        return InteractionResult.CONSUME;
    }

    @Override
    public void saveContents(ScaryMonstersMinion minion) {
        if (minion._container == null) return;

        HolderLookup.Provider registries = minion.registryAccess();
        if (minion.sourceBlockEntity != null) {
            ContainerHelper.saveAllItems(minion.sourceBlockEntity, minion._container.getItems(), true, registries);
            return;
        }
        ItemStack stack = minion.sourceStack();
        stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(minion._container.getItems()));
        if (minion.sourceEntity != null) minion.sourceEntity.put("Item", stack.save(registries));
    }

    @Override
    public void dropContents(ScaryMonstersMinion minion) {
        SimpleContainer container = getContainer(minion);
        Containers.dropContents(minion.level(), minion, container);
        container.clearContent();
        saveContents(minion);
    }

    private SimpleContainer getContainer(ScaryMonstersMinion minion) {
        if (minion._container != null) return minion._container;

        minion._container = new SimpleContainer(_size) {
            @Override
            public boolean stillValid(Player player) {
                return minion.isInReach(player);
            }

            @Override
            public void startOpen(Player player) {
                minion.setOpenCount(minion.getOpenCount() + 1);
                minion.busyLookAt = player;
            }

            @Override
            public void stopOpen(Player player) {
                minion.setOpenCount(Math.max(minion.getOpenCount() - 1, 0));
                minion.busyTicks = 20;
            }
        };
        if (minion.sourceBlockEntity != null) {
            ContainerHelper.loadAllItems(minion.sourceBlockEntity, minion._container.getItems(), minion.registryAccess());
        } else {
            minion.sourceStack().getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(minion._container.getItems());
        }
        return minion._container;
    }

    public interface StorageMenu {
        AbstractContainerMenu create(int id, Inventory inventory, Container container);
    }
}
