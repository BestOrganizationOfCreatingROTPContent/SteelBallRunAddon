package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity;

import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.body_parts.BodyPartType;
import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.bocrc.ripples_balls.jojoimpl.body_parts.SeveredPartEntity;
import com.github.standobyte.jojo.customobjects.EntityWithStandSkin;
import com.github.standobyte.jojo.init.ModEntityAttributes;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.subsystems.target.HitResultUtil;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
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
    private static final EntityDataAccessor<Integer> PAIR = SynchedEntityData.defineId(WormholeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ENTER = SynchedEntityData.defineId(WormholeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ARM_NAILS = SynchedEntityData.defineId(WormholeEntity.class, EntityDataSerializers.INT);
    private static final StandSkinPath SKIN = new StandSkinPath(AddonStands.TUSK.getId(), Optional.empty());

    public static final int NAILS_THROUGH_HOLE = 5;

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

    public static void openWormhole(LivingEntity owner, Vec3 pos, Direction face) {
        WormholeEntity wormhole = new WormholeEntity(owner, pos, face);
        WormholeEntity enter = null;
        for (WormholeEntity hole : holesOf(owner)) {
            if (hole.pair() == null && hole.isEnter()) {
                enter = hole;
            }
        }
        if (enter == null) {
            for (WormholeEntity hole : holesOf(owner)) {
                hole.discard();
            }
            wormhole.entityData.set(ENTER, true);
        }
        owner.level().addFreshEntity(wormhole);
        if (enter != null) {
            enter.entityData.set(PAIR, wormhole.getId());
            wormhole.entityData.set(PAIR, enter.getId());
        }
        owner.level().playSound(null, wormhole.getX(), wormhole.getY(), wormhole.getZ(), AddonSoundEvents.TUSK_WORMHOLE_OPEN.get(), wormhole.getSoundSource(), 1, 1);
    }

    public static List<WormholeEntity> holesOf(LivingEntity owner) {
        List<WormholeEntity> holes = new ArrayList<>(owner.level().getEntitiesOfClass(WormholeEntity.class, owner.getBoundingBox().inflate(128),
                wormhole -> wormhole.isOwnedBy(owner) && !wormhole.isRemoved()));
        holes.sort(Comparator.comparingLong((WormholeEntity wormhole) -> wormhole.createdAt).thenComparingInt(Entity::getId));
        return holes;
    }

    @Nullable
    public static WormholeEntity holeWith(LivingEntity owner, BodyPartType part) {
        for (WormholeEntity wormhole : holesOf(owner)) {
            for (Entity passenger : wormhole.getPassengers()) {
                if (passenger instanceof SeveredPartEntity severed && severed.getPartType() == part) {
                    return wormhole;
                }
            }
        }
        return null;
    }

    @Nullable
    public static WormholeEntity armOf(LivingEntity owner) {
        return holeWith(owner, BodyPartType.fromArm(owner.getMainArm()));
    }

    @Nullable
    public static SeveredPartEntity partThrough(LivingEntity owner, BodyPartType part) {
        WormholeEntity wormhole = holeWith(owner, part);
        if (wormhole == null) return null;
        for (Entity passenger : wormhole.getPassengers()) {
            if (passenger instanceof SeveredPartEntity severed && severed.getPartType() == part) {
                return severed;
            }
        }
        return null;
    }

    @Nullable
    public static WormholeEntity aimedHole(LivingEntity owner) {
        Vec3 aimAt = aimPoint(owner, 32);
        WormholeEntity aimed = null;
        double closest = 4;
        for (WormholeEntity wormhole : holesOf(owner)) {
            double distance = wormhole.position().distanceToSqr(aimAt);
            if (distance < closest) {
                closest = distance;
                aimed = wormhole;
            }
        }
        return aimed;
    }

    public static Vec3 aimPoint(LivingEntity owner, double reach) {
        SeveredPartEntity head = partThrough(owner, BodyPartType.HEAD);
        Vec3 eye = head != null ? head.getEyePosition() : owner.getEyePosition();
        Vec3 look = owner.getLookAngle();
        ActionTarget aimed = HitResultUtil.clip(eye, look, reach, reach, owner.level(),
                e -> e != owner && e != head && !e.isSpectator() && e.isPickable()
                        && !(e instanceof Projectile) && !(e instanceof WormholeEntity) && !(e.getVehicle() instanceof WormholeEntity)
                        && !(e instanceof StandEntity stand && stand.getUser() == owner),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, head != null ? head : owner, owner.getAttributeValue(ModEntityAttributes.STAND_PRECISION));
        return aimed.getClipPos().orElse(eye.add(look.scale(reach)));
    }

    public boolean isOwnedBy(LivingEntity owner) {
        return entityData.get(OWNER).isPresent() && entityData.get(OWNER).get().equals(owner.getUUID());
    }

    @Nullable
    public WormholeEntity pair() {
        return level().getEntity(entityData.get(PAIR)) instanceof WormholeEntity pair && !pair.isRemoved() ? pair : null;
    }

    public boolean hasPair() {
        return entityData.get(PAIR) != -1;
    }

    public boolean isEnter() {
        return entityData.get(ENTER);
    }

    public Direction getFace() {
        return Direction.from3DDataValue(entityData.get(FACE));
    }

    public int getArmNails() {
        return entityData.get(ARM_NAILS);
    }

    public void useArmNail() {
        entityData.set(ARM_NAILS, Math.max(0, getArmNails() - 1));
    }

    public void makeEnter() {
        WormholeEntity pair = pair();
        if (isEnter() || pair == null) return;
        entityData.set(ENTER, true);
        pair.entityData.set(ENTER, false);
        for (Entity passenger : new ArrayList<>(getPassengers())) {
            passenger.startRiding(pair, true);
        }
        pair.entityData.set(ARM_NAILS, getArmNails());
    }

    public void sendThrough(SeveredPartEntity part) {
        makeEnter();
        WormholeEntity exit = pair();
        if (exit != null && part.startRiding(exit, true)) {
            exit.lifeLeft = Math.max(exit.lifeLeft, 600);
            lifeLeft = Math.max(lifeLeft, 600);
            if (part.getPartType() != BodyPartType.HEAD) {
                exit.entityData.set(ARM_NAILS, NAILS_THROUGH_HOLE);
            }
        }
    }

    @Nullable
    public static WormholeEntity exitOf(LivingEntity owner) {
        for (WormholeEntity wormhole : holesOf(owner)) {
            if (!wormhole.isEnter() && wormhole.pair() != null) {
                return wormhole;
            }
        }
        return null;
    }

    public void slideByInput(Player player, float forward, float left) {
        Vec3 look = player.getLookAngle();
        Vec3 up = player.getUpVector(1);
        Vec3 right = look.cross(up);
        slide(look.add(up).scale(Mth.clamp(forward, -1, 1)).add(right.scale(-Mth.clamp(left, -1, 1))));
    }

    public void slideTo(Vec3 pos) {
        Vec3 delta = pos.subtract(position());
        if (delta.lengthSqr() < 1) {
            trySlide(delta);
        }
    }

    public void slide(Vec3 move) {
        Vec3 normal = Vec3.atLowerCornerOf(getFace().getNormal());
        Vec3 along = move.subtract(normal.scale(move.dot(normal)));
        if (along.lengthSqr() < 0.000001) return;
        along = along.normalize().scale(0.25);
        if (!trySlide(along) && !trySlide(new Vec3(along.x, 0, 0)) && !trySlide(new Vec3(0, along.y, 0))) {
            trySlide(new Vec3(0, 0, along.z));
        }
    }

    private boolean trySlide(Vec3 delta) {
        if (delta.lengthSqr() < 0.000001) return false;
        Vec3 normal = Vec3.atLowerCornerOf(getFace().getNormal());
        Vec3 to = position().add(delta);
        BlockPos behind = BlockPos.containing(to.subtract(normal.scale(0.1)));
        BlockPos front = BlockPos.containing(to.add(normal.scale(0.1)));
        Player owner = owner();
        if (owner == null || to.distanceToSqr(owner.position()) > 64 * 64
                || !level().getBlockState(behind).isFaceSturdy(level(), behind, getFace())
                || level().getBlockState(front).isCollisionShapeFullBlock(level(), front)) {
            return false;
        }
        setPos(to);
        return true;
    }

    @Nullable
    private Player owner() {
        return entityData.get(OWNER).isPresent() ? level().getPlayerByUUID(entityData.get(OWNER).get()) : null;
    }

    public Vec3 armDirection() {
        Player owner = owner();
        if (owner == null) return Vec3.atLowerCornerOf(getFace().getNormal());

        Vec3 dir = aimPoint(owner, 64).subtract(position());
        if (dir.lengthSqr() < 0.0001) {
            return Vec3.atLowerCornerOf(getFace().getNormal());
        }
        return dir.normalize();
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) {
            lifeLeft--;
            boolean partReturning = false;
            for (Entity passenger : getPassengers()) {
                if (passenger instanceof SeveredPartEntity part && part.isReturning()) {
                    partReturning = true;
                }
            }
            if (lifeLeft <= 0 || partReturning || entityData.get(OWNER).isEmpty() || ((ServerLevel) level()).getEntity(entityData.get(OWNER).get()) == null
                    || entityData.get(PAIR) != -1 && pair() == null) {
                discard();
            }
            else if (isEnter() && pair() != null) {
                for (Entity entity : level().getEntities(this, getBoundingBox().inflate(0.4),
                        entity -> entity instanceof ItemEntity || entity instanceof Player player && player.isShiftKeyDown() && !player.isSpectator())) {
                    passThrough(entity);
                }
            }
        }
    }

    private void passThrough(Entity entity) {
        WormholeEntity exit = pair();
        Direction face = exit.getFace();
        Vec3 normal = Vec3.atLowerCornerOf(face.getNormal());
        Vec3 out = exit.position();
        if (face == Direction.UP) {
            out = out.add(0, 0.05, 0);
        }
        else if (face == Direction.DOWN) {
            out = out.subtract(0, entity.getBbHeight() + 0.1, 0);
        }
        else {
            out = out.add(normal.scale(entity.getBbWidth() / 2 + 0.1)).subtract(0, entity.getBbHeight() * 0.5, 0);
        }
        entity.teleportTo(out.x, out.y, out.z);
        entity.setDeltaMovement(normal.scale(Math.max(entity.getDeltaMovement().length(), 0.2)));
        entity.hurtMarked = true;
        if (entity instanceof LivingEntity living && !isTuskUser(living)) {
            living.hurt(level().damageSources().magic(), living.getMaxHealth() * 0.5F);
        }
        level().playSound(null, out.x, out.y, out.z, AddonSoundEvents.TUSK_WORMHOLE_OPEN.get(), getSoundSource(), 0.6F, 1.4F);
    }

    private static boolean isTuskUser(LivingEntity entity) {
        StandPower power = StandPower.get(entity);
        return power != null && power.getPowerType() == AddonStands.TUSK.get();
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        float scale = passenger instanceof SeveredPartEntity part && part.getOwner() != null ? part.getOwner().getScale() : 1;
        if (passenger instanceof SeveredPartEntity part && part.getPartType() == BodyPartType.HEAD) {
            Vec3 normal = Vec3.atLowerCornerOf(getFace().getNormal());
            callback.accept(passenger, getX() + normal.x * 0.3 * scale, getY() + normal.y * 0.3 * scale - 0.25 * scale, getZ() + normal.z * 0.3 * scale);
            Player owner = owner();
            if (owner != null) {
                passenger.setYRot(owner.getYRot());
                passenger.setXRot(owner.getXRot());
                passenger.setYHeadRot(owner.getYHeadRot());
            }
            return;
        }
        Vec3 dir = armDirection();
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
        if (!level().isClientSide()) {
            Player owner = entityData.get(OWNER).isPresent() ? level().getServer().getPlayerList().getPlayer(entityData.get(OWNER).get()) : null;
            for (Entity passenger : new ArrayList<>(getPassengers())) {
                if (passenger instanceof SeveredPartEntity part) {
                    if (owner != null) {
                        LivingBodyPartsData.get(owner).reattach(part.getPartType());
                    }
                    part.discard();
                }
            }
            WormholeEntity pair = pair();
            entityData.set(PAIR, -1);
            if (pair != null) {
                pair.entityData.set(PAIR, -1);
                pair.discard();
            }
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
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof SeveredPartEntity;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER, Optional.empty());
        builder.define(FACE, Direction.UP.get3DDataValue());
        builder.define(PAIR, -1);
        builder.define(ENTER, false);
        builder.define(ARM_NAILS, 0);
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
