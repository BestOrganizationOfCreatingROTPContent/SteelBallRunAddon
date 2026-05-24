package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk;

import com.bocrc.ripples_balls.init.AddonItemDataComponents;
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

import java.util.*;

public class BNRWKItemBombComponent {
    public List<BombData> bombs;

    public BNRWKItemBombComponent(List<BombData> bombs){
        this.bombs = bombs;
    }

    public void addBomb(UUID trackerUUID) {
        bombs.add(new BombData(trackerUUID, BombUtil.maxTickBeforeJump));
    }

    public BombData getByTrackerUUID(UUID trackerUUID){
        Optional<BombData> bombData = bombs.stream().filter(bombData1 -> bombData1.trackerUUID().equals(trackerUUID)).findFirst();
        return bombData.orElse(null);
    }
    
    public static void tick(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()){
            ItemTracking trackers = ItemTracking.getItemTracking(level);
            for (ItemTracker tracker : trackers.values()) {
                if ("bnrwk_bomb".equals(tracker.context) && tracker.checkItemIsThere(level)) {
                    ItemStack stack = tracker.getItem();
                    BNRWKItemBombComponent stackSpinCharge = stack.get(AddonItemDataComponents.BNRWK_BOMBS.get());
                    if (stackSpinCharge != null) {
                        BombData bombData = stackSpinCharge.getByTrackerUUID(tracker.trackerId);
                        bombData.tickBomb();
                        if (bombData.ticksUntilBombSpawn() == 0){
                            Vec3 pos = tracker.getPos(level, 1);
                            BombUtil.spawnBomb(level, pos, tracker.getTrackingPlayer(level), BombUtil.maxTicksBeforeExplosion);
                            stack.remove(AddonItemDataComponents.BNRWK_BOMBS.get());
                            tracker.setDisappeared(level);
                        }
                    }
                }
            }
        }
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
                    && this.bombs.equals(other.bombs);
        }
    }

    public List<BombData> getBombs(){
        return bombs;
    }


    public static final Codec<BNRWKItemBombComponent> CODEC = RecordCodecBuilder.create(
            builder -> builder.group(
                        BombData.CODEC.listOf().optionalFieldOf("bombList", new ArrayList<>()).forGetter(BNRWKItemBombComponent::getBombs)
                    )
                    .apply(builder, BNRWKItemBombComponent::new));


    public static final StreamCodec<RegistryFriendlyByteBuf, BNRWKItemBombComponent> STREAM_CODEC = StreamCodec.composite(
            BombData.STREAM_CODEC.apply(ByteBufCodecs.list()), BNRWKItemBombComponent::getBombs,
            BNRWKItemBombComponent::new);


    public static class BombData{

        private UUID trackerUUID;
        private int ticksUntilBombSpawn;
        

        public BombData(UUID trackerUUID, int ticksUntilBombSpawn) {
            this.trackerUUID = trackerUUID;
            this.ticksUntilBombSpawn = ticksUntilBombSpawn;
        }

        public int ticksUntilBombSpawn() {
            return ticksUntilBombSpawn;
        }

        public UUID trackerUUID(){
            return trackerUUID;
        }

        public void setTicksUntilBombSpawn(int ticksUntilBombSpawn){
            this.ticksUntilBombSpawn = ticksUntilBombSpawn;
        }

        public void tickBomb(){
            this.ticksUntilBombSpawn = Math.max(ticksUntilBombSpawn-1, 0);
        }



        public static final Codec<BombData> CODEC = RecordCodecBuilder.create(
                builder -> builder.group(
                                UUIDUtil.CODEC.optionalFieldOf("trackerUUID", UUID.fromString("ca537edb-6596-4623-9141-7c8f815f4163")).forGetter(BombData::trackerUUID),
                                Codec.INT.optionalFieldOf("ticksUntilBombSpawn", 0).forGetter(BombData::ticksUntilBombSpawn)
                        )
                        .apply(builder, BombData::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, BombData> STREAM_CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, BombData::trackerUUID,
                ByteBufCodecs.VAR_INT, BombData::ticksUntilBombSpawn,
                BombData::new);
    }
}
