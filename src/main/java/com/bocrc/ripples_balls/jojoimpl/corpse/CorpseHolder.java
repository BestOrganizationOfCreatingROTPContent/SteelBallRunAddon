package com.bocrc.ripples_balls.jojoimpl.corpse;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.item.CorpsePartItem;
import com.bocrc.ripples_balls.network.toClient.CorpseSyncPacket;
import com.github.standobyte.jojo.entityattachment.ComponentUtil;
import com.github.standobyte.jojo.entityattachment.SynchronizablePlayerData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;

public class CorpseHolder implements INBTSerializable<CompoundTag>, SynchronizablePlayerData {
    protected final Player player;

    private Map<CorpseParts, ItemStack> corpseInventory = new EnumMap<>(CorpseParts.class);

    public CorpseHolder(Player player) {
        this.player = player;
        addSynchronization(this.player);
    }

    public Map<CorpseParts, ItemStack> getInventory() {
        return corpseInventory;
    }

    public boolean putPart(ItemStack part) {
        if (part.getItem() instanceof CorpsePartItem) {
            if (((CorpsePartItem) part.getItem()).getType() == CorpseParts.ANY) {
                for (int i = 1; i < CorpseParts.values().length; i++) {
                    CorpseParts slot = CorpseParts.values()[i];
                    if (this.corpseInventory.putIfAbsent(slot, part) == null) break;
                }
            } else
                this.corpseInventory.put(((CorpsePartItem) part.getItem()).getType(), part);
            return true;
        }
        return false;
    }

    public boolean clearPart(CorpseParts slotType) {
        if (!ItemStack.EMPTY.equals(getPartOrEmpty(slotType))) {
            this.corpseInventory.remove(slotType);
            return true;
        }
        return false;
    }

    @Nullable
    public ItemStack getPart(CorpseParts partType) {
        return this.corpseInventory.get(partType);
    }

    public ItemStack getPartOrEmpty(CorpseParts partType) {
        if (this.corpseInventory.get(partType) != null) {
            return this.corpseInventory.get(partType);
        } else return ItemStack.EMPTY;
    }

    @Override
    public void syncToPlayer(ServerPlayer entityAsPlayer) {
        PacketDistributor.sendToPlayer(entityAsPlayer, new CorpseSyncPacket(entityAsPlayer.getId(), serializeItems()));
    }

    @Override
    public void onPlayerClone(Player newPlayer, boolean wasDeath) {
        CorpseHolder newData = get(newPlayer);
        newData.corpseInventory = this.corpseInventory;
    }

    @Override
    public void syncToTracking(ServerPlayer trackingPlayer) {
        CorpseHolder newData = get(trackingPlayer);
        newData.corpseInventory = this.corpseInventory;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        return serializeItems();
    }

    public CompoundTag serializeItems() {
        CompoundTag nbt = new CompoundTag();

        ListTag inventory = new ListTag();
        corpseInventory.forEach((key, value) -> {
            if (!ItemStack.EMPTY.equals(value) && value != null) {
                CompoundTag slot = new CompoundTag();
                slot.putString("Slot", key.toString());
                inventory.add(value.save(this.player.registryAccess(), slot));
            }
        });

        nbt.put("CorpseInventory", inventory);
        return nbt;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag compoundTag) {
        deserializeItems(compoundTag);
    }

    public void deserializeItems(CompoundTag compoundTag) {
        this.corpseInventory.clear();

        ListTag inventory = compoundTag.getList("CorpseInventory", ListTag.TAG_COMPOUND);
        for (int i = 0; i < inventory.size(); i++) {
            CompoundTag slot = inventory.getCompound(i);
            CorpseParts part = CorpseParts.valueOf(slot.getString("Slot"));
            ItemStack itemStack = ItemStack.parse(this.player.registryAccess(), slot).orElse(ItemStack.EMPTY);
            this.corpseInventory.put(part, itemStack);
        }
    }

    public static CorpseHolder get(Player entity) {
        return entity.getData(AddonDataAttachmentTypes.CORPSE_HOLDER);
    }

    @Nullable
    public static CorpseHolder getIfPresent(Player entity) {
        return ComponentUtil.getExistingDataOrNull(entity, AddonDataAttachmentTypes.CORPSE_HOLDER);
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
