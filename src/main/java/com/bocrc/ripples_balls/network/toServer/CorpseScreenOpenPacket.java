package com.bocrc.ripples_balls.network.toServer;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.client.ui.screen_jojomenu.container.CorpseMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CorpseScreenOpenPacket() implements CustomPacketPayload {
    private static CustomPacketPayload.Type<CorpseScreenOpenPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<CorpseScreenOpenPacket> {

        public Handler(ResourceLocation packetId) {
            type = new CustomPacketPayload.Type<>(packetId);
        }

        @Override
        public Type<CorpseScreenOpenPacket> type() {
            return type;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, CorpseScreenOpenPacket> reader() {
            return STREAM_CODEC;
        }


        public static final StreamCodec<RegistryFriendlyByteBuf, CorpseScreenOpenPacket> STREAM_CODEC = StreamCodec.unit(new CorpseScreenOpenPacket());

        @Override
        public void handle(CorpseScreenOpenPacket payload, IPayloadContext context) {
            ServerPlayer player = (ServerPlayer) context.player();
            CorpseMenu.openOnButtonClick(player);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return type; }
}
