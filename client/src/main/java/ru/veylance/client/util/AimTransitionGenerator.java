package ru.veylance.client.util;

import java.util.Random;

public final class AimTransitionGenerator {
    private static final double coord86 = 12.0;
    private static final double coord87 = 0.09;
    private final Random random5;
    private boolean enabled182;
    private double coord88;
    private double coord89;
    private double coord90;
    private double coord91;
    private double coord92;
    private double coord93;
    private double coord94;
    private double coord95;
    private double coord96;
    private double coord97;
    private double coord98;

    public AimTransitionGenerator(Random rng) {
        this.random5 = rng;
    }

    public void reset() {
        resetImpl(this);
    }

    public boolean moving() {
        return movingImpl(this);
    }

    public void process161(
        double d, double d2, double d3, double d4, double d5, AimStyleProfile aimStyleProfile, double d6, double d7, double d8, float[] floats
    ) {
        execStep531(this, d, d2, d3, d4, d5, aimStyleProfile, d6, d7, d8, floats);
    }

    public static double compute150(double d) {
        return runStep383(d);
    }

    public static double compute149(double d) {
        return runStep110(d);
    }

    public static double compute148(double d) {
        return runStep185(d);
    }

    public static boolean movingImpl(Object instance) {
        return ((AimTransitionGenerator)instance).enabled182;
    }

    public static void resetImpl(Object instance) {
        ((AimTransitionGenerator)instance).enabled182 = false;
        ((AimTransitionGenerator)instance).coord98 = 0.0;
        ((AimTransitionGenerator)instance).coord97 = 0.0;
    }

    public static double runStep185(double d) {
        double obj = Math.min(1.0, d);
        double d2 = Math.max(0.0, obj);
        double d3 = d2 * d2 * d2;
        double d4 = 15.0 * d2;
        double d5 = 10.0 - d4;
        double d6 = 6.0 * d2 * d2;
        double d7 = d5 + d6;
        return d3 * d7;
    }

    public static double runStep110(double d) {
        double obj = d;
        double d2 = 0.0;
        double d3 = 0.5;
        double d4 = 0.0;

        for (int i = 1; i <= 400; i++) {
            double obj2 = i / 400.0;
            double d5 = runStep185(Math.pow(obj2, obj));
            double d6 = d5 - d4;
            d4 = d5;
            int i2 = d6 != d2 ? (!Double.isNaN(d6) && !Double.isNaN(d2) ? Double.compare(d6, d2) : -1) : 0;
            if (i2 > 0) {
                d2 = d6;
                d3 = obj2 - 0.00125;
            }
        }

        return d3;
    }

    public static void execStep531(
        Object obj, double d, double d2, double d3, double d4, double d5, Object obj2, double d6, double d7, double d8, Object obj3
    ) {
        double obj4 = Math.min(0.1, d5);
        double d9 = Math.max(1.0E-4, obj4);
        double d10 = Math.hypot(d, d2);
        if (((AimTransitionGenerator)obj).enabled182) {
            double obj5 = ((AimTransitionGenerator)obj).coord91;
            double d11 = ((AimTransitionGenerator)obj).coord92;
            double d12 = Math.hypot(obj5, d11) * 1.6 + d7;
            int i = d10 != d12 ? (!Double.isNaN(d10) && !Double.isNaN(d12) ? Double.compare(d10, d12) : -1) : 0;
            if (i > 0) {
                ((AimTransitionGenerator)obj).enabled182 = false;
            }
        }

        if (!((AimTransitionGenerator)obj).enabled182) {
            int obj6 = d10 != d7 ? (!Double.isNaN(d10) && !Double.isNaN(d7) ? Double.compare(d10, d7) : -1) : 0;
            if (obj6 > 0) {
                execStep15(obj, d, d2, d10, obj2, d6);
            }
        }

        boolean obj7 = ((AimTransitionGenerator)obj).enabled182;
        double d30;
        double d35;
        if (obj7) {
            double obj8 = ((AimTransitionGenerator)obj).coord88 + d9;
            ((AimTransitionGenerator)obj).coord88 = obj8;
            double d13 = ((AimTransitionGenerator)obj).coord88;
            double d14 = ((AimTransitionGenerator)obj).coord89;
            double d15 = d13 / d14;
            double d16 = Math.min(1.0, d15);
            double d17 = ((AimTransitionGenerator)obj).coord90;
            double d18 = runStep185(Math.pow(d16, d17));
            double d19 = 4.0 * d16;
            double d20 = 1.0 - d16;
            double d21 = d19 * d20;
            double d22 = ((AimTransitionGenerator)obj).coord95;
            double d23 = d18 - d22;
            double d24 = ((AimTransitionGenerator)obj).coord96;
            double d25 = d21 - d24;
            ((AimTransitionGenerator)obj).coord95 = d18;
            ((AimTransitionGenerator)obj).coord96 = d21;
            double d26 = ((AimTransitionGenerator)obj).coord91 * d23;
            double d27 = ((AimTransitionGenerator)obj).coord93 * d25;
            double d28 = d26 + d27;
            double d29 = d3 * d9;
            d30 = d28 + d29;
            double d31 = ((AimTransitionGenerator)obj).coord92 * d23;
            double d32 = ((AimTransitionGenerator)obj).coord94 * d25;
            double d33 = d31 + d32;
            double d34 = d4 * d9;
            d35 = d33 + d34;
            int i2 = d16 != 1.0 ? (!Double.isNaN(d16) && !Double.isNaN(1.0) ? Double.compare(d16, 1.0) : -1) : 0;
            if (i2 >= 0) {
                ((AimTransitionGenerator)obj).enabled182 = false;
            }
        } else {
            double obj9 = Math.exp(-d9 * d6 / 0.09);
            double d36 = 1.0 - obj9;
            double d37 = d * d36;
            double d38 = d3 * d9;
            d30 = d37 + d38;
            double d39 = d2 * d36;
            double d40 = d4 * d9;
            d35 = d39 + d40;
        }

        double tremorResult = AimStyleProfile.tremorImpl(obj2);
        double d41 = Math.exp(-12.0 * d9);
        double d42 = 1.0 - d41;
        double d43 = 2.0 - d42;
        double d44 = Math.sqrt(d42 * d43);
        double d45 = ((AimTransitionGenerator)obj).coord97;
        double d46 = 1.0 - d42;
        double d47 = d45 * d46;
        double d48 = ((AimTransitionGenerator)obj).random5.nextGaussian() * d44;
        double d49 = d47 + d48;
        ((AimTransitionGenerator)obj).coord97 = d49;
        double d50 = ((AimTransitionGenerator)obj).coord98;
        double d51 = 1.0 - d42;
        double d52 = d50 * d51;
        double d53 = ((AimTransitionGenerator)obj).random5.nextGaussian() * d44;
        double d54 = d52 + d53;
        ((AimTransitionGenerator)obj).coord98 = d54;
        double d55 = ((AimTransitionGenerator)obj).coord97 * tremorResult * d9;
        double d56 = d30 + d55;
        double d57 = ((AimTransitionGenerator)obj).coord98 * tremorResult * 0.6 * d9;
        double d58 = d35 + d57;
        double d59 = d8 * d9;
        double d60 = Math.hypot(d56, d58);
        int i3 = d60 != d59 ? (!Double.isNaN(d60) && !Double.isNaN(d59) ? Double.compare(d60, d59) : -1) : 0;
        if (i3 > 0) {
            int obj10 = d60 != 0.0 ? (!Double.isNaN(d60) && !Double.isNaN(0.0) ? Double.compare(d60, 0.0) : -1) : 0;
            if (obj10 > 0) {
                double obj11 = d59 / d60;
                d56 *= obj11;
                double d61 = d59 / d60;
                d58 *= d61;
            }
        }

        float obj12 = (float)d56;
        ((float[])obj3)[0] = obj12;
        float f = (float)d58;
        ((float[])obj3)[1] = f;
    }

