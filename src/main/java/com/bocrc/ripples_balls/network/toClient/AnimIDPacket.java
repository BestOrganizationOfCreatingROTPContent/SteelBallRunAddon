package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.github.standobyte.jojo.client.ClientProxy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AnimIDPacket(int entityID, int animShit) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<AnimIDPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketOGHandler<AnimIDPacket>{

        public Handler(ResourceLocation packetId){
            type = new CustomPacketPayload.Type<>(packetId);
        }

        @Override
        public Type<AnimIDPacket> type() {
            return type;
        }

        @Override
        public void handle(AnimIDPacket payload, IPayloadContext context) {
            Entity entity = ClientProxy.getEntityById(payload.entityID);
            if(entity != null){
                entity.setData(AddonDataAttachmentTypes.ANIM_ID,payload.animShit);
            }
        }

        @Override
        public void encode(AnimIDPacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeInt(packet.entityID);
            buf.writeInt(packet.animShit);
        }

        @Override
        public AnimIDPacket decode(RegistryFriendlyByteBuf buf) {
            return new AnimIDPacket(buf.readInt(),buf.readInt());
        }
    }
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }

}