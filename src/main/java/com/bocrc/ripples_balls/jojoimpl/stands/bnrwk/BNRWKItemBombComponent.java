package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracker;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracking;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

// TODO поддержка бомб от нескольких игроков (ждем изменения от Стандо)

public class BNRWKItemBombComponent {
    private final UUID trackerUUID;
    public List<BombData> bombs;

    public BNRWKItemBombComponent(UUID trackerUUID, List<BombData> bombs){
        this.trackerUUID = trackerUUID;
        this.bombs = bombs;
    }

    public void addBomb(UUID ownerUUID) {
        bombs.add(new BombData(ownerUUID, BombUtil.maxTickBeforeJump));
    }




    public static void tick(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            ItemTracking trackers = ItemTracking.getItemTracking(level);
            for (ItemTracker tracker : trackers.values()) {
                if ("bnrwk_bomb".equals(tracker.context) && tracker.checkItemIsThere(level)) {
                    ItemStack stack = tracker.getItem();
                    BNRWKItemBombComponent stackBomb = stack.get(AddonItemComponents.BNRWK_BOMBS.get());
                    if (stackBomb != null) {
                        List<BombData> bombsToRemove = new ArrayList<>();
                        int c = 0;
                        for (BombData bombData : stackBomb.bombs) {
                            bombData.tickBomb();
                            //RipplesAddon.getLogger().info("bomb {} - {}", c++, bombData.ticksUntilBombSpawn);
                            if (bombData.ticksUntilBombSpawn() == 0) {
                                Vec3 pos = tracker.getPos(level, 1);
                                bombsToRemove.add(bombData);
                                BombUtil.spawnBomb(level, pos, level.getPlayerByUUID(bombData.ownerUUID), BombUtil.maxTicksBeforeExplosion, null);
                            }
                        }
                        for (BombData bombData : bombsToRemove){
                            stackBomb.bombs.remove(bombData);
                        }
                        if (stackBomb.bombs.isEmpty()) {
                            stack.remove(AddonItemComponents.BNRWK_BOMBS.get());
                            tracker.setDisappeared(level);
                        }
                    }
                }
            }
        }
    }

    public UUID trackerUUID(){
        return trackerUUID;
    }

    @Override
    public int hashCode() {
        return Objects.hash(bombs);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        } else {
            return obj instanceof BNRWKItemBombComponent other
                    && this.trackerUUID.equals(other.trackerUUID);
        }
    }

    public List<BombData> getBombs(){
        return bombs;
    }


    public static final Codec<BNRWKItemBombComponent> CODEC = RecordCodecBuilder.create(
            builder -> builder.group(
                            UUIDUtil.CODEC.optionalFieldOf("trackerUUID", UUID.fromString("ca537edb-6596-4623-9141-7c8f815f4163")).forGetter(BNRWKItemBombComponent::trackerUUID),
                            BombData.CODEC.listOf().optionalFieldOf("bombList", new ArrayList<>()).forGetter(BNRWKItemBombComponent::getBombs)
                    )
                    .apply(builder, BNRWKItemBombComponent::new));


    public static final StreamCodec<RegistryFriendlyByteBuf, BNRWKItemBombComponent> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, BNRWKItemBombComponent::trackerUUID,
            BombData.STREAM_CODEC.apply(ByteBufCodecs.list()), BNRWKItemBombComponent::getBombs,
            BNRWKItemBombComponent::new);


    public static class BombData {
        private final UUID ownerUUID;
        private int ticksUntilBombSpawn;
        

        public BombData(UUID ownerUUID, int ticksUntilBombSpawn) {
            this.ownerUUID = ownerUUID;
            this.ticksUntilBombSpawn = ticksUntilBombSpawn;
        }

        public int ticksUntilBombSpawn() {
            return ticksUntilBombSpawn;
        }

        public void setTicksUntilBombSpawn(int ticksUntilBombSpawn){
            this.ticksUntilBombSpawn = ticksUntilBombSpawn;
        }

        public void tickBomb(){
            this.ticksUntilBombSpawn = Math.max(ticksUntilBombSpawn-1, 0);
        }

        public UUID ownerUUID(){
            return ownerUUID;
        }

        public static final Codec<BombData> CODEC = RecordCodecBuilder.create(
                builder -> builder.group(
                                UUIDUtil.CODEC.optionalFieldOf("ownerUUID", UUID.fromString("ca537edb-6596-4623-9141-7c8f815f4163")).forGetter(BombData::ownerUUID),
                                Codec.INT.optionalFieldOf("ticksUntilBombSpawn", 0).forGetter(BombData::ticksUntilBombSpawn)

                        )
                        .apply(builder, BombData::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, BombData> STREAM_CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, BombData::ownerUUID,
                ByteBufCodecs.VAR_INT, BombData::ticksUntilBombSpawn,
                BombData::new);
    }
}
