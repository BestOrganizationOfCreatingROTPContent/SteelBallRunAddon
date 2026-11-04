package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity;

import com.bocrc.ripples_balls.init.AddonDamageType;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.attachments.BlockTransparencyTracker;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.AttackRedirectCustomEffect;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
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
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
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
        this.steelBall = SteelBallItem.withSpinCharge(1);
        this.ballThrow = BallThrow.BASE_THROW;
    }

     protected ItemStack steelBall;

    public SteelBallProjectile(LivingEntity shooter, Level level, ItemStack steelBall, BallThrow ballThrow) {
        super(AddonEntityTypes.STEEL_BALL.get(), shooter, level);
        this.steelBall = steelBall;
        this.ballThrow = ballThrow;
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
        ItemStack steelBall = getItem();
        ItemSpinCharge spinCharge = steelBall.get(AddonItemComponents.SPIN_CHARGE.get());
        if (spinCharge != null) spinCharge.consumeSpinCharge(spinUsage);
    }

    protected float getSpinCharge() {
        ItemStack steelBall = getItem();
        ItemSpinCharge spinCharge = steelBall.get(AddonItemComponents.SPIN_CHARGE.get());
        return spinCharge != null ? spinCharge.getSpinCharge() : 0;
    }

    protected void setGoldenRectangle(boolean goldenRectangle) {
        ItemStack steelBall = getItem();
        ItemSpinCharge spinCharge = steelBall.get(AddonItemComponents.SPIN_CHARGE.get());
        if (spinCharge != null) spinCharge.setGoldenRectangle(goldenRectangle);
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
        consumeSpin(Math.min(calculateConsumedSpin(hitTarget), getSpinCharge()));
        if (goldenRectangle()) {
            setGoldenRectangle(false);
        }
        if (!level().isClientSide && !isReturning() && getOwner() != null) {
            Optional<PlayerPower> power = PlayerPower.getOptional(getOwner());
            if (power.isEmpty() || (power.get().getPowerType() != AddonPlayerPowers.SPIN.get())) {
                this.discard();
                dropTheBall();
                return;
            }
            setReturning(true);
        }
        if (getSpinCharge() <= 0){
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
    protected void onHitEntity(EntityHitResult entityRayTraceResult) {
        super.onHitEntity(entityRayTraceResult);
        Entity hitEntity = entityRayTraceResult.getEntity();
        if (hitEntity instanceof LivingEntity hitLivingEntity) {
            if (PlayerPower.get(getOwner()) == null) return;
            SpinData data = PlayerPower.get(getOwner()).getCurTypeData(AddonPlayerPowers.SPIN).orElse(null);
            if (data == null) return;
            data.addSpinMastery(1f);
            switch (ballThrow) {
                case DISARMING_THROW:
                    hitLivingEntity.stopUsingItem();
                    hitLivingEntity.getHandSlots().forEach(itemStack -> {
                        ItemStack stack = itemStack.copyAndClear();
                        hitLivingEntity.spawnAtLocation(stack, 0.1F);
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
        switch (ballThrow) {
            case VIBRATION_SENSING_THROW:
                for (int x = -2; x < 3; x++) {
                    for (int y = -2; y < 3; y++) {
                        for (int z = -2; z < 3; z++) {
                            BlockPos scanPos = pos.offset(x, y, z);
                            if (level.getBlockState(scanPos).canOcclude() && !level.getBlockState(scanPos).is(BlockTags.AIR)) {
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
                    breakProjectile(ActionTarget.TargetType.BLOCK, blockHitResult);
                }
        }
    }

    protected void afterBlockHit(BlockHitResult blockRayTraceResult, boolean blockDestroyed) {
        if (blockDestroyed) {
            SpinData data = PlayerPower.get(getOwner()).getCurTypeData(AddonPlayerPowers.SPIN).orElse(null);
            if (data == null) return;
            data.addSpinMastery(1f);
        }
    }

    protected void dropTheBall() {
        ItemEntity item = new ItemEntity(level(), position().x(), position().y() + 0.1, position().z(), getItem());
        item.setPickUpDelay(0);
        level().addFreshEntity(item);
    }

    @Override
    public void tick() {
        super.tick();
        if (!isAcceptibleReturnOwner()){
            this.discard();
            spawnAtLocation(getItem(), 0.1F);
        }
        if (isReturning() && getOwner() != null) {
            Vec3 vectorToOwner = position().vectorTo(getOwner().getEyePosition().add(0, 0, 0));
            Vec3 rotationsToOwner = vectorToOwner.normalize();
            this.setDeltaMovement(this.getDeltaMovement().scale(0.3F).add(rotationsToOwner.scale(0.7F)));
            if (vectorToOwner.length() <= 0.75F) {
                this.discard();
                if (!catchTheBallWith(InteractionHand.MAIN_HAND) && !catchTheBallWith(InteractionHand.OFF_HAND)) {
                    dropTheBall();
                }
            }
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
        return steelBall;
    }

    private boolean isAcceptibleReturnOwner() {
        Entity entity = this.getOwner();
        return entity != null && entity.isAlive() && (!(entity instanceof ServerPlayer) || !entity.isSpectator());
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        super.writeSpawnData(buffer);
        ItemStack.STREAM_CODEC.encode(buffer, steelBall);
        buffer.writeBoolean(isReturning());
        buffer.writeInt(ballThrow.ordinal());
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf additionalData) {
        super.readSpawnData(additionalData);
        steelBall = ItemStack.STREAM_CODEC.decode(additionalData);
        setReturning(additionalData.readBoolean());
        ballThrow = BallThrow.values()[additionalData.readInt()];
    }
    public boolean isReturning() {
        return isReturning;
    }

    public void setReturning(boolean returning) {
        isReturning = returning;
        if (!this.level().isClientSide()) PacketDistributor.sendToPlayersTrackingEntityAndSelf(this, new SteelBallProjectileSyncPacket(this.getId(), returning));
        this.setDeltaMovement(new Vec3(0, 0, 0));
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
