package com.bocrc.ripples_balls.jojoimpl.body_parts;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import com.bocrc.ripples_balls.RipplesAddon;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.saveddata.SavedData;

public class BodyPartsServerData extends SavedData {
	private final Map<EntityType<?>, Set<BodyPartType>> _typeParts = new HashMap<>();

	public Set<BodyPartType> getDetachableParts(EntityType<?> type) {
		return _typeParts.getOrDefault(type, EnumSet.noneOf(BodyPartType.class));
	}

	public void addFromClient(Map<ResourceLocation, Integer> fromClient) {
		for (var entry : fromClient.entrySet()) {
			EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(entry.getKey()).orElse(null);
			if (type == null) continue;
			Set<BodyPartType> parts = BodyPartType.fromMask(entry.getValue());
			if (!parts.equals(_typeParts.get(type))) {
				_typeParts.put(type, parts);
				setDirty();
			}
		}
	}

	@Override
	public CompoundTag save(CompoundTag nbt, HolderLookup.Provider registries) {
		CompoundTag typesNbt = new CompoundTag();
		for (var entry : _typeParts.entrySet()) {
			typesNbt.putInt(BuiltInRegistries.ENTITY_TYPE.getKey(entry.getKey()).toString(), BodyPartType.toMask(entry.getValue()));
		}
		nbt.put("EntityTypes", typesNbt);
		return nbt;
	}

	public static BodyPartsServerData load(CompoundTag nbt, HolderLookup.Provider registries) {
		BodyPartsServerData data = new BodyPartsServerData();
		CompoundTag typesNbt = nbt.getCompound("EntityTypes");
		for (String key : typesNbt.getAllKeys()) {
			ResourceLocation id = ResourceLocation.tryParse(key);
			if (id == null) continue;
			BuiltInRegistries.ENTITY_TYPE.getOptional(id).ifPresent(type -> data._typeParts.put(type, BodyPartType.fromMask(typesNbt.getInt(key))));
		}
		return data;
	}

	public static BodyPartsServerData get(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(
				new SavedData.Factory<>(BodyPartsServerData::new, BodyPartsServerData::load), RipplesAddon.MOD_ID + "_body_parts");
	}
}
