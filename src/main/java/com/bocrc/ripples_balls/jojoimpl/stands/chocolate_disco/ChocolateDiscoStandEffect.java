package com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco;

import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.entityattachment.syncheddata.SyncedDataHolderExtended;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

public class ChocolateDiscoStandEffect extends StandEffectInstance implements SyncedDataHolderExtended {
    // some statics for grid
    public static final int maxGridSize = 11;
    public static final int maxSurfaceScanUp = 8;
    public static final int maxSurfaceScanDown = 16;
    private static final int maxGroundSnapRange = 64;
    private static final int maxCatchHeightAbove = 10;
    private static final int maxCatchDepthBelow = 2;
    private static final double dropHeight = 3.0;

    public static final EntityDataAccessor<Integer> SELECTED_LETTER = SynchedEntityData.defineId(ChocolateDiscoStandEffect.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> SELECTED_NUMBER = SynchedEntityData.defineId(ChocolateDiscoStandEffect.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Optional<BlockPos>> GRID_ORIGIN = SynchedEntityData.defineId(ChocolateDiscoStandEffect.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    public static final EntityDataAccessor<Integer> GRID_FACING = SynchedEntityData.defineId(ChocolateDiscoStandEffect.class, EntityDataSerializers.INT);

    public ChocolateDiscoStandEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        this.removeOnStandChanged = true;
        this.removeOnUserDeath = true;
    }

    @Override
    public void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SELECTED_LETTER, 0);
        builder.define(SELECTED_NUMBER, 0);
        builder.define(GRID_ORIGIN, Optional.empty());
        builder.define(GRID_FACING, Direction.SOUTH.get2DDataValue());
    }

    @Override
    public <T> void onSyncedDataUpdated(T oldValue, T newValue, EntityDataAccessor<T> dataAccessor) {}

    public int getSelectedLetter() {
        return synchedData.get(SELECTED_LETTER);
    }

    public void setSelectedLetter(int index) {
        synchedData.set(SELECTED_LETTER, Math.max(0, Math.min(maxGridSize - 1, index)));
    }

    public int getSelectedNumber() {
        return synchedData.get(SELECTED_NUMBER);
    }

    public void setSelectedNumber(int index) {
        synchedData.set(SELECTED_NUMBER, Math.max(0, Math.min(maxGridSize - 1, index)));
    }

    public Optional<BlockPos> getGridOrigin() {
        return synchedData.get(GRID_ORIGIN);
    }

    public Direction getGridFacing() {
        return Direction.from2DDataValue(synchedData.get(GRID_FACING));
    }

    public BlockPos cellPos(BlockPos origin, int letter, int number) {
        Direction facing = getGridFacing();
        return origin.relative(facing.getClockWise(), letter).relative(facing, number);
    }

    public boolean selectCellAt(double x, double z) {
        Optional<BlockPos> originOpt = getGridOrigin();
        if (originOpt.isEmpty()) return false;
        BlockPos origin = originOpt.get();

        int dx = Mth.floor(x) - origin.getX();
        int dz = Mth.floor(z) - origin.getZ();
        Direction facing = getGridFacing();
        Direction right = facing.getClockWise();
        int letter = dx * right.getStepX() + dz * right.getStepZ();
        int number = dx * facing.getStepX() + dz * facing.getStepZ();
        if (letter < 0 || letter >= maxGridSize || number < 0 || number >= maxGridSize) return false;

        setSelectedLetter(letter);
        setSelectedNumber(number);
        return true;
    }

    public void placeGridInFront(LivingEntity user) {
        Direction facing = user.getDirection();
        BlockPos anchor = snapToGround(level, user.blockPosition());
        BlockPos originA1 = anchor.relative(facing, 1).relative(facing.getClockWise(), -(maxGridSize / 2));
        synchedData.set(GRID_ORIGIN, Optional.of(originA1));
        synchedData.set(GRID_FACING, facing.get2DDataValue());
    }

