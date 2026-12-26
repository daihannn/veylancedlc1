package ru.veylance.client.neuro;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.util.Mth;

public final class NeuralRotationStepper {
    private static final float MAX_ATTACK_AGE_TICKS = 20.0F;
    private float[] hiddenState;
    private float attackAgeTicks = 20.0F;
    private float idleTicks;
    private float previousTargetYaw;
    private float previousTargetPitch;
    private float yawError;
    private float pitchError;
    private float previousYawError;
    private float previousPitchError;
    private float lastYawDelta;
    private float lastPitchDelta;
    private float previousYawDelta;
    private float previousPitchDelta;
    private float smoothedYawSpeed;
    private float smoothedPitchSpeed;
    private float smoothedYawAcceleration;
    private float smoothedPitchAcceleration;
    private float yawTolerance = 5.0F;
    private float pitchTolerance = 15.0F;
    private double targetDistance = 3.0;
    private boolean onTarget;
    private Object replay;
    private Object replayModelName;

    public boolean isInitialized() {
        Object instance = this;
        float[] hiddenState = ((NeuralRotationStepper)instance).hiddenState;
        return hiddenState != null;
        }

    public void initialize(NeuralRotationModel model, float yaw, float pitch, float targetYaw, float targetPitch) {
        initializeImpl(this, model, yaw, pitch, targetYaw, targetPitch);
    }

    public void reset() {
        resetImpl(this);
    }

    public void recordAttack() {
        recordAttackImpl(this);
    }

    public void tickAttackAge() {
        Object instance = this;
        float attackAgeTicks = Math.min(((NeuralRotationStepper)instance).attackAgeTicks + 1.0F, 20.0F);
        ((NeuralRotationStepper)instance).attackAgeTicks = attackAgeTicks;
        }

    public boolean step(
        NeuralRotationModel model,
        float yaw,
        float pitch,
        float targetYaw,
        float targetPitch,
        float yawTolerance,
        float pitchTolerance,
        double targetDistance,
        float desiredError,
        int maxIdleTicks,
        float sampleScale,
        int sampleAttempts,
        float deltaScale,
        float[] result
    ) {
        return stepImpl(
            this,
            model,
            yaw,
            pitch,
            targetYaw,
            targetPitch,
            yawTolerance,
            pitchTolerance,
            targetDistance,
            desiredError,
            maxIdleTicks,
            sampleScale,
            sampleAttempts,
            deltaScale,
            result
        );
    }

    public float yawSpeed() {
        return yawSpeedImpl(this);
    }

    public float pitchSpeed() {
        return pitchSpeedImpl(this);
    }

    public float yawAcceleration() {
        Object instance = this;
        float smoothedYawAcceleration = ((NeuralRotationStepper)instance).smoothedYawAcceleration;
        float f = yawSpeedImpl(instance) * 0.85F;
        float f2 = Math.max(0.15F, f);
        return Mth.clamp(smoothedYawAcceleration, 0.0F, f2);
        }

    public float pitchAcceleration() {
        Object instance = this;
        float smoothedPitchAcceleration = ((NeuralRotationStepper)instance).smoothedPitchAcceleration;
        float f = pitchSpeedImpl(instance) * 0.85F;
        float f2 = Math.max(0.1F, f);
        return Mth.clamp(smoothedPitchAcceleration, 0.0F, f2);
        }

    public static void resetImpl(Object instance) {
        ((NeuralRotationStepper)instance).hiddenState = (float[])null;
        ((NeuralRotationStepper)instance).idleTicks = 0.0F;
    }

