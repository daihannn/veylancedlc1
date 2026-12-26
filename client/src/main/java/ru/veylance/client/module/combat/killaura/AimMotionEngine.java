package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.util.AimMotionProfiles;

import java.lang.reflect.Array;
import java.util.Random;
import ru.veylance.client.util.RecordSupport;

public final class AimMotionEngine {
    private static final double[] coordArray4;
    private static final double coord111 = 1.68;
    private final Random random;
    private final Random noiseRandom;
    private final AimMotionEngine.Easing[] easingBag;
    private int easingCursor;
    private AimMotionEngine.Easing yawEasing;
    private AimMotionEngine.Easing pitchEasing;
    private int lastTurnTick;
    private int count546;
    private int count547;
    private int count548;
    private int count549;
    private Object cachedTurn;
    private double segmentStartYaw;
    private double segmentStartPitch;
    private double segmentTargetYaw;
    private double segmentTargetPitch;
    private double coord112;
    private double coord113;
    private double yawStep;
    private double pitchStep;
    private double yawRemainder;
    private double pitchRemainder;
    private double lastTargetYaw;
    private double lastTargetPitch;
    private double targetYawDelta;
    private double targetPitchDelta;
    private double coord114;
    private double coord115;
    private double coord116;
    private int count550;
    private double coord117;
    private double coord118;
    private double coord119;
    private double coord120;
    private double yawStepChange;
    private double pitchStepChange;
    private AimMotionEngine.Phase phase;
    private boolean enabled194;
    private boolean enabled195;
    private int count551;
    private int count552;
    private double coord121;
    private double coord122;
    private Object state236;
    private Object profile;
    private int profileIndex;
    private AimMotionEngine.Point currentAimPoint;
    private AimMotionEngine.Point targetAimPoint;
    private int lastAimPointTick;
    private double coord123;
    private double coord124;
    private double coord125;
    private double coord126;

    public AimMotionEngine(Random rng) {
        this.easingBag = AimMotionEngine.Easing.values();
        this.easingCursor = Array.getLength(this.easingBag);
        this.yawEasing = AimMotionEngine.Easing.IN_OUT_SINE;
        this.pitchEasing = AimMotionEngine.Easing.OUT_SINE;
        this.lastTurnTick = Integer.MIN_VALUE;
        this.coord118 = 1.0;
        this.phase = AimMotionEngine.Phase.AIM;
        this.count551 = Integer.MIN_VALUE;
        this.profileIndex = -1;
        this.currentAimPoint = new AimMotionEngine.Point(0.5, 0.58, 0.5);
        this.targetAimPoint = this.currentAimPoint;
        this.lastAimPointTick = Integer.MIN_VALUE;
        this.random = rng;
        long l = rng.nextLong();
        this.noiseRandom = new Random(l);

    }

    public void reset() {
        resetImpl(this);
    }

    public AimMotionEngine.Turn gaze(int tick, float currentYaw, float currentPitch, float targetYaw, float targetPitch, float yawExtent, float pitchExtent, boolean aiming) {
        Object instance = this;
        boolean flag = aiming;
        int i = ((AimMotionEngine)instance).count551;
        if (tick == i && ((AimMotionEngine)instance).state236 != null) {
            return (AimMotionEngine.Turn)(((AimMotionEngine)instance).state236);
        }

        int obj = ((AimMotionEngine)instance).count551;
        if (tick < obj) {
            resetImpl(instance);
        }

        AimMotionEngine.Phase phase;
        if (flag) {
            phase = AimMotionEngine.Phase.AIM;
        } else {
            phase = AimMotionEngine.Phase.RELEASE;
        }

        if (!((AimMotionEngine)instance).enabled194 || ((AimMotionEngine)instance).phase != phase) {
            ((AimMotionEngine)instance).count547 = 0;
            ((AimMotionEngine)instance).targetPitchDelta = 0.0;
            ((AimMotionEngine)instance).targetYawDelta = 0.0;
            ((AimMotionEngine)instance).enabled195 = true;
            ((AimMotionEngine)instance).enabled194 = true;
            ((AimMotionEngine)instance).count552 = tick;
        }

        ((AimMotionEngine)instance).phase = phase;
        ((AimMotionEngine)instance).count551 = tick;
        AimMotionEngine.Phase aim = AimMotionEngine.Phase.AIM;
        if (phase == aim) {
            AimMotionEngine.Turn turn = new AimMotionEngine.Turn(targetYaw, targetPitch);
            ((AimMotionEngine)instance).state236 = turn;
            return (AimMotionEngine.Turn)(turn);
        }

        boolean obj4;
        label80: {
            double obj2 = ((AimMotionEngine)instance).coord121;
            double d = targetYaw;
            double d2 = Math.abs(wrapDegreesImpl(obj2 - d));
            double d3 = yawExtent + 5.0F;
            int i2 = d2 != d3 ? (!Double.isNaN(d2) && !Double.isNaN(d3) ? Double.compare(d2, d3) : 1) : 0;
            if (i2 < 0) {
                double obj3 = ((AimMotionEngine)instance).coord122;
                double d4 = targetPitch;
                double d5 = Math.abs(obj3 - d4);
                double d6 = pitchExtent + 4.0F;
                int i3 = d5 != d6 ? (!Double.isNaN(d5) && !Double.isNaN(d6) ? Double.compare(d5, d6) : 1) : 0;
                if (i3 < 0) {
                    obj4 = true;
                    break label80;
                }
            }

            obj4 = false;
        }

        int obj5 = ((AimMotionEngine)instance).count552;
        if (tick >= obj5 || obj4) {
            double obj6 = Math.abs(wrapDegreesImpl(currentYaw - targetYaw));
            double d7 = yawExtent + 4.0F;
            int i4 = obj6 != d7 ? (!Double.isNaN(obj6) && !Double.isNaN(d7) ? Double.compare(obj6, d7) : -1) : 0;
            double d8;
            if (i4 > 0) {
                d8 = Math.signum(wrapDegreesImpl(currentYaw - targetYaw));
            } else {
                boolean obj7 = ((AimMotionEngine)instance).random.nextBoolean();
                byte b;
                if (obj7) {
                    b = 1;
                } else {
                    b = -1;
                }

                d8 = b;
            }

            double obj8 = targetYaw;
            double d9 = Math.min(75.0F, yawExtent) + 7.0F;
            double d10 = ((AimMotionEngine)instance).random.nextDouble() * 12.0;
            double d11 = d9 + d10;
            double d12 = d8 * d11;
            double d13 = obj8 + d12;
            ((AimMotionEngine)instance).coord121 = d13;
            double d14 = currentPitch * 0.5;
            double d15 = (((AimMotionEngine)instance).random.nextDouble() - 0.5) * 20.0;
            double d16 = d14 + d15;
            double d17 = -65.0;
            double clampResult = clampImpl(d16, d17, 65.0);
            ((AimMotionEngine)instance).coord122 = clampResult;
            int i5 = tick + 13;
            int i6 = ((AimMotionEngine)instance).random.nextInt(24);
            int i7 = i5 + i6;
            ((AimMotionEngine)instance).count552 = i7;
        }

        double obj9 = ((AimMotionEngine)instance).coord121;
        double d18 = tick * 0.083;
        double d19 = ((AimMotionEngine)instance).coord117;
        double d20 = Math.sin(d18 + d19) * 2.3;
        float f = (float)(obj9 + d20);
        double d21 = ((AimMotionEngine)instance).coord122;
        double d22 = tick * 0.067;
        double d23 = ((AimMotionEngine)instance).coord117;
        double d24 = Math.sin(d22 + d23) * 1.4;
        double d25 = d21 + d24;
        double d26 = -85.0;
        float clampResult2 = (float)clampImpl(d25, d26, 85.0);
        AimMotionEngine.Turn turn2 = new AimMotionEngine.Turn(f, clampResult2);
        ((AimMotionEngine)instance).state236 = turn2;
        return (AimMotionEngine.Turn)(turn2);
        }

    public AimMotionEngine.Point aimPoint(int tick, AimMotionEngine.Context context) {
        return (AimMotionEngine.Point)aimPointImpl(this, tick, context);
    }

    public void onAttack(int tick) {
        onAttackImpl(this, tick);
    }

    public AimMotionEngine.Turn step(
        int tick, float currentYaw, float currentPitch, float targetYaw, float targetPitch, float quantum, AimMotionEngine.Context context
    ) {
        return (AimMotionEngine.Turn)stepImpl(this, tick, currentYaw, currentPitch, targetYaw, targetPitch, quantum, context);
    }

    private static double clamp(double value, double minimum, double maximum) {
        return clampImpl(value, minimum, maximum);
    }

    public static double readValue1001(double d, double d2, double d3) {
        return clamp(d, d2, d3);
    }

