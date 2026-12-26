package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.neuro.ShardRotationNetwork;
import ru.veylance.client.neuro.ShardRotationSampler;

import java.lang.reflect.Array;
import java.util.Random;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ShardAuraRotation {
    private static final int NO_TARGET = Integer.MIN_VALUE;
    private final ShardRotationNetwork network = ShardRotationNetwork.bundled();
    private final ShardRotationSampler sampler;
    private int targetId;

    public ShardAuraRotation() {
        ShardRotationNetwork obj = this.network;
        ShardRotationSampler shardRotationSampler;
        if (obj == null) {
            shardRotationSampler = null;
        } else {
            ShardRotationNetwork obj2 = this.network;
            Random random = new Random();
            shardRotationSampler = new ShardRotationSampler(obj2, random);
        }

        this.sampler = shardRotationSampler;
        this.targetId = Integer.MIN_VALUE;
    }

    public void reset(float yaw, float pitch) {
        resetImpl(this, yaw, pitch);
    }

    public void onAttack() {
        onAttackImpl(this);
    }

    public void apply(AuraRotationController auraRotationController, Vec3 vec, AABB box, int i, boolean flag, int i2, double d) {
        applyImpl(this, auraRotationController, vec, box, i, flag, i2, d);
    }

    public static void applyImpl(Object instance, Object obj, Object obj2, Object obj3, int i, boolean flag, int i2, double d) {
        AuraRotationController.clearSmoothVisualStateImpl(obj);
        if (((ShardAuraRotation)instance).sampler != null) {
            int obj4 = ((ShardAuraRotation)instance).targetId;
            if (i != obj4) {
                int obj5 = ((ShardAuraRotation)instance).targetId;
                int minValue = Integer.MIN_VALUE;
                if (obj5 != minValue) {
                    ShardRotationSampler.retargetImpl(((ShardAuraRotation)instance).sampler);
                }

                ((ShardAuraRotation)instance).targetId = i;
            }

            double[] obj6 = new double[6];
            double minX = ((AABB)obj3).minX;
            double x = ((Vec3)obj2).x;
            double d2 = minX - x;
            obj6[0] = d2;
            double minY = ((AABB)obj3).minY;
            double y = ((Vec3)obj2).y;
            double d3 = minY - y;
            obj6[1] = d3;
            double minZ = ((AABB)obj3).minZ;
            double z = ((Vec3)obj2).z;
            double d4 = minZ - z;
            obj6[2] = d4;
            double maxX = ((AABB)obj3).maxX;
            double x2 = ((Vec3)obj2).x;
            double d5 = maxX - x2;
            obj6[3] = d5;
            double maxY = ((AABB)obj3).maxY;
            double y2 = ((Vec3)obj2).y;
            double d6 = maxY - y2;
            obj6[4] = d6;
            double maxZ = ((AABB)obj3).maxZ;
            double z2 = ((Vec3)obj2).z;
            double d7 = maxZ - z2;
            obj6[5] = d7;
            double[] doubles = obj6;
            int length = Array.getLength(obj6);

            for (int i3 = 0; i3 < length; i3++) {
                if (!Double.isFinite(doubles[i3])) {
                    return;
                }
            }

            ShardRotationSampler obj7 = ((ShardAuraRotation)instance).sampler;
            float rotationYawResult = AuraRotationController.rotationYawImpl(obj);
            float rotationPitchResult = AuraRotationController.rotationPitchImpl(obj);
            float f = MouseRotationQuantizer.gcd();
            Object obj8 = ShardRotationSampler.resolveObject73(obj7, rotationYawResult, rotationPitchResult, obj6, f, flag, i2, d);
            float f2 = ((float[])obj8)[0];
            float f3 = ((float[])obj8)[1];
            AuraRotationController.setRotationAnglesImpl(obj, f2, f3);
        }

    }

    public static void onAttackImpl(Object instance) {
        if (((ShardAuraRotation)instance).sampler != null) {
            ShardRotationSampler.onAttackImpl(((ShardAuraRotation)instance).sampler);
        }
    }

    public static void resetImpl(Object instance, float yaw, float pitch) {
        if (((ShardAuraRotation)instance).sampler != null) {
            ShardRotationSampler.resetImpl(((ShardAuraRotation)instance).sampler, yaw, pitch);
        }

        int minValue = Integer.MIN_VALUE;
        ((ShardAuraRotation)instance).targetId = minValue;
    }
}
