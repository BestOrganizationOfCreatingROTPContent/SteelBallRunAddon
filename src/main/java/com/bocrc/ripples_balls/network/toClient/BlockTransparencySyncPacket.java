package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.attachments.BlockTransparencyTracker;
import com.google.common.collect.Maps;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Map;

public record BlockTransparencySyncPacket(Map<BlockPos, BlockTransparencyTracker.BlockTransparency> transparentBlocks) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<BlockTransparencySyncPacket> type;

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<BlockTransparencySyncPacket> {

        public Handler(ResourceLocation packetId) {
            type = new CustomPacketPayload.Type<>(packetId);
        }

        @Override
        public Type<BlockTransparencySyncPacket> type() {
            return type;
        }

        @Override
        public void handle(BlockTransparencySyncPacket payload, IPayloadContext context) {
            Level level = Minecraft.getInstance().level;
            BlockTransparencyTracker transparencyTracker = level.getData(AddonDataAttachmentTypes.SCAN);
            transparencyTracker.transparentBlocks = payload.transparentBlocks;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, BlockTransparencySyncPacket> reader() {
            return STREAM_CODEC;
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, BlockTransparencySyncPacket> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.map(
                        Maps::newHashMapWithExpectedSize,
                        BlockPos.STREAM_CODEC,
                        BlockTransparencyTracker.BlockTransparency.STREAM_CODEC
                        ), BlockTransparencySyncPacket::transparentBlocks,
                BlockTransparencySyncPacket::new);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }

}