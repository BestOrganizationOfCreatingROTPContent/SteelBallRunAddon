package com.bocrc.ripples_balls.network.toServer;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandEntity;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SelectActPacket(int act) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<SelectActPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketOGHandler<SelectActPacket> {

        public Handler(ResourceLocation packetId) {
            type = new CustomPacketPayload.Type<>(packetId);
        }

        @Override
        public Type<SelectActPacket> type() {
            return type;
        }

        @Override
        public void handle(SelectActPacket payload, IPayloadContext context) {
            if (!(context.player() instanceof ServerPlayer player)) return;

            StandPower power = StandPower.get(player);
            ActDataStandEffect actData = ActDataStandEffect.get(power);
            if (actData == null) return;

            int act = payload.act;
            if (act < 0 || act > actData.getMaxUnlockedAct() || act == actData.getCurrentAct() || !ActDataStandEffect.canChangeAct(power)) return;

            StandEntity standEntity = power.getSummonedStandEntity();
            if (standEntity instanceof ActedStandEntity actedStand) {
                actedStand.setAct(act);
            }
            else {
                actData.setCurrentAct(act);
            }
            actData.resync();
        }

        @Override
        public void encode(SelectActPacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeVarInt(packet.act);
        }

        @Override
        public SelectActPacket decode(RegistryFriendlyByteBuf buf) {
            return new SelectActPacket(buf.readVarInt());
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return type; }
}
