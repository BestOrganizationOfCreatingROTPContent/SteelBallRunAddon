package com.bocrc.ripples_balls.network.toServer;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.WormholeEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record TuskWormholeMovePacket(Vec3 pos) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<TuskWormholeMovePacket> type;

    public static class Handler implements PacketsAddonRegister.PacketOGHandler<TuskWormholeMovePacket> {
        public Handler(ResourceLocation packetId) {
            type = new CustomPacketPayload.Type<>(packetId);
        }

        @Override
        public Type<TuskWormholeMovePacket> type() {
            return type;
        }

        @Override
        public void handle(TuskWormholeMovePacket payload, IPayloadContext context) {
            WormholeEntity exit = WormholeEntity.exitOf(context.player());
            if (exit != null) {
                exit.slideTo(payload.pos());
            }
        }

        @Override
        public void encode(TuskWormholeMovePacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeVec3(packet.pos());
        }

        @Override
        public TuskWormholeMovePacket decode(RegistryFriendlyByteBuf buf) {
            return new TuskWormholeMovePacket(buf.readVec3());
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }
}
