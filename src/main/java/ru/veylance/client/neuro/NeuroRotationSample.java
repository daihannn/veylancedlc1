package ru.veylance.client.neuro;

import ru.veylance.client.util.RecordSupport;

public record NeuroRotationSample(
    int tick,
    int targetId,
    float yaw,
    float pitch,
    float targetYaw,
    float targetPitch,
    float sizeYaw,
    float sizePitch,
    float distance,
    float cooldown,
    boolean ground,
    boolean attack
) {
    public NeuroRotationSample mirrored() {
        return (NeuroRotationSample)mirroredImpl(this);
    }

    public boolean finite() {
        return finiteImpl(this);
    }

    @Override
    public final String toString() {
        Object instance = this;
        return (String)(recordToString((NeuroRotationSample)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return recordHashCode((NeuroRotationSample)instance);
        }

    @Override
    public final boolean equals(Object other) {
        return equalsImpl(this, other);
    }

    public int tick() {
        return tickImpl(this);
    }

    public int targetId() {
        return targetIdImpl(this);
    }

    public float yaw() {
        return yawImpl(this);
    }

    public float pitch() {
        return pitchImpl(this);
    }

    public float targetYaw() {
        return targetYawImpl(this);
    }

    public float targetPitch() {
        return targetPitchImpl(this);
    }

    public float sizeYaw() {
        return sizeYawImpl(this);
    }

    public float sizePitch() {
        return sizePitchImpl(this);
    }

    public float distance() {
        return distanceImpl(this);
    }

    public float cooldown() {
        return cooldownImpl(this);
    }

    public boolean ground() {
        return groundImpl(this);
    }

    public boolean attack() {
        return attackImpl(this);
    }

    private static String recordToString(NeuroRotationSample sample) {
        return RecordSupport.toString(
            sample,
            NeuroRotationSample.class,
            "tick;targetId;yaw;pitch;targetYaw;targetPitch;sizeYaw;sizePitch;distance;cooldown;ground;attack",
            "1:tick\n1:targetId\n1:yaw\n1:pitch\n1:targetYaw\n1:targetPitch\n1:sizeYaw\n1:sizePitch\n1:distance\n1:cooldown\n1:ground\n1:attack"
        );
    }

    private static int recordHashCode(NeuroRotationSample sample) {
        return RecordSupport.hashCode(
            sample,
            NeuroRotationSample.class,
            "tick;targetId;yaw;pitch;targetYaw;targetPitch;sizeYaw;sizePitch;distance;cooldown;ground;attack",
            "1:tick\n1:targetId\n1:yaw\n1:pitch\n1:targetYaw\n1:targetPitch\n1:sizeYaw\n1:sizePitch\n1:distance\n1:cooldown\n1:ground\n1:attack"
        );
    }

    private static boolean recordEquals(NeuroRotationSample sample, Object other) {
        return RecordSupport.equals(
            sample,
            other,
            NeuroRotationSample.class,
            "tick;targetId;yaw;pitch;targetYaw;targetPitch;sizeYaw;sizePitch;distance;cooldown;ground;attack",
            "1:tick\n1:targetId\n1:yaw\n1:pitch\n1:targetYaw\n1:targetPitch\n1:sizeYaw\n1:sizePitch\n1:distance\n1:cooldown\n1:ground\n1:attack"
        );
    }

    public static boolean attackImpl(Object instance) {
        return ((NeuroRotationSample)instance).attack;
    }

    public static float cooldownImpl(Object instance) {
        return ((NeuroRotationSample)instance).cooldown;
    }

    public static float distanceImpl(Object instance) {
        return ((NeuroRotationSample)instance).distance;
    }

    public static boolean equalsImpl(Object instance, Object other) {
        return recordEquals((NeuroRotationSample)instance, other);
    }

    public static boolean finiteImpl(Object instance) {
        if (!Float.isFinite(((NeuroRotationSample)instance).yaw)) {
            return false;
        }

        if (!Float.isFinite(((NeuroRotationSample)instance).pitch)) {
            return false;
        }

        if (!Float.isFinite(((NeuroRotationSample)instance).targetYaw)) {
            return false;
        }

        if (!Float.isFinite(((NeuroRotationSample)instance).targetPitch)) {
            return false;
        }

        if (!Float.isFinite(((NeuroRotationSample)instance).sizeYaw)) {
            return false;
        }

        if (!Float.isFinite(((NeuroRotationSample)instance).sizePitch)) {
            return false;
        }

        if (!Float.isFinite(((NeuroRotationSample)instance).distance)) {
            return false;
        }

        if (!Float.isFinite(((NeuroRotationSample)instance).cooldown)) {
            return false;
        }

        float pitch = ((NeuroRotationSample)instance).pitch;
        float f = -90.5F;
        int i = pitch != f ? (!Float.isNaN(pitch) && !Float.isNaN(f) ? Float.compare(pitch, f) : -1) : 0;
        if (i < 0) {
            return false;
        }

        float pitch2 = ((NeuroRotationSample)instance).pitch;
        int i2 = pitch2 != 90.5F ? (!Float.isNaN(pitch2) && !Float.isNaN(90.5F) ? Float.compare(pitch2, 90.5F) : 1) : 0;
        if (i2 > 0) {
            return false;
        }

        float sizeYaw = ((NeuroRotationSample)instance).sizeYaw;
        int i3 = sizeYaw != 0.0F ? (!Float.isNaN(sizeYaw) && !Float.isNaN(0.0F) ? Float.compare(sizeYaw, 0.0F) : -1) : 0;
        if (i3 <= 0) {
            return false;
        }

        float sizePitch = ((NeuroRotationSample)instance).sizePitch;
        int i4 = sizePitch != 0.0F ? (!Float.isNaN(sizePitch) && !Float.isNaN(0.0F) ? Float.compare(sizePitch, 0.0F) : -1) : 0;
        if (i4 <= 0) {
            return false;
        }

        float sizeYaw2 = ((NeuroRotationSample)instance).sizeYaw;
        int i5 = sizeYaw2 != 90.0F ? (!Float.isNaN(sizeYaw2) && !Float.isNaN(90.0F) ? Float.compare(sizeYaw2, 90.0F) : 1) : 0;
        if (i5 >= 0) {
            return false;
        }

        float sizePitch2 = ((NeuroRotationSample)instance).sizePitch;
        int i6 = sizePitch2 != 90.0F ? (!Float.isNaN(sizePitch2) && !Float.isNaN(90.0F) ? Float.compare(sizePitch2, 90.0F) : 1) : 0;
        if (i6 >= 0) {
            return false;
        }

        float distance = ((NeuroRotationSample)instance).distance;
        int i7 = distance != 0.0F ? (!Float.isNaN(distance) && !Float.isNaN(0.0F) ? Float.compare(distance, 0.0F) : -1) : 0;
        if (i7 < 0) {
            return false;
        }

        float distance2 = ((NeuroRotationSample)instance).distance;
        int i8 = distance2 != 64.0F ? (!Float.isNaN(distance2) && !Float.isNaN(64.0F) ? Float.compare(distance2, 64.0F) : 1) : 0;
        return i8 < 0;
    }

    public static boolean groundImpl(Object instance) {
        return ((NeuroRotationSample)instance).ground;
    }

    public static Object mirroredImpl(Object instance) {
        int tick = ((NeuroRotationSample)instance).tick;
        int targetId = ((NeuroRotationSample)instance).targetId;
        float f = -((NeuroRotationSample)instance).yaw;
        float pitch = ((NeuroRotationSample)instance).pitch;
        float f2 = -((NeuroRotationSample)instance).targetYaw;
        float targetPitch = ((NeuroRotationSample)instance).targetPitch;
        float sizeYaw = ((NeuroRotationSample)instance).sizeYaw;
        float sizePitch = ((NeuroRotationSample)instance).sizePitch;
        float distance = ((NeuroRotationSample)instance).distance;
        float cooldown = ((NeuroRotationSample)instance).cooldown;
        boolean ground = ((NeuroRotationSample)instance).ground;
        boolean attack = ((NeuroRotationSample)instance).attack;
        return new NeuroRotationSample(tick, targetId, f, pitch, f2, targetPitch, sizeYaw, sizePitch, distance, cooldown, ground, attack);
    }

    public static float pitchImpl(Object instance) {
        return ((NeuroRotationSample)instance).pitch;
    }

    public static float sizePitchImpl(Object instance) {
        return ((NeuroRotationSample)instance).sizePitch;
    }

    public static float sizeYawImpl(Object instance) {
        return ((NeuroRotationSample)instance).sizeYaw;
    }

    public static int targetIdImpl(Object instance) {
        return ((NeuroRotationSample)instance).targetId;
    }

    public static float targetPitchImpl(Object instance) {
        return ((NeuroRotationSample)instance).targetPitch;
    }

    public static float targetYawImpl(Object instance) {
        return ((NeuroRotationSample)instance).targetYaw;
    }

    public static int tickImpl(Object instance) {
        return ((NeuroRotationSample)instance).tick;
    }

    public static float yawImpl(Object instance) {
        return ((NeuroRotationSample)instance).yaw;
    }
}