    public static Object aimPointImpl(Object instance, int tick, Object context) {
        if (((AimMotionEngine)instance).lastAimPointTick == tick) {
            return ((AimMotionEngine)instance).currentAimPoint;
        }

        label119: {
            if (((AimMotionEngine)instance).count549 != 0) {
                int obj = ((AimMotionEngine)instance).count548;
                if (tick >= obj) {
                    int obj2 = ((AimMotionEngine)instance).count548;
                    int i = tick - obj2;
                    int i2 = ((AimMotionEngine)instance).count549;
                    if (i < i2) {
                        break label119;
                    }
                }
            }

            execStep277(instance, tick, false);
        }

        double obj4;
        double d69;
        double d72;
        label107: {
            double obj3 = ((AimMotionEngine)instance).coord126;
            double d = AimMotionEngine.Context.readSpeed((AimMotionEngine.Context)context);
            double d2 = AimMotionEngine.Context.readTargetSpeed((AimMotionEngine.Context)context);
            double clampResult = clampImpl((d + d2) * 0.13, 0.0, 0.11);
            double d3 = 0.19 + clampResult;
            double d4 = obj3 + d3;
            ((AimMotionEngine)instance).coord126 = d4;
            double d5 = (AimMotionEngine.Point.readX5(((AimMotionEngine)instance).targetAimPoint) - 0.5) * 0.55;
            double d6 = 0.5 + d5;
            double d7 = Math.sin(((AimMotionEngine)instance).coord126) * 0.3;
            double d8 = d6 + d7;
            double d9 = ((AimMotionEngine)instance).coord126 * 0.43;
            double d10 = ((AimMotionEngine)instance).coord117;
            double d11 = Math.sin(d9 + d10) * 0.08;
            double clampResult2 = clampImpl(d8 + d11, 0.08, 0.92);
            double d12 = (AimMotionEngine.Point.readY6(((AimMotionEngine)instance).targetAimPoint) - 0.53) * 0.55;
            double d13 = 0.53 + d12;
            double d14 = ((AimMotionEngine)instance).coord126 * 0.73;
            double d15 = ((AimMotionEngine)instance).coord117;
            double d16 = Math.sin(d14 + d15) * 0.29;
            double d17 = d13 + d16;
            double d18 = Math.cos(((AimMotionEngine)instance).coord126 * 0.31) * 0.07;
            double d19 = d17 + d18;
            double d20 = AimMotionEngine.Context.readVerticalSpeed((AimMotionEngine.Context)context) * 0.04;
            double d21 = -0.04;
            double clampResult3 = clampImpl(d20, d21, 0.04);
            double clampResult4 = clampImpl(d19 + clampResult3, 0.16, 0.9);
            double d22 = (AimMotionEngine.Point.readZ4(((AimMotionEngine)instance).targetAimPoint) - 0.5) * 0.55;
            double d23 = 0.5 + d22;
            double d24 = ((AimMotionEngine)instance).coord126 * 0.91;
            double d25 = ((AimMotionEngine)instance).coord117;
            double d26 = Math.cos(d24 + d25) * 0.3;
            double d27 = d23 + d26;
            double d28 = Math.sin(((AimMotionEngine)instance).coord126 * 0.37) * 0.08;
            double clampResult5 = clampImpl(d27 + d28, 0.08, 0.92);
            double d29 = ((AimMotionEngine)instance).coord123;
            double d30 = AimMotionEngine.Point.readX5(((AimMotionEngine)instance).currentAimPoint);
            double d31 = (clampResult2 - d30) * 0.22;
            double d32 = ((AimMotionEngine)instance).coord123 * 0.4;
            double d33 = d31 - d32;
            double d34 = -0.028;
            double clampResult6 = clampImpl(d33, d34, 0.028);
            double d35 = d29 + clampResult6;
            ((AimMotionEngine)instance).coord123 = d35;
            double d36 = ((AimMotionEngine)instance).coord124;
            double d37 = AimMotionEngine.Point.readY6(((AimMotionEngine)instance).currentAimPoint);
            double d38 = (clampResult4 - d37) * 0.22;
            double d39 = ((AimMotionEngine)instance).coord124 * 0.4;
            double d40 = d38 - d39;
            double d41 = -0.028;
            double clampResult7 = clampImpl(d40, d41, 0.028);
            double d42 = d36 + clampResult7;
            ((AimMotionEngine)instance).coord124 = d42;
            double d43 = ((AimMotionEngine)instance).coord125;
            double d44 = AimMotionEngine.Point.readZ4(((AimMotionEngine)instance).currentAimPoint);
            double d45 = (clampResult5 - d44) * 0.22;
            double d46 = ((AimMotionEngine)instance).coord125 * 0.4;
            double d47 = d45 - d46;
            double d48 = -0.028;
            double clampResult8 = clampImpl(d47, d48, 0.028);
            double d49 = d43 + clampResult8;
            ((AimMotionEngine)instance).coord125 = d49;
            double d50 = ((AimMotionEngine)instance).coord123;
            double d51 = ((AimMotionEngine)instance).coord123;
            double d52 = d50 * d51;
            double d53 = ((AimMotionEngine)instance).coord124;
            double d54 = ((AimMotionEngine)instance).coord124;
            double d55 = d53 * d54;
            double d56 = d52 + d55;
            double d57 = ((AimMotionEngine)instance).coord125;
            double d58 = ((AimMotionEngine)instance).coord125;
            double d59 = d57 * d58;
            double d60 = Math.sqrt(d56 + d59);
            double d61 = Math.max(1.0E-4, d60);
            double d62 = 0.112 / d61;
            double d63 = Math.min(1.0, d62);
            double d64 = ((AimMotionEngine)instance).coord123 * d63;
            ((AimMotionEngine)instance).coord123 = d64;
            double d65 = ((AimMotionEngine)instance).coord124 * d63;
            ((AimMotionEngine)instance).coord124 = d65;
            double d66 = ((AimMotionEngine)instance).coord125 * d63;
            ((AimMotionEngine)instance).coord125 = d66;
            double d67 = AimMotionEngine.Point.readX5(((AimMotionEngine)instance).currentAimPoint);
            double d68 = ((AimMotionEngine)instance).coord123;
            d69 = clampImpl(d67 + d68, 0.08, 0.92);
            double d70 = AimMotionEngine.Point.readY6(((AimMotionEngine)instance).currentAimPoint);
            double d71 = ((AimMotionEngine)instance).coord124;
            d72 = clampImpl(d70 + d71, 0.16, 0.9);
            double d73 = AimMotionEngine.Point.readZ4(((AimMotionEngine)instance).currentAimPoint);
            double d74 = ((AimMotionEngine)instance).coord125;
            obj4 = clampImpl(d73 + d74, 0.08, 0.92);
            int i3 = d69 != 0.08 ? (!Double.isNaN(d69) && !Double.isNaN(0.08) ? Double.compare(d69, 0.08) : -1) : 0;
            if (i3 != 0) {
                int obj5 = d69 != 0.92 ? (!Double.isNaN(d69) && !Double.isNaN(0.92) ? Double.compare(d69, 0.92) : -1) : 0;
                if (obj5 != 0) {
                    break label107;
                }
            }

            double obj6 = ((AimMotionEngine)instance).coord123;
            double d75 = -0.25;
            double d76 = obj6 * d75;
            ((AimMotionEngine)instance).coord123 = d76;
        }

        label89: {
            int obj7 = d72 != 0.16 ? (!Double.isNaN(d72) && !Double.isNaN(0.16) ? Double.compare(d72, 0.16) : -1) : 0;
            if (obj7 != 0) {
                int obj8 = d72 != 0.9 ? (!Double.isNaN(d72) && !Double.isNaN(0.9) ? Double.compare(d72, 0.9) : -1) : 0;
                if (obj8 != 0) {
                    break label89;
                }
            }

            double obj9 = ((AimMotionEngine)instance).coord124;
            double d77 = -0.25;
            double d78 = obj9 * d77;
            ((AimMotionEngine)instance).coord124 = d78;
        }

        label71: {
            int obj10 = obj4 != 0.08 ? (!Double.isNaN(obj4) && !Double.isNaN(0.08) ? Double.compare(obj4, 0.08) : -1) : 0;
            if (obj10 != 0) {
                int obj11 = obj4 != 0.92 ? (!Double.isNaN(obj4) && !Double.isNaN(0.92) ? Double.compare(obj4, 0.92) : -1) : 0;
                if (obj11 != 0) {
                    break label71;
                }
            }

            double obj12 = ((AimMotionEngine)instance).coord125;
            double d79 = -0.25;
            double d80 = obj12 * d79;
            ((AimMotionEngine)instance).coord125 = d80;
        }

        AimMotionEngine.Point point = new AimMotionEngine.Point(d69, d72, obj4);
        ((AimMotionEngine)instance).currentAimPoint = point;
        ((AimMotionEngine)instance).lastAimPointTick = tick;
        return ((AimMotionEngine)instance).currentAimPoint;
    }

    public static void onAttackImpl(Object instance, int tick) {
        execStep277(instance, tick, true);
    }

