package ru.veylance.client.module.combat.killaura;

import java.lang.reflect.Array;
import java.util.Random;
import net.minecraft.util.Mth;
import ru.veylance.client.util.RecordSupport;

public final class FunTime2RotationSampler {
    private static final double[] YAW_QUANTILES;
    private static final double[] PITCH_QUANTILES;
    public static final double coord127 = 0.522;
    private static final double coord128 = 0.813;
    private static final double coord129 = 0.805;
    private static final double coord130 = 0.05;
    private static final double coord131 = 0.18;
    private static final double coord132 = 0.13;
    private static final double coord133 = 0.418;
    private static final double coord134 = 0.34;
    private static final double coord135 = 0.138;
    private static final double coord136 = 0.041;
    private static final double coord137 = 1.35;
    private static final double coord138 = 0.6;
    private static final int count553 = 3;
    private static final double coord139 = 0.3;
    private static final double referenceHalfWidthDegrees;
    private static final double coord140 = 0.55;
    private final Random random;
    private boolean hasPreviousInput;
    private float lastInputYaw;
    private float lastInputPitch;
    private int postAttackTicks;
    private double yawResidual;
    private double pitchResidual;

    public FunTime2RotationSampler(Random random) {
        this.random = random;
    }

    public void reset() {
        resetImpl(this);
    }

    public void onAttack() {
        onAttackImpl(this);
    }

    public FunTime2RotationSampler.Turn step(float yaw, float pitch, FunTime2RotationSampler.View view, boolean slowTracking, boolean constrainToView, float mouseStep) {
        return (FunTime2RotationSampler.Turn)stepImpl(this, yaw, pitch, view, slowTracking, constrainToView, mouseStep);
    }

    public static double normalCdf(double value) {
        return normalCdfImpl(value);
    }

    public static double normalCdfImpl(double value) {
        double obj = Math.abs(value);
        double d = Math.sqrt(2.0);
        double d2 = obj / d;
        double d3 = 0.3275911 * d2;
        double d4 = 1.0 + d3;
        double d5 = 1.0 / d4;
        double d6 = (((1.061405429 * d5 - 1.453152027) * d5 + 1.421413741) * d5 - 0.284496736) * d5 + 0.254829592;
        double d7 = d6 * d5;
        double d8 = Math.exp(-d2 * d2);
        double d9 = d7 * d8;
        double d10 = 1.0 - d9;
        int i = value != 0.0 ? (!Double.isNaN(value) && !Double.isNaN(0.0) ? Double.compare(value, 0.0) : -1) : 0;
        double d11;
        if (i >= 0) {
            double obj2 = 1.0 + d10;
            d11 = 0.5 * obj2;
        } else {
            double obj3 = 1.0 - d10;
            d11 = 0.5 * obj3;
        }

        return d11;
    }

    public static void onAttackImpl(Object instance) {
        ((FunTime2RotationSampler)instance).postAttackTicks = 3;
    }

    public static void resetImpl(Object instance) {
        ((FunTime2RotationSampler)instance).hasPreviousInput = false;
        ((FunTime2RotationSampler)instance).postAttackTicks = 0;
        ((FunTime2RotationSampler)instance).yawResidual = 0.0;
        ((FunTime2RotationSampler)instance).pitchResidual = 0.0;
    }

