package com.bocrc.ripples_balls.jojoimpl.stands.silent_way;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.UUID;

public class DaSilentUtil {

    public enum DaSoundsWae{
        NONE,
        BURN,
        CUTTING,
        ELDER_GUARDIAN,
        SHRIEKER,
        FREEZE,
        WIND_CHARGE,
        MACE,
        EXPLOSION,
        GRIND_STONE;
        public static final Codec<DaSoundsWae> CODEC =
                Codec.STRING.xmap(DaSoundsWae::valueOf, Enum::name);
    }


}