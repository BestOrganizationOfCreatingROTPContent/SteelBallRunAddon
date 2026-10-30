package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.ScaryMonstersCarryAbility;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

public class ScaryMonstersWalkableMinion extends ScaryMonstersMinion implements PlayerRideableJumping {
    public boolean rideable;
    private float jumpPendingScale;
    private boolean isJumping;

    public ScaryMonstersWalkableMinion(EntityType<? extends ScaryMonstersWalkableMinion> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
    }

    public void makeRideable(LivingEntity source) {
        rideable = true;
        for (Holder<Attribute> attribute : List.of(Attributes.MOVEMENT_SPEED, Attributes.JUMP_STRENGTH, Attributes.STEP_HEIGHT, Attributes.SAFE_FALL_DISTANCE)) {
            getAttribute(attribute).setBaseValue(source.getAttributeValue(attribute));
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!rideable || !isOwnedBy(player) || player.isSecondaryUseActive() || isVehicle())
            return super.mobInteract(player, hand);
        if (!level().isClientSide()) {
            player.setYRot(getYRot());
            player.setXRot(getXRot());
            player.startRiding(this);
        }
        return InteractionResult.sidedSuccess(level().isClientSide());
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return rideable && getFirstPassenger() instanceof Player player ? player : super.getControllingPassenger();
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float scale) {
        return ScaryMonstersCarryAbility.RIDER_SEAT.scale(scale / 3).yRot(-yBodyRot * Mth.DEG_TO_RAD);
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || getControllingPassenger() instanceof Player;
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        setRot(player.getYRot(), player.getXRot() * 0.5F);
        yRotO = yBodyRot = yHeadRot = getYRot();
        if (isControlledByLocalInstance() && onGround()) {
            isJumping = false;
            if (jumpPendingScale > 0) {
                Vec3 movement = getDeltaMovement();
                setDeltaMovement(movement.x, getJumpPower(jumpPendingScale), movement.z);
                isJumping = true;
                hasImpulse = true;
                if (travelVector.z > 0) {
                    float sin = Mth.sin(getYRot() * Mth.DEG_TO_RAD);
                    float cos = Mth.cos(getYRot() * Mth.DEG_TO_RAD);
                    setDeltaMovement(getDeltaMovement().add(-0.4F * sin * jumpPendingScale, 0, 0.4F * cos * jumpPendingScale));
                }
            }
            jumpPendingScale = 0;
        }
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        float forward = player.zza;
        return new Vec3(player.xxa * 0.5F, 0, forward <= 0 ? forward * 0.25F : forward);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return (float) getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    @Override
    public void onPlayerJump(int jumpPower) {
        jumpPendingScale = jumpPower >= 90 ? 1 : 0.4F + 0.4F * Math.max(jumpPower, 0) / 90F;
    }

    @Override
    public boolean canJump() {
        return rideable;
    }

    @Override
    public void handleStartJump(int jumpPower) {
    }

    @Override
    public void handleStopJump() {
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putBoolean("Rideable", rideable);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        rideable = nbt.getBoolean("Rideable");
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        super.writeSpawnData(buffer);
        buffer.writeBoolean(rideable);
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf buffer) {
        super.readSpawnData(buffer);
        rideable = buffer.readBoolean();
    }
}
