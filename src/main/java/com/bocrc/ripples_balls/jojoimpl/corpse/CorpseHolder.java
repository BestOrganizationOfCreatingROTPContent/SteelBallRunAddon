package com.bocrc.ripples_balls.jojoimpl.corpse;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.github.standobyte.jojo.entityattachment.ComponentUtil;
import com.github.standobyte.jojo.entityattachment.SynchronizablePlayerData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.INBTSerializable;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;

public class CorpseHolder implements INBTSerializable<CompoundTag>, SynchronizablePlayerData {
    protected final Player entity;

    private Map<CorpseParts, ItemStack> corpseInventory = new EnumMap<>(CorpseParts.class);

    public CorpseHolder(Player entity) {
        this.entity = entity;
    }

    @Override
    public void syncToPlayer(ServerPlayer entityAsPlayer) {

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
        CompoundTag nbt = new CompoundTag();

        ListTag inventory = new ListTag();
        corpseInventory.forEach((key, value) -> {
            CompoundTag slot = new CompoundTag();
            slot.putString("Slot", key.toString());
            inventory.add(value.save(this.entity.registryAccess(), slot));
        });

        nbt.put("CorpseInventory", inventory);
        return nbt;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag compoundTag) {
        this.corpseInventory.clear();

        ListTag inventory = compoundTag.getList("CorpseInventory", ListTag.TAG_COMPOUND);
        for (int i = 0; i < inventory.size(); i++) {
            CompoundTag slot = inventory.getCompound(i);
            CorpseParts part = CorpseParts.valueOf(slot.getString("Slot"));
            ItemStack itemStack = ItemStack.parse(this.entity.registryAccess(), slot).orElse(ItemStack.EMPTY);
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
