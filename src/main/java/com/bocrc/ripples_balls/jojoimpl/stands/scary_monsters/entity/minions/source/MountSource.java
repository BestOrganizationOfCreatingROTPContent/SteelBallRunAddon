package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.MinionMountMenu;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersWalkableMinion;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class MountSource extends MinionSource {
    @Override
    public InteractionResult use(ScaryMonstersMinion minion, Player player, InteractionHand hand) {
        if (!(minion instanceof ScaryMonstersWalkableMinion walkable) || !walkable.rideable || !minion.isOwnedBy(player) || !player.isSecondaryUseActive()) return InteractionResult.PASS;
        if (!minion.level().isClientSide()) openMenu(walkable, player);
        return InteractionResult.sidedSuccess(minion.level().isClientSide());
    }

    public void openMenu(ScaryMonstersWalkableMinion minion, Player player) {
        SimpleContainer chest = getChest(minion);
        Component name = EntityType.by(minion.sourceEntity).map(EntityType::getDescription).orElse(minion.getDisplayName());
        player.openMenu(new SimpleMenuProvider((id, inventory, __) -> new MinionMountMenu(id, inventory, minion, chest), name), buf -> {
            buf.writeVarInt(minion.getId());
            buf.writeVarInt(chest.getContainerSize() / 3);
        });
    }

    @Override
    public void saveContents(ScaryMonstersMinion minion) {
        if (minion.sourceEntity == null || !(minion instanceof ScaryMonstersWalkableMinion walkable) || !walkable.rideable) return;

        if (EntityType.create(minion.sourceEntity, minion.level()).orElse(null) instanceof AbstractHorse) {
            if (walkable.isSaddled()) minion.sourceEntity.put("SaddleItem", new ItemStack(Items.SADDLE).save(minion.registryAccess()));
            else minion.sourceEntity.remove("SaddleItem");
        }
        else {
            minion.sourceEntity.putBoolean("Saddle", walkable.isSaddled());
        }
        if (minion._container == null) return;
        ListTag items = new ListTag();
        for (int i = 0; i < minion._container.getContainerSize(); i++) {
            ItemStack item = minion._container.getItem(i);
            if (item.isEmpty()) continue;
            CompoundTag slot = new CompoundTag();
            slot.putByte("Slot", (byte) i);
            items.add(item.save(minion.registryAccess(), slot));
        }
        minion.sourceEntity.put("Items", items);
    }

    @Override
    public void dropContents(ScaryMonstersMinion minion) {
        if (!(minion instanceof ScaryMonstersWalkableMinion walkable)) return;

        SimpleContainer chest = getChest(walkable);
        Containers.dropContents(minion.level(), minion, chest);
        chest.clearContent();
        if (walkable.rideable && walkable.isSaddled()) {
            minion.spawnAtLocation(Items.SADDLE);
            walkable.setSaddled(false);
        }
        saveContents(minion);
    }

    private SimpleContainer getChest(ScaryMonstersWalkableMinion minion) {
        if (minion._container != null) return minion._container;

        int columns = minion.sourceEntity != null && EntityType.create(minion.sourceEntity, minion.level()).orElse(null) instanceof AbstractHorse horse ? horse.getInventoryColumns() : 0;
        minion._container = new SimpleContainer(columns * 3) {
            @Override
            public boolean stillValid(Player player) {
                return minion.isInReach(player);
            }
        };
        if (minion.sourceEntity == null) return minion._container;
        ListTag items = minion.sourceEntity.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < items.size(); i++) {
            CompoundTag item = items.getCompound(i);
            int slot = item.getByte("Slot") & 255;
            if (slot < minion._container.getContainerSize()) {
                minion._container.setItem(slot, ItemStack.parse(minion.registryAccess(), item).orElse(ItemStack.EMPTY));
            }
        }
        return minion._container;
    }
}
