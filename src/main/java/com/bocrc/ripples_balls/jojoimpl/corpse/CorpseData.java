package com.bocrc.ripples_balls.jojoimpl.corpse;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.network.toClient.SyncCorpseDataPacket;
import com.github.standobyte.jojo.entityattachment.ComponentUtil;
import com.github.standobyte.jojo.entityattachment.SynchronizablePlayerData;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.AttributeUtil;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.EnumMap;

public class CorpseData implements INBTSerializable<CompoundTag>, SynchronizablePlayerData {
    protected final Player player;

    private final CorpseInventory corpseInventory = new CorpseInventory(this, CorpseInventory.CorpseParts.values().length - 1);
    private boolean hadCorpse;
    public String tempStand = "";
    public EnumMap<CorpseInventory.CorpseParts, String> rolledStands = new EnumMap<>(CorpseInventory.CorpseParts.class);

    public CorpseData(Player player) {
        this.player = player;
        addSynchronization(this.player);
    }
    public CorpseInventory getInventory() {
        return corpseInventory;
    }

    public boolean hadCorpse() { return hadCorpse; }

    public void setHadCorpse(boolean hadCorpse) { this.hadCorpse = hadCorpse; }

    @Override
    public void syncToPlayer(ServerPlayer entityAsPlayer) {
        PacketDistributor.sendToPlayer(entityAsPlayer, new SyncCorpseDataPacket(entityAsPlayer.getId(), this.hadCorpse, this.tempStand, this.corpseInventory.copyItems()));
    }

    @Override
    public void onPlayerClone(Player newPlayer, boolean wasDeath) {
        CorpseData newData = get(newPlayer);

        if (wasDeath) newData.getInventory().copyFrom(this.corpseInventory);
        newData.setHadCorpse(this.hadCorpse);
        newData.tempStand = this.tempStand;
        newData.rolledStands.putAll(this.rolledStands);
    }

    @Override
    public void syncToTracking(ServerPlayer trackingPlayer) {}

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
        CompoundTag nbt = new CompoundTag();

        nbt.put("Inventory", this.corpseInventory.serializeNBT(provider));
        nbt.putBoolean("HadCorpse", this.hadCorpse);
        nbt.putString("TempStand", this.tempStand);
        CompoundTag rolled = new CompoundTag();
        this.rolledStands.forEach((part, stand) -> rolled.putString(part.name(), stand));
        nbt.put("RolledStands", rolled);

        return nbt;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag compoundTag) {
        this.hadCorpse = compoundTag.getBoolean("HadCorpse");
        this.tempStand = compoundTag.getString("TempStand");
        this.rolledStands.clear();
        CompoundTag rolled = compoundTag.getCompound("RolledStands");
        for (CorpseInventory.CorpseParts part : CorpseInventory.CorpseParts.values()) {
            if (rolled.contains(part.name())) {
                this.rolledStands.put(part, rolled.getString(part.name()));
            }
        }
        this.corpseInventory.deserializeNBT(provider, compoundTag.getCompound("Inventory"));

        updateAttributes();
    }

    public static CorpseData get(Player entity) {
        return entity.getData(AddonDataAttachmentTypes.CORPSE_HOLDER);
    }

    public static Component withTemporaryMark(Power<?> power, Component name) {
        if (!(power instanceof StandPower) || !power.hasPower() || !(power.getUser() instanceof Player player)) return name;
        CorpseData data = getIfPresent(player);
        if (data == null || !power.getPowerType().getId().toString().equals(data.tempStand)) return name;
        return Component.translatable("ripples_balls.stand.temporary", name);
    }

    @Nullable
    public static CorpseData getIfPresent(Player entity) {
        return ComponentUtil.getExistingDataOrNull(entity, AddonDataAttachmentTypes.CORPSE_HOLDER);
    }
}
