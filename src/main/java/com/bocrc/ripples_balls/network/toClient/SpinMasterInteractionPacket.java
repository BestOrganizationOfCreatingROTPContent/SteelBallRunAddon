package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree.SpinMasterScreen;
import com.github.standobyte.jojo.client.ClientProxy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SpinMasterInteractionPacket() implements CustomPacketPayload {
    private static Type<SpinMasterInteractionPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<SpinMasterInteractionPacket> {

        public Handler(ResourceLocation packetId) {
            type = new Type<>(packetId);
        }

        @Override
        public Type<SpinMasterInteractionPacket> type() {
            return type;
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, SpinMasterInteractionPacket> STREAM_CODEC =
                StreamCodec.unit(new SpinMasterInteractionPacket());

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, SpinMasterInteractionPacket> reader() {
            return STREAM_CODEC;
        }

        @Override
        public void handle(SpinMasterInteractionPacket payload, IPayloadContext context) {
            ClientProxy.openScreen(new SpinMasterScreen());
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }
}
