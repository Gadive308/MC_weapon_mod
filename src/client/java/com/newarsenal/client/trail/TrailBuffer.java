package com.newarsenal.client.trail;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

public class TrailBuffer implements Iterable<Vec3> {
    private static final double EPSILON = 1.0E-6;

    private final Deque<TrailPoint> points = new ArrayDeque<>();
    private final int maxSize;

    public TrailBuffer(int maxSize) {
        this.maxSize = Math.max(1, maxSize);
    }

    public void write(Vec3 position) {
        if (position == null) return;
        points.addFirst(new TrailPoint(position, 0));
        while (points.size() > getHardLimit()) {
            points.removeLast();
        }
    }

    public void clear() {
        points.clear();
    }

    public int size() {
        return points.size();
    }

    public boolean isEmpty() {
        return points.isEmpty();
    }

    public void removeLast() {
        if (!points.isEmpty()) {
            points.removeLast();
        }
    }

    public int getHardLimit() {
        return Math.max(8, maxSize * 8);
    }

    @Override
    public Iterator<Vec3> iterator() {
        var delegate = points.iterator();
        return new Iterator<>() {
            @Override
            public boolean hasNext() {
                return delegate.hasNext();
            }

            @Override
            public Vec3 next() {
                return delegate.next().position;
            }
        };
    }

    public void tick(TrailProvider provider, float partialTick) {
        var level = provider.entity.level();
        if (level == null) {
            clear();
            return;
        }

        var now = level.getGameTime() + partialTick;

        for (var point : points) {
            point.ageTicks += 1.0;
        }

        if (provider.isTrailAlive() && provider.isTrailGrowing()) {
            var currentPos = provider.getTrailPosition(partialTick);
            var head = points.peekFirst();

            if (head == null) {
                write(currentPos);
            } else {
                var minDistance = Math.max(EPSILON, provider.getTrailSampleMinDistance());
                var minDistanceSqr = minDistance * minDistance;

                if (head.position.distanceToSqr(currentPos) >= minDistanceSqr) {
                    write(currentPos);
                } else {
                    head.position = currentPos;
                    head.ageTicks = 0;
                }
            }
        }

        var maxAge = provider.getTrailLifetimeTicks();
        while (!points.isEmpty() && points.peekLast().ageTicks > maxAge) {
            points.removeLast();
        }

        while (points.size() > getHardLimit()) {
            points.removeLast();
        }
    }

    private static class TrailPoint {
        private Vec3 position;
        private double ageTicks;

        private TrailPoint(Vec3 position, double ageTicks) {
            this.position = position;
            this.ageTicks = ageTicks;
        }
    }
}
