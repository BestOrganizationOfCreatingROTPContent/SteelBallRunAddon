package com.bocrc.ripples_balls.jojoimpl.stands.mandom.data;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.entity.structure.StructureEntity;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.HorseClothesInventory;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallOnGround;
import com.bocrc.ripples_balls.mixin.AbstractHorseAccessor;
import com.bocrc.ripples_balls.mixin.EndDragonFightAccessor;
import com.bocrc.ripples_balls.mixin.LivingEntityAccessor;
import com.bocrc.ripples_balls.network.toClient.MandomResetDeathTimePacket;
import com.bocrc.ripples_balls.network.toClient.MandomRewindEffectPacket;
import com.github.standobyte.jojo.init.ModDataAttachmentTypes;
import com.github.standobyte.jojo.mechanics.clothes.EntityClothesInventory;
import com.github.standobyte.jojo.powersystem.standpower.StandInstance;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Clearable;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.MinecartTNT;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.AttributeUtil;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

// TODO: rewrite ts
public class RewindContext {
    private static final Map<ResourceKey<Level>, RewindContext> CONTEXTS = new ConcurrentHashMap<>();
    private static final int RADIUS = 128;
    private static final int PLAYER_MARGIN = 16;
    private static final int HISTORY_TICKS = 160;
    private static final String PLAYER_ID = "minecraft:player";
    private static final String VEHICLE_TAG = "ripples_balls:mandom_vehicle";
    private static final String MENU_ITEMS_TAG = "ripples_balls:mandom_menu_items";

    @ApiStatus.Internal
    public static Entity _fallingBlock;

    private final Map<BlockPos, Deque<BlockChangeRecord>> _blockHistory = new HashMap<>();
    private final Map<BlockPos, Deque<ContainerSnapshot>> _containerHistory = new HashMap<>();
    private final Map<UUID, EntityTimeline> _entityHistory = new HashMap<>();
    private final Map<UUID, Deque<StandHands>> _standHands = new HashMap<>();
    private final Map<UUID, FreshEntity> _freshEntities = new HashMap<>();
    private final Map<BlockPos, Map<UUID, Integer>> _containerUsers = new HashMap<>();
    private final Map<UUID, Map<UUID, Integer>> _entityUsers = new HashMap<>();
    private final Map<BlockPos, UUID> _blockLinks = new HashMap<>();
    private final Map<BlockPos, UUID> _containerLinks = new HashMap<>();
    private final Map<UUID, UUID> _entityLinks = new HashMap<>();
    private final Map<UUID, Integer> _summonedSince = new HashMap<>();
    private final Map<UUID, Integer> _lastNearMandom = new HashMap<>();
    private final Map<UUID, Integer> _lastInZone = new HashMap<>();
    private final Set<BlockPos> _dirtyContainers = new HashSet<>();
    private List<Spot> _spots = List.of();

    private boolean _rewinding;
    private int _targetTick;
    private List<Vec3> _zone = List.of();
    private final Set<UUID> _restoredPlayers = new HashSet<>();
    private final Set<UUID> _restoredEntities = new HashSet<>();
    private final Set<UUID> _addedByRewind = new HashSet<>();
    private final Map<Entity, UUID> _pendingMounts = new HashMap<>();
    private final Set<Entity> _vehiclesToSync = new HashSet<>();

    private static final int FOLLOW_RADIUS = 8;

    public void updateTracking(ServerLevel level, Collection<ServerPlayer> mandomUsers, int tick) {
        if (mandomUsers.isEmpty()) {
            clearHistory();
            return;
        }

        Set<UUID> userIds = new HashSet<>();
        List<Spot> spots = new ArrayList<>();
        for (ServerPlayer user : mandomUsers) {
            userIds.add(user.getUUID());
            _summonedSince.putIfAbsent(user.getUUID(), tick);
            spots.add(new Spot(user.position(), RADIUS, user.getUUID(), false));
        }
        _summonedSince.keySet().retainAll(userIds);

        _lastNearMandom.values().removeIf(lastTick -> lastTick < tick - HISTORY_TICKS);
        for (ServerPlayer player : level.players()) {
            if (isNear(mandomUsers, player, RADIUS + PLAYER_MARGIN)) {
                _lastNearMandom.put(player.getUUID(), tick);
            }
            if (_lastNearMandom.containsKey(player.getUUID()) && !isNear(mandomUsers, player, RADIUS)) {
                spots.add(new Spot(player.position(), FOLLOW_RADIUS, player.getUUID(), true));
            }
        }
        _spots = List.copyOf(spots);

        _lastInZone.values().removeIf(lastTick -> lastTick < tick - HISTORY_TICKS);
        for (UUID uuid : _lastInZone.keySet()) {
            Entity entity = level.getEntity(uuid);
            if (entity == null || entity.isRemoved() || isNear(mandomUsers, entity, RADIUS - MARK_RADIUS)) continue;
            UUID link = entityLink(entity);
            if (link != null) {
                spots.add(new Spot(entity.position(), MARK_RADIUS, link, true));
            }
        }
        _spots = List.copyOf(spots);
    }

    private static final int MARK_RADIUS = 16;

    private static boolean leavesMarks(Entity entity) {
        return entity instanceof PrimedTnt || entity instanceof Projectile || entity instanceof FallingBlockEntity || entity instanceof MinecartTNT;
    }

    private static boolean isNear(Collection<ServerPlayer> mandomUsers, Entity entity, double radius) {
        for (ServerPlayer user : mandomUsers) {
            if (entity.distanceToSqr(user) <= radius * radius) return true;
        }
        return false;
    }

    private void clearHistory() {
        _blockHistory.clear();
        _containerHistory.clear();
        _entityHistory.clear();
        _standHands.clear();
        _freshEntities.clear();
        _containerUsers.clear();
        _entityUsers.clear();
        _blockLinks.clear();
        _containerLinks.clear();
        _entityLinks.clear();
        _summonedSince.clear();
        _lastNearMandom.clear();
        _lastInZone.clear();
        _dirtyContainers.clear();
        _spots = List.of();
    }

