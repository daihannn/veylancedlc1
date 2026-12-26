package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.neuro.ShardRotationSampler;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Random;

public final class FunTimeRotationDriver {
    public static final int count554 = 20;
    public static final float ratio1120 = 0.05F;
    private static final float ratio1121 = 45.0F;
    private static final float ratio1122 = 0.9F;
    private static final float ratio1123 = 0.55F;
    private static final float ratio1124 = 2.5F;
    private static final float ratio1125 = 0.3F;
    private static final float ratio1126 = 3.5F;
    private static final int count555 = 3;
    private static final float ratio1127 = 2.0F;
    private static final float ratio1128 = 1.5F;
    private static final int count556 = 8;
    private final Random random;
    private final FunTimeRotationDriver.Hand hand;
    private final float[] ratioArray67 = new float[8];
    private final float[] ratioArray68 = new float[8];
    private final float[] rotation = new float[2];
    private int count557;
    private float ratio1129;
    private float ratio1130;
    private float ratio1131;
    private float ratio1132;
    private float ratio1133 = 1.0F;
    private float ratio1134;
    private float ratio1135;
    private float ratio1136;
    private float ratio1137;
    private float ratio1138;
    private float ratio1139;
    private float ratio1140;
    private float ratio1141;
    private final float[] ratioArray69 = new float[3];
    private final float[] ratioArray70 = new float[3];
    private final float[] ratioArray71 = new float[3];
    private final float[] ratioArray72 = new float[3];
    private final float[] ratioArray73 = new float[3];
    private final float[] ratioArray74 = new float[3];
    private final boolean[] enabledArray5 = new boolean[3];
    private float ratio1142;
    private float ratio1143;
    private float ratio1144;
    private float ratio1145;
    private float ratio1146;
    private float ratio1147;
    private float ratio1148;
    private int count558;
    private int count559;
    private int count560;
    private boolean enabled196;
    private FunTimeRotationDriver.Miss miss = FunTimeRotationDriver.Miss.NONE;
    private float ratio1149;
    private float ratio1150;
    private boolean missAllowed = true;
    private boolean enabled197;

    public FunTimeRotationDriver(Random rng) {
        this.random = rng;
        this.hand = new FunTimeRotationDriver.Hand(rng);
    }

    public void reset(float yaw, float pitch) {
        resetImpl(this, yaw, pitch);
    }

    public void retarget() {
        retargetImpl(this);
    }

    public void onAttack() {
        onAttackImpl(this);
    }

    public void onMiss() {
        onMissImpl(this);
    }

    public void allowMiss(boolean allowed) {
        allowMissImpl(this, allowed);
    }

    public boolean missCycle() {
        return missCycleImpl(this);
    }

    public float[] step(float f, float f2, double[] doubles, float f3, int i, double d) {
        return (float[])stepImpl(this, f, f2, doubles, f3, i, d);
    }

    public static float minimumJerk(float progress) {
        return minimumJerkImpl(progress);
    }

    private static float range(Random random, float minimum, float maximum) {
        return rangeImpl(random, minimum, maximum);
    }

    public static float readValue604(Random rng, float f, float f2) {
        return range(rng, f, f2);
    }

    public static void allowMissImpl(Object instance, boolean allowed) {
        boolean obj = allowed;
        ((FunTimeRotationDriver)instance).missAllowed = allowed;
        if (!obj) {
            FunTimeRotationDriver.Miss none = FunTimeRotationDriver.Miss.NONE;
            ((FunTimeRotationDriver)instance).miss = none;
            ((FunTimeRotationDriver)instance).enabled197 = false;
        }
    }

    public static float minimumJerkImpl(float progress) {
        float obj = progress * progress * progress;
        float f = -15.0F;
        float f2 = 6.0F * progress;
        float f3 = f + f2;
        float f4 = progress * f3;
        float f5 = 10.0F + f4;
        return obj * f5;
    }

    public static boolean missCycleImpl(Object instance) {
        FunTimeRotationDriver.Miss miss = ((FunTimeRotationDriver)instance).miss;
        FunTimeRotationDriver.Miss none = FunTimeRotationDriver.Miss.NONE;
        return miss != none;
    }

    public static void onAttackImpl(Object instance) {
        FunTimeRotationDriver.Miss miss = ((FunTimeRotationDriver)instance).miss;
        FunTimeRotationDriver.Miss none = FunTimeRotationDriver.Miss.NONE;
        boolean flag = miss != none;
        ((FunTimeRotationDriver)instance).enabled197 = flag;
        execStep47(instance);
    }

    public static void onMissImpl(Object instance) {
        ((FunTimeRotationDriver)instance).enabled197 = false;
        execStep47(instance);
    }

    public static float rangeImpl(Object obj, float minimum, float maximum) {
        float obj2 = ((Random)obj).nextFloat();
        float f = maximum - minimum;
        float f2 = obj2 * f;
        return minimum + f2;
    }

    public static void resetImpl(Object instance, float yaw, float pitch) {
        int obj2;
        label31: {
            ((FunTimeRotationDriver)instance).count557 = 0;
            ((FunTimeRotationDriver)instance).ratio1132 = 0.0F;
            ((FunTimeRotationDriver)instance).ratio1131 = 0.0F;
            float f = (float)Math.exp(((FunTimeRotationDriver)instance).random.nextGaussian() * 0.1);
            ((FunTimeRotationDriver)instance).ratio1133 = f;
            ((FunTimeRotationDriver)instance).ratio1136 = yaw;
            ((FunTimeRotationDriver)instance).ratio1134 = yaw;
            ((FunTimeRotationDriver)instance).ratio1137 = pitch;
            ((FunTimeRotationDriver)instance).ratio1135 = pitch;
            ((FunTimeRotationDriver)instance).ratio1139 = 0.0F;
            ((FunTimeRotationDriver)instance).ratio1138 = 0.0F;
            float f2 = (float)((FunTimeRotationDriver)instance).random.nextGaussian();
            float f3 = ((FunTimeRotationDriver)instance).hand.ratio1103;
            float f4 = f2 * f3;
            ((FunTimeRotationDriver)instance).ratio1140 = f4;
            float f5 = (float)((FunTimeRotationDriver)instance).random.nextGaussian();
            float f6 = ((FunTimeRotationDriver)instance).hand.ratio1104;
            float f7 = f5 * f6;
            ((FunTimeRotationDriver)instance).ratio1141 = f7;
            execStep730(instance);
            ((FunTimeRotationDriver)instance).ratio1144 = yaw;
            ((FunTimeRotationDriver)instance).ratio1145 = pitch;
            float f8 = calcScalar39(yaw, pitch);
            ((FunTimeRotationDriver)instance).ratio1146 = f8;
            ((FunTimeRotationDriver)instance).ratio1148 = 0.0F;
            ((FunTimeRotationDriver)instance).ratio1147 = 0.0F;
            ((FunTimeRotationDriver)instance).count558 = 0;
            int i = yaw != 0.0F ? (!Float.isNaN(yaw) && !Float.isNaN(0.0F) ? Float.compare(yaw, 0.0F) : -1) : 0;
            if (i == 0) {
                int obj = pitch != 0.0F ? (!Float.isNaN(pitch) && !Float.isNaN(0.0F) ? Float.compare(pitch, 0.0F) : -1) : 0;
                if (obj == 0) {
                    obj2 = calcNum35(instance);
                    break label31;
                }
            }

            obj2 = 0;
        }

        ((FunTimeRotationDriver)instance).count559 = obj2;
        ((FunTimeRotationDriver)instance).enabled196 = false;
        ((FunTimeRotationDriver)instance).enabled197 = false;
        execStep47(instance);
    }

    public static void retargetImpl(Object instance) {
        ((FunTimeRotationDriver)instance).count557 = 0;
        ((FunTimeRotationDriver)instance).ratio1132 = 0.0F;
        ((FunTimeRotationDriver)instance).ratio1131 = 0.0F;
        execStep730(instance);
        ((FunTimeRotationDriver)instance).enabled196 = false;
        int i = ((FunTimeRotationDriver)instance).count559;
        int i2 = (calcNum35(instance) + 1) / 2;
        int i3 = Math.max(i, i2);
        ((FunTimeRotationDriver)instance).count559 = i3;
    }

