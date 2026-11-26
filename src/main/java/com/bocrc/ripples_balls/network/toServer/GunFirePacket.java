package com.bocrc.ripples_balls.network.toServer;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.item.guns.GunItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record GunFirePacket(boolean ctrl, boolean reload, boolean offhand) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<GunFirePacket> type;

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<GunFirePacket> {
        public Handler(ResourceLocation packetId) {
            type = new CustomPacketPayload.Type<>(packetId);
        }

        @Override
        public Type<GunFirePacket> type() {
            return type;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, GunFirePacket> reader() {
            return STREAM_CODEC;
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, GunFirePacket> STREAM_CODEC =
                StreamCodec.composite(ByteBufCodecs.BOOL, GunFirePacket::ctrl, ByteBufCodecs.BOOL, GunFirePacket::reload, ByteBufCodecs.BOOL, GunFirePacket::offhand, GunFirePacket::new).cast();

        @Override
        public void handle(GunFirePacket payload, IPayloadContext context) {
            ServerPlayer player = (ServerPlayer) context.player();
            ItemStack stack = payload.offhand() ? player.getOffhandItem() : player.getMainHandItem();
            if (stack.getItem() instanceof GunItem gun) {
                if (payload.reload()) {
                    gun.startReload(stack, player);
                    return;
                }

                gun.fire(stack, player, gun.pickFireMode(stack, player.level(), payload.ctrl()));
            }
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }
}
