package com.bocrc.ripples_balls.network.toServer;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseHolder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CorpseSlotPacket(CorpseHolder.CorpseParts slot) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<CorpseSlotPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<CorpseSlotPacket> {

        public Handler(ResourceLocation packetId) {
            type = new CustomPacketPayload.Type<>(packetId);
        }

        @Override
        public Type<CorpseSlotPacket> type() {
            return type;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, CorpseSlotPacket> reader() {
            return STREAM_CODEC;
        }


        public static final StreamCodec<RegistryFriendlyByteBuf, CorpseSlotPacket> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, packet -> packet.slot().ordinal(),
                slotOrdinal -> new CorpseSlotPacket(CorpseHolder.CorpseParts.values()[slotOrdinal]));

        @Override
        public void handle(CorpseSlotPacket payload, IPayloadContext context) {
            Player player = context.player();
            ItemStack stack = CorpseHolder.get(player).getPart(payload.slot());
            if (stack != null) {
                stack = stack.copy();
                if (player.getInventory().getFreeSlot() == -1) {
                    player.drop(stack, false);
                } else player.addItem(stack);
                if (CorpseHolder.get(player).clearPart(payload.slot()))
                    player.swing(InteractionHand.MAIN_HAND);
            }
            CorpseHolder.get(player).syncToPlayer((ServerPlayer) player);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return type; }
}
