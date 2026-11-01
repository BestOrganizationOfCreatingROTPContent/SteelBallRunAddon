package com.bocrc.ripples_balls.network.toServer;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SelectOwnSoundScreenPacket(DaSilentUtil.DaSoundsWae soundsWae) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<SelectOwnSoundScreenPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketOGHandler<SelectOwnSoundScreenPacket> {

        public Handler(ResourceLocation packetId) {
            type = new Type<>(packetId);
        }

        @Override
        public Type<SelectOwnSoundScreenPacket> type() {
            return type;
        }

        @Override
        public void handle(SelectOwnSoundScreenPacket payload, IPayloadContext context) {
            Player player = context.player();
            StandPower standPower = StandPower.get(player);
            if(standPower != null){
                standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).ifPresent(ownSoundEffect -> ownSoundEffect.setInnerSound(payload.soundsWae));
            }
        }

        @Override
        public void encode(SelectOwnSoundScreenPacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeEnum(packet.soundsWae);

        }

        @Override
        public SelectOwnSoundScreenPacket decode(RegistryFriendlyByteBuf buf) {
            return new SelectOwnSoundScreenPacket(buf.readEnum(DaSilentUtil.DaSoundsWae.class));
        }
    }


    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }
}