    public static void resetImpl(Object instance) {
        int minValue = Integer.MIN_VALUE;
        ((AimMotionEngine)instance).lastTurnTick = minValue;
        ((AimMotionEngine)instance).cachedTurn = null;
        ((AimMotionEngine)instance).count549 = 0;
        ((AimMotionEngine)instance).count547 = 0;
        ((AimMotionEngine)instance).pitchRemainder = 0.0;
        ((AimMotionEngine)instance).yawRemainder = 0.0;
        ((AimMotionEngine)instance).pitchStep = 0.0;
        ((AimMotionEngine)instance).yawStep = 0.0;
        ((AimMotionEngine)instance).targetPitchDelta = 0.0;
        ((AimMotionEngine)instance).targetYawDelta = 0.0;
        ((AimMotionEngine)instance).lastTargetPitch = 0.0;
        ((AimMotionEngine)instance).lastTargetYaw = 0.0;
        ((AimMotionEngine)instance).coord113 = 0.0;
        ((AimMotionEngine)instance).coord112 = 0.0;
        ((AimMotionEngine)instance).coord116 = 0.0;
        ((AimMotionEngine)instance).coord115 = 0.0;
        ((AimMotionEngine)instance).coord114 = 0.0;
        ((AimMotionEngine)instance).count550 = 0;
        ((AimMotionEngine)instance).pitchStepChange = 0.0;
        ((AimMotionEngine)instance).yawStepChange = 0.0;
        ((AimMotionEngine)instance).coord120 = 0.0;
        AimMotionEngine.Phase aim = AimMotionEngine.Phase.AIM;
        ((AimMotionEngine)instance).phase = aim;
        ((AimMotionEngine)instance).enabled194 = false;
        int minValue2 = Integer.MIN_VALUE;
        ((AimMotionEngine)instance).count551 = minValue2;
        ((AimMotionEngine)instance).state236 = null;
        ((AimMotionEngine)instance).enabled195 = true;
        ((AimMotionEngine)instance).profile = null;
        ((AimMotionEngine)instance).profileIndex = -1;
        double d = ((AimMotionEngine)instance).random.nextDouble();
        double pi = Math.PI;
        double d2 = d * pi * 2.0;
        ((AimMotionEngine)instance).coord117 = d2;
        AimMotionEngine.Point point = new AimMotionEngine.Point(0.5, 0.58, 0.5);
        ((AimMotionEngine)instance).targetAimPoint = point;
        ((AimMotionEngine)instance).currentAimPoint = point;
        int minValue3 = Integer.MIN_VALUE;
        ((AimMotionEngine)instance).lastAimPointTick = minValue3;
        ((AimMotionEngine)instance).coord125 = 0.0;
        ((AimMotionEngine)instance).coord124 = 0.0;
        ((AimMotionEngine)instance).coord123 = 0.0;
        double d3 = ((AimMotionEngine)instance).coord117;
        ((AimMotionEngine)instance).coord126 = d3;
    }

    public static double clampImpl(double value, double minimum, double maximum) {
        double obj = Math.min(maximum, value);
        return Math.max(minimum, obj);
    }

