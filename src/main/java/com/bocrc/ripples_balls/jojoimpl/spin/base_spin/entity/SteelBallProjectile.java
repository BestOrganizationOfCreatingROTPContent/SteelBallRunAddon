package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity;

import com.bocrc.ripples_balls.init.AddonDamageType;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.AddonItemDataComponents;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.github.standobyte.jojo.mc.entity.projectile.ModdedProjectileEntity;
import com.github.standobyte.jojo.util.damage.DamageUtil;
import com.github.standobyte.jojo.util.damage.RipplesModifiedDamageSource;
import com.github.standobyte.jojo.util.target.ActionTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class SteelBallProjectile extends ModdedProjectileEntity implements ItemSupplier {

    private boolean isReturning;
    private boolean disarming;

    public SteelBallProjectile(LivingEntity shooter, Level level, boolean disarming) {
        super(AddonEntityTypes.STEEL_BALL.get(), shooter, level);
        this.steelBall = SteelBallItem.withSpinCharge(25);
        this.disarming = disarming;
    }

    public SteelBallProjectile(EntityType<? extends SteelBallProjectile> type, Level level) {
        super(type, level);
        this.steelBall = SteelBallItem.withSpinCharge(1);
        this.disarming = false;
    }

     protected ItemStack steelBall;

    public SteelBallProjectile(LivingEntity shooter, Level level, ItemStack steelBall, boolean disarming) {
        super(AddonEntityTypes.STEEL_BALL.get(), shooter, level);
        this.steelBall = steelBall;
        this.disarming = disarming;
    }

    @Override
    protected boolean hasGravity() {
        return true;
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
        return isDisarming() ? 0 : (getSpinCharge()/10F) + getBaseDamage();
    }

    public boolean isDisarming(){
        return disarming;
    }

    protected void consumeSpin(float spinUsage){
        ItemStack steelBall = getItem();
        ItemSpinCharge spinCharge = steelBall.get(AddonItemDataComponents.SPIN_CHARGE.get());
        spinCharge.consumeSpinCharge(spinUsage);
    }

    protected float getSpinCharge(){
        ItemStack steelBall = getItem();
        ItemSpinCharge spinCharge = steelBall.get(AddonItemDataComponents.SPIN_CHARGE.get());
        return spinCharge.getSpinCharge();
    }

    protected void setGoldenRectangle(boolean goldenRectangle){
        ItemStack steelBall = getItem();
        ItemSpinCharge spinCharge = steelBall.get(AddonItemDataComponents.SPIN_CHARGE.get());
        spinCharge.setGoldenRectangle(goldenRectangle);
    }

    protected boolean goldenRectangle(){
        ItemStack steelBall = getItem();
        ItemSpinCharge spinCharge = steelBall.get(AddonItemDataComponents.SPIN_CHARGE.get());
        return spinCharge.isGoldenRectangle() && spinCharge.getSpinCharge() >= 25;
    }

    @Override
    protected DamageSource getDamageSource(LivingEntity owner) {
        ResourceKey<DamageType> damageTypeKey = goldenRectangle() ? AddonDamageType.GOLDEN_SPIN : AddonDamageType.SPIN;
        Vec3 damagePosition = null;
        DamageSource damageSource = new DamageSource(DamageUtil.type(level(), damageTypeKey), this, owner, damagePosition);
        RipplesModifiedDamageSource knockback = (RipplesModifiedDamageSource) damageSource;
        knockback.jojo_ripples$modifyKnockback(0, .35F);
        return damageSource;
    }

    @Override
    protected void breakProjectile(ActionTarget.TargetType targetType, HitResult hitTarget) {
        consumeSpin(Math.min(calculateConsumedSpin(hitTarget), getSpinCharge()));
        if (goldenRectangle()){
            setGoldenRectangle(false);
        }
        if (!isReturning() && getOwner() != null){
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
                    return goldenRectangle() ? 1 : block.getDestroySpeed(level(), blockPos) + 1;
                case ENTITY:
                    return isDisarming() ? 5 : getDamageAmount();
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
        if (hitEntity instanceof LivingEntity hitLivingEntity){
            hitLivingEntity.stopUsingItem();
            hitLivingEntity.getHandSlots().forEach(itemStack -> {
                ItemStack stack = itemStack.copyAndClear();
                hitLivingEntity.spawnAtLocation(stack, 0.1F);
            });
        }
    }

    protected void dropTheBall(){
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
        if (isReturning() && getOwner() != null){
            Vec3 vectorToOwner = position().vectorTo(getOwner().getEyePosition().add(0, -1, 0));
            Vec3 rotationsToOwner = new Vec3(vectorToOwner.x()/vectorToOwner.length(), vectorToOwner.y()/vectorToOwner.length(), vectorToOwner.z()/vectorToOwner.length());
            Vec3 returnVector = new Vec3(1.5, 1.5, 1.5).multiply(rotationsToOwner);
            this.setDeltaMovement(returnVector);
            if (vectorToOwner.length() <= 0.75F){
                this.discard();
                dropTheBall();
            }
        }
    }
    @Override
    protected float getMaxHardnessBreakable() {
        return goldenRectangle() ? 100 : (getSpinCharge()/20F) + 1;
    }

    @Override
    public boolean standDamage() {
        return false;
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
        buffer.writeBoolean(disarming);
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf additionalData) {
        super.readSpawnData(additionalData);
        steelBall = ItemStack.STREAM_CODEC.decode(additionalData);
        disarming = additionalData.readBoolean();
    }
    public boolean isReturning() {
        return isReturning;
    }

    public void setReturning(boolean returning) {
        isReturning = returning;
    }

    //This somehow crashes
    @Override
    public void playSound(SoundEvent sound, float volume, float pitch) {
    }
}
