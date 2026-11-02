package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions;

import com.bocrc.ripples_balls.init.AddonMinionSources;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source.MinionSource;
import com.github.standobyte.jojo.customobjects.EntityWithStandSkin;
import com.github.standobyte.jojo.init.ModEntityAttributes;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.util.functions.NBTUtil;
import com.github.standobyte.jojo.util.functions_network.NetworkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import org.jetbrains.annotations.ApiStatus;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class ScaryMonstersMinion extends PathfinderMob implements EntityWithStandSkin, IEntityWithComplexSpawn {
    @Nullable
    public UUID ownerId;
    @Nullable
    public StandSkinPath standSkin;

    @Nullable
    public CompoundTag sourceEntity;
    @Nullable
    public BlockState sourceBlock;
    @Nullable
    public CompoundTag sourceBlockEntity;
    public ItemStack sourceItem = ItemStack.EMPTY;

    public int attackStartTick = -1000;
    @Nullable
    public ResourceLocation paintedTexture;

    @ApiStatus.Internal
    public float _pendingBounce;
    @ApiStatus.Internal
    @Nullable
    public SimpleContainer _container;

    protected ScaryMonstersMinion(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createMinionAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20)
                .add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_SPEED, 8)
                .add(Attributes.BLOCK_INTERACTION_RANGE, 4)
                .add(Attributes.ENTITY_INTERACTION_RANGE, 4)
                .add(ModEntityAttributes.STAND_EFFECTIVE_RANGE, 2)
                .add(ModEntityAttributes.STAND_MAX_RANGE, 4)
                .add(ModEntityAttributes.STAND_DURABILITY, 8)
                .add(ModEntityAttributes.STAND_PRECISION, 8)
                .add(Attributes.LUCK)
                .add(Attributes.BLOCK_BREAK_SPEED)
                .add(Attributes.SUBMERGED_MINING_SPEED)
                .add(Attributes.SNEAKING_SPEED)
                .add(Attributes.MINING_EFFICIENCY)
                .add(Attributes.SWEEPING_DAMAGE_RATIO);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(3, new FollowOwnerGoal());
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new DefendOwnerGoal());
        targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        this.removeVehicle();
        if (this.level().isClientSide) {
            cl_tickLight();
            return;
        }
        if (getOwner() == null || StandPower.get(getOwner()).getPowerType() != AddonStands.SCARY_MONSTERS.get()) {
            revert();
            return;
        }
        if (isAlive()) {
            getSource().tick(this);
        }
    }

    private static final EntityDataAccessor<Integer> DATA_FUSE = SynchedEntityData.defineId(ScaryMonstersMinion.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_BITES = SynchedEntityData.defineId(ScaryMonstersMinion.class, EntityDataSerializers.INT);

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FUSE, -1);
        builder.define(DATA_BITES, 0);
    }

    public int getFuse() {
        return entityData.get(DATA_FUSE);
    }

    public void setFuse(int fuse) {
        entityData.set(DATA_FUSE, fuse);
    }

    public int getBites() {
        return entityData.get(DATA_BITES);
    }

    public void setBites(int bites) {
        entityData.set(DATA_BITES, bites);
    }

    public MinionSource getSource() {
        if (__source == null){
            __source = AddonMinionSources.get(this);
        }
        return __source;
    }

    @Nullable
    private MinionSource __source;

    public void becomeBlock(BlockState state) {
        sourceBlock = state;
        sourceItem = ItemStack.EMPTY;
        sourceEntity = null;
    }

    public BlockState sourceBlockOr(Block block) {
        return sourceBlock != null ? sourceBlock : block.defaultBlockState();
    }

    public ItemStack sourceStack() {
        if (!sourceItem.isEmpty()) return sourceItem;
        if (sourceEntity != null && EntityType.by(sourceEntity).orElse(null) == EntityType.ITEM) {
            return ItemStack.parseOptional(registryAccess(), sourceEntity.getCompound("Item"));
        }
        return ItemStack.EMPTY;
    }

    public Item sourceAsItem() {
        return sourceBlock != null ? sourceBlock.getBlock().asItem() : sourceStack().getItem();
    }

    public void explode(float power) {
        discard();
        level().explode(this, getX(), getY(0.0625), getZ(), power, Level.ExplosionInteraction.TNT);
    }

    public boolean isInReach(Player player) {
        return isAlive() && player.distanceToSqr(this) < 8 * 8;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        return getSource().use(this, player, hand);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide() || isInvulnerableTo(source)) return super.hurt(source, amount);
        float modified = getSource().hurt(this, source, amount);
        if (modified <= 0) return false;
        return super.hurt(source, modified);
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide()) getSource().dropContents(this);
        super.die(source);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        if (getSource().fall(this, fallDistance)) return false;
        return super.causeFallDamage(fallDistance, multiplier, source);
    }

    @Nullable
    private BlockPos _lightPos;
    @Nullable
    private BlockState _lightReplaced;

    private static final Set<Item> GLOWING_ITEMS = Set.of(Items.GLOWSTONE_DUST, Items.LAVA_BUCKET, Items.BLAZE_POWDER, Items.BLAZE_ROD);

    private int sourceLightLevel() {
        if (sourceBlock != null) return sourceBlock.getLightEmission();
        Item item = sourceAsItem();
        if (item instanceof BlockItem blockItem) return blockItem.getBlock().defaultBlockState().getLightEmission();
        return GLOWING_ITEMS.contains(item) ? 15 : 0;
    }

    private void cl_tickLight() {
        if (__lightLevel < 0) __lightLevel = sourceLightLevel();
        if (__lightLevel == 0) return;

        BlockPos pos = BlockPos.containing(getEyePosition());
        BlockState eyeState = level().getBlockState(pos);
        if (!eyeState.isAir() && !eyeState.is(Blocks.LIGHT)) pos = blockPosition();
        BlockState state = level().getBlockState(pos);
        if (pos.equals(_lightPos) && state.is(Blocks.LIGHT)) return;

        cl_clearLight();
        if (!state.isAir()) return;
        _lightPos = pos;
        _lightReplaced = state;
        level().setBlock(pos, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, __lightLevel), SILENT_BLOCK_UPDATE);
    }

    private int __lightLevel = -1;

    private void cl_clearLight() {
        if (_lightPos != null && level().getBlockState(_lightPos).is(Blocks.LIGHT)) {
            level().setBlock(_lightPos, _lightReplaced, SILENT_BLOCK_UPDATE);
        }
        _lightPos = null;
    }

    @Override
    public void onClientRemoval() {
        super.onClientRemoval();
        cl_clearLight();
    }

    @Nullable
    public LivingEntity getOwner() {
        if (ownerId == null) return null;
        if (level() instanceof ServerLevel serverLevel) {
            return serverLevel.getEntity(ownerId) instanceof LivingEntity owner ? owner : null;
        }
        return level().getPlayerByUUID(ownerId);
    }

    public void setOwner(LivingEntity owner) {
        ownerId = owner.getUUID();
        setStandSkinIdFrom(StandPower.get(owner));
    }

    public void scaleToSource(float width, float height) {
        EntityDimensions base = getType().getDimensions();
        float widthScale = width / base.width();
        float scale = (float) Math.cbrt(widthScale * widthScale * height / base.height());
        getAttribute(Attributes.SCALE).setBaseValue(Mth.clamp(scale, 0.25F, 4F));
    }

    public void copyAttributesFrom(LivingEntity source) {
        for (Holder<Attribute> attribute : List.of(Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE, Attributes.ATTACK_KNOCKBACK,
                Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS, Attributes.KNOCKBACK_RESISTANCE)) {
            AttributeInstance sourceAttribute = source.getAttribute(attribute);
            if (sourceAttribute != null) {
                getAttribute(attribute).setBaseValue(sourceAttribute.getValue());
            }
        }
        setHealth(source.getHealth());
    }

    public boolean isOwnedBy(Entity entity) {
        return ownerId != null && ownerId.equals(entity.getUUID());
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (ownerId != null && (isOwnedBy(entity) || entity instanceof ScaryMonstersMinion minion && ownerId.equals(minion.ownerId)))
            return true;
        return super.isAlliedTo(entity);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        level().broadcastEntityEvent(this, (byte) 4);
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) getSource().hitTarget(this, living);
        return hit;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 4) {
            attackStartTick = tickCount;
        } else {
            super.handleEntityEvent(id);
        }
    }

    public void revert() {
        spawnSource();
        discard();
    }

    protected void spawnSource() {
        ServerLevel level = (ServerLevel) level();
        getSource().saveContents(this);
        if (sourceEntity != null) {
            Entity entity = EntityType.loadEntityRecursive(sourceEntity, level, e -> {
                e.moveTo(getX(), getY(), getZ(), getYRot(), e.getXRot());
                return e;
            });
            if (entity != null) {
                level.addFreshEntityWithPassengers(entity);
            }
        } else if (sourceBlock != null) {
            placeSourceBlock(level);
        } else if (!sourceItem.isEmpty()) {
            level.addFreshEntity(new ItemEntity(level, getX(), getY(), getZ(), sourceItem.copy()));
        }
        if (_container != null) _container.clearContent();
        sourceEntity = null;
        sourceBlock = null;
        sourceItem = ItemStack.EMPTY;
    }

    private void placeSourceBlock(ServerLevel level) {
        BlockPos pos = blockPosition();
        for (int i = 0; i < 4 && !level.getBlockState(pos).canBeReplaced(); i++) {
            pos = pos.above();
        }
        BlockPos otherHalf = otherHalfPos(sourceBlock, pos);
        if (!level.getBlockState(pos).canBeReplaced() || otherHalf != null && !level.getBlockState(otherHalf).canBeReplaced()) {
            dropSourceBlock(level);
            return;
        }

        if (otherHalf != null) {
            BlockState otherState = sourceBlock.hasProperty(BlockStateProperties.BED_PART) ? sourceBlock.cycle(BlockStateProperties.BED_PART) : sourceBlock.cycle(BlockStateProperties.DOUBLE_BLOCK_HALF);
            level.setBlock(otherHalf, otherState, SILENT_BLOCK_UPDATE);
        }
        BlockState state = Block.updateFromNeighbourShapes(sourceBlock, level, pos);
        if (state.isAir()) {
            if (otherHalf != null)
                level.setBlock(otherHalf, level.getFluidState(otherHalf).createLegacyBlock(), SILENT_BLOCK_UPDATE);
            dropSourceBlock(level);
            return;
        }
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
        }
        level.setBlock(pos, state, Block.UPDATE_ALL);
        if (sourceBlockEntity != null) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity != null) {
                blockEntity.loadWithComponents(sourceBlockEntity, level.registryAccess());
                blockEntity.setChanged();
            }
        }
    }

    private void dropSourceBlock(ServerLevel level) {
        Block.popResource(level, blockPosition(), new ItemStack(sourceBlock.getBlock()));
        getSource().dropContents(this);
    }

    public static final int SILENT_BLOCK_UPDATE = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    @Nullable
    public static BlockPos otherHalfPos(BlockState state, BlockPos pos) {
        if (state.hasProperty(BlockStateProperties.BED_PART))
            return pos.relative(BedBlock.getConnectedDirection(state));
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            return state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
        }
        return null;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        getSource().saveContents(this);
        if (ownerId != null) nbt.putUUID("Owner", ownerId);
        NBTUtil.put(nbt, "StandSkin", standSkin, StandSkinPath.CODEC);
        if (sourceEntity != null) nbt.put("SourceEntity", sourceEntity);
        if (sourceBlock != null) nbt.put("SourceBlock", NbtUtils.writeBlockState(sourceBlock));
        if (sourceBlockEntity != null) nbt.put("SourceBlockEntity", sourceBlockEntity);
        if (!sourceItem.isEmpty()) nbt.put("SourceItem", sourceItem.save(registryAccess()));
        nbt.putInt("Fuse", getFuse());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        ownerId = nbt.hasUUID("Owner") ? nbt.getUUID("Owner") : null;
        standSkin = NBTUtil.getOptional(nbt, "StandSkin", StandSkinPath.CODEC).orElse(null);
        sourceEntity = nbt.contains("SourceEntity") ? nbt.getCompound("SourceEntity") : null;
        sourceBlock = nbt.contains("SourceBlock") ? NbtUtils.readBlockState(level().holderLookup(Registries.BLOCK), nbt.getCompound("SourceBlock")) : null;
        sourceBlockEntity = nbt.contains("SourceBlockEntity") ? nbt.getCompound("SourceBlockEntity") : null;
        sourceItem = ItemStack.parseOptional(registryAccess(), nbt.getCompound("SourceItem"));
        setFuse(nbt.contains("Fuse") ? nbt.getInt("Fuse") : -1);
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        NetworkUtil.writeOptionally(ownerId, buffer, UUIDUtil.STREAM_CODEC);
        NetworkUtil.writeOptionally(standSkin, buffer, StandSkinPath.STREAM_CODEC);
        buffer.writeNbt(sourceEntity);
        buffer.writeVarInt(sourceBlock != null ? Block.getId(sourceBlock) : -1);
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, sourceItem);
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf buffer) {
        ownerId = NetworkUtil.readOptional(buffer, UUIDUtil.STREAM_CODEC).orElse(null);
        standSkin = NetworkUtil.readOptional(buffer, StandSkinPath.STREAM_CODEC).orElse(null);
        sourceEntity = buffer.readNbt();
        int blockId = buffer.readVarInt();
        sourceBlock = blockId >= 0 ? Block.stateById(blockId) : null;
        sourceItem = ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
    }

    @Override
    public StandSkinPath getStandSkinId() {
        return standSkin;
    }

    @Override
    public void setStandSkinId(StandSkinPath skin) {
        this.standSkin = skin;
    }

    protected class FollowOwnerGoal extends Goal {
        private LivingEntity owner;
        private int recalcPathIn;

		protected FollowOwnerGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            owner = getOwner();
            return owner != null && !owner.isSpectator() && distanceToSqr(owner) > 6 * 6;
        }

        @Override
        public boolean canContinueToUse() {
            return owner.isAlive() && !getNavigation().isDone() && distanceToSqr(owner) > 3 * 3;
        }

        @Override
        public void start() {
            recalcPathIn = 0;
        }

        @Override
        public void stop() {
            owner = null;
            getNavigation().stop();
        }

        @Override
        public void tick() {
            getLookControl().setLookAt(owner, 10, getMaxHeadXRot());
            if (--recalcPathIn > 0) return;
            recalcPathIn = adjustedTickDelay(10);
            if (distanceToSqr(owner) > 24 * 24) {
                moveTo(owner.getX(), owner.getY(), owner.getZ(), getYRot(), getXRot());
                getNavigation().stop();
            } else {
                getNavigation().moveTo(owner, 1);
            }
        }
    }

	protected class DefendOwnerGoal extends TargetGoal {
        private LivingEntity attacker;
        private int ownerHurtByTimestamp;
        private int ownerHurtTimestamp;

		protected DefendOwnerGoal() {
            super(ScaryMonstersMinion.this, false);
            setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            LivingEntity owner = getOwner();
            if (owner == null) return false;
            if (owner.getLastHurtByMobTimestamp() != ownerHurtByTimestamp && canAttack(owner.getLastHurtByMob(), TargetingConditions.DEFAULT)) {
                attacker = owner.getLastHurtByMob();
                return true;
            }
            if (owner.getLastHurtMobTimestamp() != ownerHurtTimestamp && canAttack(owner.getLastHurtMob(), TargetingConditions.DEFAULT)) {
                attacker = owner.getLastHurtMob();
                return true;
            }
            return false;
        }

        @Override
        public void start() {
            mob.setTarget(attacker);
            LivingEntity owner = getOwner();
            if (owner != null) {
                ownerHurtByTimestamp = owner.getLastHurtByMobTimestamp();
                ownerHurtTimestamp = owner.getLastHurtMobTimestamp();
            }
            super.start();
        }
    }
}
