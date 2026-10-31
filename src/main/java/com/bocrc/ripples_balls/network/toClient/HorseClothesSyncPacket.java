package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.HorseClothesInventory;
import com.github.standobyte.jojo.client.ClientProxy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

public record HorseClothesSyncPacket(int entityId, List<ItemStack> items) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<HorseClothesSyncPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<HorseClothesSyncPacket> {
        public Handler(ResourceLocation packetId) { type = new CustomPacketPayload.Type<>(packetId); }

        @Override
        public Type<HorseClothesSyncPacket> type() {
            return type;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, HorseClothesSyncPacket> reader() {
            return STREAM_CODEC;
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, HorseClothesSyncPacket> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, HorseClothesSyncPacket::entityId,
                ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()), HorseClothesSyncPacket::items,
            HorseClothesSyncPacket::new);

        @Override
        public void handle(HorseClothesSyncPacket payload, IPayloadContext context) {
            if (!(ClientProxy.getEntityById(payload.entityId()) instanceof Horse horse)) return;
            HorseClothesInventory clothes = horse.getData(AddonDataAttachmentTypes.HORSE_CLOTHES);
            for (int i = 0; i < payload.items().size(); i++) {
                clothes.setStackInSlot(i, payload.items().get(i));
            }
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }
}
