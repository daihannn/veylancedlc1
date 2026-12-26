package ru.veylance.client.util;

import java.util.Random;

public final class AimAssistCurveGenerator {
    private static final float ratio1042 = 0.15F;
    private static final float ratio1043 = 9.0F;
    private final Random random4;
    private float ratio1044;
    private float ratio1045;
    private float ratio1046;
    private float ratio1047;
    private float ratio1048;
    private float ratio1049;
    private float ratio1050;
    private float ratio1051;
    private float ratio1052;
    private float ratio1053;
    private float ratio1054;
    private float ratio1055;

    public AimAssistCurveGenerator(Random rng) {
        this.random4 = rng;
        execStep913(this);
    }

    public void process159() {
        execStep913(this);
    }

    public float compute146() {
        return runStep199(this);
    }

    public float compute147() {
        return runStep356(this);
    }

    public void normal(float f, float f2, float f3, float f4, boolean flag, float[] floats) {
        normalImpl(this, f, f2, f3, f4, flag, floats);
    }

    public void process158(
        float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, boolean flag, float[] floats
    ) {
        execStep315(this, f, f2, f3, f4, f5, f6, f7, f8, f9, f10, flag, floats);
    }

    public static void normalImpl(Object instance, float f, float f2, float f3, float f4, boolean flag, Object obj) {
        float obj2 = f2;
        boolean flag2 = flag;
        float f5 = runStep123(f3, 1.0E-4F, 0.1F);
        if (!flag2) {
            obj2 = 0.0F;
        }

        double obj3 = f;
        double d = obj2;
        float f6 = (float)Math.hypot(obj3, d);
        int i = f6 != 1.0E-4F ? (!Float.isNaN(f6) && !Float.isNaN(1.0E-4F) ? Float.compare(f6, 1.0E-4F) : 1) : 0;
        float f7;
        if (i < 0) {
            f7 = 0.0F;
        } else {
            float obj4 = f4 * f5;
            f7 = Math.min(f6, obj4);
        }

        int obj5 = f6 != 1.0E-4F ? (!Float.isNaN(f6) && !Float.isNaN(1.0E-4F) ? Float.compare(f6, 1.0E-4F) : 1) : 0;
        float f8;
        if (obj5 < 0) {
            f8 = 0.0F;
        } else {
            f8 = f / f6 * f7;
        }

        ((float[])obj)[0] = f8;
        int i2 = f6 != 1.0E-4F ? (!Float.isNaN(f6) && !Float.isNaN(1.0E-4F) ? Float.compare(f6, 1.0E-4F) : 1) : 0;
        float f9;
        if (i2 < 0) {
            f9 = 0.0F;
        } else {
            f9 = obj2 / f6 * f7;
        }

        ((float[])obj)[1] = f9;
    }

    public static float runStep199(Object obj) {
        float obj2 = ((AimAssistCurveGenerator)obj).ratio1047;
        float f = ((AimAssistCurveGenerator)obj).ratio1054;
        return runStep123(obj2 + f, 0.2F, 0.8F);
    }

    public static float runStep356(Object obj) {
        float obj2 = ((AimAssistCurveGenerator)obj).ratio1048;
        float f = ((AimAssistCurveGenerator)obj).ratio1055;
        return runStep123(obj2 + f, 0.35F, 0.85F);
    }