    public static Object stepImpl(
        Object instance, int tick, float currentYaw, float currentPitch, float targetYaw, float targetPitch, float quantum, Object context
    ) {
        int lastTurnTick = ((AimMotionEngine)instance).lastTurnTick;
        if (tick == lastTurnTick && ((AimMotionEngine)instance).cachedTurn != null) {
            return ((AimMotionEngine)instance).cachedTurn;
        }

        int lastTurnTick2 = ((AimMotionEngine)instance).lastTurnTick;
        if (tick < lastTurnTick2) {
            resetImpl(instance);
        }

        double obj = quantum;
        double d = Math.max(1.0E-4, obj);
        double wrapDegreesResult = wrapDegreesImpl(targetYaw - currentYaw);
        double d2 = targetPitch;
        double d3 = -90.0;
        double clampResult = clampImpl(d2, d3, 90.0);
        double d4 = currentPitch;
        double d5 = clampResult - d4;
        AimMotionEngine.Phase phase = ((AimMotionEngine)instance).phase;
        AimMotionEngine.Phase aim = AimMotionEngine.Phase.AIM;
        boolean flag = phase == aim;
        boolean flag2 = ((AimMotionEngine)instance).enabled195;
        boolean flag3 = flag2 && flag;
        double d6;
        if (flag) {
            d6 = 1.68;
        } else {
            d6 = 1.0;
        }

        label273: {
            if (!((AimMotionEngine)instance).enabled195 && ((AimMotionEngine)instance).cachedTurn != null) {
                int lastTurnTick3 = ((AimMotionEngine)instance).lastTurnTick;
                if (tick - lastTurnTick3 == 1) {
                    double obj2 = targetYaw;
                    double lastTargetYaw = ((AimMotionEngine)instance).lastTargetYaw;
                    double wrapDegreesResult2 = wrapDegreesImpl(obj2 - lastTargetYaw);
                    double d7 = targetPitch;
                    double lastTargetPitch = ((AimMotionEngine)instance).lastTargetPitch;
                    double d8 = d7 - lastTargetPitch;
                    double d9 = Math.abs(wrapDegreesResult2);
                    int i = d9 != 35.0 ? (!Double.isNaN(d9) && !Double.isNaN(35.0) ? Double.compare(d9, 35.0) : 1) : 0;
                    double targetYawDelta;
                    if (i < 0) {
                        targetYawDelta = interpolateImpl(((AimMotionEngine)instance).targetYawDelta, wrapDegreesResult2, 0.65);
                    } else {
                        targetYawDelta = 0.0;
                    }

                    ((AimMotionEngine)instance).targetYawDelta = targetYawDelta;
                    double d10 = Math.abs(d8);
                    int i2 = d10 != 20.0 ? (!Double.isNaN(d10) && !Double.isNaN(20.0) ? Double.compare(d10, 20.0) : 1) : 0;
                    double targetPitchDelta;
                    if (i2 < 0) {
                        targetPitchDelta = interpolateImpl(((AimMotionEngine)instance).targetPitchDelta, d8, 0.65);
                    } else {
                        targetPitchDelta = 0.0;
                    }

                    ((AimMotionEngine)instance).targetPitchDelta = targetPitchDelta;
                    break label273;
                }
            }

            ((AimMotionEngine)instance).targetPitchDelta = 0.0;
            ((AimMotionEngine)instance).targetYawDelta = 0.0;
        }

        label292: {
            double lastTargetYaw2 = targetYaw;
            ((AimMotionEngine)instance).lastTargetYaw = lastTargetYaw2;
            double lastTargetPitch2 = targetPitch;
            ((AimMotionEngine)instance).lastTargetPitch = lastTargetPitch2;
            ((AimMotionEngine)instance).enabled195 = false;
            if (((AimMotionEngine)instance).count547 != 0) {
                int obj3 = ((AimMotionEngine)instance).count546;
                double d11 = (tick - obj3) * d6;
                double d12 = ((AimMotionEngine)instance).count547;
                int i3 = d11 != d12 ? (!Double.isNaN(d11) && !Double.isNaN(d12) ? Double.compare(d11, d12) : -1) : 0;
                if (i3 < 0) {
                    double obj4 = targetYaw;
                    double segmentTargetYaw = ((AimMotionEngine)instance).segmentTargetYaw;
                    double d13 = Math.abs(wrapDegreesImpl(obj4 - segmentTargetYaw));
                    int i4 = d13 != 85.0 ? (!Double.isNaN(d13) && !Double.isNaN(85.0) ? Double.compare(d13, 85.0) : -1) : 0;
                    if (i4 <= 0) {
                        double obj5 = targetPitch;
                        double segmentTargetPitch = ((AimMotionEngine)instance).segmentTargetPitch;
                        double d14 = Math.abs(obj5 - segmentTargetPitch);
                        int i5 = d14 != 40.0 ? (!Double.isNaN(d14) && !Double.isNaN(40.0) ? Double.compare(d14, 40.0) : -1) : 0;
                        if (i5 <= 0) {
                            break label292;
                        }
                    }
                }
            }

            double obj8;
            label217: {
                double segmentStartYaw = currentYaw;
                ((AimMotionEngine)instance).segmentStartYaw = segmentStartYaw;
                double segmentStartPitch = currentPitch;
                ((AimMotionEngine)instance).segmentStartPitch = segmentStartPitch;
                double segmentTargetYaw2 = targetYaw;
                ((AimMotionEngine)instance).segmentTargetYaw = segmentTargetYaw2;
                double segmentTargetPitch2 = targetPitch;
                ((AimMotionEngine)instance).segmentTargetPitch = segmentTargetPitch2;
                double targetYawDelta2 = ((AimMotionEngine)instance).targetYawDelta;
                double initialLeadResult = initialLeadImpl(wrapDegreesResult, targetYawDelta2);
                ((AimMotionEngine)instance).coord112 = initialLeadResult;
                double targetPitchDelta2 = ((AimMotionEngine)instance).targetPitchDelta;
                double initialLeadResult2 = initialLeadImpl(d5, targetPitchDelta2);
                ((AimMotionEngine)instance).coord113 = initialLeadResult2;
                ((AimMotionEngine)instance).count546 = tick;
                Random random = ((AimMotionEngine)instance).random;
                double d15 = Math.hypot(wrapDegreesResult, d5);
                double d16 = AimMotionEngine.Context.readDistance2((AimMotionEngine.Context)context);
                double d17 = AimMotionEngine.Context.readSpeed((AimMotionEngine.Context)context);
                double d18 = AimMotionEngine.Context.readTargetSpeed((AimMotionEngine.Context)context);
                int profileIndex = ((AimMotionEngine)instance).profileIndex;
                int profileIndex2 = AimMotionProfiles.select(random, d15, d16, d17, d18, profileIndex);
                ((AimMotionEngine)instance).profileIndex = profileIndex2;
                AimMotionProfiles.Profile profile = AimMotionProfiles.get(((AimMotionEngine)instance).profileIndex);
                ((AimMotionEngine)instance).profile = profile;
                int ticksResult = AimMotionProfiles.Profile.ticksImpl(((AimMotionEngine)instance).profile);
                ((AimMotionEngine)instance).count547 = ticksResult;
                Object yawEasing = nextEasingImpl(instance);
                ((AimMotionEngine)instance).yawEasing = (AimMotionEngine.Easing)yawEasing;
                Object pitchEasing = nextEasingImpl(instance);
                ((AimMotionEngine)instance).pitchEasing = (AimMotionEngine.Easing)pitchEasing;
                double d19 = ((AimMotionEngine)instance).random.nextDouble() * 0.24;
                double d20 = 0.88 + d19;
                ((AimMotionEngine)instance).coord118 = d20;
                double d21 = Math.abs(wrapDegreesResult);
                int i6 = d21 != 8.0 ? (!Double.isNaN(d21) && !Double.isNaN(8.0) ? Double.compare(d21, 8.0) : -1) : 0;
                if (i6 > 0) {
                    double obj6 = ((AimMotionEngine)instance).random.nextDouble();
                    int i7 = obj6 != 0.13 ? (!Double.isNaN(obj6) && !Double.isNaN(0.13) ? Double.compare(obj6, 0.13) : 1) : 0;
                    if (i7 < 0) {
                        double obj7 = ((AimMotionEngine)instance).random.nextDouble() * 0.65;
                        obj8 = Math.copySign(0.25 + obj7, wrapDegreesResult);
                        break label217;
                    }
                }

                obj8 = 0.0;
            }

            ((AimMotionEngine)instance).coord119 = obj8;
        }

        int obj9 = ((AimMotionEngine)instance).count546;
        double d22 = (tick - obj9 + 1) * d6;
        double d23 = ((AimMotionEngine)instance).count547;
        double clampResult2 = clampImpl(d22 / d23, 0.0, 1.0);
        double yawProgressResult = AimMotionProfiles.Profile.yawProgressImpl(((AimMotionEngine)instance).profile, d22);
        double d24 = 0.94 * yawProgressResult;
        double d25 = AimMotionEngine.Easing.applyImpl(((AimMotionEngine)instance).yawEasing, clampResult2);
        double d26 = 0.06 * d25;
        double d27 = d24 + d26;
        double pitchProgressResult = AimMotionProfiles.Profile.pitchProgressImpl(((AimMotionEngine)instance).profile, d22);
        double d28 = 0.94 * pitchProgressResult;
        double d29 = AimMotionEngine.Easing.applyImpl(((AimMotionEngine)instance).pitchEasing, clampResult2);
        double d30 = 0.06 * d29;
        double d31 = d28 + d30;
        double segmentStartYaw2 = ((AimMotionEngine)instance).segmentStartYaw;
        double segmentTargetYaw3 = ((AimMotionEngine)instance).segmentTargetYaw;
        double segmentStartYaw3 = ((AimMotionEngine)instance).segmentStartYaw;
        double wrapDegreesResult3 = wrapDegreesImpl(segmentTargetYaw3 - segmentStartYaw3);
        double d32 = ((AimMotionEngine)instance).coord112;
        double d33 = (wrapDegreesResult3 - d32) * d27;
        double d34 = segmentStartYaw2 + d33;
        double d35 = ((AimMotionEngine)instance).coord112;
        double d36 = d34 + d35;
        double d37 = targetYaw;
        double segmentTargetYaw4 = ((AimMotionEngine)instance).segmentTargetYaw;
        double wrapDegreesResult4 = wrapDegreesImpl(d37 - segmentTargetYaw4);
        double d38 = d36 + wrapDegreesResult4;
        double d39 = ((AimMotionEngine)instance).coord119;
        double pi = Math.PI;
        double d40 = Math.sin(clampResult2 * pi);
        double d41 = d39 * d40;
        double d42 = d38 + d41;
        double segmentTargetYaw5 = ((AimMotionEngine)instance).segmentTargetYaw;
        double segmentStartYaw4 = ((AimMotionEngine)instance).segmentStartYaw;
        double wrapDegreesResult5 = wrapDegreesImpl(segmentTargetYaw5 - segmentStartYaw4);
        double segmentTargetPitch3 = ((AimMotionEngine)instance).segmentTargetPitch;
        double segmentStartPitch2 = ((AimMotionEngine)instance).segmentStartPitch;
        double d43 = segmentTargetPitch3 - segmentStartPitch2;
        double pitchArcResult = AimMotionProfiles.Profile.pitchArcImpl(((AimMotionEngine)instance).profile, d22);
        double d44 = Math.abs(wrapDegreesResult5);
        double d45 = pitchArcResult * d44 * 0.22;
        double d46 = -2.0;
        double clampResult3 = clampImpl(d45, d46, 2.0);
        double segmentStartPitch3 = ((AimMotionEngine)instance).segmentStartPitch;
        double segmentTargetPitch4 = ((AimMotionEngine)instance).segmentTargetPitch;
        double segmentStartPitch4 = ((AimMotionEngine)instance).segmentStartPitch;
        double d47 = segmentTargetPitch4 - segmentStartPitch4;
        double d48 = ((AimMotionEngine)instance).coord113;
        double d49 = (d47 - d48) * d31;
        double d50 = segmentStartPitch3 + d49;
        double d51 = ((AimMotionEngine)instance).coord113;
        double d52 = d50 + d51;
        double d53 = targetPitch;
        double d54 = d52 + d53;
        double segmentTargetPitch5 = ((AimMotionEngine)instance).segmentTargetPitch;
        double d55 = d54 - segmentTargetPitch5 + clampResult3;
        double distanceScaleResult = distanceScaleImpl(AimMotionEngine.Context.readDistance2((AimMotionEngine.Context)context));
        double clampResult4 = clampImpl(AimMotionEngine.Context.readSpeed((AimMotionEngine.Context)context) * 0.5, 0.0, 0.24);
        double d56 = 1.0 + clampResult4;
        double clampResult5 = clampImpl(AimMotionEngine.Context.readFallDistance((AimMotionEngine.Context)context) * 0.012, 0.0, 0.1);
        double d57 = d56 + clampResult5;
        double clampResult6 = clampImpl(AimMotionEngine.Context.readSwing((AimMotionEngine.Context)context), 0.0, 1.0);
        double pi2 = Math.PI;
        double d58 = Math.sin(clampResult6 * pi2) * 0.07;
        double d59 = d57 + d58;
        double clampResult7 = clampImpl(AimMotionEngine.Context.readTargetSpeed((AimMotionEngine.Context)context) * 0.45, 0.0, 0.2);
        double d60 = d59 + clampResult7;
        double clampResult8 = clampImpl(Math.abs(AimMotionEngine.Context.readVerticalSpeed((AimMotionEngine.Context)context)) * 0.12, 0.0, 0.1);
        double d61 = d60 + clampResult8;
        double clampResult9 = clampImpl(Math.abs(AimMotionEngine.Context.readClosingSpeed((AimMotionEngine.Context)context)) * 0.3, 0.0, 0.12);
        double d62 = d61 + clampResult9;
        double d63 = ((AimMotionEngine)instance).coord120 * 0.94;
        double d64 = ((AimMotionEngine)instance).random.nextGaussian() * 0.014;
        double d65 = d63 + d64;
        double d66 = -0.12;
        double clampResult10 = clampImpl(d65, d66, 0.12);
        ((AimMotionEngine)instance).coord120 = clampResult10;
        double clampResult11 = clampImpl(Math.abs(((AimMotionEngine)instance).targetYawDelta) / 85.0, 0.0, 0.16);
        double d67;
        if (flag) {
            d67 = 1.36;
        } else {
            d67 = 0.72;
        }

        double obj10 = Math.hypot(wrapDegreesResult5, d43);
        double angleResult = AimMotionProfiles.Profile.angleImpl(((AimMotionEngine)instance).profile);
        double d68 = obj10 / angleResult;
        double d69 = Math.max(0.04, d68);
        double d70 = Math.abs(d43);
        double pitchMagnitudeResult = AimMotionProfiles.Profile.pitchMagnitudeImpl(((AimMotionEngine)instance).profile);
        double d71 = Math.max(1.0, pitchMagnitudeResult);
        double d72 = d70 / d71;
        double d73 = Math.max(d69, d72);
        double d74 = distanceScaleResult * d62;
        double d75 = ((AimMotionEngine)instance).coord118;
        double d76 = d74 * d75;
        double d77 = ((AimMotionEngine)instance).coord120;
        double d78 = 1.0 + d77 + clampResult11;
        double d79 = d76 * d78 * d67;
        double d80 = AimMotionProfiles.Profile.peakYawImpl(((AimMotionEngine)instance).profile) * d69;
        double d81 = Math.abs(((AimMotionEngine)instance).targetYawDelta) * 1.3 + 2.0;
        double d82 = Math.max(d80, d81) * d79;
        double d83 = Math.min(87.48002, d82);
        double d84 = d83 * 0.65;
        double d85 = Math.max(8.0, d84);
        double d86 = AimMotionProfiles.Profile.peakPitchImpl(((AimMotionEngine)instance).profile) * d73;
        double d87 = Math.abs(((AimMotionEngine)instance).targetPitchDelta) * 1.3 + 1.0;
        double d88 = Math.max(d86, d87) * d79;
        double d89 = Math.min(d85, d88);
        double d90 = Math.min(21.3000014, d89);
        double d91 = ((AimMotionEngine)instance).coord114 * 0.69;
        double d92 = ((AimMotionEngine)instance).noiseRandom.nextGaussian() * 0.24;
        double d93 = d91 + d92;
        double d94 = -1.0;
        double clampResult12 = clampImpl(d93, d94, 1.0);
        ((AimMotionEngine)instance).coord114 = clampResult12;
        double d95 = ((AimMotionEngine)instance).coord115 * 0.84;
        double d96 = ((AimMotionEngine)instance).noiseRandom.nextGaussian() * 0.11;
        double d97 = d95 + d96;
        double d98 = -1.0;
        double clampResult13 = clampImpl(d97, d98, 1.0);
        ((AimMotionEngine)instance).coord115 = clampResult13;
        double d99 = Math.abs(wrapDegreesResult);
        int i8 = d99 != 4.0 ? (!Double.isNaN(d99) && !Double.isNaN(4.0) ? Double.compare(d99, 4.0) : -1) : 0;
        if (i8 > 0 && (flag3 || ((AimMotionEngine)instance).count550 == 0 && ((AimMotionEngine)instance).noiseRandom.nextInt(24) == 0)) {
            double obj11 = ((AimMotionEngine)instance).noiseRandom.nextDouble() * 0.55;
            double d100 = 1.05 + obj11;
            if (!((AimMotionEngine)instance).noiseRandom.nextBoolean()) {
                d100 = -d100;
            }

            ((AimMotionEngine)instance).coord116 = d100;
            int length = Array.getLength(coordArray4);
            ((AimMotionEngine)instance).count550 = length;
        }

        double obj12 = 0.0;
        if (((AimMotionEngine)instance).count550 > 0) {
            double obj13 = ((AimMotionEngine)instance).coord116;
            double[] doubles = coordArray4;
            int length2 = Array.getLength(coordArray4);
            int i9 = ((AimMotionEngine)instance).count550;
            int i10 = length2 - i9;
            double d101 = doubles[i10];
            obj12 = obj13 * d101;
            int i11 = ((AimMotionEngine)instance).count550 - 1;
            ((AimMotionEngine)instance).count550 = i11;
        }

        double obj14;
        if (flag) {
            double clampResult14 = clampImpl(Math.hypot(wrapDegreesResult, d5) / 12.0, 0.0, 1.0);
            double d102 = 0.55 * clampResult14;
            obj14 = 0.45 + d102;
        } else {
            obj14 = 1.0;
        }

        double obj15 = (((AimMotionEngine)instance).coord114 * 0.34 + obj12) * obj14;
        double d103 = ((AimMotionEngine)instance).coord115 * 0.22;
        double d104 = obj12 * 0.12;
        double d105 = (d103 - d104) * obj14;
        double d106 = targetYaw + obj15;
        double d107 = currentYaw;
        double wrapDegreesResult6 = wrapDegreesImpl(d106 - d107);
        double d108 = targetPitch + d105;
        double d109 = -90.0;
        double clampResult15 = clampImpl(d108, d109, 90.0);
        double d110 = currentPitch;
        double d111 = clampResult15 - d110;
        double d112 = Math.max(d * 0.52, 0.055);
        double d113 = distanceScaleResult * d62 * d67;
        double d114 = ((AimMotionEngine)instance).coord120 * 0.5;
        double d115 = 1.0 + d114;
        double d116 = d113 * d115;
        double d117 = AimMotionProfiles.Profile.accelerationYawImpl(((AimMotionEngine)instance).profile) * d69;
        double d118 = Math.max(4.0, d117) * d116;
        double d119 = Math.min(69.955752, d118);
        double d120 = AimMotionProfiles.Profile.accelerationPitchImpl(((AimMotionEngine)instance).profile) * d73;
        double d121 = Math.max(2.0, d120) * d116;
        double d122 = Math.min(20.4, d121);
        double d123 = AimMotionProfiles.Profile.jerkYawImpl(((AimMotionEngine)instance).profile) * d69;
        double d124 = Math.max(6.0, d123) * d116;
        double d125 = Math.min(89.1643825, d124);
        double d126 = AimMotionProfiles.Profile.jerkPitchImpl(((AimMotionEngine)instance).profile) * d73;
        double d127 = Math.max(3.0, d126) * d116;
        double d128 = Math.min(32.1, d127);
        double d129 = d42 + obj15;
        double d130 = currentYaw;
        double wrapDegreesResult7 = wrapDegreesImpl(d129 - d130);
        double yawStep = ((AimMotionEngine)instance).yawStep;
        double targetYawDelta3 = ((AimMotionEngine)instance).targetYawDelta;
        double yawStepChange = ((AimMotionEngine)instance).yawStepChange;
        double yawStep2 = boundedStepImpl(wrapDegreesResult7, wrapDegreesResult6, yawStep, d83, d119, d125, d112, targetYawDelta3, yawStepChange);
        double d131 = d55 + d105;
        double d132 = currentPitch;
        double d133 = d131 - d132;
        double pitchStep = ((AimMotionEngine)instance).pitchStep;
        double targetPitchDelta3 = ((AimMotionEngine)instance).targetPitchDelta;
        double pitchStepChange = ((AimMotionEngine)instance).pitchStepChange;
        double pitchStep2 = boundedStepImpl(d133, d111, pitchStep, d90, d122, d128, d112, targetPitchDelta3, pitchStepChange);
        double yawStep3 = ((AimMotionEngine)instance).yawStep;
        double yawStepChange2 = yawStep2 - yawStep3;
        ((AimMotionEngine)instance).yawStepChange = yawStepChange2;
        double pitchStep3 = ((AimMotionEngine)instance).pitchStep;
        double pitchStepChange2 = pitchStep2 - pitchStep3;
        ((AimMotionEngine)instance).pitchStepChange = pitchStepChange2;
        ((AimMotionEngine)instance).yawStep = yawStep2;
        ((AimMotionEngine)instance).pitchStep = pitchStep2;
        double d134 = Math.abs(wrapDegreesResult6);
        int i12 = d134 != d112 ? (!Double.isNaN(d134) && !Double.isNaN(d112) ? Double.compare(d134, d112) : 1) : 0;
        if (i12 <= 0) {
            ((AimMotionEngine)instance).yawRemainder = 0.0;
        }

        double obj16 = Math.abs(d111);
        int i13 = obj16 != d112 ? (!Double.isNaN(obj16) && !Double.isNaN(d112) ? Double.compare(obj16, d112) : 1) : 0;
        if (i13 <= 0) {
            ((AimMotionEngine)instance).pitchRemainder = 0.0;
        }

        double yawRemainder = ((AimMotionEngine)instance).yawRemainder;
        double d135 = yawStep2 + yawRemainder;
        double d136 = -d83;
        double quantizeBoundedResult = quantizeBoundedImpl(d135, d, d136, d83);
        double pitchRemainder = ((AimMotionEngine)instance).pitchRemainder;
        double d137 = pitchStep2 + pitchRemainder;
        double d138 = -d90;
        double d139 = -90.0F - currentPitch;
        double d140 = Math.max(d138, d139);
        double d141 = 90.0F - currentPitch;
        double d142 = Math.min(d90, d141);
        double quantizeBoundedResult2 = quantizeBoundedImpl(d137, d, d140, d142);
        double d143 = Math.abs(wrapDegreesResult6);
        int i14 = d143 != d112 ? (!Double.isNaN(d143) && !Double.isNaN(d112) ? Double.compare(d143, d112) : 1) : 0;
        double yawRemainder2;
        if (i14 <= 0) {
            yawRemainder2 = 0.0;
        } else {
            double yawRemainder3 = ((AimMotionEngine)instance).yawRemainder;
            double d144 = yawStep2 + yawRemainder3 - quantizeBoundedResult;
            double d145 = -d;
            yawRemainder2 = clampImpl(d144, d145, d);
        }

        ((AimMotionEngine)instance).yawRemainder = yawRemainder2;
        double d146 = Math.abs(d111);
        int i15 = d146 != d112 ? (!Double.isNaN(d146) && !Double.isNaN(d112) ? Double.compare(d146, d112) : 1) : 0;
        double pitchRemainder2;
        if (i15 <= 0) {
            pitchRemainder2 = 0.0;
        } else {
            double pitchRemainder3 = ((AimMotionEngine)instance).pitchRemainder;
            double d147 = pitchStep2 + pitchRemainder3 - quantizeBoundedResult2;
            double d148 = -d;
            pitchRemainder2 = clampImpl(d147, d148, d);
        }

        ((AimMotionEngine)instance).pitchRemainder = pitchRemainder2;
        ((AimMotionEngine)instance).lastTurnTick = tick;
        float f = (float)(currentYaw + quantizeBoundedResult);
        float f2 = (float)(currentPitch + quantizeBoundedResult2);
        AimMotionEngine.Turn turn = new AimMotionEngine.Turn(f, f2);
        ((AimMotionEngine)instance).cachedTurn = turn;
        return turn;

    }

