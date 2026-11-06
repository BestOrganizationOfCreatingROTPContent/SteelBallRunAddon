package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.ScaryMonstersCarryAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source.MountSource;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

public class ScaryMonstersWalkableMinion extends ScaryMonstersMinion implements PlayerRideableJumping, HasCustomInventoryScreen {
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

    private static final EntityDataAccessor<Boolean> DATA_SADDLED = SynchedEntityData.defineId(ScaryMonstersWalkableMinion.class, EntityDataSerializers.BOOLEAN);

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SADDLED, false);
    }

    public boolean isSaddled() {
        return entityData.get(DATA_SADDLED);
    }

    public void setSaddled(boolean saddled) {
        entityData.set(DATA_SADDLED, saddled);
    }

    public void makeRideable(LivingEntity source) {
        rideable = true;
        setSaddled(((Saddleable) source).isSaddled());
        for (Holder<Attribute> attribute : List.of(Attributes.MOVEMENT_SPEED, Attributes.JUMP_STRENGTH, Attributes.STEP_HEIGHT, Attributes.SAFE_FALL_DISTANCE)) {
            getAttribute(attribute).setBaseValue(source.getAttributeValue(attribute));
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult belt = putOnKamikazeBelt(player, hand);
        if (belt != InteractionResult.PASS) return belt;
        if (rideable && !isSaddled() && player.getItemInHand(hand).is(Items.SADDLE)) {
            if (!level().isClientSide()) {
                setSaddled(true);
                playSound(SoundEvents.HORSE_SADDLE, 0.5F, 1.0F);
                if (sourceEntity != null && EntityType.create(sourceEntity, level()).orElse(null) instanceof Saddleable saddleable) {
                    saddleable.equipSaddle(player.getItemInHand(hand).copyWithCount(1), null);
                    ((Entity) saddleable).save(sourceEntity);
                }
                player.getItemInHand(hand).consume(1, player);
            }
            return InteractionResult.sidedSuccess(level().isClientSide());
        }
        if (!rideable || !isSaddled() || !isOwnedBy(player) || player.isSecondaryUseActive() || isVehicle())
            return super.mobInteract(player, hand);
        if (!level().isClientSide()) {
            player.setYRot(getYRot());
            player.setXRot(getXRot());
            player.startRiding(this);
        }
        return InteractionResult.sidedSuccess(level().isClientSide());
    }

    @Override
    public void openCustomInventoryScreen(Player player) {
        if (rideable && isOwnedBy(player) && getSource() instanceof MountSource mount) {
            mount.openMenu(this, player);
        }
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return rideable && isSaddled() && getFirstPassenger() instanceof Player player ? player : super.getControllingPassenger();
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
        nbt.putBoolean("Saddled", isSaddled());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        rideable = nbt.getBoolean("Rideable");
        setSaddled(nbt.contains("Saddled") ? nbt.getBoolean("Saddled") : rideable);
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
