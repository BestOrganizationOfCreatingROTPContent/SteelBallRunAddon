package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity;

import com.bocrc.ripples_balls.init.AddonDamageType;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.attachments.BlockTransparencyTracker;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.AttackRedirectCustomEffect;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.HemispatialNeglectEffect;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.WreckingBallItem;
import com.bocrc.ripples_balls.network.toClient.BlockTransparencySyncPacket;
import com.bocrc.ripples_balls.network.toClient.SteelBallProjectileSyncPacket;
import com.github.standobyte.jojo.customobjects.DamageSourceModified;
import com.github.standobyte.jojo.customobjects.entity_projectile.ModdedProjectileEntity;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.jojo.subsystems.entity_playerwrapper.EntityAsPlayerWrapper;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.util.functions.DamageUtil;
import com.github.standobyte.jojo.util.functions.JojoModUtil;
import com.github.standobyte.jojo.util.functions.UtilFunctions;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.AttackRedirectCustomEffect.getActualAttackRedirectEffect;

public class SteelBallProjectile extends ModdedProjectileEntity implements ItemSupplier, ProjectileWithTracer {
    private static final EntityDataAccessor<ItemStack> DATA_BALL = SynchedEntityData.defineId(SteelBallProjectile.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Boolean> DATA_SATELLITES_RELEASED = SynchedEntityData.defineId(SteelBallProjectile.class, EntityDataSerializers.BOOLEAN);

    private boolean isReturning;
    private boolean isBreakingBlock;

    public enum BallThrow {
        BASE_THROW(1, 1),
        DISARMING_THROW(0.5F, 2),
        VIBRATION_SENSING_THROW(0, 2),
        REDIRECTING_THROW(1, 2);

        public final float damageMultiplier;

        public final float spinConsumptionMultiplier;

        BallThrow(float damageMultiplier, float spinConsumptionMultiplier){
            this.damageMultiplier = damageMultiplier;
            this.spinConsumptionMultiplier = spinConsumptionMultiplier;
        }
    }

    protected BallThrow ballThrow;

    public SteelBallProjectile(EntityType<? extends SteelBallProjectile> type, Level level) {
        super(type, level);
        entityData.set(DATA_BALL, SteelBallItem.withSpinCharge(1));
        this.ballThrow = BallThrow.BASE_THROW;
    }

    public SteelBallProjectile(LivingEntity shooter, Level level, ItemStack steelBall, BallThrow ballThrow) {
        super(AddonEntityTypes.STEEL_BALL.get(), shooter, level);
        entityData.set(DATA_BALL, steelBall);
        this.ballThrow = ballThrow;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_BALL, ItemStack.EMPTY);
        builder.define(DATA_SATELLITES_RELEASED, false);
    }


    @Override
    protected boolean hasGravity() {
        return !isReturning();
    }

    @Override
    protected boolean constVelocity() {
        return false;
    }

    @Override
    protected double getGravityAcceleration() {
        return 0.015;
    }

    @Override
    public int ticksLifespan() {
        return Integer.MAX_VALUE;
    }

    @Override
    protected float getBaseDamage() {
        return 2;
    }
    @Override
    protected float getDamageAmount() {
        return ((getSpinCharge()/10F) + getBaseDamage()) * ballThrow.damageMultiplier;
    }

    protected void consumeSpin(float spinUsage) {
        ItemStack steelBall = getItem().copy();
        ItemSpinCharge spinCharge = steelBall.get(AddonItemComponents.SPIN_CHARGE.get());
        if (spinCharge != null) {
            spinCharge = spinCharge.copy();
            spinCharge.consumeSpinCharge(spinUsage);
            steelBall.set(AddonItemComponents.SPIN_CHARGE.get(), spinCharge);
            entityData.set(DATA_BALL, steelBall);
        }
    }

    public float getSpinCharge(){
        ItemStack steelBall = getItem();
        ItemSpinCharge spinCharge = steelBall.get(AddonItemComponents.SPIN_CHARGE.get());
        return spinCharge != null ? spinCharge.getSpinCharge() : 0;
    }

    protected void setGoldenRectangle(boolean goldenRectangle) {
        ItemStack steelBall = getItem().copy();
        ItemSpinCharge spinCharge = steelBall.get(AddonItemComponents.SPIN_CHARGE.get());
        if (spinCharge != null) {
            spinCharge = spinCharge.copy();
            spinCharge.setGoldenRectangle(goldenRectangle);
            steelBall.set(AddonItemComponents.SPIN_CHARGE.get(), spinCharge);
            entityData.set(DATA_BALL, steelBall);
        }
    }