    public static Object stepImpl(Object instance, float f, float f2, Object obj, float f3, int i, double d) {
        Object obj2 = instance;
        double d2 = ((double[])obj)[0];
        double d3 = ((double[])obj)[3];
        double d4 = (d2 + d3) * 0.5;
        double d5 = ((double[])obj)[2];
        double d6 = ((double[])obj)[5];
        double d7 = (d5 + d6) * 0.5;
        double d8 = Math.max(Math.hypot(d4, d7), 0.05);
        float f4 = (float)Math.toDegrees(Math.atan2(d7, d4)) - 90.0F;
        float f5 = ShardRotationSampler.pitchTo(((double[])obj)[4], d8);
        float f6 = ShardRotationSampler.pitchTo(((double[])obj)[1], d8);
        float f7 = (f5 + f6) * 0.5F;
        double d9 = ((double[])obj)[3];
        double d10 = ((double[])obj)[0];
        float f8 = (float)Math.toDegrees(Math.atan2((d9 - d10) * 0.5, d8));
        float f9 = Math.max(0.2F, f8);
        float f10 = (f6 - f5) * 0.5F;
        float f11 = Math.max(0.2F, f10);
        float f12 = calcScalar110(instance, f4, f7);
        double d11 = ShardRotationSampler.distance((double[])obj) + 1.0;
        double d12 = Math.max(d, d11);
        boolean flag = ShardRotationSampler.rayHits((double[])obj, f, f2, d12);
        boolean flag2 = ((FunTimeRotationDriver)instance).enabled196 | flag;
        ((FunTimeRotationDriver)instance).enabled196 = flag2;
        boolean flag3 = i >= 20;
        int i2 = ((FunTimeRotationDriver)instance).count560;
        boolean flag4;
        boolean flag5;
        if (i > i2 && ((FunTimeRotationDriver)instance).enabled196) {
            flag4 = false;
            flag5 = false;
        } else {
            flag4 = true;
            flag5 = true;
        }

        float obj3 = ((FunTimeRotationDriver)instance).ratio1133;
        float f13 = (float)((FunTimeRotationDriver)instance).random.nextGaussian() * 0.01F;
        float f14 = calcScalar38(obj3 + f13, 0.75F, 1.35F);
        ((FunTimeRotationDriver)instance).ratio1133 = f14;
        float[] floats = ((FunTimeRotationDriver)instance).ratioArray67;
        float f15 = ((FunTimeRotationDriver)instance).hand.ratio1082;
        float f16 = calcScalar44(instance, floats, f15);
        float f17 = ((FunTimeRotationDriver)instance).ratio1131;
        float f18 = ((FunTimeRotationDriver)instance).hand.ratio1082;
        float f19 = f17 * f18;
        float f20 = ((FunTimeRotationDriver)instance).hand.ratio1084;
        float f21 = f19 * f20;
        float f22 = f16 + f21;
        float[] floats2 = ((FunTimeRotationDriver)instance).ratioArray68;
        float f23 = ((FunTimeRotationDriver)instance).hand.ratio1083;
        float f24 = calcScalar44(instance, floats2, f23);
        float f25 = ((FunTimeRotationDriver)instance).ratio1132;
        float f26 = ((FunTimeRotationDriver)instance).hand.ratio1083;
        float f27 = f25 * f26;
        float f28 = ((FunTimeRotationDriver)instance).hand.ratio1084;
        float f29 = f27 * f28;
        float f30 = f24 + f29;
        execStep587(instance, flag4);
        float f31 = ((FunTimeRotationDriver)instance).ratio1140 * f9;
        float f32 = f22 + f31;
        float f33 = ((FunTimeRotationDriver)instance).hand.ratio1107;
        float f34 = (0.5F - f33) * 2.0F;
        float f35 = ((FunTimeRotationDriver)instance).ratio1141;
        float f36 = (f34 + f35) * f11;
        float f37 = f30 + f36;
        FunTimeRotationDriver.Miss miss = ((FunTimeRotationDriver)instance).miss;
        FunTimeRotationDriver.Miss none = FunTimeRotationDriver.Miss.NONE;
        boolean flag6;
        if (miss != none && flag5 && ((FunTimeRotationDriver)instance).enabled196) {
            flag6 = true;
        } else {
            flag6 = false;
        }

        if (flag6) {
            int obj4 = ((FunTimeRotationDriver)instance).miss.ordinal();
            switch (obj4) {
                case 1:
                    double obj5 = Math.abs(d4);
                    double d13 = ((double[])obj)[3];
                    double d14 = ((double[])obj)[0];
                    double d15 = (d13 - d14) * 0.5;
                    double d16 = Math.max(obj5 - d15, 0.0);
                    double d17 = Math.abs(d7);
                    double d18 = ((double[])obj)[5];
                    double d19 = ((double[])obj)[2];
                    double d20 = (d18 - d19) * 0.5;
                    double d21 = Math.max(d17 - d20, 0.0);
                    double d22 = Math.hypot(d16, d21);
                    double d23 = Math.max(0.3, d22) - 0.25;
                    double d24 = ((FunTimeRotationDriver)instance).ratio1150 * 0.55;
                    double d25 = d23 - d24;
                    double d26 = Math.max(0.25, d25);
                    float f38 = ((FunTimeRotationDriver)instance).ratio1140 * f9 * 0.5F;
                    f32 = f22 + f38;
                    float f39 = ShardRotationSampler.pitchTo(((double[])obj)[1], d26);
                    f37 = f30 + f39 - f7;
                    break;
                case 2:
                    float obj6 = ((FunTimeRotationDriver)instance).ratio1149 * f9;
                    float f40 = ((FunTimeRotationDriver)instance).ratio1150 * 0.8F;
                    float f41 = 1.3F + f40;
                    float f42 = obj6 * f41;
                    f32 = f22 + f42;
                    break;
                case 3:
                    float obj7 = ((FunTimeRotationDriver)instance).ratio1150 * 0.5F;
                    float f43 = 1.15F + obj7;
                    float f44 = f11 * f43;
                    f37 = f30 - f44;
            }
        }

        obj3 = ShardRotationSampler.wrap(f32 - f);
        f13 = -90.0F;
        f14 = calcScalar38(f37, f13, 90.0F) - f2;

        for (int i3 = 0; i3 < 3; i3++) {
            if (((FunTimeRotationDriver)obj2).enabledArray5[i3]) {
                f15 = ((FunTimeRotationDriver)obj2).ratioArray69[i3];
                f16 = ((FunTimeRotationDriver)obj2).ratioArray73[i3];
                f17 = f15 - f16;
                obj3 -= f17;
                f18 = ((FunTimeRotationDriver)obj2).ratioArray70[i3];
                f19 = ((FunTimeRotationDriver)obj2).ratioArray74[i3];
                f20 = f18 - f19;
                f14 -= f20;
            }
        }

        if (flag6) {
            f15 = 0.15F;
        } else if (flag5) {
            f15 = ((FunTimeRotationDriver)obj2).hand.ratio1096;
        } else {
            f15 = ((FunTimeRotationDriver)obj2).hand.ratio1095;
        }

        f16 = ((FunTimeRotationDriver)obj2).hand.ratio1097;
        f17 = f11 * f16;
        if (flag6) {
            f18 = 0.15F;
        } else if (flag5) {
            f18 = 0.5F;
        } else {
            f18 = 0.8F;
        }

        f19 = f17 * f18;
        f20 = calcScalar60(f14, f19);
        f21 = obj3 / f9;
        float f45 = f11 * 1.5F;
        f23 = f20 / f45;
        f24 = calcScalar39(f21, f23) - f15;
        if (flag5) {
            f25 = ((FunTimeRotationDriver)obj2).hand.ratio1089;
        } else {
            f25 = ((FunTimeRotationDriver)obj2).hand.ratio1088;
        }

        f26 = ((FunTimeRotationDriver)obj2).ratio1133;
        f27 = f25 / f26;
        int i4 = f24 != 0.0F ? (!Float.isNaN(f24) && !Float.isNaN(0.0F) ? Float.compare(f24, 0.0F) : -1) : 0;
        if (i4 > 0) {
            f31 = f27 * f24;
            f33 = f24 + f15;
            f29 = f31 / f33;
        } else {
            f29 = 0.0F;
        }

        f31 = ((FunTimeRotationDriver)obj2).hand.ratio1086;
        f33 = ((FunTimeRotationDriver)obj2).ratio1131;
        f34 = f31 * f33;
        f35 = f29 * obj3;
        f36 = f34 + f35;
        float f46 = ((FunTimeRotationDriver)obj2).hand.ratio1087;
        float f47 = ((FunTimeRotationDriver)obj2).ratio1132;
        float f48 = f46 * f47;
        float f49;
        if (flag5) {
            f49 = ((FunTimeRotationDriver)obj2).hand.ratio1091;
        } else {
            f49 = ((FunTimeRotationDriver)obj2).hand.ratio1090;
        }

        float obj8 = ((FunTimeRotationDriver)obj2).ratio1133;
        float f50 = f49 / obj8 * f20;
        float f51 = f48 + f50;
        float f52 = ((FunTimeRotationDriver)obj2).hand.ratio1101;
        float f53 = ((FunTimeRotationDriver)obj2).hand.ratio1101;
        float f54 = f52 * f53;
        float f55 = (float)Math.sqrt(1.0F - f54);
        float f56 = ((FunTimeRotationDriver)obj2).hand.ratio1099;
        float f57 = Math.abs(f36);
        float f58 = f56 * f57;
        float f59 = ((FunTimeRotationDriver)obj2).hand.ratio1100;
        float f60 = f58 + f59;
        float f61 = ((FunTimeRotationDriver)obj2).hand.ratio1099;
        float f62 = Math.abs(f51);
        float f63 = f61 * f62;
        float f64 = ((FunTimeRotationDriver)obj2).hand.ratio1100;
        float f65 = ((FunTimeRotationDriver)obj2).hand.ratio1102;
        float f66 = f64 * f65;
        float f67 = f63 + f66;
        float f68 = ((FunTimeRotationDriver)obj2).ratio1138;
        float f69 = ((FunTimeRotationDriver)obj2).hand.ratio1101;
        float f70 = f68 * f69;
        float f71 = (float)((FunTimeRotationDriver)obj2).random.nextGaussian() * f60 * f55;
        float f72 = f70 + f71;
        ((FunTimeRotationDriver)obj2).ratio1138 = f72;
        float f73 = ((FunTimeRotationDriver)obj2).ratio1139;
        float f74 = ((FunTimeRotationDriver)obj2).hand.ratio1101;
        float f75 = f73 * f74;
        float f76 = (float)((FunTimeRotationDriver)obj2).random.nextGaussian() * f67 * f55;
        float f77 = f75 + f76;
        ((FunTimeRotationDriver)obj2).ratio1139 = f77;
        float f78 = ((FunTimeRotationDriver)obj2).ratio1138;
        float f79 = f36 + f78;
        float f80 = ((FunTimeRotationDriver)obj2).ratio1139;
        float f81 = f51 + f80;
        float f82 = ((FunTimeRotationDriver)obj2).ratio1142 + 1.0F;
        ((FunTimeRotationDriver)obj2).ratio1142 = f82;
        if (((FunTimeRotationDriver)obj2).count558 == 0 && ((FunTimeRotationDriver)obj2).count559 == 0) {
            int obj9 = f24 != 0.0F ? (!Float.isNaN(f24) && !Float.isNaN(0.0F) ? Float.compare(f24, 0.0F) : -1) : 0;
            if (obj9 > 0) {
                float obj10 = ((FunTimeRotationDriver)obj2).ratio1142;
                float f83 = ((FunTimeRotationDriver)obj2).ratio1143;
                int i5 = obj10 != f83 ? (!Float.isNaN(obj10) && !Float.isNaN(f83) ? Float.compare(obj10, f83) : -1) : 0;
                if (i5 >= 0) {
                    float obj11;
                    if (flag5) {
                        obj11 = ((FunTimeRotationDriver)obj2).hand.ratio1094;
                    } else {
                        obj11 = ((FunTimeRotationDriver)obj2).hand.ratio1093;
                    }

                    float obj12 = ((FunTimeRotationDriver)obj2).ratio1133;
                    float f84 = obj11 / obj12;
                    float f85 = ((FunTimeRotationDriver)obj2).random.nextFloat();
                    float f86 = (float)Math.exp(-f84 * f24);
                    float f87 = 1.0F - f86;
                    int i6 = f85 != f87 ? (!Float.isNaN(f85) && !Float.isNaN(f87) ? Float.compare(f85, f87) : 1) : 0;
                    if (i6 < 0) {
                        if (!flag6) {
                            float obj13 = ((FunTimeRotationDriver)obj2).hand.ratio1092;
                            f14 = f20 * obj13;
                        }

                        int obj14;
                        if (flag5) {
                            obj14 = i;
                        } else {
                            obj14 = 20;
                        }

                        execStep828(obj2, obj3, f14, f9, f11, obj14);
                    }
                }
            }
        }

        float obj15 = ((FunTimeRotationDriver)obj2).hand.ratio1098;
        float f88 = (float)Math.sqrt(((FunTimeRotationDriver)obj2).ratio1133);
        float f89 = obj15 / f88;
        float f90 = ((FunTimeRotationDriver)obj2).ratio1134;
        float f91 = ((FunTimeRotationDriver)obj2).ratio1134;
        float f92 = f79 - f91;
        float f93 = f89 * f92;
        float f94 = f90 + f93;
        ((FunTimeRotationDriver)obj2).ratio1134 = f94;
        float f95 = ((FunTimeRotationDriver)obj2).ratio1135;
        float f96 = ((FunTimeRotationDriver)obj2).ratio1135;
        float f97 = f81 - f96;
        float f98 = f89 * f97;
        float f99 = f95 + f98;
        ((FunTimeRotationDriver)obj2).ratio1135 = f99;
        float f100 = ((FunTimeRotationDriver)obj2).ratio1136;
        float f101 = ((FunTimeRotationDriver)obj2).ratio1134;
        float f102 = ((FunTimeRotationDriver)obj2).ratio1136;
        float f103 = f101 - f102;
        float f104 = f89 * f103;
        float f105 = f100 + f104;
        ((FunTimeRotationDriver)obj2).ratio1136 = f105;
        float f106 = ((FunTimeRotationDriver)obj2).ratio1137;
        float f107 = ((FunTimeRotationDriver)obj2).ratio1135;
        float f108 = ((FunTimeRotationDriver)obj2).ratio1137;
        float f109 = f107 - f108;
        float f110 = f89 * f109;
        float f111 = f106 + f110;
        ((FunTimeRotationDriver)obj2).ratio1137 = f111;
        float[] rotation = ((FunTimeRotationDriver)obj2).rotation;
        float f112 = ((FunTimeRotationDriver)obj2).ratio1136;
        rotation[0] = f112;
        float[] rotation2 = ((FunTimeRotationDriver)obj2).rotation;
        float f113 = ((FunTimeRotationDriver)obj2).ratio1137;
        rotation2[1] = f113;
        boolean flag7 = evalCheck357(obj2);
        if (((FunTimeRotationDriver)obj2).count559 > 0) {
            int obj16 = ((FunTimeRotationDriver)obj2).count559 - 1;
            ((FunTimeRotationDriver)obj2).count559 = obj16;
            float[] rotation3 = ((FunTimeRotationDriver)obj2).rotation;
            float[] rotation4 = ((FunTimeRotationDriver)obj2).rotation;
            rotation4[1] = 0.0F;
            rotation3[0] = 0.0F;
            ((FunTimeRotationDriver)obj2).ratio1137 = 0.0F;
            ((FunTimeRotationDriver)obj2).ratio1136 = 0.0F;
            ((FunTimeRotationDriver)obj2).ratio1135 = 0.0F;
            ((FunTimeRotationDriver)obj2).ratio1134 = 0.0F;
        } else if (((FunTimeRotationDriver)obj2).count558 > 0) {
            int obj17 = ((FunTimeRotationDriver)obj2).count558 - 1;
            ((FunTimeRotationDriver)obj2).count558 = obj17;
            float[] rotation5 = ((FunTimeRotationDriver)obj2).rotation;
            float[] rotation6 = ((FunTimeRotationDriver)obj2).rotation;
            rotation6[1] = 0.0F;
            rotation5[0] = 0.0F;
            float f114 = ((FunTimeRotationDriver)obj2).ratio1134 * 0.3F;
            ((FunTimeRotationDriver)obj2).ratio1134 = f114;
            float f115 = ((FunTimeRotationDriver)obj2).ratio1135 * 0.3F;
            ((FunTimeRotationDriver)obj2).ratio1135 = f115;
            float f116 = ((FunTimeRotationDriver)obj2).ratio1136 * 0.3F;
            ((FunTimeRotationDriver)obj2).ratio1136 = f116;
            float f117 = ((FunTimeRotationDriver)obj2).ratio1137 * 0.3F;
            ((FunTimeRotationDriver)obj2).ratio1137 = f117;
        } else if (!flag7 && !flag6 && (!flag5 || flag)) {
            float obj18;
            if (flag3) {
                obj18 = ((FunTimeRotationDriver)obj2).hand.ratio1115;
            } else {
                obj18 = ((FunTimeRotationDriver)obj2).hand.ratio1114;
            }

            float obj19 = ((FunTimeRotationDriver)obj2).random.nextFloat();
            int i7 = obj19 != obj18 ? (!Float.isNaN(obj19) && !Float.isNaN(obj18) ? Float.compare(obj19, obj18) : 1) : 0;
            if (i7 < 0) {
                Random random = ((FunTimeRotationDriver)obj2).random;
                float f118 = ((FunTimeRotationDriver)obj2).hand.ratio1116;
                float f119 = ((FunTimeRotationDriver)obj2).hand.ratio1117;
                int i8 = Math.round(rangeImpl(random, f118, f119));
                ((FunTimeRotationDriver)obj2).count558 = i8;
            }
        }

        if (!flag7) {
            float obj20 = ((FunTimeRotationDriver)obj2).rotation[0];
            float f120 = ((FunTimeRotationDriver)obj2).rotation[1];
            float f121 = calcScalar39(obj20, f120);
            float f122 = ((FunTimeRotationDriver)obj2).hand.ratio1118;
            int i9 = f121 != f122 ? (!Float.isNaN(f121) && !Float.isNaN(f122) ? Float.compare(f121, f122) : 1) : 0;
            if (i9 < 0) {
                float[] rotation7 = ((FunTimeRotationDriver)obj2).rotation;
                float[] rotation8 = ((FunTimeRotationDriver)obj2).rotation;
                rotation8[1] = 0.0F;
                rotation7[0] = 0.0F;
            }
        }

        float[] rotation9 = ((FunTimeRotationDriver)obj2).rotation;
        execStep551(obj2, rotation9);
        if (i <= 0) {
            if (flag6) {
                execStep115(obj2, f, f2, obj, f3, d, f32, f37);
            } else {
                execStep441(obj2, f, f2, obj, f3, d, f12, f7, f9, f11, f32, f37);
            }
        }

        if (Float.isFinite(((FunTimeRotationDriver)obj2).rotation[0]) && Float.isFinite(((FunTimeRotationDriver)obj2).rotation[1])) {
            return runStep66(obj2, f, f2, f3);
        }

        float[] rotation10 = ((FunTimeRotationDriver)obj2).rotation;
        float[] rotation11 = ((FunTimeRotationDriver)obj2).rotation;
        rotation11[1] = 0.0F;
        rotation10[0] = 0.0F;
        return runStep66(obj2, f, f2, f3);
    }

