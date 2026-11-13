package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.SpinMaster;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree.SpinMasterScreen;
import com.github.standobyte.jojo.client.ClientProxy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SpinMasterInteractionPacket(int masterId) implements CustomPacketPayload {
    private static Type<SpinMasterInteractionPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<SpinMasterInteractionPacket> {

        public Handler(ResourceLocation packetId) {
            type = new Type<>(packetId);
        }

        @Override
        public Type<SpinMasterInteractionPacket> type() {
            return type;
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, SpinMasterInteractionPacket> STREAM_CODEC =
                ByteBufCodecs.VAR_INT.map(SpinMasterInteractionPacket::new, SpinMasterInteractionPacket::masterId).cast();

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, SpinMasterInteractionPacket> reader() {
            return STREAM_CODEC;
        }

        @Override
        public void handle(SpinMasterInteractionPacket payload, IPayloadContext context) {
            if (context.player().level().getEntity(payload.masterId) instanceof SpinMaster master) {
                ClientProxy.openScreen(new SpinMasterScreen(master));
            }
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }
}
