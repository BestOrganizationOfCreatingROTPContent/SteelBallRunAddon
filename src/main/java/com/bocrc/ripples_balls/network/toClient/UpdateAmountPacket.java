package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil;
import com.github.standobyte.jojo.client.ClientProxy;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UpdateAmountPacket(int entityID, DaSilentUtil.DaSoundsWae soundsWae, int amount)implements CustomPacketPayload {

    private static CustomPacketPayload.Type<UpdateAmountPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketOGHandler<UpdateAmountPacket> {

        public Handler(ResourceLocation packetId) {
            type = new Type<>(packetId);
        }

        @Override
        public CustomPacketPayload.Type<UpdateAmountPacket> type() {
            return type;
        }

        @Override
        public void handle(UpdateAmountPacket payload, IPayloadContext context) {
            Entity entity = ClientProxy.getEntityById(payload.entityID);
            if(entity instanceof LivingEntity user){
                StandPower power = StandPower.get(user);
                if(power != null){
                    power.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).ifPresent(effect -> {
                        effect.setAmount(payload.soundsWae,payload.amount);
                    });
                }
            }
        }


        @Override
        public void encode(UpdateAmountPacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeInt(packet.entityID);
            buf.writeEnum(packet.soundsWae);
            buf.writeInt(packet.amount);
        }

        @Override
        public UpdateAmountPacket decode(RegistryFriendlyByteBuf buf) {
            return new UpdateAmountPacket(buf.readInt(),buf.readEnum(DaSilentUtil.DaSoundsWae.class),buf.readInt());
        }
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return type;
    }
}