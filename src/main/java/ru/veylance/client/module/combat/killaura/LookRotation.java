package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.util.InteractionRay;
import ru.veylance.client.util.SegmentBoxPredicate;

import java.util.List;
import java.util.Optional;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.recovery.WindowsFmaTrig;

public record LookRotation(float pitch, float yaw) {
    public static LookRotation between(Vec3 from_arg, Vec3 to_arg) {
        Object from = from_arg;
        Object to = to_arg;
        Vec3 vec = ((Vec3)to).subtract((Vec3)from);
        double z = vec.z;
        double x = vec.x;
        double d = Mth.wrapDegrees(Math.toDegrees(Math.atan2(z, x)) - 90.0);
        double y = vec.y;
        double x2 = vec.x;
        double z2 = vec.z;
        double d2 = Math.hypot(x2, z2);
        double d3 = Mth.wrapDegrees(Math.toDegrees(-Math.atan2(y, d2)));
        float f = (float)d3;
        float f2 = (float)d;
        return (LookRotation)(new LookRotation(f, f2));
        }

    public Vec3 direction(double pitchOffsetDegrees) {
        return (Vec3)directionImpl(this, pitchOffsetDegrees);
    }

    public LookRotation quantized(LookRotation previous, double sensitivity) {
        return (LookRotation)quantizedImpl(this, previous, sensitivity);
    }

    @Override
    public final String toString() {
        Object instance = this;
        return (String)(buildText130((LookRotation)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return calcNum224((LookRotation)instance);
        }

    @Override
    public final boolean equals(Object obj) {
        return equalsImpl(this, obj);
    }

    public float pitch() {
        return pitchImpl(this);
    }

    public float yaw() {
        return yawImpl(this);
    }

    private static String buildText130(LookRotation lookRotation) {
        return RecordSupport.toString(lookRotation, LookRotation.class, "pitch;yaw", "1:pitch\n1:yaw");
    }

    private static int calcNum224(LookRotation lookRotation) {
        return RecordSupport.hashCode(lookRotation, LookRotation.class, "pitch;yaw", "1:pitch\n1:yaw");
    }

    private static boolean evalCheck553(LookRotation lookRotation, Object obj) {
        return RecordSupport.equals(lookRotation, obj, LookRotation.class, "pitch;yaw", "1:pitch\n1:yaw");
    }

    public static Object directionImpl(Object instance, double pitchOffsetDegrees) {
        double obj = WindowsFmaTrig.cos(Math.toRadians(((LookRotation)instance).pitch));
        double d = Math.toRadians(-((LookRotation)instance).yaw);
        double d2 = -WindowsFmaTrig.sin(Math.toRadians(((LookRotation)instance).pitch + pitchOffsetDegrees));
        double d3 = WindowsFmaTrig.sin(d) * obj;
        double d4 = WindowsFmaTrig.cos(d) * obj;
        return new Vec3(d3, d2, d4);
    }

    public static boolean equalsImpl(Object instance, Object obj) {
        return evalCheck553((LookRotation)instance, obj);
    }

    public static float pitchImpl(Object instance) {
        return ((LookRotation)instance).pitch;
    }

    public static Object quantizedImpl(Object instance, Object previous, double sensitivity) {
        double obj = Math.pow(sensitivity * 0.6 + 0.2, 3.0) * 1.2;
        float yaw = ((LookRotation)instance).yaw;
        float yaw2 = ((LookRotation)previous).yaw;
        float f = calcScalar16(yaw, yaw2, obj);
        float pitch = ((LookRotation)instance).pitch;
        float pitch2 = ((LookRotation)previous).pitch;
        float f2 = calcScalar16(pitch, pitch2, obj);
        float f3 = -90.0F;
        float f4 = Mth.clamp(f2, f3, 90.0F);
        return new LookRotation(f4, f);
    }

    public static float yawImpl(Object instance) {
        return ((LookRotation)instance).yaw;
    }

    public static float calcScalar16(float f, float f2, double d) {
        float obj = (float)Math.round((f - f2) / d);
        float f3 = (float)d;
        float f4 = obj * f3;
        return f2 + f4;
    }

    public static void execStep123(
        Object obj, Object obj2, Object obj3, Object obj4, double d, Object obj5, Object obj6, float f, float f2, int i
    ) {
        LookRotation obj7 = between((Vec3)obj2, (Vec3)obj3);
        if (!((AABB)obj4).contains((Vec3)obj2)) {
            Vec3 obj8 = ((Vec3)directionImpl(obj7, 0.0)).scale(d);
            Vec3 vec = ((Vec3)obj2).add(obj8);
            Optional opt = ((AABB)obj4).clip((Vec3)obj2, vec);
            if (opt.isEmpty()) {
                return;
            }

            Object obj9 = opt.get();
            Vec3 vec2 = (Vec3)obj9;
            if (!((SegmentBoxPredicate)obj6).test((Vec3)obj2, vec2, (AABB)obj4)) {
                return;
            }
        }

        float yawResult = yawImpl(obj5);
        float yawResult2 = yawImpl(obj7);
        float f3 = Math.abs(Mth.wrapDegrees(yawResult - yawResult2));
        float pitchResult = pitchImpl(obj5);
        float pitchResult2 = pitchImpl(obj7);
        float f4 = Math.abs(Mth.wrapDegrees(pitchResult - pitchResult2));
        int i2 = f3 != f ? (!Float.isNaN(f3) && !Float.isNaN(f) ? Float.compare(f3, f) : 1) : 0;
        if (i2 < 0) {
            int obj10 = f4 != f2 ? (!Float.isNaN(f4) && !Float.isNaN(f2) ? Float.compare(f4, f2) : 1) : 0;
            if (obj10 < 0) {
                InteractionRay interactionRay = new InteractionRay((Vec3)obj2, (Vec3)obj3, (AABB)obj4, i);
                ((List)obj).add(interactionRay);
                return;
            }
        }
    }
}