    public static Object stepImpl(Object instance, float yaw, float pitch, Object view, boolean slowTracking, boolean constrainToView, float mouseStep) {
        boolean obj = slowTracking;
        boolean flag = constrainToView;
        float aimYawResult = FunTime2RotationSampler.View.aimYawImpl(view);
        double d = Mth.wrapDegrees(yaw - aimYawResult);
        float aimPitchResult = FunTime2RotationSampler.View.aimPitchImpl(view);
        double d2 = pitch - aimPitchResult;
        boolean hasPreviousInput = ((FunTime2RotationSampler)instance).hasPreviousInput;
        double d3;
        if (hasPreviousInput) {
            float lastInputYaw = ((FunTime2RotationSampler)instance).lastInputYaw;
            float aimYawResult2 = FunTime2RotationSampler.View.aimYawImpl(view);
            d3 = Mth.wrapDegrees(lastInputYaw - aimYawResult2);
        } else {
            d3 = d;
        }

        boolean hasPreviousInput2 = ((FunTime2RotationSampler)instance).hasPreviousInput;
        double d4;
        if (hasPreviousInput2) {
            float lastInputPitch = ((FunTime2RotationSampler)instance).lastInputPitch;
            float aimPitchResult2 = FunTime2RotationSampler.View.aimPitchImpl(view);
            d4 = lastInputPitch - aimPitchResult2;
        } else {
            d4 = d2;
        }

        ((FunTime2RotationSampler)instance).hasPreviousInput = true;
        ((FunTime2RotationSampler)instance).lastInputYaw = yaw;
        ((FunTime2RotationSampler)instance).lastInputPitch = pitch;
        int postAttackTicks = ((FunTime2RotationSampler)instance).postAttackTicks;
        double d5;
        if (postAttackTicks > 0 || flag) {
            d5 = 1.35;
        } else if (obj) {
            d5 = 0.6;
        } else {
            d5 = 1.0;
        }

        if (((FunTime2RotationSampler)instance).postAttackTicks > 0) {
            int postAttackTicks2 = ((FunTime2RotationSampler)instance).postAttackTicks - 1;
            ((FunTime2RotationSampler)instance).postAttackTicks = postAttackTicks2;
        }

        double obj2;
        double d7;
        double d9;
        double d10;
        double d11;
        boolean flag2;
        double d13;
        label185: {
            double halfWidthResult = FunTime2RotationSampler.View.halfWidthImpl(view);
            obj2 = Math.max(0.5, halfWidthResult);
            float feetResult = FunTime2RotationSampler.View.feetImpl(view);
            float topResult = FunTime2RotationSampler.View.topImpl(view);
            double d6 = (feetResult - topResult) * 0.5;
            d7 = Math.max(0.5, d6);
            double d8 = 0.813 * d5;
            double referenceHalfWidthDegrees = FunTime2RotationSampler.referenceHalfWidthDegrees;
            double clampResult = clampImpl(obj2 / referenceHalfWidthDegrees, 0.55, 1.0);
            d9 = d8 * clampResult;
            d10 = ((FunTime2RotationSampler)instance).random.nextGaussian();
            d11 = Math.sqrt(0.3519749999999999);
            double d12 = ((FunTime2RotationSampler)instance).random.nextDouble();
            int i = d12 != 0.05 ? (!Double.isNaN(d12) && !Double.isNaN(0.05) ? Double.compare(d12, 0.05) : 1) : 0;
            flag2 = i < 0;
            if (!flag2) {
                double obj3 = ((FunTime2RotationSampler)instance).random.nextDouble();
                int i2 = obj3 != 0.18 ? (!Double.isNaN(obj3) && !Double.isNaN(0.18) ? Double.compare(obj3, 0.18) : 1) : 0;
                if (i2 >= 0) {
                    double[] yawQuantiles = YAW_QUANTILES;
                    double d14 = 0.805 * d10;
                    double d15 = ((FunTime2RotationSampler)instance).random.nextGaussian();
                    double d16 = d11 * d15;
                    double d17 = d14 + d16;
                    double sampleQuantileResult = sampleQuantileImpl(instance, yawQuantiles, d17);
                    d13 = d9 * sampleQuantileResult;
                    break label185;
                }
            }

            d13 = 0.0;
        }

        double obj5;
        label173: {
            if (!flag2) {
                double obj4 = ((FunTime2RotationSampler)instance).random.nextDouble();
                int i3 = obj4 != 0.13 ? (!Double.isNaN(obj4) && !Double.isNaN(0.13) ? Double.compare(obj4, 0.13) : 1) : 0;
                if (i3 >= 0) {
                    double[] pitchQuantiles = PITCH_QUANTILES;
                    double d18 = 0.805 * d10;
                    double d19 = ((FunTime2RotationSampler)instance).random.nextGaussian();
                    double d20 = d11 * d19;
                    double d21 = d18 + d20;
                    double sampleQuantileResult2 = sampleQuantileImpl(instance, pitchQuantiles, d21);
                    obj5 = d9 * sampleQuantileResult2;
                    break label173;
                }
            }

            obj5 = 0.0;
        }

        int obj6 = d13 != 0.0 ? (!Double.isNaN(d13) && !Double.isNaN(0.0) ? Double.compare(d13, 0.0) : -1) : 0;
        double d22;
        if (obj6 == 0) {
            d22 = 0.0;
        } else {
            double obj7 = Math.abs(d3);
            double d23 = 0.418 * obj7 / obj2;
            double correctiveDirectionResult = correctiveDirectionImpl(instance, d3, d23);
            double d24 = d13 * correctiveDirectionResult;
            double d25 = 0.138 * d;
            d22 = d24 - d25;
        }

        int obj8 = obj5 != 0.0 ? (!Double.isNaN(obj5) && !Double.isNaN(0.0) ? Double.compare(obj5, 0.0) : -1) : 0;
        double d26;
        if (obj8 == 0) {
            d26 = 0.0;
        } else {
            double obj9 = Math.abs(d4);
            double d27 = 0.34 * obj9 / d7;
            double correctiveDirectionResult2 = correctiveDirectionImpl(instance, d4, d27);
            double d28 = obj5 * correctiveDirectionResult2;
            double d29 = 0.041 * d2;
            d26 = d28 - d29;
        }

        float centerYawResult = FunTime2RotationSampler.View.centerYawImpl(view);
        double d30 = Mth.wrapDegrees(yaw - centerYawResult);
        double d31 = -FunTime2RotationSampler.View.halfWidthImpl(view);
        double halfWidthResult2 = FunTime2RotationSampler.View.halfWidthImpl(view);
        double outsideRangeErrorResult = outsideRangeErrorImpl(d30, d31, halfWidthResult2);
        double d32 = 0.3 * outsideRangeErrorResult;
        double d33 = d22 - d32;
        double d34 = pitch;
        double topResult2 = FunTime2RotationSampler.View.topImpl(view);
        double feetResult2 = FunTime2RotationSampler.View.feetImpl(view);
        double outsideRangeErrorResult2 = outsideRangeErrorImpl(d34, topResult2, feetResult2);
        double d35 = 0.3 * outsideRangeErrorResult2;
        double d36 = d26 - d35;
        if (flag) {
            float feetResult3 = FunTime2RotationSampler.View.feetImpl(view);
            float topResult3 = FunTime2RotationSampler.View.topImpl(view);
            double d37 = feetResult3 - topResult3;
            double d38 = d30 + d33;
            double d39 = pitch + d36;
            boolean occludedResult = FunTime2RotationSampler.View.occludedImpl(view);
            double d45;
            double d50;
            if (occludedResult) {
                float aimYawResult3 = FunTime2RotationSampler.View.aimYawImpl(view);
                float centerYawResult2 = FunTime2RotationSampler.View.centerYawImpl(view);
                double d40 = Mth.wrapDegrees(aimYawResult3 - centerYawResult2);
                double d41 = FunTime2RotationSampler.View.halfWidthImpl(view) * 0.15;
                double d42 = d40 - d41;
                double d43 = FunTime2RotationSampler.View.halfWidthImpl(view) * 0.15;
                double d44 = d40 + d43;
                d45 = clampImpl(d38, d42, d44);
                double aimPitchResult3 = FunTime2RotationSampler.View.aimPitchImpl(view);
                double d46 = d37 * 0.1;
                double d47 = aimPitchResult3 - d46;
                double aimPitchResult4 = FunTime2RotationSampler.View.aimPitchImpl(view);
                double d48 = d37 * 0.1;
                double d49 = aimPitchResult4 + d48;
                d50 = clampImpl(d39, d47, d49);
            } else {
                double obj10 = -FunTime2RotationSampler.View.halfWidthImpl(view) * 0.85;
                double d51 = FunTime2RotationSampler.View.halfWidthImpl(view) * 0.85;
                d45 = clampImpl(d38, obj10, d51);
                double topResult4 = FunTime2RotationSampler.View.topImpl(view);
                double d52 = d37 * 0.1;
                double d53 = topResult4 + d52;
                double feetResult4 = FunTime2RotationSampler.View.feetImpl(view);
                double d54 = d37 * 0.1;
                double d55 = feetResult4 - d54;
                d50 = clampImpl(d39, d53, d55);
            }

            d33 = d45 - d30;
            double d56 = pitch;
            d36 = d50 - d56;
        }

        double obj11 = -87.48002;
        double clampResult2 = clampImpl(d33, obj11, 87.48002);
        double d57 = -21.3000014;
        double d58 = -90.0;
        double d59 = pitch;
        double d60 = d58 - d59;
        double d61 = Math.max(d57, d60);
        double d62 = pitch;
        double d63 = 90.0 - d62;
        double d64 = Math.min(21.3000014, d63);
        double clampResult3 = clampImpl(d36, d61, d64);
        int i4 = clampResult2 != 0.0 ? (!Double.isNaN(clampResult2) && !Double.isNaN(0.0) ? Double.compare(clampResult2, 0.0) : -1) : 0;
        double d65;
        if (i4 == 0) {
            d65 = 0.0;
        } else {
            double yawResidual = ((FunTime2RotationSampler)instance).yawResidual;
            double d66 = clampResult2 + yawResidual;
            double d67 = mouseStep;
            d65 = quantizeImpl(d66, d67);
        }

        int obj12 = clampResult3 != 0.0 ? (!Double.isNaN(clampResult3) && !Double.isNaN(0.0) ? Double.compare(clampResult3, 0.0) : -1) : 0;
        double d68;
        if (obj12 == 0) {
            d68 = 0.0;
        } else {
            double pitchResidual = ((FunTime2RotationSampler)instance).pitchResidual;
            double d69 = clampResult3 + pitchResidual;
            double d70 = mouseStep;
            d68 = quantizeImpl(d69, d70);
        }

        int obj13 = clampResult2 != 0.0 ? (!Double.isNaN(clampResult2) && !Double.isNaN(0.0) ? Double.compare(clampResult2, 0.0) : -1) : 0;
        if (obj13 != 0) {
            double yawResidual2 = ((FunTime2RotationSampler)instance).yawResidual;
            double d71 = clampResult2 + yawResidual2 - d65;
            double d72 = -mouseStep;
            double d73 = mouseStep;
            double yawResidual3 = clampImpl(d71, d72, d73);
            ((FunTime2RotationSampler)instance).yawResidual = yawResidual3;
        }

        int obj14 = clampResult3 != 0.0 ? (!Double.isNaN(clampResult3) && !Double.isNaN(0.0) ? Double.compare(clampResult3, 0.0) : -1) : 0;
        if (obj14 != 0) {
            double pitchResidual2 = ((FunTime2RotationSampler)instance).pitchResidual;
            double d74 = clampResult3 + pitchResidual2 - d68;
            double d75 = -mouseStep;
            double d76 = mouseStep;
            double pitchResidual3 = clampImpl(d74, d75, d76);
            ((FunTime2RotationSampler)instance).pitchResidual = pitchResidual3;
        }

        float obj15 = (float)(yaw + d65);
        double d77 = pitch + d68;
        double d78 = -90.0;
        float clampResult4 = (float)clampImpl(d77, d78, 90.0);
        return new FunTime2RotationSampler.Turn(obj15, clampResult4);
    }

