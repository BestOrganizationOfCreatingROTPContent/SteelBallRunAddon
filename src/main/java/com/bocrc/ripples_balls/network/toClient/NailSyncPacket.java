package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.github.standobyte.jojo.client.ClientProxy;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record NailSyncPacket(int entityId, CompoundTag nails, boolean lastShotFromOffHand) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<NailSyncPacket> type;
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<NailSyncPacket> {
        public Handler(ResourceLocation packetId) { type = new CustomPacketPayload.Type<>(packetId); }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, NailSyncPacket> reader() {
            return STREAM_CODEC;
        }
        @Override
        public Type<NailSyncPacket> type() {
            return type;
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, NailSyncPacket> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, NailSyncPacket::entityId,
                ByteBufCodecs.COMPOUND_TAG, NailSyncPacket::nails,
                ByteBufCodecs.BOOL, NailSyncPacket::lastShotFromOffHand,
                NailSyncPacket::new);

        @Override
        public void handle(NailSyncPacket payload, IPayloadContext context) {
            Entity entity = ClientProxy.getEntityById(payload.entityId());
            if (!(entity instanceof LivingEntity living)) return;

            ListTag nailsTag = payload.nails().getList("Nails", Tag.TAG_COMPOUND);
            for (int i = 0; i < Math.min(10, nailsTag.size()); i++) {
                living.getData(AddonDataAttachmentTypes.NAILS.get()).getNails()[i].fromNBT(nailsTag.getCompound(i));
            }
            living.getData(AddonDataAttachmentTypes.NAILS.get()).lastShotFromOffHand = payload.lastShotFromOffHand();
        }
    }

}
