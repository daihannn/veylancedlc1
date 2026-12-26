package ru.veylance.client.util;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public final class WardenPathFallback {
    private static final int STATIONARY_TICKS = 10;
    private static final double DIRECT_CHECK_DISTANCE = 24.0;
    private final CollisionPathPlanner planner;
    private final MillisTimer progressTimer;
    private Object requestedTarget;
    private Object plannerTarget;
    private Object lastPosition;
    private double bestDistance;
    private int stationaryTicks;

    public WardenPathFallback() {
        this.planner = new CollisionPathPlanner();
        this.progressTimer = new MillisTimer();
    }

    public void reset() {
        resetImpl(this);
    }

    public void pause() {
        pauseImpl(this);
    }

    public boolean hasTimedOut() {
        return hasTimedOutImpl(this);
    }

    public void resetProgressTimer() {
        resetProgressTimerImpl(this);
    }

    public double speed(double requestedSpeed) {
        return speedImpl(this, requestedSpeed);
    }

    public Vec3 aim(LocalPlayer player, Vec3 directTarget, Vec3 requestedTarget, boolean unusedFlag, boolean allowNearDirectTarget) {
        return (Vec3)aimImpl(this, player, directTarget, requestedTarget, unusedFlag, allowNearDirectTarget);
    }

    public static void pauseImpl(Object instance) {
        ((WardenPathFallback)instance).lastPosition = null;
        ((WardenPathFallback)instance).stationaryTicks = 0;
    }

    public static void resetImpl(Object instance) {
        CollisionPathPlanner.resetImpl(((WardenPathFallback)instance).planner);
        ((WardenPathFallback)instance).requestedTarget = null;
        pauseImpl(instance);
    }

    public static double speedImpl(Object instance, double requestedSpeed) {
        return requestedSpeed;
    }

    public static boolean hasTimedOutImpl(Object instance) {
        return ((WardenPathFallback)instance).requestedTarget != null && MillisTimer.hasElapsedImpl(((WardenPathFallback)instance).progressTimer, 8000L);
    }

    public static void resetProgressTimerImpl(Object instance) {
        MillisTimer.resetImpl(((WardenPathFallback)instance).progressTimer);
    }

    public static Object aimImpl(Object instance, Object player, Object directTarget, Object obj, boolean unusedFlag, boolean allowNearDirectTarget) {
        boolean obj2;
        Object plannerTarget;
        Vec3 lastPosition;
        plannerTarget = directTarget;
        obj2 = allowNearDirectTarget;
        lastPosition = ((LocalPlayer)player).position();
        Object requestedTarget = ((WardenPathFallback)instance).requestedTarget;
        label167:
        if (requestedTarget != null) {
            double obj3 = ((Vec3)((WardenPathFallback)instance).requestedTarget).distanceToSqr((Vec3)obj);
            int i = obj3 != 16.0 ? (!Double.isNaN(obj3) && !Double.isNaN(16.0) ? Double.compare(obj3, 16.0) : -1) : 0;
            if (i <= 0) {
                Object plannerTarget2 = ((WardenPathFallback)instance).plannerTarget;
                double d = lastPosition.distanceToSqr((Vec3)plannerTarget2);
                int i2 = d != 0.01 ? (!Double.isNaN(d) && !Double.isNaN(0.01) ? Double.compare(d, 0.01) : 1) : 0;
                if (i2 >= 0) {
                    break label167;
                }
            }

            CollisionPathPlanner.resetImpl(((WardenPathFallback)instance).planner);
            ((WardenPathFallback)instance).requestedTarget = null;
            pauseImpl(instance);
        }

        if (((WardenPathFallback)instance).requestedTarget == null) {
            if (obj2) {
                double obj4 = lastPosition.distanceToSqr((Vec3)directTarget);
                int i3 = obj4 != 1.0 ? (!Double.isNaN(obj4) && !Double.isNaN(1.0) ? Double.compare(obj4, 1.0) : 1) : 0;
                if (i3 < 0) {
                    pauseImpl(instance);
                    return directTarget;
                }
            }

            boolean obj6;
            int stationaryTicks;
            label127: {
                double obj5 = lastPosition.distanceToSqr((Vec3)directTarget);
                int i4 = obj5 != 0.0025 ? (!Double.isNaN(obj5) && !Double.isNaN(0.0025) ? Double.compare(obj5, 0.0025) : -1) : 0;
                obj6 = i4 > 0;
                if (obj6 && ((WardenPathFallback)instance).lastPosition != null) {
                    Object lastPosition2 = ((WardenPathFallback)instance).lastPosition;
                    double d2 = lastPosition.distanceToSqr((Vec3)lastPosition2);
                    int i5 = d2 != 4.0E-4 ? (!Double.isNaN(d2) && !Double.isNaN(4.0E-4) ? Double.compare(d2, 4.0E-4) : 1) : 0;
                    if (i5 < 0) {
                        stationaryTicks = ((WardenPathFallback)instance).stationaryTicks + 1;
                        break label127;
                    }
                }

                stationaryTicks = 0;
            }

            ((WardenPathFallback)instance).stationaryTicks = stationaryTicks;
            ((WardenPathFallback)instance).lastPosition = lastPosition;
            if (!obj6) {
                return directTarget;
            }

            if (((WardenPathFallback)instance).stationaryTicks < 10) {
                Object directCheckTargetResult = directCheckTargetImpl(lastPosition, directTarget);
                if (CollisionPathPlanner.clear((LocalPlayer)player, lastPosition, (Vec3)directCheckTargetResult)) {
                    return directTarget;
                }
            }

            label104: {
                CollisionPathPlanner.resetImpl(((WardenPathFallback)instance).planner);
                ((WardenPathFallback)instance).requestedTarget = obj;
                double y = ((Vec3)directTarget).y;
                double y2 = lastPosition.y;
                double d3 = y - y2;
                int i6 = d3 != 2.0 ? (!Double.isNaN(d3) && !Double.isNaN(2.0) ? Double.compare(d3, 2.0) : -1) : 0;
                if (i6 > 0) {
                    double x = ((Vec3)directTarget).x;
                    double x2 = lastPosition.x;
                    double d4 = x - x2;
                    double z = ((Vec3)directTarget).z;
                    double z2 = lastPosition.z;
                    double d5 = z - z2;
                    double d6 = Math.hypot(d4, d5);
                    int i7 = d6 != 1.0E-6 ? (!Double.isNaN(d6) && !Double.isNaN(1.0E-6) ? Double.compare(d6, 1.0E-6) : 1) : 0;
                    if (i7 < 0) {
                        break label104;
                    }
                }

                plannerTarget = obj;
            }

            ((WardenPathFallback)instance).plannerTarget = plannerTarget;
            double positiveInfinity = Double.POSITIVE_INFINITY;
            ((WardenPathFallback)instance).bestDistance = positiveInfinity;
            MillisTimer.resetImpl(((WardenPathFallback)instance).progressTimer);
            ((WardenPathFallback)instance).stationaryTicks = 0;
        }

        Object plannerTarget3 = ((WardenPathFallback)instance).plannerTarget;
        double bestDistance = lastPosition.distanceTo((Vec3)plannerTarget3);
        double d7 = ((WardenPathFallback)instance).bestDistance - 0.5;
        int i8 = bestDistance != d7 ? (!Double.isNaN(bestDistance) && !Double.isNaN(d7) ? Double.compare(bestDistance, d7) : 1) : 0;
        if (i8 < 0) {
            ((WardenPathFallback)instance).bestDistance = bestDistance;
            MillisTimer.resetImpl(((WardenPathFallback)instance).progressTimer);
        }

        CollisionPathPlanner planner = ((WardenPathFallback)instance).planner;
        Object plannerTarget4 = ((WardenPathFallback)instance).plannerTarget;
        return CollisionPathPlanner.aimImpl(planner, player, plannerTarget4);
    }

    public static Object directCheckTargetImpl(Object from, Object target) {
        Object obj = target;
        Vec3 vec = ((Vec3)target).subtract((Vec3)from);
        double d = vec.length();
        int i = d != 24.0 ? (!Double.isNaN(d) && !Double.isNaN(24.0) ? Double.compare(d, 24.0) : -1) : 0;
        if (i > 0) {
            double obj2 = 24.0 / d;
            Vec3 vec2 = vec.scale(obj2);
            obj = ((Vec3)from).add(vec2);
        }

        return obj;
    }
}
