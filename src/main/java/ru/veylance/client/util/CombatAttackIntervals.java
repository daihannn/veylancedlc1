package ru.veylance.client.util;

import java.util.SplittableRandom;
import net.minecraft.util.Mth;

public final class CombatAttackIntervals {
    private static final int BATCH_SIZE = 100;
    private static final double MIN_INTERVAL_MILLIS = 460.0;
    private static final double MAX_INTERVAL_MILLIS = 650.0;
    private static Object random;
    private static long seedNanos;
    private static double baseDelayMillis;
    private static double concentration;
    private static double fastSampleChance;
    private static double driftAmplitude;
    private static double driftDecay;
    private static double previousSampleGain;
    private static double drift;
    private static double previousSampleMillis;
    private static final long[] intervals;
    private static int index;

    private CombatAttackIntervals() {
    }

    public static void reset() {
        resetImpl();
    }

    public static long currentMillis() {
        ensureInitializedImpl();
        long[] intervals = CombatAttackIntervals.intervals;
        int index = CombatAttackIntervals.index;
        return intervals[index];
        }

    public static void advance() {
        advanceImpl();
    }

    public static String preview() {
        ensureInitializedImpl();
        StringBuilder stringBuilder = new StringBuilder();
        int index = CombatAttackIntervals.index;
        int i = CombatAttackIntervals.index + 5;

        for (int i2 = Math.min(i, 100); index < i2; index++) {
            long obj = intervals[index];
            stringBuilder.append(obj).append(' ');
        }

        return (String)(stringBuilder.toString().trim());
        }

    public static long seedNanos() {
        return seedNanos;
        }

    public static void advanceImpl() {
        ensureInitializedImpl();
        int index = CombatAttackIntervals.index + 1;
        CombatAttackIntervals.index = index;
        if (index >= 100) {
            refillImpl();
        }
    }

    public static void resetImpl() {
        random = null;
    }

    public static void ensureInitializedImpl() {
        if (random == null) {
            long seedNanos = System.nanoTime();
            CombatAttackIntervals.seedNanos = seedNanos;
            long seedNanos2 = CombatAttackIntervals.seedNanos;
            SplittableRandom splittableRandom = new SplittableRandom(seedNanos2);
            random = splittableRandom;
            double d = ((SplittableRandom)random).nextDouble() * 50.0;
            double baseDelayMillis = 505.0 + d;
            CombatAttackIntervals.baseDelayMillis = baseDelayMillis;
            double d2 = ((SplittableRandom)random).nextDouble() * 6.0;
            double concentration = 3.0 + d2;
            CombatAttackIntervals.concentration = concentration;
            double d3 = ((SplittableRandom)random).nextDouble() * 0.07;
            double fastSampleChance = 0.03 + d3;
            CombatAttackIntervals.fastSampleChance = fastSampleChance;
            double d4 = ((SplittableRandom)random).nextDouble() * 12.0;
            double driftAmplitude = 8.0 + d4;
            CombatAttackIntervals.driftAmplitude = driftAmplitude;
            double d5 = ((SplittableRandom)random).nextDouble() * 0.06;
            double driftDecay = 0.06 + d5;
            CombatAttackIntervals.driftDecay = driftDecay;
            double d6 = ((SplittableRandom)random).nextDouble() * 0.2;
            double previousSampleGain = 0.15 + d6;
            CombatAttackIntervals.previousSampleGain = previousSampleGain;
            drift = 0.0;
            double previousSampleMillis = -1.0;
            CombatAttackIntervals.previousSampleMillis = previousSampleMillis;
            refillImpl();
        }
    }

