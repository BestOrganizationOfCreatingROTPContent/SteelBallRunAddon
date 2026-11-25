package com.bocrc.ripples_balls.network.toServer;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.TotBUtil;
import com.bocrc.ripples_balls.util.AddonUtil;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.yggdrasil.ProfileResult;
import net.minecraft.Util;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.concurrent.CompletableFuture;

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
            if (!(context.player() instanceof ServerPlayer player)) return;
            StandPower stand = StandPower.get(player);
            if (stand == null || stand.getPowerType() != AddonStands.TOMB_OF_THE_BOOM.get()) return;

            String nickname = payload.disguiseNickname.trim();
            if (nickname.isEmpty() || nickname.equalsIgnoreCase(player.getGameProfile().getName())) {
                TotBUtil.setDisguise(player, null);
                return;
            }

            ServerPlayer online = player.server.getPlayerList().getPlayerByName(nickname);
            if (online != null) {
                TotBUtil.setDisguise(player, online.getGameProfile());
                return;
            }

            ServerLevel level = player.serverLevel();
            CompletableFuture.supplyAsync(() -> {
                GameProfile found = AddonUtil.fetchGameProfile(nickname, level);
                if (found == null) return null;
                ProfileResult withSkin = player.server.getSessionService().fetchProfile(found.getId(), true);
                return withSkin != null ? withSkin.profile() : found;
            }, Util.backgroundExecutor()).thenAcceptAsync(profile -> {
                if (profile != null && !player.hasDisconnected()) {
                    TotBUtil.setDisguise(player, profile);
                }
            }, player.server);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return type; }
}