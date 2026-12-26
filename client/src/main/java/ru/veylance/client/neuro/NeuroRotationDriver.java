package ru.veylance.client.neuro;
import ru.veylance.client.module.combat.killaura.AimMath;

import java.util.Random;

public final class NeuroRotationDriver {
    private static final float MAX_YAW_STEP = 40.0F;
    private static final float MAX_PITCH_STEP = 28.0F;
    private static final float MAX_URGENT_YAW_STEP = 54.0F;
    private static final float MAX_URGENT_PITCH_STEP = 38.0F;
    private final AimMath.History history;
    private final NeuroMotionReplay.Cursor replayCursor;
    private final float[] features;
    private final Random random;
    private Object currentModel;
    private Object work;
    private boolean usingReplay;
    private int outsideTargetTicks;

    public NeuroRotationDriver(Random rng) {
        this.history = new AimMath.History();
        this.replayCursor = new NeuroMotionReplay.Cursor();
        this.features = new float[29];
        this.random = rng;
    }

    public void reset() {
        resetImpl(this);
    }

    public void onAttack() {
        onAttackImpl(this);
    }

    public void recordCorrection(float yawDelta, float pitchDelta) {
        recordCorrectionImpl(this, yawDelta, pitchDelta);
    }

    public boolean usingReplay() {
        return usingReplayImpl(this);
    }

    public int run() {
        return runImpl(this);
    }

    public void step(NeuroRotationModel model, float yaw, float pitch, float[] targetBounds, float cooldown, boolean onGround, float mouseStep, float[] output) {
        stepImpl(this, model, yaw, pitch, targetBounds, cooldown, onGround, mouseStep, output);
    }

    public void stepWithAttackState(
        NeuroRotationModel model,
        float yaw,
        float pitch,
        float[] targetBounds,
        float cooldown,
        boolean onGround,
        boolean attackReady,
        boolean urgent,
        float mouseStep,
        float[] output
    ) {
        stepWithAttackStateImpl(this, model, yaw, pitch, targetBounds, cooldown, onGround, attackReady, urgent, mouseStep, output);
    }

    public static void resetImpl(Object instance) {
        AimMath.History.resetImpl(((NeuroRotationDriver)instance).history);
        NeuroMotionReplay.Cursor.resetImpl(((NeuroRotationDriver)instance).replayCursor);
        ((NeuroRotationDriver)instance).outsideTargetTicks = 0;
    }

    public static int runImpl(Object instance) {
        return NeuroMotionReplay.Cursor.runImpl(((NeuroRotationDriver)instance).replayCursor);
    }

    public static boolean usingReplayImpl(Object instance) {
        return ((NeuroRotationDriver)instance).usingReplay;
    }

    public static void onAttackImpl(Object instance) {
        AimMath.History.execStep67(((NeuroRotationDriver)instance).history);
    }

    public static void recordCorrectionImpl(Object instance, float yawDelta, float pitchDelta) {
        AimMath.History.execStep383(((NeuroRotationDriver)instance).history, yawDelta, pitchDelta);
    }

    public static void stepImpl(
        Object instance, Object model, float yaw, float pitch, Object targetBounds, float cooldown, boolean onGround, float mouseStep, Object output
    ) {
        boolean obj;
        boolean flag;
        label31: {
            obj = false;
            int i = cooldown != 0.72F ? (!Float.isNaN(cooldown) && !Float.isNaN(0.72F) ? Float.compare(cooldown, 0.72F) : -1) : 0;
            if (i >= 0) {
                float obj2 = ((float[])targetBounds)[4];
                int i2 = obj2 != 3.5F ? (!Float.isNaN(obj2) && !Float.isNaN(3.5F) ? Float.compare(obj2, 3.5F) : 1) : 0;
                if (i2 <= 0) {
                    flag = true;
                    break label31;
                }
            }

            flag = false;
        }

        stepWithAttackStateImpl(instance, model, yaw, pitch, targetBounds, cooldown, onGround, obj, flag, mouseStep, output);
    }

