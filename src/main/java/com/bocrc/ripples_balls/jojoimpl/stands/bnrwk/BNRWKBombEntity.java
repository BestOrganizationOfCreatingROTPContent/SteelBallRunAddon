package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk;

import com.bocrc.ripples_balls.client.particle.AddonParticleUtil;
import com.bocrc.ripples_balls.init.AddonDamageType;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.client.BNRWKParticleAim;
import com.bocrc.ripples_balls.network.toClient.BombSyncPacket;
import com.github.standobyte.jojo.client.sound.ClientsideSoundsHelper;
import com.github.standobyte.jojo.client.sound.sounds.EntityStoppableSoundInstance;
import com.github.standobyte.jojo.config.RotpConfig;
import com.github.standobyte.jojo.core.JojoMod;
import com.github.standobyte.jojo.customobjects.explosion.CustomExplosion;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.util.functions.DamageUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.UUID;

public class BNRWKBombEntity extends Entity implements IEntityWithComplexSpawn {

    public BNRWKBombEntity(EntityType<?> entityType, Level level) {
    super(entityType, level);
}

    public BNRWKBombEntity(Level level, int ticksBeforeExplosion, LivingEntity owner){
        super(AddonEntityTypes.BNRWK_BOMB.get(), level);
        this.setOwner(owner);
        setTicksBeforeExplosion(ticksBeforeExplosion);
    }