    public static double boundedStepImpl(
        double trajectoryError,
        double targetError,
        double previousStep,
        double maxStep,
        double maxAcceleration,
        double maxJerk,
        double deadband,
        double targetDelta,
        double previousAcceleration
    ) {
        double obj = Math.abs(targetError);
        int i = obj != deadband ? (!Double.isNaN(obj) && !Double.isNaN(deadband) ? Double.compare(obj, deadband) : 1) : 0;
        if (i <= 0) {
            return 0.0;
        }

        double obj2 = targetDelta * 0.15;
        double d = trajectoryError + obj2;
        double d2 = -maxStep;
        double d3 = clampImpl(d, d2, maxStep) - previousStep;
        double d4 = -maxAcceleration;
        double d5 = clampImpl(d3, d4, maxAcceleration) - previousAcceleration;
        double d6 = -maxJerk;
        double clampResult = clampImpl(d5, d6, maxJerk);
        double d7 = previousAcceleration + clampResult;
        double d8 = -maxAcceleration;
        double clampResult2 = clampImpl(d7, d8, maxAcceleration);
        double d9 = previousStep + clampResult2;
        double d10 = Math.abs(targetError) + 0.24;
        double d11 = -Math.min(maxStep, d10);
        double d12 = Math.abs(targetError) + 0.24;
        double d13 = Math.min(maxStep, d12);
        return clampImpl(d9, d11, d13);
    }