    public void prune(int tick) {
        int minTick = Math.max(0, tick - HISTORY_TICKS);

        _blockHistory.values().removeIf(records -> {
            records.removeIf(record -> record.tick() < minTick);
            return records.isEmpty();
        });
        _containerHistory.entrySet().removeIf(entry -> {
            dropOlderThan(entry.getValue(), minTick, ContainerSnapshot::tick);
            return entry.getValue().peekLast().tick() < minTick && spotAt(Vec3.atCenterOf(entry.getKey())) == null;
        });
        _entityHistory.values().removeIf(timeline -> {
            timeline.prune(minTick);
            return timeline.snapshots.isEmpty();
        });
        _standHands.values().removeIf(hands -> {
            dropOlderThan(hands, minTick, StandHands::tick);
            return hands.peekLast().tick() < minTick;
        });
        _freshEntities.values().removeIf(fresh -> fresh.tick() < minTick);

        _blockLinks.keySet().retainAll(_blockHistory.keySet());
        _containerLinks.keySet().retainAll(_containerHistory.keySet());
        _entityLinks.keySet().retainAll(_entityHistory.keySet());

        _containerUsers.values().removeIf(users -> {
            users.values().removeIf(userTick -> userTick < minTick);
            return users.isEmpty();
        });
        _entityUsers.values().removeIf(users -> {
            users.values().removeIf(userTick -> userTick < minTick);
            return users.isEmpty();
        });
    }

    private static <T> void dropOlderThan(Deque<T> history, int minTick, ToIntFunction<T> tick) {
        while (history.size() > 1) {
            Iterator<T> iterator = history.iterator();
            iterator.next();
            if (tick.applyAsInt(iterator.next()) > minTick) return;
            history.removeFirst();
        }
    }

    private boolean isRecording() {
        return !_rewinding && !_spots.isEmpty();
    }

    @Nullable
    private Spot spotAt(Vec3 position) {
        for (Spot spot : _spots) {
            if (position.distanceToSqr(spot.pos()) <= spot.radius() * spot.radius()) return spot;
        }
        return null;
    }

    @Nullable
    private UUID linkAt(Vec3 position) {
        Spot spot = spotAt(position);
        return spot == null ? null : spot.player();
    }

    @Nullable
    private UUID entityLink(Entity entity) {
        UUID player = _entityLinks.get(entity.getUUID());
        if (player == null) {
            player = linkAt(entity.position());
        }
        if (player == null && _entityHistory.containsKey(entity.getUUID())) {
            player = nearestMandomUser(entity.position());
        }
        return player;
    }

    private UUID nearestMandomUser(Vec3 position) {
        Spot nearest = null;
        for (Spot spot : _spots) {
            if (!spot.followed() && (nearest == null || position.distanceToSqr(spot.pos()) < position.distanceToSqr(nearest.pos()))) {
                nearest = spot;
            }
        }
        return nearest.player();
    }


    public void onBlockChange(ServerLevel level, BlockPos pos, BlockState newState) {
        if (!isRecording()) return;
        BlockState oldState = level.getChunkAt(pos).getBlockState(pos);
        if (oldState == newState) return;

        Spot spot = spotAt(Vec3.atCenterOf(pos));
        UUID player = spot != null && spot.followed() ? spot.player() : null;
        if (spot == null && !_blockHistory.containsKey(pos)) {
            player = movedBlockLink(pos, newState);
            if (player == null) return;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        _blockHistory.computeIfAbsent(pos.immutable(), key -> new ArrayDeque<>()).addLast(new BlockChangeRecord(pos, level.getServer().getTickCount(), oldState,
                blockEntity == null ? null : blockEntity.saveWithFullMetadata(level.registryAccess())));
        if (player != null) {
            _blockLinks.putIfAbsent(pos.immutable(), player);
        }
    }

    @Nullable
    private UUID movedBlockLink(BlockPos pos, BlockState newState) {
        if (_fallingBlock != null && _entityHistory.containsKey(_fallingBlock.getUUID())) {
            return entityLink(_fallingBlock);
        }
        if (!newState.is(Blocks.MOVING_PISTON)) return null;

        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            UUID player = linkAt(Vec3.atCenterOf(neighbor));
            if (player != null) return player;
            if (_blockHistory.containsKey(neighbor)) return _blockLinks.getOrDefault(neighbor, nearestMandomUser(Vec3.atCenterOf(neighbor)));
        }
        return null;
    }

    public void onFreshEntity(ServerLevel level, Entity entity) {
        if (!isRecording() || !shouldTrackEntity(entity)) return;
        Spot spot = spotAt(entity.position());
        if (spot == null) return;
        _freshEntities.put(entity.getUUID(), new FreshEntity(level.getServer().getTickCount(), entity.position(), spot.followed() ? spot.player() : null));
    }

    public boolean blocksJoin(Entity entity) {
        return _rewinding && (entity instanceof ItemEntity || entity instanceof ExperienceOrb) && !_addedByRewind.contains(entity.getUUID());
    }

    public boolean blocksTravel(Entity entity) {
        if (_spots.isEmpty() || entity instanceof Player || !shouldTrackEntity(entity)) return false;
        return _entityHistory.containsKey(entity.getUUID()) || spotAt(entity.position()) != null;
    }

    public void onEntityUsed(ServerLevel level, Player player, Entity entity) {
        if (_rewinding || !_entityHistory.containsKey(entity.getUUID())) return;
        _entityUsers.computeIfAbsent(entity.getUUID(), key -> new HashMap<>()).put(player.getUUID(), level.getServer().getTickCount());
    }


    public void markContainerDirty(BlockPos pos) {
        if (!isRecording()) return;
        _dirtyContainers.add(pos.immutable());
    }

