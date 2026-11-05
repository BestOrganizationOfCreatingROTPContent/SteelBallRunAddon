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

public record SteelBallProjectileSyncPacket(int entityId, boolean isReturning) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<SteelBallProjectileSyncPacket> type;
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<SteelBallProjectileSyncPacket> {

        public Handler(ResourceLocation packetId) { type = new CustomPacketPayload.Type<>(packetId); }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, SteelBallProjectileSyncPacket> reader() {
            return STREAM_CODEC;
        }
        @Override
        public Type<SteelBallProjectileSyncPacket> type() {
            return type;
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, SteelBallProjectileSyncPacket> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, SteelBallProjectileSyncPacket::entityId,
                ByteBufCodecs.BOOL, SteelBallProjectileSyncPacket::isReturning,
                SteelBallProjectileSyncPacket::new);

        @Override
        public void handle(SteelBallProjectileSyncPacket payload, IPayloadContext context) {
            Entity entity = ClientProxy.getEntityById(payload.entityId());
            if (entity instanceof SteelBallProjectile steelBallProjectile) {
                steelBallProjectile.setReturning(payload.isReturning);
            }
        }
    }

}