    public static void execStep47(Object obj) {
        float obj2 = ((FunTimeRotationDriver)obj).hand.ratio1119;
        float f = (float)((FunTimeRotationDriver)obj).random.nextGaussian() * 0.8F;
        int i = Math.round(calcScalar38(obj2 + f, 2.0F, 7.0F));
        ((FunTimeRotationDriver)obj).count560 = i;
        boolean missAllowed = ((FunTimeRotationDriver)obj).missAllowed;
        label56:
        if (missAllowed) {
            if (!((FunTimeRotationDriver)obj).enabled197) {
                float obj3 = ((FunTimeRotationDriver)obj).random.nextFloat();
                int i2 = obj3 != 0.05F ? (!Float.isNaN(obj3) && !Float.isNaN(0.05F) ? Float.compare(obj3, 0.05F) : -1) : 0;
                if (i2 >= 0) {
                    break label56;
                }
            }

            ((FunTimeRotationDriver)obj).enabled197 = false;
            float f2 = ((FunTimeRotationDriver)obj).random.nextFloat();
            int i3 = f2 != 0.55F ? (!Float.isNaN(f2) && !Float.isNaN(0.55F) ? Float.compare(f2, 0.55F) : 1) : 0;
            FunTimeRotationDriver.Miss miss;
            if (i3 < 0) {
                miss = FunTimeRotationDriver.Miss.FLOOR;
            } else {
                int obj4 = f2 != 0.85F ? (!Float.isNaN(f2) && !Float.isNaN(0.85F) ? Float.compare(f2, 0.85F) : 1) : 0;
                if (obj4 < 0) {
                    miss = FunTimeRotationDriver.Miss.SIDE;
                } else {
                    miss = FunTimeRotationDriver.Miss.HIGH;
                }
            }

            ((FunTimeRotationDriver)obj).miss = miss;
            boolean flag = ((FunTimeRotationDriver)obj).random.nextBoolean();
            float f3;
            if (flag) {
                f3 = 1.0F;
            } else {
                f3 = -1.0F;
            }

            ((FunTimeRotationDriver)obj).ratio1149 = f3;
            float f4 = ((FunTimeRotationDriver)obj).random.nextFloat();
            ((FunTimeRotationDriver)obj).ratio1150 = f4;
            return;
        }

        FunTimeRotationDriver.Miss none = FunTimeRotationDriver.Miss.NONE;
        ((FunTimeRotationDriver)obj).miss = none;
    }

