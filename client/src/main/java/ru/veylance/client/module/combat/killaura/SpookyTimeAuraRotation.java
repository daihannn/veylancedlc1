package ru.veylance.client.module.combat.killaura;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Random;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class SpookyTimeAuraRotation {
    private static final int INPUT_COUNT = 5;
    private static final int HIDDEN_COUNT = 7;
    private static final int OUTPUT_COUNT = 1;
    private final Random random;
    private final float[][] inputWeights;
    private final float[][] outputWeights;
    private final float[] hiddenState;
    private float yawStep;
    private float yawGain;
    private int weightRefreshTicks;
    private static final float ratio1256 = 1.5F;
    private static final float ratio1257 = 0.28F;
    private float movementSpeedScale;
    private static final float ratio1258 = 0.82F;
    private float pitchStep;
    private float minPitch;
    private float maxPitch;
    private float aimXFraction;
    private float aimYFraction;
    private float aimZFraction;
    private float targetAimXFraction;
    private float targetAimYFraction;
    private float targetAimZFraction;
    private int aimPointTicks;

    public SpookyTimeAuraRotation() {
        this.random = new Random();
        this.inputWeights = new float[7][5];
        this.outputWeights = new float[1][7];
        this.hiddenState = new float[7];
        this.yawGain = 0.55F;
        this.movementSpeedScale = 1.0F;
        this.minPitch = 1.0F;
        this.maxPitch = 0.0F;
        this.aimXFraction = 0.5F;
        this.aimYFraction = 0.9F;
        this.aimZFraction = 0.5F;
        this.targetAimXFraction = 0.5F;
        this.targetAimYFraction = 0.9F;
        this.targetAimZFraction = 0.5F;
        refreshWeightsImpl(this, 1.0F);
    }

    public void reset() {
        resetImpl(this);
    }

    public void setPitchRange(float[] range) {
        setPitchRangeImpl(this, range);
    }

    public Vec3 aimPoint(AABB box) {
        return (Vec3)aimPointImpl(this, box);
    }

    public void apply(AuraRotationController controller, float targetYaw, float targetPitch, double horizontalSpeed) {
        applyImpl(this, controller, targetYaw, targetPitch, horizontalSpeed);
    }

    private void refreshWeights(float blend) {
        refreshWeightsImpl(this, blend);
    }

    public static void applyImpl(Object instance, Object controller, float targetYaw, float targetPitch, double horizontalSpeed) {
        Object obj = instance;
        AuraRotationController.clearSmoothVisualStateImpl(controller);
        float f = Mth.clamp(((float)horizontalSpeed - 0.01F) / 0.27F, 0.0F, 1.0F) * 0.5F;
        float f2 = 1.0F + f;
        float movementSpeedScale = ((SpookyTimeAuraRotation)instance).movementSpeedScale;
        float movementSpeedScale2 = Mth.lerp(0.35F, movementSpeedScale, f2);
        ((SpookyTimeAuraRotation)instance).movementSpeedScale = movementSpeedScale2;
        float rotationYawResult = AuraRotationController.rotationYawImpl(controller);
        float rotationPitchResult = AuraRotationController.rotationPitchImpl(controller);
        float f3 = Mth.wrapDegrees(targetYaw - rotationYawResult);
        float f4 = targetPitch - rotationPitchResult;
        int weightRefreshTicks = ((SpookyTimeAuraRotation)instance).weightRefreshTicks - 1;
        ((SpookyTimeAuraRotation)instance).weightRefreshTicks = weightRefreshTicks;
        if (weightRefreshTicks <= 0) {
            float obj2 = ((SpookyTimeAuraRotation)instance).random.nextFloat() * 0.65F;
            float f5 = 0.35F + obj2;
            refreshWeightsImpl(instance, f5);
        }

        float[] obj3 = new float[5];
        float f6 = f3 / 45.0F;
        float f7 = -1.0F;
        float f8 = Mth.clamp(f6, f7, 1.0F);
        obj3[0] = f8;
        float f9 = ((SpookyTimeAuraRotation)instance).yawStep / 30.0F;
        float f10 = -1.0F;
        float f11 = Mth.clamp(f9, f10, 1.0F);
        obj3[1] = f11;
        float f12 = ((SpookyTimeAuraRotation)instance).yawGain * 2.0F - 1.0F;
        obj3[2] = f12;
        float f13 = f4 / 30.0F;
        float f14 = -1.0F;
        float f15 = Mth.clamp(f13, f14, 1.0F);
        obj3[3] = f15;
        float f16 = ((SpookyTimeAuraRotation)instance).random.nextFloat() * 2.0F - 1.0F;
        obj3[4] = f16;

        for (int i = 0; i < 7; i++) {
            float obj4 = 0.0F;

            for (int i2 = 0; i2 < 5; i2++) {
                float obj5 = ((float[])((Object[])((SpookyTimeAuraRotation)obj).inputWeights)[i])[i2];
                float f17 = obj3[i2];
                float f18 = obj5 * f17;
                obj4 += f18;
            }

            float[] hiddenState = ((SpookyTimeAuraRotation)obj).hiddenState;
            float f19 = ((SpookyTimeAuraRotation)obj).hiddenState[i] * 0.35F;
            float f20 = (float)Math.tanh(obj4) * 0.65F;
            float f21 = f19 + f20;
            hiddenState[i] = f21;
        }

        float obj6 = 0.0F;

        for (int i3 = 0; i3 < 7; i3++) {
            float obj7 = ((float[])((Object[])((SpookyTimeAuraRotation)obj).outputWeights)[0])[i3];
            float f22 = ((SpookyTimeAuraRotation)obj).hiddenState[i3];
            float f23 = obj7 * f22;
            obj6 += f23;
        }

        float obj8 = (float)Math.tanh(obj6) * 0.25F;
        float yawGain = Mth.clamp(0.7F + obj8, 0.4F, 0.95F);
        ((SpookyTimeAuraRotation)obj).yawGain = yawGain;
        float f24 = Math.abs(f3);
        int i4 = f24 != 6.0F ? (!Float.isNaN(f24) && !Float.isNaN(6.0F) ? Float.compare(f24, 6.0F) : 1) : 0;
        float f25;
        if (i4 < 0) {
            f25 = Math.max(((SpookyTimeAuraRotation)obj).yawGain, 0.9F);
        } else {
            f25 = ((SpookyTimeAuraRotation)obj).yawGain;
        }

        float obj9;
        label108: {
            label145: {
                float movementSpeedScale3 = ((SpookyTimeAuraRotation)obj).movementSpeedScale;
                float f26 = 60.0F * movementSpeedScale3;
                float movementSpeedScale4 = ((SpookyTimeAuraRotation)obj).movementSpeedScale;
                float f27 = f25 * movementSpeedScale4;
                float f28 = Math.min(1.0F, f27);
                float f29 = f3 * f28;
                float f30 = -f26;
                float f31 = Mth.clamp(f29, f30, f26);
                float yawStep = smoothStepImpl(((SpookyTimeAuraRotation)obj).yawStep, f31, f3);
                ((SpookyTimeAuraRotation)obj).yawStep = yawStep;
                float yawStep2 = ((SpookyTimeAuraRotation)obj).yawStep;
                obj9 = rotationYawResult + yawStep2;
                float minPitch = ((SpookyTimeAuraRotation)obj).minPitch;
                float maxPitch = ((SpookyTimeAuraRotation)obj).maxPitch;
                int i5 = minPitch != maxPitch ? (!Float.isNaN(minPitch) && !Float.isNaN(maxPitch) ? Float.compare(minPitch, maxPitch) : 1) : 0;
                if (i5 <= 0) {
                    float minPitch2 = ((SpookyTimeAuraRotation)obj).minPitch;
                    int i6 = rotationPitchResult != minPitch2
                        ? (!Float.isNaN(rotationPitchResult) && !Float.isNaN(minPitch2) ? Float.compare(rotationPitchResult, minPitch2) : 1)
                        : 0;
                    if (i6 < 0) {
                        break label145;
                    }

                    float maxPitch2 = ((SpookyTimeAuraRotation)obj).maxPitch;
                    int i7 = rotationPitchResult != maxPitch2
                        ? (!Float.isNaN(rotationPitchResult) && !Float.isNaN(maxPitch2) ? Float.compare(rotationPitchResult, maxPitch2) : -1)
                        : 0;
                    if (i7 > 0) {
                        break label145;
                    }
                }

                float minPitch3 = ((SpookyTimeAuraRotation)obj).minPitch;
                float maxPitch3 = ((SpookyTimeAuraRotation)obj).maxPitch;
                int i8 = minPitch3 != maxPitch3 ? (!Float.isNaN(minPitch3) && !Float.isNaN(maxPitch3) ? Float.compare(minPitch3, maxPitch3) : -1) : 0;
                if (i8 > 0) {
                    float obj10 = Math.abs(f4);
                    int i9 = obj10 != 0.15F ? (!Float.isNaN(obj10) && !Float.isNaN(0.15F) ? Float.compare(obj10, 0.15F) : -1) : 0;
                    if (i9 > 0) {
                        float pitchStepResult = pitchStepImpl(obj, f4);
                        rotationPitchResult += pitchStepResult;
                        break label108;
                    }
                }

                ((SpookyTimeAuraRotation)obj).pitchStep = 0.0F;
                break label108;
            }

            float minPitch4 = ((SpookyTimeAuraRotation)obj).minPitch;
            float maxPitch4 = ((SpookyTimeAuraRotation)obj).maxPitch;
            float f32 = Mth.clamp(rotationPitchResult, minPitch4, maxPitch4) - rotationPitchResult;
            float pitchStepResult2 = pitchStepImpl(obj, f32);
            rotationPitchResult += pitchStepResult2;
        }

        float obj11 = -90.0F;
        float f33 = Mth.clamp(rotationPitchResult, obj11, 90.0F);
        AuraRotationController.setRotationAnglesImpl(controller, obj9, f33);
    }

    public static void resetImpl(Object instance) {
        ((SpookyTimeAuraRotation)instance).yawStep = 0.0F;
        ((SpookyTimeAuraRotation)instance).yawGain = 0.55F;
        ((SpookyTimeAuraRotation)instance).movementSpeedScale = 1.0F;
        ((SpookyTimeAuraRotation)instance).pitchStep = 0.0F;
        Arrays.fill(((SpookyTimeAuraRotation)instance).hiddenState, 0.0F);
        refreshWeightsImpl(instance, 1.0F);
    }

    public static Object aimPointImpl(Object instance, Object box) {
        int aimPointTicks = ((SpookyTimeAuraRotation)instance).aimPointTicks - 1;
        ((SpookyTimeAuraRotation)instance).aimPointTicks = aimPointTicks;
        if (aimPointTicks <= 0) {
            float obj = ((SpookyTimeAuraRotation)instance).random.nextFloat();
            float f = ((SpookyTimeAuraRotation)instance).random.nextFloat() * 0.7F;
            float targetAimXFraction = 0.15F + f;
            ((SpookyTimeAuraRotation)instance).targetAimXFraction = targetAimXFraction;
            float f2 = ((SpookyTimeAuraRotation)instance).random.nextFloat() * 0.7F;
            float targetAimZFraction = 0.15F + f2;
            ((SpookyTimeAuraRotation)instance).targetAimZFraction = targetAimZFraction;
            float f3 = 0.45F * obj * obj;
            float targetAimYFraction = 1.0F - f3;
            ((SpookyTimeAuraRotation)instance).targetAimYFraction = targetAimYFraction;
            int i = ((SpookyTimeAuraRotation)instance).random.nextInt(25);
            int aimPointTicks2 = 10 + i;
            ((SpookyTimeAuraRotation)instance).aimPointTicks = aimPointTicks2;
        }

        float aimXFraction = ((SpookyTimeAuraRotation)instance).aimXFraction;
        float targetAimXFraction2 = ((SpookyTimeAuraRotation)instance).targetAimXFraction;
        float aimXFraction2 = ((SpookyTimeAuraRotation)instance).aimXFraction;
        float f4 = (targetAimXFraction2 - aimXFraction2) * 0.12F;
        float aimXFraction3 = aimXFraction + f4;
        ((SpookyTimeAuraRotation)instance).aimXFraction = aimXFraction3;
        float aimYFraction = ((SpookyTimeAuraRotation)instance).aimYFraction;
        float targetAimYFraction2 = ((SpookyTimeAuraRotation)instance).targetAimYFraction;
        float aimYFraction2 = ((SpookyTimeAuraRotation)instance).aimYFraction;
        float f5 = (targetAimYFraction2 - aimYFraction2) * 0.12F;
        float aimYFraction3 = aimYFraction + f5;
        ((SpookyTimeAuraRotation)instance).aimYFraction = aimYFraction3;
        float aimZFraction = ((SpookyTimeAuraRotation)instance).aimZFraction;
        float targetAimZFraction2 = ((SpookyTimeAuraRotation)instance).targetAimZFraction;
        float aimZFraction2 = ((SpookyTimeAuraRotation)instance).aimZFraction;
        float f6 = (targetAimZFraction2 - aimZFraction2) * 0.12F;
        float aimZFraction3 = aimZFraction + f6;
        ((SpookyTimeAuraRotation)instance).aimZFraction = aimZFraction3;
        double minX = ((AABB)box).minX;
        double aimXFraction4 = ((SpookyTimeAuraRotation)instance).aimXFraction;
        double maxX = ((AABB)box).maxX;
        double minX2 = ((AABB)box).minX;
        double d = maxX - minX2;
        double d2 = aimXFraction4 * d;
        double d3 = minX + d2;
        double minY = ((AABB)box).minY;
        double aimYFraction4 = ((SpookyTimeAuraRotation)instance).aimYFraction;
        double maxY = ((AABB)box).maxY;
        double minY2 = ((AABB)box).minY;
        double d4 = maxY - minY2;
        double d5 = aimYFraction4 * d4;
        double d6 = minY + d5;
        double minZ = ((AABB)box).minZ;
        double aimZFraction4 = ((SpookyTimeAuraRotation)instance).aimZFraction;
        double maxZ = ((AABB)box).maxZ;
        double minZ2 = ((AABB)box).minZ;
        double d7 = maxZ - minZ2;
        double d8 = aimZFraction4 * d7;
        double d9 = minZ + d8;
        return new Vec3(d3, d6, d9);
    }

    public static void refreshWeightsImpl(Object instance, float blend) {
        Object obj = instance;
        float f = blend;
        float[][] inputWeights = ((SpookyTimeAuraRotation)instance).inputWeights;
        int length = Array.getLength(inputWeights);

        for (int i = 0; i < length; i++) {
            Object obj2 = ((Object[])inputWeights)[i];
            int i2 = 0;

            while (true) {
                int length2 = Array.getLength(obj2);
                if (i2 >= length2) {
                    break;
                }

                float obj3 = ((float[])obj2)[i2];
                float f2 = (((SpookyTimeAuraRotation)obj).random.nextFloat() * 2.0F - 1.0F) * 2.2F;
                float f3 = Mth.lerp(f, obj3, f2);
                ((float[])obj2)[i2] = f3;
                i2++;
            }
        }

        float[][] outputWeights = ((SpookyTimeAuraRotation)obj).outputWeights;
        int length3 = Array.getLength(outputWeights);

        for (int i3 = 0; i3 < length3; i3++) {
            Object obj4 = ((Object[])outputWeights)[i3];
            int i4 = 0;

            while (true) {
                int length4 = Array.getLength(obj4);
                if (i4 >= length4) {
                    break;
                }

                float obj5 = ((float[])obj4)[i4];
                float f4 = (((SpookyTimeAuraRotation)obj).random.nextFloat() * 2.0F - 1.0F) * 1.6F;
                float f5 = Mth.lerp(f, obj5, f4);
                ((float[])obj4)[i4] = f5;
                i4++;
            }
        }

        int obj6 = ((SpookyTimeAuraRotation)obj).random.nextInt(50);
        int weightRefreshTicks = 15 + obj6;
        ((SpookyTimeAuraRotation)obj).weightRefreshTicks = weightRefreshTicks;

    }

    public static void setPitchRangeImpl(Object instance, Object range) {
        float minPitch = ((float[])range)[0];
        ((SpookyTimeAuraRotation)instance).minPitch = minPitch;
        float maxPitch = ((float[])range)[1];
        ((SpookyTimeAuraRotation)instance).maxPitch = maxPitch;
    }

    public static float smoothStepImpl(float previousStep, float desiredStep, float remainingAngle) {
        float obj = Mth.lerp(0.82F, previousStep, desiredStep);
        int i = remainingAngle != 0.0F ? (!Float.isNaN(remainingAngle) && !Float.isNaN(0.0F) ? Float.compare(remainingAngle, 0.0F) : -1) : 0;
        float f;
        if (i >= 0) {
            f = Mth.clamp(obj, 0.0F, remainingAngle);
        } else {
            f = Mth.clamp(obj, remainingAngle, 0.0F);
        }

        return f;
    }

    public static float pitchStepImpl(Object instance, float remainingAngle) {
        float movementSpeedScale = ((SpookyTimeAuraRotation)instance).movementSpeedScale;
        float f = 30.0F * movementSpeedScale;
        float f2 = ((SpookyTimeAuraRotation)instance).random.nextFloat() * 0.1F;
        float f3 = 0.62F + f2;
        float movementSpeedScale2 = ((SpookyTimeAuraRotation)instance).movementSpeedScale;
        float f4 = f3 * movementSpeedScale2;
        float f5 = Math.min(1.0F, f4);
        float f6 = remainingAngle * f5;
        float f7 = -f;
        float f8 = Mth.clamp(f6, f7, f);
        float pitchStep = smoothStepImpl(((SpookyTimeAuraRotation)instance).pitchStep, f8, remainingAngle);
        ((SpookyTimeAuraRotation)instance).pitchStep = pitchStep;
        return ((SpookyTimeAuraRotation)instance).pitchStep;
    }
}
