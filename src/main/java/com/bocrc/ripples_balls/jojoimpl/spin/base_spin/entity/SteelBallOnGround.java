package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.AirLensCustomEffect;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.github.standobyte.jojo.subsystems.ServerBlockDestroyTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;

import javax.annotation.Nullable;
import java.util.UUID;

import static com.github.standobyte.jojoimpl.stands.crazydiamond.CrazyDBlockBulletAbility.hardMaterial;

public class SteelBallOnGround extends Entity implements ItemSupplier, TraceableEntity, IEntityWithComplexSpawn {
    public ItemStack steelBall;
    private UUID ownerUUID;
    private Entity cachedOwner;

    private BallEffect ballEffect;

    public enum BallEffect {
        SHOOTING_SHARDS(1, 1),
        MIRAGES(0F, 2);

        public final float damageMultiplier;

        public final float spinConsumptionMultiplier;

        BallEffect(float damageMultiplier, float spinConsumptionMultiplier){
            this.damageMultiplier = damageMultiplier;
            this.spinConsumptionMultiplier = spinConsumptionMultiplier;
        }
    }

    public SteelBallOnGround(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public SteelBallOnGround(LivingEntity owner, Level level, ItemStack steelBall, BallEffect ballEffect) {
        super(AddonEntityTypes.STEEL_BALL_ON_GROUND.get(), level);
        this.steelBall = steelBall;
        this.cachedOwner = owner;
        this.ownerUUID = owner.getUUID();
        this.ballEffect = ballEffect;
    }

    protected void dropTheBall() {
        ItemEntity item = new ItemEntity(level(), position().x(), position().y() + 0.1, position().z(), getItem());
        item.setPickUpDelay(0);
        level().addFreshEntity(item);
        remove(RemovalReason.DISCARDED);
    }

    protected void returnTheBall(LivingEntity toOwner) {
        if (toOwner == null) {
            dropTheBall();
            return;
        }
        SteelBallProjectile projectile = new SteelBallProjectile(toOwner, level(), getItem(), SteelBallProjectile.BallThrow.BASE_THROW);
        projectile.moveTo(this.position());
        level().addFreshEntity(projectile);
        projectile.setReturning(true);
        this.remove(RemovalReason.DISCARDED);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.03F;
    }

    protected void consumeSpin(float spinUsage) {
        ItemStack steelBall = getItem();
        ItemSpinCharge spinCharge = steelBall.get(AddonItemComponents.SPIN_CHARGE.get());
        if (spinCharge != null) {
            spinCharge = spinCharge.copy();
            spinCharge.consumeSpinCharge(spinUsage);
            steelBall.set(AddonItemComponents.SPIN_CHARGE.get(), spinCharge);
        }
    }

    protected float getSpinCharge() {
        ItemStack steelBall = getItem();
        ItemSpinCharge spinCharge = steelBall.get(AddonItemComponents.SPIN_CHARGE.get());
        return spinCharge != null ? spinCharge.getSpinCharge() : 0;
    }

    protected boolean isGoldenRectangle() {
        ItemStack steelBall = getItem();
        ItemSpinCharge spinCharge = steelBall.get(AddonItemComponents.SPIN_CHARGE.get());
        return spinCharge != null && spinCharge.isGoldenRectangle();
    }

    @Override
    public void tick() {
        this.setDeltaMovement(this.getDeltaMovement().add(0.0F, -getDefaultGravity(), 0.0F));
        super.tick();
        this.move(MoverType.SELF, this.getDeltaMovement());
        if (this.level().isClientSide()) {
            ItemSpinCharge spinCharge = getItem().get(AddonItemComponents.SPIN_CHARGE.get());
            if (spinCharge != null) spinCharge.cl_updateRotation(level().getGameTime());
        } else {
            if (getOwner() == null
                    || !(getOwner() instanceof LivingEntity)
                    || getSpinCharge() <= 0) {
                dropTheBall();
                return;
            }
            ((ServerLevel)this.level()).sendParticles((
                    new BlockParticleOption(
                            ParticleTypes.BLOCK,
                            level().getBlockState(blockPosition())))
                            .setPos(blockPosition()),
                    getX(),
                    getY(),
                    getZ(),
                    3,
                    (double)0.0F,
                    (double)0.0F,
                    (double)0.0F,
                    (double)0.15F);
        }
        if (ballEffect == null) return;
        switch (ballEffect) {
            case MIRAGES:
                level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(8)).forEach(entity -> {
                    AirLensCustomEffect airLens = AirLensCustomEffect.getActualAirLensEffect(entity, true);
                    airLens.setCenter(this.position());
                    airLens.tickCount = 0;
                });
                if (!level().isClientSide() && tickCount == 200) returnTheBall((LivingEntity) getOwner());
                return;
            default:
                if (!level().isClientSide()) {
                    BlockPos[] neighbourBlocks = getBlocksAround(this.blockPosition());

                    int firstBlockIndex = -1;
                    for (int i = 0; i < 6; i++){
                        BlockPos pos = neighbourBlocks[i];
                        if (hardMaterial(level().getBlockState(pos))) {
                            firstBlockIndex = i;
                            break;
                        }
                    }

                    if (tickCount == 200 || firstBlockIndex == -1) {
                        if (tickCount >= 20) returnTheBall((LivingEntity) getOwner());
                        return;
                    }
                    BlockPos firstBlockPos = neighbourBlocks[firstBlockIndex];
                    Block block = level().getBlockState(firstBlockPos).getBlock();
                    if (tickCount % 3 == 0) {
                        ServerBlockDestroyTracker.BlockBreakResult blockBreak = ServerBlockDestroyTracker.addBlockDestroyProgress((ServerLevel) level(), this,
                                firstBlockPos, level().getBlockState(firstBlockPos), 0.4F);

                        consumeSpin(Math.min(
                                (this.isGoldenRectangle() ? 1
                                        : level().getBlockState(firstBlockPos).getDestroySpeed(level(), firstBlockPos) + 1),
                                getSpinCharge()));

                        if (blockBreak.progressNew >= 1) {
                            level().destroyBlock(firstBlockPos, false, this);
                        }
                        BlockBallProjectile projectile = new BlockBallProjectile((LivingEntity) getOwner(), level());
                        projectile.setBlock(block);
                        projectile.moveTo(this.getEyePosition());
                        projectile.shootFromRotation(this, 1.0F, 10.0F);
                        level().addFreshEntity(projectile);
                    }
                }
        }
    }

