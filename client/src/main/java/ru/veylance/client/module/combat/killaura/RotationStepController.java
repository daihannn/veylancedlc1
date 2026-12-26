package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.neuro.NeuralRotationModel;
import ru.veylance.client.neuro.NeuralRotationService;
import ru.veylance.client.neuro.NeuralRotationStepper;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.util.Mth;

public final class RotationStepController {
    private static final float ERROR_SCALE = 0.45F;
    private static final float SAMPLE_SCALE = 0.7F;
    private static final float DELTA_SCALE = 1.1F;
    private static final int MAX_IDLE_TICKS = 12;
    private static final int SAMPLE_ATTEMPTS = 6;
    private final NeuralRotationStepper stepper;
    private final float[] neuralDelta;
    private Object lastModel;
    private float maximumSpeed;
    private float distanceGain;
    private float previousSpeed;
    private float acceleration;
    private boolean fast;
    private int pauseTicks;

    public RotationStepController() {
        this.stepper = new NeuralRotationStepper();
        this.neuralDelta = new float[2];
    }

    public void reset() {
        Object instance = this;
        resetModeImpl(instance, false);
        }

    public void reset(boolean fast) {
        resetModeImpl(this, fast);
    }

    public float[] step(float yaw, float pitch, float targetYaw, float targetPitch) {
        return (float[])stepImpl(this, yaw, pitch, targetYaw, targetPitch);
    }

    public static boolean arrived(float yaw, float pitch, float targetYaw, float targetPitch, float tolerance) {
        float obj = MouseRotationQuantizer.gcd() * 1.5F;
        float f = Math.max(tolerance, obj);
        float f2 = Math.abs(Mth.wrapDegrees(targetYaw - yaw));
        int i = f2 != f ? (!Float.isNaN(f2) && !Float.isNaN(f) ? Float.compare(f2, f) : 1) : 0;
        if (i > 0) {
            return false;
        }

        float obj2 = Math.abs(targetPitch - pitch);
        int i2 = obj2 != f ? (!Float.isNaN(obj2) && !Float.isNaN(f) ? Float.compare(obj2, f) : 1) : 0;
        return i2 <= 0;
        }

    public static void resetModeImpl(Object instance, boolean fast) {
        boolean obj = fast;
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        NeuralRotationStepper.resetImpl(((RotationStepController)instance).stepper);
        ((RotationStepController)instance).fast = fast;
        float maximumSpeed;
        if (obj) {
            float obj2 = threadLocalRandom.nextFloat() * 30.0F;
            maximumSpeed = 38.0F + obj2;
        } else {
            float obj3 = threadLocalRandom.nextFloat() * 26.0F;
            maximumSpeed = 16.0F + obj3;
        }

        ((RotationStepController)instance).maximumSpeed = maximumSpeed;
        float distanceGain;
        if (obj) {
            float obj4 = threadLocalRandom.nextFloat() * 0.22F;
            distanceGain = 0.48F + obj4;
        } else {
            float obj5 = threadLocalRandom.nextFloat() * 0.28F;
            distanceGain = 0.3F + obj5;
        }

        ((RotationStepController)instance).distanceGain = distanceGain;
        float acceleration;
        if (obj) {
            float obj6 = threadLocalRandom.nextFloat() * 10.0F;
            acceleration = 14.0F + obj6;
        } else {
            float obj7 = threadLocalRandom.nextFloat() * 5.0F;
            acceleration = 5.0F + obj7;
        }

        ((RotationStepController)instance).acceleration = acceleration;
        ((RotationStepController)instance).previousSpeed = 0.0F;
        ((RotationStepController)instance).pauseTicks = 0;
    }

    public static Object stepImpl(Object instance, float yaw, float pitch, float targetYaw, float targetPitch) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        float f = Mth.wrapDegrees(targetYaw - yaw);
        float f2 = targetPitch - pitch;
        float f3 = f * f;
        float f4 = f2 * f2;
        float f5 = (float)Math.sqrt(f3 + f4);
        int i = f5 != 0.001F ? (!Float.isNaN(f5) && !Float.isNaN(0.001F) ? Float.compare(f5, 0.001F) : 1) : 0;
        if (i < 0) {
            ((RotationStepController)instance).previousSpeed = 0.0F;
            return new float[]{yaw, pitch};
        }

        if (((RotationStepController)instance).pauseTicks > 0) {
            int pauseTicks = ((RotationStepController)instance).pauseTicks - 1;
            ((RotationStepController)instance).pauseTicks = pauseTicks;
            float previousSpeed = ((RotationStepController)instance).previousSpeed * 0.4F;
            ((RotationStepController)instance).previousSpeed = previousSpeed;
            return new float[]{yaw, pitch};
        }

