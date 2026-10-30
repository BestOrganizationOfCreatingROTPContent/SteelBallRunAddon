package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.stands.civil_war.guilt.GuiltData;
import com.github.standobyte.jojo.client.ClientProxy;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncGuiltPacket(int entityId, CompoundTag guilts) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<SyncGuiltPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<SyncGuiltPacket> {

        public Handler(ResourceLocation packetId) { type = new CustomPacketPayload.Type<>(packetId); }

        @Override
        public Type<SyncGuiltPacket> type() {
            return type;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, SyncGuiltPacket> reader() {
            return STREAM_CODEC;
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, SyncGuiltPacket> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, SyncGuiltPacket::entityId,
                ByteBufCodecs.TRUSTED_COMPOUND_TAG, SyncGuiltPacket::guilts,
            SyncGuiltPacket::new);

        @Override
        public void handle(SyncGuiltPacket payload, IPayloadContext context) {
            Entity entity = ClientProxy.getEntityById(payload.entityId());
            if (entity instanceof LivingEntity living) {
                GuiltData.get(living).deserializeNBT(living.registryAccess(), payload.guilts());
            }
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }
}
