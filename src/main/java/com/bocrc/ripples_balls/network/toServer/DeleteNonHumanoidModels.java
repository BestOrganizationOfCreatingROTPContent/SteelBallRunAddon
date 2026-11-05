package com.bocrc.ripples_balls.network.toServer;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.init.AddonItems;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record DeleteNonHumanoidModels(boolean mianHand) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<DeleteNonHumanoidModels> type;

    public static class Handler implements PacketsAddonRegister.PacketOGHandler<DeleteNonHumanoidModels> {

        public Handler(ResourceLocation packetId) {
            type = new Type<>(packetId);
        }

        @Override
        public Type<DeleteNonHumanoidModels> type() {
            return type;
        }

        @Override
        public void handle(DeleteNonHumanoidModels payload, IPayloadContext context) {
            Player player = context.player();
            InteractionHand hand = payload.mianHand? InteractionHand.MAIN_HAND: InteractionHand.OFF_HAND;
            player.setItemInHand(hand, AddonItems.MEAT_MASK.toStack());
        }

        @Override
        public void encode(DeleteNonHumanoidModels packet, RegistryFriendlyByteBuf buf) {
            buf.writeBoolean(packet.mianHand);
        }

        @Override
        public DeleteNonHumanoidModels decode(RegistryFriendlyByteBuf buf) {
            return new DeleteNonHumanoidModels(buf.readBoolean());
        }
    }


    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }
}