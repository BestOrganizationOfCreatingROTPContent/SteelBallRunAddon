package com.bocrc.ripples_balls.jojoimpl.corpse;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.github.standobyte.jojo.entityattachment.ComponentUtil;
import com.github.standobyte.jojo.entityattachment.SynchronizablePlayerData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.AttributeUtil;
import net.neoforged.neoforge.common.util.INBTSerializable;

import javax.annotation.Nullable;

public class CorpseData implements INBTSerializable<CompoundTag>, SynchronizablePlayerData {
    protected final Player player;

    private final CorpseInventory corpseInventory = new CorpseInventory(this, CorpseInventory.CorpseParts.values().length - 1);

    public CorpseData(Player player) {
        this.player = player;
        addSynchronization(this.player);
    }
    public CorpseInventory getInventory() {
        return corpseInventory;
    }


    @Override
    public void syncToPlayer(ServerPlayer entityAsPlayer) {

    }

    @Override
    public void onPlayerClone(Player newPlayer, boolean wasDeath) {
        CorpseData newData = get(newPlayer);

        if (wasDeath) newData.getInventory().copyFrom(this.corpseInventory);
    }

    @Override
    public void syncToTracking(ServerPlayer trackingPlayer) {
        CorpseData newData = get(trackingPlayer);
    }

    private void updateAttributes() {
        this.corpseInventory.forEach((part, item) -> {
            AttributeUtil.getSortedModifiers(item, EquipmentSlotGroup.ANY).forEach((attr, modifier) -> {
                if (this.player.getAttribute(attr) != null) {
                    this.player.getAttribute(attr).addOrUpdateTransientModifier(modifier);
                }
            });
        });
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        return this.corpseInventory.serializeNBT(provider);
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag compoundTag) {
        this.corpseInventory.deserializeNBT(provider, compoundTag);
        updateAttributes();
    }

    public static CorpseData get(Player entity) {
        return entity.getData(AddonDataAttachmentTypes.CORPSE_HOLDER);
    }

    @Nullable
    public static CorpseData getIfPresent(Player entity) {
        return ComponentUtil.getExistingDataOrNull(entity, AddonDataAttachmentTypes.CORPSE_HOLDER);
    }
}
