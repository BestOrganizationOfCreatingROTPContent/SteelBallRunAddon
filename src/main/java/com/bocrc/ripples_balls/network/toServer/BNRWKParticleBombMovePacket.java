package com.bocrc.ripples_balls.network.toServer;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.BNRWKBombEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BNRWKParticleBombMovePacket(int bombId, Vec3 pos, Vec3 speed) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<BNRWKParticleBombMovePacket> type;

    public static class Handler implements PacketsAddonRegister.PacketOGHandler<BNRWKParticleBombMovePacket> {

        public Handler(ResourceLocation packetId) {
            type = new CustomPacketPayload.Type<>(packetId);
        }

        @Override
        public Type<BNRWKParticleBombMovePacket> type() {
            return type;
        }

        @Override
        public void handle(BNRWKParticleBombMovePacket payload, IPayloadContext context) {
            if (!(context.player().level().getEntity(payload.bombId) instanceof BNRWKBombEntity bomb)) return;
            if (bomb.getOwner() != context.player() || !bomb.isFloating()) return;
            if (bomb.position().distanceToSqr(payload.pos) > 4 * 4) return;
            bomb.followParticle(payload.pos, payload.speed);
        }

        @Override
        public void encode(BNRWKParticleBombMovePacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeVarInt(packet.bombId);
            buf.writeVec3(packet.pos);
            buf.writeVec3(packet.speed);
        }

        @Override
        public BNRWKParticleBombMovePacket decode(RegistryFriendlyByteBuf buf) {
            return new BNRWKParticleBombMovePacket(buf.readVarInt(), buf.readVec3(), buf.readVec3());
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return type; }
}
