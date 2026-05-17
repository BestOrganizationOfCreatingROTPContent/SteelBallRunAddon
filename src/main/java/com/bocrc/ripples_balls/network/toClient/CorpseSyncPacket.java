package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseHolder;
import com.github.standobyte.jojo.client.ClientProxy;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CorpseSyncPacket(int entityId, CompoundTag nbt) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<CorpseSyncPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<CorpseSyncPacket> {

        public Handler(ResourceLocation packetId) {
            type = new CustomPacketPayload.Type<>(packetId);
        }

        @Override
        public Type<CorpseSyncPacket> type() {
            return type;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, CorpseSyncPacket> reader() {
            return STREAM_CODEC;
        }


        public static final StreamCodec<RegistryFriendlyByteBuf, CorpseSyncPacket> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, CorpseSyncPacket::entityId,
                ByteBufCodecs.COMPOUND_TAG, CorpseSyncPacket::nbt,
                CorpseSyncPacket::new);

        @Override
        public void handle(CorpseSyncPacket payload, IPayloadContext context) {
            Entity entity = ClientProxy.getEntityById(payload.entityId);
            if (entity instanceof Player player && payload.nbt() != null) {
                CorpseHolder.get(player).deserializeItems(payload.nbt());
            }
        }

    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }
}