    public static void execStep115(Object obj, float f, float f2, Object obj2, float f3, double d, float f4, float f5) {
        float obj3 = ((FunTimeRotationDriver)obj).rotation[0];
        float f6 = ((FunTimeRotationDriver)obj).rotation[1];
        Object obj4 = resolveObject592(obj, f, f2, obj3, f6, f3);
        float f7 = ((float[])obj4)[0];
        float f8 = ((float[])obj4)[1];
        if (ShardRotationSampler.rayHits((double[])obj2, f7, f8, d)) {
            float obj5 = ShardRotationSampler.wrap(f4 - f);
            float f9 = -90.0F;
            float f10 = calcScalar38(f5, f9, 90.0F) - f2;
            execStep509(obj, f, f2, obj2, f3, d, obj5, f10, obj4, false);
        }
    }

    public static Object runStep66(Object obj, float f, float f2, float f3) {
        float obj2;
        float f4;
        label107: {
            obj2 = 0.0F;
            f4 = 0.0F;
            float f5 = ((FunTimeRotationDriver)obj).rotation[0];
            int i = f5 != 0.0F ? (!Float.isNaN(f5) && !Float.isNaN(0.0F) ? Float.compare(f5, 0.0F) : -1) : 0;
            if (i == 0) {
                float obj3 = ((FunTimeRotationDriver)obj).rotation[1];
                int i2 = obj3 != 0.0F ? (!Float.isNaN(obj3) && !Float.isNaN(0.0F) ? Float.compare(obj3, 0.0F) : -1) : 0;
                if (i2 == 0) {
                    ((FunTimeRotationDriver)obj).ratio1148 = 0.0F;
                    ((FunTimeRotationDriver)obj).ratio1147 = 0.0F;
                    break label107;
                }
            }

            float obj4 = ((FunTimeRotationDriver)obj).rotation[0];
            float f6 = ((FunTimeRotationDriver)obj).ratio1147;
            float f7 = obj4 + f6;
            float f8 = ((FunTimeRotationDriver)obj).rotation[1];
            float f9 = ((FunTimeRotationDriver)obj).ratio1148;
            float f10 = f8 + f9;
            obj2 = ShardRotationSampler.quantize(f7, f3);
            f4 = ShardRotationSampler.quantize(f10, f3);
            int i3 = f3 != 0.0F ? (!Float.isNaN(f3) && !Float.isNaN(0.0F) ? Float.compare(f3, 0.0F) : -1) : 0;
            float f12;
            if (i3 > 0) {
                float obj5 = f7 - obj2;
                float f11 = -f3;
                f12 = calcScalar38(obj5, f11, f3);
            } else {
                f12 = 0.0F;
            }

            ((FunTimeRotationDriver)obj).ratio1147 = f12;
            int i4 = f3 != 0.0F ? (!Float.isNaN(f3) && !Float.isNaN(0.0F) ? Float.compare(f3, 0.0F) : -1) : 0;
            float f14;
            if (i4 > 0) {
                float obj6 = f10 - f4;
                float f13 = -f3;
                f14 = calcScalar38(obj6, f13, f3);
            } else {
                f14 = 0.0F;
            }

            ((FunTimeRotationDriver)obj).ratio1148 = f14;
            int i5 = f3 != 0.0F ? (!Float.isNaN(f3) && !Float.isNaN(0.0F) ? Float.compare(f3, 0.0F) : -1) : 0;
            if (i5 > 0) {
                float obj7 = calcScalar39(obj2, f4);
                float f15 = ((FunTimeRotationDriver)obj).ratio1144;
                float f16 = ((FunTimeRotationDriver)obj).ratio1145;
                float f17 = calcScalar39(f15, f16);
                float f18 = calcScalar81(obj, f17);
                int i6 = obj7 != f18 ? (!Float.isNaN(obj7) && !Float.isNaN(f18) ? Float.compare(obj7, f18) : 1) : 0;
                if (i6 < 0) {
                    float obj8 = Math.signum(((FunTimeRotationDriver)obj).rotation[0]);
                    float f19 = (float)Math.ceil(Math.abs(((FunTimeRotationDriver)obj).rotation[0]) / f3);
                    obj2 = obj8 * f19 * f3;
                    float f20 = Math.signum(((FunTimeRotationDriver)obj).rotation[1]);
                    float f21 = (float)Math.ceil(Math.abs(((FunTimeRotationDriver)obj).rotation[1]) / f3);
                    f4 = f20 * f21 * f3;
                    ((FunTimeRotationDriver)obj).ratio1148 = 0.0F;
                    ((FunTimeRotationDriver)obj).ratio1147 = 0.0F;
                }
            }
        }

        float obj9 = f2 + f4;
        float f22 = -90.0F;
        float f23 = calcScalar38(obj9, f22, 90.0F);
        float f24 = ((FunTimeRotationDriver)obj).ratio1144;
        float f25 = ((FunTimeRotationDriver)obj).ratio1145;
        float f26 = calcScalar39(f24, f25);
        ((FunTimeRotationDriver)obj).ratio1146 = f26;
        ((FunTimeRotationDriver)obj).ratio1144 = obj2;
        float f27 = f23 - f2;
        ((FunTimeRotationDriver)obj).ratio1145 = f27;
        float[] floats = new float[2];
        float f28 = f + obj2;
        floats[0] = f28;
        floats[1] = f23;
        return floats;
    }

