package com.bocrc.ripples_balls.network.toServer;

import java.util.List;

import org.joml.Vector3f;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ScaryMonstersStandSummon;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ScaryMonstersHitboxSyncPacket(List<Vector3f> partOffsets) implements CustomPacketPayload {
	private static CustomPacketPayload.Type<ScaryMonstersHitboxSyncPacket> type;

	public static class Handler implements PacketsAddonRegister.PacketCodecHandler<ScaryMonstersHitboxSyncPacket> {
		public Handler(ResourceLocation packetId) {
			type = new CustomPacketPayload.Type<>(packetId);
		}

		@Override
		public Type<ScaryMonstersHitboxSyncPacket> type() {
			return type;
		}

		@Override
		public StreamCodec<? super RegistryFriendlyByteBuf, ScaryMonstersHitboxSyncPacket> reader() {
			return STREAM_CODEC;
		}

		public static StreamCodec<ByteBuf, ScaryMonstersHitboxSyncPacket> STREAM_CODEC = ByteBufCodecs.VECTOR3F
				.apply(ByteBufCodecs.list(16))
				.map(ScaryMonstersHitboxSyncPacket::new, ScaryMonstersHitboxSyncPacket::partOffsets);

		@Override
		public void handle(ScaryMonstersHitboxSyncPacket payload, IPayloadContext context) {
			ServerPlayer player = (ServerPlayer) context.player();
			StandPower standPower = StandPower.get(player);
			if (standPower != null && standPower.getSummonedStand() instanceof ScaryMonstersStandSummon stand && stand.isFullForm()) {
				stand.setClientPartOffsets(payload.partOffsets.stream().map(Vec3::new).toArray(Vec3[]::new));
			}
		}
	}

	@Override
	public Type<? extends CustomPacketPayload> type() { return type; }
}