    public static double clampImpl(double value, double minimum, double maximum) {
        double obj = minimum;
        int i = value != minimum ? (!Double.isNaN(value) && !Double.isNaN(minimum) ? Double.compare(value, minimum) : 1) : 0;
        if (i >= 0) {
            obj = Math.min(value, maximum);
        }

        return obj;
    }

    public static double correctiveDirectionImpl(Object instance, double error, double bias) {
        int obj = error != 0.0 ? (!Double.isNaN(error) && !Double.isNaN(0.0) ? Double.compare(error, 0.0) : -1) : 0;
        if (obj == 0) {
            boolean obj2 = ((FunTime2RotationSampler)instance).random.nextBoolean();
            double d;
            if (obj2) {
                d = 1.0;
            } else {
                d = -1.0;
            }

            return d;
        } else {
            double obj3 = -Math.signum(error);
            double d2 = ((FunTime2RotationSampler)instance).random.nextDouble();
            double clampResult = clampImpl(0.5 + bias, 0.5, 0.97);
            int i = d2 != clampResult ? (!Double.isNaN(d2) && !Double.isNaN(clampResult) ? Double.compare(d2, clampResult) : 1) : 0;
            if (i >= 0) {
                obj3 = -obj3;
            }

            return obj3;
        }
    }

