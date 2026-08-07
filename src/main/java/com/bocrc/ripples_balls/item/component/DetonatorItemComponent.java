package com.bocrc.ripples_balls.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record DetonatorItemComponent(int delay, int countDown) {
    public static final Codec<DetonatorItemComponent> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.fieldOf("delay").forGetter(DetonatorItemComponent::delay),
                    Codec.INT.fieldOf("countDown").forGetter(DetonatorItemComponent::countDown)
            ).apply(instance, DetonatorItemComponent::new));

    public static final StreamCodec<ByteBuf, DetonatorItemComponent> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, DetonatorItemComponent::delay,
            ByteBufCodecs.INT, DetonatorItemComponent::countDown,
            DetonatorItemComponent::new
    );
}
