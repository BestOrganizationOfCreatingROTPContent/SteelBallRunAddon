package com.bocrc.ripples_balls.jojoimpl.stands.mandom.data;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.network.MandomResetDeathTimePacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class RewindContext {
    public static final int HISTORY_TICKS = 120;
    public static final int DEFAULT_RADIUS = 128;
    public static final int ENTITY_SNAPSHOT_INTERVAL = 2;

    private static final Map<String, RewindContext> CONTEXTS = new ConcurrentHashMap<>();

    private final Map<BlockPos, Deque<BlockChangeRecord>> blockHistory = new HashMap<>();
    private final Map<UUID, EntityTimeline> entityHistory = new HashMap<>();
    private List<Vec3> trackedCenters = List.of();

    private boolean rewinding;
    private int targetTick;
    private int trackingRadius = DEFAULT_RADIUS;

    public static RewindContext get(ServerLevel level) {
        return CONTEXTS.computeIfAbsent(level.dimension().location().toString(), key -> new RewindContext());
    }

    @Nullable
    public static RewindContext get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            return get(serverLevel);
        }
        return null;
    }

    public boolean isRewinding() {
        return rewinding;
    }

    public void updateTracking(Collection<? extends Entity> centers, int radius) {
        trackingRadius = radius;
        if (centers.isEmpty()) {
            trackedCenters = List.of();
            return;
        }

        List<Vec3> positions = new ArrayList<>(centers.size());
        for (Entity entity : centers) {
            positions.add(entity.position());
        }
        trackedCenters = List.copyOf(positions);
    }

    public void prune(int currentTick) {
        int minTick = Math.max(0, currentTick - HISTORY_TICKS);

        Iterator<Map.Entry<BlockPos, Deque<BlockChangeRecord>>> blockIterator = blockHistory.entrySet().iterator();
        while (blockIterator.hasNext()) {
            Deque<BlockChangeRecord> records = blockIterator.next().getValue();
            while (!records.isEmpty() && records.peekFirst().tick() < minTick) {
                records.removeFirst();
            }
            if (records.isEmpty()) {
                blockIterator.remove();
            }
        }

        Iterator<Map.Entry<UUID, EntityTimeline>> entityIterator = entityHistory.entrySet().iterator();
        while (entityIterator.hasNext()) {
            EntityTimeline timeline = entityIterator.next().getValue();
            timeline.prune(minTick);
            if (timeline.isEmpty()) {
                entityIterator.remove();
            }
        }
    }

    public void captureBlockChange(ServerLevel level, BlockPos pos, BlockState oldState) {
        if (rewinding || !isTracked(pos)) {
            return;
        }

        blockHistory.computeIfAbsent(pos.immutable(), key -> new ArrayDeque<>())
                .addLast(new BlockChangeRecord(pos, level.getServer().getTickCount(), oldState, saveBlockEntity(level, pos)));
    }

    public void captureTrackedEntities(ServerLevel level, Collection<? extends Entity> centers) {
        if (rewinding || centers.isEmpty()) {
            return;
        }

        Set<UUID> captured = new HashSet<>();
        for (Entity center : centers) {
            AABB bounds = center.getBoundingBox().inflate(trackingRadius);
            for (Entity entity : level.getEntities((Entity) null, bounds, this::shouldTrackEntity)) {
                if (captured.add(entity.getUUID())) {
                    captureEntitySnapshot(level, entity, false);
                }
            }
        }
    }

    public void captureEntitySnapshot(ServerLevel level, Entity entity, boolean removed) {
        if (rewinding || !shouldTrackEntity(entity)) {
            return;
        }

        boolean alreadyTracked = entityHistory.containsKey(entity.getUUID());
        if (!alreadyTracked && !isTracked(entity.position())) {
            return;
        }

        int currentTick = level.getServer().getTickCount();
        int minTick = Math.max(0, currentTick - HISTORY_TICKS);
        entityHistory.computeIfAbsent(entity.getUUID(), uuid -> new EntityTimeline())
                .recordSnapshot(createSnapshot(entity, removed, currentTick), minTick);
    }

    public void rewind(ServerLevel level, Entity centerEntity) {
        if (rewinding) {
            return;
        }

        targetTick = Math.max(0, level.getServer().getTickCount() - HISTORY_TICKS);
        Vec3 center = centerEntity.position();
        double radiusSqr = (double) trackingRadius * trackingRadius;

        rewinding = true;
        try {
            restoreBlocks(level, center, radiusSqr);
            restoreEntities(level, center, radiusSqr);
            discardFutureHistory(center, radiusSqr);
        }
        finally {
            rewinding = false;
        }
    }

    private void restoreBlocks(ServerLevel level, Vec3 center, double radiusSqr) {
        List<BlockChangeRecord> restores = new ArrayList<>();
        for (Map.Entry<BlockPos, Deque<BlockChangeRecord>> entry : blockHistory.entrySet()) {
            if (entry.getKey().distToCenterSqr(center) > radiusSqr) {
                continue;
            }

            BlockChangeRecord targetRecord = null;
            for (BlockChangeRecord record : entry.getValue()) {
                if (record.tick() > targetTick) {
                    targetRecord = record;
                    break;
                }
            }

            if (targetRecord != null) {
                restores.add(targetRecord);
            }
        }

        for (BlockChangeRecord record : restores) {
            level.setBlock(record.pos(), record.oldState(), 3);
        }

        for (BlockChangeRecord record : restores) {
            restoreBlockEntity(level, record);
        }
    }

    private void restoreEntities(ServerLevel level, Vec3 center, double radiusSqr) {
        Map<UUID, EntitySnapshot> targetSnapshots = new HashMap<>();
        for (Map.Entry<UUID, EntityTimeline> entry : entityHistory.entrySet()) {
            EntitySnapshot snapshot = entry.getValue().snapshotAtOrBefore(targetTick);
            if (snapshot == null || snapshot.removed() || snapshot.position().distanceToSqr(center) > radiusSqr) {
                continue;
            }
            targetSnapshots.put(entry.getKey(), snapshot);
        }

        AABB affectedBox = AABB.ofSize(center, trackingRadius * 2.0, trackingRadius * 2.0, trackingRadius * 2.0);
        for (Entity entity : level.getEntities((Entity) null, affectedBox, this::shouldTrackEntity)) {
            if (entity instanceof ServerPlayer) {
                continue;
            }

            if (!targetSnapshots.containsKey(entity.getUUID())) {
                entity.remove(Entity.RemovalReason.DISCARDED);
            }
        }

        for (EntitySnapshot snapshot : targetSnapshots.values()) {
            Entity entity = level.getEntity(snapshot.uuid());
            if (entity == null) {
                entity = createEntity(level, snapshot);
                if (entity == null) {
                    RipplesAddon.getLogger().warn("Failed to recreate rewound entity {}", snapshot.entityTypeId());
                    continue;
                }
                level.tryAddFreshEntityWithPassengers(entity);
                continue;
            }
            loadEntitySnapshot(entity, snapshot);
        }
    }

    private void discardFutureHistory(Vec3 center, double radiusSqr) {
        Iterator<Map.Entry<BlockPos, Deque<BlockChangeRecord>>> blockIterator = blockHistory.entrySet().iterator();
        while (blockIterator.hasNext()) {
            Map.Entry<BlockPos, Deque<BlockChangeRecord>> entry = blockIterator.next();
            if (entry.getKey().distToCenterSqr(center) > radiusSqr) {
                continue;
            }

            Deque<BlockChangeRecord> records = entry.getValue();
            while (!records.isEmpty() && records.peekLast().tick() > targetTick) {
                records.removeLast();
            }
            if (records.isEmpty()) {
                blockIterator.remove();
            }
        }

        Iterator<Map.Entry<UUID, EntityTimeline>> entityIterator = entityHistory.entrySet().iterator();
        while (entityIterator.hasNext()) {
            EntityTimeline timeline = entityIterator.next().getValue();
            if (!timeline.hasSnapshotInRange(center, radiusSqr)) {
                continue;
            }

            timeline.discardSnapshotsAfter(targetTick);
            if (timeline.isEmpty()) {
                entityIterator.remove();
            }
        }
    }

    private boolean shouldTrackEntity(Entity entity) {
        return entity instanceof LivingEntity || entity instanceof ItemEntity || entity instanceof Projectile;
    }

    private boolean isTracked(BlockPos pos) {
        double radiusSqr = (double) trackingRadius * trackingRadius;
        for (Vec3 center : trackedCenters) {
            if (pos.distToCenterSqr(center) <= radiusSqr) {
                return true;
            }
        }
        return false;
    }

    private boolean isTracked(Vec3 position) {
        double radiusSqr = (double) trackingRadius * trackingRadius;
        for (Vec3 center : trackedCenters) {
            if (position.distanceToSqr(center) <= radiusSqr) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    private CompoundTag saveBlockEntity(ServerLevel level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity == null ? null : blockEntity.saveWithFullMetadata(level.registryAccess());
    }

    private void restoreBlockEntity(ServerLevel level, BlockChangeRecord record) {
        if (record.oldBlockEntityNbt() == null) {
            level.removeBlockEntity(record.pos());
            return;
        }

        BlockEntity blockEntity = level.getBlockEntity(record.pos());
        if (blockEntity == null) {
            return;
        }

        clearContainer(blockEntity);
        blockEntity.loadWithComponents(record.oldBlockEntityNbt().copy(), level.registryAccess());
        blockEntity.setChanged();
        level.sendBlockUpdated(record.pos(), level.getBlockState(record.pos()), level.getBlockState(record.pos()), 3);
    }

    private void clearContainer(BlockEntity blockEntity) {
        if (!(blockEntity instanceof Container container)) {
            return;
        }

        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            container.setItem(slot, ItemStack.EMPTY);
        }
    }

    private EntitySnapshot createSnapshot(Entity entity, boolean removed, int tick) {
        CompoundTag tag = entity.saveWithoutId(new CompoundTag());
        tag.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());
        return new EntitySnapshot(tick, entity.getUUID(), tag.getString("id"), tag, entity.position(), removed);
    }

    @Nullable
    private Entity createEntity(ServerLevel level, EntitySnapshot snapshot) {
        CompoundTag tag = snapshot.serializedNbt().copy();
        tag.putString("id", snapshot.entityTypeId());
        if (tag.contains("neoforge:attachments")) {
            tag.remove("neoforge:attachments");
        }
        return EntityType.loadEntityRecursive(tag, level, entity -> entity);
    }

    private void loadEntitySnapshot(Entity entity, EntitySnapshot snapshot) {
        if (entity instanceof LivingEntity livingEntity) {
            if (livingEntity.deathTime > 0) {
                livingEntity.deathTime = 0;
                PacketDistributor.sendToAllPlayers(new MandomResetDeathTimePacket(livingEntity.getId()));
            }
        }

        if (entity instanceof ServerPlayer serverPlayer) {
            loadPlayerSnapshot(serverPlayer, snapshot);
            return;
        }

        CompoundTag tag = snapshot.serializedNbt().copy();
        if (tag.contains("neoforge:attachments")) {
            tag.remove("neoforge:attachments");
        }

        entity.load(tag);
    }

    private void loadPlayerSnapshot(ServerPlayer player, EntitySnapshot snapshot) {
        CompoundTag tag = snapshot.serializedNbt().copy();
        if (tag.contains("neoforge:attachments")) {
            tag.remove("neoforge:attachments");
        }

        player.load(tag);

        Vec3 position = snapshot.position();
        player.connection.teleport(position.x, position.y, position.z, player.getYRot(), player.getXRot());
        player.serverLevel().getChunkSource().move(player);
        player.onUpdateAbilities();
        player.inventoryMenu.broadcastChanges();
        if (player.containerMenu != player.inventoryMenu) {
            player.containerMenu.broadcastChanges();
        }
    }
}