    public static void initializeImpl(Object instance, Object model, float yaw, float pitch, float targetYaw, float targetPitch) {
        Object hiddenState = NeuralRotationModel.newHiddenStateImpl(model);
        ((NeuralRotationStepper)instance).hiddenState = (float[])hiddenState;
        ((NeuralRotationStepper)instance).previousTargetYaw = targetYaw;
        ((NeuralRotationStepper)instance).previousTargetPitch = targetPitch;
        ((NeuralRotationStepper)instance).idleTicks = 0.0F;
        ((NeuralRotationStepper)instance).lastYawDelta = 0.0F;
        ((NeuralRotationStepper)instance).lastPitchDelta = 0.0F;
        ((NeuralRotationStepper)instance).previousYawDelta = 0.0F;
        ((NeuralRotationStepper)instance).previousPitchDelta = 0.0F;
        ((NeuralRotationStepper)instance).smoothedYawSpeed = 0.0F;
        ((NeuralRotationStepper)instance).smoothedPitchSpeed = 0.0F;
        ((NeuralRotationStepper)instance).smoothedYawAcceleration = 0.0F;
        ((NeuralRotationStepper)instance).smoothedPitchAcceleration = 0.0F;
        float f = Mth.wrapDegrees(targetYaw - yaw);
        ((NeuralRotationStepper)instance).previousYawError = f;
        ((NeuralRotationStepper)instance).yawError = f;
        float f2 = targetPitch - pitch;
        ((NeuralRotationStepper)instance).previousPitchError = f2;
        ((NeuralRotationStepper)instance).pitchError = f2;
        ((NeuralRotationStepper)instance).onTarget = false;
        if (((NeuralRotationStepper)instance).replay != null && ((NeuralRotationStepper)instance).replayModelName != null) {
            Object replayModelName = ((NeuralRotationStepper)instance).replayModelName;
            String name = ((NeuralRotationModel)model).name;
            if (((String)replayModelName).equals(name)) {
                return;
            }
        }

        NeuralRotationReplay replay = NeuralRotationReplay.load(((NeuralRotationModel)model).name);
        ((NeuralRotationStepper)instance).replay = replay;
        String replayModelName2 = ((NeuralRotationModel)model).name;
        ((NeuralRotationStepper)instance).replayModelName = replayModelName2;
    }

    public static void recordAttackImpl(Object instance) {
        ((NeuralRotationStepper)instance).attackAgeTicks = 0.0F;
    }

    public static float pitchSpeedImpl(Object instance) {
        float obj = Math.max(NeuralRotationModel.gcd(), 0.05F);
        float smoothedPitchSpeed = ((NeuralRotationStepper)instance).smoothedPitchSpeed;
        int i = smoothedPitchSpeed != 1.0E-4F
            ? (!Float.isNaN(smoothedPitchSpeed) && !Float.isNaN(1.0E-4F) ? Float.compare(smoothedPitchSpeed, 1.0E-4F) : -1)
            : 0;
        float f;
        if (i > 0) {
            f = ((NeuralRotationStepper)instance).smoothedPitchSpeed;
        } else {
            f = Math.abs(((NeuralRotationStepper)instance).lastPitchDelta);
        }

        return Mth.clamp(f, obj, 30.0F);
    }

    public static float yawSpeedImpl(Object instance) {
        float obj = Math.max(NeuralRotationModel.gcd(), 0.05F);
        float smoothedYawSpeed = ((NeuralRotationStepper)instance).smoothedYawSpeed;
        int i = smoothedYawSpeed != 1.0E-4F ? (!Float.isNaN(smoothedYawSpeed) && !Float.isNaN(1.0E-4F) ? Float.compare(smoothedYawSpeed, 1.0E-4F) : -1) : 0;
        float f;
        if (i > 0) {
            f = ((NeuralRotationStepper)instance).smoothedYawSpeed;
        } else {
            f = Math.abs(((NeuralRotationStepper)instance).lastYawDelta);
        }

        return Mth.clamp(f, obj, 45.0F);
    }

