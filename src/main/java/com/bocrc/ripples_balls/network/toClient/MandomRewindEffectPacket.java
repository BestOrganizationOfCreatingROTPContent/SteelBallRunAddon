package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.stands.mandom.client.MandomClientHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MandomRewindEffectPacket() implements CustomPacketPayload {
    private static Type<MandomRewindEffectPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<MandomRewindEffectPacket> {

        public Handler(ResourceLocation packetId) {
            type = new Type<>(packetId);
        }

        @Override
        public Type<MandomRewindEffectPacket> type() {
            return type;
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, MandomRewindEffectPacket> STREAM_CODEC =
                StreamCodec.unit(new MandomRewindEffectPacket());

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, MandomRewindEffectPacket> reader() {
            return STREAM_CODEC;
        }

        @Override
        public void handle(MandomRewindEffectPacket payload, IPayloadContext context) {
            MandomClientHandler.triggerRewindEffect();
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }
}