    public static void refillImpl() {
        for (int i = 0; i < 100; i++) {
            double drift = CombatAttackIntervals.drift;
            double driftDecay = CombatAttackIntervals.driftDecay;
            double drift2 = CombatAttackIntervals.drift;
            double d = driftDecay * drift2;
            double d2 = drift - d;
            double d3 = ((SplittableRandom)random).nextGaussian();
            double driftAmplitude = CombatAttackIntervals.driftAmplitude;
            double d4 = d3 * driftAmplitude * 0.5;
            double d5 = d2 + d4;
            double d6 = -CombatAttackIntervals.driftAmplitude;
            double driftAmplitude2 = CombatAttackIntervals.driftAmplitude;
            double drift3 = Mth.clamp(d5, d6, driftAmplitude2);
            CombatAttackIntervals.drift = drift3;
            double baseDelayMillis = CombatAttackIntervals.baseDelayMillis;
            double drift4 = CombatAttackIntervals.drift;
            double d7 = baseDelayMillis + drift4;
            double d8 = ((SplittableRandom)random).nextDouble();
            double fastSampleChance = CombatAttackIntervals.fastSampleChance;
            int i2 = d8 != fastSampleChance ? (!Double.isNaN(d8) && !Double.isNaN(fastSampleChance) ? Double.compare(d8, fastSampleChance) : 1) : 0;
            double previousSampleMillis;
            if (i2 < 0) {
                double obj = ((SplittableRandom)random).nextDouble() * 16.0;
                previousSampleMillis = 482.0 + obj;
            } else {
                double obj2 = Mth.clamp((d7 - 460.0) / 190.0, 0.08, 0.92);
                double concentration = CombatAttackIntervals.concentration;
                double d9 = obj2 * concentration;
                double d10 = 1.0 + d9;
                double d11 = 1.0 - obj2;
                double concentration2 = CombatAttackIntervals.concentration;
                double d12 = d11 * concentration2;
                double d13 = 1.0 + d12;
                double sampleBetaResult = sampleBetaImpl(d10, d13);
                double d14 = 190.0 * sampleBetaResult;
                previousSampleMillis = 460.0 + d14;
                double previousSampleMillis2 = CombatAttackIntervals.previousSampleMillis;
                int i3 = previousSampleMillis2 != 0.0
                    ? (!Double.isNaN(previousSampleMillis2) && !Double.isNaN(0.0) ? Double.compare(previousSampleMillis2, 0.0) : -1)
                    : 0;
                if (i3 >= 0) {
                    double previousSampleGain = CombatAttackIntervals.previousSampleGain;
                    double d15 = CombatAttackIntervals.previousSampleMillis - d7;
                    double d16 = previousSampleGain * d15;
                    previousSampleMillis = Mth.clamp(previousSampleMillis + d16, 460.0, 650.0);
                }
            }

            CombatAttackIntervals.previousSampleMillis = previousSampleMillis;
            long[] intervals = CombatAttackIntervals.intervals;
            long l = Math.round(previousSampleMillis);
            intervals[i] = l;
        }

        index = 0;
    }

    public static double sampleBetaImpl(double alpha, double beta) {
        double sampleGammaResult = sampleGammaImpl(alpha);
        double sampleGammaResult2 = sampleGammaImpl(beta);
        double d = sampleGammaResult + sampleGammaResult2;
        return sampleGammaResult / d;
    }

    public static double sampleGammaImpl(double shape) {
        int obj = shape != 1.0 ? (!Double.isNaN(shape) && !Double.isNaN(1.0) ? Double.compare(shape, 1.0) : 1) : 0;
        if (obj < 0) {
            double sampleGammaResult = sampleGammaImpl(shape + 1.0);
            double d = ((SplittableRandom)random).nextDouble();
            double d2 = 1.0 / shape;
            double d3 = Math.pow(d, d2);
            return sampleGammaResult * d3;
        }

        double obj2 = shape - 0.3333333333333333;
        double d4 = Math.sqrt(9.0 * obj2);
        double d5 = 1.0 / d4;

        while (true) {
            double obj3 = ((SplittableRandom)random).nextGaussian();
            double d6 = d5 * obj3;
            double d7 = 1.0 + d6;
            int i = d7 != 0.0 ? (!Double.isNaN(d7) && !Double.isNaN(0.0) ? Double.compare(d7, 0.0) : 1) : 0;
            if (i > 0) {
                double obj4 = d7 * d7 * d7;
                double d8 = ((SplittableRandom)random).nextDouble();
                double d9 = 0.0331 * obj3 * obj3 * obj3 * obj3;
                double d10 = 1.0 - d9;
                int i2 = d8 != d10 ? (!Double.isNaN(d8) && !Double.isNaN(d10) ? Double.compare(d8, d10) : 1) : 0;
                if (i2 < 0) {
                    return obj2 * obj4;
                }

                double obj5 = Math.log(d8);
                double d11 = 0.5 * obj3 * obj3;
                double d12 = 1.0 - obj4;
                double d13 = Math.log(obj4);
                double d14 = d12 + d13;
                double d15 = obj2 * d14;
                double d16 = d11 + d15;
                int i3 = obj5 != d16 ? (!Double.isNaN(obj5) && !Double.isNaN(d16) ? Double.compare(obj5, d16) : 1) : 0;
                if (i3 < 0) {
                    return obj2 * obj4;
                }
            }
        }
    }

    static {
        double previousSampleMillis = -1.0;
        CombatAttackIntervals.previousSampleMillis = previousSampleMillis;
        long[] intervals2 = new long[100];
        intervals = intervals2;
    }
}
