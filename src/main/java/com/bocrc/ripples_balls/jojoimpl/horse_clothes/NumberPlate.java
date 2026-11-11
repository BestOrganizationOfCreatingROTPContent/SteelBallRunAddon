package com.bocrc.ripples_balls.jojoimpl.horse_clothes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;

public record NumberPlate(String number, int cloth, int plate, int text) {
    public static final NumberPlate DEFAULT = new NumberPlate("1", color(DyeColor.LIGHT_BLUE), color(DyeColor.WHITE), color(DyeColor.BLACK));

    public static final Codec<NumberPlate> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("number").forGetter(NumberPlate::number),
            Codec.INT.fieldOf("cloth").forGetter(NumberPlate::cloth),
            Codec.INT.fieldOf("plate").forGetter(NumberPlate::plate),
            Codec.INT.fieldOf("text").forGetter(NumberPlate::text)
    ).apply(instance, NumberPlate::new));

    public static final StreamCodec<ByteBuf, NumberPlate> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, NumberPlate::number,
            ByteBufCodecs.INT, NumberPlate::cloth,
            ByteBufCodecs.INT, NumberPlate::plate,
            ByteBufCodecs.INT, NumberPlate::text,
            NumberPlate::new);

    public static int color(DyeColor dye) {
        return dye.getTextureDiffuseColor() & 0xFFFFFF;
    }
}