    public static boolean stepImpl(
        Object instance,
        Object model,
        float yaw,
        float pitch,
        float targetYaw,
        float targetPitch,
        float f,
        float f2,
        double d,
        float desiredError,
        int maxIdleTicks,
        float sampleScale,
        int sampleAttempts,
        float deltaScale,
        Object result
    ) {
        Object obj = instance;
        Object obj2 = model;
        float f3 = desiredError;
        float f4 = sampleScale;
        int i = sampleAttempts;
        float f5 = deltaScale;
        if (model == null) {
            return false;
        }

        if (((NeuralRotationStepper)instance).hiddenState == null) {
            initializeImpl(instance, model, yaw, pitch, targetYaw, targetPitch);
        }

        float obj3;
        float f8;
        float f9;
        float lastYawDelta;
        float f10;
        boolean flag;
        label233: {
            ((NeuralRotationStepper)instance).yawTolerance = f;
            ((NeuralRotationStepper)instance).pitchTolerance = f2;
            ((NeuralRotationStepper)instance).targetDistance = d;
            obj3 = NeuralRotationModel.gcd();
            float previousTargetYaw = ((NeuralRotationStepper)instance).previousTargetYaw;
            float f6 = Mth.wrapDegrees(targetYaw - previousTargetYaw);
            float previousTargetPitch = ((NeuralRotationStepper)instance).previousTargetPitch;
            float f7 = targetPitch - previousTargetPitch;
            ((NeuralRotationStepper)instance).previousTargetYaw = targetYaw;
            ((NeuralRotationStepper)instance).previousTargetPitch = targetPitch;
            f8 = Mth.wrapDegrees(targetYaw - yaw);
            f9 = targetPitch - pitch;
            Object featuresResult = featuresImpl(instance, model, f6, f7);
            float[] hiddenState = ((NeuralRotationStepper)instance).hiddenState;
            Object forwardResult = NeuralRotationModel.forwardImpl(model, featuresResult, hiddenState);
            lastYawDelta = 0.0F;
            f10 = 0.0F;
            float idleTicks = ((NeuralRotationStepper)instance).idleTicks;
            int freezeCutResult = NeuralRotationModel.freezeCutImpl(model);
            float f11 = Math.min(maxIdleTicks, freezeCutResult);
            int i2 = idleTicks != f11 ? (!Float.isNaN(idleTicks) && !Float.isNaN(f11) ? Float.compare(idleTicks, f11) : -1) : 0;
            flag = i2 >= 0;
            ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
            if (!flag) {
                float obj4 = threadLocalRandom.nextFloat();
                float f12 = NeuralRotationModel.sigmoid(((float[])forwardResult)[0]);
                int i3 = obj4 != f12 ? (!Float.isNaN(obj4) && !Float.isNaN(f12) ? Float.compare(obj4, f12) : -1) : 0;
                if (i3 < 0) {
                    break label233;
                }
            }

            float maxValue = Float.MAX_VALUE;

            while (i > 0) {
                float obj5 = threadLocalRandom.nextFloat();
                int selectMixtureResult = NeuralRotationModel.selectMixtureImpl(obj2, forwardResult, obj5);
                int i4 = 6 * selectMixtureResult;
                int i5 = 1 + i4;
                int i6 = i5 + 5;
                float f13 = NeuralRotationModel.boundedCorrelation(((float[])forwardResult)[i6]);
                float f14 = f13 * f13;
                float f15 = 1.0F - f14;
                float f16 = (float)Math.sqrt(Math.max(0.0F, f15));
                float f17 = NeuralRotationModel.gaussian();
                float f18 = f13 * f17;
                float f19 = NeuralRotationModel.gaussian();
                float f20 = f16 * f19;
                float f21 = f18 + f20;
                int i7 = i5 + 1;
                float f22 = ((float[])forwardResult)[i7];
                int i8 = i5 + 3;
                float f23 = ((float[])forwardResult)[i8];
                float sampleDeltaResult = NeuralRotationModel.sampleDeltaImpl(obj2, f22, f23, true, f17, f4);
                float quantizeDeltaResult = quantizeDeltaImpl(f5 * sampleDeltaResult, obj3);
                int i9 = i5 + 2;
                float f24 = ((float[])forwardResult)[i9];
                int i10 = i5 + 4;
                float f25 = ((float[])forwardResult)[i10];
                float sampleDeltaResult2 = NeuralRotationModel.sampleDeltaImpl(obj2, f24, f25, false, f21, f4);
                float quantizeDeltaResult2 = quantizeDeltaImpl(f5 * sampleDeltaResult2, obj3);
                float f26 = Mth.wrapDegrees(f8 - quantizeDeltaResult);
                float yawTolerance = ((NeuralRotationStepper)obj).yawTolerance;
                double d2 = f26 / yawTolerance;
                float f27 = f9 - quantizeDeltaResult2;
                float pitchTolerance = ((NeuralRotationStepper)obj).pitchTolerance;
                double d3 = f27 / pitchTolerance;
                float f28 = Math.abs((float)Math.hypot(d2, d3) - f3);
                int i11 = f28 != maxValue ? (!Float.isNaN(f28) && !Float.isNaN(maxValue) ? Float.compare(f28, maxValue) : 1) : 0;
                if (i11 < 0) {
                    maxValue = f28;
                    lastYawDelta = quantizeDeltaResult;
                    f10 = quantizeDeltaResult2;
                }

                i--;
            }
        }

        if (flag) {
            int obj6 = lastYawDelta != 0.0F ? (!Float.isNaN(lastYawDelta) && !Float.isNaN(0.0F) ? Float.compare(lastYawDelta, 0.0F) : -1) : 0;
            if (obj6 == 0) {
                int obj7 = f10 != 0.0F ? (!Float.isNaN(f10) && !Float.isNaN(0.0F) ? Float.compare(f10, 0.0F) : -1) : 0;
                if (obj7 == 0) {
                    float obj8 = Math.abs(f8);
                    float f29 = Math.abs(f9);
                    int i12 = obj8 != f29 ? (!Float.isNaN(obj8) && !Float.isNaN(f29) ? Float.compare(obj8, f29) : -1) : 0;
                    if (i12 >= 0) {
                        lastYawDelta = Math.copySign(obj3, f8);
                    } else {
                        f10 = Math.copySign(obj3, f9);
                    }
                }
            }
        }

        if (((NeuralRotationStepper)obj).replay != null && NeuralRotationReplay.availableImpl(((NeuralRotationStepper)obj).replay)) {
            float[] obj9 = new float[]{lastYawDelta, f10};
            Object replay = ((NeuralRotationStepper)obj).replay;
            boolean onTarget = ((NeuralRotationStepper)obj).onTarget;
            float attackAgeTicks = ((NeuralRotationStepper)obj).attackAgeTicks;
            NeuralRotationReplay.blendImpl(replay, obj9, f8, f9, d, onTarget, attackAgeTicks);
            lastYawDelta = obj9[0];
            f10 = obj9[1];
        }

        float idleTicks2;
        label164: {
            int obj10 = lastYawDelta != 0.0F ? (!Float.isNaN(lastYawDelta) && !Float.isNaN(0.0F) ? Float.compare(lastYawDelta, 0.0F) : -1) : 0;
            if (obj10 == 0) {
                int obj11 = f10 != 0.0F ? (!Float.isNaN(f10) && !Float.isNaN(0.0F) ? Float.compare(f10, 0.0F) : -1) : 0;
                if (obj11 == 0) {
                    idleTicks2 = ((NeuralRotationStepper)obj).idleTicks + 1.0F;
                    break label164;
                }
            }

            idleTicks2 = 0.0F;
        }

        ((NeuralRotationStepper)obj).idleTicks = idleTicks2;
        float f30 = pitch + f10;
        float f31 = -90.0F;
        float f32 = Mth.clamp(f30, f31, 90.0F);
        float lastPitchDelta = f32 - pitch;
        float lastYawDelta2 = ((NeuralRotationStepper)obj).lastYawDelta;
        float f33 = lastYawDelta - lastYawDelta2;
        float lastPitchDelta2 = ((NeuralRotationStepper)obj).lastPitchDelta;
        float f34 = lastPitchDelta - lastPitchDelta2;
        float f35 = Math.abs(lastYawDelta);
        int i13 = f35 != 1.0E-4F ? (!Float.isNaN(f35) && !Float.isNaN(1.0E-4F) ? Float.compare(f35, 1.0E-4F) : -1) : 0;
        if (i13 > 0) {
            float smoothedYawSpeed = ((NeuralRotationStepper)obj).smoothedYawSpeed;
            float f36 = Math.abs(lastYawDelta);
            float smoothedYawSpeed2 = ((NeuralRotationStepper)obj).smoothedYawSpeed;
            float f37 = (f36 - smoothedYawSpeed2) * 0.24F;
            float smoothedYawSpeed3 = smoothedYawSpeed + f37;
            ((NeuralRotationStepper)obj).smoothedYawSpeed = smoothedYawSpeed3;
        }

        float obj12 = Math.abs(lastPitchDelta);
        int i14 = obj12 != 1.0E-4F ? (!Float.isNaN(obj12) && !Float.isNaN(1.0E-4F) ? Float.compare(obj12, 1.0E-4F) : -1) : 0;
        if (i14 > 0) {
            float smoothedPitchSpeed = ((NeuralRotationStepper)obj).smoothedPitchSpeed;
            float f38 = Math.abs(lastPitchDelta);
            float smoothedPitchSpeed2 = ((NeuralRotationStepper)obj).smoothedPitchSpeed;
            float f39 = (f38 - smoothedPitchSpeed2) * 0.24F;
            float smoothedPitchSpeed3 = smoothedPitchSpeed + f39;
            ((NeuralRotationStepper)obj).smoothedPitchSpeed = smoothedPitchSpeed3;
        }

        boolean onTarget2;
        label132: {
            float smoothedYawAcceleration = ((NeuralRotationStepper)obj).smoothedYawAcceleration;
            float f40 = Math.abs(f33) * 0.55F;
            float smoothedYawAcceleration2 = ((NeuralRotationStepper)obj).smoothedYawAcceleration;
            float f41 = (f40 - smoothedYawAcceleration2) * 0.3F;
            float smoothedYawAcceleration3 = smoothedYawAcceleration + f41;
            ((NeuralRotationStepper)obj).smoothedYawAcceleration = smoothedYawAcceleration3;
            float smoothedPitchAcceleration = ((NeuralRotationStepper)obj).smoothedPitchAcceleration;
            float f42 = Math.abs(f34) * 0.55F;
            float smoothedPitchAcceleration2 = ((NeuralRotationStepper)obj).smoothedPitchAcceleration;
            float f43 = (f42 - smoothedPitchAcceleration2) * 0.3F;
            float smoothedPitchAcceleration3 = smoothedPitchAcceleration + f43;
            ((NeuralRotationStepper)obj).smoothedPitchAcceleration = smoothedPitchAcceleration3;
            float previousYawDelta = ((NeuralRotationStepper)obj).lastYawDelta;
            ((NeuralRotationStepper)obj).previousYawDelta = previousYawDelta;
            float previousPitchDelta = ((NeuralRotationStepper)obj).lastPitchDelta;
            ((NeuralRotationStepper)obj).previousPitchDelta = previousPitchDelta;
            ((NeuralRotationStepper)obj).lastYawDelta = lastYawDelta;
            ((NeuralRotationStepper)obj).lastPitchDelta = lastPitchDelta;
            float previousYawError = ((NeuralRotationStepper)obj).yawError;
            ((NeuralRotationStepper)obj).previousYawError = previousYawError;
            float previousPitchError = ((NeuralRotationStepper)obj).pitchError;
            ((NeuralRotationStepper)obj).previousPitchError = previousPitchError;
            float f44 = yaw + lastYawDelta;
            float yawError = Mth.wrapDegrees(targetYaw - f44);
            ((NeuralRotationStepper)obj).yawError = yawError;
            float pitchError = targetPitch - f32;
            ((NeuralRotationStepper)obj).pitchError = pitchError;
            float f45 = Math.abs(((NeuralRotationStepper)obj).yawError);
            float yawTolerance2 = ((NeuralRotationStepper)obj).yawTolerance;
            int i15 = f45 != yawTolerance2 ? (!Float.isNaN(f45) && !Float.isNaN(yawTolerance2) ? Float.compare(f45, yawTolerance2) : 1) : 0;
            if (i15 <= 0) {
                float obj13 = Math.abs(((NeuralRotationStepper)obj).pitchError);
                float pitchTolerance2 = ((NeuralRotationStepper)obj).pitchTolerance;
                int i16 = obj13 != pitchTolerance2
                    ? (!Float.isNaN(obj13) && !Float.isNaN(pitchTolerance2) ? Float.compare(obj13, pitchTolerance2) : 1)
                    : 0;
                if (i16 <= 0) {
                    onTarget2 = true;
                    break label132;
                }
            }

            onTarget2 = false;
        }

        ((NeuralRotationStepper)obj).onTarget = onTarget2;
        ((float[])result)[0] = lastYawDelta;
        ((float[])result)[1] = lastPitchDelta;
        return true;
    }