    private static BlockPos snapToGround(BlockGetter level, BlockPos pos) {
        BlockPos.MutableBlockPos p = pos.mutable();
        for (int i = 0; i < maxGroundSnapRange; i++) {
            if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty()) {
                return p.immutable();
            }
            p.move(0, -1, 0);
        }
        return pos;
    }

    @Override
    protected void start() {
        if (!level.isClientSide() && getEntity() instanceof LivingEntity living) {
            placeGridInFront(living);
        }
    }

    @Override
    protected void tick() {
        if (level.isClientSide()) return;
        Optional<BlockPos> originOpt = getGridOrigin();
        if (originOpt.isEmpty() || getEntity() == null) return;
        BlockPos origin = originOpt.get();
        BlockPos farCorner = cellPos(origin, maxGridSize - 1, maxGridSize - 1);

        AABB catchBox = new AABB(
                Math.min(origin.getX(), farCorner.getX()), origin.getY() - maxCatchDepthBelow, Math.min(origin.getZ(), farCorner.getZ()),
                Math.max(origin.getX(), farCorner.getX()) + 1, origin.getY() + maxCatchHeightAbove, Math.max(origin.getZ(), farCorner.getZ()) + 1
        );

        for (Projectile projectile : level.getEntitiesOfClass(Projectile.class, catchBox)) {
            if (projectile.getPersistentData().getBoolean("ripples_balls_cd_redirected")) continue;
            if (userPower == null || userPower.getStamina() < 40f) continue;

            BlockPos cell = cellPos(origin, getSelectedLetter(), getSelectedNumber());
            double surface = getSurfaceY(level, cell.getX(), cell.getZ(), origin.getY());
            Vec3 dropPos = new Vec3(cell.getX() + 0.5, surface + dropHeight, cell.getZ() + 0.5);
            double speed = Math.max(1.2, projectile.getDeltaMovement().length());

            Vec3 velocity = new Vec3(0, -speed, 0);
            AABB cellColumn = new AABB(cell.getX(), surface, cell.getZ(), cell.getX() + 1, surface + dropHeight, cell.getZ() + 1);
            List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, cellColumn,
                    e -> e != getEntity() && e.isAlive());
            if (!targets.isEmpty()) {
                Vec3 aim = targets.get(0).getBoundingBox().getCenter().subtract(dropPos);
                if (aim.lengthSqr() > 1.0E-4) {
                    velocity = aim.normalize().scale(speed);
                }
            }

            projectile.setPos(dropPos.x, dropPos.y, dropPos.z);
            projectile.setDeltaMovement(velocity);
            projectile.hurtMarked = true;
            projectile.getPersistentData().putBoolean("ripples_balls_cd_redirected", true);

            userPower.consumeStamina(40f);
            userPower.addExp(0.05f); // maybe remove/decrease/increase it
        }
    }

    @Override
    protected void stop() {}

    public static double getSurfaceY(BlockGetter level, int x, int z, int anchorY) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = anchorY + maxSurfaceScanUp; y >= anchorY - maxSurfaceScanDown; y--) {
            pos.set(x, y, z);
            VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
            if (!shape.isEmpty()) {
                return y + shape.max(Direction.Axis.Y);
            }
        }
        return anchorY;
    }

    @Override
    public void writeAdditionalPacketData(FriendlyByteBuf buf, boolean sendingToUser) {
        super.writeAdditionalPacketData(buf, sendingToUser);
        Optional<BlockPos> origin = getGridOrigin();
        buf.writeBoolean(origin.isPresent());
        origin.ifPresent(buf::writeBlockPos);
        buf.writeVarInt(synchedData.get(GRID_FACING));
        buf.writeVarInt(getSelectedLetter());
        buf.writeVarInt(getSelectedNumber());
    }

    @Override
    public void readAdditionalPacketData(FriendlyByteBuf buf, boolean clientIsUser) {
        super.readAdditionalPacketData(buf, clientIsUser);
        Optional<BlockPos> origin = buf.readBoolean() ? Optional.of(buf.readBlockPos()) : Optional.empty();
        synchedData.set(GRID_ORIGIN, origin);
        synchedData.set(GRID_FACING, buf.readVarInt());
        setSelectedLetter(buf.readVarInt());
        setSelectedNumber(buf.readVarInt());
    }

    @Override
    protected void writeAdditionalSaveData(CompoundTag nbt) {
        super.writeAdditionalSaveData(nbt);
        getGridOrigin().ifPresent(pos -> nbt.putLong("GridOrigin", pos.asLong()));
        nbt.putInt("GridFacing", synchedData.get(GRID_FACING));
        nbt.putInt("Letter", getSelectedLetter());
        nbt.putInt("Number", getSelectedNumber());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("GridOrigin")) {
            synchedData.set(GRID_ORIGIN, Optional.of(BlockPos.of(nbt.getLong("GridOrigin"))));
        }
        synchedData.set(GRID_FACING, nbt.getInt("GridFacing"));
        setSelectedLetter(nbt.getInt("Letter"));
        setSelectedNumber(nbt.getInt("Number"));
    }
}