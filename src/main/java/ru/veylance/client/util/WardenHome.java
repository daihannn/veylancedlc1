package ru.veylance.client.util;

import net.minecraft.world.phys.Vec3;

public record WardenHome(String name, Vec3 position, int anarchy, MillisTimer cooldown) {
    @Override
    public final String toString() {
        Object instance = this;
        return (String)(buildText19((WardenHome)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return calcNum254((WardenHome)instance);
        }

    @Override
    public final boolean equals(Object obj) {
        return equalsImpl(this, obj);
    }

    public String name() {
        return (String)nameImpl(this);
    }

    public Vec3 position() {
        return (Vec3)positionImpl(this);
    }

    public int anarchy() {
        return anarchyImpl(this);
    }

    public MillisTimer cooldown() {
        return (MillisTimer)cooldownImpl(this);
    }

    private static String buildText19(WardenHome wardenHome) {
        return RecordSupport.toString(wardenHome, WardenHome.class, "name;position;anarchy;cooldown", "1:name\n1:position\n1:anarchy\n1:cooldown");
    }

    private static int calcNum254(WardenHome wardenHome) {
        return RecordSupport.hashCode(wardenHome, WardenHome.class, "name;position;anarchy;cooldown", "1:name\n1:position\n1:anarchy\n1:cooldown");
    }

    private static boolean evalCheck562(WardenHome wardenHome, Object obj) {
        return RecordSupport.equals(wardenHome, obj, WardenHome.class, "name;position;anarchy;cooldown", "1:name\n1:position\n1:anarchy\n1:cooldown");
    }

    public static int anarchyImpl(Object instance) {
        return ((WardenHome)instance).anarchy;
    }

    public static Object cooldownImpl(Object instance) {
        return ((WardenHome)instance).cooldown;
    }

    public static boolean equalsImpl(Object instance, Object obj) {
        return evalCheck562((WardenHome)instance, obj);
    }

    public static Object nameImpl(Object instance) {
        return ((WardenHome)instance).name;
    }

    public static Object positionImpl(Object instance) {
        return ((WardenHome)instance).position;
    }

}
