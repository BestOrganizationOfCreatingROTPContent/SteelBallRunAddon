package com.bocrc.ripples_balls.jojoimpl.devil_palm;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.entity.structure.StructureEntity;
import com.bocrc.ripples_balls.item.CorpsePartItem;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/*

 */
public class DevilPalmEntity extends StructureEntity {
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(DevilPalmEntity.class, EntityDataSerializers.INT);
    private final Set<UUID> rewarded = new HashSet<>();
    private int despawnTimer = -1;
    private final List<BlockPos> sandSpots = new ArrayList<>();
    private boolean sandPlaced = false;

    public DevilPalmEntity(EntityType<?> type, Level level) {
        super(type, level);
        if (!level.isClientSide()) {
            entityData.set(VARIANT, random.nextInt(4));
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, 0);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (VARIANT.equals(key)) {
            onTemplateChanged();
        }
    }

    @Override
    protected ResourceLocation getTemplateId() {
        switch (entityData.get(VARIANT)) {
            case 1:
                return RipplesAddon.resLoc("devil_palm_colonnade");
            case 2:
                return RipplesAddon.resLoc("devil_palm_ziggurat");
            case 3:
                return RipplesAddon.resLoc("devil_palm_obelisk");
            default:
                return RipplesAddon.resLoc("devil_palm");
        }
    }

    public boolean isInside(Entity entity) {
        double dx = entity.getX() - getX();
        double dz = entity.getZ() - getZ();
        return dx * dx + dz * dz <= 40 * 40 && Math.abs(entity.getY() - getY()) <= 40;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;

        if (!sandPlaced) {
            sandPlaced = true;
            for (int i = 0; i < 4; i++) {
                for (int attempt = 0; attempt < 20; attempt++) { // yeah...
                    double angle = random.nextDouble() * Math.PI * 2;
                    double dist = 32 + random.nextDouble() * 6;
                    int x = (int) Math.floor(getX() + Math.cos(angle) * dist);
                    int z = (int) Math.floor(getZ() + Math.sin(angle) * dist);
                    if (!level().hasChunkAt(new BlockPos(x, 0, z))) continue;
                    BlockPos pos = new BlockPos(x, level().getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
                    if (getBoundingBox().intersects(new AABB(pos)) || !level().getBlockState(pos).is(Blocks.SAND) || sandSpots.contains(pos)) continue;
                    level().setBlock(pos, Blocks.SUSPICIOUS_SAND.defaultBlockState(), 3);
                    if (level().getBlockEntity(pos) instanceof BrushableBlockEntity brushable) {
                        brushable.setLootTable(i == 0 ? ResourceKey.create(Registries.LOOT_TABLE, RipplesAddon.resLoc("archaeology/devil_palm")) : BuiltInLootTables.DESERT_PYRAMID_ARCHAEOLOGY, random.nextLong());
                    }
                    sandSpots.add(pos);
                    break;
                }
            }
        }

        boolean someoneInside = false;
        for (ServerPlayer player : ((ServerLevel) level()).players()) {
            if (player.isSpectator() || !player.isAlive() || !isInside(player)) continue;
            someoneInside = true;
            if (!rewarded.add(player.getUUID())) continue;

            StandPower power = StandPower.get(player);
            if (power != null) {
                if (power.hasPower() && power.getPowerType().getId().toString().equals(CorpseData.get(player).tempStand)) {
                    CorpseData.get(player).tempStand = "";
                    CorpseData.get(player).syncToPlayer(player);
                    player.displayClientMessage(Component.translatable("ripples_balls.message.devil_palm.bound"), true);
                } else if (power.hasPower()) {
                    power.addExp(100);
                    player.displayClientMessage(Component.translatable("ripples_balls.message.devil_palm.stronger"), true);
                } else {
                    StandType stand = CorpsePartItem.pickStandToGive(player, null);
                    if (stand != null) {
                        power.setStand(stand);
                        player.displayClientMessage(Component.translatable("ripples_balls.message.devil_palm.awakened"), true);
                    }
                }
            }
            if (despawnTimer < 0) {
                despawnTimer = 100;
            }
        }
        if (despawnTimer >= 0 && !someoneInside && --despawnTimer < 0) {
            discard();
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (reason == RemovalReason.DISCARDED && !level().isClientSide()) {
            for (BlockPos pos : sandSpots) {
                if (level().getBlockState(pos).is(Blocks.SUSPICIOUS_SAND)) {
                    level().setBlock(pos, Blocks.SAND.defaultBlockState(), 3);
                }
            }
        }
        AABB box = getBoundingBox();
        super.remove(reason);
        if (reason == RemovalReason.DISCARDED && !level().isClientSide()) {
            for (Entity entity : level().getEntities(this, box, entity -> !entity.isPassenger() && !entity.isSpectator())) {
                if (level().noCollision(entity)) continue;
                entity.teleportTo(entity.getX(), level().getHeight(Heightmap.Types.MOTION_BLOCKING, entity.getBlockX(), entity.getBlockZ()), entity.getZ());
                entity.setDeltaMovement(entity.getDeltaMovement().x, 0.6, entity.getDeltaMovement().z);
                entity.hurtMarked = true;
            }
        }
    }
}
