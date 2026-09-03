package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk;

import com.bocrc.ripples_balls.client.particle.AddonParticleUtil;
import com.bocrc.ripples_balls.init.AddonDamageType;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.network.BombSyncPacket;
import com.github.standobyte.jojo.customobjects.explosion.CustomExplosion;
import com.github.standobyte.jojo.subsystems.entity_playerwrapper.EntityAsPlayerWrapper;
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

    private Direction jumpDirection = Direction.UP;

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
        this.remove(RemovalReason.DISCARDED);
        if (player instanceof EntityAsPlayerWrapper fakePlayer && fakePlayer.getEntity() instanceof LivingEntity livingEntity) BombUtil.plantBombOn(getOwner(), livingEntity);
        else BombUtil.plantBombOn(getOwner(), player);
        return InteractionResult.SUCCESS;
    }

    protected void explode() {
        if (this.level().isClientSide) return;

        ResourceKey<DamageType> damageTypeKey = AddonDamageType.STAND_EXPLOSION;
        DamageSource damageSource = new DamageSource(DamageUtil.type(level(), damageTypeKey), this, getOwner(), this.position());
        BNRWKExplosion explosion = new BNRWKExplosion(this.level(), getOwner(), damageSource, this.position().add(0, getBbHeight() * 0.5, 0), 4, false, Explosion.BlockInteraction.DESTROY_WITH_DECAY);
        CustomExplosion.explode(explosion);
        this.remove(RemovalReason.DISCARDED);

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

        this.setNoGravity(isInWall());
//        this.noPhysics = isInWall();

        FluidType fluidType = this.getMaxHeightFluidType();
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

        /* the countdown is the server's business. the client used to run it too, and it only takes one tick of disagreement
         * about the fluid check (the bomb bobs right at the water surface, and its client side position is half lerped from
         * the server anyway) for the client to call explode(), bail out on the isClientSide check and leave the counter stuck
         * at 0 - which kills the bomb particle for good while the server keeps happily jumping the entity around
         */
        if (level().isClientSide()) return;

        setTicksBeforeExplosion(Math.max(0, getTicksBeforeExplosion() - 1));
        if (getTicksBeforeExplosion() == 0){
            if (isInWall() || isInPowderSnow || this.getFluidTypeHeight(fluidType) > 0.1F) {
                bombJump();
            }
            else {
                explode();
            }
        }
    }

    private void bombJump(){
        setTicksBeforeExplosion(BombUtil.maxTicksBeforeExplosion);
        if (!level().isClientSide()){
            this.setNoGravity(false);
            BombUtil.bombJump(level(), this);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(TICKS_BEFORE_EXPLOSION, 0);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        setTicksBeforeExplosion(compoundTag.getInt("TicksBeforeExplosion"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        compoundTag.putInt("TicksBeforeExplosion", entityData.get(TICKS_BEFORE_EXPLOSION));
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
    }
}
