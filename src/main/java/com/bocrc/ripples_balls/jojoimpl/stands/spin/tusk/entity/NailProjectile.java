package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity;

import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.ProjectileWithTracer;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability.InfiniteRotationBarrageAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability.TuskGoldenRectangleAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.NailData;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.effect.InfiniteRotationEffect;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.util.AddonUtil;
import com.github.standobyte.jojo.customobjects.entity_projectile.ModdedProjectileEntity;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class NailProjectile extends ModdedProjectileEntity implements ProjectileWithTracer {

    private int spinCharge;

    private float rotationDegrees;

    private int hits;

    private boolean isGoldenRectangle;

    public boolean infiniteRotation;
    private boolean leftHole;

    public NailProjectile(EntityType<? extends NailProjectile> type, Level level) {
        super(type, level);
    }

    public NailProjectile(LivingEntity shooter, Level level, NailData.Nail nail) {
        super(AddonEntityTypes.NAIL.get(), shooter, level);
        this.setSpinCharge(nail.getSpinCharge());
        this.isGoldenRectangle = nail.isGoldenRectangle();
        this.hits = Math.round((float) spinCharge / 10);
        if (isGoldenRectangle) this.hits ++;
    }

    public int getSpinCharge(){
        return spinCharge;
    }

    public void setSpinCharge(int spinCharge){
//        RipplesAddon.getLogger().debug("Set spinCharge to {}", spinCharge);
        this.spinCharge = spinCharge;
    }

    public void updateRotation(){
        this.rotationDegrees += this.spinCharge;
        if (rotationDegrees > 360 || rotationDegrees < -360){
            rotationDegrees = rotationDegrees % 360;
        }
    }

    public float getRotationDegrees(){
        return rotationDegrees;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) this.updateRotation();

    }

    @Override
    protected void onHitEntity(EntityHitResult entityRayTraceResult) {
        if (infiniteRotation) {
            if (!level().isClientSide() && getOwner() != null && entityRayTraceResult.getEntity() instanceof LivingEntity living) {
                StandPower power = StandPower.get(getOwner());
                InfiniteRotationEffect infiniteRotation = new InfiniteRotationEffect(living);
                infiniteRotation.withStand(power);
                infiniteRotation.withTarget(living);
                power.userStandEffects.addEffect(infiniteRotation);
//                InfiniteRotationBarrageAbility.unleash(getOwner(), entityRayTraceResult.getEntity(), null, getDeltaMovement());
                discard();
            }
            return;
        }
        if (isGoldenRectangle && !leftHole && !level().isClientSide() && getOwner() != null
                && ActDataStandEffect.currentAct(StandPower.get(getOwner())) == 1) {
            leftHole = true;
            spawnVoid(entityRayTraceResult.getLocation(), null);
        }
        super.onHitEntity(entityRayTraceResult);
    }

    private void spawnVoid(Vec3 landedAt, Direction face) {
        VoidEntity voidEntity = new VoidEntity(getOwner(), level(), landedAt, face);
        StandPower standPower = StandPower.get(getOwner());
        if (standPower != null) {
            AddonUtil.applyStandStatsToProjectile(standPower, voidEntity);
        }
        level().addFreshEntity(voidEntity);
        level().playSound(null, voidEntity.getX(), voidEntity.getY(), voidEntity.getZ(), AddonSoundEvents.TUSK_WORMHOLE_OPEN.get(), voidEntity.getSoundSource(), 1, 1);
    }

    @Override
    protected void onHitBlock(BlockHitResult blockRayTraceResult) {
        if (infiniteRotation) {
            if (!level().isClientSide() && getOwner() != null) {
                InfiniteRotationBarrageAbility.unleash(getOwner(), null, blockRayTraceResult.getBlockPos(), getDeltaMovement());
                discard();
            }
            return;
        }
        if (isGoldenRectangle && !leftHole && !level().isClientSide() && getOwner() != null) {
            int act = ActDataStandEffect.currentAct(StandPower.get(getOwner()));
            if (act == 1) {
                leftHole = true;
                spawnVoid(blockRayTraceResult.getLocation(), blockRayTraceResult.getDirection());
                discard();
                return;
            }
            else if (act == 2 && TuskGoldenRectangleAbility.hasWormholes(getOwner())) {
                leftHole = true;
                WormholeEntity.openWormhole(getOwner(), blockRayTraceResult.getLocation().add(Vec3.atLowerCornerOf(blockRayTraceResult.getDirection().getNormal()).scale(0.02)), blockRayTraceResult.getDirection());
                discard();
                return;
            }
        }

        super.onHitBlock(blockRayTraceResult);
    }

    @Override
    protected void breakProjectile(ActionTarget.TargetType targetType, HitResult hitTarget) {
        if (hits > 0){
            hits--;
        }
        else {
            super.breakProjectile(targetType, hitTarget);
        }
    }
    @Override
    public int ticksLifespan() {
        return 200;
    }

    @Override
    protected float getBaseDamage() {
        return 0.5F;
    }

    @Override
    protected float getDamageAmount() {
        return (this.spinCharge/10F) + getBaseDamage();
    }

    @Override
    protected float getMaxHardnessBreakable() {
        return isGoldenRectangle ? 50 : (spinCharge/20F);
    }

    @Override
    public boolean standDamage() {
        return true;
    }

    private final List<Vec3> trailPoints = new ArrayList<>();

    @Override
    public List<Vec3> getTrailPoints() {
        return trailPoints;
    }
    @Override
    public float trailLength() {
        return 10;
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        super.writeSpawnData(buffer);
        buffer.writeVarInt(spinCharge);
        buffer.writeFloat(rotationDegrees);
        buffer.writeBoolean(isGoldenRectangle);
        buffer.writeBoolean(infiniteRotation);
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf additionalData) {
        super.readSpawnData(additionalData);
        this.spinCharge = additionalData.readVarInt();
        this.rotationDegrees = additionalData.readFloat();
        this.isGoldenRectangle = additionalData.readBoolean();
        this.infiniteRotation = additionalData.readBoolean();
        this.hits = Math.round((float) spinCharge / 10);
        if (isGoldenRectangle) this.hits ++;
    }
}