    public static Object featuresImpl(Object stepper, Object model, float targetYawDelta, float targetPitchDelta) {
        float[] obj = new float[17];
        float normalizeFeatureResult = normalizeFeatureImpl(((NeuralRotationStepper)stepper).yawError);
        obj[0] = normalizeFeatureResult;
        float normalizeFeatureResult2 = normalizeFeatureImpl(((NeuralRotationStepper)stepper).pitchError);
        obj[1] = normalizeFeatureResult2;
        float yawError = ((NeuralRotationStepper)stepper).yawError;
        float previousYawError = ((NeuralRotationStepper)stepper).previousYawError;
        float normalizeFeatureResult3 = normalizeFeatureImpl(Mth.wrapDegrees(yawError - previousYawError));
        obj[2] = normalizeFeatureResult3;
        float pitchError = ((NeuralRotationStepper)stepper).pitchError;
        float previousPitchError = ((NeuralRotationStepper)stepper).previousPitchError;
        float normalizeFeatureResult4 = normalizeFeatureImpl(pitchError - previousPitchError);
        obj[3] = normalizeFeatureResult4;
        float normalizeFeatureResult5 = normalizeFeatureImpl(targetYawDelta);
        obj[4] = normalizeFeatureResult5;
        float normalizeFeatureResult6 = normalizeFeatureImpl(targetPitchDelta);
        obj[5] = normalizeFeatureResult6;
        float normalizeFeatureResult7 = normalizeFeatureImpl(((NeuralRotationStepper)stepper).lastYawDelta);
        obj[6] = normalizeFeatureResult7;
        float normalizeFeatureResult8 = normalizeFeatureImpl(((NeuralRotationStepper)stepper).lastPitchDelta);
        obj[7] = normalizeFeatureResult8;
        float normalizeFeatureResult9 = normalizeFeatureImpl(((NeuralRotationStepper)stepper).previousYawDelta);
        obj[8] = normalizeFeatureResult9;
        float normalizeFeatureResult10 = normalizeFeatureImpl(((NeuralRotationStepper)stepper).previousPitchDelta);
        obj[9] = normalizeFeatureResult10;
        float yawError2 = ((NeuralRotationStepper)stepper).yawError;
        float yawTolerance = ((NeuralRotationStepper)stepper).yawTolerance;
        float normalizeFeatureResult11 = normalizeFeatureImpl(yawError2 / yawTolerance);
        obj[10] = normalizeFeatureResult11;
        float pitchError2 = ((NeuralRotationStepper)stepper).pitchError;
        float pitchTolerance = ((NeuralRotationStepper)stepper).pitchTolerance;
        float normalizeFeatureResult12 = normalizeFeatureImpl(pitchError2 / pitchTolerance);
        obj[11] = normalizeFeatureResult12;
        float f = (float)Math.log(Math.max(((NeuralRotationStepper)stepper).targetDistance, 0.05) + 0.5) / 2.0F;
        obj[12] = f;
        float f2 = (float)Math.log(((NeuralRotationStepper)stepper).yawTolerance) / 3.0F;
        obj[13] = f2;
        boolean onTarget = ((NeuralRotationStepper)stepper).onTarget;
        float f3;
        if (onTarget) {
            f3 = 1.0F;
        } else {
            f3 = 0.0F;
        }

        obj[14] = f3;
        float f4 = ((NeuralRotationStepper)stepper).attackAgeTicks / 20.0F;
        obj[15] = f4;
        float idleTicks = ((NeuralRotationStepper)stepper).idleTicks;
        float freezeCutResult = NeuralRotationModel.freezeCutImpl(model);
        float f5 = idleTicks / freezeCutResult;
        obj[16] = f5;
        return obj;
    }

    public static float quantizeDeltaImpl(float delta, float gcd) {
        float obj = delta;
        int i = gcd != 0.0F ? (!Float.isNaN(gcd) && !Float.isNaN(0.0F) ? Float.compare(gcd, 0.0F) : -1) : 0;
        if (i > 0) {
            obj = Math.round(delta / gcd) * gcd;
        }

        return obj;
    }

    public static float normalizeFeatureImpl(float value) {
        double obj = value;
        double d = Math.sqrt(value * value + 1.0);
        return (float)(Math.log(obj + d) / 3.0);
    }
}
