package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallProjectile;
import com.github.standobyte.jojo.client.ClientProxy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SteelBallSyncPacket(int entityId, boolean isReturning) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<SteelBallSyncPacket> type;
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<SteelBallSyncPacket> {

        public Handler(ResourceLocation packetId) { type = new CustomPacketPayload.Type<>(packetId); }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, SteelBallSyncPacket> reader() {
            return STREAM_CODEC;
        }
        @Override
        public Type<SteelBallSyncPacket> type() {
            return type;
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, SteelBallSyncPacket> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, SteelBallSyncPacket::entityId,
                ByteBufCodecs.BOOL, SteelBallSyncPacket::isReturning,
                SteelBallSyncPacket::new);

        @Override
        public void handle(SteelBallSyncPacket payload, IPayloadContext context) {
            Entity entity = ClientProxy.getEntityById(payload.entityId());
            if (entity instanceof SteelBallProjectile steelBallProjectile) {
                steelBallProjectile.setReturning(payload.isReturning);
            }
        }
    }

}
