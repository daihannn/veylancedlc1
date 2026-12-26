package ru.veylance.client.util;
import ru.veylance.client.module.combat.killaura.LookRotation;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record InteractionRay(Vec3 origin, Vec3 target, AABB bounds, int priority) {
    public LookRotation rotation() {
        return (LookRotation)rotationImpl(this);
    }

    public Vec3 endpoint(double distance) {
        return (Vec3)endpointImpl(this, distance);
    }

    @Override
    public final String toString() {
        Object instance = this;
        return (String)(buildText71((InteractionRay)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return calcNum270((InteractionRay)instance);
        }

    @Override
    public final boolean equals(Object obj) {
        return equalsImpl(this, obj);
    }

    public Vec3 origin() {
        return (Vec3)originImpl(this);
    }

    public Vec3 target() {
        return (Vec3)targetImpl(this);
    }

    public AABB bounds() {
        Object instance = this;
        return (AABB)(((InteractionRay)instance).bounds);
        }

    public int priority() {
        Object instance = this;
        return ((InteractionRay)instance).priority;
        }

    private static String buildText71(InteractionRay interactionRay) {
        return RecordSupport.toString(interactionRay, InteractionRay.class, "origin;target;bounds;priority", "1:origin\n1:target\n1:bounds\n1:priority");
    }

    private static int calcNum270(InteractionRay interactionRay) {
        return RecordSupport.hashCode(interactionRay, InteractionRay.class, "origin;target;bounds;priority", "1:origin\n1:target\n1:bounds\n1:priority");
    }

    private static boolean evalCheck474(InteractionRay interactionRay, Object obj) {
        return RecordSupport.equals(interactionRay, obj, InteractionRay.class, "origin;target;bounds;priority", "1:origin\n1:target\n1:bounds\n1:priority");
    }

    public static Object endpointImpl(Object instance, double distance) {
        Vec3 origin = ((InteractionRay)instance).origin;
        Vec3 vec = ((Vec3)LookRotation.directionImpl(rotationImpl(instance), 0.0)).scale(distance);
        return origin.add(vec);
    }

    public static boolean equalsImpl(Object instance, Object obj) {
        return evalCheck474((InteractionRay)instance, obj);
    }

    public static Object originImpl(Object instance) {
        return ((InteractionRay)instance).origin;
    }

    public static Object rotationImpl(Object instance) {
        Vec3 origin = ((InteractionRay)instance).origin;
        Vec3 target = ((InteractionRay)instance).target;
        return LookRotation.between(origin, target);
    }

    public static Object targetImpl(Object instance) {
        return ((InteractionRay)instance).target;
    }

}
