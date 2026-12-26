package ru.veylance.client.util;

import net.minecraft.world.phys.Vec3;

public final class FixedDepthRouteGeometry {
    private FixedDepthRouteGeometry() {
    }

    public static Vec3 nextWaypoint(Vec3 origin_arg, Vec3 target_arg) {
        Object origin = origin_arg;
        Object target = target_arg;
        double x = ((Vec3)target).x;
        double x2 = ((Vec3)origin).x;
        double d = x - x2;
        double z = ((Vec3)target).z;
        double z2 = ((Vec3)origin).z;
        double d2 = z - z2;
        double d3 = Math.hypot(d, d2);
        int i = d3 != 0.0 ? (!Double.isNaN(d3) && !Double.isNaN(0.0) ? Double.compare(d3, 0.0) : -1) : 0;
        if (i == 0) {
            return (Vec3)(target);
        } else {
            double y = ((Vec3)origin).y;
            double d4 = -25.0;
            int i2 = y != d4 ? (!Double.isNaN(y) && !Double.isNaN(d4) ? Double.compare(y, d4) : -1) : 0;
            if (i2 == 0) {
                double x3 = ((Vec3)target).x;
                double y2 = ((Vec3)origin).y;
                double z3 = ((Vec3)target).z;
                return (Vec3)(new Vec3(x3, y2, z3));
            } else {
                double x4 = ((Vec3)origin).x;
                double d5 = -25.0;
                double z4 = ((Vec3)origin).z;
                return (Vec3)(new Vec3(x4, d5, z4));
            }
        }
        }

    public static Vec3 cappedDelta(Vec3 origin_arg, Vec3 target_arg, double maxDistance) {
        Object origin = origin_arg;
        Object target = target_arg;
        Vec3 vec = ((Vec3)target).subtract((Vec3)origin);
        double d = vec.length();
        int i = d != maxDistance ? (!Double.isNaN(d) && !Double.isNaN(maxDistance) ? Double.compare(d, maxDistance) : 1) : 0;
        double d2;
        if (i <= 0) {
            d2 = 1.0;
        } else {
            d2 = maxDistance / d;
        }

        return (Vec3)(Vec3.ZERO.lerp(vec, d2));
        }

    public static double distance(Vec3 origin, Vec3 target) {
        return distanceImpl(origin, target);
    }

    public static double distanceImpl(Object origin, Object target) {
        double x = ((Vec3)target).x;
        double x2 = ((Vec3)origin).x;
        double d = x - x2;
        double z = ((Vec3)target).z;
        double z2 = ((Vec3)origin).z;
        double d2 = z - z2;
        double d3 = Math.hypot(d, d2);
        int i = d3 != 0.0 ? (!Double.isNaN(d3) && !Double.isNaN(0.0) ? Double.compare(d3, 0.0) : -1) : 0;
        double d4;
        if (i == 0) {
            double y = ((Vec3)target).y;
            double y2 = ((Vec3)origin).y;
            d4 = Math.abs(y - y2);
        } else {
            double obj = Math.abs(((Vec3)origin).y + 25.0) + d3;
            double d5 = Math.abs(((Vec3)target).y + 25.0);
            d4 = obj + d5;
        }

        return d4;
    }

}