    public static double wrapDegreesImpl(double value) {
        double obj = Math.floor((value + 180.0) / 360.0) * 360.0;
        return value - obj;
    }

    public static void execStep277(Object obj, int i, boolean flag) {
        Object obj2 = obj;
        boolean flag2 = flag;
        int i2 = 0;

        AimMotionEngine.Point targetAimPoint;
        byte b;
        do {
            double obj3 = ((AimMotionEngine)obj2).random.nextDouble() * 0.76;
            double d = 0.12 + obj3;
            double d2 = ((AimMotionEngine)obj2).random.nextDouble() * 0.66;
            double d3 = 0.2 + d2;
            double d4 = ((AimMotionEngine)obj2).random.nextDouble() * 0.76;
            double d5 = 0.12 + d4;
            targetAimPoint = new AimMotionEngine.Point(d, d3, d5);
            double d6 = AimMotionEngine.Point.calcScalar134(((AimMotionEngine)obj2).currentAimPoint, targetAimPoint);
            int i3 = d6 != 0.25 ? (!Double.isNaN(d6) && !Double.isNaN(0.25) ? Double.compare(d6, 0.25) : 1) : 0;
            if (i3 >= 0) {
                break;
            }

            i2++;
            b = 12;
        } while (i2 < b);

        double d7 = AimMotionEngine.Point.calcScalar134(((AimMotionEngine)obj2).currentAimPoint, targetAimPoint);
        int i4 = d7 != 0.25 ? (!Double.isNaN(d7) && !Double.isNaN(0.25) ? Double.compare(d7, 0.25) : 1) : 0;
        if (i4 < 0) {
            double obj4 = AimMotionEngine.Point.readX5(((AimMotionEngine)obj2).currentAimPoint);
            int i5 = obj4 != 0.5 ? (!Double.isNaN(obj4) && !Double.isNaN(0.5) ? Double.compare(obj4, 0.5) : 1) : 0;
            double d8;
            if (i5 < 0) {
                d8 = 0.86;
            } else {
                d8 = 0.14;
            }

            double obj5 = AimMotionEngine.Point.readY6(((AimMotionEngine)obj2).currentAimPoint);
            int i6 = obj5 != 0.53 ? (!Double.isNaN(obj5) && !Double.isNaN(0.53) ? Double.compare(obj5, 0.53) : 1) : 0;
            double d9;
            if (i6 < 0) {
                d9 = 0.82;
            } else {
                d9 = 0.24;
            }

            double obj6 = AimMotionEngine.Point.readZ4(((AimMotionEngine)obj2).currentAimPoint);
            int i7 = obj6 != 0.5 ? (!Double.isNaN(obj6) && !Double.isNaN(0.5) ? Double.compare(obj6, 0.5) : 1) : 0;
            double d10;
            if (i7 < 0) {
                d10 = 0.86;
            } else {
                d10 = 0.14;
            }

            targetAimPoint = new AimMotionEngine.Point(d8, d9, d10);
        }

        if (flag2) {
            double obj7 = AimMotionEngine.Point.readY6(targetAimPoint);
            double d11 = AimMotionEngine.Point.readY6(((AimMotionEngine)obj2).currentAimPoint);
            double d12 = Math.abs(obj7 - d11);
            int i8 = d12 != 0.18 ? (!Double.isNaN(d12) && !Double.isNaN(0.18) ? Double.compare(d12, 0.18) : 1) : 0;
            if (i8 < 0) {
                double obj8 = AimMotionEngine.Point.readX5(targetAimPoint);
                double d13 = AimMotionEngine.Point.readY6(((AimMotionEngine)obj2).currentAimPoint);
                int i9 = d13 != 0.53 ? (!Double.isNaN(d13) && !Double.isNaN(0.53) ? Double.compare(d13, 0.53) : 1) : 0;
                double d14;
                if (i9 < 0) {
                    d14 = 0.82;
                } else {
                    d14 = 0.24;
                }

                double obj9 = AimMotionEngine.Point.readZ4(targetAimPoint);
                targetAimPoint = new AimMotionEngine.Point(obj8, d14, obj9);
            }
        }

        ((AimMotionEngine)obj2).targetAimPoint = targetAimPoint;
        ((AimMotionEngine)obj2).count548 = i;
        int i10;
        if (flag2) {
            int obj10 = ((AimMotionEngine)obj2).random.nextInt(6);
            i10 = 6 + obj10;
        } else {
            int obj11 = ((AimMotionEngine)obj2).random.nextInt(13);
            i10 = 9 + obj11;
        }

        double obj12 = AimMotionEngine.Point.calcScalar134(((AimMotionEngine)obj2).currentAimPoint, targetAimPoint);
        double pi = Math.PI;
        int i11 = (int)Math.ceil(obj12 * pi / 0.22);
        int i12 = Math.max(i10, i11);
        ((AimMotionEngine)obj2).count549 = i12;
    }

    public static double initialLeadImpl(double error, double targetDelta) {
        double obj = error * targetDelta;
        int i = obj != 0.0 ? (!Double.isNaN(obj) && !Double.isNaN(0.0) ? Double.compare(obj, 0.0) : 1) : 0;
        if (i > 0) {
            double obj2 = Math.abs(error);
            double d = Math.abs(targetDelta) * 2.0 + 8.0;
            int i2 = obj2 != d ? (!Double.isNaN(obj2) && !Double.isNaN(d) ? Double.compare(obj2, d) : -1) : 0;
            if (i2 <= 0) {
                double obj3 = Math.abs(error);
                double d2 = Math.abs(targetDelta);
                return Math.copySign(Math.min(obj3, d2), error);
            }
        }

        return 0.0;
    }

