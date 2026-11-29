package com.bocrc.ripples_balls.jojoimpl.stands.mandom.data;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;

public class EntityTimeline {
    public final Deque<EntitySnapshot> snapshots = new ArrayDeque<>();

    public void recordSnapshot(EntitySnapshot snapshot, int minTick) {
        if (snapshots.peekLast() != null
                && snapshots.peekLast().tick() == snapshot.tick()
                && snapshots.peekLast().removed() == snapshot.removed()) {
            snapshots.removeLast();
        }

        snapshots.addLast(snapshot);
        prune(minTick);
    }


    public EntitySnapshot snapshotAtOrBefore(int tick) {
        Iterator<EntitySnapshot> descending = snapshots.descendingIterator();
        while (descending.hasNext()) {
            EntitySnapshot snapshot = descending.next();
            if (snapshot.tick() <= tick) {
                return snapshot;
            }
        }
        return null;
    }

    public EntitySnapshot snapshotAtOrBeforeOrFirst(int tick) {
        return snapshotAtOrBefore(tick) != null ? snapshotAtOrBefore(tick) : snapshots.peekFirst();
    }

    public EntitySnapshot restorePoint(int tick, int maxGap) {
        EntitySnapshot point = snapshotAtOrBeforeOrFirst(tick);
        if (point == null) return null;

        EntitySnapshot previous = null;
        for (EntitySnapshot snapshot : snapshots) {
            if (snapshot.tick() > point.tick() && (snapshot.leftDimension()
                    || previous != null && snapshot.tick() - previous.tick() > maxGap && !previous.loggedOut())) {
                point = snapshot;
            }
            previous = snapshot;
        }
        return point;
    }


    public boolean hasSnapshotSince(int tick, Predicate<Vec3> where) {
        for (EntitySnapshot snapshot : snapshots) {
            if (snapshot.tick() >= tick && where.test(snapshot.position())) {
                return true;
            }
        }
        return false;
    }

    public List<Vec3> positionsSince(int tick) {
        List<Vec3> positions = new ArrayList<>();
        for (EntitySnapshot snapshot : snapshots) {
            if (snapshot.tick() >= tick) {
                positions.add(snapshot.position());
            }
        }
        return positions;
    }

    public void discardSnapshotsAfter(int tick) {
        while (!snapshots.isEmpty() && snapshots.peekLast().tick() > tick) {
            snapshots.removeLast();
        }
    }

    public void prune(int minTick) {
        while (!snapshots.isEmpty() && snapshots.peekFirst().tick() < minTick) {
            snapshots.removeFirst();
        }
    }

}
