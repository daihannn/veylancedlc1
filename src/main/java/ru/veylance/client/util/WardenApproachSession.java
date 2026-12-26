package ru.veylance.client.util;

import java.util.List;
import net.minecraft.world.phys.Vec3;

public final class WardenApproachSession {
    private final WardenChestRoute route;
    private Vec3 waitPosition;
    private Vec3 approachPosition;
    private final int anarchy;
    private boolean atWaitPosition;
    private boolean approachReleased;
    private Object path;
    private int pathIndex;
    private boolean pathPrepared;

    public List path() {
        return (List)pathImpl(this);
    }

    public boolean isPathPrepared() {
        return isPathPreparedImpl(this);
    }

    public void setWaitPositionAndPath(Vec3 position, List path) {
        setWaitPositionAndPathImpl(this, position, path);
    }

    public void clearPath() {
        clearPathImpl(this);
    }

    public void setPath(List path) {
        setPathImpl(this, path);
    }

    public Vec3 pathWaypoint(Vec3 position) {
        return (Vec3)pathWaypointImpl(this, position);
    }

    public WardenApproachSession(WardenChestRoute route, int anarchy, Vec3 waitPosition, Vec3 approachPosition) {
        this.route = route;
        this.anarchy = anarchy;
        this.waitPosition = waitPosition;
        this.approachPosition = approachPosition;
    }

    public WardenApproachSession(WardenChestRoute route, int anarchy, Vec3 approachPosition) {
        this(route, anarchy, new Vec3(approachPosition.x, -25.0, approachPosition.z), approachPosition);
    }

    public boolean matches(Vec3 chest, int anarchy) {
        return matchesImpl(this, chest, anarchy);
    }

    public boolean waiting() {
        return waitingImpl(this);
    }

    public boolean isApproachReleased() {
        return isApproachReleasedImpl(this);
    }

    public void releaseApproach() {
        Object instance = this;
        ((WardenApproachSession)instance).atWaitPosition = true;
        ((WardenApproachSession)instance).approachReleased = true;
        }

    public Vec3 waitPosition() {
        return (Vec3)waitPositionImpl(this);
    }

    public Vec3 approachPosition() {
        return (Vec3)approachPositionImpl(this);
    }

    public void updatePositions(Vec3 waitPosition, Vec3 approachPosition) {
        updatePositionsImpl(this, waitPosition, approachPosition);
    }

    public Vec3 target(Vec3 position, double secondsUntilOpening, double releaseThresholdSeconds) {
        return (Vec3)targetImpl(this, position, secondsUntilOpening, releaseThresholdSeconds);
    }

    public static boolean waitingImpl(Object instance) {
        return ((WardenApproachSession)instance).atWaitPosition && !((WardenApproachSession)instance).approachReleased;
    }

    public static boolean isApproachReleasedImpl(Object instance) {
        return ((WardenApproachSession)instance).approachReleased;
    }

    public static Object pathImpl(Object instance) {
        return ((WardenApproachSession)instance).path;
    }

    public static Object targetImpl(Object instance, Object position, double secondsUntilOpening, double releaseThresholdSeconds) {
        if (!((WardenApproachSession)instance).atWaitPosition) {
            Vec3 waitPosition = ((WardenApproachSession)instance).waitPosition;
            double d = ((Vec3)position).distanceToSqr(waitPosition);
            int i = d != 0.01 ? (!Double.isNaN(d) && !Double.isNaN(0.01) ? Double.compare(d, 0.01) : -1) : 0;
            if (i > 0) {
                return ((WardenApproachSession)instance).waitPosition;
            }

            ((WardenApproachSession)instance).atWaitPosition = true;
        }

        if (!((WardenApproachSession)instance).approachReleased) {
            int obj = secondsUntilOpening != releaseThresholdSeconds
                ? (
                    !Double.isNaN(secondsUntilOpening) && !Double.isNaN(releaseThresholdSeconds)
                        ? Double.compare(secondsUntilOpening, releaseThresholdSeconds)
                        : -1
                )
                : 0;
            if (obj > 0) {
                return ((WardenApproachSession)instance).waitPosition;
            }
        }

        ((WardenApproachSession)instance).approachReleased = true;
        return ((WardenApproachSession)instance).approachPosition;
    }

    public static Object approachPositionImpl(Object instance) {
        return ((WardenApproachSession)instance).approachPosition;
    }

    public static boolean matchesImpl(Object instance, Object chest, int i) {
        int anarchy = ((WardenApproachSession)instance).anarchy;
        return i == anarchy && ((Vec3)WardenChestRoute.chestImpl(((WardenApproachSession)instance).route)).equals(chest);
    }

    public static Object waitPositionImpl(Object instance) {
        return ((WardenApproachSession)instance).waitPosition;
    }

    public static void setPathImpl(Object instance, Object obj) {
        ((WardenApproachSession)instance).pathPrepared = true;
        ((WardenApproachSession)instance).path = obj;
        ((WardenApproachSession)instance).pathIndex = 0;
    }

    public static void setWaitPositionAndPathImpl(Object instance, Object position, Object obj) {
        if (!((WardenApproachSession)instance).approachReleased) {
            ((WardenApproachSession)instance).waitPosition = (Vec3)position;
        }

        setPathImpl(instance, obj);
    }

    public static boolean isPathPreparedImpl(Object instance) {
        return ((WardenApproachSession)instance).pathPrepared;
    }

    public static void clearPathImpl(Object instance) {
        ((WardenApproachSession)instance).pathPrepared = false;
        ((WardenApproachSession)instance).path = null;
        ((WardenApproachSession)instance).pathIndex = 0;
    }

    public static void updatePositionsImpl(Object instance, Object obj, Object obj2) {
        Vec3 approachPosition = ((WardenApproachSession)instance).approachPosition;
        if (!((Vec3)obj2).equals(approachPosition)) {
            clearPathImpl(instance);
        }

        ((WardenApproachSession)instance).approachPosition = (Vec3)obj2;
        if (!((WardenApproachSession)instance).approachReleased) {
            ((WardenApproachSession)instance).waitPosition = (Vec3)obj;
        }
    }

    public static Object pathWaypointImpl(Object instance, Object position) {
        Object obj = instance;
        Object obj2 = position;
        if (((WardenApproachSession)instance).path != null && !((List)((WardenApproachSession)instance).path).isEmpty()) {
            while (true) {
                int pathIndex = ((WardenApproachSession)obj).pathIndex;
                int i = ((List)((WardenApproachSession)obj).path).size() - 1;
                if (pathIndex >= i) {
                    break;
                }

                Object path = ((WardenApproachSession)obj).path;
                int pathIndex2 = ((WardenApproachSession)obj).pathIndex;
                Object obj3 = ((List)path).get(pathIndex2);
                Vec3 vec = (Vec3)obj3;
                double d = ((Vec3)obj2).distanceToSqr(vec);
                int i2 = d != 0.36 ? (!Double.isNaN(d) && !Double.isNaN(0.36) ? Double.compare(d, 0.36) : 1) : 0;
                if (i2 >= 0) {
                    break;
                }

                int pathIndex3 = ((WardenApproachSession)obj).pathIndex + 1;
                ((WardenApproachSession)obj).pathIndex = pathIndex3;
            }

            Object path2 = ((WardenApproachSession)obj).path;
            int pathIndex4 = ((WardenApproachSession)obj).pathIndex;
            Object obj4 = ((List)path2).get(pathIndex4);
            return (Vec3)obj4;
        } else {
            return ((WardenApproachSession)instance).approachPosition;
        }
    }
}
