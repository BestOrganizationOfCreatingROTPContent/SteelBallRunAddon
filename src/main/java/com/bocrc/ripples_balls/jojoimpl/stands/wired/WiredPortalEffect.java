package com.bocrc.ripples_balls.jojoimpl.stands.wired;

import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredPotHookEntity;
import com.bocrc.ripples_balls.network.toClient.WiredViewPacket;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.init.ModEntityAttributes;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.subsystems.target.HitResultUtil;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.util.functions.JojoModUtil;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;

public class WiredPortalEffect extends StandEffectInstance {
    public static final int TERRAIN_RADIUS = 36;
    public static final int TERRAIN_DEPTH = 6;
    private int lastTerrainX = Integer.MIN_VALUE;
    private int lastTerrainZ = Integer.MIN_VALUE;

    public WiredPotHookEntity leftHook;
    public WiredPotHookEntity rightHook;
    public final IntSet syncedEntityIds = new IntOpenHashSet();

    public BlockPos pos = BlockPos.ZERO;
    public ItemStack bait = ItemStack.EMPTY;
    public Entity exitEntity;
    public BlockPos exitBlock;
    public Vec3 exitPos = Vec3.ZERO;
    public Vec3 hookExitPos = Vec3.ZERO;
    public int exitIndex;

    public WiredPortalEffect(EntityCustomEffectType<?> effectType) {
        super(effectType);
        this.removeOnStandChanged = true;
        this.removeOnUserDeath = true;
        this.removeOnUserLogout = true;
    }

    public WiredPortalEffect(EntityCustomEffectType<?> effectType, BlockPos pos, ItemStack bait) {
        this(effectType);
        this.pos = pos;
        this.bait = bait;
    }

    private static Vec3 entityExitPos(Entity entity) {
        if (entity instanceof LivingEntity living) {
            return living.position().add(0, living.getBbHeight() + 0.6, 0);
        }
        if (entity instanceof ItemFrame frame) {
            return frame.position().add(Vec3.atLowerCornerOf(frame.getDirection().getNormal()).scale(0.3));
        }
        return entity.position().add(0, 0.2, 0);
    }

    public static void splash(ServerLevel level, Vec3 pos, SoundSource source, float pitch) {
        level.sendParticles(ParticleTypes.SPLASH, pos.x, pos.y, pos.z, 8, 0.15, 0.1, 0.15, 0.0);
        level.playSound(null, BlockPos.containing(pos), SoundEvents.FISHING_BOBBER_SPLASH, source, 0.7F, pitch);
    }

    @Override
    protected void start() {
        if (level == null || level.isClientSide()) return;
        if (pos == null || pos.equals(BlockPos.ZERO) || bait.isEmpty()) {
            remove();
            return;
        }
        if (exitEntity == null && exitBlock == null && !findAndPickExit(false)) {
            remove();
        }
    }

