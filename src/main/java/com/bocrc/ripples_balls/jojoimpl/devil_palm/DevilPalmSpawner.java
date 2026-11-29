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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.*;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class DevilPalmSpawner {
    private static final Map<UUID, Vec3> lastPos = new HashMap<>();
    private static final Map<UUID, Integer> omenSeconds = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        //processDevilsPalm(event); <- this is the bullshit in a current state, thus we are removing it
    }

    private static void processDevilsPalm(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        ServerLevel level = player.serverLevel();
        Vec3 prev = lastPos.put(player.getUUID(), player.position());

        if (player.isSpectator() || !level.isDay() || level.isRaining() || !level.canSeeSky(player.blockPosition())
                || !(level.getBiome(player.blockPosition()).is(Biomes.DESERT) || level.getBiome(player.blockPosition()).is(BiomeTags.IS_BADLANDS)
                || level.getBiome(player.blockPosition()).is(Tags.Biomes.IS_DRY_OVERWORLD) || level.getBiome(player.blockPosition()).is(Tags.Biomes.IS_SANDY))) {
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
        } else {
            omenSeconds.remove(player.getUUID());
            if (player.getRandom().nextInt(3000) == 0) trySpawn(player);
        }
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        if (FMLEnvironment.production) return;
        event.getDispatcher().register(Commands.literal(RipplesAddon.MOD_ID).then(Commands.literal("devil_palm").requires(source -> source.hasPermission(2))
                .then(Commands.literal("spawn").executes(ctx -> {
                    if (trySpawn(ctx.getSource().getPlayerOrException())) return 1;
                    ctx.getSource().sendFailure(Component.literal("no place found (or there is one nearby already)"));
                    return 0;
                }))));
    }

    public static boolean trySpawn(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        if (!level.getEntitiesOfClass(DevilPalmEntity.class, player.getBoundingBox().inflate(256, 512, 256)).isEmpty())
            return false;

        for (int i = 0; i < 48; i++) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2;
            double dist = 64 + player.getRandom().nextDouble() * 32;
            int x = (int) (player.getX() + Math.cos(angle) * dist);
            int z = (int) (player.getZ() + Math.sin(angle) * dist);

            List<Integer> heights = new ArrayList<>();
            boolean bad = false;
            for (int ring = 0; ring <= 2 && !bad; ring++) {
                int count = ring == 0 ? 1 : ring * 8;
                for (int k = 0; k < count && !bad; k++) {
                    int sx = x + (int) Math.round(Math.cos(Math.PI * 2 * k / count) * ring * 9.5);
                    int sz = z + (int) Math.round(Math.sin(Math.PI * 2 * k / count) * ring * 9.5);
                    if (!level.hasChunk(sx >> 4, sz >> 4) || level.getHeight(Heightmap.Types.WORLD_SURFACE, sx, sz) != level.getHeight(Heightmap.Types.OCEAN_FLOOR, sx, sz)) {
                        bad = true;
                        continue;
                    }
                    BlockPos.MutableBlockPos ground = new BlockPos.MutableBlockPos(sx, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sx, sz) - 1, sz);
                    while (ground.getY() > level.getMinBuildHeight() && (level.getBlockState(ground).is(Blocks.CACTUS) || !level.getBlockState(ground).blocksMotion())) {
                        ground.move(0, -1, 0);
                    }
                    BlockState state = level.getBlockState(ground);
                    if (!(state.is(BlockTags.SAND) || state.is(BlockTags.TERRACOTTA) || state.is(BlockTags.DIRT) || state.is(Blocks.SANDSTONE) || state.is(Blocks.RED_SANDSTONE) || state.is(Blocks.GRAVEL))
                            || !(level.getBiome(ground).is(Biomes.DESERT) || level.getBiome(ground).is(BiomeTags.IS_BADLANDS)
                            || level.getBiome(ground).is(Tags.Biomes.IS_DRY_OVERWORLD) || level.getBiome(ground).is(Tags.Biomes.IS_SANDY))) {
                        bad = true;
                        continue;
                    }
                    heights.add(ground.getY() + 1);
                }
            }
            if (bad) continue;

            heights.sort(null);
            int y = Math.min(heights.get(heights.size() / 2), heights.get(0) + 3);
            if (heights.get(heights.size() - 1) - y > 8) continue;

            AddonEntityTypes.DEVIL_PALM.get().spawn(level, new BlockPos(x, y - 5, z), MobSpawnType.EVENT);
            RipplesAddon.LOGGER.info("spawned a devil palm at {} {} {} for {}", x, y, z, player.getName().getString());
            return true;
        }
        return false;
    }
}
