package com.bocrc.ripples_balls.jojoimpl.stands.mandom.data;

import com.bocrc.ripples_balls.RipplesAddon;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MandomPendingRestores extends SavedData {
    private final Map<UUID, PendingDataToRestore> _pending = new HashMap<>();

    public void put(ResourceKey<Level> dimension, EntitySnapshot snapshot) {
        _pending.put(snapshot.uuid(), new PendingDataToRestore(dimension, snapshot));
        setDirty();
    }

    @Nullable
    public MandomPendingRestores.PendingDataToRestore take(UUID uuid) {
        PendingDataToRestore pendingDataToRestore = _pending.remove(uuid);
        if (pendingDataToRestore != null) {
            setDirty();
        }
        return pendingDataToRestore;
    }

    @Override
    public CompoundTag save(CompoundTag nbt, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (PendingDataToRestore pendingDataToRestore : _pending.values()) {
            EntitySnapshot snapshot = pendingDataToRestore.snapshot();
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Player", snapshot.uuid());
            entry.putString("Dimension", pendingDataToRestore.dimension().location().toString());
            entry.putInt("Tick", snapshot.tick());
            entry.putString("Type", snapshot.entityTypeId());
            entry.putDouble("X", snapshot.position().x);
            entry.putDouble("Y", snapshot.position().y);
            entry.putDouble("Z", snapshot.position().z);
            entry.put("Nbt", snapshot.serializedNbt());
            list.add(entry);
        }
        nbt.put("Pending", list);
        return nbt;
    }

    public static MandomPendingRestores load(CompoundTag nbt, HolderLookup.Provider registries) {
        MandomPendingRestores data = new MandomPendingRestores();
        for (Tag tag : nbt.getList("Pending", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) tag;
            ResourceLocation dimension = ResourceLocation.tryParse(entry.getString("Dimension"));
            if (dimension == null || !entry.hasUUID("Player")) continue;
            UUID uuid = entry.getUUID("Player");
            EntitySnapshot snapshot = new EntitySnapshot(entry.getInt("Tick"), uuid, entry.getString("Type"), entry.getCompound("Nbt"),
                    new Vec3(entry.getDouble("X"), entry.getDouble("Y"), entry.getDouble("Z")), false, false, false);
            data._pending.put(uuid, new PendingDataToRestore(ResourceKey.create(Registries.DIMENSION, dimension), snapshot));
        }
        return data;
    }

    public record PendingDataToRestore(ResourceKey<Level> dimension, EntitySnapshot snapshot) {}

    public static MandomPendingRestores get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(MandomPendingRestores::new, MandomPendingRestores::load), RipplesAddon.MOD_ID + "_mandom_pending_restores");
    }
}