    protected boolean goldenRectangle() {
        ItemStack steelBall = getItem();
        ItemSpinCharge spinCharge = steelBall.get(AddonItemComponents.SPIN_CHARGE.get());
        return spinCharge != null && spinCharge.isGoldenRectangle() && spinCharge.getSpinCharge() >= 25;
    }

    @Override
    protected DamageSource getDamageSource(LivingEntity owner) {
        ResourceKey<DamageType> damageTypeKey = goldenRectangle() ? AddonDamageType.GOLDEN_SPIN : AddonDamageType.SPIN;
        Vec3 damagePosition = null;
        DamageSource damageSource = new DamageSource(DamageUtil.type(level(), damageTypeKey), this, owner, damagePosition);
        DamageSourceModified knockback = (DamageSourceModified) damageSource;
        knockback.jojo_ripples$modifyKnockback(0, .35F);
        return damageSource;
    }

    @Override
    protected void breakProjectile(ActionTarget.TargetType targetType, HitResult hitTarget) {
        if (level().isClientSide()) return;
        consumeSpin(Math.min(calculateConsumedSpin(hitTarget), getSpinCharge()));
        if (goldenRectangle()) {
            setGoldenRectangle(false);
        }
        if (!isReturning() && getOwner() != null) {
            Optional<PlayerPower> power = PlayerPower.getOptional(getOwner());
            if (power.isEmpty() || (power.get().getPowerType() != AddonPlayerPowers.SPIN.get())) {
                this.discard();
                dropTheBall();
                return;
            }
            setReturning(true);
        }
        if (getSpinCharge() <= 0){
            playBallSound(AddonSoundEvents.STEEL_BALL_DAMAGED.get());
            this.discard();
            dropTheBall();
        }
    }

    private float calculateConsumedSpin(HitResult result){
        if (result != null){
            switch (result.getType()){
                case BLOCK:
                    BlockPos blockPos = ((BlockHitResult)result).getBlockPos();
                    BlockState block = level().getBlockState(blockPos);
                    return goldenRectangle() ? 1 : (block.getDestroySpeed(level(), blockPos) + 1) * ballThrow.spinConsumptionMultiplier;
                case ENTITY:
                    return getDamageAmount() * ballThrow.spinConsumptionMultiplier;
                default:
                    return 1;
            }
        }
        return 1;
    }

    @Override
    protected boolean hurtTarget(Entity target, LivingEntity owner) {
        if (target instanceof LivingEntity living && living.getLastDamageSource() != null && living.getLastDamageSource().getDirectEntity() instanceof SteelBallProjectile ball && ball != this) {
            living.invulnerableTime = 0;
        }
        return super.hurtTarget(target, owner);
    }