    public static double runStep383(double d) {
        double obj = d;
        double d2 = 0.25;
        double d3 = 4.0;

        for (int i = 0; i < 40; i++) {
            double obj2 = (d2 + d3) / 2.0;
            double d4 = runStep110(obj2);
            int i2 = d4 != obj ? (!Double.isNaN(d4) && !Double.isNaN(obj) ? Double.compare(d4, obj) : -1) : 0;
            if (i2 > 0) {
                d3 = obj2;
            } else {
                d2 = obj2;
            }
        }

        return (d2 + d3) / 2.0;
    }

    public static void execStep15(Object obj, double d, double d2, double d3, Object obj2, double d4) {
        Random obj3 = ((AimTransitionGenerator)obj).random5;
        Object obj4 = AimStyleProfile.resolveObject58(obj2, d3, obj3);
        double durationResult = AimStyleProfile.durationImpl(obj2, d3);
        double durationScaleResult = AimStyleProfile.Style.durationScaleImpl(obj4);
        double d5 = durationResult * durationScaleResult / d4;
        double d6 = Math.min(1.2, d5);
        double d7 = Math.max(0.03, d6);
        ((AimTransitionGenerator)obj).coord89 = d7;
        double peakAtResult = AimStyleProfile.Style.peakAtImpl(obj4);
        double d8 = Math.min(0.8, peakAtResult);
        double d9 = runStep383(Math.max(0.2, d8));
        ((AimTransitionGenerator)obj).coord90 = d9;
        double d10 = -0.25;
        double curvatureResult = AimStyleProfile.Style.curvatureImpl(obj4);
        double d11 = Math.min(0.25, curvatureResult);
        double d12 = Math.max(d10, d11);
        double overshootResult = AimStyleProfile.Style.overshootImpl(obj4);
        double d13 = Math.min(0.3, overshootResult);
        double d14 = Math.max(0.0, d13);
        double d15 = 1.0 + d14;
        double d16 = d * d15;
        ((AimTransitionGenerator)obj).coord91 = d16;
        double d17 = d2 * d15;
        ((AimTransitionGenerator)obj).coord92 = d17;
        double d18 = -d2 * d12;
        ((AimTransitionGenerator)obj).coord93 = d18;
        double d19 = d * d12;
        ((AimTransitionGenerator)obj).coord94 = d19;
        ((AimTransitionGenerator)obj).coord96 = 0.0;
        ((AimTransitionGenerator)obj).coord95 = 0.0;
        ((AimTransitionGenerator)obj).coord88 = 0.0;
        ((AimTransitionGenerator)obj).enabled182 = true;
    }
}
