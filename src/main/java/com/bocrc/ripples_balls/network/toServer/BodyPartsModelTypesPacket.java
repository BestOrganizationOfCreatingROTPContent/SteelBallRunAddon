package com.bocrc.ripples_balls.network.toServer;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.body_parts.BodyPartsServerData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.Map;

public record BodyPartsModelTypesPacket(Map<ResourceLocation, Integer> types) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<BodyPartsModelTypesPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<BodyPartsModelTypesPacket> {
        public Handler(ResourceLocation packetId) { type = new CustomPacketPayload.Type<>(packetId); }

        @Override
        public Type<BodyPartsModelTypesPacket> type() {
            return type;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, BodyPartsModelTypesPacket> reader() {
            return STREAM_CODEC;
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, BodyPartsModelTypesPacket> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.map(HashMap::new, ResourceLocation.STREAM_CODEC, ByteBufCodecs.VAR_INT), BodyPartsModelTypesPacket::types,
                BodyPartsModelTypesPacket::new);

        @Override
        public void handle(BodyPartsModelTypesPacket payload, IPayloadContext context) {
            BodyPartsServerData.get(context.player().getServer()).addFromClient(payload.types());
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }
}