    @Override
    protected void onHitEntity(EntityHitResult entityRayTraceResult) {
        super.onHitEntity(entityRayTraceResult);
        Entity hitEntity = entityRayTraceResult.getEntity();
        if (!level().isClientSide()) playBallSound(AddonSoundEvents.STEEL_BALL_HIT.get());
        if (hitEntity instanceof LivingEntity hitLivingEntity) {
            if (!level().isClientSide() && getItem().getItem() instanceof WreckingBallItem) {
                HemispatialNeglectEffect.apply(hitLivingEntity);
            }
            if (PlayerPower.get(getOwner()) == null) return;
            SpinData data = PlayerPower.get(getOwner()).getCurTypeData(AddonPlayerPowers.SPIN).orElse(null);
            if (data == null) return;
            if (!(hitLivingEntity instanceof ArmorStand)) data.addSpinMastery(getOwner(), 2f);
            switch (ballThrow) {
                case DISARMING_THROW:
                    hitLivingEntity.stopUsingItem();
                    hitLivingEntity.getHandSlots().forEach(itemStack -> {
                        ItemStack stack = itemStack.copyAndClear();
                        ItemEntity itemEntity = hitLivingEntity.spawnAtLocation(stack, 0.1F);
                        if (itemEntity != null)
                            itemEntity.setPickUpDelay(40);
                        // todo move it to separate logic making entities to run for an item and making them not picking up items after this
                        if (hitLivingEntity instanceof Mob mob) {
                            mob.setCanPickUpLoot(true);
                        }
                    });
                    return;
                case REDIRECTING_THROW:
                    AttackRedirectCustomEffect attackRedirect = getActualAttackRedirectEffect(hitLivingEntity, true);
                    attackRedirect.setEntity(getOwner());
                    attackRedirect.tickCount = 0;
                    return;
                default:
                    return;
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        BlockPos pos = blockHitResult.getBlockPos();
        Level level = this.level();
        BlockTransparencyTracker transparencyTracker = level.getData(AddonDataAttachmentTypes.SCAN);
        if (!level.isClientSide()) playBallSound(AddonSoundEvents.STEEL_BALL_IMPACT.get());
        switch (isReturning() ? BallThrow.BASE_THROW : ballThrow) {
            case VIBRATION_SENSING_THROW:
                if (level.isClientSide()) return;
                for (int x = -2; x < 3; x++) {
                    for (int y = -2; y < 3; y++) {
                        for (int z = -2; z < 3; z++) {
                            BlockPos scanPos = pos.offset(x, y, z);
                            if (!level.getBlockState(scanPos).getCollisionShape(level, scanPos).isEmpty()) {
                                transparencyTracker.addBlockTransparency(scanPos);
                            }
                        }
                    }
                }
                breakProjectile(ActionTarget.TargetType.BLOCK, blockHitResult);
                if (this.level() instanceof ServerLevel serverLevel) PacketDistributor.sendToPlayersInDimension(serverLevel, new BlockTransparencySyncPacket(transparencyTracker.transparentBlocks));
                return;
            default:
                BlockState blockstate = this.level().getBlockState(blockHitResult.getBlockPos());
                blockstate.onProjectileHit(this.level(), blockstate, blockHitResult, this);
                if (!level.isClientSide() && isAlive()) {
                    BlockPos blockPos = blockHitResult.getBlockPos();
                    LivingEntity owner = getOwner();
                    boolean brokenBlock = owner != null && !JojoModUtil.canEntityDestroy(level, blockPos, level.getBlockState(blockPos), owner) ?
                            false
                            : destroyBlock(blockHitResult);
                    afterBlockHit(blockHitResult, brokenBlock);
                    if (isReturning() && !brokenBlock) {
                        setPos(blockHitResult.getLocation().subtract(getDeltaMovement().normalize().scale(0.2)));
                        discard();
                        dropTheBall();
                        return;
                    }
                    breakProjectile(ActionTarget.TargetType.BLOCK, blockHitResult);
                }
        }
    }

    protected void afterBlockHit(BlockHitResult blockRayTraceResult, boolean blockDestroyed) {
        if (blockDestroyed) {
            PlayerPower power = PlayerPower.get(getOwner());
            if (power == null) return;
            SpinData data = power.getCurTypeData(AddonPlayerPowers.SPIN).orElse(null);
            if (data == null) return;
            data.addSpinMastery(getOwner(), 0.25f);
        }
    }

    protected void dropTheBall() {
        ItemEntity item = new ItemEntity(level(), position().x(), position().y() + 0.1, position().z(), getItem());
        item.setPickUpDelay(0);
        level().addFreshEntity(item);
    }

    @Override
    public void tick() {
        if (!level().isClientSide() && !isAcceptibleReturnOwner()){
            this.discard();
            spawnAtLocation(getItem(), 0.1F);
            return;
        }
        super.tick();
        if (isRemoved()) return;
        // вообще это бы переделать, что визуально, что механически, но ради тестов я решил что-то вот такое прикинуть
        if (!level().isClientSide() && !isSatellitesReleased() && !isReturning() && tickCount >= 4 && getItem().getItem() instanceof WreckingBallItem) {
            releaseSatellites();
        }
        if (level().isClientSide()) {
            ItemSpinCharge spinCharge = getItem().get(AddonItemComponents.SPIN_CHARGE.get());
            if (spinCharge != null) spinCharge.cl_updateRotation(level().getGameTime());
        }
        if (isReturning() && getOwner() != null) {
            Vec3 vectorToOwner = position().vectorTo(getOwner().getEyePosition().add(0, 0, 0));
            Vec3 rotationsToOwner = vectorToOwner.normalize();
            this.setDeltaMovement(this.getDeltaMovement().scale(0.3F).add(rotationsToOwner.scale(0.7F)));
            if (!level().isClientSide() && vectorToOwner.length() <= 0.75F) {
                this.discard();
                if (catchTheBallWith(InteractionHand.MAIN_HAND) || catchTheBallWith(InteractionHand.OFF_HAND)) {
                    playBallSound(AddonSoundEvents.STEEL_BALL_CATCH.get());
                }
                else {
                    dropTheBall();
                }
            }
        }
    }

    public boolean isSatellitesReleased() {
        return entityData.get(DATA_SATELLITES_RELEASED);
    }

    private void releaseSatellites() {
        LivingEntity owner = getOwner();
        Vec3 motion = getDeltaMovement();
        double speed = motion.length();
        if (owner == null || speed < 0.1 || getSpinCharge() <= 0) return;
        entityData.set(DATA_SATELLITES_RELEASED, true);
        Vec3 direction = motion.scale(1 / speed);
        for (int i = 0; i < 6; i++) {
            WreckingBallSatellite satellite = new WreckingBallSatellite(owner, level());
            satellite.setPos(position());
            Vec3 spread = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).scale(0.25);
            satellite.setDeltaMovement(direction.add(spread).normalize().scale(speed));
            level().addFreshEntity(satellite);
        }
    }

    private boolean catchTheBallWith(InteractionHand hand) {
        if (hand == null || getOwner() == null) {
            return false;
        }
        EquipmentSlot equipmentSlot = UtilFunctions.getHandSlot(hand);
        if (!getOwner().hasItemInSlot(equipmentSlot)) {
            getOwner().setItemInHand(hand, getItem());
            if (getOwner() instanceof EntityAsPlayerWrapper npc) {
                Inventory inventory = npc.asPlayer().getInventory();
                int slot = hand == InteractionHand.MAIN_HAND ? 0 : 40;
                ItemStack currentItem = inventory.getItem(slot);
                ItemStack itemToGive = getItem().copy();
                if (currentItem.isEmpty() || ItemStack.isSameItemSameComponents(currentItem, itemToGive)) {
                    inventory.add(slot, itemToGive);
                }
            }
            return true;
        }
        return false;
    }

    @Override
    protected float getMaxHardnessBreakable() {
        return goldenRectangle() ? 100 : (getSpinCharge()/20F) + 1;
    }

    @Override
    public boolean standDamage() {
        return goldenRectangle();
    }

    @Override
    public ItemStack getItem() {
        return entityData.get(DATA_BALL);
    }

    private boolean isAcceptibleReturnOwner() {
        Entity entity = this.getOwner();
        return entity != null && entity.isAlive() && (!(entity instanceof ServerPlayer) || !entity.isSpectator());
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        super.writeSpawnData(buffer);
        buffer.writeBoolean(isReturning());
        buffer.writeInt(ballThrow.ordinal());
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf additionalData) {
        super.readSpawnData(additionalData);
        setReturning(additionalData.readBoolean());
        ballThrow = BallThrow.values()[additionalData.readInt()];
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        if (!getItem().isEmpty()) nbt.put("Item", getItem().save(registryAccess()));
        nbt.putString("BallThrow", ballThrow.name());
        nbt.putBoolean("Returning", isReturning);
        nbt.putBoolean("SatellitesReleased", isSatellitesReleased());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("Item")) ItemStack.parse(registryAccess(), nbt.getCompound("Item")).ifPresent(ball -> entityData.set(DATA_BALL, ball));
        if (nbt.contains("BallThrow")) ballThrow = BallThrow.valueOf(nbt.getString("BallThrow"));
        isReturning = nbt.getBoolean("Returning");
        entityData.set(DATA_SATELLITES_RELEASED, nbt.getBoolean("SatellitesReleased"));
        if (!level().isClientSide() && isAddedToLevel()) {
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(this, new SteelBallProjectileSyncPacket(getId(), isReturning));
            hurtMarked = true;
        }
    }

    public boolean isReturning() {
        return isReturning;
    }

    public void setReturning(boolean returning) {
        isReturning = returning;
        if (!this.level().isClientSide()) PacketDistributor.sendToPlayersTrackingEntityAndSelf(this, new SteelBallProjectileSyncPacket(this.getId(), returning));
        this.setDeltaMovement(new Vec3(0, 0, 0));
    }

    private void playBallSound(SoundEvent sound) {
        level().playSound(null, getX(), getY(), getZ(), sound, SoundSource.PLAYERS, 1, 0.9F + random.nextFloat() * 0.2F);
    }

    //This somehow crashes
    @Override
    public void playSound(SoundEvent sound, float volume, float pitch) {
    }

    private final List<Vec3> trailPoints = new ArrayList<>();

    @Override
    public List<Vec3> getTrailPoints() {
        return trailPoints;
    }
    @Override
    public float trailLength() {
        return 20;
    }
}