    public static int calcNum35(Object obj) {
        float obj2 = ((FunTimeRotationDriver)obj).random.nextFloat();
        int i = 0;

        while (true) {
            int length = Array.getLength(ShardRotationSampler.ratioArray78);
            if (i >= length) {
                return Array.getLength(ShardRotationSampler.ratioArray78);
            }

            float obj3 = ShardRotationSampler.ratioArray78[i];
            int i2 = obj2 != obj3 ? (!Float.isNaN(obj2) && !Float.isNaN(obj3) ? Float.compare(obj2, obj3) : 1) : 0;
            if (i2 <= 0) {
                return i + 1;
            }

            i++;
        }

    }

    public static float calcScalar38(float f, float f2, float f3) {
        float obj = f2;
        int i = f != f2 ? (!Float.isNaN(f) && !Float.isNaN(f2) ? Float.compare(f, f2) : 1) : 0;
        if (i >= 0) {
            obj = Math.min(f, f3);
        }

        return obj;
    }

    public static float calcScalar39(float f, float f2) {
        float obj = f * f;
        float f3 = f2 * f2;
        return (float)Math.sqrt(obj + f3);
    }

    public static float calcScalar44(Object obj, Object obj2, float f) {
        float obj3 = ((FunTimeRotationDriver)obj).count557 - 1;
        float f2 = Math.min(f, obj3);
        int i = f2 != 0.0F ? (!Float.isNaN(f2) && !Float.isNaN(0.0F) ? Float.compare(f2, 0.0F) : 1) : 0;
        if (i <= 0) {
            return ((float[])obj2)[0];
        }

        int obj4 = (int)f2;
        float f3 = obj4;
        float f4 = f2 - f3;
        int i2 = obj4 + 1;
        int i3 = ((FunTimeRotationDriver)obj).count557;
        float f5;
        if (i2 >= i3) {
            f5 = ((float[])obj2)[obj4];
        } else {
            float obj5 = ((float[])obj2)[obj4];
            int i4 = obj4 + 1;
            float f6 = ((float[])obj2)[i4];
            float f7 = ((float[])obj2)[obj4];
            float f8 = (f6 - f7) * f4;
            f5 = obj5 + f8;
        }

        return f5;
    }

    public static float calcScalar60(float f, float f2) {
        float obj = Math.signum(f);
        float f3 = Math.abs(f) - f2;
        float f4 = Math.max(0.0F, f3);
        return obj * f4;
    }

    public static void execStep441(
        Object obj, float f, float f2, Object obj2, float f3, double d, float f4, float f5, float f6, float f7, float f8, float f9
    ) {
        float obj3 = ((FunTimeRotationDriver)obj).rotation[0];
        float f10 = ((FunTimeRotationDriver)obj).rotation[1];
        Object obj4 = resolveObject592(obj, f, f2, obj3, f10, f3);
        float f11 = ((float[])obj4)[0];
        float f12 = ((float[])obj4)[1];
        if (!ShardRotationSampler.rayHits((double[])obj2, f11, f12, d)) {
            float obj5 = ShardRotationSampler.wrap(((float[])obj4)[0] - f4);
            float f13 = -f6 * 0.55F;
            float f14 = f6 * 0.55F;
            float f15 = calcScalar38(obj5, f13, f14);
            float f16 = f4 + f15;
            float f17 = ((float[])obj4)[1];
            float f18 = f7 * 0.55F;
            float f19 = f5 - f18;
            float f20 = f7 * 0.55F;
            float f21 = f5 + f20;
            float f22 = calcScalar38(f17, f19, f21);
            float rangeResult = rangeImpl(((FunTimeRotationDriver)obj).random, 0.0F, 0.6F);
            float f23 = ShardRotationSampler.wrap(f8 - f16) * rangeResult;
            float f24 = f16 + f23;
            float f25 = f7 * 0.55F;
            float f26 = f5 - f25;
            float f27 = f7 * 0.55F;
            float f28 = f5 + f27;
            float f29 = (calcScalar38(f9, f26, f28) - f22) * rangeResult;
            float f30 = f22 + f29;
            float f31 = ShardRotationSampler.wrap(f24 - f);
            float f32 = f30 - f2;
            execStep509(obj, f, f2, obj2, f3, d, f31, f32, obj4, true);
        }
    }

    public static void execStep551(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f = ((FunTimeRotationDriver)obj).ratio1144;
        float f2 = ((FunTimeRotationDriver)obj).ratio1145;
        float f3 = calcScalar39(f, f2);
        float f4 = ShardRotationSampler.envelope(ShardRotationSampler.ratioArray76, f3) * 0.9F;
        int i = f3 != 0.0F ? (!Float.isNaN(f3) && !Float.isNaN(0.0F) ? Float.compare(f3, 0.0F) : -1) : 0;
        if (i == 0) {
            float obj5 = ((FunTimeRotationDriver)obj).ratio1146;
            int i2 = obj5 != 2.0F ? (!Float.isNaN(obj5) && !Float.isNaN(2.0F) ? Float.compare(obj5, 2.0F) : -1) : 0;
            if (i2 >= 0) {
                f4 = Math.min(f4, 3.6F);
            }
        }

        float obj6 = ShardRotationSampler.envelope(ShardRotationSampler.ratioArray77, f3) * 0.9F;

        for (int i3 = 0; i3 < 2; i3++) {
            float obj7 = ((float[])obj4)[0];
            float f5 = ((float[])obj4)[1];
            float f6 = calcScalar39(obj7, f5);
            int i4 = f6 != f4 ? (!Float.isNaN(f6) && !Float.isNaN(f4) ? Float.compare(f6, f4) : -1) : 0;
            if (i4 > 0) {
                float obj8 = ((float[])obj4)[0];
                float f7 = f4 / f6;
                float f8 = obj8 * f7;
                ((float[])obj4)[0] = f8;
                float f9 = ((float[])obj4)[1];
                float f10 = f4 / f6;
                float f11 = f9 * f10;
                ((float[])obj4)[1] = f11;
            }

            float obj9 = ((float[])obj4)[0];
            float f12 = ((FunTimeRotationDriver)obj3).ratio1144;
            float f13 = obj9 - f12;
            float f14 = ((float[])obj4)[1];
            float f15 = ((FunTimeRotationDriver)obj3).ratio1145;
            float f16 = f14 - f15;
            float f17 = calcScalar39(f13, f16);
            int i5 = f17 != obj6 ? (!Float.isNaN(f17) && !Float.isNaN(obj6) ? Float.compare(f17, obj6) : -1) : 0;
            if (i5 > 0) {
                float obj10 = ((FunTimeRotationDriver)obj3).ratio1144;
                float f18 = f13 * obj6 / f17;
                float f19 = obj10 + f18;
                ((float[])obj4)[0] = f19;
                float f20 = ((FunTimeRotationDriver)obj3).ratio1145;
                float f21 = f16 * obj6 / f17;
                float f22 = f20 + f21;
                ((float[])obj4)[1] = f22;
            }
        }

        float obj11 = ((float[])obj4)[0];
        float f23 = ((float[])obj4)[1];
        float f24 = calcScalar39(obj11, f23);
        float f25 = calcScalar81(obj3, f3) * 1.25F;
        int i6 = f24 != f25 ? (!Float.isNaN(f24) && !Float.isNaN(f25) ? Float.compare(f24, f25) : 1) : 0;
        if (i6 < 0) {
            int obj12 = f3 != 0.0F ? (!Float.isNaN(f3) && !Float.isNaN(0.0F) ? Float.compare(f3, 0.0F) : -1) : 0;
            if (obj12 > 0) {
                float obj13 = ((FunTimeRotationDriver)obj3).ratio1144 / f3 * f25;
                ((float[])obj4)[0] = obj13;
                float f26 = ((FunTimeRotationDriver)obj3).ratio1145 / f3 * f25;
                ((float[])obj4)[1] = f26;
            }
        }
    }

