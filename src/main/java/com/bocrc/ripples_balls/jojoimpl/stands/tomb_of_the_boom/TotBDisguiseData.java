package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom;

import com.bocrc.ripples_balls.RipplesAddon;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.ResolvableProfile;

import java.util.Optional;
import java.util.UUID;

public class TotBDisguiseData {
    private final UUID playerUUID;

    private ResolvableProfile profile;
    public static final float HEALTH_LIMIT = 10.0f;
    private float health;

    public TotBDisguiseData(Player player) {
        this.playerUUID = player.getUUID();
        this.health = HEALTH_LIMIT;
    }

    public TotBDisguiseData(Player player, float health) {
        this.playerUUID = player.getUUID();
        this.health = health;
    }

    public TotBDisguiseData(UUID uuid, ResolvableProfile profile, float health) {
        this.playerUUID = uuid;
        this.profile = profile;
        this.health = health;
    }

    public void setProfile(ResolvableProfile profile) {
        this.profile = profile;
    }

    public ResolvableProfile getProfile() {
        if (this.profile == null)
            return new ResolvableProfile(Optional.empty(), Optional.empty(), new PropertyMap());
        return this.profile;
    }

    public void setHealth(float health) {
        this.health = health;
    }

    public float getHealth() {
        return this.health;
    }

    public boolean damage(float damage) {
        setHealth(getHealth() - damage);
        return this.health <= 0;
    }

    public UUID getPlayerUUID() {
        return this.playerUUID;
    }

    public static final Codec<TotBDisguiseData> CODEC = RecordCodecBuilder.create(
            builder -> builder.group(
                    UUIDUtil.CODEC.optionalFieldOf("playerUUID", RipplesAddon.DEFAULT_UUID).forGetter(TotBDisguiseData::getPlayerUUID),
                    ResolvableProfile.CODEC.optionalFieldOf("profile", null).forGetter(TotBDisguiseData::getProfile),
                    Codec.FLOAT.optionalFieldOf("health", TotBDisguiseData.HEALTH_LIMIT).forGetter(TotBDisguiseData::getHealth)
    ).apply(builder, TotBDisguiseData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, TotBDisguiseData> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, TotBDisguiseData::getPlayerUUID,
            ResolvableProfile.STREAM_CODEC, TotBDisguiseData::getProfile,
            ByteBufCodecs.FLOAT, TotBDisguiseData::getHealth,
    TotBDisguiseData::new);
}
