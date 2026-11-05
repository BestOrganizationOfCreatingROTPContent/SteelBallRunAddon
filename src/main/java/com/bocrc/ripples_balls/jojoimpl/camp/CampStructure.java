package com.bocrc.ripples_balls.jojoimpl.camp;

import java.util.Optional;

import com.bocrc.ripples_balls.init.AddonStructureTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

public class CampStructure extends Structure {
	public static final MapCodec<CampStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			settingsCodec(instance),
			StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(structure -> structure.startPool),
			Codec.intRange(0, 8).fieldOf("radius").forGetter(structure -> structure.radius),
			Codec.intRange(0, 32).fieldOf("max_height_difference").forGetter(structure -> structure.maxHeightDifference))
			.apply(instance, CampStructure::new));

	public Holder<StructureTemplatePool> startPool;
	public int radius;
	public int maxHeightDifference;

	public CampStructure(StructureSettings settings, Holder<StructureTemplatePool> startPool, int radius, int maxHeightDifference) {
		super(settings);
		this.startPool = startPool;
		this.radius = radius;
		this.maxHeightDifference = maxHeightDifference;
	}

	@Override
	public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		return JigsawPlacement.addPieces(context, startPool, Optional.empty(), 1, context.chunkPos().getWorldPosition(), false,
				Optional.of(Heightmap.Types.WORLD_SURFACE_WG), 80, PoolAliasLookup.EMPTY, DimensionPadding.ZERO, LiquidSettings.APPLY_WATERLOGGING)
				.filter(stub -> isFlatDryGround(context, stub.position()));
	}

	protected boolean isFlatDryGround(GenerationContext context, BlockPos center) {
		ChunkGenerator generator = context.chunkGenerator();
		int step = Math.max(radius / 2, 1);
		int min = Integer.MAX_VALUE;
		int max = Integer.MIN_VALUE;
		for (int dx = -radius; dx <= radius; dx += step) {
			for (int dz = -radius; dz <= radius; dz += step) {
				int x = center.getX() + dx;
				int z = center.getZ() + dz;
				int surface = generator.getFirstFreeHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
				int ground = generator.getFirstFreeHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
				if (surface != ground) return false;
				min = Math.min(min, ground);
				max = Math.max(max, ground);
			}
		}
		return max - min <= maxHeightDifference;
	}

	@Override
	public StructureType<?> type() {
		return AddonStructureTypes.CAMP.get();
	}
}
