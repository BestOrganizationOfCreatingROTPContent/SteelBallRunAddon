package com.bocrc.ripples_balls.network.toServer;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.abilities.BNRWKPlaceBombAbility;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BNRWKParticleAimPacket(boolean aimed) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<BNRWKParticleAimPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketOGHandler<BNRWKParticleAimPacket> {

        public Handler(ResourceLocation packetId) {
            type = new CustomPacketPayload.Type<>(packetId);
        }

        @Override
        public Type<BNRWKParticleAimPacket> type() {
            return type;
        }

        @Override
        public void handle(BNRWKParticleAimPacket payload, IPayloadContext context) {
            if (payload.aimed) {
                BNRWKPlaceBombAbility._aimingAtParticle.add(context.player().getUUID());
            }
            else {
                BNRWKPlaceBombAbility._aimingAtParticle.remove(context.player().getUUID());
            }
        }

        @Override
        public void encode(BNRWKParticleAimPacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeBoolean(packet.aimed);
        }

        @Override
        public BNRWKParticleAimPacket decode(RegistryFriendlyByteBuf buf) {
            return new BNRWKParticleAimPacket(buf.readBoolean());
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return type; }
}
