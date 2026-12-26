package ru.veylance.client.util;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BackTrackGeometry {
    private BackTrackGeometry() {
    }

    public static Vec3 aimPoint(Vec3 observer, AABB bounds) {
        return (Vec3)aimPointImpl(observer, bounds);
    }

    public static double distanceToBoxSqr(Vec3 var0_arg, AABB var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        double x = ((Vec3)obj).x;
        double minX = ((AABB)obj2).minX;
        double maxX = ((AABB)obj2).maxX;
        double d = Mth.clamp(x, minX, maxX);
        double y = ((Vec3)obj).y;
        double minY = ((AABB)obj2).minY;
        double maxY = ((AABB)obj2).maxY;
        double d2 = Mth.clamp(y, minY, maxY);
        double z = ((Vec3)obj).z;
        double minZ = ((AABB)obj2).minZ;
        double maxZ = ((AABB)obj2).maxZ;
        double d3 = Mth.clamp(z, minZ, maxZ);
        Vec3 vec3 = new Vec3(d, d2, d3);
        return ((Vec3)obj).distanceToSqr(vec3);
        }

    public static Object aimPointImpl(Object observer, Object bounds) {
        double maxY = ((AABB)bounds).maxY;
        double minY = ((AABB)bounds).minY;
        double d = (maxY - minY) * 0.1;
        double d2 = Math.min(0.05, d);
        double minX = ((AABB)bounds).minX;
        double maxX = ((AABB)bounds).maxX;
        double d3 = (minX + maxX) / 2.0;
        double y = ((Vec3)observer).y;
        double d4 = ((AABB)bounds).minY + d2;
        double d5 = ((AABB)bounds).maxY - d2;
        double d6 = Mth.clamp(y, d4, d5);
        double minZ = ((AABB)bounds).minZ;
        double maxZ = ((AABB)bounds).maxZ;
        double d7 = (minZ + maxZ) / 2.0;
        return new Vec3(d3, d6, d7);
    }
}