    public static void execStep315(
        Object obj,
        float f,
        float f2,
        float f3,
        float f4,
        float f5,
        float f6,
        float f7,
        float f8,
        float f9,
        float f10,
        boolean flag,
        Object obj2
    ) {
        boolean obj3 = flag;
        float f11 = runStep123(f9, 1.0E-4F, 0.1F);
        float f12 = ((AimAssistCurveGenerator)obj).ratio1054;
        float f13 = (((AimAssistCurveGenerator)obj).random4.nextFloat() - 0.5F) * 0.6F;
        float f14 = ((AimAssistCurveGenerator)obj).ratio1054 * 0.5F;
        float f15 = (f13 - f14) * f11;
        float f16 = f12 + f15;
        ((AimAssistCurveGenerator)obj).ratio1054 = f16;
        float f17 = ((AimAssistCurveGenerator)obj).ratio1055;
        float f18 = (((AimAssistCurveGenerator)obj).random4.nextFloat() - 0.5F) * 0.5F;
        float f19 = ((AimAssistCurveGenerator)obj).ratio1055 * 0.5F;
        float f20 = (f18 - f19) * f11;
        float f21 = f17 + f20;
        ((AimAssistCurveGenerator)obj).ratio1055 = f21;
        float f22 = (float)Math.exp(-9.0F * f11);
        float f23 = 1.0F - f22;
        float f24 = ((AimAssistCurveGenerator)obj).ratio1052;
        float f25 = (float)((AimAssistCurveGenerator)obj).random4.nextGaussian();
        float f26 = ((AimAssistCurveGenerator)obj).ratio1052;
        float f27 = (f25 - f26) * f23;
        float f28 = f24 + f27;
        ((AimAssistCurveGenerator)obj).ratio1052 = f28;
        float f29 = ((AimAssistCurveGenerator)obj).ratio1053;
        float f30 = (float)((AimAssistCurveGenerator)obj).random4.nextGaussian();
        float f31 = ((AimAssistCurveGenerator)obj).ratio1053;
        float f32 = (f30 - f31) * f23;
        float f33 = f29 + f32;
        ((AimAssistCurveGenerator)obj).ratio1053 = f33;
        float f34 = (float)Math.exp(-f11 / 0.12F);
        float f35 = 1.0F - f34;
        float f36 = ((AimAssistCurveGenerator)obj).ratio1050;
        float f37 = ((AimAssistCurveGenerator)obj).ratio1050;
        float f38 = (f5 - f37) * f35;
        float f39 = f36 + f38;
        ((AimAssistCurveGenerator)obj).ratio1050 = f39;
        float f40 = ((AimAssistCurveGenerator)obj).ratio1051;
        float f41 = ((AimAssistCurveGenerator)obj).ratio1051;
        float f42 = (f6 - f41) * f35;
        float f43 = f40 + f42;
        ((AimAssistCurveGenerator)obj).ratio1051 = f43;
        float f44 = ((AimAssistCurveGenerator)obj).ratio1050;
        float f45 = ((AimAssistCurveGenerator)obj).ratio1045;
        float f46 = f44 * f45 * f11;
        float f48;
        if (obj3) {
            float obj4 = ((AimAssistCurveGenerator)obj).ratio1051;
            float f47 = ((AimAssistCurveGenerator)obj).ratio1045;
            f48 = obj4 * f47 * 0.6F * f11;
        } else {
            f48 = 0.0F;
        }

        float obj5 = 0.0F;
        float f49 = 0.0F;
        float f50 = ((AimAssistCurveGenerator)obj).ratio1046;
        float f51 = 1.0F + f50;
        float f52 = f * f51;
        float f54;
        if (obj3) {
            float obj6 = ((AimAssistCurveGenerator)obj).ratio1046 * 0.5F;
            float f53 = 1.0F + obj6;
            f54 = f2 * f53;
        } else {
            f54 = 0.0F;
        }

        double obj7 = f52;
        double d = f54;
        float f55 = (float)Math.hypot(obj7, d);
        float f56 = ((AimAssistCurveGenerator)obj).ratio1044;
        float f57 = f10 * f56;
        float f58 = f57 * 7.0F;
        float f59 = f57 * 5.5F;
        float f60 = (float)Math.sqrt(2.0F * f59 * f55);
        float f61 = Math.min(f57, f60);
        float f62 = ((AimAssistCurveGenerator)obj).ratio1049;
        int i = f62 != f61 ? (!Float.isNaN(f62) && !Float.isNaN(f61) ? Float.compare(f62, f61) : 1) : 0;
        if (i < 0) {
            float obj8 = ((AimAssistCurveGenerator)obj).ratio1049;
            float f63 = f58 * f11;
            float f64 = obj8 + f63;
            f61 = Math.min(f61, f64);
        }

        ((AimAssistCurveGenerator)obj).ratio1049 = f61;
        float f65 = ((AimAssistCurveGenerator)obj).ratio1049 * f11;
        float f66 = Math.min(f55, f65);
        int i2 = f55 != 1.0E-4F ? (!Float.isNaN(f55) && !Float.isNaN(1.0E-4F) ? Float.compare(f55, 1.0E-4F) : -1) : 0;
        if (i2 > 0) {
            obj5 = f52 / f55 * f66;
            f49 = f54 / f55 * f66;
        }

        float obj9 = ((AimAssistCurveGenerator)obj).ratio1046;
        int i3 = obj9 != 0.0F ? (!Float.isNaN(obj9) && !Float.isNaN(0.0F) ? Float.compare(obj9, 0.0F) : -1) : 0;
        if (i3 > 0) {
            int obj10 = f55 != 0.15F ? (!Float.isNaN(f55) && !Float.isNaN(0.15F) ? Float.compare(f55, 0.15F) : 1) : 0;
            if (obj10 < 0) {
                ((AimAssistCurveGenerator)obj).ratio1046 = 0.0F;
            }
        }

        double obj11 = f7;
        double d2 = f8;
        float f67 = (float)Math.hypot(obj11, d2);
        double d3 = f;
        double d4 = f2;
        float f68 = (float)Math.hypot(d3, d4);
        float f69 = 1.0F;
        int i4 = f67 != 1.0E-4F ? (!Float.isNaN(f67) && !Float.isNaN(1.0E-4F) ? Float.compare(f67, 1.0E-4F) : -1) : 0;
        if (i4 > 0) {
            int obj12 = f68 != 1.0E-4F ? (!Float.isNaN(f68) && !Float.isNaN(1.0E-4F) ? Float.compare(f68, 1.0E-4F) : -1) : 0;
            if (obj12 > 0) {
                float obj13 = f7 * f;
                float f70 = f8 * f2;
                float f71 = obj13 + f70;
                float f72 = f67 * f68;
                float f73 = f71 / f72;
                int i5 = f73 != 0.0F ? (!Float.isNaN(f73) && !Float.isNaN(0.0F) ? Float.compare(f73, 0.0F) : 1) : 0;
                if (i5 < 0) {
                    float obj14 = Math.max(f10 * f11 * 0.5F, 0.001F);
                    float f74 = f67 / obj14;
                    float f75 = Math.min(1.0F, f74);
                    float f76 = f73 * f75;
                    f69 = runStep123(1.0F + f76, 0.0F, 1.0F);
                }
            }
        }

        float obj15 = ((AimAssistCurveGenerator)obj).ratio1049;
        float f77 = Math.max(f10, 1.0F);
        float f78 = obj15 / f77;
        float f79 = Math.min(1.0F, f78);
        float f80 = 0.4F + f79;
        float f81 = 0.15F * f80;
        float f82 = (obj5 + f46) * f69;
        float f83 = ((AimAssistCurveGenerator)obj).ratio1052 * f81 * f23;
        float f84 = f82 + f83;
        ((float[])obj2)[0] = f84;
        float f85 = Math.abs(f);
        float f86 = f3 * 0.2F;
        float f87 = Math.max(0.5F, f86);
        int i6 = f85 != f87 ? (!Float.isNaN(f85) && !Float.isNaN(f87) ? Float.compare(f85, f87) : -1) : 0;
        boolean flag2 = i6 > 0;
        float f88 = (f49 + f48) * f69;
        float f89;
        if (obj3 && flag2) {
            f89 = ((AimAssistCurveGenerator)obj).ratio1053 * f81 * 0.35F * f23;
        } else {
            f89 = 0.0F;
        }

        float obj16 = f88 + f89;
        ((float[])obj2)[1] = obj16;
    }

