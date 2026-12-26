package ru.veylance.client.module.combat.killaura;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public final class MouseRotationQuantizer {
    private static double mouseDeltaX;
    private static double mouseDeltaY;
    private static double candidateScale;
    private static int consistentSamples;
    private static double calibratedScale;
    private static double sampledSensitivity;
    private static boolean sampledScoping;
    private static int inconsistentSamples;

    private MouseRotationQuantizer() {
    }

    public static void recordMouseDeltas(double deltaX, double deltaY) {
        mouseDeltaX = deltaX;
        mouseDeltaY = deltaY;
        }

    public static void clearMouseDeltas() {
        double obj = Double.longBitsToDouble(9221120237041090560L);
        mouseDeltaY = obj;
        mouseDeltaX = obj;
        }

    public static void recordRotationDeltas(double deltaYaw, double deltaPitch) {
        double obj = deltaYaw;
        if (!Double.isNaN(mouseDeltaX)) {
            double obj2 = Math.abs(mouseDeltaX);
            double d = Math.abs(mouseDeltaY);
            int i = obj2 != d ? (!Double.isNaN(obj2) && !Double.isNaN(d) ? Double.compare(obj2, d) : -1) : 0;
            double d2;
            if (i >= 0) {
                d2 = mouseDeltaX;
            } else {
                d2 = mouseDeltaY;
            }

            double obj3 = Math.abs(mouseDeltaX);
            double d3 = Math.abs(mouseDeltaY);
            int i2 = obj3 != d3 ? (!Double.isNaN(obj3) && !Double.isNaN(d3) ? Double.compare(obj3, d3) : -1) : 0;
            if (i2 < 0) {
                obj = deltaPitch;
            }

            double obj4 = Double.longBitsToDouble(9221120237041090560L);
            mouseDeltaY = obj4;
            mouseDeltaX = obj4;
            double d4 = Math.abs(d2);
            int i3 = d4 != 0.5 ? (!Double.isNaN(d4) && !Double.isNaN(0.5) ? Double.compare(d4, 0.5) : 1) : 0;
            if (i3 >= 0) {
                double obj5 = Math.abs(obj);
                int i4 = obj5 != 1.0E-9 ? (!Double.isNaN(obj5) && !Double.isNaN(1.0E-9) ? Double.compare(obj5, 1.0E-9) : 1) : 0;
                if (i4 >= 0) {
                    double candidateScale2 = Math.abs(obj / d2);
                    double calibratedScale2 = calibratedScale;
                    int i5 = calibratedScale2 != 0.0
                        ? (!Double.isNaN(calibratedScale2) && !Double.isNaN(0.0) ? Double.compare(calibratedScale2, 0.0) : -1)
                        : 0;
                    if (i5 > 0) {
                        double calibratedScale3 = calibratedScale;
                        if (evalCheck75(candidateScale2, calibratedScale3)) {
                            inconsistentSamples = 0;
                        } else {
                            int inconsistentSamples2 = inconsistentSamples + 1;
                            inconsistentSamples = inconsistentSamples2;
                        }
                    }

                    label69: {
                        double candidateScale3 = candidateScale;
                        int i6 = candidateScale3 != 0.0
                            ? (!Double.isNaN(candidateScale3) && !Double.isNaN(0.0) ? Double.compare(candidateScale3, 0.0) : -1)
                            : 0;
                        if (i6 > 0) {
                            double candidateScale4 = candidateScale;
                            if (evalCheck75(candidateScale2, candidateScale4)) {
                                int consistentSamples2 = consistentSamples + 1;
                                consistentSamples = consistentSamples2;
                                break label69;
                            }
                        }

                        candidateScale = candidateScale2;
                        consistentSamples = 1;
                    }

                    if (consistentSamples >= 3) {
                        Minecraft minecraft = Minecraft.getInstance();
                        double calibratedScale4 = candidateScale;
                        calibratedScale = calibratedScale4;
                        Object obj6 = minecraft.options.sensitivity().get();
                        double sampledSensitivity2 = (Double)obj6;
                        sampledSensitivity = sampledSensitivity2;
                        boolean sampledScoping2 = evalCheck265(minecraft);
                        sampledScoping = sampledScoping2;
                        inconsistentSamples = 0;
                    }

                    return;
                }
            }
        }
        }

    public static float gcd() {
        return gcdImpl();
    }

    public static double sensitivityScale() {
        Minecraft minecraft = Minecraft.getInstance();
        Object obj = minecraft.options.sensitivity().get();
        double d = (Double)obj;
        double d2 = d * 0.6F + 0.2F;
        boolean flag = evalCheck265(minecraft);
        double d3;
        if (flag) {
            d3 = d2 * d2 * d2;
        } else {
            d3 = d2 * d2 * d2 * 8.0;
        }

        boolean obj2;
        label45: {
            double calibratedScale2 = calibratedScale;
            int i = calibratedScale2 != 0.0 ? (!Double.isNaN(calibratedScale2) && !Double.isNaN(0.0) ? Double.compare(calibratedScale2, 0.0) : -1) : 0;
            if (i > 0 && inconsistentSamples < 2) {
                double sampledSensitivity2 = sampledSensitivity;
                int i2 = sampledSensitivity2 != d
                    ? (!Double.isNaN(sampledSensitivity2) && !Double.isNaN(d) ? Double.compare(sampledSensitivity2, d) : -1)
                    : 0;
                if (i2 == 0) {
                    boolean sampledScoping2 = sampledScoping;
                    boolean flag2 = evalCheck265(minecraft);
                    if (sampledScoping2 == flag2) {
                        obj2 = true;
                        break label45;
                    }
                }
            }

            obj2 = false;
        }

        if (obj2 && !evalCheck75(calibratedScale, d3)) {
            d3 = calibratedScale;
        }

        return d3;
        }

    public static float quantizeDelta(float delta) {
        return quantizeDeltaImpl(delta);
    }

    public static float[] compute187(float f, float f2, float f3, float f4, float[] var4_arg, float f5) {
        Object obj = var4_arg;
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        float f6 = Mth.wrapDegrees(f3 - f);
        float f7 = f4 - f2;
        float f8 = f6 * f6;
        float f9 = f7 * f7;
        float f10 = (float)Math.sqrt(f8 + f9);
        int i = f10 != 0.001F ? (!Float.isNaN(f10) && !Float.isNaN(0.001F) ? Float.compare(f10, 0.001F) : 1) : 0;
        if (i < 0) {
            ((float[])obj)[0] = 0.0F;
            return (float[])(new float[]{f, f2});
        }

        float obj2 = threadLocalRandom.nextFloat() * 0.18F;
        float f11 = 0.42F + obj2;
        float f12 = f10 * f11 + 1.5F;
        float f13 = Math.min(f5, f12);
        float f14 = ((float[])obj)[0] * 1.6F + 6.0F;
        float f15 = threadLocalRandom.nextFloat() * 4.0F;
        float f16 = f14 + f15;
        float f17 = Math.min(f13, f16);
        float f18 = Math.min(f10, f17);
        ((float[])obj)[0] = f18;
        float f19 = f18 / f10;
        float f20 = f6 * f19;
        float f21 = f7 * f19;
        float f22 = f10 - f18;
        int i2 = f22 != 2.0F ? (!Float.isNaN(f22) && !Float.isNaN(2.0F) ? Float.compare(f22, 2.0F) : -1) : 0;
        if (i2 > 0) {
            float obj3 = f18 * 0.06F;
            float f23 = (float)threadLocalRandom.nextGaussian() * obj3;
            f20 += f23;
            float f24 = (float)threadLocalRandom.nextGaussian() * obj3 * 0.6F;
            f21 += f24;
        }

        float quantizeDeltaResult = quantizeDeltaImpl(f20);
        float quantizeDeltaResult2 = quantizeDeltaImpl(f21);
        float[] floats = new float[2];
        float f25 = f + quantizeDeltaResult;
        floats[0] = f25;
        float f26 = f2 + quantizeDeltaResult2;
        float f27 = -90.0F;
        float f28 = Mth.clamp(f26, f27, 90.0F);
        floats[1] = f28;
        return (float[])(floats);
        }

    public static float gcdImpl() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.smoothCamera) {
            return 0.0F;
        }

        boolean obj2;
        label43: {
            double calibratedScale2 = calibratedScale;
            int i = calibratedScale2 != 0.0 ? (!Double.isNaN(calibratedScale2) && !Double.isNaN(0.0) ? Double.compare(calibratedScale2, 0.0) : -1) : 0;
            if (i > 0 && inconsistentSamples < 2) {
                double sampledSensitivity2 = sampledSensitivity;
                Object obj = minecraft.options.sensitivity().get();
                double d = (Double)obj;
                int i2 = sampledSensitivity2 != d
                    ? (!Double.isNaN(sampledSensitivity2) && !Double.isNaN(d) ? Double.compare(sampledSensitivity2, d) : -1)
                    : 0;
                if (i2 == 0) {
                    boolean sampledScoping2 = sampledScoping;
                    boolean flag = evalCheck265(minecraft);
                    if (sampledScoping2 == flag) {
                        obj2 = true;
                        break label43;
                    }
                }
            }

            obj2 = false;
        }

        double obj3;
        if (obj2) {
            obj3 = calibratedScale;
        } else {
            obj3 = calcScalar141(minecraft);
        }

        return (float)(obj3 * 0.15);
    }

    public static float quantizeDeltaImpl(float delta) {
        float obj = delta;
        float gcdResult = gcdImpl();
        int i = gcdResult != 0.0F ? (!Float.isNaN(gcdResult) && !Float.isNaN(0.0F) ? Float.compare(gcdResult, 0.0F) : 1) : 0;
        if (i > 0) {
            obj = Math.round(delta / gcdResult) * gcdResult;
        }

        return obj;
    }

    public static boolean evalCheck75(double d, double d2) {
        double obj = Math.abs(d - d2);
        double d3 = Math.max(d, d2) * 0.003;
        int i = obj != d3 ? (!Double.isNaN(obj) && !Double.isNaN(d3) ? Double.compare(obj, d3) : 1) : 0;
        return i <= 0;
    }

    public static boolean evalCheck265(Object obj) {
        return ((Minecraft)obj).player != null && ((Minecraft)obj).options.getCameraType().isFirstPerson() && ((Minecraft)obj).player.isScoping();
    }

    public static double calcScalar141(Object obj) {
        Object obj2 = ((Minecraft)obj).options.sensitivity().get();
        double d = (Double)obj2 * 0.6 + 0.2;
        double d2 = d * d * d;
        if (!evalCheck265(obj)) {
            d2 *= 8.0;
        }

        return d2;
    }

    static {
        double mouseDeltaX2 = Double.longBitsToDouble(9221120237041090560L);
        mouseDeltaX = mouseDeltaX2;
        double mouseDeltaY2 = Double.longBitsToDouble(9221120237041090560L);
        mouseDeltaY = mouseDeltaY2;
        double sampledSensitivity2 = Double.longBitsToDouble(9221120237041090560L);
        sampledSensitivity = sampledSensitivity2;
    }
}
