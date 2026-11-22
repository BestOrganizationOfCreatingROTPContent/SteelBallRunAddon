package com.bocrc.ripples_balls.jojoimpl.simple_navigation;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import net.minecraft.core.BlockPos;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.metrics.MetricCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.BinaryHeap;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.Target;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PathFinder2 {
    public final NodeEvaluator2 nodeEvaluator;
    private final Node[] _neighbors = new Node[32];
    private final BinaryHeap _openSet = new BinaryHeap();

    public PathFinder2(NodeEvaluator2 nodeEvaluator) {
        this.nodeEvaluator = nodeEvaluator;
    }

    @Nullable
    public Path findPath(PathNavigationRegion region, Entity entity, Set<BlockPos> targetPositions, float maxRange, int accuracy, float searchDepthMultiplier) {
        nodeEvaluator.prepare(region, entity);
        Node start = nodeEvaluator.getStart();
        if (start == null) {
            nodeEvaluator.done();
            return null;
        }
        Map<Target, BlockPos> targets = targetPositions.stream().collect(Collectors.toMap(
                pos -> nodeEvaluator.getTarget(pos.getX(), pos.getY(), pos.getZ()),
                Function.identity()));
        int maxVisitedNodes = (int) (maxRange * 16 * searchDepthMultiplier);
        Path path = findPath(region.getProfiler(), start, targets, maxRange, accuracy, maxVisitedNodes);
        nodeEvaluator.done();
        return path;
    }

    @Nullable
    private Path findPath(ProfilerFiller profiler, Node start, Map<Target, BlockPos> targetPos, float maxRange, int accuracy, int maxVisitedNodes) {
        profiler.push("find_path");
        profiler.markForCharting(MetricCategory.PATH_FINDING);
        Set<Target> targets = targetPos.keySet();
        start.g = 0;
        start.h = getBestH(start, targets);
        start.f = start.h;
        _openSet.clear();
        _openSet.insert(start);
        int visited = 0;
        Set<Target> reached = Sets.newHashSetWithExpectedSize(targets.size());

        while (!_openSet.isEmpty() && ++visited < maxVisitedNodes) {
            Node node = _openSet.pop();
            node.closed = true;

            for (Target target : targets) {
                if (node.distanceManhattan(target) <= accuracy) {
                    target.setReached();
                    reached.add(target);
                }
            }
            if (!reached.isEmpty()) break;
            if (node.distanceTo(start) >= maxRange) continue;

            int count = nodeEvaluator.getNeighbors(_neighbors, node);
            for (int i = 0; i < count; i++) {
                Node neighbor = _neighbors[i];
                float distance = node.distanceTo(neighbor);
                neighbor.walkedDistance = node.walkedDistance + distance;
                float g = node.g + distance + neighbor.costMalus;
                if (neighbor.walkedDistance < maxRange && (!neighbor.inOpenSet() || g < neighbor.g)) {
                    neighbor.cameFrom = node;
                    neighbor.g = g;
                    neighbor.h = getBestH(neighbor, targets) * 1.5F;
                    if (neighbor.inOpenSet()) {
                        _openSet.changeCost(neighbor, neighbor.g + neighbor.h);
                    } else {
                        neighbor.f = neighbor.g + neighbor.h;
                        _openSet.insert(neighbor);
                    }
                }
            }
        }

        Path path = !reached.isEmpty()
                ? reached.stream()
                .map(target -> reconstructPath(target.getBestNode(), targetPos.get(target), true))
                .min(Comparator.comparingInt(Path::getNodeCount)).orElse(null)
                : targets.stream()
                .map(target -> reconstructPath(target.getBestNode(), targetPos.get(target), false))
                .min(Comparator.comparingDouble(Path::getDistToTarget).thenComparingInt(Path::getNodeCount)).orElse(null);
        profiler.pop();
        return path;
    }

    private float getBestH(Node node, Set<Target> targets) {
        float best = Float.MAX_VALUE;
        for (Target target : targets) {
            float h = node.distanceTo(target);
            target.updateBest(h, node);
            best = Math.min(h, best);
        }
        return best;
    }

    private Path reconstructPath(Node point, BlockPos targetPos, boolean reachesTarget) {
        List<Node> nodes = Lists.newArrayList(point);
        Node node = point;
        while (node.cameFrom != null) {
            node = node.cameFrom;
            nodes.add(0, node);
        }
        return new Path(nodes, targetPos, reachesTarget);
    }
}