    public static double outsideRangeErrorImpl(double value, double minimum, double maximum) {
        int obj = value != minimum ? (!Double.isNaN(value) && !Double.isNaN(minimum) ? Double.compare(value, minimum) : 1) : 0;
        double d;
        if (obj < 0) {
            d = value - minimum;
        } else {
            int obj2 = value != maximum ? (!Double.isNaN(value) && !Double.isNaN(maximum) ? Double.compare(value, maximum) : -1) : 0;
            if (obj2 > 0) {
                d = value - maximum;
            } else {
                d = 0.0;
            }
        }

        return d;
    }

    public static double sampleQuantileImpl(Object instance, Object quantiles, double normalSample) {
        double clampResult = clampImpl(normalCdfImpl(normalSample), 0.0, 1.0);
        double d = Array.getLength(quantiles) - 1;
        double d2 = clampResult * d;
        int i = Array.getLength(quantiles) - 2;
        int i2 = (int)d2;
        int i3 = Math.min(i, i2);
        double d3 = ((double[])quantiles)[i3];
        int i4 = i3 + 1;
        double d4 = ((double[])quantiles)[i4];
        double d5 = ((double[])quantiles)[i3];
        double d6 = d4 - d5;
        double d7 = i3;
        double d8 = d2 - d7;
        double d9 = d6 * d8;
        double d10 = d3 + d9;
        double d11 = (((FunTime2RotationSampler)instance).random.nextDouble() - 0.5) * 0.5;
        double d12 = d10 + d11;
        return Math.max(0.0, d12);

    }