    @Override
    protected void tick() {
        if (level.isClientSide()) return;

        LivingEntity user = getStandUser();
        if (userPower == null || user == null || !user.isAlive() || user.isRemoved() || user.level() != level
                || !WiredUtil.isWiredSummoned(user) || user.distanceToSqr(Vec3.atCenterOf(pos)) > 16 * 16 || !level.getBlockState(pos).is(Blocks.WATER_CAULDRON)) {
            remove();
            return;
        }

        if (tickCount % 20 == 0 || (exitBlock == null && (exitEntity == null || !exitEntity.isAlive()))) {
            if (!findAndPickExit(false)) {
                JojoModUtil.sendOverlayMsg(user, Component.translatable("ripples_balls.message.bait_lost"));
                remove();
                return;
            }
        } else if (exitEntity != null) {
            exitPos = entityExitPos(exitEntity);
            hookExitPos = WiredUtil.getBaitAttachPos(exitEntity, 1);
        }

        if (leftHook != null && leftHook.isRemoved()) leftHook = null;
        if (rightHook != null && rightHook.isRemoved()) rightHook = null;

        ServerLevel serverLevel = (ServerLevel) level;
        Vec3 waterCenter = WiredUtil.getCauldronWaterCenter(level, pos);
        if (exitPos.distanceToSqr(waterCenter) >= 2.25) {
            AABB potBox = new AABB(pos.getX() + 0.125, pos.getY() + 0.2, pos.getZ() + 0.125, pos.getX() + 0.875, waterCenter.y + 0.4, pos.getZ() + 0.875);

            for (ItemEntity itemEntity : level.getEntitiesOfClass(ItemEntity.class, potBox, Entity::isAlive)) {
                itemEntity.teleportTo(exitPos.x, exitPos.y, exitPos.z);
                itemEntity.setDeltaMovement((level.random.nextDouble() - 0.5) * 0.1, -0.1, (level.random.nextDouble() - 0.5) * 0.1);
                splash(serverLevel, waterCenter, user.getSoundSource(), 1.2F);
                splash(serverLevel, exitPos, user.getSoundSource(), 1.2F);
            }

            for (Projectile projectile : level.getEntitiesOfClass(Projectile.class, potBox, e -> e.isAlive() && e.getDeltaMovement().y < 0)) {
                projectile.teleportTo(exitPos.x, exitPos.y - 0.3, exitPos.z);
                projectile.hurtMarked = true;
                splash(serverLevel, waterCenter, user.getSoundSource(), 1.2F);
                splash(serverLevel, exitPos, user.getSoundSource(), 1.2F);
            }

            for (Projectile projectile : level.getEntitiesOfClass(Projectile.class, new AABB(exitPos, exitPos).inflate(1.25),
                    e -> e.isAlive()
                            && e.getOwner() != user
                            && e.position().distanceToSqr(exitPos) < new Vec3(e.xo, e.yo, e.zo).distanceToSqr(exitPos))) {
                Vec3 launchPos = waterCenter.add(0, 0.3, 0);
                double speed = Math.max(projectile.getDeltaMovement().length(), 0.8);
                projectile.teleportTo(launchPos.x, launchPos.y, launchPos.z);
                projectile.setDeltaMovement(WiredUtil.getAttachPos(user).subtract(launchPos).normalize().scale(speed));
                projectile.hurtMarked = true;
                splash(serverLevel, exitPos, user.getSoundSource(), 1.2F);
                splash(serverLevel, launchPos, user.getSoundSource(), 1.2F);
            }
        }

        if (user instanceof ServerPlayer player) {
            sendView(player);
        }
    }