    public static Object nextEasingImpl(Object instance) {
        Object obj = instance;
        int easingCursor = ((AimMotionEngine)instance).easingCursor;
        int length = Array.getLength(((AimMotionEngine)instance).easingBag);
        if (easingCursor >= length) {
            AimMotionEngine.Easing[] easingBag = ((AimMotionEngine)instance).easingBag;
            int i = Array.getLength(((AimMotionEngine)instance).easingBag) - 1;
            Object obj2 = easingBag[i];
            int length2 = Array.getLength(((AimMotionEngine)instance).easingBag);

            for (int i2 = length2 - 1; i2 > 0; i2--) {
                Random random = ((AimMotionEngine)obj).random;
                int i3 = i2 + 1;
                int i4 = random.nextInt(i3);
                Object obj3 = ((AimMotionEngine)obj).easingBag[i2];
                AimMotionEngine.Easing[] easingBag2 = ((AimMotionEngine)obj).easingBag;
                Object obj4 = ((AimMotionEngine)obj).easingBag[i4];
                easingBag2[i2] = (Easing)(obj4);
                AimMotionEngine.Easing[] easingBag3 = ((AimMotionEngine)obj).easingBag;
                easingBag3[i4] = (Easing)(obj3);
            }

            if (((AimMotionEngine)obj).easingBag[0] == obj2) {
                Object obj5 = ((AimMotionEngine)obj).easingBag[0];
                AimMotionEngine.Easing[] easingBag4 = ((AimMotionEngine)obj).easingBag;
                Object obj6 = ((AimMotionEngine)obj).easingBag[1];
                easingBag4[0] = (Easing)(obj6);
                AimMotionEngine.Easing[] easingBag5 = ((AimMotionEngine)obj).easingBag;
                easingBag5[1] = (Easing)(obj5);
            }

            ((AimMotionEngine)obj).easingCursor = 0;
        }

        AimMotionEngine.Easing[] easingBag6 = ((AimMotionEngine)obj).easingBag;
        int easingCursor2 = ((AimMotionEngine)obj).easingCursor;
        int easingCursor3 = easingCursor2 + 1;
        ((AimMotionEngine)obj).easingCursor = easingCursor3;
        return easingBag6[easingCursor2];

    }

    public static double distanceScaleImpl(double distance) {
        double obj = (Math.max(0.0, distance) - 2.6) / 1.65;
        double d = Math.exp(-obj * obj);
        double d2 = 0.14 * d;
        return 0.86 + d2;
    }

    public static double interpolateImpl(double from, double to, double progress) {
        double obj = (to - from) * progress;
        return from + obj;
    }

    public static double quantizeBoundedImpl(double value, double quantum, double minimum, double maximum) {
        double obj = Math.round(value / quantum);
        double d = Math.ceil(minimum / quantum);
        double d2 = Math.floor(maximum / quantum);
        return clampImpl(obj, d, d2) * quantum;
    }

    static {
        double[] obj = new double[]{0.45, 1.0, 0.35};
        coordArray4 = obj;
    }

    public record Context(double distance, double speed, double fallDistance, double swing, double targetSpeed, double verticalSpeed, double closingSpeed) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public double distance() {
            return distanceImpl(this);
        }

        public double speed() {
            return speedImpl(this);
        }

        public double fallDistance() {
            Object instance = this;
            return ((AimMotionEngine.Context)instance).fallDistance;
                }

        public double swing() {
            Object instance = this;
            return ((AimMotionEngine.Context)instance).swing;
                }

        public double targetSpeed() {
            Object instance = this;
            return ((AimMotionEngine.Context)instance).targetSpeed;
                }

        public double verticalSpeed() {
            Object instance = this;
            return ((AimMotionEngine.Context)instance).verticalSpeed;
                }

        public double closingSpeed() {
            Object instance = this;
            return ((AimMotionEngine.Context)instance).closingSpeed;
                }

        private static String buildText112(AimMotionEngine.Context context) {
            return RecordSupport.toString(
                context,
                AimMotionEngine.Context.class,
                "distance;speed;fallDistance;swing;targetSpeed;verticalSpeed;closingSpeed",
                "1:distance\n1:speed\n1:fallDistance\n1:swing\n1:targetSpeed\n1:verticalSpeed\n1:closingSpeed"
            );
        }

        private static int calcNum229(AimMotionEngine.Context context) {
            return RecordSupport.hashCode(
                context,
                AimMotionEngine.Context.class,
                "distance;speed;fallDistance;swing;targetSpeed;verticalSpeed;closingSpeed",
                "1:distance\n1:speed\n1:fallDistance\n1:swing\n1:targetSpeed\n1:verticalSpeed\n1:closingSpeed"
            );
        }

        private static boolean evalCheck511(AimMotionEngine.Context context, Object obj) {
            return RecordSupport.equals(
                context,
                obj,
                AimMotionEngine.Context.class,
                "distance;speed;fallDistance;swing;targetSpeed;verticalSpeed;closingSpeed",
                "1:distance\n1:speed\n1:fallDistance\n1:swing\n1:targetSpeed\n1:verticalSpeed\n1:closingSpeed"
            );
        }

        public static double readSpeed(AimMotionEngine.Context context) {
            return context.speed;
        }

        public static double readTargetSpeed(AimMotionEngine.Context context) {
            return context.targetSpeed;
        }

        public static double readVerticalSpeed(AimMotionEngine.Context context) {
            return context.verticalSpeed;
        }

        public static double readDistance2(AimMotionEngine.Context context) {
            return context.distance;
        }

        public static double readFallDistance(AimMotionEngine.Context context) {
            return context.fallDistance;
        }

        public static double readSwing(AimMotionEngine.Context context) {
            return context.swing;
        }

        public static double readClosingSpeed(AimMotionEngine.Context context) {
            return context.closingSpeed;
        }

        public static double distanceImpl(Object instance) {
            return ((AimMotionEngine.Context)instance).distance;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return evalCheck511((AimMotionEngine.Context)instance, other);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum229((AimMotionEngine.Context)instance);
        }

        public static double speedImpl(Object instance) {
            return ((AimMotionEngine.Context)instance).speed;
        }