    public static void execStep587(Object obj, boolean flag) {
        boolean obj2 = flag;
        float f;
        if (obj2) {
            f = ((FunTimeRotationDriver)obj).hand.ratio1106;
        } else {
            f = 1.0F;
        }

        float obj3 = ((FunTimeRotationDriver)obj).hand.ratio1105;
        float f2 = 1.0F / obj3;
        float f3;
        if (obj2) {
            f3 = 2.5F;
        } else {
            f3 = 1.0F;
        }

        float obj4 = f2 * f3;
        float f4 = (float)Math.sqrt(2.0F * obj4);
        float f5 = ((FunTimeRotationDriver)obj).ratio1140;
        float f6 = -((FunTimeRotationDriver)obj).ratio1140 * obj4;
        float f7 = (float)((FunTimeRotationDriver)obj).random.nextGaussian();
        float f8 = ((FunTimeRotationDriver)obj).hand.ratio1103;
        float f9 = f7 * f8 * f * f4;
        float f10 = f6 + f9;
        float f11 = f5 + f10;
        ((FunTimeRotationDriver)obj).ratio1140 = f11;
        float f12 = ((FunTimeRotationDriver)obj).ratio1141;
        float f13 = -((FunTimeRotationDriver)obj).ratio1141 * obj4;
        float f14 = (float)((FunTimeRotationDriver)obj).random.nextGaussian();
        float f15 = ((FunTimeRotationDriver)obj).hand.ratio1104;
        float f16 = f14 * f15 * f * f4;
        float f17 = f13 + f16;
        float f18 = f12 + f17;
        ((FunTimeRotationDriver)obj).ratio1141 = f18;
        float f19 = ((FunTimeRotationDriver)obj).ratio1140;
        float f20 = -2.5F;
        float f21 = calcScalar38(f19, f20, 2.5F);
        ((FunTimeRotationDriver)obj).ratio1140 = f21;
        float f22 = ((FunTimeRotationDriver)obj).ratio1141;
        float f23 = -1.2F;
        float f24 = calcScalar38(f22, f23, 1.2F);
        ((FunTimeRotationDriver)obj).ratio1141 = f24;
    }

    public static void execStep730(Object obj) {
        Arrays.fill(((FunTimeRotationDriver)obj).enabledArray5, false);
        ((FunTimeRotationDriver)obj).ratio1142 = 99.0F;
        ((FunTimeRotationDriver)obj).ratio1143 = 0.0F;
    }

    public static float calcScalar110(Object obj, float f, float f2) {
        int obj2 = ((FunTimeRotationDriver)obj).count557;
        label44:
        if (obj2 > 0) {
            float obj3 = ((FunTimeRotationDriver)obj).ratio1130;
            float f3 = ShardRotationSampler.wrap(f - obj3);
            float f4 = Math.abs(f3);
            int i = f4 != 45.0F ? (!Float.isNaN(f4) && !Float.isNaN(45.0F) ? Float.compare(f4, 45.0F) : -1) : 0;
            if (i <= 0) {
                float obj4 = ((FunTimeRotationDriver)obj).ratioArray68[0];
                float f5 = Math.abs(f2 - obj4);
                int i2 = f5 != 45.0F ? (!Float.isNaN(f5) && !Float.isNaN(45.0F) ? Float.compare(f5, 45.0F) : -1) : 0;
                if (i2 <= 0) {
                    float obj5 = ((FunTimeRotationDriver)obj).ratio1129 + f3;
                    ((FunTimeRotationDriver)obj).ratio1129 = obj5;
                    break label44;
                }
            }

            ((FunTimeRotationDriver)obj).count557 = 0;
        }

        if (((FunTimeRotationDriver)obj).count557 == 0) {
            ((FunTimeRotationDriver)obj).ratio1129 = f;
            ((FunTimeRotationDriver)obj).ratio1132 = 0.0F;
            ((FunTimeRotationDriver)obj).ratio1131 = 0.0F;
        }

        ((FunTimeRotationDriver)obj).ratio1130 = f;
        float[] floats = ((FunTimeRotationDriver)obj).ratioArray67;
        float[] floats2 = ((FunTimeRotationDriver)obj).ratioArray67;
        System.arraycopy(floats, 0, floats2, 1, 7);
        float[] floats3 = ((FunTimeRotationDriver)obj).ratioArray68;
        float[] floats4 = ((FunTimeRotationDriver)obj).ratioArray68;
        System.arraycopy(floats3, 0, floats4, 1, 7);
        float[] floats5 = ((FunTimeRotationDriver)obj).ratioArray67;
        float f6 = ((FunTimeRotationDriver)obj).ratio1129;
        floats5[0] = f6;
        float[] floats6 = ((FunTimeRotationDriver)obj).ratioArray68;
        floats6[0] = f2;
        int i3 = Math.min(((FunTimeRotationDriver)obj).count557 + 1, 8);
        ((FunTimeRotationDriver)obj).count557 = i3;
        float[] floats7 = ((FunTimeRotationDriver)obj).ratioArray67;
        float f7 = ((FunTimeRotationDriver)obj).hand.ratio1082;
        float f8 = calcScalar44(obj, floats7, f7);
        float[] floats8 = ((FunTimeRotationDriver)obj).ratioArray67;
        float f9 = ((FunTimeRotationDriver)obj).hand.ratio1082 + 1.0F;
        float f10 = calcScalar44(obj, floats8, f9);
        float f11 = f8 - f10;
        float[] floats9 = ((FunTimeRotationDriver)obj).ratioArray68;
        float f12 = ((FunTimeRotationDriver)obj).hand.ratio1083;
        float f13 = calcScalar44(obj, floats9, f12);
        float[] floats10 = ((FunTimeRotationDriver)obj).ratioArray68;
        float f14 = ((FunTimeRotationDriver)obj).hand.ratio1083 + 1.0F;
        float f15 = calcScalar44(obj, floats10, f14);
        float f16 = f13 - f15;
        float f17 = ((FunTimeRotationDriver)obj).ratio1131;
        float f18 = ((FunTimeRotationDriver)obj).hand.ratio1085;
        float f19 = ((FunTimeRotationDriver)obj).ratio1131;
        float f20 = f11 - f19;
        float f21 = f18 * f20;
        float f22 = f17 + f21;
        ((FunTimeRotationDriver)obj).ratio1131 = f22;
        float f23 = ((FunTimeRotationDriver)obj).ratio1132;
        float f24 = ((FunTimeRotationDriver)obj).hand.ratio1085;
        float f25 = ((FunTimeRotationDriver)obj).ratio1132;
        float f26 = f16 - f25;
        float f27 = f24 * f26;
        float f28 = f23 + f27;
        ((FunTimeRotationDriver)obj).ratio1132 = f28;
        return ((FunTimeRotationDriver)obj).ratio1129;
    }

    public static boolean evalCheck357(Object obj) {
        Object obj2 = obj;
        boolean flag = false;

        for (int i = 0; i < 3; i++) {
            if (((FunTimeRotationDriver)obj2).enabledArray5[i]) {
                flag = true;
                float[] floats = ((FunTimeRotationDriver)obj2).ratioArray72;
                float f = floats[i] + 1.0F;
                floats[i] = f;
                float f2 = ((FunTimeRotationDriver)obj2).ratioArray72[i];
                float f3 = ((FunTimeRotationDriver)obj2).ratioArray71[i];
                float f4 = f2 / f3;
                float f5 = Math.min(1.0F, f4);
                float minimumJerkResult = minimumJerkImpl((float)Math.pow(f5, 1.08));
                float f6 = ((FunTimeRotationDriver)obj2).ratioArray69[i] * minimumJerkResult;
                float f7 = ((FunTimeRotationDriver)obj2).ratioArray70[i] * minimumJerkResult;
                float[] rotation = ((FunTimeRotationDriver)obj2).rotation;
                float f8 = rotation[0];
                float f9 = ((FunTimeRotationDriver)obj2).ratioArray73[i];
                float f10 = f6 - f9;
                float f11 = f8 + f10;
                rotation[0] = f11;
                float[] rotation2 = ((FunTimeRotationDriver)obj2).rotation;
                float f12 = rotation2[1];
                float f13 = ((FunTimeRotationDriver)obj2).ratioArray74[i];
                float f14 = f7 - f13;
                float f15 = f12 + f14;
                rotation2[1] = f15;
                float[] floats2 = ((FunTimeRotationDriver)obj2).ratioArray73;
                floats2[i] = f6;
                float[] floats3 = ((FunTimeRotationDriver)obj2).ratioArray74;
                floats3[i] = f7;
                int i2 = f5 != 1.0F ? (!Float.isNaN(f5) && !Float.isNaN(1.0F) ? Float.compare(f5, 1.0F) : -1) : 0;
                if (i2 >= 0) {
                    boolean[] obj3 = ((FunTimeRotationDriver)obj2).enabledArray5;
                    obj3[i] = false;
                }
            }
        }

        return flag;
    }