    public static void stepWithAttackStateImpl(
        Object instance,
        Object model,
        float yaw,
        float pitch,
        Object targetBounds,
        float cooldown,
        boolean onGround,
        boolean attackReady,
        boolean urgent,
        float mouseStep,
        Object output
    ) {
        boolean obj = attackReady;
        boolean flag = urgent;
        Object currentModel = ((NeuroRotationDriver)instance).currentModel;
        if (model != currentModel) {
            ((NeuroRotationDriver)instance).currentModel = model;
            Object work = NeuroRotationModel.newWorkImpl(model);
            ((NeuroRotationDriver)instance).work = work;
            resetImpl(instance);
        }

        float obj2;
        float f2;
        float f3;
        float f4;
        float f5;
        boolean flag2;
        float f;
        label193: {
            f = AimMath.wrapDegrees(((float[])targetBounds)[0] - yaw);
            obj2 = ((float[])targetBounds)[1] - pitch;
            f2 = ((float[])targetBounds)[2];
            f3 = ((float[])targetBounds)[3];
            f4 = Math.min(f2, 26.0F);
            f5 = Math.min(f3, 20.0F);
            float f6 = Math.abs(f);
            int i = f6 != f4 ? (!Float.isNaN(f6) && !Float.isNaN(f4) ? Float.compare(f6, f4) : 1) : 0;
            if (i <= 0) {
                float obj3 = Math.abs(obj2);
                int i2 = obj3 != f5 ? (!Float.isNaN(obj3) && !Float.isNaN(f5) ? Float.compare(obj3, f5) : 1) : 0;
                if (i2 <= 0) {
                    flag2 = true;
                    break label193;
                }
            }

            flag2 = false;
        }

        int outsideTargetTicks;
        if (flag2) {
            outsideTargetTicks = 0;
        } else {
            outsideTargetTicks = ((NeuroRotationDriver)instance).outsideTargetTicks + 1;
        }

        ((NeuroRotationDriver)instance).outsideTargetTicks = outsideTargetTicks;
        boolean flag3;
        boolean flag4;
        if (!obj && !flag) {
            flag3 = false;
            flag4 = false;
        } else {
            flag3 = true;
            flag4 = true;
        }

        int obj4 = Math.min(NeuroRotationModel.maxStillTicksImpl(model), 6);
        boolean flag6;
        boolean flag5;
        if (flag2 && !obj && AimMath.History.runStep227(((NeuroRotationDriver)instance).history) < obj4) {
            flag5 = true;
            flag6 = true;
        } else {
            flag5 = false;
            flag6 = false;
        }

        label169: {
            AimMath.History history = ((NeuroRotationDriver)instance).history;
            float f7 = ((float[])targetBounds)[0];
            float f8 = ((float[])targetBounds)[1];
            float f9 = ((float[])targetBounds)[4];
            float[] features = ((NeuroRotationDriver)instance).features;
            AimMath.History.featuresImpl(history, yaw, pitch, f7, f8, f2, f3, f9, cooldown, onGround, features);
            if (NeuroRotationModel.motionReplayImpl(model) != null) {
                Object motionReplayResult = NeuroRotationModel.motionReplayImpl(model);
                float[] features2 = ((NeuroRotationDriver)instance).features;
                NeuroMotionReplay.Cursor replayCursor = ((NeuroRotationDriver)instance).replayCursor;
                if (NeuroMotionReplay.sampleConstrainedImpl(motionReplayResult, features2, replayCursor, f, obj2, f4, f5, flag5, flag3, output)) {
                    ((NeuroRotationDriver)instance).usingReplay = true;
                    break label169;
                }
            }

            ((NeuroRotationDriver)instance).usingReplay = false;
        }
        if (!((NeuroRotationDriver)instance).usingReplay) {
            float[] features3 = ((NeuroRotationDriver)instance).features;
            Object work2 = ((NeuroRotationDriver)instance).work;
            Random random = ((NeuroRotationDriver)instance).random;
            float f10;
            if (flag4) {
                f10 = 0.55F;
            } else {
                f10 = 0.72F;
            }

            NeuroRotationModel.sampleConstrainedImpl(model, features3, work2, random, f10, flag5, flag3, f, obj2, f4, f5, output);
        }

        float humanMeanStepResult = NeuroRotationModel.humanMeanStepImpl(model);
        int i3 = humanMeanStepResult != 0.5F ? (!Float.isNaN(humanMeanStepResult) && !Float.isNaN(0.5F) ? Float.compare(humanMeanStepResult, 0.5F) : -1) : 0;
        float f11;
        if (i3 > 0) {
            f11 = NeuroRotationModel.humanMeanStepImpl(model);
        } else {
            f11 = 10.0F;
        }

        float obj5 = Math.min(24.0F, f11);
        float f12 = Math.max(6.0F, obj5);
        float f13 = ((float[])output)[0];
        float f14 = AimMath.History.runStep257(((NeuroRotationDriver)instance).history);
        float f15 = calcScalar95(instance, f13, f, f4, f14, f12, attackReady, urgent, 40.0F, 54.0F, true);
        ((float[])output)[0] = f15;
        float f16 = ((float[])output)[1];
        float f17 = AimMath.History.runStep278(((NeuroRotationDriver)instance).history);
        float f18 = f12 * 0.75F;
        float f19 = calcScalar95(instance, f16, obj2, f5, f17, f18, attackReady, urgent, 28.0F, 38.0F, false);
        ((float[])output)[1] = f19;
        float f20 = Math.max(mouseStep, 0.05F);
        if (!flag6) {
            float obj6 = Math.abs(((float[])output)[0]);
            float f21 = f20 * 0.5F;
            int i4 = obj6 != f21 ? (!Float.isNaN(obj6) && !Float.isNaN(f21) ? Float.compare(obj6, f21) : 1) : 0;
            if (i4 < 0) {
                float obj7 = Math.abs(((float[])output)[1]);
                float f22 = f20 * 0.5F;
                int i5 = obj7 != f22 ? (!Float.isNaN(obj7) && !Float.isNaN(f22) ? Float.compare(obj7, f22) : 1) : 0;
                label140:
                if (i5 < 0) {
                    float obj8 = Math.abs(f);
                    int i6 = obj8 != f20 ? (!Float.isNaN(obj8) && !Float.isNaN(f20) ? Float.compare(obj8, f20) : -1) : 0;
                    if (i6 <= 0) {
                        float obj9 = Math.abs(obj2);
                        int i7 = obj9 != f20 ? (!Float.isNaN(obj9) && !Float.isNaN(f20) ? Float.compare(obj9, f20) : -1) : 0;
                        if (i7 <= 0) {
                            break label140;
                        }
                    }

                    float obj10 = Math.abs(f);
                    float f23 = Math.abs(obj2);
                    int i8 = obj10 != f23 ? (!Float.isNaN(obj10) && !Float.isNaN(f23) ? Float.compare(obj10, f23) : -1) : 0;
                    if (i8 >= 0) {
                        float obj11 = Math.copySign(f20, f);
                        ((float[])output)[0] = obj11;
                    } else {
                        float obj12 = Math.copySign(f20, obj2);
                        ((float[])output)[1] = obj12;
                    }
                }
            }
        }

        int obj13 = mouseStep != 0.0F ? (!Float.isNaN(mouseStep) && !Float.isNaN(0.0F) ? Float.compare(mouseStep, 0.0F) : -1) : 0;
        if (obj13 > 0) {
            float obj14 = calcScalar41(((float[])output)[0], f, f4, attackReady, mouseStep, true);
            ((float[])output)[0] = obj14;
            float f24 = calcScalar41(((float[])output)[1], obj2, f5, attackReady, mouseStep, false);
            ((float[])output)[1] = f24;
        }

        float obj15 = -90.0F;
        float f25 = ((float[])output)[1];
        float f26 = pitch + f25;
        float f27 = Math.min(90.0F, f26);
        float f28 = Math.max(obj15, f27) - pitch;
        ((float[])output)[1] = f28;
        AimMath.History history2 = ((NeuroRotationDriver)instance).history;
        float f29 = ((float[])output)[0];
        float f30 = ((float[])output)[1];
        float f31 = ((float[])targetBounds)[0];
        float f32 = ((float[])targetBounds)[1];
        AimMath.History.execStep195(history2, f29, f30, f31, f32);
    }