    private BlockPos[] getBlocksAround(BlockPos initialPos) {
        BlockPos[] result = new BlockPos[6];
        for (Direction direction : Direction.values()){
            result[5 - direction.ordinal() ] = (initialPos.relative(direction));
        }
        return result;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {

    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        this.steelBall = ItemStack.parse(this.registryAccess(), compoundTag.getCompound("Item")).orElse(null);
        if (compoundTag.hasUUID("Owner")) this.ownerUUID = compoundTag.getUUID("Owner");
        if (compoundTag.contains("BallEffect")) this.ballEffect = BallEffect.values()[compoundTag.getInt("BallEffect")];
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        compoundTag.put("Item", this.getItem().save(this.registryAccess()));
        if (ownerUUID != null) compoundTag.putUUID("Owner", ownerUUID);
        if (ballEffect != null) compoundTag.putInt("BallEffect", ballEffect.ordinal());
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        ItemStack.STREAM_CODEC.encode(buffer, steelBall);
        buffer.writeBoolean(ownerUUID != null);
        if (ownerUUID != null) buffer.writeUUID(ownerUUID);
        buffer.writeInt(ballEffect != null ? ballEffect.ordinal() : -1);
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf additionalData) {
        steelBall = ItemStack.STREAM_CODEC.decode(additionalData);
        if (additionalData.readBoolean()) setOwner(level().getEntities().get(additionalData.readUUID()));
        int effect = additionalData.readInt();
        ballEffect = effect >= 0 ? BallEffect.values()[effect] : null;
    }

    @Override
    public ItemStack getItem() {
        return steelBall;
    }

    public void setOwner(@Nullable Entity owner) {
        if (owner != null) {
            this.ownerUUID = owner.getUUID();
            this.cachedOwner = owner;
        }

    }

    @Nullable
    public Entity getOwner() {
        if (this.cachedOwner != null && !this.cachedOwner.isRemoved()) {
            return this.cachedOwner;
        } else {
            if (this.ownerUUID != null) {
                Level var2 = this.level();
                if (var2 instanceof ServerLevel serverlevel) {
                    this.cachedOwner = serverlevel.getEntity(this.ownerUUID);
                    return this.cachedOwner;
                }
            }

            return null;
        }
    }
}
