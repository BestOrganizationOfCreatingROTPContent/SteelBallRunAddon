package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.init.AddonItems;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RefreshAddonTabPacket() implements CustomPacketPayload {
    private static CustomPacketPayload.Type<RefreshAddonTabPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<RefreshAddonTabPacket> {
        public Handler(ResourceLocation packetId) {
            type = new CustomPacketPayload.Type<>(packetId);
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, RefreshAddonTabPacket> reader() {
            return STREAM_CODEC;
        }

        @Override
        public Type<RefreshAddonTabPacket> type() {
            return type;
        }

        @Override
        public void handle(RefreshAddonTabPacket payload, IPayloadContext context) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            CreativeModeTab.ItemDisplayParameters parameters =
                    new CreativeModeTab.ItemDisplayParameters(mc.player.connection.enabledFeatures(), mc.options.operatorItemsTab().get() && mc.player.canUseGameMasterBlocks(), mc.level.registryAccess());
            AddonItems.ADDON_TAB.get().buildContents(parameters);
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, RefreshAddonTabPacket> STREAM_CODEC = StreamCodec.unit(new RefreshAddonTabPacket());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }
}
