package ru.veylance.client.module.combat.killaura;

import java.lang.reflect.Array;
import java.util.Random;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class FunTimeAuraRotation {
    private static final int NO_TARGET = Integer.MIN_VALUE;
    private final FunTimeRotationDriver driver;
    private int targetId;

    public FunTimeAuraRotation() {
        Random random = new Random();
        this.driver = new FunTimeRotationDriver(random);
        this.targetId = Integer.MIN_VALUE;
    }

    public void reset(float yaw, float pitch) {
        resetImpl(this, yaw, pitch);
    }

    public void onAttack() {
        onAttackImpl(this);
    }

    public void onMiss() {
        onMissImpl(this);
    }

    public void allowMiss(boolean allowed) {
        allowMissImpl(this, allowed);
    }

    public boolean missCycle() {
        return missCycleImpl(this);
    }

    public void apply(AuraRotationController auraRotationController, Vec3 vec, AABB box, int i, int i2, double d) {
        applyImpl(this, auraRotationController, vec, box, i, i2, d);
    }

    public static void allowMissImpl(Object instance, boolean allowed) {
        FunTimeRotationDriver.allowMissImpl(((FunTimeAuraRotation)instance).driver, allowed);
    }

    public static void applyImpl(Object instance, Object obj, Object obj2, Object obj3, int i, int i2, double d) {
        AuraRotationController.clearSmoothVisualStateImpl(obj);
        int i3 = ((FunTimeAuraRotation)instance).targetId;
        if (i != i3) {
            int obj4 = ((FunTimeAuraRotation)instance).targetId;
            int minValue = Integer.MIN_VALUE;
            if (obj4 != minValue) {
                FunTimeRotationDriver.retargetImpl(((FunTimeAuraRotation)instance).driver);
            }

            ((FunTimeAuraRotation)instance).targetId = i;
        }

        double[] obj5 = new double[6];
        double minX = ((AABB)obj3).minX;
        double x = ((Vec3)obj2).x;
        double d2 = minX - x;
        obj5[0] = d2;
        double minY = ((AABB)obj3).minY;
        double y = ((Vec3)obj2).y;
        double d3 = minY - y;
        obj5[1] = d3;
        double minZ = ((AABB)obj3).minZ;
        double z = ((Vec3)obj2).z;
        double d4 = minZ - z;
        obj5[2] = d4;
        double maxX = ((AABB)obj3).maxX;
        double x2 = ((Vec3)obj2).x;
        double d5 = maxX - x2;
        obj5[3] = d5;
        double maxY = ((AABB)obj3).maxY;
        double y2 = ((Vec3)obj2).y;
        double d6 = maxY - y2;
        obj5[4] = d6;
        double maxZ = ((AABB)obj3).maxZ;
        double z2 = ((Vec3)obj2).z;
        double d7 = maxZ - z2;
        obj5[5] = d7;
        double[] doubles = obj5;
        int length = Array.getLength(obj5);

        for (int i4 = 0; i4 < length; i4++) {
            if (!Double.isFinite(doubles[i4])) {
                return;
            }
        }

        FunTimeRotationDriver obj6 = ((FunTimeAuraRotation)instance).driver;
        float rotationYawResult = AuraRotationController.rotationYawImpl(obj);
        float rotationPitchResult = AuraRotationController.rotationPitchImpl(obj);
        float f = MouseRotationQuantizer.gcd();
        Object stepResult = FunTimeRotationDriver.stepImpl(obj6, rotationYawResult, rotationPitchResult, obj5, f, i2, d);
        if (Float.isFinite(((float[])stepResult)[0]) && Float.isFinite(((float[])stepResult)[1])) {
            float obj7 = ((float[])stepResult)[0];
            float f2 = ((float[])stepResult)[1];
            AuraRotationController.setRotationAnglesImpl(obj, obj7, f2);
        }

    }

    public static boolean missCycleImpl(Object instance) {
        return FunTimeRotationDriver.missCycleImpl(((FunTimeAuraRotation)instance).driver);
    }

    public static void onAttackImpl(Object instance) {
        FunTimeRotationDriver.onAttackImpl(((FunTimeAuraRotation)instance).driver);
    }

    public static void onMissImpl(Object instance) {
        FunTimeRotationDriver.onMissImpl(((FunTimeAuraRotation)instance).driver);
    }

    public static void resetImpl(Object instance, float yaw, float pitch) {
        FunTimeRotationDriver.resetImpl(((FunTimeAuraRotation)instance).driver, yaw, pitch);
        int minValue = Integer.MIN_VALUE;
        ((FunTimeAuraRotation)instance).targetId = minValue;
    }
}
