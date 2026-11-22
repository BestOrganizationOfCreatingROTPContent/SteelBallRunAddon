package com.bocrc.ripples_balls.jojoimpl.simple_navigation;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2FloatMap;
import it.unimi.dsi.fastutil.objects.Reference2FloatOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.Target;

public abstract class NodeEvaluator2 {
    public final Reference2FloatMap<PathType> pathfindingMalus = new Reference2FloatOpenHashMap<>();
    protected final Int2ObjectMap<Node> nodes = new Int2ObjectOpenHashMap<>();
    public boolean canPassDoors;
    public boolean canOpenDoors;
    public boolean canFloat;
    public boolean canWalkOverFences;
    protected PathfindingContext2 currentContext;
    protected Entity entity;
    protected int entityWidth;
    protected int entityHeight;
    protected int entityDepth;

    public NodeEvaluator2() {
        pathfindingMalus.put(PathType.DANGER_FIRE, 16);
        pathfindingMalus.put(PathType.DAMAGE_FIRE, -1);
    }

    public void prepare(PathNavigationRegion level, Entity entity) {
        this.currentContext = new PathfindingContext2(level, entity);
        this.entity = entity;
        this.nodes.clear();
        this.entityWidth = Mth.floor(entity.getBbWidth() + 1);
        this.entityHeight = Mth.floor(entity.getBbHeight() + 1);
        this.entityDepth = Mth.floor(entity.getBbWidth() + 1);
    }

    public void done() {
        this.currentContext = null;
        this.entity = null;
    }

    public float getPathfindingMalus(PathType type) {
        return pathfindingMalus.getOrDefault(type, type.getMalus());
    }

    protected Node getNode(BlockPos pos) {
        return getNode(pos.getX(), pos.getY(), pos.getZ());
    }

    protected Node getNode(int x, int y, int z) {
        return nodes.computeIfAbsent(Node.createHash(x, y, z), __ -> new Node(x, y, z));
    }

    public abstract Node getStart();

    public abstract Target getTarget(double x, double y, double z);

    protected Target getTargetNodeAt(double x, double y, double z) {
        return new Target(getNode(Mth.floor(x), Mth.floor(y), Mth.floor(z)));
    }

    public abstract int getNeighbors(Node[] outputArray, Node node);

    public abstract PathType getPathTypeOfEntity(PathfindingContext2 context, int x, int y, int z);

    public abstract PathType getPathType(PathfindingContext2 context, int x, int y, int z);

    public PathType getPathType(Entity entity, BlockPos pos) {
        return getPathType(new PathfindingContext2(entity.level(), entity), pos.getX(), pos.getY(), pos.getZ());
    }
}
