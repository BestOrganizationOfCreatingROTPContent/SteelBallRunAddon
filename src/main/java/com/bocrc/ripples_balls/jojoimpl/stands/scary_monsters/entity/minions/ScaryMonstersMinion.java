package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions;

import com.bocrc.ripples_balls.init.AddonMinionSources;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.item.KamikazeBeltItem;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source.MinionSource;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source.MountSource;
import com.github.standobyte.jojo.customobjects.EntityWithStandSkin;
import com.github.standobyte.jojo.init.ModEntityAttributes;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.util.functions.NBTUtil;
import com.github.standobyte.jojo.util.functions_network.NetworkUtil;
import com.bocrc.ripples_balls.mixin.LivingEntitySoundsInvoker;
import com.bocrc.ripples_balls.mixin.MobAmbientSoundInvoker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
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
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.RotationSegment;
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
    public String attackAnim = "bite";
    @Nullable
    public ResourceLocation paintedTexture;
    public float mouthOpen;
    public float mouthOpenO;

    public int busyTicks;
    @Nullable
    public Entity busyLookAt;
    public int quietTicks;
    public int sonicBoomCooldown;
    @Nullable
    public LivingEntity heardTarget;
    public int admireTicks;
    public int curiousCooldown;
    @Nullable
    private Entity entityForSounds;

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
        goalSelector.addGoal(1, new BusyGoal());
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
            mouthOpenO = mouthOpen;
            mouthOpen = Mth.approach(mouthOpen, getOpenCount() > 0 ? 1 : 0, 0.2F);
            return;
        }
        if (busyTicks > 0) {
            busyTicks--;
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
    private static final EntityDataAccessor<Integer> DATA_OPEN = SynchedEntityData.defineId(ScaryMonstersMinion.class, EntityDataSerializers.INT);

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FUSE, -1);
        builder.define(DATA_BITES, 0);
        builder.define(DATA_OPEN, 0);
    }

    public int getOpenCount() {
        return entityData.get(DATA_OPEN);
    }

    public void setOpenCount(int openCount) {
        entityData.set(DATA_OPEN, openCount);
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
        InteractionResult belt = putOnKamikazeBelt(player, hand);
        if (belt != InteractionResult.PASS) return belt;
        if (isOwnedBy(player) && player.isSecondaryUseActive() && player.getItemInHand(hand).isEmpty()
                && !getItemBySlot(EquipmentSlot.CHEST).isEmpty() && !(getSource() instanceof MountSource)) {
            if (!level().isClientSide()) {
                player.setItemInHand(hand, getItemBySlot(EquipmentSlot.CHEST));
                setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            }
            return InteractionResult.sidedSuccess(level().isClientSide());
        }
        InteractionResult result = getSource().use(this, player, hand);
        if (result.consumesAction() && !level().isClientSide()) {
            busyTicks = 60;
            busyLookAt = player;
        }
        return result;
    }

    protected InteractionResult putOnKamikazeBelt(Player player, InteractionHand hand) {
        ItemStack item = player.getItemInHand(hand);
        if (!(item.getItem() instanceof KamikazeBeltItem) || !isOwnedBy(player) || !getItemBySlot(EquipmentSlot.CHEST).isEmpty()) return InteractionResult.PASS;
        if (!level().isClientSide()) {
            setItemSlot(EquipmentSlot.CHEST, item.copyWithCount(1));
            setDropChance(EquipmentSlot.CHEST, 2.0F);
            item.consume(1, player);
            playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1, 1);
        }
        return InteractionResult.sidedSuccess(level().isClientSide());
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
        if (!level().isClientSide()) playSound(SoundEvents.SNIFFER_DEATH, 0.5F, getVoicePitch());
        super.die(source);
    }

    @Nullable
    private Entity getEntityForSounds() {
        if (entityForSounds == null && sourceEntity != null) {
            entityForSounds = EntityType.create(sourceEntity, level()).orElse(null);
        }
        return entityForSounds;
    }

    @Nullable
    private SoundType getSourceSoundType() {
        if (sourceBlock != null) return sourceBlock.getSoundType();
        if (sourceAsItem() instanceof BlockItem blockItem) return blockItem.getBlock().defaultBlockState().getSoundType();
        return null;
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (getEntityForSounds() instanceof Mob mob) {
            return ((MobAmbientSoundInvoker) mob).ripples_balls$getAmbientSound();
        }
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        if (getEntityForSounds() instanceof LivingEntity living) {
            return ((LivingEntitySoundsInvoker) living).ripples_balls$getHurtSound(damageSource);
        } else if (getSourceSoundType() != null) {
            return getSourceSoundType().getHitSound();
        }
        return super.getHurtSound(damageSource);
    }

    @Override
    protected SoundEvent getDeathSound() {
        if (getEntityForSounds() instanceof LivingEntity living) {
            return ((LivingEntitySoundsInvoker) living).ripples_balls$getDeathSound();
        } else if (getSourceSoundType() != null) {
            return getSourceSoundType().getBreakSound();
        }
        return super.getDeathSound();
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.65F / Mth.sqrt(getScale());
    }

    @Override
    public void playAmbientSound() {
        super.playAmbientSound();
        playSound(SoundEvents.SNIFFER_IDLE, 0.4F, getVoicePitch());
    }

    @Override
    protected void playHurtSound(DamageSource source) {
        super.playHurtSound(source);
        playSound(SoundEvents.SNIFFER_HURT, 0.4F, getVoicePitch());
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
        int attack = random.nextInt(3);
        if (attack == 1 && getBites() >= 6) attack = 0;
        if (attack == 2 && (this instanceof ScaryMonstersFlyableMinion || getBites() >= 4)) attack = 0;

        if (attack == 1) {
            level().broadcastEntityEvent(this, (byte) 100);
            boolean hit = super.doHurtTarget(target);
            if (hit && target instanceof LivingEntity living) {
                getSource().hitTarget(this, living);
                if (this instanceof ScaryMonstersFlyableMinion) {
                    living.knockback(1.2F, getX() - living.getX(), getZ() - living.getZ());
                } else if (getBites() < 5) {
                    living.invulnerableTime = 0;
                    living.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5F);
                }
            }
            return hit;
        } else if (attack == 2) {
            level().broadcastEntityEvent(this, (byte) 101);
            boolean hit = false;
            for (LivingEntity living : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(1.5 * getScale()), e -> e != this && e.isAlive() && !isAlliedTo(e))) {
                if (living.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.7F)) {
                    living.knockback(1.2F * (1 - getBites() * 0.25F), getX() - living.getX(), getZ() - living.getZ());
                    getSource().hitTarget(this, living);
                    hit = true;
                }
            }
            if (hit) setLastHurtMob(target);
            return hit;
        } else {
            level().broadcastEntityEvent(this, (byte) 4);
            boolean hit = super.doHurtTarget(target);
            if (hit && target instanceof LivingEntity living) getSource().hitTarget(this, living);
            return hit;
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 4) {
            attackStartTick = tickCount;
            attackAnim = this instanceof ScaryMonstersFlyableMinion ? "attack" : "bite";
        } else if (id == 100) {
            attackStartTick = tickCount;
            attackAnim = this instanceof ScaryMonstersFlyableMinion ? "wing_slash" : "claw";
        } else if (id == 101) {
            attackStartTick = tickCount;
            attackAnim = "tail_whip";
        } else {
            super.handleEntityEvent(id);
        }
    }

    public void revert() {
        if (!getMainHandItem().isEmpty()) {
            spawnAtLocation(getMainHandItem());
            setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
        if (!getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
            spawnAtLocation(getItemBySlot(EquipmentSlot.CHEST));
            setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        }
        spawnSource();
        discard();
    }

    protected void spawnSource() {
        ServerLevel level = (ServerLevel) level();
        getSource().saveContents(this);
        if (sourceEntity != null && (sourceEntity.getString("id").equals("minecraft:item_frame") || sourceEntity.getString("id").equals("minecraft:glow_item_frame"))) {
            placeItemFrame(level);
        } else if (sourceEntity != null) {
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

    private void placeItemFrame(ServerLevel level) {
        BlockPos pos = blockPosition();
        ItemFrame frame = null;
        for (Direction direction : Direction.values()) {
            CompoundTag nbt = sourceEntity.copy();
            ListTag position = new ListTag();
            position.add(DoubleTag.valueOf(getX()));
            position.add(DoubleTag.valueOf(getY()));
            position.add(DoubleTag.valueOf(getZ()));
            nbt.put("Pos", position);
            nbt.putInt("TileX", pos.getX());
            nbt.putInt("TileY", pos.getY());
            nbt.putInt("TileZ", pos.getZ());
            nbt.putByte("Facing", (byte) direction.get3DDataValue());
            frame = (ItemFrame) EntityType.create(nbt, level).orElse(null);
            if (frame != null && frame.survives()) {
                level.addFreshEntity(frame);
                return;
            }
        }
        if (frame != null) {
            frame.dropItem(null);
        }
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
        if (state.isAir() && sourceBlock.getBlock().asItem() instanceof StandingAndWallBlockItem standingItem && standingItem.getBlock() != sourceBlock.getBlock()) {
            BlockState standing = standingItem.getBlock().defaultBlockState();
            if (standing.hasProperty(BlockStateProperties.ROTATION_16)) {
                standing = standing.setValue(BlockStateProperties.ROTATION_16, RotationSegment.convertToSegment(getYRot() + 180));
            }
            state = Block.updateFromNeighbourShapes(standing, level, pos);
        }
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
        _container = null;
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

    protected class BusyGoal extends Goal {
        protected BusyGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return (busyTicks > 0 || getOpenCount() > 0) && getTarget() == null;
        }

        @Override
        public void tick() {
            getNavigation().stop();
            if (busyLookAt != null && busyLookAt.isAlive()) {
                getLookControl().setLookAt(busyLookAt, 30, 30);
            }
        }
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
