package com.bocrc.ripples_balls.jojoimpl.simple_navigation;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.Target;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.Set;

public class WalkNodeEvaluator2 extends NodeEvaluator2 {
    private final Long2ObjectMap<PathType> _pathTypeCache = new Long2ObjectOpenHashMap<>();
    private final Object2BooleanMap<AABB> _collisionCache = new Object2BooleanOpenHashMap<>();
    private final Node[] _reusableNeighbors = new Node[Direction.Plane.HORIZONTAL.length()];

    private static boolean doesBlockHavePartialCollision(PathType type) {
        return type == PathType.FENCE || type == PathType.DOOR_WOOD_CLOSED || type == PathType.DOOR_IRON_CLOSED;
    }

    public static double getFloorLevel(BlockGetter level, BlockPos pos) {
        BlockPos below = pos.below();
        VoxelShape shape = level.getBlockState(below).getCollisionShape(level, below);
        return below.getY() + (shape.isEmpty() ? 0 : shape.max(Direction.Axis.Y));
    }

    public static PathType checkNeighbourBlocks(PathfindingContext2 context, int x, int y, int z, PathType pathType) {
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                for (int k = -1; k <= 1; k++) {
                    if (i == 0 && k == 0) continue;

                    PathType type = context.getPathTypeFromState(x + i, y + j, z + k);
                    BlockState state = context.level.getBlockState(context.currentEvalPos);
                    PathType blockType = state.getAdjacentBlockPathType(context.level, context.currentEvalPos, null, type);
                    if (blockType != null) return blockType;
                    PathType fluidType = state.getFluidState().getAdjacentBlockPathType(context.level, context.currentEvalPos, null, type);
                    if (fluidType != null) return fluidType;

                    switch (type) {
                        case DAMAGE_OTHER:
                            return PathType.DANGER_OTHER;
                        case DAMAGE_FIRE, LAVA:
                            return PathType.DANGER_FIRE;
                        case WATER:
                            return PathType.WATER_BORDER;
                        case DAMAGE_CAUTIOUS:
                            return PathType.DAMAGE_CAUTIOUS;
                        default:
                    }
                }
            }
        }
        return pathType;
    }

    public static PathType getPathTypeFromState(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        PathType blockType = state.getBlockPathType(level, pos, null);
        if (blockType != null) return blockType;

        Block block = state.getBlock();
        if (state.isAir()) return PathType.OPEN;
        if (state.is(BlockTags.TRAPDOORS) || state.is(Blocks.LILY_PAD) || state.is(Blocks.BIG_DRIPLEAF))
            return PathType.TRAPDOOR;
        if (state.is(Blocks.POWDER_SNOW)) return PathType.POWDER_SNOW;
        if (state.is(Blocks.CACTUS) || state.is(Blocks.SWEET_BERRY_BUSH)) return PathType.DAMAGE_OTHER;
        if (state.is(Blocks.HONEY_BLOCK)) return PathType.STICKY_HONEY;
        if (state.is(Blocks.COCOA)) return PathType.COCOA;
        if (state.is(Blocks.WITHER_ROSE) || state.is(Blocks.POINTED_DRIPSTONE)) return PathType.DAMAGE_CAUTIOUS;

        FluidState fluid = state.getFluidState();
        PathType nonLoggableFluidType = fluid.getBlockPathType(level, pos, null, false);
        if (nonLoggableFluidType != null) return nonLoggableFluidType;
        if (fluid.is(FluidTags.LAVA)) return PathType.LAVA;
        if (isBurningBlock(state)) return PathType.DAMAGE_FIRE;
        if (block instanceof DoorBlock door) {
            if (state.getValue(DoorBlock.OPEN)) return PathType.DOOR_OPEN;
            return door.type().canOpenByHand() ? PathType.DOOR_WOOD_CLOSED : PathType.DOOR_IRON_CLOSED;
        }
        if (block instanceof BaseRailBlock) return PathType.RAIL;
        if (block instanceof LeavesBlock) return PathType.LEAVES;
        if (state.is(BlockTags.FENCES) || state.is(BlockTags.WALLS) || block instanceof FenceGateBlock && !state.getValue(FenceGateBlock.OPEN)) {
            return PathType.FENCE;
        }
        if (!state.isPathfindable(PathComputationType.LAND)) return PathType.BLOCKED;

        PathType loggableFluidType = fluid.getBlockPathType(level, pos, null, true);
        if (loggableFluidType != null) return loggableFluidType;
        return fluid.is(FluidTags.WATER) ? PathType.WATER : PathType.OPEN;
    }

    public static boolean isBurningBlock(BlockState state) {
        return state.is(BlockTags.FIRE)
                || state.is(Blocks.LAVA)
                || state.is(Blocks.MAGMA_BLOCK)
                || CampfireBlock.isLitCampfire(state)
                || state.is(Blocks.LAVA_CAULDRON);
    }

    @Override
    public void done() {
        _pathTypeCache.clear();
        _collisionCache.clear();
        super.done();
    }

    private boolean canStandOnFluid(FluidState fluid) {
        return entity instanceof LivingEntity living && living.canStandOnFluid(fluid);
    }

    @Override
    public Node getStart() {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int y = entity.getBlockY();
        BlockState state = currentContext.getBlockState(pos.set(entity.getX(), y, entity.getZ()));
        if (canStandOnFluid(state.getFluidState())) {
            while (canStandOnFluid(state.getFluidState())) {
                state = currentContext.getBlockState(pos.set(entity.getX(), ++y, entity.getZ()));
            }
            y--;
        } else if (canFloat && entity.isInWater()) {
            while (state.is(Blocks.WATER) || state.getFluidState() == Fluids.WATER.getSource(false)) {
                state = currentContext.getBlockState(pos.set(entity.getX(), ++y, entity.getZ()));
            }
            y--;
        } else if (entity.onGround()) {
            y = Mth.floor(entity.getY() + 0.5);
        } else {
            pos.set(entity.getX(), entity.getY() + 1, entity.getZ());
            while (pos.getY() > currentContext.level.getMinBuildHeight()) {
                y = pos.getY();
                pos.setY(pos.getY() - 1);
                BlockState below = currentContext.getBlockState(pos);
                if (!below.isAir() && !below.isPathfindable(PathComputationType.LAND)) break;
            }
        }

        BlockPos entityPos = entity.blockPosition();
        if (!canStartAt(pos.set(entityPos.getX(), y, entityPos.getZ()))) {
            AABB aabb = entity.getBoundingBox();
            if (canStartAt(pos.set(aabb.minX, y, aabb.minZ))
                    || canStartAt(pos.set(aabb.minX, y, aabb.maxZ))
                    || canStartAt(pos.set(aabb.maxX, y, aabb.minZ))
                    || canStartAt(pos.set(aabb.maxX, y, aabb.maxZ))) {
                return getStartNode(pos);
            }
        }
        return getStartNode(new BlockPos(entityPos.getX(), y, entityPos.getZ()));
    }

    protected Node getStartNode(BlockPos pos) {
        Node node = getNode(pos);
        node.type = getCachedPathType(node.x, node.y, node.z);
        node.costMalus = getPathfindingMalus(node.type);
        return node;
    }

    protected boolean canStartAt(BlockPos pos) {
        PathType type = getCachedPathType(pos.getX(), pos.getY(), pos.getZ());
        return type != PathType.OPEN && getPathfindingMalus(type) >= 0;
    }

    @Override
    public Target getTarget(double x, double y, double z) {
        return getTargetNodeAt(x, y, z);
    }

    @Override
    public int getNeighbors(Node[] outputArray, Node origin) {
        int count = 0;
        int stepUp = 0;
        PathType above = getCachedPathType(origin.x, origin.y + 1, origin.z);
        PathType here = getCachedPathType(origin.x, origin.y, origin.z);
        if (getPathfindingMalus(above) >= 0 && here != PathType.STICKY_HONEY) {
            stepUp = Mth.floor(Math.max(1, entity.maxUpStep()));
        }
        double floor = getFloorLevel(new BlockPos(origin.x, origin.y, origin.z));

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            Node node = findAcceptedNode(origin.x + direction.getStepX(), origin.y, origin.z + direction.getStepZ(), stepUp, floor, direction, here);
            _reusableNeighbors[direction.get2DDataValue()] = node;
            if (isNeighborValid(node, origin)) {
                outputArray[count++] = node;
            }
        }

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            Direction clockWise = direction.getClockWise();
            if (isDiagonalValid(origin, _reusableNeighbors[direction.get2DDataValue()], _reusableNeighbors[clockWise.get2DDataValue()])) {
                Node node = findAcceptedNode(
                        origin.x + direction.getStepX() + clockWise.getStepX(),
                        origin.y,
                        origin.z + direction.getStepZ() + clockWise.getStepZ(),
                        stepUp, floor, direction, here);
                if (isDiagonalValid(node)) {
                    outputArray[count++] = node;
                }
            }
        }
        return count;
    }

    protected boolean isNeighborValid(@Nullable Node neighbor, Node node) {
        return neighbor != null && !neighbor.closed && (neighbor.costMalus >= 0 || node.costMalus < 0);
    }

    protected boolean isDiagonalValid(Node root, @Nullable Node xNode, @Nullable Node zNode) {
        if (zNode == null || xNode == null || zNode.y > root.y || xNode.y > root.y) return false;
        if (xNode.type == PathType.WALKABLE_DOOR || zNode.type == PathType.WALKABLE_DOOR) return false;
        boolean fences = zNode.type == PathType.FENCE && xNode.type == PathType.FENCE && entity.getBbWidth() < 0.5;
        return (zNode.y < root.y || zNode.costMalus >= 0 || fences) && (xNode.y < root.y || xNode.costMalus >= 0 || fences);
    }

    protected boolean isDiagonalValid(@Nullable Node node) {
        return node != null && !node.closed && node.type != PathType.WALKABLE_DOOR && node.costMalus >= 0;
    }

    private boolean canReachWithoutCollision(Node node) {
        AABB aabb = entity.getBoundingBox();
        Vec3 move = new Vec3(
                node.x - entity.getX() + aabb.getXsize() / 2,
                node.y - entity.getY() + aabb.getYsize() / 2,
                node.z - entity.getZ() + aabb.getZsize() / 2);
        int steps = Mth.ceil(move.length() / aabb.getSize());
        move = move.scale(1F / steps);
        for (int i = 1; i <= steps; i++) {
            aabb = aabb.move(move);
            if (hasCollisions(aabb)) return false;
        }
        return true;
    }

    protected double getFloorLevel(BlockPos pos) {
        BlockGetter level = currentContext.level;
        return (canFloat || isAmphibious()) && level.getFluidState(pos).is(FluidTags.WATER)
                ? pos.getY() + 0.5
                : getFloorLevel(level, pos);
    }

    protected boolean isAmphibious() {
        return false;
    }

    @Nullable
    protected Node findAcceptedNode(int x, int y, int z, int verticalDeltaLimit, double nodeFloorLevel, Direction direction, PathType originType) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        if (getFloorLevel(pos.set(x, y, z)) - nodeFloorLevel > Math.max(1.125, entity.maxUpStep())) return null;

        Node node = null;
        PathType type = getCachedPathType(x, y, z);
        float malus = getPathfindingMalus(type);
        if (malus >= 0) {
            node = getNodeAndUpdateCostToMax(x, y, z, type, malus);
        }
        if (doesBlockHavePartialCollision(originType) && node != null && node.costMalus >= 0 && !canReachWithoutCollision(node)) {
            node = null;
        }
        if (type == PathType.WALKABLE || isAmphibious() && type == PathType.WATER) return node;

        if ((node == null || node.costMalus < 0)
                && verticalDeltaLimit > 0
                && (type != PathType.FENCE || canWalkOverFences)
                && type != PathType.UNPASSABLE_RAIL
                && type != PathType.TRAPDOOR
                && type != PathType.POWDER_SNOW) {
            return tryJumpOn(x, y, z, verticalDeltaLimit, nodeFloorLevel, direction, originType, pos);
        }
        if (!isAmphibious() && type == PathType.WATER && !canFloat) {
            return tryFindFirstNonWaterBelow(x, y, z, node);
        }
        if (type == PathType.OPEN) {
            return tryFindFirstGroundNodeBelow(x, y, z);
        }
        if (doesBlockHavePartialCollision(type) && node == null) {
            return getClosedNode(x, y, z, type);
        }
        return node;
    }

    private Node getNodeAndUpdateCostToMax(int x, int y, int z, PathType type, float malus) {
        Node node = getNode(x, y, z);
        node.type = type;
        node.costMalus = Math.max(node.costMalus, malus);
        return node;
    }

    private Node getBlockedNode(int x, int y, int z) {
        Node node = getNode(x, y, z);
        node.type = PathType.BLOCKED;
        node.costMalus = -1;
        return node;
    }

    private Node getClosedNode(int x, int y, int z, PathType type) {
        Node node = getNode(x, y, z);
        node.closed = true;
        node.type = type;
        node.costMalus = type.getMalus();
        return node;
    }

    @Nullable
    private Node tryJumpOn(int x, int y, int z, int verticalDeltaLimit, double nodeFloorLevel, Direction direction, PathType originType, BlockPos.MutableBlockPos pos) {
        Node node = findAcceptedNode(x, y + 1, z, verticalDeltaLimit - 1, nodeFloorLevel, direction, originType);
        if (node == null) return null;
        if (entity.getBbWidth() >= 1 || node.type != PathType.OPEN && node.type != PathType.WALKABLE) return node;

        double centerX = x - direction.getStepX() + 0.5;
        double centerZ = z - direction.getStepZ() + 0.5;
        double halfWidth = entity.getBbWidth() / 2;
        AABB aabb = new AABB(
                centerX - halfWidth,
                getFloorLevel(pos.set(centerX, y + 1, centerZ)) + 0.001,
                centerZ - halfWidth,
                centerX + halfWidth,
                entity.getBbHeight() + getFloorLevel(pos.set(node.x, node.y, node.z)) - 0.002,
                centerZ + halfWidth);
        return hasCollisions(aabb) ? null : node;
    }

    @Nullable
    private Node tryFindFirstNonWaterBelow(int x, int y, int z, @Nullable Node node) {
        for (y--; y > entity.level().getMinBuildHeight(); y--) {
            PathType type = getCachedPathType(x, y, z);
            if (type != PathType.WATER) return node;
            node = getNodeAndUpdateCostToMax(x, y, z, type, getPathfindingMalus(type));
        }
        return node;
    }

    private Node tryFindFirstGroundNodeBelow(int x, int y, int z) {
        for (int i = y - 1; i >= entity.level().getMinBuildHeight(); i--) {
            if (y - i > entity.getMaxFallDistance()) return getBlockedNode(x, i, z);

            PathType type = getCachedPathType(x, i, z);
            if (type != PathType.OPEN) {
                float malus = getPathfindingMalus(type);
                return malus >= 0 ? getNodeAndUpdateCostToMax(x, i, z, type, malus) : getBlockedNode(x, i, z);
            }
        }
        return getBlockedNode(x, y, z);
    }

    private boolean hasCollisions(AABB aabb) {
        return _collisionCache.computeIfAbsent(aabb, __ -> !currentContext.level.noCollision(entity, aabb));
    }

    protected PathType getCachedPathType(int x, int y, int z) {
        return _pathTypeCache.computeIfAbsent(BlockPos.asLong(x, y, z), __ -> getPathTypeOfEntity(currentContext, x, y, z));
    }

    @Override
    public PathType getPathTypeOfEntity(PathfindingContext2 context, int x, int y, int z) {
        Set<PathType> types = getPathTypeWithinEntityBB(context, x, y, z);
        if (types.contains(PathType.FENCE)) return PathType.FENCE;
        if (types.contains(PathType.UNPASSABLE_RAIL)) return PathType.UNPASSABLE_RAIL;

        PathType worst = PathType.BLOCKED;
        for (PathType type : types) {
            if (getPathfindingMalus(type) < 0) return type;
            if (getPathfindingMalus(type) >= getPathfindingMalus(worst)) {
                worst = type;
            }
        }
        return entityWidth <= 1 && worst != PathType.OPEN && getPathfindingMalus(worst) == 0 && getPathType(context, x, y, z) == PathType.OPEN
                ? PathType.OPEN : worst;
    }

    public Set<PathType> getPathTypeWithinEntityBB(PathfindingContext2 context, int x, int y, int z) {
        EnumSet<PathType> types = EnumSet.noneOf(PathType.class);
        BlockPos entityPos = entity.blockPosition();
        for (int i = 0; i < entityWidth; i++) {
            for (int j = 0; j < entityHeight; j++) {
                for (int k = 0; k < entityDepth; k++) {
                    PathType type = getPathType(context, x + i, y + j, z + k);
                    if (type == PathType.DOOR_WOOD_CLOSED && canOpenDoors && canPassDoors) {
                        type = PathType.WALKABLE_DOOR;
                    }
                    if (type == PathType.DOOR_OPEN && !canPassDoors) {
                        type = PathType.BLOCKED;
                    }
                    if (type == PathType.RAIL
                            && getPathType(context, entityPos.getX(), entityPos.getY(), entityPos.getZ()) != PathType.RAIL
                            && getPathType(context, entityPos.getX(), entityPos.getY() - 1, entityPos.getZ()) != PathType.RAIL) {
                        type = PathType.UNPASSABLE_RAIL;
                    }
                    types.add(type);
                }
            }
        }
        return types;
    }

    @Override
    public PathType getPathType(PathfindingContext2 context, int x, int y, int z) {
        PathType type = context.getPathTypeFromState(x, y, z);
        if (type != PathType.OPEN || y < context.level.getMinBuildHeight() + 1) return type;

        return switch (context.getPathTypeFromState(x, y - 1, z)) {
            case OPEN, WATER, LAVA, WALKABLE -> PathType.OPEN;
            case DAMAGE_FIRE -> PathType.DAMAGE_FIRE;
            case DAMAGE_OTHER -> PathType.DAMAGE_OTHER;
            case STICKY_HONEY -> PathType.STICKY_HONEY;
            case POWDER_SNOW -> PathType.DANGER_POWDER_SNOW;
            case DAMAGE_CAUTIOUS -> PathType.DAMAGE_CAUTIOUS;
            case TRAPDOOR -> PathType.DANGER_TRAPDOOR;
            default -> checkNeighbourBlocks(context, x, y, z, PathType.WALKABLE);
        };
    }
}