    public static float calcScalar41(float f, float f2, float f3, boolean flag, float f4, boolean flag2) {
        boolean obj = flag;
        float f5 = Math.round(f / f4) * f4;
        if (obj) {
            float obj2 = calcScalar14(f2, f5, flag2);
            float f6 = Math.abs(obj2);
            float f7 = f3 * 0.92F;
            int i = f6 != f7 ? (!Float.isNaN(f6) && !Float.isNaN(f7) ? Float.compare(f6, f7) : -1) : 0;
            if (i > 0) {
                float obj3 = Math.copySign(f4, obj2);
                float f8 = f5 + obj3;
                float f9 = Math.abs(calcScalar14(f2, f8, flag2));
                float f10 = Math.abs(obj2);
                int i2 = f9 != f10 ? (!Float.isNaN(f9) && !Float.isNaN(f10) ? Float.compare(f9, f10) : 1) : 0;
                if (i2 < 0) {
                    f5 = f8;
                }
            }
        }

        return f5;
    }

    public static float calcScalar95(
        Object obj, float f, float f2, float f3, float f4, float f5, boolean flag, boolean flag2, float f6, float f7, boolean flag3
    ) {
        float obj2 = f;
        boolean flag4 = flag;
        boolean flag5 = flag2;
        float f8 = Math.abs(f2);
        int i = f8 != f3 ? (!Float.isNaN(f8) && !Float.isNaN(f3) ? Float.compare(f8, f3) : 1) : 0;
        boolean flag6 = i <= 0;
        boolean flag7 = flag4 || flag5;
        float f9 = calcScalar14(f2, f, flag3);
        float f10 = f3 * 0.85F;
        int i2 = f8 != f10 ? (!Float.isNaN(f8) && !Float.isNaN(f10) ? Float.compare(f8, f10) : -1) : 0;
        if (i2 > 0) {
            float obj3 = f * f2;
            int i3 = obj3 != 0.0F ? (!Float.isNaN(obj3) && !Float.isNaN(0.0F) ? Float.compare(obj3, 0.0F) : 1) : 0;
            if (i3 < 0) {
                float obj4 = f4 * f2;
                int i4 = obj4 != 0.0F ? (!Float.isNaN(obj4) && !Float.isNaN(0.0F) ? Float.compare(obj4, 0.0F) : -1) : 0;
                float f11;
                if (i4 > 0) {
                    f11 = Math.abs(f4);
                } else {
                    f11 = 0.0F;
                }

                float obj5;
                if (flag4) {
                    obj5 = 0.85F;
                } else if (flag5) {
                    obj5 = 0.55F;
                } else {
                    obj5 = 0.34F;
                }

                float obj6 = f11 * 0.6F;
                float f12 = ((NeuroRotationDriver)obj).random.nextFloat() * 0.08F;
                float f13 = obj5 + f12;
                float f14 = f8 * f13;
                float f15 = Math.max(obj6, f14);
                float f16 = Math.min(f8, f15);
                float f17;
                if (flag7) {
                    f17 = f7;
                } else {
                    f17 = f6;
                }

                obj2 = Math.copySign(Math.min(f16, f17), f2);
                f9 = calcScalar14(f2, obj2, flag3);
            }
        }

        float obj7;
        if (flag4) {
            obj7 = 0.72F;
        } else if (flag5) {
            obj7 = 0.85F;
        } else {
            obj7 = 1.05F;
        }

        float obj8 = f3 * obj7;
        float f18 = f2 * f9;
        int i5 = f18 != 0.0F ? (!Float.isNaN(f18) && !Float.isNaN(0.0F) ? Float.compare(f18, 0.0F) : 1) : 0;
        if (i5 < 0) {
            float obj9 = Math.abs(f9);
            int i6 = obj9 != obj8 ? (!Float.isNaN(obj9) && !Float.isNaN(obj8) ? Float.compare(obj9, obj8) : -1) : 0;
            if (i6 > 0) {
                float obj10 = ((NeuroRotationDriver)obj).random.nextFloat() * 0.35F;
                float f19 = 0.6F + obj10;
                float f20 = -Math.copySign(obj8 * f19, f2);
                obj2 = calcScalar14(f2, f20, flag3);
                f9 = calcScalar14(f2, obj2, flag3);
            }
        }

        float obj11;
        if (flag4) {
            obj11 = 0.82F;
        } else if (flag5) {
            obj11 = 0.9F;
        } else {
            obj11 = 1.1F;
        }

        float obj12 = f3 * obj11;
        if (flag6) {
            float obj13 = Math.abs(f9);
            int i7 = obj13 != obj12 ? (!Float.isNaN(obj13) && !Float.isNaN(obj12) ? Float.compare(obj13, obj12) : -1) : 0;
            if (i7 > 0) {
                float obj14 = ((NeuroRotationDriver)obj).random.nextFloat() * 0.28F;
                float f21 = 0.65F + obj14;
                float f22 = Math.copySign(obj12 * f21, f9);
                obj2 = calcScalar14(f2, f22, flag3);
                f9 = calcScalar14(f2, obj2, flag3);
            }
        }

        float obj16;
        if (flag4) {
            float obj15 = ((NeuroRotationDriver)obj).random.nextFloat() * 0.22F;
            obj16 = 0.55F + obj15;
        } else if (flag5) {
            float obj17 = ((NeuroRotationDriver)obj).random.nextFloat() * 0.16F;
            obj16 = 0.68F + obj17;
        } else {
            float obj18 = ((NeuroRotationDriver)obj).random.nextFloat() * 0.14F;
            obj16 = 0.78F + obj18;
        }

        float obj19 = f3 * obj16;
        float f23;
        if (flag4) {
            f23 = 0.86F;
        } else {
            f23 = 0.95F;
        }

        float obj20 = f3 * f23;
        float f24 = Math.abs(f9);
        int i8 = f24 != obj20 ? (!Float.isNaN(f24) && !Float.isNaN(obj20) ? Float.compare(f24, obj20) : -1) : 0;
        if (i8 > 0) {
            int obj21 = f8 != obj19 ? (!Float.isNaN(f8) && !Float.isNaN(obj19) ? Float.compare(f8, obj19) : -1) : 0;
            if (obj21 > 0) {
                float obj22 = f8 - obj19;
                float f25 = f4 * f2;
                int i9 = f25 != 0.0F ? (!Float.isNaN(f25) && !Float.isNaN(0.0F) ? Float.compare(f25, 0.0F) : -1) : 0;
                float f26;
                if (i9 > 0) {
                    f26 = Math.abs(f4);
                } else {
                    f26 = 0.0F;
                }

                float obj23 = obj2 * f2;
                int i10 = obj23 != 0.0F ? (!Float.isNaN(obj23) && !Float.isNaN(0.0F) ? Float.compare(obj23, 0.0F) : -1) : 0;
                float f27;
                if (i10 > 0) {
                    f27 = Math.abs(obj2);
                } else {
                    f27 = 0.0F;
                }

                float obj25;
                if (flag4) {
                    float obj24 = ((NeuroRotationDriver)obj).random.nextFloat() * 0.14F;
                    float f28 = 0.92F + obj24;
                    float f29 = f7 * f28;
                    obj25 = Math.min(obj22, f29);
                } else if (flag5) {
                    float obj26 = ((NeuroRotationDriver)obj).random.nextFloat() * 0.16F;
                    float f30 = 0.54F + obj26;
                    float f31 = f26 * 1.75F;
                    float f32 = f5 * 1.15F;
                    float f33 = f31 + f32;
                    float f34 = f5 * 1.4F;
                    float f35 = Math.max(f33, f34);
                    float f36 = f6 * 1.1F;
                    float f37 = Math.max(obj22 * f30, 2.5F);
                    float f38 = Math.min(f35, f37);
                    float f39 = Math.min(f36, f38);
                    obj25 = Math.min(obj22, f39);
                } else {
                    int outsideTargetTicks = ((NeuroRotationDriver)obj).outsideTargetTicks;
                    float f40;
                    if (outsideTargetTicks <= 1) {
                        f40 = 0.24F;
                    } else if (((NeuroRotationDriver)obj).outsideTargetTicks == 2) {
                        f40 = 0.34F;
                    } else {
                        f40 = 0.44F;
                    }

                    float obj27 = ((NeuroRotationDriver)obj).random.nextFloat() * 0.1F;
                    float f41 = f40 + obj27;
                    float f42 = f26 * 1.65F;
                    float f43 = f5 * 0.95F;
                    float f44 = f42 + f43;
                    float f45 = f5 * 1.1F;
                    float f46 = Math.max(f44, f45);
                    float f47 = Math.max(obj22 * f41, 1.5F);
                    float f48 = Math.min(f46, f47);
                    float f49 = Math.min(f6, f48);
                    obj25 = Math.min(obj22, f49);
                }

                int obj28 = f27 != obj25 ? (!Float.isNaN(f27) && !Float.isNaN(obj25) ? Float.compare(f27, obj25) : 1) : 0;
                if (obj28 < 0) {
                    obj2 = Math.copySign(obj25, f2);
                }
            }
        }

        float obj29;
        if (flag7) {
            obj29 = f7 * 1.08F;
        } else {
            obj29 = f6 * 1.15F;
        }

        float obj30 = -obj29;
        float f50 = Math.min(obj29, obj2);
        return Math.max(obj30, f50);
    }

    public static float calcScalar14(float f, float f2, boolean flag) {
        boolean obj = flag;
        float f3;
        if (obj) {
            f3 = AimMath.wrapDegrees(f - f2);
        } else {
            f3 = f - f2;
        }

        return f3;
    }
}
