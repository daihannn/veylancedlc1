package ru.veylance.client.util;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public final class WaypointProgressTracker {
    private static final int PLANNER_BUDGET = 4000;
    private final CollisionPathPlanner planner;
    private final MillisTimer progressTimer;
    private Object target;
    private double bestDistance;

    public WaypointProgressTracker() {
        this.planner = new CollisionPathPlanner(true, 4000);
        this.progressTimer = new MillisTimer();
        this.bestDistance = Double.POSITIVE_INFINITY;
    }

    public void reset() {
        resetImpl(this);
    }

    public Vec3 waypoint(LocalPlayer player, Vec3 target) {
        return (Vec3)waypointImpl(this, player, target);
    }

    public boolean stalled(long timeoutMillis) {
        return stalledImpl(this, timeoutMillis);
    }

    public void replan() {
        replanImpl(this);
    }

    public static void replanImpl(Object instance) {
        CollisionPathPlanner.resetImpl(((WaypointProgressTracker)instance).planner);
    }

    public static void resetImpl(Object instance) {
        CollisionPathPlanner.resetImpl(((WaypointProgressTracker)instance).planner);
        ((WaypointProgressTracker)instance).target = null;
        double bestDistance = Double.POSITIVE_INFINITY;
        ((WaypointProgressTracker)instance).bestDistance = bestDistance;
    }

    public static boolean stalledImpl(Object instance, long timeoutMillis) {
        return ((WaypointProgressTracker)instance).target != null
            && MillisTimer.hasElapsedImpl(((WaypointProgressTracker)instance).progressTimer, timeoutMillis);
    }

    public static Object waypointImpl(Object instance, Object player, Object obj) {
        label41: {
            if (((WaypointProgressTracker)instance).target != null) {
                double obj2 = ((Vec3)((WaypointProgressTracker)instance).target).distanceToSqr((Vec3)obj);
                int i = obj2 != 4.0 ? (!Double.isNaN(obj2) && !Double.isNaN(4.0) ? Double.compare(obj2, 4.0) : -1) : 0;
                if (i <= 0) {
                    break label41;
                }
            }

            CollisionPathPlanner.resetImpl(((WaypointProgressTracker)instance).planner);
            ((WaypointProgressTracker)instance).target = obj;
            double bestDistance = Double.POSITIVE_INFINITY;
            ((WaypointProgressTracker)instance).bestDistance = bestDistance;
            MillisTimer.resetImpl(((WaypointProgressTracker)instance).progressTimer);
        }

        double bestDistance2 = ((LocalPlayer)player).position().distanceTo((Vec3)obj);
        double d = ((WaypointProgressTracker)instance).bestDistance - 0.5;
        int i2 = bestDistance2 != d ? (!Double.isNaN(bestDistance2) && !Double.isNaN(d) ? Double.compare(bestDistance2, d) : 1) : 0;
        if (i2 < 0) {
            ((WaypointProgressTracker)instance).bestDistance = bestDistance2;
            MillisTimer.resetImpl(((WaypointProgressTracker)instance).progressTimer);
        }

        return CollisionPathPlanner.aimImpl(((WaypointProgressTracker)instance).planner, player, obj);
    }
}