    @Override
    protected void stop() {
        if (level == null || level.isClientSide()) return;

        if (leftHook != null) {
            leftHook.discard();
            leftHook = null;
        }
        if (rightHook != null) {
            rightHook.discard();
            rightHook = null;
        }

        if (!bait.isEmpty()) {
            Vec3 waterCenter = WiredUtil.getCauldronWaterCenter(level, pos);
            ItemEntity droppedBait = new ItemEntity(level, waterCenter.x, waterCenter.y + 0.3, waterCenter.z, bait.copy(), 0, 0.25, 0);
            droppedBait.setDefaultPickUpDelay();
            level.addFreshEntity(droppedBait);
            bait = ItemStack.EMPTY;
        }

        if (getStandUser() instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, WiredViewPacket.inactive());
        }
    }

    public boolean hasHookedEntity() {
        return (leftHook != null && leftHook.hookedEntity != null) || (rightHook != null && rightHook.hookedEntity != null);
    }

    public WiredPotHookEntity getHook(int slot) {
        return slot == 0? leftHook: rightHook;
    }

    private static WiredViewPacket.HookSync hookSync(WiredPotHookEntity hook) {
        return hook != null? new WiredViewPacket.HookSync(hook.position(), hook.hookedEntity != null): WiredViewPacket.HookSync.EMPTY;
    }

    private void sendView(ServerPlayer player) {
        int centerX = Mth.floor(exitPos.x);
        int centerZ = Mth.floor(exitPos.z);
        short[] surfaceHeights = null;
        byte[] columnDepths = null;
        int[] blockIds = null;

        if (Math.abs(centerX - lastTerrainX) >= 2 || Math.abs(centerZ - lastTerrainZ) >= 2 || tickCount % 80 == 0) {
            lastTerrainX = centerX;
            lastTerrainZ = centerZ;
            int terrainSize = TERRAIN_RADIUS * 2 + 1;
            surfaceHeights = new short[terrainSize * terrainSize];
            columnDepths = new byte[terrainSize * terrainSize];
            IntArrayList blocks = new IntArrayList();
            BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
            for (int dz = 0; dz < terrainSize; dz++) {
                for (int dx = 0; dx < terrainSize; dx++) {
                    int x = centerX - TERRAIN_RADIUS + dx;
                    int z = centerZ - TERRAIN_RADIUS + dz;
                    int columnIndex = dz * terrainSize + dx;
                    int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
                    int lowest = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                    for (Direction side : Direction.Plane.HORIZONTAL) {
                        lowest = Math.min(lowest, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + side.getStepX(), z + side.getStepZ()));
                    }
                    surfaceHeights[columnIndex] = (short) surfaceY;
                    columnDepths[columnIndex] = (byte) Math.min(surfaceY - lowest + 1 + TERRAIN_DEPTH, 48);
                    for (int depth = 0; depth < columnDepths[columnIndex]; depth++) {
                        blocks.add(Block.getId(level.getBlockState(mutablePos.set(x, surfaceY - depth, z))));
                    }
                }
            }
            blockIds = blocks.toIntArray();
        }

        List<WiredViewPacket.EntityView> entities = new ArrayList<>();
        IntSet visibleIds = new IntOpenHashSet();
        AABB viewBox = new AABB(exitPos, exitPos).inflate(TERRAIN_RADIUS, 32, TERRAIN_RADIUS);
        for (Entity entity : level.getEntities((Entity) null, viewBox,
                e -> e.isAlive()
                        && !(e instanceof WiredPotHookEntity)
                        && !e.isSpectator()
                        && e.getY() + e.getBbHeight() >= level.getHeight(Heightmap.Types.WORLD_SURFACE, e.getBlockX(), e.getBlockZ()) - 0.5)) {
            visibleIds.add(entity.getId());
            boolean firstSync = syncedEntityIds.add(entity.getId());
            Player playerTarget = entity instanceof Player p? p: null;
            CompoundTag nbt = playerTarget == null && firstSync? entity.saveWithoutId(new CompoundTag()): null;
            float bodyRot = entity instanceof LivingEntity living? living.yBodyRot: entity.getYRot();

            entities.add(new WiredViewPacket.EntityView(
                    entity.getId(),
                    BuiltInRegistries.ENTITY_TYPE.getId(entity.getType()),
                    nbt,
                    playerTarget != null? playerTarget.getUUID(): null,
                    playerTarget != null? playerTarget.getGameProfile().getName(): "",
                    entity.getX(), entity.getY(), entity.getZ(),
                    entity.getYRot(), entity.getXRot(), entity.getYHeadRot(), bodyRot));
        }
        syncedEntityIds.retainAll(visibleIds);

        PacketDistributor.sendToPlayer(player, new WiredViewPacket(true, pos, exitPos, centerX, centerZ, surfaceHeights, columnDepths, blockIds, entities, hookSync(leftHook), hookSync(rightHook)));
    }

    public boolean findAndPickExit(boolean advance) {
        LivingEntity user = getStandUser();
        if (user == null) return false;

        List<BaitSpot> candidates = new ArrayList<>();
        AABB searchBox = new AABB(pos).inflate(96);

        if (bait.getItem() instanceof SpawnEggItem eggItem && WiredUtil.hasSkill(user, "wired_bait_eggs")) {
            for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, searchBox, e -> e != user && e.isAlive() && e.getType() == eggItem.getType(bait))) {
                candidates.add(new BaitSpot(mob, null));
            }
        } else {
            if (WiredUtil.hasSkill(user, "wired_bait_items")) {
                for (ItemEntity itemEntity : level.getEntitiesOfClass(ItemEntity.class, searchBox, e -> e.isAlive() && isBait(e.getItem()) && !e.blockPosition().equals(pos))) {
                    candidates.add(new BaitSpot(itemEntity, null));
                }
            }

            if (WiredUtil.hasSkill(user, "wired_bait_holders")) {
                boolean inventories = WiredUtil.hasSkill(user, "wired_bait_inventories");
                boolean mobDrops = WiredUtil.hasSkill(user, "wired_bait_mob_drops");
                for (LivingEntity holder : level.getEntitiesOfClass(LivingEntity.class, searchBox,
                        e -> e != user && e.isAlive() && (carriesBait(e, inventories) || mobDrops && dropsBait(e)))) {
                    candidates.add(new BaitSpot(holder, null));
                }
                for (ItemFrame frame : level.getEntitiesOfClass(ItemFrame.class, searchBox, e -> e.isAlive() && isBait(e.getItem()))) {
                    candidates.add(new BaitSpot(frame, null));
                }
            }

            boolean containers = WiredUtil.hasSkill(user, "wired_bait_containers");
            boolean enderChests = WiredUtil.hasSkill(user, "wired_bait_ender_chests")
                    && user instanceof Player player && player.getEnderChestInventory().hasAnyMatching(this::isBait);
            if (containers) {
                for (Entity cart : level.getEntities((Entity) null, searchBox, e -> e.isAlive() && e instanceof ContainerEntity container && container.hasAnyMatching(this::isBait))) {
                    candidates.add(new BaitSpot(cart, null));
                }
            }
            if (containers || enderChests) {
                ChunkPos.rangeClosed(new ChunkPos(pos), 6).forEach(chunkPos -> {
                    LevelChunk chunk = level.getChunkSource().getChunkNow(chunkPos.x, chunkPos.z);
                    if (chunk == null) return;
                    for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                        if (searchBox.contains(Vec3.atCenterOf(blockEntity.getBlockPos()))
                                && (containers && blockEntity instanceof Container container && container.hasAnyMatching(this::isBait)
                                || enderChests && blockEntity instanceof EnderChestBlockEntity)) {
                            candidates.add(new BaitSpot(null, blockEntity.getBlockPos()));
                        }
                    }
                });
            }
        }

        if (candidates.isEmpty()) return false;

        Vec3 potCenter = Vec3.atCenterOf(pos);
        candidates.sort(Comparator.comparingDouble(spot -> spot.exitPos().distanceToSqr(potCenter)));

        int matched = exitEntity != null || exitBlock != null? candidates.indexOf(new BaitSpot(exitEntity, exitBlock)): -1;
        if (matched >= 0) exitIndex = matched;
        if (advance) exitIndex++;
        exitIndex = Math.floorMod(exitIndex, candidates.size());

        BaitSpot chosen = candidates.get(exitIndex);
        if (chosen.entity() != exitEntity || !Objects.equals(chosen.block(), exitBlock)) {
            lastTerrainX = Integer.MIN_VALUE;
            lastTerrainZ = Integer.MIN_VALUE;
            syncedEntityIds.clear();
        }

        exitEntity = chosen.entity();
        exitBlock = chosen.block();
        exitPos = chosen.exitPos();
        hookExitPos = chosen.hookExitPos();
        return true;
    }

    private boolean isBait(ItemStack stack) {
        return stack.is(bait.getItem());
    }

    private boolean carriesBait(LivingEntity holder, boolean inventories) {
        for (ItemStack stack : holder.getAllSlots()) {
            if (isBait(stack)) return true;
        }
        if (!inventories) return false;
        return holder instanceof Player player? player.getInventory().hasAnyMatching(this::isBait)
                : holder instanceof InventoryCarrier carrier && carrier.getInventory().hasAnyMatching(this::isBait);
    }

    private static final Map<LootTable, String> LOOT_JSON = new WeakHashMap<>();
    private boolean dropsBait(LivingEntity mob) {
        LootTable table = ((ServerLevel) level).getServer().reloadableRegistries().getLootTable(mob.getLootTable());
        String json = LOOT_JSON
                .computeIfAbsent(table, lootTable -> LootTable.DIRECT_CODEC.encodeStart(level.registryAccess().createSerializationContext(JsonOps.INSTANCE), table)
                .result().map(JsonElement::toString).orElse(""));

        return json.contains("\"" + BuiltInRegistries.ITEM.getKey(bait.getItem()) + "\"");
    }

    public record BaitSpot(Entity entity, BlockPos block) {
        public Vec3 exitPos() {
            return entity != null? entityExitPos(entity): Vec3.atBottomCenterOf(block).add(0, 1.6, 0);
        }

        public Vec3 hookExitPos() {
            return entity != null? WiredUtil.getBaitAttachPos(entity, 1): Vec3.atCenterOf(block);
        }
    }

    public void nextExit() {
        if (!hasHookedEntity()) {
            findAndPickExit(true);
        }
    }

    public void sendHook(Vec3 offset, int slot) {
        WiredPotHookEntity hook = getHook(slot);
        if (hook != null && hook.hookedEntity != null) return;

        LivingEntity user = getStandUser();
        if (user == null) return;

        if (hook == null) {
            hook = new WiredPotHookEntity(this);
            if (slot == 0) leftHook = hook;
            else rightHook = hook;
            level.addFreshEntity(hook);
        }

        Vec3 cameraPos = exitPos.add(0, TERRAIN_RADIUS, 0);
        Vec3 aimDir = exitPos.add(offset.x, 0, offset.z).subtract(cameraPos).normalize();
        Vec3 rayEnd = cameraPos.add(aimDir.scale(108));

        ActionTarget aimed = HitResultUtil.clip(cameraPos, aimDir, 108, 108, level,
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator(),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, user, user.getAttributeValue(ModEntityAttributes.STAND_PRECISION));
        LivingEntity aimedEntity = aimed.getEntity() instanceof LivingEntity living? living: null;

        Vec3 targetPos;
        if (aimedEntity != null) {
            targetPos = WiredUtil.predictTargetPos(aimedEntity, exitPos, 1.0);
        } else {
            BlockHitResult blockHit = level.clip(new ClipContext(cameraPos, rayEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, user));
            if (blockHit.getType() == HitResult.Type.BLOCK) {
                targetPos = blockHit.getLocation();
            } else {
                int worldX = Mth.floor(exitPos.x + offset.x);
                int worldZ = Mth.floor(exitPos.z + offset.z);
                double surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING, worldX, worldZ) + 0.2;
                targetPos = new Vec3(exitPos.x + offset.x, surfaceY, exitPos.z + offset.z);
            }
        }

        hook.aimAt(targetPos, aimedEntity);
        level.playSound(null, BlockPos.containing(exitPos), SoundEvents.FISHING_BOBBER_THROW, user.getSoundSource(), 0.7F, 0.8F);
        level.playSound(null, user.blockPosition(), AddonSoundEvents.WIRED_SHOT.get(), user.getSoundSource(), 1, 0.9F + user.getRandom().nextFloat() * 0.2F);
    }

    @Override
    protected void writeAdditionalSaveData(CompoundTag nbt, HolderLookup.Provider registries) {
        if (pos != null) {
            nbt.putLong("PotPos", pos.asLong());
        }
        if (!bait.isEmpty()) {
            nbt.put("Bait", bait.saveOptional(registries));
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt, HolderLookup.Provider registries) {
        if (nbt.contains("PotPos")) {
            pos = BlockPos.of(nbt.getLong("PotPos"));
        }
        if (nbt.contains("Bait")) {
            bait = ItemStack.parseOptional(registries, nbt.getCompound("Bait"));
        }
    }
}
