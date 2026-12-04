package com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.entityattachment.syncheddata.SyncedDataHolderExtended;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class ChocolateDiscoStandEffect extends StandEffectInstance implements SyncedDataHolderExtended {
    // some statics for grid
    public static final int maxGridSize = 11;
    public static final int maxSurfaceScanUp = 10;
    public static final int maxSurfaceScanDown = 64;
    private static final int maxGroundSnapRange = 64;
    private static final int maxCatchHeightAbove = 10;
    private static final int maxCatchDepthBelow = 2;
    private static final double dropHeight = 3.0;
    private static final String redirectTag = "ripples_balls_cd_redirected";

    public static final EntityDataAccessor<Integer> SELECTED_LETTER = SynchedEntityData.defineId(ChocolateDiscoStandEffect.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> SELECTED_NUMBER = SynchedEntityData.defineId(ChocolateDiscoStandEffect.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Optional<BlockPos>> GRID_ORIGIN = SynchedEntityData.defineId(ChocolateDiscoStandEffect.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    public static final EntityDataAccessor<Integer> GRID_FACING = SynchedEntityData.defineId(ChocolateDiscoStandEffect.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> TRACKED_ENTITY = SynchedEntityData.defineId(ChocolateDiscoStandEffect.class, EntityDataSerializers.INT);

    public record GridHeights(BlockPos origin, Direction facing, long gameTime, double[][] values) {}
    public GridHeights clientHeights;

    public ChocolateDiscoStandEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        this.removeOnStandChanged = true;
        this.removeOnUserDeath = true;
        this.removeOnUserLogout = true;
    }

    @Override
    public void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SELECTED_LETTER, 0);
        builder.define(SELECTED_NUMBER, 0);
        builder.define(GRID_ORIGIN, Optional.empty());
        builder.define(GRID_FACING, Direction.SOUTH.get2DDataValue());
        builder.define(TRACKED_ENTITY, -1);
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

    public int getTrackedEntityId() {
        return synchedData.get(TRACKED_ENTITY);
    }

    public void setTrackedEntity(@Nullable Entity entity) {
        synchedData.set(TRACKED_ENTITY, entity != null ? entity.getId() : -1);
    }

    @Nullable
    public Entity getTrackedEntity() {
        int id = getTrackedEntityId();
        if (id < 0) return null;
        Entity entity = level.getEntity(id);
        return entity != null && entity.isAlive() ? entity : null;
    }

    public BlockPos cellPos(BlockPos origin, int letter, int number) {
        return cellPos(origin, getGridFacing(), letter, number);
    }

    public boolean selectCellAt(double x, double z) {
        BlockPos origin = getGridOrigin().orElse(null);
        if (origin == null) return false;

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
        synchedData.set(GRID_ORIGIN, Optional.of(originInFront(user, facing)));
        synchedData.set(GRID_FACING, facing.get2DDataValue());
    }

    private BlockPos originInFront(LivingEntity user, Direction facing) {
        BlockPos anchor = snapToGround(level, user.blockPosition());
        return anchor.relative(facing, 1).relative(facing.getClockWise(), -(maxGridSize / 2));
    }

    private void followUser(LivingEntity user) {
        BlockPos oldOrigin = getGridOrigin().orElse(null);
        if (oldOrigin == null) return;

        Direction facing = user.getDirection();
        BlockPos newOrigin = originInFront(user, facing);
        if (newOrigin.equals(oldOrigin) && facing == getGridFacing()) return;

        BlockPos selected = cellPos(oldOrigin, getSelectedLetter(), getSelectedNumber());
        synchedData.set(GRID_ORIGIN, Optional.of(newOrigin));
        synchedData.set(GRID_FACING, facing.get2DDataValue());
        selectCellAt(selected.getX(), selected.getZ());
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
        if (userPower == null || getEntity() == null) { // thanks Stando...
            remove();
            return;
        }
        if (getEntity() instanceof LivingEntity user) followUser(user);
        if (getTrackedEntityId() >= 0) {
            Entity tracked = getTrackedEntity();
            if (tracked == null) setTrackedEntity(null);
            else selectCellAt(tracked.getX(), tracked.getZ());
        }
        BlockPos origin = getGridOrigin().orElse(null);
        if (origin == null) return;
        BlockPos farCorner = cellPos(origin, maxGridSize - 1, maxGridSize - 1);

        AABB catchBox = new AABB(
                Math.min(origin.getX(), farCorner.getX()), origin.getY() - maxCatchDepthBelow, Math.min(origin.getZ(), farCorner.getZ()),
                Math.max(origin.getX(), farCorner.getX()) + 1, origin.getY() + maxCatchHeightAbove, Math.max(origin.getZ(), farCorner.getZ()) + 1
        );
        List<Projectile> projectiles = level.getEntitiesOfClass(Projectile.class, catchBox, p -> !p.getPersistentData().getBoolean(redirectTag));
        if (projectiles.isEmpty()) return;

        BlockPos cell = cellPos(origin, getSelectedLetter(), getSelectedNumber());
        double surface = scanGridHeights(level, origin, getGridFacing())[getSelectedLetter()][getSelectedNumber()];
        AABB cellColumn = new AABB(cell.getX(), surface, cell.getZ(), cell.getX() + 1, surface + dropHeight, cell.getZ() + 1);
        LivingEntity target = level.getEntitiesOfClass(LivingEntity.class, cellColumn, e -> e != getEntity() && e.isAlive())
                .stream().findFirst().orElse(null);
        Vec3 dropPos = target != null
                ? target.getEyePosition().add(Vec3.directionFromRotation(0, target.getYHeadRot()).scale(target.getBbWidth() * 0.75 + 1))
                : new Vec3(cell.getX() + 0.5, surface + dropHeight, cell.getZ() + 0.5);
        Vec3 aim = target != null ? target.getEyePosition().subtract(dropPos) : null;

        for (Projectile projectile : projectiles) {
            if (userPower.getStamina() < 40f) break;

            double speed = Math.max(1.2, projectile.getDeltaMovement().length());
            Vec3 velocity = aim != null && aim.lengthSqr() > 1.0E-4 ? aim.normalize().scale(speed) : new Vec3(0, -speed, 0);

            projectile.setPos(dropPos.x, dropPos.y, dropPos.z);
            projectile.setDeltaMovement(velocity);
            projectile.hurtMarked = true;
            projectile.getPersistentData().putBoolean(redirectTag, true);

            userPower.consumeStamina(40f);
            userPower.addExp(0.05f); // maybe remove/decrease/increase it
        }
    }

    @Override
    protected void stop() {}

    @SubscribeEvent
    public static void resetInvulnerabilityOnRedirectedHit(ProjectileImpactEvent event) {
        if (event.getProjectile().level().isClientSide() || !event.getProjectile().getPersistentData().getBoolean(redirectTag)) return;
        if (event.getRayTraceResult() instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity target) {
            target.invulnerableTime = 0;
        }
    }

    public static double[][] scanGridHeights(BlockGetter level, BlockPos origin, Direction facing) {
        double[][] heights = new double[maxGridSize][maxGridSize];

        for (int letter = 0; letter < maxGridSize; letter++) {
            int fromY = origin.getY();
            for (int number = 0; number < maxGridSize; number++) {
                BlockPos pos = cellPos(origin, facing, letter, number);
                int floorY = findFloorY(level, pos.getX(), pos.getZ(), fromY);
                heights[letter][number] = floorY == NO_FLOOR ? fromY + 1.0 : surfaceY(level, pos.getX(), floorY, pos.getZ());
                fromY = (int) Math.ceil(heights[letter][number]) - 1;
            }
        }

        return heights;
    }

    private static final int NO_FLOOR = Integer.MIN_VALUE;

    private static int findFloorY(BlockGetter level, int x, int z, int fromY) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        if (isFree(level, pos.set(x, fromY, z))) {
            for (int y = fromY - 1; y >= fromY - maxSurfaceScanDown; y--) {
                if (!isFree(level, pos.set(x, y, z))) return y;
            }
        }
        else {
            for (int y = fromY; y < fromY + maxSurfaceScanUp; y++) {
                if (isFree(level, pos.set(x, y + 1, z))) return y;
            }
        }
        return NO_FLOOR;
    }

    private static boolean isFree(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    private static double surfaceY(BlockGetter level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        VoxelShape shape = level.getBlockState(pos).getShape(level, pos); // outline shape, collision one is 1.5 high on fences/walls
        return y + shape.max(Direction.Axis.Y);
    }

    public static BlockPos cellPos(BlockPos origin, Direction facing, int letter, int number) {
        return origin.relative(facing.getClockWise(), letter).relative(facing, number);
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
        buf.writeInt(getTrackedEntityId());
    }

    @Override
    public void readAdditionalPacketData(FriendlyByteBuf buf, boolean clientIsUser) {
        super.readAdditionalPacketData(buf, clientIsUser);
        Optional<BlockPos> origin = buf.readBoolean() ? Optional.of(buf.readBlockPos()) : Optional.empty();
        synchedData.set(GRID_ORIGIN, origin);
        synchedData.set(GRID_FACING, buf.readVarInt());
        setSelectedLetter(buf.readVarInt());
        setSelectedNumber(buf.readVarInt());
        synchedData.set(TRACKED_ENTITY, buf.readInt());
    }
}