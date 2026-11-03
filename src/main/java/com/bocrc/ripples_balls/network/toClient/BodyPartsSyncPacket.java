package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.body_parts.BodyPartStatus;
import com.bocrc.ripples_balls.jojoimpl.body_parts.BodyPartType;
import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BodyPartsSyncPacket(int entityId, BodyPartStatus[] statuses, int[] partEntityIds) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<BodyPartsSyncPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketOGHandler<BodyPartsSyncPacket> {
        public Handler(ResourceLocation packetId) { type = new CustomPacketPayload.Type<>(packetId); }

        @Override
        public Type<BodyPartsSyncPacket> type() {
            return type;
        }

        @Override
        public void encode(BodyPartsSyncPacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeVarInt(packet.entityId);
            for (int i = 0; i < BodyPartType.values().length; i++) {
                buf.writeEnum(packet.statuses[i]);
                buf.writeVarInt(packet.partEntityIds[i]);
            }
        }

        @Override
        public BodyPartsSyncPacket decode(RegistryFriendlyByteBuf buf) {
            int entityId = buf.readVarInt();
            int count = BodyPartType.values().length;
            BodyPartStatus[] statuses = new BodyPartStatus[count];
            int[] partEntityIds = new int[count];
            for (int i = 0; i < count; i++) {
                statuses[i] = buf.readEnum(BodyPartStatus.class);
                partEntityIds[i] = buf.readVarInt();
            }
            return new BodyPartsSyncPacket(entityId, statuses, partEntityIds);
        }

        @Override
        public void handle(BodyPartsSyncPacket packet, IPayloadContext context) {
            if (!(context.player().level().getEntity(packet.entityId) instanceof LivingEntity entity)) return;
            LivingBodyPartsData.get(entity).cl_update(packet.statuses, packet.partEntityIds);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }
}
