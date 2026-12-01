package com.bocrc.ripples_balls.network.toClient;

import com.bocrc.ripples_balls.PacketsAddonRegister;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.client.WiredPotView;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record WiredViewPacket(boolean active, BlockPos potPos, Vec3 exitPos, int centerX, int centerZ,
                              short[] surfaceHeights, byte[] columnDepths, int[] blockIds,
                              List<EntityView> entities, HookSync leftHook, HookSync rightHook) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<WiredViewPacket> type;

    public static WiredViewPacket inactive() {
        return new WiredViewPacket(false, BlockPos.ZERO, Vec3.ZERO, 0, 0, null, null, null, List.of(),
                HookSync.EMPTY, HookSync.EMPTY);
    }

    public record HookSync(Vec3 pos, boolean hooked) {
        public static final HookSync EMPTY = new HookSync(null, false);
    }

    public record EntityView(int id, int type, CompoundTag tag, UUID uuid, String name, double x,
                             double y, double z, float yRot, float xRot, float headRot, float bodyRot) {
    }

    public static class Handler implements PacketsAddonRegister.PacketOGHandler<WiredViewPacket> {
        public Handler(ResourceLocation packetId) {
            type = new CustomPacketPayload.Type<>(packetId);
        }

        @Override
        public Type<WiredViewPacket> type() {
            return type;
        }

        @Override
        public void handle(WiredViewPacket payload, IPayloadContext context) {
            WiredPotView.updateFromPacket(payload);
        }

        @Override
        public void encode(WiredViewPacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeBoolean(packet.active);
            if (!packet.active) return;

            buf.writeBlockPos(packet.potPos);
            buf.writeVec3(packet.exitPos);
            buf.writeInt(packet.centerX);
            buf.writeInt(packet.centerZ);

            buf.writeBoolean(packet.surfaceHeights != null);
            if (packet.surfaceHeights != null) {
                buf.writeVarInt(packet.surfaceHeights.length);
                for (short height : packet.surfaceHeights) {
                    buf.writeShort(height);
                }
                buf.writeByteArray(packet.columnDepths);
                buf.writeVarIntArray(packet.blockIds);
            }

            buf.writeVarInt(packet.entities.size());
            for (EntityView entity : packet.entities) {
                buf.writeVarInt(entity.id);
                buf.writeVarInt(entity.type);
                buf.writeBoolean(entity.tag != null);
                if (entity.tag != null) {
                    buf.writeNbt(entity.tag);
                }
                buf.writeBoolean(entity.uuid != null);
                if (entity.uuid != null) {
                    buf.writeUUID(entity.uuid);
                    buf.writeUtf(entity.name);
                }
                buf.writeDouble(entity.x);
                buf.writeDouble(entity.y);
                buf.writeDouble(entity.z);
                buf.writeFloat(entity.yRot);
                buf.writeFloat(entity.xRot);
                buf.writeFloat(entity.headRot);
                buf.writeFloat(entity.bodyRot);
            }

            writeHook(buf, packet.leftHook);
            writeHook(buf, packet.rightHook);
        }

        private static void writeHook(RegistryFriendlyByteBuf buf, HookSync hook) {
            buf.writeBoolean(hook.pos != null);
            if (hook.pos != null) {
                buf.writeVec3(hook.pos);
                buf.writeBoolean(hook.hooked);
            }
        }

        private static HookSync readHook(RegistryFriendlyByteBuf buf) {
            return buf.readBoolean()? new HookSync(buf.readVec3(), buf.readBoolean()): HookSync.EMPTY;
        }

        @Override
        public WiredViewPacket decode(RegistryFriendlyByteBuf buf) {
            if (!buf.readBoolean()) {
                return WiredViewPacket.inactive();
            }

            BlockPos potPos = buf.readBlockPos();
            Vec3 exitPos = buf.readVec3();
            int centerX = buf.readInt();
            int centerZ = buf.readInt();

            short[] surfaceHeights = null;
            byte[] columnDepths = null;
            int[] blockIds = null;
            if (buf.readBoolean()) {
                surfaceHeights = new short[buf.readVarInt()];
                for (int i = 0; i < surfaceHeights.length; i++) {
                    surfaceHeights[i] = buf.readShort();
                }
                columnDepths = buf.readByteArray();
                blockIds = buf.readVarIntArray();
            }

            int count = buf.readVarInt();
            List<EntityView> entities = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                int id = buf.readVarInt();
                int entityType = buf.readVarInt();
                CompoundTag tag = buf.readBoolean()? buf.readNbt(): null;
                UUID uuid = null;
                String name = "";
                if (buf.readBoolean()) {
                    uuid = buf.readUUID();
                    name = buf.readUtf();
                }
                entities.add(new EntityView(id, entityType, tag, uuid, name, buf.readDouble(), buf.readDouble(),
                        buf.readDouble(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat()));
            }

            HookSync leftHook = readHook(buf);
            HookSync rightHook = readHook(buf);
            return new WiredViewPacket(true, potPos, exitPos, centerX, centerZ, surfaceHeights, columnDepths, blockIds, entities, leftHook, rightHook);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return type;
    }
}