        public static Object toStringImpl(Object instance) {
            return buildText112((AimMotionEngine.Context)instance);
        }

    }

    public enum Easing {
        IN_SINE,
        OUT_SINE,
        IN_OUT_SINE,
        IN_QUAD,
        OUT_QUAD,
        IN_OUT_QUAD,
        IN_CUBIC,
        OUT_CUBIC,
        IN_OUT_CUBIC,
        IN_QUART,
        OUT_QUART,
        IN_OUT_QUART,
        IN_QUINT,
        OUT_QUINT,
        IN_OUT_QUINT,
        IN_EXPO,
        OUT_EXPO,
        IN_OUT_EXPO,
        IN_CIRC,
        OUT_CIRC,
        IN_OUT_CIRC,
        IN_BACK,
        OUT_BACK,
        IN_OUT_BACK,
        IN_ELASTIC,
        OUT_ELASTIC,
        IN_OUT_ELASTIC,
        IN_BOUNCE,
        OUT_BOUNCE,
        IN_OUT_BOUNCE;

        public double apply(double progress) {
            return applyImpl(this, progress);
        }

        public static double applyImpl(Object instance, double progress) {
            double obj = AimMotionEngine.readValue1001(progress, 0.0, 1.0);
            int i = obj != 0.0 ? (!Double.isNaN(obj) && !Double.isNaN(0.0) ? Double.compare(obj, 0.0) : -1) : 0;
            if (i != 0) {
                int obj2 = obj != 1.0 ? (!Double.isNaN(obj) && !Double.isNaN(1.0) ? Double.compare(obj, 1.0) : -1) : 0;
                if (obj2 != 0) {
                    int obj3 = ((AimMotionEngine.Easing)instance).ordinal() / 3;
                    int i2 = ((AimMotionEngine.Easing)instance).ordinal() % 3;
                    if (i2 == 0) {
                        return runStep35(obj3, obj);
                    }

                    if (i2 == 1) {
                        double obj4 = 1.0 - obj;
                        double d = runStep35(obj3, obj4);
                        return 1.0 - d;
                    }

                    int obj5 = obj != 0.5 ? (!Double.isNaN(obj) && !Double.isNaN(0.5) ? Double.compare(obj, 0.5) : 1) : 0;
                    double d2;
                    if (obj5 < 0) {
                        double obj6 = obj * 2.0;
                        d2 = runStep35(obj3, obj6) / 2.0;
                    } else {
                        double obj7 = obj * 2.0;
                        double d3 = 2.0 - obj7;
                        double d4 = runStep35(obj3, d3) / 2.0;
                        d2 = 1.0 - d4;
                    }

                    return d2;
                }
            }

            return obj;
        }

        public static Object resolveObject533(Object obj) {
            Enum obj2 = Enum.valueOf(AimMotionEngine.Easing.class, (String)obj);
            return (AimMotionEngine.Easing)obj2;
        }

        public static Object resolveObject275() {
            return (AimMotionEngine.Easing[])values().clone();
        }

        public static double runStep35(int i, double d) {
            double obj;
            switch (i) {
                case 0:
                    double pi = Math.PI;
                    double d2 = Math.cos(d * pi / 2.0);
                    obj = 1.0 - d2;
                    break;
                case 1:
                case 2:
                case 3:
                case 4:
                    double obj2 = i + 1;
                    obj = Math.pow(d, obj2);
                    break;
                case 5:
                    double obj3 = 10.0 * d - 10.0;
                    obj = Math.pow(2.0, obj3);
                    break;
                case 6:
                    double obj4 = d * d;
                    double d3 = 1.0 - obj4;
                    double d4 = Math.sqrt(Math.max(0.0, d3));
                    obj = 1.0 - d4;
                    break;
                case 7:
                    double obj5 = 2.70158 * d * d * d;
                    double d5 = 1.70158 * d * d;
                    obj = obj5 - d5;
                    break;
                case 8:
                    double obj6 = 10.0 * d - 10.0;
                    double d6 = -Math.pow(2.0, obj6);
                    double d7 = (10.0 * d - 10.75) * 2.0;
                    double pi2 = Math.PI;
                    double d8 = Math.sin(d7 * pi2 / 3.0);
                    obj = d6 * d8;
                    break;
                default:
                    double obj7 = calcScalar4(1.0 - d);
                    obj = 1.0 - obj7;
            }

            return obj;
        }

        public static Object resolveObject546() {
            AimMotionEngine.Easing[] obj = new AimMotionEngine.Easing[30];
            AimMotionEngine.Easing inSine = IN_SINE;
            obj[0] = inSine;
            AimMotionEngine.Easing outSine = OUT_SINE;
            obj[1] = outSine;
            AimMotionEngine.Easing inOutSine = IN_OUT_SINE;
            obj[2] = inOutSine;
            AimMotionEngine.Easing inQuad = IN_QUAD;
            obj[3] = inQuad;
            AimMotionEngine.Easing outQuad = OUT_QUAD;
            obj[4] = outQuad;
            AimMotionEngine.Easing inOutQuad = IN_OUT_QUAD;
            obj[5] = inOutQuad;
            AimMotionEngine.Easing inCubic = IN_CUBIC;
            obj[6] = inCubic;
            AimMotionEngine.Easing outCubic = OUT_CUBIC;
            obj[7] = outCubic;
            AimMotionEngine.Easing inOutCubic = IN_OUT_CUBIC;
            obj[8] = inOutCubic;
            AimMotionEngine.Easing inQuart = IN_QUART;
            obj[9] = inQuart;
            AimMotionEngine.Easing outQuart = OUT_QUART;
            obj[10] = outQuart;
            AimMotionEngine.Easing inOutQuart = IN_OUT_QUART;
            obj[11] = inOutQuart;
            AimMotionEngine.Easing inQuint = IN_QUINT;
            obj[12] = inQuint;
            AimMotionEngine.Easing outQuint = OUT_QUINT;
            obj[13] = outQuint;
            AimMotionEngine.Easing inOutQuint = IN_OUT_QUINT;
            obj[14] = inOutQuint;
            AimMotionEngine.Easing inExpo = IN_EXPO;
            obj[15] = inExpo;
            AimMotionEngine.Easing outExpo = OUT_EXPO;
            obj[16] = outExpo;
            AimMotionEngine.Easing inOutExpo = IN_OUT_EXPO;
            obj[17] = inOutExpo;
            AimMotionEngine.Easing inCirc = IN_CIRC;
            obj[18] = inCirc;
            AimMotionEngine.Easing outCirc = OUT_CIRC;
            obj[19] = outCirc;
            AimMotionEngine.Easing inOutCirc = IN_OUT_CIRC;
            obj[20] = inOutCirc;
            AimMotionEngine.Easing inBack = IN_BACK;
            obj[21] = inBack;
            AimMotionEngine.Easing outBack = OUT_BACK;
            obj[22] = outBack;
            AimMotionEngine.Easing inOutBack = IN_OUT_BACK;
            obj[23] = inOutBack;
            AimMotionEngine.Easing inElastic = IN_ELASTIC;
            obj[24] = inElastic;
            AimMotionEngine.Easing outElastic = OUT_ELASTIC;
            obj[25] = outElastic;
            AimMotionEngine.Easing inOutElastic = IN_OUT_ELASTIC;
            obj[26] = inOutElastic;
            AimMotionEngine.Easing inBounce = IN_BOUNCE;
            obj[27] = inBounce;
            AimMotionEngine.Easing outBounce = OUT_BOUNCE;
            obj[28] = outBounce;
            AimMotionEngine.Easing inOutBounce = IN_OUT_BOUNCE;
            obj[29] = inOutBounce;
            return obj;
        }

        public static double calcScalar4(double d) {
            int obj = d != 0.36363636363636365
                ? (!Double.isNaN(d) && !Double.isNaN(0.36363636363636365) ? Double.compare(d, 0.36363636363636365) : 1)
                : 0;
            if (obj < 0) {
                return 7.5625 * d * d;
            } else {
                int obj2 = d != 0.7272727272727273
                    ? (!Double.isNaN(d) && !Double.isNaN(0.7272727272727273) ? Double.compare(d, 0.7272727272727273) : 1)
                    : 0;
                if (obj2 < 0) {
                    double obj3 = d - 0.5454545454545454;
                    return 7.5625 * obj3 * obj3 + 0.75;
                } else {
                    int obj4 = d != 0.9090909090909091
                        ? (!Double.isNaN(d) && !Double.isNaN(0.9090909090909091) ? Double.compare(d, 0.9090909090909091) : 1)
                        : 0;
                    if (obj4 < 0) {
                        double obj5 = d - 0.8181818181818182;
                        return 7.5625 * obj5 * obj5 + 0.9375;
                    } else {
                        double obj6 = d - 0.9545454545454546;
                        return 7.5625 * obj6 * obj6 + 0.984375;
                    }
                }
            }
        }
    }

    public enum Phase {
        AIM,
        RELEASE;

        public static Object resolveObject269(Object obj) {
            Enum obj2 = Enum.valueOf(AimMotionEngine.Phase.class, (String)obj);
            return (AimMotionEngine.Phase)obj2;
        }

        public static Object resolveObject433() {
            return (AimMotionEngine.Phase[])values().clone();
        }

        public static Object resolveObject271() {
            AimMotionEngine.Phase[] obj = new AimMotionEngine.Phase[2];
            AimMotionEngine.Phase aim = AIM;
            obj[0] = aim;
            AimMotionEngine.Phase release = RELEASE;
            obj[1] = release;
            return obj;
        }
    }

    public record Point(double x, double y, double z) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public double x() {
            Object obj = this;
            return ((AimMotionEngine.Point)obj).x;
                }

        public double y() {
            Object obj = this;
            return ((AimMotionEngine.Point)obj).y;
                }

        public double z() {
            Object obj = this;
            return ((AimMotionEngine.Point)obj).z;
                }

        private static String buildText11(AimMotionEngine.Point point) {
            return RecordSupport.toString(point, AimMotionEngine.Point.class, "x;y;z", "1:x\n1:y\n1:z");
        }

        private static int calcNum180(AimMotionEngine.Point point) {
            return RecordSupport.hashCode(point, AimMotionEngine.Point.class, "x;y;z", "1:x\n1:y\n1:z");
        }

        private static boolean evalCheck464(AimMotionEngine.Point point, Object obj) {
            return RecordSupport.equals(point, obj, AimMotionEngine.Point.class, "x;y;z", "1:x\n1:y\n1:z");
        }

        public static double readX5(AimMotionEngine.Point point) {
            return point.x;
        }

        public static double readY6(AimMotionEngine.Point point) {
            return point.y;
        }

        public static double readZ4(AimMotionEngine.Point point) {
            return point.z;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return evalCheck464((AimMotionEngine.Point)instance, other);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum180((AimMotionEngine.Point)instance);
        }

        public static Object toStringImpl(Object instance) {
            return buildText11((AimMotionEngine.Point)instance);
        }

        public static double calcScalar134(Object obj, Object obj2) {
            double x = ((AimMotionEngine.Point)obj).x;
            double x2 = ((AimMotionEngine.Point)obj2).x;
            double d = Math.pow(x - x2, 2.0);
            double y = ((AimMotionEngine.Point)obj).y;
            double y2 = ((AimMotionEngine.Point)obj2).y;
            double d2 = Math.pow(y - y2, 2.0);
            double d3 = d + d2;
            double z = ((AimMotionEngine.Point)obj).z;
            double z2 = ((AimMotionEngine.Point)obj2).z;
            double d4 = Math.pow(z - z2, 2.0);
            return Math.sqrt(d3 + d4);
        }
    }

    public record Turn(float yaw, float pitch) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public float yaw() {
            return yawImpl(this);
        }

        public float pitch() {
            return pitchImpl(this);
        }

        private static String buildText57(AimMotionEngine.Turn turn) {
            return RecordSupport.toString(turn, AimMotionEngine.Turn.class, "yaw;pitch", "1:yaw\n1:pitch");
        }

        private static int calcNum230(AimMotionEngine.Turn turn) {
            return RecordSupport.hashCode(turn, AimMotionEngine.Turn.class, "yaw;pitch", "1:yaw\n1:pitch");
        }

        private static boolean evalCheck537(AimMotionEngine.Turn turn, Object obj) {
            return RecordSupport.equals(turn, obj, AimMotionEngine.Turn.class, "yaw;pitch", "1:yaw\n1:pitch");
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return evalCheck537((AimMotionEngine.Turn)instance, other);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum230((AimMotionEngine.Turn)instance);
        }

        public static float pitchImpl(Object instance) {
            return ((AimMotionEngine.Turn)instance).pitch;
        }

        public static Object toStringImpl(Object instance) {
            return buildText57((AimMotionEngine.Turn)instance);
        }

        public static float yawImpl(Object instance) {
            return ((AimMotionEngine.Turn)instance).yaw;
        }
    }
}
