package com.bocrc.ripples_balls.item.guns;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record GunStateComponent(long aimEndTick, long lastShotTick, long cooldownEndTick, long reloadStartTick, int reloadTicks) {
    public static final GunStateComponent EMPTY = new GunStateComponent(-1, -1, 0, 0, 0);

    public static final Codec<GunStateComponent> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.LONG.optionalFieldOf("aimEndTick", -1L).forGetter(GunStateComponent::aimEndTick),
                    Codec.LONG.optionalFieldOf("lastShotTick", -1L).forGetter(GunStateComponent::lastShotTick),
                    Codec.LONG.optionalFieldOf("cooldownEndTick", 0L).forGetter(GunStateComponent::cooldownEndTick),
                    Codec.LONG.optionalFieldOf("reloadStartTick", 0L).forGetter(GunStateComponent::reloadStartTick),
                    Codec.INT.optionalFieldOf("reloadTicks", 0).forGetter(GunStateComponent::reloadTicks)
            ).apply(instance, GunStateComponent::new));

    public static final StreamCodec<ByteBuf, GunStateComponent> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, GunStateComponent::aimEndTick,
            ByteBufCodecs.VAR_LONG, GunStateComponent::lastShotTick,
            ByteBufCodecs.VAR_LONG, GunStateComponent::cooldownEndTick,
            ByteBufCodecs.VAR_LONG, GunStateComponent::reloadStartTick,
            ByteBufCodecs.VAR_INT, GunStateComponent::reloadTicks,
            GunStateComponent::new
    );

    public GunStateComponent withAimEnd(long tick) {
        return new GunStateComponent(tick, lastShotTick, cooldownEndTick, reloadStartTick, reloadTicks);
    }

    public GunStateComponent withShot(long tick, long cooldownEnd) {
        return new GunStateComponent(aimEndTick, tick, cooldownEnd, reloadStartTick, reloadTicks);
    }

    public GunStateComponent withReloadStart(long tick) {
        return new GunStateComponent(aimEndTick, lastShotTick, cooldownEndTick, tick, reloadTicks);
    }

    public GunStateComponent withReloadTicks(int ticks) {
        return new GunStateComponent(aimEndTick, lastShotTick, cooldownEndTick, reloadStartTick, ticks);
    }
}