    public static double quantizeImpl(double delta, double mouseStep) {
        double obj = delta;
        int i = mouseStep != 0.0 ? (!Double.isNaN(mouseStep) && !Double.isNaN(0.0) ? Double.compare(mouseStep, 0.0) : 1) : 0;
        if (i > 0) {
            obj = Math.round(delta / mouseStep) * mouseStep;
        }

        return obj;
    }

    static {
        double[] yawQuantiles = new double[]{1.0, 1.0, 1.0, 1.5, 1.5, 2.0, 2.0, 2.5, 2.5, 2.5, 3.0, 3.5, 4.0, 4.92, 5.0, 6.5, 7.5, 8.0, 8.55, 10.5, 14.0};
        YAW_QUANTILES = yawQuantiles;
        double[] pitchQuantiles = new double[]{1.0, 1.0, 1.0, 1.5, 1.5, 1.5, 2.0, 2.0, 2.5, 2.6, 3.0, 3.0, 3.5, 3.5, 4.5, 5.5, 6.5, 7.5, 8.2, 9.0, 13.0};
        PITCH_QUANTILES = pitchQuantiles;
        double referenceHalfWidthDegrees2 = Math.toDegrees(Math.atan2(0.3, 1.62));
        referenceHalfWidthDegrees = referenceHalfWidthDegrees2;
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

        private static String recordToString(FunTime2RotationSampler.Turn turn) {
            return RecordSupport.toString(turn, FunTime2RotationSampler.Turn.class, "yaw;pitch", "1:yaw\n1:pitch");
        }

        private static int recordHashCode(FunTime2RotationSampler.Turn turn) {
            return RecordSupport.hashCode(turn, FunTime2RotationSampler.Turn.class, "yaw;pitch", "1:yaw\n1:pitch");
        }

        private static boolean recordEquals(FunTime2RotationSampler.Turn turn, Object other) {
            return RecordSupport.equals(turn, other, FunTime2RotationSampler.Turn.class, "yaw;pitch", "1:yaw\n1:pitch");
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return recordEquals((FunTime2RotationSampler.Turn)instance, other);
        }

        public static int hashCodeImpl(Object instance) {
            return recordHashCode((FunTime2RotationSampler.Turn)instance);
        }

        public static float pitchImpl(Object instance) {
            return ((FunTime2RotationSampler.Turn)instance).pitch;
        }

        public static Object toStringImpl(Object instance) {
            return recordToString((FunTime2RotationSampler.Turn)instance);
        }

        public static float yawImpl(Object instance) {
            return ((FunTime2RotationSampler.Turn)instance).yaw;
        }
    }

