package com.bocrc.ripples_balls.jojoimpl.stands.civil_war.guilt;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.network.toClient.SyncGuiltPacket;
import com.github.standobyte.jojo.entityattachment.SynchronizablePlayerData;
import com.github.standobyte.jojo.entityattachment.TickingEntityData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class GuiltData implements INBTSerializable<CompoundTag>, TickingEntityData, SynchronizablePlayerData {
    private LivingEntity livingEntity;
    public final List<Guilt> guilts = new ArrayList<>();
    public final Set<UUID> attackedFirstBy = new HashSet<>();

    public GuiltData(LivingEntity entity){
        livingEntity = entity;
        addSynchronization(entity);
        addTicking(entity);
    }

    public void add(Guilt guilt) {
        addToList(guilt);
        syncToAll();
    }

    public void transferTo(GuiltData other) {
        guilts.forEach(other::addToList);
        guilts.clear();
        other.syncToAll();
        syncToAll();
    }

    private void addToList(Guilt guilt) {
        if (guilts.size() >= 64) guilts.remove(0);
        guilts.add(guilt);
    }

    private void syncToAll() {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(livingEntity, syncPacket());
    }

    private SyncGuiltPacket syncPacket() {
        CompoundTag tag = serializeNBT(livingEntity.registryAccess());
        ListTag guiltsTag = tag.getList("Guilts", Tag.TAG_COMPOUND);
        for (int i = 0; i < guiltsTag.size(); i++) {
            guiltsTag.getCompound(i).remove("Victim");
        }
        return new SyncGuiltPacket(livingEntity.getId(), tag);
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        ListTag guiltsTag = new ListTag();
        for (Guilt guilt : guilts) {
            guiltsTag.add(guilt.toNBT(provider));
        }
        tag.put("Guilts", guiltsTag);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        guilts.clear();
        ListTag guiltsTag = nbt.getList("Guilts", Tag.TAG_COMPOUND);
        for (int i = 0; i < guiltsTag.size(); i++) {
            guilts.add(Guilt.fromNBT(guiltsTag.getCompound(i), provider));
        }
    }

    @Override
    public void syncToPlayer(ServerPlayer entityAsPlayer) {
        if (!guilts.isEmpty()) PacketDistributor.sendToPlayer(entityAsPlayer, syncPacket());
    }

    @Override
    public void onPlayerClone(Player newPlayer, boolean wasDeath) {
        get(newPlayer).guilts.addAll(guilts);
    }

    @Override
    public void syncToTracking(ServerPlayer trackingPlayer) {
        if (!guilts.isEmpty()) PacketDistributor.sendToPlayer(trackingPlayer, syncPacket());
    }

    @Override
    public void tick() {
        if (!livingEntity.level().isClientSide && livingEntity.isInWaterOrRain() && !guilts.isEmpty()) {
            guilts.clear();
            syncToAll();
        }
    }

    public static GuiltData get(LivingEntity entity) {
        return entity.getData(AddonDataAttachmentTypes.GUILT);
    }

    public enum GuiltType {
        LOST_ITEM,
        BROKEN_ITEM,
        DEAD_PET,
        DEAD_OWNER,
        KILLED
    }

    public static class Guilt {
        public final GuiltType guiltType;
        public final Component name;
        public final ItemStack item;
        public final CompoundTag victim;
        public final ResourceKey<Level> dimension;
        public final BlockPos pos;
        public final long gameTime;

        private Guilt(GuiltType guiltType, Component name, ItemStack item, CompoundTag victim, ResourceKey<Level> dimension, BlockPos pos, long gameTime) {
            this.guiltType = guiltType;
            this.name = name;
            this.item = item;
            this.victim = victim;
            this.dimension = dimension;
            this.pos = pos;
            this.gameTime = gameTime;
        }

        public static Guilt of(GuiltType guiltType, ItemStack stack, Entity where) {
            return new Guilt(guiltType, stack.getHoverName(), stack.copy(), new CompoundTag(),
                    where.level().dimension(), where.blockPosition(), where.level().getGameTime());
        }

        public static Guilt of(GuiltType guiltType, LivingEntity victim) {
            CompoundTag victimTag = victim instanceof Player ? new CompoundTag() : victim.saveWithoutId(new CompoundTag());
            victimTag.putUUID("UUID", victim.getUUID());
            victimTag.putString("id", EntityType.getKey(victim.getType()).toString());
            return new Guilt(guiltType, victim.getName(), ItemStack.EMPTY, victimTag,
                    victim.level().dimension(), victim.blockPosition(), victim.level().getGameTime());
        }

        public CompoundTag toNBT(HolderLookup.Provider provider) {
            CompoundTag tag = new CompoundTag();
            tag.putString("Kind", guiltType.name());
            tag.putString("Name", Component.Serializer.toJson(name, provider));
            tag.put("Item", item.saveOptional(provider));
            tag.put("Victim", victim);
            tag.putString("Dimension", dimension.location().toString());
            tag.putLong("Pos", pos.asLong());
            tag.putLong("GameTime", gameTime);
            return tag;
        }

        public static Guilt fromNBT(CompoundTag tag, HolderLookup.Provider provider) {
            return new Guilt(
                    GuiltType.valueOf(tag.getString("Kind")),
                    Component.Serializer.fromJson(tag.getString("Name"), provider),
                    ItemStack.parseOptional(provider, tag.getCompound("Item")),
                    tag.getCompound("Victim"),
                    ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(tag.getString("Dimension"))),
                    BlockPos.of(tag.getLong("Pos")),
                    tag.getLong("GameTime"));
        }
    }
}
