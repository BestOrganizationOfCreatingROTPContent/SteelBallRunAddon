package com.bocrc.ripples_balls.network.toServer;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.client.ui.screen_jojomenu.container.CorpseMenu;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandEntity;
import com.bocrc.ripples_balls.util.AddonUtil;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

public record TotBDisguiseNicknamePacket(String disguiseNickname) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<TotBDisguiseNicknamePacket> type;

    public static class Handler implements PacketsAddonRegister.PacketCodecHandler<TotBDisguiseNicknamePacket> {

        public Handler(ResourceLocation packetId) {
            type = new CustomPacketPayload.Type<>(packetId);
        }

        @Override
        public Type<TotBDisguiseNicknamePacket> type() {
            return type;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, TotBDisguiseNicknamePacket> reader() {
            return STREAM_CODEC;
        }


        public static final StreamCodec<RegistryFriendlyByteBuf, TotBDisguiseNicknamePacket> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.STRING_UTF8,
                        TotBDisguiseNicknamePacket::disguiseNickname,
                        TotBDisguiseNicknamePacket::new);

        @Override
        public void handle(TotBDisguiseNicknamePacket payload, IPayloadContext context) {
            ServerPlayer player = (ServerPlayer) context.player();
            UUID fetchedUUID = AddonUtil.fetchUUID(payload.disguiseNickname, (ServerLevel) context.player().level());
            if (fetchedUUID != null) {
                player.setData(AddonDataAttachmentTypes.PLAYER_DISGUISE_UUID, fetchedUUID);
            }
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return type; }
}