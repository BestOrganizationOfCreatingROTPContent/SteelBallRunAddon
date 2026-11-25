package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.BNRWKBombEntity;
import com.github.standobyte.jojo.client.ClientProxy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BombSyncPacket(int entityId, int ticks) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<BombSyncPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketOGHandler<BombSyncPacket> {

        public Handler(ResourceLocation packetId) {
            type = new CustomPacketPayload.Type<>(packetId);
        }

        @Override
        public Type<BombSyncPacket> type() {
            return type;
        }

        @Override
        public void handle(BombSyncPacket payload, IPayloadContext context) {
            Entity entity = ClientProxy.getEntityById(payload.entityId);
            if (entity instanceof BNRWKBombEntity bomb){
                bomb.setTicksBeforeExplosion(payload.ticks);
            }
        }

        @Override
        public void encode(BombSyncPacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeInt(packet.entityId);
            buf.writeInt(packet.ticks);
        }

        @Override
        public BombSyncPacket decode(RegistryFriendlyByteBuf buf) {
            int entityId = buf.readInt();
            int ticks = buf.readInt();
            return new BombSyncPacket(entityId, ticks);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }

}
