package com.bocrc.ripples_balls.network;

import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.SpinData;
import com.github.standobyte.jojo.client.ClientProxy;
import com.github.standobyte.jojo.core.PacketsRegister;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SpinChargePacket(int entityId, int stamina) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<SpinChargePacket> type;

    public static class Handler implements PacketsRegister.PacketCodecHandler<SpinChargePacket> {

        public Handler(ResourceLocation packetId) {
            type = new CustomPacketPayload.Type<>(packetId);
        }

        @Override
        public Type<SpinChargePacket> type() {
            return type;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, SpinChargePacket> reader() {
            return STREAM_CODEC;
        }


        public static final StreamCodec<RegistryFriendlyByteBuf, SpinChargePacket> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, SpinChargePacket::entityId,
                ByteBufCodecs.INT, SpinChargePacket::stamina,
                SpinChargePacket::new);

        @Override
        public void handle(SpinChargePacket payload, IPayloadContext context) {
            Entity entity = ClientProxy.getEntityById(payload.entityId);
            if (entity instanceof LivingEntity living && PlayerPower.get(living) != null && PlayerPower.get(living).getPowerType() == AddonPlayerPowers.SPIN.get()) {
                SpinData spinData = PlayerPower.getPowerData(living, AddonPlayerPowers.SPIN.get()).get();
                if (spinData != null) spinData.setSpinCharge(payload.stamina);
            }
        }

    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }

}