        if (!((RotationStepController)instance).fast) {
            int obj2 = f5 != 10.0F ? (!Float.isNaN(f5) && !Float.isNaN(10.0F) ? Float.compare(f5, 10.0F) : -1) : 0;
            if (obj2 > 0) {
                float previousSpeed2 = ((RotationStepController)instance).previousSpeed;
                int i2 = previousSpeed2 != 4.0F ? (!Float.isNaN(previousSpeed2) && !Float.isNaN(4.0F) ? Float.compare(previousSpeed2, 4.0F) : -1) : 0;
                if (i2 > 0) {
                    float obj3 = obj.nextFloat();
                    int i3 = obj3 != 0.07F ? (!Float.isNaN(obj3) && !Float.isNaN(0.07F) ? Float.compare(obj3, 0.07F) : 1) : 0;
                    if (i3 < 0) {
                        ((RotationStepController)instance).pauseTicks = 1;
                    }
                }
            }
        }

        float obj4;
        float f16;
        label126: {
            float maximumSpeed = ((RotationStepController)instance).maximumSpeed;
            float distanceGain = ((RotationStepController)instance).distanceGain;
            float f6 = obj.nextFloat() * 0.14F;
            float f7 = distanceGain + f6;
            float f8 = f5 * f7 + 1.2F;
            float f9 = Math.min(maximumSpeed, f8);
            float previousSpeed3 = ((RotationStepController)instance).previousSpeed;
            float f10 = obj.nextFloat() * 0.35F;
            float f11 = 1.45F + f10;
            float f12 = previousSpeed3 * f11;
            float acceleration = ((RotationStepController)instance).acceleration;
            float f13 = f12 + acceleration;
            float f14 = Math.min(f9, f13);
            float f15 = Math.min(f5, f14);
            obj4 = f / f5 * f15;
            f16 = f2 / f5 * f15;
            Object activeModelResult = activeModelImpl(instance);
            if (activeModelResult != null) {
                NeuralRotationStepper stepper = ((RotationStepController)instance).stepper;
                float f17 = obj.nextFloat();
                float errorAtResult = NeuralRotationModel.errorAtImpl(activeModelResult, f17);
                float f18 = 0.45F * errorAtResult;
                float[] neuralDelta = ((RotationStepController)instance).neuralDelta;
                if (NeuralRotationStepper.stepImpl(
                    stepper, activeModelResult, yaw, pitch, targetYaw, targetPitch, 3.0F, 3.0F, 3.0, f18, 12, 0.7F, 6, 1.1F, neuralDelta
                )) {
                    boolean fast = ((RotationStepController)instance).fast;
                    float f19;
                    if (fast) {
                        float obj5 = obj.nextFloat() * 0.2F;
                        f19 = 0.25F + obj5;
                    } else {
                        float obj6 = obj.nextFloat() * 0.25F;
                        f19 = 0.45F + obj6;
                    }

                    float obj7 = ((RotationStepController)instance).neuralDelta[0];
                    obj4 = Mth.lerp(f19, obj4, obj7);
                    float f20 = ((RotationStepController)instance).neuralDelta[1];
                    f16 = Mth.lerp(f19, f16, f20);
                    float f21 = obj4 * obj4;
                    float f22 = f16 * f16;
                    float f23 = (float)Math.sqrt(f21 + f22);
                    float f24 = ((RotationStepController)instance).maximumSpeed * 1.25F;
                    float f25 = Math.min(f5, f24);
                    int i4 = f23 != f25 ? (!Float.isNaN(f23) && !Float.isNaN(f25) ? Float.compare(f23, f25) : -1) : 0;
                    if (i4 > 0) {
                        float obj8 = f25 / f23;
                        obj4 *= obj8;
                        float f26 = f25 / f23;
                        f16 *= f26;
                    }
                    break label126;
                }
            }

            float obj9 = f5 - f15;
            int i5 = obj9 != 2.0F ? (!Float.isNaN(obj9) && !Float.isNaN(2.0F) ? Float.compare(obj9, 2.0F) : -1) : 0;
            if (i5 > 0) {
                float obj10 = f15 * 0.07F;
                float f27 = (float)obj.nextGaussian() * obj10;
                obj4 += f27;
                float f28 = (float)obj.nextGaussian() * obj10 * 0.6F;
                f16 += f28;
            }
        }

        float obj11 = obj4 * obj4;
        float f29 = f16 * f16;
        float previousSpeed4 = (float)Math.sqrt(obj11 + f29);
        ((RotationStepController)instance).previousSpeed = previousSpeed4;
        float f30 = MouseRotationQuantizer.quantizeDelta(obj4);
        float f31 = MouseRotationQuantizer.quantizeDelta(f16);
        float[] floats = new float[2];
        float f32 = yaw + f30;
        floats[0] = f32;
        float f33 = pitch + f31;
        float f34 = -90.0F;
        float f35 = Mth.clamp(f33, f34, 90.0F);
        floats[1] = f35;
        return floats;
    }

    public static Object activeModelImpl(Object controller) {
        NeuralRotationService obj = NeuralRotationService.get();
        if (!NeuralRotationService.isRecordingImpl(obj) && !NeuralRotationService.isTrainingImpl(obj)) {
            Object currentResult = NeuralRotationService.currentImpl(obj);
            Object lastModel = ((RotationStepController)controller).lastModel;
            if (currentResult != lastModel) {
                ((RotationStepController)controller).lastModel = currentResult;
                NeuralRotationStepper.resetImpl(((RotationStepController)controller).stepper);
            }

            return ((RotationStepController)controller).lastModel;
        } else {
            return null;
        }
    }
}