    @Nullable
    private UUID ownerUUID;
    @Nullable
    private LivingEntity cachedOwner;
    protected static final EntityDataAccessor<Integer> TICKS_BEFORE_EXPLOSION = SynchedEntityData.defineId(BNRWKBombEntity.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Boolean> FLOATING = SynchedEntityData.defineId(BNRWKBombEntity.class, EntityDataSerializers.BOOLEAN);

    public Entity plantedOn;
    public Vec3 plantedPos;

    private Direction jumpDirection = Direction.UP;

    private int _followTicks;

    public void setFloating() {
        entityData.set(FLOATING, true);
    }

    public boolean isFloating() {
        return entityData.get(FLOATING);
    }

    public void followParticle(Vec3 pos, Vec3 speed) {
        setPos(pos);
        setDeltaMovement(speed);
        _followTicks = 2;
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        if (_followTicks > 0) return;
        super.lerpTo(x, y, z, yRot, xRot, steps);
    }

    public void setJumpDirection(Direction direction){
        this.jumpDirection = direction;
    }

    public Direction getJumpDirection(){
        return jumpDirection;
    }

    public void setOwner(@Nullable LivingEntity owner) {
        if (owner != null) {
            this.ownerUUID = owner.getUUID();
            this.cachedOwner = owner;
        }
    }

    public void setTicksBeforeExplosion(int ticks){
        if (this.level() instanceof ServerLevel serverLevel) PacketDistributor.sendToPlayersTrackingChunk(serverLevel, this.chunkPosition(), new BombSyncPacket(this.getId(), ticks));
        entityData.set(TICKS_BEFORE_EXPLOSION, ticks);
    }

    public int getTicksBeforeExplosion(){
        return entityData.get(TICKS_BEFORE_EXPLOSION);
    }

    @Nullable
    public LivingEntity getOwner() {
        if (this.cachedOwner != null && !this.cachedOwner.isRemoved()) {
            return this.cachedOwner;
        } else {
            if (this.ownerUUID != null) {
                Level var2 = this.level();
                if (var2 instanceof ServerLevel) {
                    ServerLevel serverlevel = (ServerLevel)var2;
                    this.cachedOwner = (LivingEntity) serverlevel.getEntity(this.ownerUUID);
                    return this.cachedOwner;
                }
            }
            return null;
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!level().isClientSide()) this.remove(RemovalReason.DISCARDED);
        return InteractionResult.SUCCESS;
    }

    protected void explode() {
        if (this.level().isClientSide) return;

        Vec3 center = plantedPos != null ? plantedPos : this.position().add(0, getBbHeight() * 0.5, 0);
        ResourceKey<DamageType> damageTypeKey = AddonDamageType.STAND_EXPLOSION;
        DamageSource damageSource = new DamageSource(DamageUtil.type(level(), damageTypeKey), this, getOwner(), center);
        LivingEntity owner = getOwner();
        boolean shouldExplosionBreakBlocks = owner != null && !(owner instanceof Player player && JojoMod.config.getPlayerBroadcast(player) == null) && RotpConfig.canStandBreakBlocks(owner);
        BNRWKExplosion explosion = new BNRWKExplosion(this.level(), getOwner(), damageSource, center, 4, false, shouldExplosionBreakBlocks ? Explosion.BlockInteraction.DESTROY_WITH_DECAY : Explosion.BlockInteraction.KEEP);
        CustomExplosion.explode(explosion);
        this.remove(RemovalReason.DISCARDED);
        if (getOwner() != null) {
            var standPower = StandPower.get(getOwner());
            if (standPower != null) {
                standPower.consumeStamina(20f);
            }
        }

    }

    protected double getDefaultGravity() {
        return 0.04;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    private void setUnderwaterMovement() {
        Vec3 vec3 = this.getDeltaMovement();
        this.setDeltaMovement(vec3.x * 0.99F, vec3.y + (double)(vec3.y < 0.06F ? 5.0E-4F : 0.0F), vec3.z * 0.99F);
    }

    private void setUnderLavaMovement() {
        Vec3 vec3 = this.getDeltaMovement();
        this.setDeltaMovement(vec3.x * 0.95F, vec3.y + (double)(vec3.y < 0.06F ? 5.0E-4F : 0.0F), vec3.z * 0.95F);
    }

    @Override
    public void tick() {
        super.tick();

        this.setNoGravity(entityData.get(FLOATING) || isInWall());
//        this.noPhysics = isInWall();

        FluidType fluidType = this.getMaxHeightFluidType();
        if (_followTicks > 0) {
            _followTicks--;
        }
        else {
            if (!fluidType.isAir() && !fluidType.isVanilla() && this.getFluidTypeHeight(fluidType) > 0.1F) this.setUnderwaterMovement();
            else if (this.isInWater() && this.getFluidHeight(FluidTags.WATER) > 0.1F) this.setUnderwaterMovement();
            else if (this.isInLava() && this.getFluidHeight(FluidTags.LAVA) > 0.1F) this.setUnderLavaMovement();
            else this.applyGravity();

            float f = 0.98F;
            if (this.onGround()) {
                BlockPos groundPos = getBlockPosBelowThatAffectsMyMovement();
                f = this.level().getBlockState(groundPos).getFriction(level(), groundPos, this) * 0.98F;
            }

            this.setDeltaMovement(this.getDeltaMovement().multiply((double)f, 0.98, (double)f));

            this.move(MoverType.SELF, this.getDeltaMovement());
        }

        if (level().isClientSide()) return;

        if (plantedOn != null && plantedOn.isAlive() && plantedOn.level() == level()) plantedPos = plantedOn.position().add(0, plantedOn.getBbHeight() * 0.5, 0);

        setTicksBeforeExplosion(Math.max(0, getTicksBeforeExplosion() - 1));
        if (getTicksBeforeExplosion() == 0) {
            if (isInWall() || isInPowderSnow || this.getFluidTypeHeight(fluidType) > 0.1F) {
                bombJump();
            }
            else {
                explode();
            }
        }
    }

    private void bombJump() {
        setTicksBeforeExplosion(BombUtil.maxTicksBeforeExplosion);
        if (!level().isClientSide()){
            this.setNoGravity(false);
            BombUtil.bombJump(level(), this);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(TICKS_BEFORE_EXPLOSION, 0);
        builder.define(FLOATING, false);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        setTicksBeforeExplosion(compoundTag.getInt("TicksBeforeExplosion"));
        if (compoundTag.hasUUID("Owner")) ownerUUID = compoundTag.getUUID("Owner");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        compoundTag.putInt("TicksBeforeExplosion", entityData.get(TICKS_BEFORE_EXPLOSION));
        if (ownerUUID != null) compoundTag.putUUID("Owner", ownerUUID);
    }


    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity trackedEntity) {
        return new ClientboundAddEntityPacket(this, trackedEntity, entityData.get(TICKS_BEFORE_EXPLOSION));
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        entityData.set(TICKS_BEFORE_EXPLOSION, packet.getData());
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(tickCount);
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf additionalData) {
        tickCount = additionalData.readVarInt();
        AddonParticleUtil.createBNRWKBombParticle(this);
        BNRWKParticleAim.cl_onBombSpawned(this);
        ClientsideSoundsHelper.playNonVanillaClassSound(new EntityStoppableSoundInstance(AddonSoundEvents.BNRWK_BOMB_TICKING.get(), SoundSource.PLAYERS, 0.6F, 1, true, this, random.nextLong(), this::isRemoved));
    }
}
