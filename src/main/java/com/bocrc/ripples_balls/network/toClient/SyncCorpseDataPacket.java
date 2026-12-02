package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.github.standobyte.jojo.client.ClientProxy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

public record SyncCorpseDataPacket(int entityId, boolean hadCorpse, String tempStand, List<ItemStack> items) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<SyncCorpseDataPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<SyncCorpseDataPacket> {

        public Handler(ResourceLocation packetId) { type = new CustomPacketPayload.Type<>(packetId); }

        @Override
        public Type<SyncCorpseDataPacket> type() {
            return type;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, SyncCorpseDataPacket> reader() {
            return STREAM_CODEC;
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, SyncCorpseDataPacket> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, SyncCorpseDataPacket::entityId,
                ByteBufCodecs.BOOL, SyncCorpseDataPacket::hadCorpse,
                ByteBufCodecs.STRING_UTF8, SyncCorpseDataPacket::tempStand,
                ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()), SyncCorpseDataPacket::items,
            SyncCorpseDataPacket::new);

        @Override
        public void handle(SyncCorpseDataPacket payload, IPayloadContext context) {
            Entity entity = ClientProxy.getEntityById(payload.entityId());
            if (entity instanceof Player player) {
                CorpseData data = CorpseData.get(player);
                data.setHadCorpse(payload.hadCorpse());
                data.tempStand = payload.tempStand();
                for (int i = 0; i < payload.items().size(); i++) {
                    data.getInventory().setStackInSlot(i, payload.items().get(i));
                }
            }
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }
}