    public static void execStep828(Object obj, float f, float f2, float f3, float f4, int i) {
        Object obj2 = obj;
        float f5 = calcScalar39(f, f2);
        int i2 = f5 != 0.05F ? (!Float.isNaN(f5) && !Float.isNaN(0.05F) ? Float.compare(f5, 0.05F) : 1) : 0;
        if (i2 >= 0) {
            float obj3 = Math.abs(f) * f3;
            float f6 = Math.abs(f2) * f4;
            float f7 = obj3 + f6;
            float f8 = 2.0F * f7 / f5;
            float f9 = Math.max(1.5F, f8);
            double d = Math.log(f5 / f9 + 1.0F);
            double d2 = Math.log(2.0);
            float f10 = (float)(d / d2);
            float f11 = ((FunTimeRotationDriver)obj).ratio1133;
            float f12 = ((FunTimeRotationDriver)obj).hand.ratio1108;
            float f13 = ((FunTimeRotationDriver)obj).hand.ratio1109 * f10;
            float f14 = f12 + f13;
            float f15 = f11 * f14;
            float f16 = (float)Math.exp(((FunTimeRotationDriver)obj).random.nextGaussian() * 0.15);
            float f17 = f15 * f16;
            if (i > 0 && i < 20) {
                float obj4 = i;
                float f18 = Math.max(3.5F, obj4);
                f17 = Math.min(f17, f18);
            }

            float obj5 = Math.max(3.5F, f17);
            float f19 = ((FunTimeRotationDriver)obj).hand.ratio1086;
            float f20 = 1.0F - f19;
            float f21 = obj5 * f20;
            float f22 = ((FunTimeRotationDriver)obj).hand.ratio1084;
            float f23 = f21 * f22;
            float f24 = ((FunTimeRotationDriver)obj).ratio1131 * f23;
            float f25 = f + f24;
            float f26 = ((FunTimeRotationDriver)obj).ratio1132 * f23;
            float f27 = f2 + f26;
            float f28 = ((FunTimeRotationDriver)obj).random.nextFloat();
            float f29 = ((FunTimeRotationDriver)obj).hand.ratio1111;
            int i3 = f28 != f29 ? (!Float.isNaN(f28) && !Float.isNaN(f29) ? Float.compare(f28, f29) : 1) : 0;
            float f30;
            if (i3 < 0) {
                f30 = rangeImpl(((FunTimeRotationDriver)obj).random, 1.03F, 1.15F);
            } else {
                float obj6 = ((FunTimeRotationDriver)obj).hand.ratio1110;
                float f31 = (float)((FunTimeRotationDriver)obj).random.nextGaussian() * 0.06F;
                f30 = obj6 + f31;
            }

            double obj7 = ((FunTimeRotationDriver)obj).random.nextGaussian();
            double d3 = ((FunTimeRotationDriver)obj).hand.ratio1112;
            double d4 = Math.toRadians(obj7 * d3);
            float f32 = (float)Math.cos(d4);
            float f33 = (float)Math.sin(d4);
            int i4 = 0;

            for (int i5 = 0; i5 < 3; i5++) {
                if (!((FunTimeRotationDriver)obj2).enabledArray5[i5]) {
                    i4 = i5;
                    break;
                }

                float obj8 = ((FunTimeRotationDriver)obj2).ratioArray72[i5];
                float f34 = ((FunTimeRotationDriver)obj2).ratioArray71[i5];
                float f35 = obj8 / f34;
                float f36 = ((FunTimeRotationDriver)obj2).ratioArray72[i4];
                float f37 = ((FunTimeRotationDriver)obj2).ratioArray71[i4];
                float f38 = f36 / f37;
                int i6 = f35 != f38 ? (!Float.isNaN(f35) && !Float.isNaN(f38) ? Float.compare(f35, f38) : -1) : 0;
                if (i6 > 0) {
                    i4 = i5;
                }
            }

            if (((FunTimeRotationDriver)obj2).enabledArray5[i4]) {
                float obj9 = ((FunTimeRotationDriver)obj2).ratioArray69[i4];
                float f39 = ((FunTimeRotationDriver)obj2).ratioArray73[i4];
                float f40 = (obj9 - f39) / f30;
                f25 += f40;
                float f41 = ((FunTimeRotationDriver)obj2).ratioArray70[i4];
                float f42 = ((FunTimeRotationDriver)obj2).ratioArray74[i4];
                float f43 = (f41 - f42) / f30;
                f27 += f43;
            }

            float[] obj10 = ((FunTimeRotationDriver)obj2).ratioArray69;
            float f44 = f25 * f32;
            float f45 = f27 * f33;
            float f46 = (f44 - f45) * f30;
            obj10[i4] = f46;
            float[] floats = ((FunTimeRotationDriver)obj2).ratioArray70;
            float f47 = f25 * f33;
            float f48 = f27 * f32;
            float f49 = (f47 + f48) * f30;
            floats[i4] = f49;
            float[] floats2 = ((FunTimeRotationDriver)obj2).ratioArray71;
            float f50 = ((FunTimeRotationDriver)obj2).ratioArray69[i4];
            float f51 = ((FunTimeRotationDriver)obj2).ratioArray70[i4];
            float f52 = calcScalar39(f50, f51);
            float f53 = 2.0F * f52 / 48.0F;
            float f54 = Math.max(obj5, f53);
            floats2[i4] = f54;
            float[] floats3 = ((FunTimeRotationDriver)obj2).ratioArray72;
            floats3[i4] = 0.0F;
            float[] floats4 = ((FunTimeRotationDriver)obj2).ratioArray73;
            float[] floats5 = ((FunTimeRotationDriver)obj2).ratioArray74;
            floats5[i4] = 0.0F;
            floats4[i4] = 0.0F;
            boolean[] flags = ((FunTimeRotationDriver)obj2).enabledArray5;
            flags[i4] = true;
            ((FunTimeRotationDriver)obj2).ratio1142 = 0.0F;
            float f55 = ((FunTimeRotationDriver)obj2).ratioArray71[i4];
            float f56 = ((FunTimeRotationDriver)obj2).hand.ratio1113;
            float f57 = f55 * f56;
            float f58 = Math.max(2.0F, f57);
            float f59 = ((FunTimeRotationDriver)obj2).random.nextFloat();
            float f60 = f58 + f59;
            ((FunTimeRotationDriver)obj2).ratio1143 = f60;
            ((FunTimeRotationDriver)obj2).count558 = 0;
        }
    }

    public static void execStep509(
        Object obj, float f, float f2, Object obj2, float f3, double d, float f4, float f5, Object obj3, boolean flag
    ) {
        boolean obj4 = flag;
        float[] floats = new float[]{f4, f5};
        float f6 = floats[0];
        float f7 = ((FunTimeRotationDriver)obj).rotation[0];
        float f8 = f6 - f7;
        float f9 = floats[1];
        float f10 = ((FunTimeRotationDriver)obj).rotation[1];
        float f11 = f9 - f10;
        float f12 = calcScalar39(f8, f11);
        float f13 = ((FunTimeRotationDriver)obj).rotation[0];
        float f14 = ((FunTimeRotationDriver)obj).rotation[1];
        float f15 = calcScalar39(f13, f14);
        float f16 = 0.3F * f15;
        float f17 = 2.5F + f16;
        int i = f12 != f17 ? (!Float.isNaN(f12) && !Float.isNaN(f17) ? Float.compare(f12, f17) : -1) : 0;
        if (i > 0) {
            float obj5 = ((FunTimeRotationDriver)obj).rotation[0];
            float f18 = f8 * f17 / f12;
            float f19 = obj5 + f18;
            floats[0] = f19;
            float f20 = ((FunTimeRotationDriver)obj).rotation[1];
            float f21 = f11 * f17 / f12;
            float f22 = f20 + f21;
            floats[1] = f22;
        }

        execStep551(obj, floats);
        float f23 = floats[0];
        float f24 = floats[1];
        Object obj6 = resolveObject592(obj, f, f2, f23, f24, f3);
        float f25 = ((float[])obj6)[0];
        float f26 = ((float[])obj6)[1];
        boolean flag2 = ShardRotationSampler.rayHits((double[])obj2, f25, f26, d);
        if (obj4) {
            if (!flag2) {
                float obj7 = ((float[])obj6)[0];
                float f27 = ((float[])obj6)[1];
                float f28 = ShardRotationSampler.miss((double[])obj2, obj7, f27);
                float f29 = ((float[])obj3)[0];
                float f30 = ((float[])obj3)[1];
                float f31 = ShardRotationSampler.miss((double[])obj2, f29, f30);
                int i2 = f28 != f31 ? (!Float.isNaN(f28) && !Float.isNaN(f31) ? Float.compare(f28, f31) : -1) : 0;
                if (i2 >= 0) {
                    return;
                }
            }
        } else if (flag2) {
            return;
        }

        float[] rotation = ((FunTimeRotationDriver)obj).rotation;
        float f32 = floats[0];
        rotation[0] = f32;
        float[] rotation2 = ((FunTimeRotationDriver)obj).rotation;
        float f33 = floats[1];
        rotation2[1] = f33;
        float f34 = ((FunTimeRotationDriver)obj).rotation[0] * 0.5F;
        ((FunTimeRotationDriver)obj).ratio1134 = f34;
        ((FunTimeRotationDriver)obj).ratio1136 = f34;
        float f35 = ((FunTimeRotationDriver)obj).rotation[1] * 0.5F;
        ((FunTimeRotationDriver)obj).ratio1135 = f35;
        ((FunTimeRotationDriver)obj).ratio1137 = f35;
        execStep730(obj);
    }

