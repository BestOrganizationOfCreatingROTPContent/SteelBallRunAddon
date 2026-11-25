package com.bocrc.ripples_balls.entity.structure;

import com.bocrc.ripples_balls.RipplesAddon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class StructureEntityTemplate {
	private static final Map<ResourceLocation, StructureEntityTemplate> CACHE = new HashMap<>();
	public final Map<BlockPos, BlockState> blocks = new HashMap<>();
	public final Set<BlockPos> voids = new HashSet<>();
	public Vec3i size = Vec3i.ZERO;

	public static synchronized StructureEntityTemplate get(ResourceLocation id) {
		return CACHE.computeIfAbsent(id, StructureEntityTemplate::load);
	}

	private static StructureEntityTemplate load(ResourceLocation id) {
		StructureEntityTemplate template = new StructureEntityTemplate();
		String path = "/data/" + id.getNamespace() + "/structure/" + id.getPath() + ".nbt";
		try (InputStream stream = StructureEntityTemplate.class.getResourceAsStream(path)) {
			if (stream == null) {
				RipplesAddon.LOGGER.error("structure entity template {} not found", path);
				return template;
			}

			CompoundTag tag = NbtIo.readCompressed(stream, NbtAccounter.unlimitedHeap());
			ListTag sizeTag = tag.getList("size", Tag.TAG_INT);
			template.size = new Vec3i(sizeTag.getInt(0), sizeTag.getInt(1), sizeTag.getInt(2));

			ListTag paletteTag = tag.contains("palette") ? tag.getList("palette", Tag.TAG_COMPOUND) : tag.getList("palettes", Tag.TAG_LIST).getList(0);
			List<BlockState> palette = new ArrayList<>();
			for (Tag state : paletteTag) palette.add(NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), (CompoundTag) state));

			for (Tag t : tag.getList("blocks", Tag.TAG_COMPOUND)) {
				CompoundTag block = (CompoundTag) t;
				BlockState state = palette.get(block.getInt("state"));
				ListTag pos = block.getList("pos", Tag.TAG_INT);
				BlockPos local = new BlockPos(pos.getInt(0), pos.getInt(1), pos.getInt(2));
				if (state.is(Blocks.STRUCTURE_VOID)) {
					template.voids.add(local);
					continue;
				}
				if (state.isAir()) continue;
				template.blocks.put(local, state);
			}
		} catch (Exception e) {
			RipplesAddon.LOGGER.error("failed to load structure entity template {}", path, e);
		}
		return template;
	}
}
