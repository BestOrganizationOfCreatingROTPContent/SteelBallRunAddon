package com.bocrc.ripples_balls.network.toServer;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredPortalEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredHookEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredPotHookEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record WiredReelPacket(float delta, int slot) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<WiredReelPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketOGHandler<WiredReelPacket> {
        public Handler(ResourceLocation packetId) {
            type = new CustomPacketPayload.Type<>(packetId);
        }

        @Override
        public Type<WiredReelPacket> type() {
            return type;
        }

        @Override
        public void handle(WiredReelPacket payload, IPayloadContext context) {
            int slot = Mth.clamp(payload.slot, 0, 1);
            WiredPortalEffect portal = WiredUtil.getPortal(context.player());
            WiredPotHookEntity potHook = portal != null? portal.getHook(slot): null;
            if (potHook != null) {
                potHook.ropeLength = Mth.clamp(potHook.ropeLength + payload.delta, 0, 44);
                return;
            }

            WiredHookEntity hook = WiredUtil.getMouthHook(context.player(), slot);
            if (hook != null) {
                hook.ropeLength = Mth.clamp(hook.ropeLength + payload.delta, 0, 32);
            }
        }

        @Override
        public void encode(WiredReelPacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeFloat(packet.delta);
            buf.writeVarInt(packet.slot);
        }

        @Override
        public WiredReelPacket decode(RegistryFriendlyByteBuf buf) {
            return new WiredReelPacket(buf.readFloat(), buf.readVarInt());
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }
}