    public static void execStep913(Object obj) {
        float obj2 = ((AimAssistCurveGenerator)obj).random4.nextFloat() * 0.35F;
        float f = 0.8F + obj2;
        ((AimAssistCurveGenerator)obj).ratio1044 = f;
        float f2 = ((AimAssistCurveGenerator)obj).random4.nextFloat() * 0.22F;
        float f3 = 0.72F + f2;
        ((AimAssistCurveGenerator)obj).ratio1045 = f3;
        float f4 = ((AimAssistCurveGenerator)obj).random4.nextFloat();
        int i = f4 != 0.3F ? (!Float.isNaN(f4) && !Float.isNaN(0.3F) ? Float.compare(f4, 0.3F) : 1) : 0;
        float f5;
        if (i < 0) {
            float obj3 = ((AimAssistCurveGenerator)obj).random4.nextFloat() * 0.12F;
            f5 = 0.05F + obj3;
        } else {
            f5 = 0.0F;
        }

        ((AimAssistCurveGenerator)obj).ratio1046 = f5;
        float f6 = ((AimAssistCurveGenerator)obj).random4.nextFloat() * 0.3F;
        float f7 = 0.35F + f6;
        ((AimAssistCurveGenerator)obj).ratio1047 = f7;
        float f8 = ((AimAssistCurveGenerator)obj).random4.nextFloat() * 0.25F;
        float f9 = 0.55F + f8;
        ((AimAssistCurveGenerator)obj).ratio1048 = f9;
        ((AimAssistCurveGenerator)obj).ratio1055 = 0.0F;
        ((AimAssistCurveGenerator)obj).ratio1054 = 0.0F;
        ((AimAssistCurveGenerator)obj).ratio1051 = 0.0F;
        ((AimAssistCurveGenerator)obj).ratio1050 = 0.0F;
        ((AimAssistCurveGenerator)obj).ratio1049 = 0.0F;
    }

    public static float runStep123(float f, float f2, float f3) {
        float obj = Math.min(f3, f);
        return Math.max(f2, obj);
    }
}
