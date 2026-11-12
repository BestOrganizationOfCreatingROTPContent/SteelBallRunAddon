package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity;

import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.bocrc.ripples_balls.jojoimpl.body_parts.SeveredPartEntity;
import com.github.standobyte.jojo.customobjects.EntityWithStandSkin;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class WormholeEntity extends Entity implements EntityWithStandSkin {
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(WormholeEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> FACE = SynchedEntityData.defineId(WormholeEntity.class, EntityDataSerializers.INT);
    private static final StandSkinPath SKIN = new StandSkinPath(AddonStands.TUSK.getId(), Optional.empty());

    public long createdAt;
    public int lifeLeft = 1200;

    public WormholeEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public WormholeEntity(LivingEntity owner, Vec3 pos, Direction face) {
        this(AddonEntityTypes.WORMHOLE.get(), owner.level());
        entityData.set(OWNER, Optional.of(owner.getUUID()));
        entityData.set(FACE, face.get3DDataValue());
        this.createdAt = owner.level().getGameTime();
        moveTo(pos.x, pos.y, pos.z, face.getAxis().isHorizontal() ? face.toYRot() : 0, face == Direction.UP ? 0 : face == Direction.DOWN ? 180 : 90);
    }

    public static List<WormholeEntity> holesOf(LivingEntity owner) {
        List<WormholeEntity> holes = new ArrayList<>(owner.level().getEntitiesOfClass(WormholeEntity.class, owner.getBoundingBox().inflate(128),
                wormhole -> wormhole.entityData.get(OWNER).isPresent() && wormhole.entityData.get(OWNER).get().equals(owner.getUUID())
                        && !wormhole.isRemoved() && !(wormhole.getFirstPassenger() instanceof SeveredPartEntity)));
        holes.sort(Comparator.comparingLong((WormholeEntity wormhole) -> wormhole.createdAt).thenComparingInt(Entity::getId));
        return holes;
    }

    @Nullable
    public static WormholeEntity armOf(LivingEntity owner) {
        for (WormholeEntity wormhole : owner.level().getEntitiesOfClass(WormholeEntity.class, owner.getBoundingBox().inflate(128))) {
            if (wormhole.entityData.get(OWNER).isPresent() && wormhole.entityData.get(OWNER).get().equals(owner.getUUID())
                    && !wormhole.isRemoved() && wormhole.getFirstPassenger() instanceof SeveredPartEntity) {
                return wormhole;
            }
        }
        return null;
    }

    public Vec3 armDirection() {
        Player owner = entityData.get(OWNER).isPresent() ? level().getPlayerByUUID(entityData.get(OWNER).get()) : null;
        if (owner == null) return Vec3.atLowerCornerOf(Direction.from3DDataValue(entityData.get(FACE)).getNormal());

        Vec3 dir = owner.pick(64, 1, false).getLocation().subtract(position());
        if (dir.lengthSqr() < 0.0001) {
            return Vec3.atLowerCornerOf(Direction.from3DDataValue(entityData.get(FACE)).getNormal());
        }
        return dir.normalize();
    }



    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) {
            lifeLeft--;
            if (lifeLeft <= 0) {
                discard();
            } else if (entityData.get(OWNER).isEmpty() || ((ServerLevel) level()).getEntity(entityData.get(OWNER).get()) == null) {
                discard();
            } else if (getFirstPassenger() instanceof SeveredPartEntity && ((SeveredPartEntity) getFirstPassenger()).isReturning()) {
                discard();
            }
        }
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        Vec3 dir = armDirection();
        float scale = 1;
        if (passenger instanceof SeveredPartEntity && ((SeveredPartEntity) passenger).getOwner() != null) {
            scale = ((SeveredPartEntity) passenger).getOwner().getScale();
        }
        double d0 = getX() + dir.x * 0.375 * scale;
        double d1 = getY() + dir.y * 0.375 * scale - 0.375 * scale;
        double d2 = getZ() + dir.z * 0.375 * scale;
        callback.accept(passenger, d0, d1, d2);
        passenger.setYRot((float) (Mth.atan2(-dir.x, dir.z) * Mth.RAD_TO_DEG));
        passenger.setXRot((float) (-Mth.atan2(dir.y, dir.horizontalDistance()) * Mth.RAD_TO_DEG));
        passenger.setYHeadRot((float) (Mth.atan2(-dir.x, dir.z) * Mth.RAD_TO_DEG));
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide() && reason.shouldDestroy()) {
            level().playSound(null, getX(), getY(), getZ(), AddonSoundEvents.TUSK_WORMHOLE_CLOSE.get(), getSoundSource(), 1, 1);
        }
        if (!level().isClientSide() && getFirstPassenger() instanceof SeveredPartEntity) {
            SeveredPartEntity arm = (SeveredPartEntity) getFirstPassenger();
            if (entityData.get(OWNER).isPresent() && level().getServer().getPlayerList().getPlayer(entityData.get(OWNER).get()) != null) {
                LivingBodyPartsData.get(level().getServer().getPlayerList().getPlayer(entityData.get(OWNER).get())).reattach(arm.getPartType());
            }
            arm.discard();
        }
        super.remove(reason);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(2);
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER, Optional.empty());
        builder.define(FACE, Direction.UP.get3DDataValue());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {

    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {

    }

    @Override
    public @Nullable StandSkinPath getStandSkinId() {
        return SKIN;
    }

    @Override
    public void setStandSkinId(StandSkinPath skin) {

    }
}