    public record View(float centerYaw, float halfWidth, float top, float feet, float aimYaw, float aimPitch, boolean occluded) {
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

        public float centerYaw() {
            return centerYawImpl(this);
        }

        public float halfWidth() {
            return halfWidthImpl(this);
        }

        public float top() {
            return topImpl(this);
        }

        public float feet() {
            return feetImpl(this);
        }

        public float aimYaw() {
            return aimYawImpl(this);
        }

        public float aimPitch() {
            return aimPitchImpl(this);
        }

        public boolean occluded() {
            return occludedImpl(this);
        }

        private static String recordToString(FunTime2RotationSampler.View view) {
            return RecordSupport.toString(
                view,
                FunTime2RotationSampler.View.class,
                "centerYaw;halfWidth;top;feet;aimYaw;aimPitch;occluded",
                "1:centerYaw\n1:halfWidth\n1:top\n1:feet\n1:aimYaw\n1:aimPitch\n1:occluded"
            );
        }

        private static int recordHashCode(FunTime2RotationSampler.View view) {
            return RecordSupport.hashCode(
                view,
                FunTime2RotationSampler.View.class,
                "centerYaw;halfWidth;top;feet;aimYaw;aimPitch;occluded",
                "1:centerYaw\n1:halfWidth\n1:top\n1:feet\n1:aimYaw\n1:aimPitch\n1:occluded"
            );
        }

        private static boolean recordEquals(FunTime2RotationSampler.View view, Object other) {
            return RecordSupport.equals(
                view,
                other,
                FunTime2RotationSampler.View.class,
                "centerYaw;halfWidth;top;feet;aimYaw;aimPitch;occluded",
                "1:centerYaw\n1:halfWidth\n1:top\n1:feet\n1:aimYaw\n1:aimPitch\n1:occluded"
            );
        }

        public static float aimPitchImpl(Object instance) {
            return ((FunTime2RotationSampler.View)instance).aimPitch;
        }

        public static float aimYawImpl(Object instance) {
            return ((FunTime2RotationSampler.View)instance).aimYaw;
        }

        public static float centerYawImpl(Object instance) {
            return ((FunTime2RotationSampler.View)instance).centerYaw;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return recordEquals((FunTime2RotationSampler.View)instance, other);
        }

        public static float feetImpl(Object instance) {
            return ((FunTime2RotationSampler.View)instance).feet;
        }

        public static float halfWidthImpl(Object instance) {
            return ((FunTime2RotationSampler.View)instance).halfWidth;
        }

        public static int hashCodeImpl(Object instance) {
            return recordHashCode((FunTime2RotationSampler.View)instance);
        }

        public static boolean occludedImpl(Object instance) {
            return ((FunTime2RotationSampler.View)instance).occluded;
        }

        public static Object toStringImpl(Object instance) {
            return recordToString((FunTime2RotationSampler.View)instance);
        }

        public static float topImpl(Object instance) {
            return ((FunTime2RotationSampler.View)instance).top;
        }
    }
}
