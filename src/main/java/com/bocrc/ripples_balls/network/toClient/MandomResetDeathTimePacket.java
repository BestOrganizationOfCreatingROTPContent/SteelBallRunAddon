package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.stands.mandom.client.MandomClientHandler;
import com.github.standobyte.jojo.client.ClientProxy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MandomResetDeathTimePacket(int entityId) implements CustomPacketPayload {
    private static Type<MandomResetDeathTimePacket> type;

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<MandomResetDeathTimePacket> {

        public Handler(ResourceLocation packetId) {
            type = new Type<>(packetId);
        }

        @Override
        public Type<MandomResetDeathTimePacket> type() {
            return type;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, MandomResetDeathTimePacket> reader() {
            return STREAM_CODEC;
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, MandomResetDeathTimePacket> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, MandomResetDeathTimePacket::entityId,
                MandomResetDeathTimePacket::new);

        @Override
        public void handle(MandomResetDeathTimePacket payload, IPayloadContext context) {
            Entity entity = ClientProxy.getEntityById(payload.entityId);
            if (entity instanceof LivingEntity living) {
                if (living.isDeadOrDying()) {
                    living.setHealth(0.0001F);
                }
                living.deathTime = 0;
                if (living instanceof EnderDragon dragon) {
                    dragon.dragonDeathTime = 0;
                }
                MandomClientHandler.onRevived(living);
            }
        }

    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }

}