    public static float calcScalar81(Object obj, float f) {
        int obj2 = f != 32.0F ? (!Float.isNaN(f) && !Float.isNaN(32.0F) ? Float.compare(f, 32.0F) : -1) : 0;
        if (obj2 >= 0) {
            return 0.38F;
        }

        float obj3 = ((FunTimeRotationDriver)obj).ratio1146;
        int i = obj3 != 1.0F ? (!Float.isNaN(obj3) && !Float.isNaN(1.0F) ? Float.compare(obj3, 1.0F) : 1) : 0;
        if (i <= 0) {
            int obj4 = f != 8.0F ? (!Float.isNaN(f) && !Float.isNaN(8.0F) ? Float.compare(f, 8.0F) : -1) : 0;
            if (obj4 >= 0) {
                return 1.0F;
            }
        }

        return 0.0F;
    }

    public static Object resolveObject592(Object obj, float f, float f2, float f3, float f4, float f5) {
        int obj2 = f3 != 0.0F ? (!Float.isNaN(f3) && !Float.isNaN(0.0F) ? Float.compare(f3, 0.0F) : -1) : 0;
        if (obj2 == 0) {
            int obj3 = f4 != 0.0F ? (!Float.isNaN(f4) && !Float.isNaN(0.0F) ? Float.compare(f4, 0.0F) : -1) : 0;
            if (obj3 == 0) {
                return new float[]{f, f2};
            }
        }

        float[] obj4 = new float[2];
        float f6 = ((FunTimeRotationDriver)obj).ratio1147;
        float f7 = ShardRotationSampler.quantize(f3 + f6, f5);
        float f8 = f + f7;
        obj4[0] = f8;
        float f9 = ((FunTimeRotationDriver)obj).ratio1148;
        float f10 = ShardRotationSampler.quantize(f4 + f9, f5);
        float f11 = f2 + f10;
        float f12 = -90.0F;
        float f13 = calcScalar38(f11, f12, 90.0F);
        obj4[1] = f13;
        return obj4;
    }

    public static final class Hand {
        public final float ratio1082;
        public final float ratio1083;
        public final float ratio1084;
        public final float ratio1085;
        public final float ratio1086;
        public final float ratio1087;
        public final float ratio1088;
        public final float ratio1089;
        public final float ratio1090;
        public final float ratio1091;
        public final float ratio1092;
        public final float ratio1093;
        public final float ratio1094;
        public final float ratio1095;
        public final float ratio1096;
        public final float ratio1097;
        public final float ratio1098;
        public final float ratio1099;
        public final float ratio1100;
        public final float ratio1101;
        public final float ratio1102;
        public final float ratio1103;
        public final float ratio1104;
        public final float ratio1105;
        public final float ratio1106;
        public final float ratio1107;
        public final float ratio1108;
        public final float ratio1109;
        public final float ratio1110;
        public final float ratio1111;
        public final float ratio1112;
        public final float ratio1113;
        public final float ratio1114;
        public final float ratio1115;
        public final float ratio1116;
        public final float ratio1117;
        public final float ratio1118;
        public final float ratio1119;

        public Hand(Random rng) {
            this.ratio1082 = FunTimeRotationDriver.readValue604(rng, 0.1F, 0.8F);
            this.ratio1083 = FunTimeRotationDriver.readValue604(rng, 0.0F, 0.6F);
            this.ratio1084 = FunTimeRotationDriver.readValue604(rng, 0.2F, 0.6F);
            this.ratio1085 = FunTimeRotationDriver.readValue604(rng, 0.7F, 0.95F);
            this.ratio1086 = FunTimeRotationDriver.readValue604(rng, 0.45F, 0.7F);
            this.ratio1087 = FunTimeRotationDriver.readValue604(rng, 0.15F, 0.4F);
            this.ratio1088 = FunTimeRotationDriver.readValue604(rng, 0.0F, 0.03F);
            this.ratio1089 = FunTimeRotationDriver.readValue604(rng, 0.06F, 0.12F);
            this.ratio1090 = FunTimeRotationDriver.readValue604(rng, 0.08F, 0.14F);
            this.ratio1091 = FunTimeRotationDriver.readValue604(rng, 0.14F, 0.22F);
            this.ratio1092 = FunTimeRotationDriver.readValue604(rng, 0.25F, 0.5F);
            this.ratio1093 = FunTimeRotationDriver.readValue604(rng, 0.25F, 0.45F);
            this.ratio1094 = FunTimeRotationDriver.readValue604(rng, 0.8F, 1.3F);
            this.ratio1095 = FunTimeRotationDriver.readValue604(rng, 0.6F, 1.0F);
            this.ratio1096 = FunTimeRotationDriver.readValue604(rng, 0.3F, 0.5F);
            this.ratio1097 = FunTimeRotationDriver.readValue604(rng, 0.5F, 0.8F);
            this.ratio1098 = FunTimeRotationDriver.readValue604(rng, 0.6F, 0.85F);
            this.ratio1099 = FunTimeRotationDriver.readValue604(rng, 0.06F, 0.12F);
            this.ratio1100 = FunTimeRotationDriver.readValue604(rng, 0.8F, 2.0F);
            this.ratio1101 = FunTimeRotationDriver.readValue604(rng, 0.82F, 0.92F);
            this.ratio1102 = FunTimeRotationDriver.readValue604(rng, 0.08F, 0.2F);
            this.ratio1103 = FunTimeRotationDriver.readValue604(rng, 0.35F, 0.75F);
            this.ratio1104 = FunTimeRotationDriver.readValue604(rng, 0.25F, 0.5F);
            this.ratio1105 = FunTimeRotationDriver.readValue604(rng, 8.0F, 18.0F);
            this.ratio1106 = FunTimeRotationDriver.readValue604(rng, 0.3F, 0.5F);
            this.ratio1107 = FunTimeRotationDriver.readValue604(rng, 0.38F, 0.62F);
            this.ratio1108 = FunTimeRotationDriver.readValue604(rng, 2.5F, 3.5F);
            this.ratio1109 = FunTimeRotationDriver.readValue604(rng, 0.9F, 1.5F);
            this.ratio1110 = FunTimeRotationDriver.readValue604(rng, 0.82F, 0.95F);
            this.ratio1111 = FunTimeRotationDriver.readValue604(rng, 0.1F, 0.25F);
            this.ratio1112 = FunTimeRotationDriver.readValue604(rng, 2.0F, 5.0F);
            this.ratio1113 = FunTimeRotationDriver.readValue604(rng, 0.45F, 0.75F);
            this.ratio1114 = FunTimeRotationDriver.readValue604(rng, 0.004F, 0.012F);
            this.ratio1115 = FunTimeRotationDriver.readValue604(rng, 0.04F, 0.09F);
            this.ratio1116 = FunTimeRotationDriver.readValue604(rng, 1.5F, 2.5F);
            this.ratio1117 = FunTimeRotationDriver.readValue604(rng, 4.0F, 6.0F);
            this.ratio1118 = FunTimeRotationDriver.readValue604(rng, 0.03F, 0.08F);
            this.ratio1119 = FunTimeRotationDriver.readValue604(rng, 3.0F, 6.0F);
        }
    }

    public enum Miss {
        NONE,
        FLOOR,
        SIDE,
        HIGH;

        public static Object resolveObject461(Object obj) {
            Enum obj2 = Enum.valueOf(FunTimeRotationDriver.Miss.class, (String)obj);
            return (FunTimeRotationDriver.Miss)obj2;
        }

        public static Object resolveObject544() {
            return (FunTimeRotationDriver.Miss[])values().clone();
        }

        public static Object resolveObject569() {
            FunTimeRotationDriver.Miss[] obj = new FunTimeRotationDriver.Miss[4];
            FunTimeRotationDriver.Miss none = NONE;
            obj[0] = none;
            FunTimeRotationDriver.Miss floor = FLOOR;
            obj[1] = floor;
            FunTimeRotationDriver.Miss side = SIDE;
            obj[2] = side;
            FunTimeRotationDriver.Miss high = HIGH;
            obj[3] = high;
            return obj;
        }
    }
}
