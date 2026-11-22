package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.github.standobyte.jojo.client.ClientProxy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ResetAttachmentOfBoomBoomPacket() implements CustomPacketPayload {
    private static Type<ResetAttachmentOfBoomBoomPacket> type;

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }

    public static class Handler implements PacketsAddonRegister.PacketOGHandler<ResetAttachmentOfBoomBoomPacket> {
        public Handler(ResourceLocation packetId) {
            type = new Type<>(packetId);
        }

        @Override
        public Type<ResetAttachmentOfBoomBoomPacket> type() {
            return type;
        }

        @Override
        public void handle(ResetAttachmentOfBoomBoomPacket payload, IPayloadContext context) {
            Entity entity = ClientProxy.getClientPlayer();
            if (entity != null) {
                entity.setData(AddonDataAttachmentTypes.MAGNET_BINDING_LATEST_TARGET_ID, AddonDataAttachmentTypes.DEFAULT_UUID);
            }
        }

        @Override
        public void encode(ResetAttachmentOfBoomBoomPacket packet, RegistryFriendlyByteBuf buf) {
        }

        @Override
        public ResetAttachmentOfBoomBoomPacket decode(RegistryFriendlyByteBuf buf) {
            return new ResetAttachmentOfBoomBoomPacket();
        }
    }

}