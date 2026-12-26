package ru.veylance.client.util;

public final class SpiderMovementMath {
    public static final double coord232 = 0.98F;
    public static final int count981 = Integer.MIN_VALUE;

    private SpiderMovementMath() {
    }

    public static double feetAfter(double d, double d2, double d3, int i) {
        double obj = d;
        double d4 = d2;
        double d5 = d3;
        int i2 = i;

        for (int i3 = 0; i3 < i2; i3++) {
            obj += d4;
            d4 = (d4 - d5) * 0.98F;
        }

        return obj;
        }

    public static double velocityAfter(double d, double d2, int i) {
        double obj = d;
        double d3 = d2;
        int i2 = i;

        for (int i3 = 0; i3 < i2; i3++) {
            obj = (obj - d3) * 0.98F;
        }

        return obj;
        }

    public static int landingTop(double d, double d2) {
        return landingTopImpl(d, d2);
    }

    public static int movesBeforeLanding(double d, double d2, double d3, int i) {
        double obj = d;
        double d4 = d2;
        double d5 = d3;
        int i2 = i;

        for (int i3 = 0; i3 < i2; i3++) {
            int landingTopResult = landingTopImpl(obj, d4);
            int minValue = Integer.MIN_VALUE;
            if (landingTopResult != minValue) {
                return i3;
            }

            obj += d4;
            d4 = (d4 - d5) * 0.98F;
        }

        return -1;
        }

    public static double landedVelocity(double d) {
        return -d * 0.98F;
        }

    public static int wallLayer(double d) {
        return (int)Math.floor(d + 0.5);
        }

    public static double distanceToPlane(double d, double d2) {
        int obj = d2 != 0.001 ? (!Double.isNaN(d2) && !Double.isNaN(0.001) ? Double.compare(d2, 0.001) : -1) : 0;
        if (obj > 0) {
            int obj2 = d != 0.0 ? (!Double.isNaN(d) && !Double.isNaN(0.0) ? Double.compare(d, 0.0) : -1) : 0;
            if (obj2 >= 0) {
                return d / d2;
            }
        }

        return Double.longBitsToDouble(9221120237041090560L);
        }

    public static float pitchForDrop(double d, double d2) {
        return (float)Math.toDegrees(Math.atan2(d, d2));
        }

    public static float approachPitch(float f, float f2, float f3, float f4) {
        float obj = f;
        float f5 = f4;
        float f6 = f2 - f;
        float f7 = -f3;
        float f8 = Math.min(f3, f6);
        float f9 = Math.max(f7, f8);
        int i = f4 != 0.0F ? (!Float.isNaN(f4) && !Float.isNaN(0.0F) ? Float.compare(f4, 0.0F) : -1) : 0;
        if (i <= 0) {
            float obj2 = -90.0F;
            float f10 = f + f9;
            float f11 = Math.min(90.0F, f10);
            return Math.max(obj2, f11);
        }

        int obj3 = Math.round(f9 / f4);
        float f12 = Math.abs(obj3 * f4);
        float f13 = f3 + 1.0E-4F;
        int i2 = f12 != f13 ? (!Float.isNaN(f12) && !Float.isNaN(f13) ? Float.compare(f12, f13) : -1) : 0;
        if (i2 > 0) {
            int obj4 = Integer.signum(obj3);
            obj3 -= obj4;
        }

        while (obj3 != 0) {
            float obj5 = obj3 * f5;
            float f14 = Math.abs(obj + obj5);
            int i3 = f14 != 90.0F ? (!Float.isNaN(f14) && !Float.isNaN(90.0F) ? Float.compare(f14, 90.0F) : -1) : 0;
            if (i3 <= 0) {
                break;
            }

            int obj6 = Integer.signum(obj3);
            obj3 -= obj6;
        }

        float obj7 = obj3 * f5;
        return obj + obj7;
        }

    public static int landingTopImpl(double d, double d2) {
        int obj = d2 != 0.0 ? (!Double.isNaN(d2) && !Double.isNaN(0.0) ? Double.compare(d2, 0.0) : 1) : 0;
        if (obj >= 0) {
            return Integer.MIN_VALUE;
        }

        double obj2 = Math.floor(d);
        double d3 = d + d2;
        int i = d3 != obj2 ? (!Double.isNaN(d3) && !Double.isNaN(obj2) ? Double.compare(d3, obj2) : 1) : 0;
        int i2;
        if (i < 0) {
            i2 = (int)obj2;
        } else {
            i2 = Integer.MIN_VALUE;
        }

        return i2;
    }

}
