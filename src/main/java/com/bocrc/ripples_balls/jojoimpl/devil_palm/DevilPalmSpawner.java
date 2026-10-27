package com.bocrc.ripples_balls.jojoimpl.devil_palm;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class DevilPalmSpawner {
	private static final Map<UUID, Vec3> lastPos = new HashMap<>();
	private static final Map<UUID, Integer> omenSeconds = new HashMap<>();

	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
		ServerLevel level = player.serverLevel();
		BlockPos pos = player.blockPosition();
		Vec3 prev = lastPos.put(player.getUUID(), player.position());

		if (player.isSpectator() || !level.isDay() || level.isRaining() || !level.canSeeSky(pos) || !isDesertOrBadlands(level, pos)) {
			omenSeconds.remove(player.getUUID());
			return;
		}

		if (player.hasEffect(MobEffects.BAD_OMEN)) {
			if (prev == null || prev.distanceToSqr(player.position()) > 4) {
				omenSeconds.remove(player.getUUID());
				return;
			}
			if (omenSeconds.merge(player.getUUID(), 1, Integer::sum) < 30) return;
			omenSeconds.remove(player.getUUID());
			if (trySpawn(player)) player.removeEffect(MobEffects.BAD_OMEN);
		}
		else {
			omenSeconds.remove(player.getUUID());
			if (player.getRandom().nextInt(3000) == 0) trySpawn(player);
		}
	}

	@SubscribeEvent
	public static void registerCommands(RegisterCommandsEvent event) {
		if (FMLEnvironment.production) return;
		event.getDispatcher().register(Commands.literal("devil_palm").requires(source -> source.hasPermission(2))
				.then(Commands.literal("spawn").executes(ctx -> {
					if (trySpawn(ctx.getSource().getPlayerOrException())) return 1;
					ctx.getSource().sendFailure(Component.literal("no place found (or there is one nearby already)"));
					return 0;
				})));
	}

	private static boolean isDesertOrBadlands(ServerLevel level, BlockPos pos) {
		return level.getBiome(pos).is(Biomes.DESERT) || level.getBiome(pos).is(BiomeTags.IS_BADLANDS);
	}

	public static boolean trySpawn(ServerPlayer player) {
		ServerLevel level = player.serverLevel();
		if (!level.getEntitiesOfClass(DevilPalmEntity.class, player.getBoundingBox().inflate(256, 512, 256)).isEmpty()) return false;

		Vec3 pos = player.position();
		for (int i = 0; i < 12; i++) {
			double angle = player.getRandom().nextDouble() * Math.PI * 2;
			double dist = 48 + player.getRandom().nextDouble() * 32;
			int x = (int) (pos.x + Math.cos(angle) * dist);
			int z = (int) (pos.z + Math.sin(angle) * dist);
			if (!level.hasChunk(x >> 4, z >> 4)) continue;
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
			BlockPos ground = new BlockPos(x, y - 1, z);
			if (!(level.getBlockState(ground).is(BlockTags.SAND) || level.getBlockState(ground).is(BlockTags.TERRACOTTA)) || !isDesertOrBadlands(level, ground)) continue;

			boolean flat = true;
			for (int dx = -9; dx <= 9 && flat; dx += 9) {
				for (int dz = -8; dz <= 8 && flat; dz += 8) {
					if (!level.hasChunk((x + dx) >> 4, (z + dz) >> 4) || Math.abs(level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + dx, z + dz) - y) > 1) flat = false;
				}
			}
			if (!flat) continue;

			AddonEntityTypes.DEVIL_PALM.get().spawn(level, new BlockPos(x, y - DevilPalmEntity.DEPTH, z), MobSpawnType.EVENT);
			RipplesAddon.LOGGER.info("spawned a devil palm at {} {} {} for {}", x, y, z, player.getName().getString());
			return true;
		}
		return false;
	}
}
