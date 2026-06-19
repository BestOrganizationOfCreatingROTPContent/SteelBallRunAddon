package com.bocrc.ripples_balls.jojoimpl.stands.mandom.data;

import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

public class EntityTimeline {
    private final Deque<EntitySnapshot> snapshots = new ArrayDeque<>();

    public void recordSnapshot(EntitySnapshot snapshot, int minTick) {
        EntitySnapshot lastSnapshot = snapshots.peekLast();
        if (lastSnapshot != null
                && lastSnapshot.tick() == snapshot.tick()
                && lastSnapshot.removed() == snapshot.removed()) {
            snapshots.removeLast();
        }

        snapshots.addLast(snapshot);
        prune(minTick);
    }

    @Nullable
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

    public boolean hasSnapshotInRange(Vec3 center, double radiusSqr) {
        for (EntitySnapshot snapshot : snapshots) {
            if (snapshot.position().distanceToSqr(center) <= radiusSqr) {
                return true;
            }
        }
        return false;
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

    public boolean isEmpty() {
        return snapshots.isEmpty();
    }

    public int oldestTick() {
        EntitySnapshot first = snapshots.peekFirst();
        return first == null ? 0 : first.tick();
    }
}