    public void flushContainers(ServerLevel level) {
        for (BlockPos pos : _dirtyContainers) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (!isContainer(blockEntity) || blockEntity.isRemoved()) continue;
            Spot spot = spotAt(Vec3.atCenterOf(pos));
            if (spot == null && !_containerHistory.containsKey(pos)) continue;
            recordContainer(level, blockEntity, spot, false);
        }
        _dirtyContainers.clear();
    }

    public void onContainerInteract(ServerLevel level, Player player, BlockPos pos) {
        if (!isRecording()) return;
        Spot spot = spotAt(Vec3.atCenterOf(pos));
        if (spot == null) return;

        List<BlockPos> positions = new ArrayList<>(List.of(pos.immutable()));
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            positions.add(pos.relative(ChestBlock.getConnectedDirection(state)));
        }
        for (BlockPos containerPos : positions) {
            BlockEntity blockEntity = level.getBlockEntity(containerPos);
            if (!isContainer(blockEntity)) continue;
            recordContainer(level, blockEntity, spot, true);
            _containerUsers.computeIfAbsent(containerPos, key -> new HashMap<>()).put(player.getUUID(), level.getServer().getTickCount());
        }
    }

    public void scanContainers(ServerLevel level) {
        if (!isRecording()) return;
        Set<Long> scanned = new HashSet<>();
        for (Spot spot : _spots) {
            int chunkRadius = ((int) spot.radius() >> 4) + 1;
            int centerX = (int) Math.floor(spot.pos().x) >> 4;
            int centerZ = (int) Math.floor(spot.pos().z) >> 4;
            for (int x = centerX - chunkRadius; x <= centerX + chunkRadius; x++) {
                for (int z = centerZ - chunkRadius; z <= centerZ + chunkRadius; z++) {
                    if (!scanned.add(ChunkPos.asLong(x, z))) continue;
                    LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                    if (chunk == null) continue;
                    for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                        if (blockEntity.isRemoved() || !isContainer(blockEntity) || _containerHistory.containsKey(blockEntity.getBlockPos())) continue;
                        Spot containerSpot = spotAt(Vec3.atCenterOf(blockEntity.getBlockPos()));
                        if (containerSpot != null) {
                            recordContainer(level, blockEntity, containerSpot, false);
                        }
                    }
                }
            }
        }
    }

    private void recordContainer(ServerLevel level, BlockEntity blockEntity, @Nullable Spot spot, boolean onlyIfMissing) {
        BlockPos pos = blockEntity.getBlockPos().immutable();
        if (spot != null && spot.followed()) {
            _containerLinks.putIfAbsent(pos, spot.player());
        }
        Deque<ContainerSnapshot> snapshots = _containerHistory.computeIfAbsent(pos, key -> new ArrayDeque<>());
        if (onlyIfMissing && !snapshots.isEmpty()) return;

        int tick = level.getServer().getTickCount();
        CompoundTag nbt = blockEntity.saveWithFullMetadata(level.registryAccess());
        ContainerSnapshot last = snapshots.peekLast();
        if (last != null && Objects.equals(last.nbt(), nbt)) return;
        if (last != null && last.tick() == tick && snapshots.size() > 1) {
            snapshots.removeLast();
        }
        snapshots.addLast(new ContainerSnapshot(tick, nbt));
    }

    private static boolean isContainer(@Nullable BlockEntity blockEntity) {
        return blockEntity instanceof Clearable || blockEntity instanceof BeehiveBlockEntity;
    }


    public static void onItemTransfer(@Nullable Container source, Container destination) {
        if (source == null) return;
        Level level = levelOf(destination);
        if (level == null) {
            level = levelOf(source);
        }
        if (!(level instanceof ServerLevel serverLevel)) return;
        RewindContext context = get(serverLevel);
        if (!context.isRecording()) return;

        UUID player = null;
        if (source instanceof Entity entity) {
            player = context.entityLink(entity);
        } else if (source instanceof BlockEntity blockEntity) {
            player = context._containerLinks.get(blockEntity.getBlockPos());
            if (player == null) {
                player = context.linkAt(Vec3.atCenterOf(blockEntity.getBlockPos()));
            }
        }
        context.linkContainer(serverLevel, destination, player);
    }

    public static void onItemSucked(Container destination, ItemEntity item) {
        if (!(item.level() instanceof ServerLevel level)) return;
        RewindContext context = get(level);
        if (!context.isRecording()) return;
        context.linkContainer(level, destination, context.entityLink(item));
    }

    @Nullable
    private static Level levelOf(Container container) {
        if (container instanceof BlockEntity blockEntity) return blockEntity.getLevel();
        if (container instanceof Entity entity) return entity.level();
        return null;
    }

    private void linkContainer(ServerLevel level, Container destination, @Nullable UUID player) {
        if (player == null) return;
        if (destination instanceof BlockEntity blockEntity) {
            if (!isContainer(blockEntity)) return;
            recordContainer(level, blockEntity, null, true);
            if (spotAt(Vec3.atCenterOf(blockEntity.getBlockPos())) == null) {
                _containerLinks.putIfAbsent(blockEntity.getBlockPos().immutable(), player);
            }
        } else if (destination instanceof Entity entity && shouldTrackEntity(entity)) {
            if (!_entityHistory.containsKey(entity.getUUID())) {
                saveSnapshot(level, entity, false);
            }
            if (spotAt(entity.position()) == null) {
                _entityLinks.putIfAbsent(entity.getUUID(), player);
            }
        }
    }


    public void captureTrackedEntities(ServerLevel level) {
        if (!isRecording()) return;
        int tick = level.getServer().getTickCount();

        Set<UUID> captured = new HashSet<>();
        for (Spot spot : _spots) {
            double searchRadius = spot.followed() ? spot.radius() : RADIUS + PLAYER_MARGIN;
            for (Entity entity : level.getEntities((Entity) null, AABB.ofSize(spot.pos(), searchRadius * 2, searchRadius * 2, searchRadius * 2), this::shouldTrackEntity)) {
                double limit = entity instanceof Player ? searchRadius : spot.radius();
                if (entity.position().distanceToSqr(spot.pos()) > limit * limit || !captured.add(entity.getUUID())) continue;
                if (spot.followed()) {
                    _entityLinks.putIfAbsent(entity.getUUID(), spot.player());
                } else if (leavesMarks(entity)) {
                    _lastInZone.put(entity.getUUID(), tick);
                }
                if (!isResting(entity, tick)) {
                    saveSnapshot(level, entity, false);
                }
            }
        }

        for (ServerPlayer player : level.players()) {
            if (_lastNearMandom.containsKey(player.getUUID()) && captured.add(player.getUUID())) {
                saveSnapshot(level, player, false);
            }
        }

        for (Spot spot : _spots) {
            for (StandEntity stand : level.getEntitiesOfClass(StandEntity.class, AABB.ofSize(spot.pos(), spot.radius() * 2, spot.radius() * 2, spot.radius() * 2))) {
                if (captured.add(stand.getUUID())) {
                    captureStandHands(stand, tick);
                }
            }
        }
    }

    private boolean isResting(Entity entity, int tick) {
        if (!(entity instanceof ItemEntity item) || !_entityHistory.containsKey(entity.getUUID())) return false;
        EntitySnapshot last = _entityHistory.get(entity.getUUID()).snapshots.peekLast();
        return last != null && !last.removed() && last.tick() >= tick - 20
                && last.position().distanceToSqr(entity.position()) < 0.0001
                && last.serializedNbt().getCompound("Item").getInt("count") == item.getItem().getCount();
    }

    private void captureStandHands(StandEntity stand, int tick) {
        Deque<StandHands> hands = _standHands.computeIfAbsent(stand.getUUID(), uuid -> new ArrayDeque<>());
        StandHands last = hands.peekLast();
        if (last != null && last.tick() >= tick - 20
                && ItemStack.matches(last.mainHand(), stand.getMainHandItem()) && ItemStack.matches(last.offHand(), stand.getOffhandItem())) return;
        hands.addLast(new StandHands(tick, stand.getUser() == null ? null : stand.getUser().getUUID(), stand.getMainHandItem().copy(), stand.getOffhandItem().copy()));
    }

    public void captureEntitySnapshot(ServerLevel level, Entity entity, boolean removed) {
        if (_rewinding || !shouldTrackEntity(entity)) return;
        if (!_entityHistory.containsKey(entity.getUUID()) && spotAt(entity.position()) == null) return;
        saveSnapshot(level, entity, removed);
    }

    private void saveSnapshot(ServerLevel level, Entity entity, boolean removed) {
        String typeId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        CompoundTag tag = entity.saveWithoutId(new CompoundTag());
        tag.putString("id", typeId);
        tag.remove("Passengers");
        if (entity.getVehicle() != null) {
            tag.putUUID(VEHICLE_TAG, entity.getVehicle().getUUID());
        }
        if (entity instanceof ServerPlayer player) {
            tag.remove("recipeBook");
            ListTag menuItems = new ListTag();
            if (!player.containerMenu.getCarried().isEmpty()) {
                menuItems.add(player.containerMenu.getCarried().save(player.registryAccess()));
            }
            for (Slot slot : menuSlots(player)) {
                menuItems.add(slot.getItem().save(player.registryAccess()));
            }
            tag.put(MENU_ITEMS_TAG, menuItems);
        }

        int tick = level.getServer().getTickCount();
        boolean dying = entity instanceof LivingEntity living && living.isDeadOrDying();
        boolean loggedOut = removed && entity instanceof ServerPlayer && entity.getRemovalReason() == Entity.RemovalReason.UNLOADED_WITH_PLAYER;
        boolean leftDimension = removed && entity.getRemovalReason() == Entity.RemovalReason.CHANGED_DIMENSION;
        _entityHistory.computeIfAbsent(entity.getUUID(), uuid -> new EntityTimeline())
                .recordSnapshot(new EntitySnapshot(tick, entity.getUUID(), typeId, tag, entity.position(), removed || dying, loggedOut, leftDimension), Math.max(0, tick - HISTORY_TICKS));
    }

    private static List<Slot> menuSlots(ServerPlayer player) {
        List<Slot> slots = new ArrayList<>();
        for (Slot slot : player.inventoryMenu.slots) {
            if (isMenuSlot(player, player.inventoryMenu, slot)) {
                slots.add(slot);
            }
        }
        if (player.containerMenu != player.inventoryMenu) {
            for (Slot slot : player.containerMenu.slots) {
                if (isMenuSlot(player, player.containerMenu, slot)) {
                    slots.add(slot);
                }
            }
        }
        return slots;
    }

    private static boolean isMenuSlot(Player player, AbstractContainerMenu menu, Slot slot) {
        if (slot.container == player.getInventory() || slot.container instanceof BlockEntity || slot.getItem().isEmpty()) return false;
        if (slot.container instanceof CraftingContainer) return true;
        return (menu instanceof ItemCombinerMenu || menu instanceof EnchantmentMenu || menu instanceof GrindstoneMenu
                || menu instanceof StonecutterMenu || menu instanceof LoomMenu || menu instanceof CartographyTableMenu
                || menu instanceof MerchantMenu || menu instanceof BeaconMenu) && slot.mayPlace(slot.getItem());
    }

    private boolean shouldTrackEntity(Entity entity) {
        if (entity instanceof StandEntity || entity instanceof StructureEntity) return false;
        return entity instanceof LivingEntity || entity instanceof ItemEntity || entity instanceof Projectile
                || entity instanceof ExperienceOrb || entity instanceof BlockAttachedEntity || entity instanceof VehicleEntity
                || entity instanceof FallingBlockEntity || entity instanceof PrimedTnt || entity instanceof EndCrystal
                || entity instanceof EyeOfEnder || entity instanceof SteelBallOnGround;
    }


    private static final int REWIND_TICKS = 120;
    private static final int MAX_GAP = 4;

    public boolean rewind(ServerLevel level, Entity user) {
        if (_rewinding) return false;
        int tick = level.getServer().getTickCount();

        EntityTimeline userTimeline = _entityHistory.get(user.getUUID());
        Integer summonedSince = _summonedSince.get(user.getUUID());
        if (summonedSince == null || userTimeline == null || userTimeline.snapshots.isEmpty()) {
            captureEntitySnapshot(level, user, false);
            return false;
        }

        EntitySnapshot start = userTimeline.restorePoint(Math.max(tick - REWIND_TICKS, summonedSince), MAX_GAP);
        if (start == null || start.removed() || start.tick() >= tick) return false;
        _targetTick = start.tick();

        List<Vec3> path = userTimeline.positionsSince(_targetTick);
        path.add(user.position());
        List<Vec3> zone = new ArrayList<>();
        for (Vec3 position : path) {
            if (zone.isEmpty() || zone.getLast().distanceToSqr(position) > 16) {
                zone.add(position);
            }
        }
        _zone = zone;

        _rewinding = true;
        try {
            Map<UUID, EntitySnapshot> players = pickPlayers();
            _restoredPlayers.addAll(players.keySet());
            Map<UUID, EntitySnapshot> targets = pickEntities();

            clearMenus(level);
            restoreBlocks(level);
            restoreContainers(level);
            restorePlayers(level, players);
            removeFreshEntities(level, targets);
            moveBackEntitiesInZone(level, targets);
            restoreEntities(level, targets);
            restoreStandHands(level);
            remount(level);
            trimHistory(players);
        } finally {
            clearRewindState();
        }

        PacketDistributor.sendToPlayersNear(level, null, user.getX(), user.getY(), user.getZ(), RADIUS, new MandomRewindEffectPacket());
        return true;
    }

    private void clearRewindState() {
        _restoredPlayers.clear();
        _restoredEntities.clear();
        _addedByRewind.clear();
        _pendingMounts.clear();
        _vehiclesToSync.clear();
        _zone = List.of();
        _rewinding = false;
    }

    private Map<UUID, EntitySnapshot> pickPlayers() {
        Map<UUID, EntitySnapshot> players = new HashMap<>();
        for (Map.Entry<UUID, EntityTimeline> entry : _entityHistory.entrySet()) {
            EntityTimeline timeline = entry.getValue();
            EntitySnapshot last = timeline.snapshots.peekLast();
            if (last == null || !PLAYER_ID.equals(last.entityTypeId())) continue;

            EntitySnapshot point = timeline.restorePoint(_targetTick, MAX_GAP);
            if (point == null || point.removed() || !timeline.hasSnapshotSince(point.tick(), position -> inZone(position, RADIUS + PLAYER_MARGIN))) continue;
            players.put(entry.getKey(), point);
        }
        return players;
    }

    private Map<UUID, EntitySnapshot> pickEntities() {
        Map<UUID, EntitySnapshot> targets = new HashMap<>();
        for (Map.Entry<UUID, EntityTimeline> entry : _entityHistory.entrySet()) {
            boolean linked = _restoredPlayers.contains(_entityLinks.get(entry.getKey()));
            EntitySnapshot snapshot = linked ? entry.getValue().snapshotAtOrBeforeOrFirst(_targetTick) : entry.getValue().snapshotAtOrBefore(_targetTick);
            if (snapshot == null || snapshot.removed() || PLAYER_ID.equals(snapshot.entityTypeId())) continue;
            if (!linked && !inZone(snapshot.position(), RADIUS)) continue;
            targets.put(entry.getKey(), snapshot);
        }
        return targets;
    }

    private void clearMenus(ServerLevel level) {
        for (UUID uuid : _restoredPlayers) {
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(uuid);
            if (player == null) continue;
            player.containerMenu.setCarried(ItemStack.EMPTY);
            player.inventoryMenu.setCarried(ItemStack.EMPTY);
            for (Slot slot : menuSlots(player)) {
                slot.container.setItem(slot.getContainerSlot(), ItemStack.EMPTY);
            }
            if (player.containerMenu != player.inventoryMenu) {
                player.closeContainer();
            }
        }
    }

    private void restoreBlocks(ServerLevel level) {
        List<BlockChangeRecord> restores = new ArrayList<>();
        for (Map.Entry<BlockPos, Deque<BlockChangeRecord>> entry : _blockHistory.entrySet()) {
            if (!level.isLoaded(entry.getKey()) || !restoresBlock(entry.getKey())) continue;
            for (BlockChangeRecord record : entry.getValue()) {
                if (record.tick() > _targetTick) {
                    restores.add(record);
                    break;
                }
            }
        }

        for (BlockChangeRecord record : restores) {
            try {
                level.setBlock(record.pos(), record.oldState(), 2 | 16);
            } catch (Exception e) {
                RipplesAddon.getLogger().warn("failed to restore block at {}", record.pos(), e);
            }
        }
        for (BlockChangeRecord record : restores) {
            try {
                if (record.oldBlockEntityNbt() == null) {
                    level.removeBlockEntity(record.pos());
                } else if (level.getBlockEntity(record.pos()) != null) {
                    loadBlockEntity(level, level.getBlockEntity(record.pos()), record.oldBlockEntityNbt());
                }
            } catch (Exception e) {
                RipplesAddon.getLogger().warn("failed to restore block entity at {}", record.pos(), e);
            }
        }
        for (BlockChangeRecord record : restores) {
            level.getBlockState(record.pos()).updateNeighbourShapes(level, record.pos(), 2);
            level.updateNeighborsAt(record.pos(), level.getBlockState(record.pos()).getBlock());
        }
    }

    private void restoreContainers(ServerLevel level) {
        for (Map.Entry<BlockPos, Deque<ContainerSnapshot>> entry : _containerHistory.entrySet()) {
            BlockPos pos = entry.getKey();
            if (!level.isLoaded(pos) || !restoresContainer(pos)) continue;

            Deque<ContainerSnapshot> history = entry.getValue();
            ContainerSnapshot snapshot = history.peekFirst();
            for (ContainerSnapshot next : history) {
                if (next.tick() <= _targetTick) {
                    snapshot = next;
                }
            }
            if (snapshot.nbt() == null || snapshot == history.peekLast()) continue;

            try {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (isContainer(blockEntity)) {
                    loadBlockEntity(level, blockEntity, snapshot.nbt());
                }
            } catch (Exception e) {
                RipplesAddon.getLogger().warn("failed to restore container at {}", pos, e);
            }
        }
    }

    private static void loadBlockEntity(ServerLevel level, BlockEntity blockEntity, CompoundTag nbt) {
        if (blockEntity instanceof Clearable clearable) {
            clearable.clearContent();
        }
        blockEntity.loadWithComponents(nbt.copy(), level.registryAccess());
        blockEntity.setChanged();
        BlockState state = level.getBlockState(blockEntity.getBlockPos());
        level.sendBlockUpdated(blockEntity.getBlockPos(), state, state, 3);
    }

    private void restorePlayers(ServerLevel level, Map<UUID, EntitySnapshot> players) {
        for (Map.Entry<UUID, EntitySnapshot> entry : players.entrySet()) {
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(entry.getKey());
            if (player == null) {
                MandomPendingRestores.get(level.getServer()).put(level.dimension(), entry.getValue());
                continue;
            }
            restorePlayer(level, player, entry.getValue());
        }
    }

    private void restorePlayer(ServerLevel level, ServerPlayer player, EntitySnapshot snapshot) {
        try {
            if (player.isRemoved()) {
                player = level.getServer().getPlayerList().respawn(player, true, Entity.RemovalReason.KILLED);
            }
            if (player.level() != level) {
                player.teleportTo(level, snapshot.position().x, snapshot.position().y, snapshot.position().z, player.getYRot(), player.getXRot());
            }
            loadEntitySnapshot(player, snapshot);
        } catch (Exception e) {
            RipplesAddon.getLogger().warn("failed to restore player {}", player.getUUID(), e);
        }
    }

    private void removeFreshEntities(ServerLevel level, Map<UUID, EntitySnapshot> targets) {
        for (Map.Entry<UUID, FreshEntity> entry : _freshEntities.entrySet()) {
            FreshEntity fresh = entry.getValue();
            if (fresh.tick() <= _targetTick) continue;
            if (!inZone(fresh.pos(), RADIUS) && !_restoredPlayers.contains(fresh.followedPlayer())) continue;

            Entity entity = level.getEntity(entry.getKey());
            if (entity == null || entity instanceof Player || targets.containsKey(entry.getKey()) || belongsToOthers(entity)) continue;

            _restoredEntities.add(entity.getUUID());
            try {
                if (entity instanceof EndCrystal crystal && level.getDragonFight() != null) {
                    List<EndCrystal> respawnCrystals = ((EndDragonFightAccessor) level.getDragonFight()).ripples_balls$getRespawnCrystals();
                    if (respawnCrystals != null && respawnCrystals.contains(crystal)) {
                        level.getDragonFight().onCrystalDestroyed(crystal, level.damageSources().generic());
                    }
                }
                entity.discard();
            } catch (Exception e) {
                RipplesAddon.getLogger().warn("failed to remove rewound entity {}", entity.getUUID(), e);
            }
        }
    }

    private void moveBackEntitiesInZone(ServerLevel level, Map<UUID, EntitySnapshot> targets) {
        AABB box = new AABB(_zone.getFirst(), _zone.getFirst());
        for (Vec3 point : _zone) {
            box = box.minmax(new AABB(point, point));
        }

        for (Entity entity : level.getEntities((Entity) null, box.inflate(RADIUS), this::shouldTrackEntity)) {
            if (entity instanceof Player || entity.isRemoved() || targets.containsKey(entity.getUUID())) continue;
            if (!inZone(entity.position(), RADIUS) || belongsToOthers(entity)) continue;

            EntityTimeline timeline = _entityHistory.get(entity.getUUID());
            EntitySnapshot snapshot = timeline == null ? null : timeline.snapshotAtOrBefore(_targetTick);
            if (snapshot == null || snapshot.removed()) continue;

            _restoredEntities.add(entity.getUUID());
            try {
                loadEntitySnapshot(entity, snapshot);
            } catch (Exception e) {
                RipplesAddon.getLogger().warn("failed to restore entity {}", snapshot.entityTypeId(), e);
            }
        }
    }

    private void restoreEntities(ServerLevel level, Map<UUID, EntitySnapshot> targets) {
        for (EntitySnapshot snapshot : targets.values()) {
            if (usedByUnrestoredPlayer(_entityUsers.get(snapshot.uuid()))) continue;

            _restoredEntities.add(snapshot.uuid());
            try {
                Entity entity = level.getEntity(snapshot.uuid());
                if (entity != null) {
                    loadEntitySnapshot(entity, snapshot);
                } else {
                    recreate(level, snapshot);
                }
            } catch (Exception e) {
                RipplesAddon.getLogger().warn("failed to restore entity {}", snapshot.entityTypeId(), e);
            }
        }
    }

    private void recreate(ServerLevel level, EntitySnapshot snapshot) {
        if ("minecraft:ender_dragon".equals(snapshot.entityTypeId()) || !level.isLoaded(BlockPos.containing(snapshot.position()))) return;
        for (ServerLevel otherLevel : level.getServer().getAllLevels()) {
            Entity other = otherLevel.getEntity(snapshot.uuid());
            if (other instanceof Player) return;
            if (other != null) {
                other.discard();
            }
        }

        CompoundTag tag = snapshot.serializedNbt().copy();
        Entity entity = EntityType.create(tag, level).orElse(null);
        if (entity == null) {
            RipplesAddon.getLogger().warn("failed to recreate rewound entity {}", snapshot.entityTypeId());
            return;
        }
        _addedByRewind.add(entity.getUUID());
        level.addFreshEntity(entity);
        if (tag.hasUUID(VEHICLE_TAG)) {
            _pendingMounts.put(entity, tag.getUUID(VEHICLE_TAG));
        }
    }

    private void restoreStandHands(ServerLevel level) {
        for (Map.Entry<UUID, Deque<StandHands>> entry : _standHands.entrySet()) {
            Deque<StandHands> history = entry.getValue();
            UUID user = history.peekLast().user();
            if (user == null || !_restoredPlayers.contains(user) && !_restoredEntities.contains(user)) continue;

            StandHands atTarget = null;
            for (StandHands hands : history) {
                if (hands.tick() <= _targetTick) {
                    atTarget = hands;
                }
            }
            ItemStack mainHand = atTarget == null ? ItemStack.EMPTY : atTarget.mainHand().copy();
            ItemStack offHand = atTarget == null ? ItemStack.EMPTY : atTarget.offHand().copy();

            if (level.getEntity(entry.getKey()) instanceof StandEntity stand) {
                stand.setItemSlot(EquipmentSlot.MAINHAND, mainHand);
                stand.setItemSlot(EquipmentSlot.OFFHAND, offHand);
            } else if (level.getEntity(user) instanceof LivingEntity userEntity) {
                giveBack(userEntity, mainHand);
                giveBack(userEntity, offHand);
            }
            history.removeIf(hands -> hands.tick() > _targetTick);
        }
        _standHands.values().removeIf(Deque::isEmpty);
    }

    private void giveBack(LivingEntity entity, ItemStack item) {
        if (entity instanceof Player player) {
            player.getInventory().add(item);
        }
        if (item.isEmpty()) return;
        ItemEntity itemEntity = new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), item);
        itemEntity.setPickUpDelay(0);
        _addedByRewind.add(itemEntity.getUUID());
        entity.level().addFreshEntity(itemEntity);
    }

    private void remount(ServerLevel level) {
        for (Map.Entry<Entity, UUID> entry : _pendingMounts.entrySet()) {
            Entity passenger = entry.getKey();
            Entity vehicle = level.getEntity(entry.getValue());
            if (vehicle == null || vehicle == passenger || passenger.isRemoved() || vehicle.isRemoved()) continue;
            passenger.startRiding(vehicle, true);
            _vehiclesToSync.add(vehicle);
        }
        for (Entity vehicle : _vehiclesToSync) {
            if (!vehicle.isRemoved()) {
                level.getChunkSource().broadcastAndSend(vehicle, new ClientboundSetPassengersPacket(vehicle));
            }
        }
    }

    private void trimHistory(Map<UUID, EntitySnapshot> players) {
        _blockHistory.entrySet().removeIf(entry -> {
            if (restoresBlock(entry.getKey())) {
                entry.getValue().removeIf(record -> record.tick() > _targetTick);
            }
            return entry.getValue().isEmpty();
        });

        _containerHistory.entrySet().removeIf(entry -> {
            if (restoresContainer(entry.getKey())) {
                while (entry.getValue().size() > 1 && entry.getValue().peekLast().tick() > _targetTick) {
                    entry.getValue().removeLast();
                }
                _containerUsers.remove(entry.getKey());
            }
            return entry.getValue().isEmpty();
        });

        players.forEach((uuid, point) -> {
            if (_entityHistory.containsKey(uuid)) {
                _entityHistory.get(uuid).discardSnapshotsAfter(point.tick());
            }
        });
        for (UUID uuid : _restoredEntities) {
            if (_entityHistory.containsKey(uuid)) {
                _entityHistory.get(uuid).discardSnapshotsAfter(_targetTick);
            }
            _entityUsers.remove(uuid);
        }
        _entityHistory.values().removeIf(timeline -> timeline.snapshots.isEmpty());
        _freshEntities.keySet().removeAll(_restoredEntities);
    }

    private boolean inZone(Vec3 position, double radius) {
        for (Vec3 point : _zone) {
            if (point.distanceToSqr(position) <= radius * radius) return true;
        }
        return false;
    }

    private boolean restoresBlock(BlockPos pos) {
        return inZone(Vec3.atCenterOf(pos), RADIUS) || _restoredPlayers.contains(_blockLinks.get(pos));
    }

    private boolean restoresContainer(BlockPos pos) {
        return (inZone(Vec3.atCenterOf(pos), RADIUS) || _restoredPlayers.contains(_containerLinks.get(pos))) && !usedByUnrestoredPlayer(_containerUsers.get(pos));
    }

    private boolean usedByUnrestoredPlayer(@Nullable Map<UUID, Integer> users) {
        return users != null && !_restoredPlayers.containsAll(users.keySet());
    }

    private boolean belongsToOthers(Entity entity) {
        if (usedByUnrestoredPlayer(_entityUsers.get(entity.getUUID()))) return true;
        return entity instanceof TraceableEntity traceable && traceable.getOwner() instanceof Player owner && !_restoredPlayers.contains(owner.getUUID());
    }


    private void loadEntitySnapshot(Entity entity, EntitySnapshot snapshot) {
        CompoundTag tag = snapshot.serializedNbt().copy();
        CompoundTag attachments = tag.getCompound("neoforge:attachments");
        tag.remove("neoforge:attachments");
        ListTag effects = tag.getList("active_effects", Tag.TAG_COMPOUND);
        tag.remove("active_effects");

        if (entity.isVehicle()) {
            _vehiclesToSync.add(entity);
        }
        if (entity.getVehicle() != null) {
            _vehiclesToSync.add(entity.getVehicle());
        }
        entity.ejectPassengers();
        entity.stopRiding();
        if (tag.hasUUID(VEHICLE_TAG)) {
            _pendingMounts.put(entity, tag.getUUID(VEHICLE_TAG));
        }
        tag.remove(VEHICLE_TAG);

        boolean wasDead = false;
        if (entity instanceof LivingEntity living) {
            wasDead = living.isDeadOrDying() || living.deathTime > 0 || ((LivingEntityAccessor) living).ripples_balls$isDead();
            if (living.isSleeping()) {
                if (living instanceof ServerPlayer player) {
                    player.stopSleepInBed(true, true);
                } else {
                    living.stopSleeping();
                }
            }
            removeNewModifiers(living, tag.getList("attributes", Tag.TAG_COMPOUND));
        }

        if (entity instanceof ServerPlayer player) {
            loadPlayer(player, tag, snapshot.position());
        } else {
            if (entity instanceof Container container) {
                container.clearContent();
            }
            if (entity instanceof AbstractHorse horse) {
                ((AbstractHorseAccessor) horse).ripples_balls$getInventory().clearContent();
            }
            if (entity instanceof Mob mob) {
                mob.setBodyArmorItem(ItemStack.EMPTY);
            }
            entity.load(tag);
        }

        if (entity instanceof LivingEntity living) {
            syncEffects(living, effects);
            if (wasDead) {
                ((LivingEntityAccessor) living).ripples_balls$setDead(false);
                living.deathTime = 0;
                if (living.getPose() == Pose.DYING) {
                    living.setPose(Pose.STANDING);
                }
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(living, new MandomResetDeathTimePacket(living.getId()));
            }
            restoreAttachments(living, attachments);
            living.getSleepingPos().ifPresent(pos -> {
                if (living.level().getBlockState(pos).isBed(living.level(), pos, living)) {
                    living.level().getBlockState(pos).setBedOccupied(living.level(), pos, living, true);
                }
            });
        }
    }

    private void loadPlayer(ServerPlayer player, CompoundTag tag, Vec3 position) {
        ListTag menuItems = tag.getList(MENU_ITEMS_TAG, Tag.TAG_COMPOUND);
        tag.remove(MENU_ITEMS_TAG);
        tag.remove("playerGameType");
        tag.remove("previousPlayerGameType");
        tag.remove("abilities");

        player.load(tag);
        player.connection.teleport(position.x, position.y, position.z, player.getYRot(), player.getXRot());
        player.serverLevel().getChunkSource().move(player);
        player.onUpdateAbilities();
        player.setExperienceLevels(player.experienceLevel);
        player.connection.send(new ClientboundSetCarriedItemPacket(player.getInventory().selected));

        for (int i = 0; i < menuItems.size(); i++) {
            ItemStack.parse(player.registryAccess(), menuItems.getCompound(i)).ifPresent(item -> giveBack(player, item));
        }
        player.inventoryMenu.broadcastChanges();
    }

    private static void removeNewModifiers(LivingEntity living, ListTag savedAttributes) {
        Map<String, Set<String>> savedModifiers = new HashMap<>();
        for (int i = 0; i < savedAttributes.size(); i++) {
            Set<String> ids = new HashSet<>();
            ListTag modifiers = savedAttributes.getCompound(i).getList("modifiers", Tag.TAG_COMPOUND);
            for (int j = 0; j < modifiers.size(); j++) {
                ids.add(modifiers.getCompound(j).getString("id"));
            }
            savedModifiers.put(savedAttributes.getCompound(i).getString("id"), ids);
        }

        ListTag currentAttributes = living.getAttributes().save();
        for (int i = 0; i < currentAttributes.size(); i++) {
            CompoundTag attribute = currentAttributes.getCompound(i);
            ResourceLocation attributeId = ResourceLocation.tryParse(attribute.getString("id"));
            AttributeInstance instance = attributeId == null ? null : BuiltInRegistries.ATTRIBUTE.getHolder(attributeId).map(living::getAttribute).orElse(null);
            if (instance == null) continue;

            Set<String> kept = savedModifiers.getOrDefault(attribute.getString("id"), Set.of());
            ListTag modifiers = attribute.getList("modifiers", Tag.TAG_COMPOUND);
            for (int j = 0; j < modifiers.size(); j++) {
                String id = modifiers.getCompound(j).getString("id");
                ResourceLocation modifierId = ResourceLocation.tryParse(id);
                if (modifierId != null && !kept.contains(id)) {
                    instance.removeModifier(modifierId);
                }
            }
        }
    }

    private static void syncEffects(LivingEntity living, ListTag effects) {
        Map<Holder<MobEffect>, MobEffectInstance> savedEffects = new HashMap<>();
        for (int i = 0; i < effects.size(); i++) {
            MobEffectInstance effect = MobEffectInstance.load(effects.getCompound(i));
            if (effect != null) {
                savedEffects.put(effect.getEffect(), effect);
            }
        }

        for (Holder<MobEffect> effect : List.copyOf(living.getActiveEffectsMap().keySet())) {
            if (!savedEffects.containsKey(effect)) {
                living.removeEffect(effect);
            }
        }
        for (MobEffectInstance effect : savedEffects.values()) {
            MobEffectInstance current = living.getEffect(effect.getEffect());
            if (current != null && current.getAmplifier() == effect.getAmplifier()) {
                living.getActiveEffectsMap().put(effect.getEffect(), effect);
                if (living instanceof ServerPlayer player) {
                    player.connection.send(new ClientboundUpdateMobEffectPacket(player.getId(), effect, false));
                }
                continue;
            }
            if (current != null) {
                living.removeEffect(effect.getEffect());
            }
            living.addEffect(effect);
        }
    }

    private static void restoreAttachments(LivingEntity living, CompoundTag attachments) {
        if (living.hasData(ModDataAttachmentTypes.STAND_POWER)) {
            StandPower power = StandPower.get(living);
            CompoundTag powerNbt = attachments.getCompound(key(ModDataAttachmentTypes.STAND_POWER));
            Optional<StandInstance> stand = powerNbt.contains("StandInstance") ? StandInstance.CODEC.parse(NbtOps.INSTANCE, powerNbt.get("StandInstance")).result() : Optional.empty();
            if (power != null && !power.getStandInstance().equals(stand)) {
                power.setStandInstance(stand);
            }
        }

        String bodyPartsKey = key(AddonDataAttachmentTypes.BODY_PARTS);
        if (attachments.contains(bodyPartsKey) || living.hasData(AddonDataAttachmentTypes.BODY_PARTS)) {
            LivingBodyPartsData bodyParts = LivingBodyPartsData.get(living);
            bodyParts.deserializeNBT(living.registryAccess(), attachments.getCompound(bodyPartsKey));
            bodyParts.syncToSelfAndTracking();
        }

        String horseClothesKey = key(AddonDataAttachmentTypes.HORSE_CLOTHES);
        if (attachments.contains(horseClothesKey) || living.hasData(AddonDataAttachmentTypes.HORSE_CLOTHES)) {
            HorseClothesInventory horseClothes = living.getData(AddonDataAttachmentTypes.HORSE_CLOTHES);
            ItemStackHandler old = new ItemStackHandler(horseClothes.getSlots());
            old.deserializeNBT(living.registryAccess(), attachments.getCompound(horseClothesKey));
            for (int slot = 0; slot < horseClothes.getSlots(); slot++) {
                ItemStack item = slot < old.getSlots() ? old.getStackInSlot(slot) : ItemStack.EMPTY;
                if (!ItemStack.matches(item, horseClothes.getStackInSlot(slot))) {
                    horseClothes.setStackInSlot(slot, item.copy());
                }
            }
        }

        String clothesKey = key(ModDataAttachmentTypes.HUMANOID_CLOTHES);
        if (attachments.contains(clothesKey) || living.hasData(ModDataAttachmentTypes.HUMANOID_CLOTHES)) {
            EntityClothesInventory clothes = living.getData(ModDataAttachmentTypes.HUMANOID_CLOTHES);
            clothes.clearContent();
            clothes.deserializeNBT(living.registryAccess(), attachments.getList(clothesKey, Tag.TAG_COMPOUND));
        }

        String meatKey = key(AddonDataAttachmentTypes.MEAT);
        if (attachments.contains(meatKey)) {
            living.setData(AddonDataAttachmentTypes.MEAT, attachments.getInt(meatKey));
        } else if (living.hasData(AddonDataAttachmentTypes.MEAT)) {
            living.removeData(AddonDataAttachmentTypes.MEAT);
        }

        String corpseKey = key(AddonDataAttachmentTypes.CORPSE_HOLDER);
        if (living instanceof Player player && (attachments.contains(corpseKey) || CorpseData.getIfPresent(player) != null)) {
            CorpseData corpse = CorpseData.get(player);
            corpse.getInventory().forEach((part, item) -> AttributeUtil.getSortedModifiers(item, EquipmentSlotGroup.ANY).forEach((attribute, modifier) -> {
                if (player.getAttribute(attribute) != null) {
                    player.getAttribute(attribute).removeModifier(modifier.id());
                }
            }));
            corpse.deserializeNBT(player.registryAccess(), attachments.getCompound(corpseKey));
            if (player instanceof ServerPlayer serverPlayer) {
                corpse.syncToPlayer(serverPlayer);
            }
        }
    }

    private static String key(Supplier<? extends AttachmentType<?>> type) {
        return NeoForgeRegistries.ATTACHMENT_TYPES.getKey(type.get()).toString();
    }


    private record Spot(Vec3 pos, double radius, UUID player, boolean followed) {
    }

    private record StandHands(int tick, @Nullable UUID user, ItemStack mainHand, ItemStack offHand) {
    }

    private record FreshEntity(int tick, Vec3 pos, @Nullable UUID followedPlayer) {
    }



    public static void restoreOnLogin(ServerPlayer player) {
        MandomPendingRestores.PendingDataToRestore pendingDataToRestore = MandomPendingRestores.get(player.server).take(player.getUUID());
        if (pendingDataToRestore == null) return;
        ServerLevel level = player.server.getLevel(pendingDataToRestore.dimension());
        if (level == null) return;

        RewindContext context = get(level);
        context.restorePlayer(level, player, pendingDataToRestore.snapshot());
        context.clearRewindState();
    }

    public static void clearAll() {
        CONTEXTS.clear();
    }

    public static RewindContext get(ServerLevel level) {
        return CONTEXTS.computeIfAbsent(level.dimension(), key -> new RewindContext());
    }
}
