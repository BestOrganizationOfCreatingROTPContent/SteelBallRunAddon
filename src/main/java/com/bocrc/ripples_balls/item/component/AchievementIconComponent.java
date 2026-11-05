package com.bocrc.ripples_balls.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

public record AchievementIconComponent(ResourceLocation id, boolean standIcon) {
    public static AchievementIconComponent stand(ResourceLocation standId) {
        return new AchievementIconComponent(standId, true);
    }

    public static AchievementIconComponent texture(ResourceLocation texture) {
        return new AchievementIconComponent(texture, false);
    }

    public static final Codec<AchievementIconComponent> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    ResourceLocation.CODEC.fieldOf("id").forGetter(AchievementIconComponent::id),
                    Codec.BOOL.fieldOf("stand_icon").forGetter(AchievementIconComponent::standIcon)
            ).apply(instance, AchievementIconComponent::new));

    public static final StreamCodec<ByteBuf, AchievementIconComponent> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, AchievementIconComponent::id,
            ByteBufCodecs.BOOL, AchievementIconComponent::standIcon,
            AchievementIconComponent::new
    );
}
