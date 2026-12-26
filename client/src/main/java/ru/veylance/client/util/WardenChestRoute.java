package ru.veylance.client.util;

import net.minecraft.world.phys.Vec3;

public record WardenChestRoute(Vec3 chest, Vec3 approach, Vec3 safe) {
    @Override
    public final String toString() {
        Object instance = this;
        return (String)(buildText67((WardenChestRoute)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return calcNum275((WardenChestRoute)instance);
        }

    @Override
    public final boolean equals(Object obj) {
        return equalsImpl(this, obj);
    }

    public Vec3 chest() {
        return (Vec3)chestImpl(this);
    }

    public Vec3 approach() {
        return (Vec3)approachImpl(this);
    }

    public Vec3 safe() {
        return (Vec3)safeImpl(this);
    }

    private static String buildText67(WardenChestRoute wardenChestRoute) {
        return RecordSupport.toString(wardenChestRoute, WardenChestRoute.class, "chest;approach;safe", "1:chest\n1:approach\n1:safe");
    }

    private static int calcNum275(WardenChestRoute wardenChestRoute) {
        return RecordSupport.hashCode(wardenChestRoute, WardenChestRoute.class, "chest;approach;safe", "1:chest\n1:approach\n1:safe");
    }

    private static boolean evalCheck568(WardenChestRoute wardenChestRoute, Object obj) {
        return RecordSupport.equals(wardenChestRoute, obj, WardenChestRoute.class, "chest;approach;safe", "1:chest\n1:approach\n1:safe");
    }

    public static Object approachImpl(Object instance) {
        return ((WardenChestRoute)instance).approach;
    }

    public static Object chestImpl(Object instance) {
        return ((WardenChestRoute)instance).chest;
    }

    public static boolean equalsImpl(Object instance, Object obj) {
        return evalCheck568((WardenChestRoute)instance, obj);
    }

    public static Object safeImpl(Object instance) {
        return ((WardenChestRoute)instance).safe;
    }

}
