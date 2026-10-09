package com.bocrc.ripples_balls.network.toServer;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.powersystem.standpower.type.ScaryMonstersPowerType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ScaryMonstersMenuPacket(boolean menuOpen, boolean closeFullForm) implements CustomPacketPayload {
	private static CustomPacketPayload.Type<ScaryMonstersMenuPacket> type;

	public static class Handler implements PacketsAddonRegister.PacketCodecHandler<ScaryMonstersMenuPacket> {

		public Handler(ResourceLocation packetId) {
			type = new CustomPacketPayload.Type<>(packetId);
		}

		@Override
		public Type<ScaryMonstersMenuPacket> type() {
			return type;
		}

		@Override
		public StreamCodec<? super RegistryFriendlyByteBuf, ScaryMonstersMenuPacket> reader() {
			return STREAM_CODEC;
		}

		public static final StreamCodec<ByteBuf, ScaryMonstersMenuPacket> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.BOOL, ScaryMonstersMenuPacket::menuOpen,
				ByteBufCodecs.BOOL, ScaryMonstersMenuPacket::closeFullForm,
				ScaryMonstersMenuPacket::new);

		@Override
		public void handle(ScaryMonstersMenuPacket payload, IPayloadContext context) {
			ServerPlayer player = (ServerPlayer) context.player();
			StandPower standPower = StandPower.get(player);
			if (standPower != null && standPower.getPowerType() instanceof ScaryMonstersPowerType scaryMonsters) {
				scaryMonsters.onMenuToggled(player, standPower, payload.menuOpen, payload.closeFullForm);
			}
		}
	}

	@Override
	public Type<? extends CustomPacketPayload> type() { return type; }
}
