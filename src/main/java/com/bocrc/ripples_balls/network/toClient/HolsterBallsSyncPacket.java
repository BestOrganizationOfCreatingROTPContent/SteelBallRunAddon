package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client.entityrender.GyroHolsterBallsLayer;
import com.github.standobyte.jojo.client.ClientProxy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

public record HolsterBallsSyncPacket(int entityId, List<ItemStack> balls) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<HolsterBallsSyncPacket> type;
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<HolsterBallsSyncPacket> {

        public Handler(ResourceLocation packetId) { type = new CustomPacketPayload.Type<>(packetId); }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, HolsterBallsSyncPacket> reader() {
            return STREAM_CODEC;
        }
        @Override
        public Type<HolsterBallsSyncPacket> type() {
            return type;
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, HolsterBallsSyncPacket> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, HolsterBallsSyncPacket::entityId,
                ItemStack.LIST_STREAM_CODEC, HolsterBallsSyncPacket::balls,
                HolsterBallsSyncPacket::new);

        @Override
        public void handle(HolsterBallsSyncPacket payload, IPayloadContext context) {
            Entity entity = ClientProxy.getEntityById(payload.entityId());
            if (entity != null) {
                GyroHolsterBallsLayer.REMOTE_BALLS.put(entity, payload.balls());
            }
        }
    }

}
