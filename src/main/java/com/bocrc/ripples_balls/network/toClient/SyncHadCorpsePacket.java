package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.github.standobyte.jojo.client.ClientProxy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncHadCorpsePacket(int entityId, boolean hadCorpse) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<SyncHadCorpsePacket> type;

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<SyncHadCorpsePacket> {

        public Handler(ResourceLocation packetId) { type = new CustomPacketPayload.Type<>(packetId); }

        @Override
        public Type<SyncHadCorpsePacket> type() {
            return type;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, SyncHadCorpsePacket> reader() {
            return STREAM_CODEC;
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, SyncHadCorpsePacket> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, SyncHadCorpsePacket::entityId,
                ByteBufCodecs.BOOL, SyncHadCorpsePacket::hadCorpse,
            SyncHadCorpsePacket::new);

        @Override
        public void handle(SyncHadCorpsePacket payload, IPayloadContext context) {
            Entity entity = ClientProxy.getEntityById(payload.entityId());
            if (entity instanceof Player player) {
                CorpseData.get(player).setHadCorpse(payload.hadCorpse());
            }
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }
}
