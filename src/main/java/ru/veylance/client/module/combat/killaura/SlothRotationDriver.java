package ru.veylance.client.module.combat.killaura;

import java.lang.reflect.Array;
import java.util.Random;

public final class SlothRotationDriver {
    public static final int count570 = 20;
    private static final float ratio1215 = 45.0F;
    private static final double coord142 = 3.0;
    private static final double coord143 = 1.2;
    private static final float ratio1216 = 1.875F;
    private static final float ratio1217 = 1.5F;
    private static final float ratio1218 = 0.55F;
    private static final float ratio1219 = 0.05F;
    private static final int count571 = 16;
    private static final int count572 = 60;
    private final Random random;
    private final SlothRotationDriver.Hand hand;
    private final SlothRotationDriver.Submove[] submoves;
    private final float[] rotation;
    private double coord144;
    private double coord145;
    private double coord146;
    private double coord147;
    private double coord148;
    private float ratio1220;
    private float ratio1221;
    private float ratio1222;
    private float ratio1223;
    private float ratio1224;
    private float ratio1225;
    private float ratio1226;
    private float ratio1227;
    private float ratio1228;
    private float ratio1229;
    private float ratio1230;
    private float ratio1231;
    private float ratio1232;
    private float ratio1233;
    private double coord149;
    private double coord150;
    private float ratio1234;
    private float ratio1235;
    private float ratio1236;
    private float ratio1237;
    private float ratio1238;
    private float ratio1239;
    private float ratio1240;
    private double coord151;
    private double coord152;
    private double coord153;
    private boolean enabled202;
    private boolean enabled203;
    private float ratio1241;
    private int count573;
    private float ratio1242;
    private float ratio1243;
    private float ratio1244;
    private float ratio1245;
    private float ratio1246;
    private float ratio1247;
    private final float[] ratioArray79;
    private final float[] ratioArray80;
    private final float[] ratioArray81;
    private final float[] ratioArray82;
    private final float[] ratioArray83;
    private final float[] ratioArray84;
    private final float[] ratioArray85;
    private final float[] ratioArray86;
    private final double[] coordArray5;
    private final double[] coordArray6;
    private final double[] coordArray7;
    private int count574;
    private int count575;
    private float ratio1248;
    private float ratio1249;
    private float ratio1250;
    private float ratio1251;
    private float ratio1252;
    private float ratio1253;
    private float ratio1254;
    private float ratio1255;

    public SlothRotationDriver(Random rng) {
        SlothRotationDriver.Submove[] submoves = new SlothRotationDriver.Submove[4];
        SlothRotationDriver.Submove submove = new SlothRotationDriver.Submove();
        submoves[0] = submove;
        SlothRotationDriver.Submove submove2 = new SlothRotationDriver.Submove();
        submoves[1] = submove2;
        SlothRotationDriver.Submove submove3 = new SlothRotationDriver.Submove();
        submoves[2] = submove3;
        SlothRotationDriver.Submove submove4 = new SlothRotationDriver.Submove();
        submoves[3] = submove4;
        this.submoves = submoves;
        this.rotation = new float[2];
        this.ratio1220 = 1.0F;
        this.ratio1221 = 1.0F;
        this.coord149 = Double.longBitsToDouble(9221120237041090560L);
        this.ratio1240 = 1.0F;
        this.coord153 = 0.15;
        this.ratio1246 = 5.0F;
        this.ratio1247 = 10.0F;
        this.ratioArray79 = new float[16];
        this.ratioArray80 = new float[16];
        this.ratioArray81 = new float[16];
        this.ratioArray82 = new float[16];
        this.ratioArray83 = new float[16];
        this.ratioArray84 = new float[16];
        this.ratioArray85 = new float[16];
        this.ratioArray86 = new float[16];
        this.coordArray5 = new double[16];
        this.coordArray6 = new double[16];
        this.coordArray7 = new double[16];
        this.random = rng;
        this.hand = new SlothRotationDriver.Hand(rng);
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

    public float[] step(float f, float f2, double[] doubles, double d, double d2, int i, double d3) {
        return (float[])stepImpl(this, f, f2, doubles, d, d2, i, d3);
    }

    public static boolean rayHits(double[] bounds, float yaw, float pitch, double range) {
        return rayHitsImpl(bounds, yaw, pitch, range);
    }

    public static double distance(double[] bounds) {
        return distanceImpl(bounds);
    }

    public static float pitchTo(double vertical, double horizontal) {
        return pitchToImpl(vertical, horizontal);
    }

    public static float wrap(float degrees) {
        return wrapImpl(degrees);
    }

    public static float minimumJerk(float progress) {
        float obj = progress * progress * progress;
        float f = -15.0F;
        float f2 = 6.0F * progress;
        float f3 = f + f2;
        float f4 = progress * f3;
        float f5 = 10.0F + f4;
        return obj * f5;
        }

    private static float range(Random random, float minimum, float maximum) {
        return rangeImpl(random, minimum, maximum);
    }

    public static float readValue(Random rng, float f, float f2) {
        return range(rng, f, f2);
    }

    public static double distanceImpl(Object bounds) {
        double obj = Math.max(((double[])bounds)[0], 0.0);
        double d = -((double[])bounds)[3];
        double d2 = Math.max(obj, d);
        double d3 = Math.max(((double[])bounds)[1], 0.0);
        double d4 = -((double[])bounds)[4];
        double d5 = Math.max(d3, d4);
        double d6 = Math.max(((double[])bounds)[2], 0.0);
        double d7 = -((double[])bounds)[5];
        double d8 = Math.max(d6, d7);
        double d9 = d2 * d2;
        double d10 = d5 * d5;
        double d11 = d9 + d10;
        double d12 = d8 * d8;
        return Math.sqrt(d11 + d12);
    }

    public static void onAttackImpl(Object instance) {
        int obj = calcNum21(instance);
        ((SlothRotationDriver)instance).count573 = obj;
        float f = ((SlothRotationDriver)instance).random.nextFloat();
        int i = f != 0.55F ? (!Float.isNaN(f) && !Float.isNaN(0.55F) ? Float.compare(f, 0.55F) : 1) : 0;
        if (i < 0) {
            execStep418(instance);
        }
    }

    public static float pitchToImpl(double vertical, double horizontal) {
        return (float)(-Math.toDegrees(Math.atan2(vertical, horizontal)));
    }

    public static float rangeImpl(Object obj, float minimum, float maximum) {
        float obj2 = ((Random)obj).nextFloat();
        float f = maximum - minimum;
        float f2 = obj2 * f;
        return minimum + f2;
    }

    public static boolean rayHitsImpl(Object bounds, float yaw, float pitch, double d) {
        Object obj = bounds;
        double d2 = d;
        double d3 = ((double[])bounds)[0];
        int i = d3 != 0.0 ? (!Double.isNaN(d3) && !Double.isNaN(0.0) ? Double.compare(d3, 0.0) : 1) : 0;
        if (i <= 0) {
            double obj2 = ((double[])bounds)[3];
            int i2 = 0.0 != obj2 ? (!Double.isNaN(0.0) && !Double.isNaN(obj2) ? Double.compare(0.0, obj2) : 1) : 0;
            if (i2 < 0) {
                double obj3 = ((double[])bounds)[1];
                int i3 = obj3 != 0.0 ? (!Double.isNaN(obj3) && !Double.isNaN(0.0) ? Double.compare(obj3, 0.0) : 1) : 0;
                if (i3 <= 0) {
                    double obj4 = ((double[])bounds)[4];
                    int i4 = 0.0 != obj4 ? (!Double.isNaN(0.0) && !Double.isNaN(obj4) ? Double.compare(0.0, obj4) : 1) : 0;
                    if (i4 < 0) {
                        double obj5 = ((double[])bounds)[2];
                        int i5 = obj5 != 0.0 ? (!Double.isNaN(obj5) && !Double.isNaN(0.0) ? Double.compare(obj5, 0.0) : 1) : 0;
                        if (i5 <= 0) {
                            double obj6 = ((double[])bounds)[5];
                            int i6 = 0.0 != obj6 ? (!Double.isNaN(0.0) && !Double.isNaN(obj6) ? Double.compare(0.0, obj6) : 1) : 0;
                            if (i6 < 0) {
                                return true;
                            }
                        }
                    }
                }
            }
        }

        double obj7 = Math.toRadians(yaw);
        double d4 = Math.toRadians(pitch);
        double[] doubles = new double[3];
        double d5 = -Math.sin(obj7);
        double d6 = Math.cos(d4);
        double d7 = d5 * d6;
        doubles[0] = d7;
        double d8 = -Math.sin(d4);
        doubles[1] = d8;
        double d9 = Math.cos(obj7);
        double d10 = Math.cos(d4);
        double d11 = d9 * d10;
        doubles[2] = d11;
        double d12 = 0.0;
        int i7 = 0;

        while (true) {
            if (i7 >= 3) {
                return true;
            }

            double obj8 = Math.abs(doubles[i7]);
            int i8 = obj8 != 1.0E-9 ? (!Double.isNaN(obj8) && !Double.isNaN(1.0E-9) ? Double.compare(obj8, 1.0E-9) : 1) : 0;
            if (i8 < 0) {
                double obj9 = ((double[])obj)[i7];
                int i9 = 0.0 != obj9 ? (!Double.isNaN(0.0) && !Double.isNaN(obj9) ? Double.compare(0.0, obj9) : 1) : 0;
                if (i9 < 0) {
                    break;
                }

                int obj10 = i7 + 3;
                double d13 = ((double[])obj)[obj10];
                int i10 = 0.0 != d13 ? (!Double.isNaN(0.0) && !Double.isNaN(d13) ? Double.compare(0.0, d13) : -1) : 0;
                if (i10 > 0) {
                    break;
                }
            } else {
                double obj11 = ((double[])obj)[i7];
                double d14 = doubles[i7];
                double d15 = obj11 / d14;
                int i11 = i7 + 3;
                double d16 = ((double[])obj)[i11];
                double d17 = doubles[i7];
                double d18 = d16 / d17;
                double d19 = Math.min(d15, d18);
                d12 = Math.max(d12, d19);
                double d20 = Math.max(d15, d18);
                d2 = Math.min(d2, d20);
                int i12 = d12 != d2 ? (!Double.isNaN(d12) && !Double.isNaN(d2) ? Double.compare(d12, d2) : -1) : 0;
                if (i12 > 0) {
                    return false;
                }
            }

            i7++;
        }

        return false;
    }

    public static void resetImpl(Object instance, float yaw, float pitch) {
        SlothRotationDriver.Submove[] submoves = ((SlothRotationDriver)instance).submoves;
        int length = Array.getLength(submoves);

        for (int i = 0; i < length; i++) {
            Object obj = submoves[i];
            ((SlothRotationDriver.Submove)obj).enabled200 = false;
        }

        ((SlothRotationDriver)instance).coord144 = 0.0;
        float f = (float)Math.exp(((SlothRotationDriver)instance).random.nextGaussian() * 0.1);
        ((SlothRotationDriver)instance).ratio1220 = f;
        ((SlothRotationDriver)instance).ratio1221 = 1.0F;
        double d = ((SlothRotationDriver)instance).random.nextDouble();
        ((SlothRotationDriver)instance).coord151 = d;
        double d2 = ((SlothRotationDriver)instance).random.nextDouble();
        ((SlothRotationDriver)instance).coord152 = d2;
        float f2 = calcScalar133(yaw);
        ((SlothRotationDriver)instance).ratio1222 = f2;
        float f3 = calcScalar133(pitch);
        ((SlothRotationDriver)instance).ratio1223 = f3;
        ((SlothRotationDriver)instance).ratio1225 = 0.0F;
        ((SlothRotationDriver)instance).ratio1224 = 0.0F;
        float f4 = ((SlothRotationDriver)instance).ratio1222;
        ((SlothRotationDriver)instance).ratio1232 = f4;
        ((SlothRotationDriver)instance).ratio1226 = f4;
        float f5 = ((SlothRotationDriver)instance).ratio1223;
        ((SlothRotationDriver)instance).ratio1233 = f5;
        ((SlothRotationDriver)instance).ratio1227 = f5;
        double d3 = Double.longBitsToDouble(9221120237041090560L);
        ((SlothRotationDriver)instance).coord149 = d3;
        ((SlothRotationDriver)instance).ratio1235 = 0.0F;
        ((SlothRotationDriver)instance).ratio1234 = 0.0F;
        ((SlothRotationDriver)instance).ratio1231 = 0.0F;
        ((SlothRotationDriver)instance).ratio1230 = 0.0F;
        ((SlothRotationDriver)instance).ratio1239 = 0.0F;
        ((SlothRotationDriver)instance).ratio1238 = 0.0F;
        ((SlothRotationDriver)instance).ratio1237 = 0.0F;
        ((SlothRotationDriver)instance).ratio1236 = 0.0F;
        ((SlothRotationDriver)instance).ratio1240 = 1.0F;
        ((SlothRotationDriver)instance).count575 = 0;
        ((SlothRotationDriver)instance).ratio1248 = 0.0F;
        execStep418(instance);
        float f6 = ((SlothRotationDriver)instance).ratio1244;
        ((SlothRotationDriver)instance).ratio1242 = f6;
        float f7 = ((SlothRotationDriver)instance).ratio1245;
        ((SlothRotationDriver)instance).ratio1243 = f7;
        ((SlothRotationDriver)instance).enabled202 = false;
        int i2 = calcNum21(instance);
        ((SlothRotationDriver)instance).count573 = i2;
        double d4 = ((SlothRotationDriver)instance).coord144;
        float f8 = ((SlothRotationDriver)instance).ratio1222;
        float f9 = ((SlothRotationDriver)instance).ratio1223;
        float f10 = calcScalar113(f8, f9);
        int i3 = f10 != 0.05F ? (!Float.isNaN(f10) && !Float.isNaN(0.05F) ? Float.compare(f10, 0.05F) : -1) : 0;
        double d5;
        if (i3 > 0) {
            d5 = rangeImpl(((SlothRotationDriver)instance).random, 0.5F, 1.5F);
        } else {
            d5 = calcScalar67(instance);
        }

        double obj2 = d4 + d5;
        ((SlothRotationDriver)instance).coord146 = obj2;
        double d6 = ((SlothRotationDriver)instance).coord146;
        ((SlothRotationDriver)instance).coord145 = d6;
        ((SlothRotationDriver)instance).coord148 = 0.0;
        ((SlothRotationDriver)instance).coord147 = 0.0;

    }

    public static void retargetImpl(Object instance) {
        ((SlothRotationDriver)instance).count575 = 0;
        ((SlothRotationDriver)instance).ratio1248 = 0.0F;
        execStep418(instance);
        ((SlothRotationDriver)instance).enabled202 = false;
        double d = ((SlothRotationDriver)instance).coord146;
        double d2 = ((SlothRotationDriver)instance).coord144;
        double d3 = calcScalar67(instance) * 0.6;
        double d4 = d2 + d3;
        double d5 = Math.max(d, d4);
        ((SlothRotationDriver)instance).coord146 = d5;
        double d6 = ((SlothRotationDriver)instance).coord145;
        double d7 = ((SlothRotationDriver)instance).coord146;
        double d8 = Math.max(d6, d7);
        ((SlothRotationDriver)instance).coord145 = d8;
    }

    public static Object stepImpl(Object instance, float f, float f2, Object obj, double d, double d2, int i, double d3) {
        Object obj2 = instance;
        float f3 = f;
        float f4 = f2;
        int i2 = i;
        int i3 = d != 0.0 ? (!Double.isNaN(d) && !Double.isNaN(0.0) ? Double.compare(d, 0.0) : -1) : 0;
        if (i3 > 0 && Double.isFinite(d)) {
            double obj4;
            float f5;
            float f6;
            float f8;
            float f10;
            double d14;
            double d15;
            boolean flag4;
            label62: {
                double obj3 = d * 0.15;
                ((SlothRotationDriver)instance).coord153 = obj3;
                double d4 = ((double[])obj)[0];
                double d5 = ((double[])obj)[3];
                double d6 = (d4 + d5) * 0.5;
                double d7 = ((double[])obj)[2];
                double d8 = ((double[])obj)[5];
                double d9 = (d7 + d8) * 0.5;
                obj4 = Math.max(Math.hypot(d6, d9), 0.05);
                f5 = (float)Math.toDegrees(Math.atan2(d9, d6)) - 90.0F;
                float pitchToResult = pitchToImpl(((double[])obj)[4], obj4);
                float pitchToResult2 = pitchToImpl(((double[])obj)[1], obj4);
                f6 = (pitchToResult + pitchToResult2) * 0.5F;
                double d10 = ((double[])obj)[3];
                double d11 = ((double[])obj)[0];
                float f7 = (float)Math.toDegrees(Math.atan2((d10 - d11) * 0.5, obj4));
                f8 = Math.max(0.2F, f7);
                float f9 = (pitchToResult2 - pitchToResult) * 0.5F;
                f10 = Math.max(0.2F, f9);
                ((SlothRotationDriver)instance).ratio1246 = f8;
                ((SlothRotationDriver)instance).ratio1247 = f10;
                double d12 = ((double[])obj)[1];
                double d13 = ((double[])obj)[4];
                execStep814(instance, f, f2, f5, f6, f8, f10, d12, d13, obj4);
                execStep508(instance, i);
                d14 = ((SlothRotationDriver)instance).coord144;
                d15 = ((SlothRotationDriver)instance).coord144 + 1.0;
                boolean flag = ((SlothRotationDriver)instance).enabled202;
                double d16 = distanceImpl(obj) + 1.0;
                double d17 = Math.max(d3, d16);
                boolean rayHitsResult = rayHitsImpl(obj, f, f2, d17);
                boolean flag2 = flag | rayHitsResult;
                ((SlothRotationDriver)instance).enabled202 = flag2;
                double distanceResult = distanceImpl(obj);
                double d18 = d3 + 0.3;
                int i4 = distanceResult != d18
                    ? (!Double.isNaN(distanceResult) && !Double.isNaN(d18) ? Double.compare(distanceResult, d18) : -1)
                    : 0;
                boolean flag3 = i4 > 0;
                ((SlothRotationDriver)instance).enabled203 = flag3;
                float f11 = calcScalar129((float)(distanceResult - 1.8) / 1.5F, 0.0F, 1.0F);
                ((SlothRotationDriver)instance).ratio1241 = f11;
                if (((SlothRotationDriver)instance).enabled202) {
                    int obj5 = ((SlothRotationDriver)instance).count573;
                    if (i > obj5) {
                        flag4 = false;
                        break label62;
                    }
                }

                flag4 = true;
            }

            execStep845(instance, flag4);
            execStep548(instance, f, f2);
            int i5 = 0;

            while (true) {
                double obj6 = ((SlothRotationDriver)obj2).coord145;
                int i6 = obj6 != d15 ? (!Double.isNaN(obj6) && !Double.isNaN(d15) ? Double.compare(obj6, d15) : 1) : 0;
                if (i6 >= 0 || i5 >= 3) {
                    if (i2 <= 1) {
                        float obj8 = ((SlothRotationDriver)obj2).ratio1242 * f8;
                        float f12 = f5 + obj8;
                        double d19 = ((double[])obj)[1];
                        double d20 = ((SlothRotationDriver)obj2).ratio1243;
                        double d21 = ((double[])obj)[4];
                        double d22 = ((double[])obj)[1];
                        double d23 = d21 - d22;
                        double d24 = d20 * d23;
                        float pitchToResult3 = pitchToImpl(d19 + d24, obj4);
                        float f13 = -90.0F;
                        float f14 = calcScalar129(pitchToResult3, f13, 90.0F);
                        execStep693(obj2, d14, i2, f3, f4, obj, d3, f5, f6, f8, f10, f12, f14);
                    }

                    Object obj9 = resolveObject655(obj2, f3, f4, d, d2, d14);
                    ((SlothRotationDriver)obj2).coord144 = d15;
                    return obj9;
                }

                double obj7 = Math.max(((SlothRotationDriver)obj2).coord145, d14);
                execStep196(obj2, obj7, f3, f4, i2, flag4);
                i5++;
            }
        } else {
            return new float[]{f, f2};
        }
    }

    public static float wrapImpl(float degrees) {
        float obj = degrees % 360.0F;
        int i = obj != 180.0F ? (!Float.isNaN(obj) && !Float.isNaN(180.0F) ? Float.compare(obj, 180.0F) : -1) : 0;
        if (i >= 0) {
            obj -= 360.0F;
        }

        float obj2 = -180.0F;
        int i2 = obj != obj2 ? (!Float.isNaN(obj) && !Float.isNaN(obj2) ? Float.compare(obj, obj2) : 1) : 0;
        if (i2 < 0) {
            obj += 360.0F;
        }

        return obj;
    }

    public static int calcNum21(Object obj) {
        float obj2 = ((SlothRotationDriver)obj).hand.ratio1209;
        float f = (float)((SlothRotationDriver)obj).random.nextGaussian() * 0.8F;
        return Math.round(calcScalar129(obj2 + f, 2.0F, 6.0F));
    }

    public static void execStep196(Object obj, double d, float f, float f2, int i, boolean flag) {
        Object obj2 = obj;
        double d2 = d;
        boolean flag2 = flag;
        if (((SlothRotationDriver)obj).count575 != 0) {
            double obj3 = ((SlothRotationDriver)obj).coord146;
            int i2 = d != obj3 ? (!Double.isNaN(d) && !Double.isNaN(obj3) ? Double.compare(d, obj3) : 1) : 0;
            if (i2 >= 0) {
                float obj5 = ((SlothRotationDriver)obj).ratio1234;
                float f3 = f + obj5;
                double d5 = ((SlothRotationDriver)obj).coord144;
                double d6 = d - d5;
                float f4 = calcScalar75(obj, d6);
                float f5 = f3 + f4;
                float f6 = ((SlothRotationDriver)obj).ratio1235;
                float f7 = f2 + f6;
                double d7 = ((SlothRotationDriver)obj).coord144;
                double d8 = d - d7;
                float f8 = calcScalar94(obj, d8);
                float f9 = f7 + f8;
                float f10 = 0.0F;
                float f11 = 0.0F;
                SlothRotationDriver.Submove[] submoves = ((SlothRotationDriver)obj).submoves;
                int length = Array.getLength(submoves);

                for (int i3 = 0; i3 < length; i3++) {
                    Object obj6 = submoves[i3];
                    if (((SlothRotationDriver.Submove)obj6).enabled200) {
                        float[] rotation = ((SlothRotationDriver)obj2).rotation;
                        SlothRotationDriver.Submove.positionImpl(obj6, d2, rotation);
                        float f12 = ((SlothRotationDriver)obj2).rotation[0];
                        float f13 = ((SlothRotationDriver.Submove)obj6).ratio1213;
                        float f14 = f12 - f13;
                        f5 += f14;
                        float f15 = ((SlothRotationDriver)obj2).rotation[1];
                        float f16 = ((SlothRotationDriver.Submove)obj6).ratio1214;
                        float f17 = f15 - f16;
                        f9 += f17;
                        float yawDelta = ((SlothRotationDriver.Submove)obj6).yawDelta;
                        float f18 = ((SlothRotationDriver)obj2).rotation[0];
                        float f19 = yawDelta - f18;
                        f10 += f19;
                        float pitchDelta = ((SlothRotationDriver.Submove)obj6).pitchDelta;
                        float f20 = ((SlothRotationDriver)obj2).rotation[1];
                        float f21 = pitchDelta - f20;
                        f11 += f21;
                    }
                }

                double obj7 = ((SlothRotationDriver)obj2).coord144 - d2;
                double d9 = ((SlothRotationDriver)obj2).hand.ratio1166;
                double d10 = obj7 + d9;
                execStep604(obj2, d10);
                double d11 = ((SlothRotationDriver)obj2).hand.ratio1167;
                double d12 = obj7 + d11;
                float f22 = calcScalar55(obj2, d12);
                float f23 = ((SlothRotationDriver)obj2).ratio1254;
                float f24 = ((SlothRotationDriver)obj2).hand.ratio1170;
                float f25 = ((SlothRotationDriver)obj2).ratio1254;
                float wrapResult = wrapImpl(f5 - f25);
                float f26 = f24 * wrapResult;
                float f27 = f23 + f26 + f10;
                float f28 = ((SlothRotationDriver)obj2).ratio1255;
                float f29 = ((SlothRotationDriver)obj2).hand.ratio1170;
                float f30 = ((SlothRotationDriver)obj2).ratio1255;
                float f31 = f9 - f30;
                float f32 = f29 * f31;
                float f33 = f28 + f32 + f11;
                float f34 = ((SlothRotationDriver)obj2).ratio1249;
                float f35 = ((SlothRotationDriver)obj2).ratio1242;
                float f36 = ((SlothRotationDriver)obj2).ratio1236;
                float f37 = f35 + f36;
                float f38 = ((SlothRotationDriver)obj2).ratio1251;
                float f39 = f37 * f38;
                float f40 = f34 + f39;
                float f41 = ((SlothRotationDriver)obj2).ratio1253;
                float f42 = ((SlothRotationDriver)obj2).ratio1237;
                float f43 = ((SlothRotationDriver)obj2).ratio1252;
                float f44 = f42 * f43;
                float f45 = f41 + f44;
                float wrapResult2 = wrapImpl(f40 - f27);
                float f46 = f45 - f33;
                float f47 = calcScalar113(wrapResult2, f46);
                double d13 = calcScalar131(obj2, f47, wrapResult2, f46);
                float f48 = ((SlothRotationDriver)obj2).random.nextFloat();
                float f49 = ((SlothRotationDriver)obj2).ratio1241;
                float f50 = ((SlothRotationDriver)obj2).hand.ratio1204;
                float f51 = ((SlothRotationDriver)obj2).hand.ratio1205 * 0.5F;
                float f52 = calcScalar26(f49, f50, f51);
                int i4 = f48 != f52 ? (!Float.isNaN(f48) && !Float.isNaN(f52) ? Float.compare(f48, f52) : 1) : 0;
                boolean flag3 = i4 < 0;
                float f53 = calcScalar113(wrapResult2, f46);
                float f54 = calcScalar139(obj2, f53, wrapResult2, f46);
                float f55 = 3.0F * f54;
                int i5 = f53 != f55 ? (!Float.isNaN(f53) && !Float.isNaN(f55) ? Float.compare(f53, f55) : -1) : 0;
                boolean flag4 = i5 > 0;
                float f56;
                if (!flag3 && !flag4) {
                    f56 = (float)d13;
                } else {
                    f56 = 0.0F;
                }

                float obj8 = ((SlothRotationDriver)obj2).ratio1250;
                float f57 = (float)(((SlothRotationDriver)obj2).hand.ratio1166 + d13);
                float f58 = obj8 * f57;
                float f59 = ((SlothRotationDriver)obj2).hand.ratio1168;
                float f60 = f58 * f59;
                float f61 = wrapResult2 + f60;
                float f62 = ((SlothRotationDriver)obj2).ratio1226 * f56;
                float f63 = f61 - f62;
                float f64 = ((SlothRotationDriver)obj2).hand.ratio1166;
                float f65 = f22 * f64;
                float f66 = ((SlothRotationDriver)obj2).hand.ratio1169;
                float f67 = f65 * f66;
                float f68 = f46 + f67;
                float f69 = ((SlothRotationDriver)obj2).ratio1227 * f56 * 0.5F;
                float f70 = f68 - f69;
                float f71 = ((SlothRotationDriver)obj2).hand.ratio1198;
                float f73;
                if (flag2) {
                    float obj9 = ((SlothRotationDriver)obj2).hand.ratio1171;
                    float f72;
                    if (i <= 1) {
                        f72 = 0.8F;
                    } else {
                        f72 = 1.0F;
                    }

                    f73 = obj9 * f72;
                } else {
                    float obj10 = ((SlothRotationDriver)obj2).hand.ratio1172;
                    boolean flag5 = ((SlothRotationDriver)obj2).enabled203;
                    float f74;
                    if (flag5) {
                        f74 = 1.6F;
                    } else {
                        f74 = 1.0F;
                    }

                    f73 = obj10 * f74;
                }

                float obj11 = f71 * f73;
                float f75 = Math.abs(f63);
                float f76 = ((SlothRotationDriver)obj2).ratio1251 * obj11;
                int i6 = f75 != f76 ? (!Float.isNaN(f75) && !Float.isNaN(f76) ? Float.compare(f75, f76) : -1) : 0;
                boolean flag6 = i6 > 0;
                float f77 = Math.abs(f70);
                float f78 = ((SlothRotationDriver)obj2).ratio1252 * obj11;
                float f79 = ((SlothRotationDriver)obj2).hand.ratio1173;
                float f80 = f78 * f79;
                int i7 = f77 != f80 ? (!Float.isNaN(f77) && !Float.isNaN(f80) ? Float.compare(f77, f80) : -1) : 0;
                boolean flag7 = i7 > 0;
                if (!flag6 && !flag7) {
                    double obj12 = calcScalar3(obj2);
                    double rangeResult = rangeImpl(((SlothRotationDriver)obj2).random, 0.5F, 1.0F);
                    double d14 = obj12 * rangeResult;
                    double d15 = Math.max(1.2, d14);
                    double d16 = d2 + d15;
                    ((SlothRotationDriver)obj2).coord145 = d16;
                    float f81 = ((SlothRotationDriver)obj2).random.nextFloat();
                    float f82 = ((SlothRotationDriver)obj2).ratio1241;
                    float f83 = ((SlothRotationDriver)obj2).hand.ratio1203;
                    float f84 = ((SlothRotationDriver)obj2).hand.ratio1205;
                    float f85 = calcScalar26(f82, f83, f84);
                    int i8 = f81 != f85 ? (!Float.isNaN(f81) && !Float.isNaN(f85) ? Float.compare(f81, f85) : 1) : 0;
                    if (i8 < 0) {
                        double obj13 = calcScalar3(obj2);
                        double rangeResult2 = rangeImpl(((SlothRotationDriver)obj2).random, 0.8F, 1.8F);
                        double d17 = obj13 * rangeResult2;
                        float f86 = ((SlothRotationDriver)obj2).ratio1241;
                        double d18 = 1.0F + f86;
                        double d19 = d17 * d18;
                        double d20 = Math.max(1.2, d19);
                        double d21 = d2 + d20;
                        ((SlothRotationDriver)obj2).coord145 = d21;
                        double d22 = ((SlothRotationDriver)obj2).coord145;
                        ((SlothRotationDriver)obj2).coord147 = d22;
                    }

                    return;
                }

                if (!flag7) {
                    float obj14 = ((SlothRotationDriver)obj2).random.nextFloat() * 0.6F;
                    f70 *= obj14;
                } else if (!flag6) {
                    float rangeResult3 = rangeImpl(((SlothRotationDriver)obj2).random, 0.2F, 0.7F);
                    f63 *= rangeResult3;
                }

                double obj15 = calcScalar109(obj2, d2, f63, f70, i, flag, false);
                if (flag3) {
                    int obj16 = obj15 != 0.0 ? (!Double.isNaN(obj15) && !Double.isNaN(0.0) ? Double.compare(obj15, 0.0) : -1) : 0;
                    if (obj16 > 0) {
                        double obj17 = d2 + obj15;
                        Random random = ((SlothRotationDriver)obj2).random;
                        float f87 = ((SlothRotationDriver)obj2).hand.ratio1206;
                        float f88 = ((SlothRotationDriver)obj2).hand.ratio1207;
                        double rangeResult4 = rangeImpl(random, f87, f88);
                        double d23 = obj17 + rangeResult4;
                        ((SlothRotationDriver)obj2).coord145 = d23;
                        double d24 = ((SlothRotationDriver)obj2).coord145;
                        ((SlothRotationDriver)obj2).coord147 = d24;
                        return;
                    }
                }

                ((SlothRotationDriver)obj2).coord147 = d2;
                if (flag4) {
                    int obj18 = obj15 != 0.0 ? (!Double.isNaN(obj15) && !Double.isNaN(0.0) ? Double.compare(obj15, 0.0) : -1) : 0;
                    if (obj18 > 0) {
                        double rangeResult5 = rangeImpl(((SlothRotationDriver)obj2).random, 0.7F, 0.9F);
                        double d25 = obj15 * rangeResult5;
                        double d26 = d2 + d25;
                        ((SlothRotationDriver)obj2).coord148 = d26;
                    }
                }

                float obj19;
                if (flag4) {
                    Random random2 = ((SlothRotationDriver)obj2).random;
                    float f89 = ((SlothRotationDriver)obj2).hand.ratio1176;
                    float f90 = ((SlothRotationDriver)obj2).hand.ratio1176 + 0.2F;
                    obj19 = rangeImpl(random2, f89, f90);
                } else {
                    Random random3 = ((SlothRotationDriver)obj2).random;
                    float f91 = ((SlothRotationDriver)obj2).hand.ratio1175;
                    float f92 = ((SlothRotationDriver)obj2).hand.ratio1175 + 0.25F;
                    obj19 = rangeImpl(random3, f91, f92);
                }

                int obj20 = obj15 != 0.0 ? (!Double.isNaN(obj15) && !Double.isNaN(0.0) ? Double.compare(obj15, 0.0) : -1) : 0;
                double d28;
                if (obj20 > 0) {
                    double obj21 = obj19;
                    double d27 = obj15 * obj21;
                    d28 = Math.max(1.2, d27);
                } else {
                    double obj22 = calcScalar3(obj2);
                    double rangeResult6 = rangeImpl(((SlothRotationDriver)obj2).random, 0.5F, 1.0F);
                    double d29 = obj22 * rangeResult6;
                    d28 = Math.max(1.2, d29);
                }

                double obj23 = d2 + d28;
                ((SlothRotationDriver)obj2).coord145 = obj23;
                return;
            }
        }

        double obj4 = d + 0.5;
        double d3 = ((SlothRotationDriver)obj).coord146;
        double d4 = Math.max(obj4, d3);
        ((SlothRotationDriver)obj).coord145 = d4;

    }

    public static void execStep418(Object obj) {
        float obj2 = (float)((SlothRotationDriver)obj).random.nextGaussian();
        float f = ((SlothRotationDriver)obj).hand.ratio1211;
        float f2 = obj2 * f * 1.6F;
        float f3 = -0.6F;
        float f4 = calcScalar129(f2, f3, 0.6F);
        ((SlothRotationDriver)obj).ratio1244 = f4;
        float f5 = ((SlothRotationDriver)obj).hand.ratio1210;
        float f6 = (float)((SlothRotationDriver)obj).random.nextGaussian() * 0.08F;
        float f7 = calcScalar129(f5 + f6, 0.3F, 0.88F);
        ((SlothRotationDriver)obj).ratio1245 = f7;
    }

    public static double calcScalar67(Object obj) {
        Object obj2 = obj;
        double d = 0.0;

        for (int i = 0; i < 3; i++) {
            double obj3 = ((SlothRotationDriver)obj2).random.nextDouble();
            double d2 = Math.log(1.0 - obj3);
            d -= d2;
        }

        double obj4 = d / 3.0 * 1.8;
        double d3 = ((SlothRotationDriver)obj2).ratio1220;
        double d4 = obj4 * d3;
        double d5 = 1.0 + d4;
        double d6 = Math.min(8.0, d5);
        return Math.max(1.2, d6);
    }

    public static void execStep508(Object obj, int i) {
        float obj2 = ((SlothRotationDriver)obj).ratio1220;
        float f = (float)((SlothRotationDriver)obj).random.nextGaussian() * 0.01F;
        float f2 = calcScalar129(obj2 + f, 0.75F, 1.35F);
        ((SlothRotationDriver)obj).ratio1220 = f2;
        float f3 = ((SlothRotationDriver)obj).ratio1221;
        float f4 = ((SlothRotationDriver)obj).ratio1221;
        float f5 = 1.0F - f4;
        float f6 = 0.05F * f5;
        float f7 = f3 + f6;
        float f8 = (float)((SlothRotationDriver)obj).random.nextGaussian() * 0.02F;
        float f9 = calcScalar129(f7 + f8, 0.75F, 1.35F);
        ((SlothRotationDriver)obj).ratio1221 = f9;
        if (i > 3) {
            float obj3 = ((SlothRotationDriver)obj).random.nextFloat();
            int i2 = obj3 != 0.012F ? (!Float.isNaN(obj3) && !Float.isNaN(0.012F) ? Float.compare(obj3, 0.012F) : 1) : 0;
            if (i2 < 0) {
                execStep418(obj);
            }
        }

        float obj4 = ((SlothRotationDriver)obj).ratio1242;
        float f10 = ((SlothRotationDriver)obj).ratio1244;
        float f11 = ((SlothRotationDriver)obj).ratio1242;
        float f12 = f10 - f11;
        float f13 = 0.08F * f12;
        float f14 = obj4 + f13;
        float f15 = (float)((SlothRotationDriver)obj).random.nextGaussian() * 0.012F;
        float f16 = f14 + f15;
        float f17 = -0.65F;
        float f18 = calcScalar129(f16, f17, 0.65F);
        ((SlothRotationDriver)obj).ratio1242 = f18;
        float f19 = ((SlothRotationDriver)obj).ratio1243;
        float f20 = ((SlothRotationDriver)obj).ratio1245;
        float f21 = ((SlothRotationDriver)obj).ratio1243;
        float f22 = f20 - f21;
        float f23 = 0.08F * f22;
        float f24 = f19 + f23;
        float f25 = (float)((SlothRotationDriver)obj).random.nextGaussian() * 0.008F;
        float f26 = calcScalar129(f24 + f25, 0.25F, 0.9F);
        ((SlothRotationDriver)obj).ratio1243 = f26;
    }

    public static void execStep548(Object obj, float f, float f2) {
        float obj2 = ((SlothRotationDriver)obj).ratio1226;
        ((SlothRotationDriver)obj).ratio1228 = obj2;
        float f3 = ((SlothRotationDriver)obj).ratio1227;
        ((SlothRotationDriver)obj).ratio1229 = f3;
        double d = ((SlothRotationDriver)obj).coord144 + 0.5;
        double d2 = ((SlothRotationDriver)obj).coord147;
        int i = d != d2 ? (!Double.isNaN(d) && !Double.isNaN(d2) ? Double.compare(d, d2) : 1) : 0;
        if (i < 0) {
            float obj3 = ((SlothRotationDriver)obj).ratio1230 * 0.3F;
            ((SlothRotationDriver)obj).ratio1230 = obj3;
            float f4 = ((SlothRotationDriver)obj).ratio1231 * 0.3F;
            ((SlothRotationDriver)obj).ratio1231 = f4;
            float f5 = ((SlothRotationDriver)obj).ratio1226;
            float f6 = ((SlothRotationDriver)obj).hand.ratio1208;
            float f7 = 1.0F - f6;
            float f8 = f5 * f7;
            ((SlothRotationDriver)obj).ratio1226 = f8;
            float f9 = ((SlothRotationDriver)obj).ratio1227;
            float f10 = ((SlothRotationDriver)obj).hand.ratio1208;
            float f11 = 1.0F - f10;
            float f12 = f9 * f11;
            ((SlothRotationDriver)obj).ratio1227 = f12;
            float f13 = ((SlothRotationDriver)obj).ratio1226;
            ((SlothRotationDriver)obj).ratio1232 = f13;
            float f14 = ((SlothRotationDriver)obj).ratio1227;
            ((SlothRotationDriver)obj).ratio1233 = f14;
            float f15 = ((SlothRotationDriver)obj).ratio1226;
            float f16 = ((SlothRotationDriver)obj).ratio1227;
            float f17 = calcScalar113(f15, f16);
            int i2 = f17 != 0.05F ? (!Float.isNaN(f17) && !Float.isNaN(0.05F) ? Float.compare(f17, 0.05F) : 1) : 0;
            if (i2 < 0) {
                ((SlothRotationDriver)obj).ratio1227 = 0.0F;
                ((SlothRotationDriver)obj).ratio1226 = 0.0F;
            }
        } else {
            float obj4 = 0.0F;
            float f18 = 0.0F;
            if (((SlothRotationDriver)obj).count575 > 0) {
                double obj5 = ((SlothRotationDriver)obj).coord144;
                double d3 = ((SlothRotationDriver)obj).coord146;
                int i3 = obj5 != d3 ? (!Double.isNaN(obj5) && !Double.isNaN(d3) ? Double.compare(obj5, d3) : -1) : 0;
                if (i3 >= 0) {
                    double obj6 = ((SlothRotationDriver)obj).coord144 + 0.5;
                    double d4 = ((SlothRotationDriver)obj).coord148;
                    int i4 = obj6 != d4 ? (!Double.isNaN(obj6) && !Double.isNaN(d4) ? Double.compare(obj6, d4) : -1) : 0;
                    if (i4 >= 0) {
                        double obj7 = ((SlothRotationDriver)obj).hand.ratio1166;
                        execStep604(obj, obj7);
                        float f19 = ((SlothRotationDriver)obj).hand.ratio1193;
                        float f20 = ((SlothRotationDriver)obj).ratio1250;
                        float f21 = f19 * f20;
                        float f22 = ((SlothRotationDriver)obj).hand.ratio1194;
                        double d5 = ((SlothRotationDriver)obj).hand.ratio1167;
                        float f23 = calcScalar55(obj, d5);
                        float f24 = f22 * f23;
                        float f25 = 0.0F;
                        float f26 = 0.0F;
                        SlothRotationDriver.Submove[] submoves = ((SlothRotationDriver)obj).submoves;
                        int length = Array.getLength(submoves);

                        for (int i5 = 0; i5 < length; i5++) {
                            Object obj8 = submoves[i5];
                            if (((SlothRotationDriver.Submove)obj8).enabled200) {
                                float yawDelta = ((SlothRotationDriver.Submove)obj8).yawDelta;
                                float f27 = ((SlothRotationDriver.Submove)obj8).ratio1213;
                                float f28 = yawDelta - f27;
                                f25 += f28;
                                float pitchDelta = ((SlothRotationDriver.Submove)obj8).pitchDelta;
                                float f29 = ((SlothRotationDriver.Submove)obj8).ratio1214;
                                float f30 = pitchDelta - f29;
                                f26 += f30;
                            }
                        }

                        float obj9 = ((SlothRotationDriver)obj).ratio1254;
                        float f31 = ((SlothRotationDriver)obj).hand.ratio1170;
                        float f32 = ((SlothRotationDriver)obj).ratio1234;
                        float f33 = f + f32;
                        float f34 = ((SlothRotationDriver)obj).ratio1254;
                        float wrapResult = wrapImpl(f33 - f34);
                        float f35 = f31 * wrapResult;
                        float f36 = obj9 + f35 + f25;
                        float f37 = ((SlothRotationDriver)obj).ratio1255;
                        float f38 = ((SlothRotationDriver)obj).hand.ratio1170;
                        float f39 = ((SlothRotationDriver)obj).ratio1235;
                        float f40 = f2 + f39;
                        float f41 = ((SlothRotationDriver)obj).ratio1255;
                        float f42 = f40 - f41;
                        float f43 = f38 * f42;
                        float f44 = f37 + f43 + f26;
                        float f45 = ((SlothRotationDriver)obj).ratio1251;
                        float f46 = ((SlothRotationDriver)obj).hand.ratio1197;
                        float f47 = f45 * f46;
                        float f48 = ((SlothRotationDriver)obj).ratio1252;
                        float f49 = ((SlothRotationDriver)obj).hand.ratio1197;
                        float f50 = f48 * f49;
                        float f51 = ((SlothRotationDriver)obj).ratio1249;
                        float f52 = ((SlothRotationDriver)obj).ratio1242;
                        float f53 = ((SlothRotationDriver)obj).ratio1236;
                        float f54 = f52 + f53;
                        float f55 = ((SlothRotationDriver)obj).ratio1251;
                        float f56 = f54 * f55;
                        float wrapResult2 = wrapImpl(f51 + f56 - f36);
                        float f57 = ((SlothRotationDriver)obj).ratio1253;
                        float f58 = ((SlothRotationDriver)obj).ratio1237;
                        float f59 = ((SlothRotationDriver)obj).ratio1252;
                        float f60 = f58 * f59;
                        float f61 = f57 + f60 - f44;
                        float f62 = ((SlothRotationDriver)obj).hand.ratio1195;
                        float f63 = -f47;
                        float f64 = calcScalar129(wrapResult2, f63, f47);
                        float f65 = f62 * f64;
                        obj4 = f21 + f65;
                        float f66 = ((SlothRotationDriver)obj).hand.ratio1195;
                        float f67 = ((SlothRotationDriver)obj).hand.ratio1196;
                        float f68 = f66 * f67;
                        float f69 = -f50;
                        float f70 = calcScalar129(f61, f69, f50);
                        float f71 = f68 * f70;
                        f18 = f24 + f71;
                    }
                }
            }

            float obj10 = ((SlothRotationDriver)obj).hand.ratio1202;
            float f72 = obj10 * obj10;
            float f73 = (float)Math.sqrt(1.0F - f72);
            float f74 = ((SlothRotationDriver)obj).ratio1230;
            float f75 = obj10 * f74;
            float f76 = (float)((SlothRotationDriver)obj).random.nextGaussian();
            float f77 = f73 * f76;
            float f78 = ((SlothRotationDriver)obj).hand.ratio1201;
            float f79 = f77 * f78;
            float f80 = ((SlothRotationDriver)obj).ratio1221;
            float f81 = f79 * f80;
            float f82 = f75 + f81;
            ((SlothRotationDriver)obj).ratio1230 = f82;
            float f83 = ((SlothRotationDriver)obj).ratio1231;
            float f84 = obj10 * f83;
            float f85 = (float)((SlothRotationDriver)obj).random.nextGaussian();
            float f86 = f73 * f85;
            float f87 = ((SlothRotationDriver)obj).hand.ratio1201;
            float f88 = f86 * f87 * 0.5F;
            float f89 = ((SlothRotationDriver)obj).ratio1221;
            float f90 = f88 * f89;
            float f91 = f84 + f90;
            ((SlothRotationDriver)obj).ratio1231 = f91;
            float f92 = ((SlothRotationDriver)obj).ratio1232;
            float f93 = ((SlothRotationDriver)obj).ratio1230;
            float f94 = obj4 + f93;
            float f95 = ((SlothRotationDriver)obj).ratio1232;
            float f96 = f94 - f95;
            float f97 = ((SlothRotationDriver)obj).hand.ratio1199;
            float f98 = f96 * f97;
            float f99 = f92 + f98;
            ((SlothRotationDriver)obj).ratio1232 = f99;
            float f100 = ((SlothRotationDriver)obj).ratio1233;
            float f101 = ((SlothRotationDriver)obj).ratio1231;
            float f102 = f18 + f101;
            float f103 = ((SlothRotationDriver)obj).ratio1233;
            float f104 = f102 - f103;
            float f105 = ((SlothRotationDriver)obj).hand.ratio1200;
            float f106 = f104 * f105;
            float f107 = f100 + f106;
            ((SlothRotationDriver)obj).ratio1233 = f107;
            float f108 = ((SlothRotationDriver)obj).ratio1226;
            float f109 = ((SlothRotationDriver)obj).ratio1232;
            float f110 = ((SlothRotationDriver)obj).ratio1226;
            float f111 = f109 - f110;
            float f112 = ((SlothRotationDriver)obj).hand.ratio1199;
            float f113 = f111 * f112;
            float f114 = f108 + f113;
            ((SlothRotationDriver)obj).ratio1226 = f114;
            float f115 = ((SlothRotationDriver)obj).ratio1227;
            float f116 = ((SlothRotationDriver)obj).ratio1233;
            float f117 = ((SlothRotationDriver)obj).ratio1227;
            float f118 = f116 - f117;
            float f119 = ((SlothRotationDriver)obj).hand.ratio1200;
            float f120 = f118 * f119;
            float f121 = f115 + f120;
            ((SlothRotationDriver)obj).ratio1227 = f121;
        }

    }

    public static void execStep693(
        Object obj,
        double d,
        int i,
        float f,
        float f2,
        Object obj2,
        double d2,
        float f3,
        float f4,
        float f5,
        float f6,
        float f7,
        float f8
    ) {
        Object obj3 = obj;
        double d3 = d;
        SlothRotationDriver.Submove[] submoves = ((SlothRotationDriver)obj).submoves;
        int length = Array.getLength(submoves);

        for (int i2 = 0; i2 < length; i2++) {
            Object obj4 = submoves[i2];
            if (((SlothRotationDriver.Submove)obj4).enabled200 && ((SlothRotationDriver.Submove)obj4).enabled201) {
                return;
            }
        }

        int obj5 = Math.max(0, i);
        double d4 = 1 + obj5;
        float f9 = ((SlothRotationDriver)obj).ratio1234;
        float f10 = f + f9;
        float f11 = calcScalar75(obj, 1.0);
        float f12 = f10 + f11;
        float f13 = ((SlothRotationDriver)obj).ratio1226;
        float f14 = (float)(d4 - 1.0);
        float f15 = f13 * f14;
        float f16 = f12 + f15;
        float f17 = ((SlothRotationDriver)obj).ratio1235;
        float f18 = f2 + f17;
        float f19 = calcScalar94(obj, 1.0);
        float f20 = f18 + f19;
        float f21 = ((SlothRotationDriver)obj).ratio1227;
        float f22 = (float)(d4 - 1.0);
        float f23 = f21 * f22;
        float f24 = f20 + f23;
        float f25 = 0.0F;
        float f26 = 0.0F;
        SlothRotationDriver.Submove[] submoves2 = ((SlothRotationDriver)obj).submoves;
        int length2 = Array.getLength(submoves2);

        for (int i3 = 0; i3 < length2; i3++) {
            Object obj6 = submoves2[i3];
            if (((SlothRotationDriver.Submove)obj6).enabled200) {
                double obj7 = d3 + d4;
                float[] rotation = ((SlothRotationDriver)obj3).rotation;
                SlothRotationDriver.Submove.positionImpl(obj6, obj7, rotation);
                float f27 = ((SlothRotationDriver)obj3).rotation[0];
                float f28 = ((SlothRotationDriver.Submove)obj6).ratio1213;
                float f29 = f27 - f28;
                f16 += f29;
                float f30 = ((SlothRotationDriver)obj3).rotation[1];
                float f31 = ((SlothRotationDriver.Submove)obj6).ratio1214;
                float f32 = f30 - f31;
                f24 += f32;
                float yawDelta = ((SlothRotationDriver.Submove)obj6).yawDelta;
                float f33 = ((SlothRotationDriver)obj3).rotation[0];
                float f34 = yawDelta - f33;
                f25 += f34;
                float pitchDelta = ((SlothRotationDriver.Submove)obj6).pitchDelta;
                float f35 = ((SlothRotationDriver)obj3).rotation[1];
                float f36 = pitchDelta - f35;
                f26 += f36;
            }
        }

        if (!rayHitsImpl(obj2, f16, f24, d2)) {
            float obj8 = f16 + f25;
            float f37 = f24 + f26;
            float wrapResult = wrapImpl(obj8 - f3);
            float f38 = -f5 * 0.55F;
            float f39 = f5 * 0.55F;
            float f40 = calcScalar129(wrapResult, f38, f39);
            float f41 = f3 + f40;
            float f42 = f6 * 0.55F;
            float f43 = f4 - f42;
            float f44 = f6 * 0.55F;
            float f45 = f4 + f44;
            float f46 = calcScalar129(f37, f43, f45);
            float rangeResult = rangeImpl(((SlothRotationDriver)obj3).random, 0.0F, 0.6F);
            float f47 = wrapImpl(f7 - f41) * rangeResult;
            float f48 = f41 + f47;
            float f49 = (f8 - f46) * rangeResult;
            float f50 = f46 + f49;
            float wrapResult2 = wrapImpl(f48 - obj8);
            float f51 = f50 - f37;
            float f52 = calcScalar113(wrapResult2, f51);
            double d5 = f52;
            double d6 = ((SlothRotationDriver)obj3).coord153;
            int i4 = d5 != d6 ? (!Double.isNaN(d5) && !Double.isNaN(d6) ? Double.compare(d5, d6) : -1) : 0;
            if (i4 >= 0) {
                float obj9;
                if (i > 1) {
                    obj9 = rangeImpl(((SlothRotationDriver)obj3).random, 3.2F, 4.4F);
                } else if (i > 0) {
                    obj9 = rangeImpl(((SlothRotationDriver)obj3).random, 2.6F, 3.6F);
                } else {
                    obj9 = rangeImpl(((SlothRotationDriver)obj3).random, 2.0F, 2.8F);
                }

                float obj10 = 1.875F * f52;
                float f53 = ((SlothRotationDriver)obj3).hand.ratio1179;
                float f54 = obj10 / f53;
                double d7 = Math.max(obj9, f54);
                double d8 = ((SlothRotationDriver)obj3).random.nextFloat() * 0.3;
                double d9 = d3 + d8;
                float f55 = (float)((SlothRotationDriver)obj3).random.nextGaussian() * 0.05F;
                float f56 = 1.0F + f55;
                float f57 = wrapResult2 * f56;
                float f58 = f51 * f56;
                if (resolveObject604(obj3, d9, d7, f57, f58, true) != null) {
                    double obj11 = ((SlothRotationDriver)obj3).coord145;
                    double rangeResult2 = rangeImpl(((SlothRotationDriver)obj3).random, 0.6F, 0.9F);
                    double d10 = d7 * rangeResult2;
                    double d11 = d9 + d10;
                    double d12 = Math.max(obj11, d11);
                    ((SlothRotationDriver)obj3).coord145 = d12;
                }
            }
        }

    }

    public static float calcScalar113(float f, float f2) {
        float obj = f * f;
        float f3 = f2 * f2;
        return (float)Math.sqrt(obj + f3);
    }

    public static void execStep814(
        Object obj, float f, float f2, float f3, float f4, float f5, float f6, double d, double d2, double d3
    ) {
        float obj2;
        float f7;
        float f10;
        float f13;
        obj2 = 0.0F;
        f7 = 0.0F;
        int i = ((SlothRotationDriver)obj).count575;
        label41:
        if (i > 0) {
            float[] obj3 = ((SlothRotationDriver)obj).ratioArray79;
            int i2 = ((SlothRotationDriver)obj).count574;
            float f8 = obj3[i2];
            float[] floats = ((SlothRotationDriver)obj).ratioArray80;
            int i3 = ((SlothRotationDriver)obj).count574;
            float f9 = floats[i3];
            float wrapResult = wrapImpl(f3 - f8);
            f10 = f8 + wrapResult;
            float[] floats2 = ((SlothRotationDriver)obj).ratioArray85;
            int i4 = ((SlothRotationDriver)obj).count574;
            float f11 = floats2[i4];
            float[] floats3 = ((SlothRotationDriver)obj).ratioArray85;
            int i5 = ((SlothRotationDriver)obj).count574;
            float f12 = floats3[i5];
            float wrapResult2 = wrapImpl(f - f12);
            f13 = f11 + wrapResult2;
            obj2 = f10 - f8;
            f7 = f4 - f9;
            float f14 = Math.abs(obj2);
            int i6 = f14 != 45.0F ? (!Float.isNaN(f14) && !Float.isNaN(45.0F) ? Float.compare(f14, 45.0F) : -1) : 0;
            if (i6 <= 0) {
                float obj4 = Math.abs(f7);
                int i7 = obj4 != 45.0F ? (!Float.isNaN(obj4) && !Float.isNaN(45.0F) ? Float.compare(obj4, 45.0F) : -1) : 0;
                if (i7 <= 0) {
                    break label41;
                }
            }

            obj2 = 0.0F;
            f7 = obj2;
            ((SlothRotationDriver)obj).ratio1248 = 0.0F;
        } else {
            f13 = f;
            float wrapResult3 = wrapImpl(f3 - f);
            f10 = f + wrapResult3;
        }

        float obj5 = ((SlothRotationDriver)obj).ratio1248;
        float f15 = ((SlothRotationDriver)obj).ratio1248;
        float f16 = obj2 - f15;
        float f17 = 0.5F * f16;
        float f18 = obj5 + f17;
        ((SlothRotationDriver)obj).ratio1248 = f18;
        int i8 = (((SlothRotationDriver)obj).count574 + 1) % 16;
        ((SlothRotationDriver)obj).count574 = i8;
        int i9 = ((SlothRotationDriver)obj).count575 + 1;
        int i10 = Math.min(16, i9);
        ((SlothRotationDriver)obj).count575 = i10;
        float[] floats4 = ((SlothRotationDriver)obj).ratioArray79;
        int i11 = ((SlothRotationDriver)obj).count574;
        floats4[i11] = f10;
        float[] floats5 = ((SlothRotationDriver)obj).ratioArray80;
        int i12 = ((SlothRotationDriver)obj).count574;
        floats5[i12] = f4;
        float[] floats6 = ((SlothRotationDriver)obj).ratioArray81;
        int i13 = ((SlothRotationDriver)obj).count574;
        float f19 = ((SlothRotationDriver)obj).ratio1248;
        floats6[i13] = f19;
        float[] floats7 = ((SlothRotationDriver)obj).ratioArray82;
        int i14 = ((SlothRotationDriver)obj).count574;
        floats7[i14] = f7;
        float[] floats8 = ((SlothRotationDriver)obj).ratioArray83;
        int i15 = ((SlothRotationDriver)obj).count574;
        floats8[i15] = f5;
        float[] floats9 = ((SlothRotationDriver)obj).ratioArray84;
        int i16 = ((SlothRotationDriver)obj).count574;
        floats9[i16] = f6;
        float[] floats10 = ((SlothRotationDriver)obj).ratioArray85;
        int i17 = ((SlothRotationDriver)obj).count574;
        floats10[i17] = f13;
        float[] floats11 = ((SlothRotationDriver)obj).ratioArray86;
        int i18 = ((SlothRotationDriver)obj).count574;
        floats11[i18] = f2;
        double[] doubles = ((SlothRotationDriver)obj).coordArray5;
        int i19 = ((SlothRotationDriver)obj).count574;
        doubles[i19] = d;
        double[] doubles2 = ((SlothRotationDriver)obj).coordArray6;
        int i20 = ((SlothRotationDriver)obj).count574;
        doubles2[i20] = d2;
        double[] doubles3 = ((SlothRotationDriver)obj).coordArray7;
        int i21 = ((SlothRotationDriver)obj).count574;
        doubles3[i21] = d3;
    }

    public static Object resolveObject655(Object obj, float f, float f2, double d, double d2, double d3) {
        Object obj2 = obj;
        double d4 = d;
        double d5 = d2;
        double d6 = d3;
        double d7 = d3 + 1.0;
        if (!Double.isFinite(d2)) {
            d5 = 60.0;
        }

        double obj4;
        label170: {
            double obj3 = Math.min(1000.0, d5);
            double d8 = Math.max(10.0, obj3);
            obj4 = 20.0 / d8;
            double d9 = ((SlothRotationDriver)obj).coord149;
            double d10 = d3 - 1.0;
            int i = d9 != d10 ? (!Double.isNaN(d9) && !Double.isNaN(d10) ? Double.compare(d9, d10) : -1) : 0;
            if (i >= 0) {
                double obj5 = ((SlothRotationDriver)obj).coord149;
                int i2 = obj5 != d7 ? (!Double.isNaN(obj5) && !Double.isNaN(d7) ? Double.compare(obj5, d7) : -1) : 0;
                if (i2 < 0) {
                    break label170;
                }
            }

            double obj6 = ((SlothRotationDriver)obj).random.nextDouble() * obj4;
            double d11 = d3 - obj6;
            ((SlothRotationDriver)obj).coord149 = d11;
            ((SlothRotationDriver)obj).coord150 = obj4;
        }

        float obj7 = 0.0F;
        float f3 = 0.0F;
        float f4 = ((SlothRotationDriver)obj).ratio1222;
        float f5 = ((SlothRotationDriver)obj).ratio1223;
        float f6 = calcScalar113(f4, f5);
        int i3 = f6 != 0.0F ? (!Float.isNaN(f6) && !Float.isNaN(0.0F) ? Float.compare(f6, 0.0F) : -1) : 0;
        if (i3 > 0) {
            float obj8 = ((SlothRotationDriver)obj).hand.ratio1192;
            float f7 = obj8 * obj8;
            float f8 = (float)Math.sqrt(1.0F - f7);
            float f9 = ((SlothRotationDriver)obj).ratio1224;
            float f10 = obj8 * f9;
            float f11 = (float)((SlothRotationDriver)obj).random.nextGaussian();
            float f12 = f8 * f11;
            float f13 = f10 + f12;
            ((SlothRotationDriver)obj).ratio1224 = f13;
            float f14 = ((SlothRotationDriver)obj).ratio1225;
            float f15 = obj8 * f14;
            float f16 = (float)((SlothRotationDriver)obj).random.nextGaussian();
            float f17 = f8 * f16;
            float f18 = f15 + f17;
            ((SlothRotationDriver)obj).ratio1225 = f18;
            float f19 = ((SlothRotationDriver)obj).hand.ratio1191;
            float f20 = f6 * f19;
            float f21 = ((SlothRotationDriver)obj).ratio1221;
            float f22 = f20 * f21;
            float f23 = ((SlothRotationDriver)obj).ratio1224;
            obj7 = f22 * f23;
            float f24 = ((SlothRotationDriver)obj).hand.ratio1191;
            float f25 = f6 * f24;
            float f26 = ((SlothRotationDriver)obj).ratio1221;
            float f27 = f25 * f26;
            float f28 = ((SlothRotationDriver)obj).ratio1225;
            f3 = f27 * f28 * 0.5F;
        } else {
            ((SlothRotationDriver)obj).ratio1225 = 0.0F;
            ((SlothRotationDriver)obj).ratio1224 = 0.0F;
        }

        float obj9 = f;
        float f29 = f2;
        float f30 = 0.0F;
        float f31 = 0.0F;
        int i4 = 0;

        while (true) {
            double obj10 = ((SlothRotationDriver)obj2).coord149;
            double d12 = ((SlothRotationDriver)obj2).coord150;
            double d13 = obj10 + d12;
            int i5 = d13 != d7 ? (!Double.isNaN(d13) && !Double.isNaN(d7) ? Double.compare(d13, d7) : 1) : 0;
            if (i5 >= 0 || i4 >= 60) {
                float obj20 = ((SlothRotationDriver)obj2).ratio1234;
                float f43 = calcScalar75(obj2, 1.0) - f30;
                float f44 = obj20 + f43;
                ((SlothRotationDriver)obj2).ratio1234 = f44;
                float f45 = ((SlothRotationDriver)obj2).ratio1235;
                float f46 = calcScalar94(obj2, 1.0) - f31;
                float f47 = f45 + f46;
                ((SlothRotationDriver)obj2).ratio1235 = f47;
                SlothRotationDriver.Submove[] submoves2 = ((SlothRotationDriver)obj2).submoves;
                int length2 = Array.getLength(submoves2);

                for (int i9 = 0; i9 < length2; i9++) {
                    Object obj21 = submoves2[i9];
                    if (((SlothRotationDriver.Submove)obj21).enabled200) {
                        double endResult = SlothRotationDriver.Submove.endImpl(obj21);
                        double d52 = ((SlothRotationDriver)obj2).coord149;
                        int i10 = endResult != d52 ? (!Double.isNaN(endResult) && !Double.isNaN(d52) ? Double.compare(endResult, d52) : 1) : 0;
                        if (i10 <= 0) {
                            ((SlothRotationDriver.Submove)obj21).enabled200 = false;
                        }
                    }
                }

                float obj22 = obj9 - f;
                ((SlothRotationDriver)obj2).ratio1222 = obj22;
                float f48 = f29 - f2;
                ((SlothRotationDriver)obj2).ratio1223 = f48;
                return new float[]{obj9, f29};
            }

            double obj11 = ((SlothRotationDriver)obj2).coord149;
            double d14 = d6 - 1.0;
            double d15 = Math.max(obj11, d14);
            double d16 = ((SlothRotationDriver)obj2).coord149;
            double d17 = ((SlothRotationDriver)obj2).coord150;
            double d18 = d16 + d17;
            ((SlothRotationDriver)obj2).coord149 = d18;
            double d19 = ((SlothRotationDriver)obj2).random.nextGaussian();
            double d20 = ((SlothRotationDriver)obj2).hand.ratio1212;
            double d21 = Math.exp(d19 * d20);
            double d22 = obj4 * d21;
            ((SlothRotationDriver)obj2).coord150 = d22;
            float f32 = ((SlothRotationDriver)obj2).random.nextFloat();
            int i6 = f32 != 0.01F ? (!Float.isNaN(f32) && !Float.isNaN(0.01F) ? Float.compare(f32, 0.01F) : 1) : 0;
            if (i6 < 0) {
                double obj12 = ((SlothRotationDriver)obj2).coord150;
                double rangeResult = rangeImpl(((SlothRotationDriver)obj2).random, 2.0F, 4.0F);
                double d23 = obj12 * rangeResult;
                ((SlothRotationDriver)obj2).coord150 = d23;
            }

            double obj13 = ((SlothRotationDriver)obj2).coord149 - d6;
            double d24 = ((SlothRotationDriver)obj2).coord149 - d15;
            float f33 = calcScalar75(obj2, obj13);
            float f34 = calcScalar94(obj2, obj13);
            double d25 = obj7 * d24;
            double d26 = ((SlothRotationDriver)obj2).ratio1234;
            double d27 = d25 + d26;
            double d28 = f33;
            double d29 = d27 + d28;
            double d30 = f30;
            double d31 = d29 - d30;
            double d32 = f3 * d24;
            double d33 = ((SlothRotationDriver)obj2).ratio1235;
            double d34 = d32 + d33;
            double d35 = f34;
            double d36 = d34 + d35;
            double d37 = f31;
            double d38 = d36 - d37;
            ((SlothRotationDriver)obj2).ratio1235 = 0.0F;
            ((SlothRotationDriver)obj2).ratio1234 = 0.0F;
            f30 = f33;
            f31 = f34;
            SlothRotationDriver.Submove[] submoves = ((SlothRotationDriver)obj2).submoves;
            int length = Array.getLength(submoves);

            for (int i7 = 0; i7 < length; i7++) {
                Object obj14 = submoves[i7];
                if (((SlothRotationDriver.Submove)obj14).enabled200) {
                    double obj15 = ((SlothRotationDriver)obj2).coord149;
                    float[] rotation = ((SlothRotationDriver)obj2).rotation;
                    SlothRotationDriver.Submove.positionImpl(obj14, obj15, rotation);
                    float f35 = ((SlothRotationDriver)obj2).rotation[0];
                    float f36 = ((SlothRotationDriver.Submove)obj14).ratio1213;
                    double d39 = f35 - f36;
                    d31 += d39;
                    float f37 = ((SlothRotationDriver)obj2).rotation[1];
                    float f38 = ((SlothRotationDriver.Submove)obj14).ratio1214;
                    double d40 = f37 - f38;
                    d38 += d40;
                    float f39 = ((SlothRotationDriver)obj2).rotation[0];
                    ((SlothRotationDriver.Submove)obj14).ratio1213 = f39;
                    float f40 = ((SlothRotationDriver)obj2).rotation[1];
                    ((SlothRotationDriver.Submove)obj14).ratio1214 = f40;
                }
            }

            double obj16 = ((SlothRotationDriver)obj2).coord151;
            double d41 = ((SlothRotationDriver)obj2).coord153;
            double d42 = d31 / d41;
            double d43 = obj16 + d42;
            ((SlothRotationDriver)obj2).coord151 = d43;
            double d44 = ((SlothRotationDriver)obj2).coord152;
            double d45 = ((SlothRotationDriver)obj2).coord153;
            double d46 = d38 / d45;
            double d47 = d44 + d46;
            ((SlothRotationDriver)obj2).coord152 = d47;
            double d48 = Math.floor(((SlothRotationDriver)obj2).coord151);
            double d49 = Math.floor(((SlothRotationDriver)obj2).coord152);
            double d50 = ((SlothRotationDriver)obj2).coord151 - d48;
            ((SlothRotationDriver)obj2).coord151 = d50;
            double d51 = ((SlothRotationDriver)obj2).coord152 - d49;
            ((SlothRotationDriver)obj2).coord152 = d51;
            int i8 = d48 != 0.0 ? (!Double.isNaN(d48) && !Double.isNaN(0.0) ? Double.compare(d48, 0.0) : -1) : 0;
            if (i8 != 0) {
                float obj17 = (float)(d48 * d4) * 0.15F;
                obj9 += obj17;
            }

            int obj18 = d49 != 0.0 ? (!Double.isNaN(d49) && !Double.isNaN(0.0) ? Double.compare(d49, 0.0) : -1) : 0;
            if (obj18 != 0) {
                float obj19 = (float)(d49 * d4) * 0.15F;
                float f41 = f29 + obj19;
                float f42 = -90.0F;
                f29 = calcScalar129(f41, f42, 90.0F);
            }

            i4++;
        }

    }

    public static void execStep845(Object obj, boolean flag) {
        boolean obj2 = flag;
        float f = -1.0F;
        float f2 = ((SlothRotationDriver)obj).hand.ratio1190;
        float f3 = ((SlothRotationDriver)obj).ratio1220;
        float f4 = f2 * f3;
        float f5 = (float)Math.exp(f / f4);
        float f6 = f5 * f5;
        float f7 = (float)Math.sqrt(1.0F - f6);
        float f8 = ((SlothRotationDriver)obj).ratio1238;
        float f9 = f5 * f8;
        float f10 = (float)((SlothRotationDriver)obj).random.nextGaussian();
        float f11 = f7 * f10;
        float f12 = f9 + f11;
        ((SlothRotationDriver)obj).ratio1238 = f12;
        float f13 = ((SlothRotationDriver)obj).ratio1239;
        float f14 = f5 * f13;
        float f15 = (float)((SlothRotationDriver)obj).random.nextGaussian();
        float f16 = f7 * f15;
        float f17 = f14 + f16;
        ((SlothRotationDriver)obj).ratio1239 = f17;
        float f18 = ((SlothRotationDriver)obj).ratio1240;
        float f19;
        if (obj2) {
            f19 = ((SlothRotationDriver)obj).hand.ratio1189;
        } else {
            f19 = 1.0F;
        }

        float obj3 = ((SlothRotationDriver)obj).ratio1240;
        float f20 = f19 - obj3;
        float f21;
        if (obj2) {
            f21 = 0.45F;
        } else {
            f21 = 0.12F;
        }

        float obj4 = f20 * f21;
        float f22 = f18 + obj4;
        ((SlothRotationDriver)obj).ratio1240 = f22;
        float f23 = ((SlothRotationDriver)obj).ratio1236;
        float f24 = ((SlothRotationDriver)obj).ratio1238;
        float f25 = ((SlothRotationDriver)obj).hand.ratio1187;
        float f26 = f24 * f25;
        float f27 = ((SlothRotationDriver)obj).ratio1240;
        float f28 = f26 * f27;
        float f29 = ((SlothRotationDriver)obj).ratio1236;
        float f30 = f28 - f29;
        float f31 = 1.0F - f5;
        float f32 = f30 * f31 * 2.0F;
        float f33 = f23 + f32;
        ((SlothRotationDriver)obj).ratio1236 = f33;
        float f34 = ((SlothRotationDriver)obj).ratio1237;
        float f35 = ((SlothRotationDriver)obj).ratio1239;
        float f36 = ((SlothRotationDriver)obj).hand.ratio1188;
        float f37 = f35 * f36;
        float f38 = ((SlothRotationDriver)obj).ratio1240;
        float f39 = f37 * f38;
        float f40 = ((SlothRotationDriver)obj).ratio1237;
        float f41 = f39 - f40;
        float f42 = 1.0F - f5;
        float f43 = f41 * f42 * 2.0F;
        float f44 = f34 + f43;
        ((SlothRotationDriver)obj).ratio1237 = f44;
    }

    public static float calcScalar129(float f, float f2, float f3) {
        float obj = f2;
        int i = f != f2 ? (!Float.isNaN(f) && !Float.isNaN(f2) ? Float.compare(f, f2) : 1) : 0;
        if (i >= 0) {
            obj = Math.min(f, f3);
        }

        return obj;
    }

    public static float calcScalar133(float f) {
        float obj = f;
        if (!Float.isFinite(f)) {
            obj = 0.0F;
        }

        return obj;
    }

    public static double calcScalar3(Object obj) {
        Object obj2 = obj;
        double d = 0.0;

        for (int i = 0; i < 4; i++) {
            double obj3 = ((SlothRotationDriver)obj2).random.nextDouble();
            double d2 = Math.log(1.0 - obj3);
            d -= d2;
        }

        double obj4 = d / 4.0;
        double d3 = ((SlothRotationDriver)obj2).hand.ratio1174;
        double d4 = obj4 * d3;
        double d5 = ((SlothRotationDriver)obj2).ratio1220;
        return d4 * d5;
    }

    public static float calcScalar26(float f, float f2, float f3) {
        float obj = (f3 - f2) * f;
        return f2 + obj;
    }

    public static float calcScalar55(Object obj, double d) {
        Object obj2 = obj;
        double d2 = d;
        float f = 0.0F;

        for (int i = -1; i <= 1; i++) {
            double obj3 = i;
            double d3 = d2 + obj3;
            double d4 = ((SlothRotationDriver)obj2).count575 - 1;
            double d5 = Math.min(d3, d4);
            double d6 = Math.max(0.0, d5);
            int i2 = (int)Math.floor(d6);
            int i3 = i2 + 1;
            int i4 = ((SlothRotationDriver)obj2).count575 - 1;
            int i5 = Math.min(i3, i4);
            double d7 = i2;
            float f2 = (float)(d6 - d7);
            int i6 = (((SlothRotationDriver)obj2).count574 - i2 + 16) % 16;
            int i7 = (((SlothRotationDriver)obj2).count574 - i5 + 16) % 16;
            float f3 = ((SlothRotationDriver)obj2).ratioArray82[i6];
            float f4 = ((SlothRotationDriver)obj2).ratioArray82[i7];
            float f5 = calcScalar26(f2, f3, f4);
            f += f5;
        }

        return f / 3.0F;
    }

    public static float calcScalar75(Object obj, double d) {
        double obj2 = ((SlothRotationDriver)obj).ratio1228 * d;
        float f = ((SlothRotationDriver)obj).ratio1226;
        float f2 = ((SlothRotationDriver)obj).ratio1228;
        double d2 = (f - f2) * d * d * 0.5;
        return (float)(obj2 + d2);
    }

    public static void execStep604(Object obj, double d) {
        double obj2 = ((SlothRotationDriver)obj).count575 - 1;
        double d2 = Math.min(d, obj2);
        double d3 = Math.max(0.0, d2);
        int i = (int)Math.floor(d3);
        int i2 = i + 1;
        int i3 = ((SlothRotationDriver)obj).count575 - 1;
        int i4 = Math.min(i2, i3);
        double d4 = i;
        float f = (float)(d3 - d4);
        int i5 = (((SlothRotationDriver)obj).count574 - i + 16) % 16;
        int i6 = (((SlothRotationDriver)obj).count574 - i4 + 16) % 16;
        float f2 = ((SlothRotationDriver)obj).ratioArray79[i5];
        float f3 = ((SlothRotationDriver)obj).ratioArray79[i6];
        float f4 = calcScalar26(f, f2, f3);
        ((SlothRotationDriver)obj).ratio1249 = f4;
        float f5 = ((SlothRotationDriver)obj).ratioArray81[i5];
        float f6 = ((SlothRotationDriver)obj).ratioArray81[i6];
        float f7 = calcScalar26(f, f5, f6);
        ((SlothRotationDriver)obj).ratio1250 = f7;
        float f8 = ((SlothRotationDriver)obj).ratioArray83[i5];
        float f9 = ((SlothRotationDriver)obj).ratioArray83[i6];
        float f10 = calcScalar26(f, f8, f9);
        ((SlothRotationDriver)obj).ratio1251 = f10;
        float f11 = ((SlothRotationDriver)obj).ratioArray84[i5];
        float f12 = ((SlothRotationDriver)obj).ratioArray84[i6];
        float f13 = calcScalar26(f, f11, f12);
        ((SlothRotationDriver)obj).ratio1252 = f13;
        float f14 = ((SlothRotationDriver)obj).ratioArray85[i5];
        float f15 = ((SlothRotationDriver)obj).ratioArray85[i6];
        float f16 = calcScalar26(f, f14, f15);
        ((SlothRotationDriver)obj).ratio1254 = f16;
        float f17 = ((SlothRotationDriver)obj).ratioArray86[i5];
        float f18 = ((SlothRotationDriver)obj).ratioArray86[i6];
        float f19 = calcScalar26(f, f17, f18);
        ((SlothRotationDriver)obj).ratio1255 = f19;
        double d5 = ((SlothRotationDriver)obj).coordArray5[i5];
        double d6 = ((SlothRotationDriver)obj).coordArray5[i6];
        double d7 = ((SlothRotationDriver)obj).coordArray5[i5];
        double d8 = d6 - d7;
        double d9 = f;
        double d10 = d8 * d9;
        double d11 = d5 + d10;
        double d12 = ((SlothRotationDriver)obj).coordArray6[i5];
        double d13 = ((SlothRotationDriver)obj).coordArray6[i6];
        double d14 = ((SlothRotationDriver)obj).coordArray6[i5];
        double d15 = d13 - d14;
        double d16 = f;
        double d17 = d15 * d16;
        double d18 = d12 + d17;
        double d19 = ((SlothRotationDriver)obj).coordArray7[i5];
        double d20 = ((SlothRotationDriver)obj).coordArray7[i6];
        double d21 = ((SlothRotationDriver)obj).coordArray7[i5];
        double d22 = d20 - d21;
        double d23 = f;
        double d24 = d22 * d23;
        double d25 = d19 + d24;
        double d26 = ((SlothRotationDriver)obj).ratio1243;
        double d27 = d18 - d11;
        double d28 = d26 * d27;
        float pitchToResult = pitchToImpl(d11 + d28, d25);
        float f20 = -90.0F;
        float f21 = calcScalar129(pitchToResult, f20, 90.0F);
        ((SlothRotationDriver)obj).ratio1253 = f21;
    }

    public static float calcScalar94(Object obj, double d) {
        double obj2 = ((SlothRotationDriver)obj).ratio1229 * d;
        float f = ((SlothRotationDriver)obj).ratio1227;
        float f2 = ((SlothRotationDriver)obj).ratio1229;
        double d2 = (f - f2) * d * d * 0.5;
        return (float)(obj2 + d2);
    }

    public static double calcScalar109(Object obj, double d, float f, float f2, int i, boolean flag, boolean flag2) {
        boolean obj2 = flag;
        float f3 = calcScalar113(f, f2);
        double d2 = f3;
        double d3 = ((SlothRotationDriver)obj).coord153;
        double d4 = 2.0 * d3;
        double d5 = Math.max(0.3F, d4);
        int i2 = d2 != d5 ? (!Double.isNaN(d2) && !Double.isNaN(d5) ? Double.compare(d2, d5) : -1) : 0;
        if (i2 < 0) {
            return 0.0;
        }

        double obj3 = calcScalar131(obj, f3, f, f2);
        if (obj2 && i > 0 && i < 20) {
            double obj4 = ((SlothRotationDriver)obj).coord144 + 1.0;
            double d6 = i;
            double d7 = obj4 + d6 - d;
            double d8 = ((SlothRotationDriver)obj).random.nextFloat() * 0.8;
            double d9 = d7 - d8;
            double d10 = Math.max(3.0, d9);
            obj3 = Math.min(obj3, d10);
        }

        float obj5 = calcScalar139(obj, f3, f, f2);
        float f4 = 3.0F * obj5;
        int i3 = f3 != f4 ? (!Float.isNaN(f3) && !Float.isNaN(f4) ? Float.compare(f3, f4) : -1) : 0;
        boolean flag3 = i3 > 0;
        float f6;
        if (flag3) {
            float obj6 = ((SlothRotationDriver)obj).random.nextFloat();
            float f5 = ((SlothRotationDriver)obj).hand.ratio1181;
            int i4 = obj6 != f5 ? (!Float.isNaN(obj6) && !Float.isNaN(f5) ? Float.compare(obj6, f5) : 1) : 0;
            if (i4 < 0) {
                f6 = rangeImpl(((SlothRotationDriver)obj).random, 1.02F, 1.12F);
            } else {
                float obj7 = ((SlothRotationDriver)obj).hand.ratio1180;
                float f7 = (float)((SlothRotationDriver)obj).random.nextGaussian() * 0.04F;
                f6 = obj7 + f7;
            }
        } else {
            float obj8 = (float)((SlothRotationDriver)obj).random.nextGaussian() * 0.12F;
            f6 = 1.0F + obj8;
        }

        float obj9 = calcScalar129(f6, 0.65F, 1.2F);
        float f8 = f3 * obj9;
        float f9 = (float)((SlothRotationDriver)obj).random.nextGaussian();
        float f10 = ((SlothRotationDriver)obj).hand.ratio1182;
        float f11 = f9 * f10;
        float f12 = 1.0F + f11;
        float f13 = f8 * f12;
        float f14 = (float)((SlothRotationDriver)obj).random.nextGaussian();
        float f15 = f3 * f14;
        float f16 = ((SlothRotationDriver)obj).hand.ratio1183;
        float f17 = f15 * f16;
        float f18 = f / f3;
        float f19 = f2 / f3;
        float f20 = f18 * f13;
        float f21 = f19 * f17;
        float f22 = f20 - f21;
        float f23 = f19 * f13;
        float f24 = f18 * f17;
        float f25 = f23 + f24;
        float f26 = calcScalar113(f22, f25);
        float f27 = 1.875F * f26;
        float f28 = ((SlothRotationDriver)obj).hand.ratio1179;
        double d11 = f27 / f28;
        double d12 = Math.max(obj3, d11);
        if (resolveObject604(obj, d, d12, f22, f25, flag2) == null) {
            d12 = 0.0;
        }

        return d12;
    }

    public static Object resolveObject604(Object obj, double d, double d2, float f, float f2, boolean flag) {
        Object obj2 = null;
        SlothRotationDriver.Submove[] submoves = ((SlothRotationDriver)obj).submoves;
        int length = Array.getLength(submoves);

        for (int i = 0; i < length; i++) {
            Object obj3 = submoves[i];
            if (!((SlothRotationDriver.Submove)obj3).enabled200) {
                obj2 = obj3;
                break;
            }
        }

        float obj4 = calcScalar113(f, f2);
        if (obj2 != null) {
            int obj5 = obj4 != 0.0F ? (!Float.isNaN(obj4) && !Float.isNaN(0.0F) ? Float.compare(obj4, 0.0F) : -1) : 0;
            if (obj5 > 0 && Float.isFinite(obj4)) {
                float obj6 = ((SlothRotationDriver)obj).hand.ratio1185;
                float f3 = (float)((SlothRotationDriver)obj).random.nextGaussian();
                float f4 = ((SlothRotationDriver)obj).hand.ratio1184;
                float f5 = f3 * f4;
                float f6 = (obj6 + f5) * obj4;
                ((SlothRotationDriver.Submove)obj2).yawDelta = f;
                ((SlothRotationDriver.Submove)obj2).pitchDelta = f2;
                float yawCurve = -f2 / obj4 * f6;
                ((SlothRotationDriver.Submove)obj2).yawCurve = yawCurve;
                float pitchCurve = f / obj4 * f6;
                ((SlothRotationDriver.Submove)obj2).pitchCurve = pitchCurve;
                float f7 = ((SlothRotationDriver)obj).hand.ratio1186;
                float f8 = (float)((SlothRotationDriver)obj).random.nextGaussian() * 0.04F;
                float timeExponent = calcScalar129(f7 + f8, 0.7F, 1.05F);
                ((SlothRotationDriver.Submove)obj2).timeExponent = timeExponent;
                ((SlothRotationDriver.Submove)obj2).startTime = d;
                double duration = Math.max(1.0, d2);
                ((SlothRotationDriver.Submove)obj2).duration = duration;
                ((SlothRotationDriver.Submove)obj2).ratio1214 = 0.0F;
                ((SlothRotationDriver.Submove)obj2).ratio1213 = 0.0F;
                ((SlothRotationDriver.Submove)obj2).enabled201 = flag;
                ((SlothRotationDriver.Submove)obj2).enabled200 = true;
                return obj2;
            }
        }

        return null;

    }

    public static double calcScalar131(Object obj, float f, float f2, float f3) {
        int obj2 = f != 0.0F ? (!Float.isNaN(f) && !Float.isNaN(0.0F) ? Float.compare(f, 0.0F) : -1) : 0;
        if (obj2 <= 0) {
            return 3.0;
        }

        float obj3 = calcScalar139(obj, f, f2, f3);
        double d = Math.log(f / obj3 + 1.0F);
        double d2 = Math.log(2.0);
        float f4 = (float)(d / d2);
        float f5 = ((SlothRotationDriver)obj).ratio1220;
        float f6 = ((SlothRotationDriver)obj).hand.ratio1177;
        float f7 = ((SlothRotationDriver)obj).hand.ratio1178 * f4;
        float f8 = f6 + f7;
        double d3 = f5 * f8;
        double d4 = Math.exp(((SlothRotationDriver)obj).random.nextGaussian() * 0.15);
        double d5 = d3 * d4;
        float f9 = 1.875F * f;
        float f10 = ((SlothRotationDriver)obj).hand.ratio1179;
        double d6 = f9 / f10;
        double d7 = Math.max(d5, d6);
        return Math.max(3.0, d7);
    }

    public static float calcScalar139(Object obj, float f, float f2, float f3) {
        int obj2 = f != 0.0F ? (!Float.isNaN(f) && !Float.isNaN(0.0F) ? Float.compare(f, 0.0F) : -1) : 0;
        if (obj2 <= 0) {
            return 1.5F;
        }

        float obj3 = Math.abs(f2);
        float f4 = ((SlothRotationDriver)obj).ratio1246;
        float f5 = obj3 * f4;
        float f6 = Math.abs(f3);
        float f7 = ((SlothRotationDriver)obj).ratio1247;
        float f8 = f6 * f7;
        float f9 = f5 + f8;
        float f10 = 2.0F * f9 / f;
        return Math.max(1.5F, f10);
    }

    public static final class Hand {
        public final float ratio1166;
        public final float ratio1167;
        public final float ratio1168;
        public final float ratio1169;
        public final float ratio1170;
        public final float ratio1171;
        public final float ratio1172;
        public final float ratio1173;
        public final float ratio1174;
        public final float ratio1175;
        public final float ratio1176;
        public final float ratio1177;
        public final float ratio1178;
        public final float ratio1179;
        public final float ratio1180;
        public final float ratio1181;
        public final float ratio1182;
        public final float ratio1183;
        public final float ratio1184;
        public final float ratio1185;
        public final float ratio1186;
        public final float ratio1187;
        public final float ratio1188;
        public final float ratio1189;
        public final float ratio1190;
        public final float ratio1191;
        public final float ratio1192;
        public final float ratio1193;
        public final float ratio1194;
        public final float ratio1195;
        public final float ratio1196;
        public final float ratio1197;
        public final float ratio1198;
        public final float ratio1199;
        public final float ratio1200;
        public final float ratio1201;
        public final float ratio1202;
        public final float ratio1203;
        public final float ratio1204;
        public final float ratio1205;
        public final float ratio1206;
        public final float ratio1207;
        public final float ratio1208;
        public final float ratio1209;
        public final float ratio1210;
        public final float ratio1211;
        public final float ratio1212;

        public Hand(Random rng) {
            this.ratio1166 = SlothRotationDriver.readValue(rng, 2.0F, 3.4F);
            this.ratio1167 = SlothRotationDriver.readValue(rng, 0.3F, 1.5F);
            this.ratio1168 = SlothRotationDriver.readValue(rng, 0.5F, 0.9F);
            this.ratio1169 = SlothRotationDriver.readValue(rng, 0.55F, 0.85F);
            this.ratio1170 = SlothRotationDriver.readValue(rng, 0.5F, 0.85F);
            this.ratio1171 = SlothRotationDriver.readValue(rng, 0.35F, 0.6F);
            this.ratio1172 = SlothRotationDriver.readValue(rng, 0.8F, 1.4F);
            this.ratio1173 = SlothRotationDriver.readValue(rng, 1.6F, 2.4F);
            this.ratio1174 = SlothRotationDriver.readValue(rng, 2.0F, 3.0F);
            this.ratio1175 = SlothRotationDriver.readValue(rng, 0.35F, 0.55F);
            this.ratio1176 = SlothRotationDriver.readValue(rng, 0.75F, 0.95F);
            this.ratio1177 = SlothRotationDriver.readValue(rng, 3.0F, 4.2F);
            this.ratio1178 = SlothRotationDriver.readValue(rng, 1.0F, 1.6F);
            this.ratio1179 = SlothRotationDriver.readValue(rng, 38.0F, 58.0F);
            this.ratio1180 = SlothRotationDriver.readValue(rng, 0.86F, 0.95F);
            this.ratio1181 = SlothRotationDriver.readValue(rng, 0.1F, 0.3F);
            this.ratio1182 = SlothRotationDriver.readValue(rng, 0.06F, 0.11F);
            this.ratio1183 = SlothRotationDriver.readValue(rng, 0.03F, 0.06F);
            this.ratio1184 = SlothRotationDriver.readValue(rng, 0.02F, 0.07F);
            float f = -0.04F;
            this.ratio1185 = SlothRotationDriver.readValue(rng, f, 0.04F);
            this.ratio1186 = SlothRotationDriver.readValue(rng, 0.8F, 0.95F);
            this.ratio1187 = SlothRotationDriver.readValue(rng, 0.6F, 1.2F);
            this.ratio1188 = SlothRotationDriver.readValue(rng, 0.08F, 0.2F);
            this.ratio1189 = SlothRotationDriver.readValue(rng, 0.2F, 0.4F);
            this.ratio1190 = SlothRotationDriver.readValue(rng, 6.0F, 12.0F);
            this.ratio1191 = SlothRotationDriver.readValue(rng, 0.005F, 0.015F);
            this.ratio1192 = SlothRotationDriver.readValue(rng, 0.5F, 0.8F);
            this.ratio1193 = SlothRotationDriver.readValue(rng, 0.25F, 0.45F);
            this.ratio1194 = SlothRotationDriver.readValue(rng, 0.45F, 0.7F);
            this.ratio1195 = SlothRotationDriver.readValue(rng, 0.07F, 0.14F);
            this.ratio1196 = SlothRotationDriver.readValue(rng, 0.3F, 0.55F);
            this.ratio1197 = SlothRotationDriver.readValue(rng, 1.5F, 2.5F);
            this.ratio1198 = SlothRotationDriver.readValue(rng, 1.4F, 2.0F);
            this.ratio1199 = SlothRotationDriver.readValue(rng, 0.45F, 0.7F);
            this.ratio1200 = SlothRotationDriver.readValue(rng, 0.6F, 0.85F);
            this.ratio1201 = SlothRotationDriver.readValue(rng, 0.1F, 0.25F);
            this.ratio1202 = SlothRotationDriver.readValue(rng, 0.6F, 0.85F);
            this.ratio1203 = SlothRotationDriver.readValue(rng, 0.15F, 0.35F);
            this.ratio1204 = SlothRotationDriver.readValue(rng, 0.03F, 0.08F);
            this.ratio1205 = SlothRotationDriver.readValue(rng, 0.6F, 0.9F);
            this.ratio1206 = SlothRotationDriver.readValue(rng, 1.0F, 2.0F);
            float f2 = this.ratio1206;
            float f3 = SlothRotationDriver.readValue(rng, 1.5F, 3.5F);
            this.ratio1207 = f2 + f3;
            this.ratio1208 = SlothRotationDriver.readValue(rng, 0.7F, 0.9F);
            this.ratio1209 = SlothRotationDriver.readValue(rng, 2.5F, 4.5F);
            this.ratio1210 = SlothRotationDriver.readValue(rng, 0.58F, 0.8F);
            this.ratio1211 = SlothRotationDriver.readValue(rng, 0.12F, 0.25F);
            this.ratio1212 = SlothRotationDriver.readValue(rng, 0.03F, 0.1F);
        }
    }

    public static final class Submove {
        public double startTime;
        public double duration;
        public float yawDelta;
        public float pitchDelta;
        public float yawCurve;
        public float pitchCurve;
        public float timeExponent;
        public float ratio1213;
        public float ratio1214;
        public boolean enabled200;
        public boolean enabled201;

        public double end() {
            return endImpl(this);
        }

        public void position(double time, float[] output) {
            positionImpl(this, time, output);
        }

        public static double endImpl(Object instance) {
            double startTime = ((SlothRotationDriver.Submove)instance).startTime;
            double duration = ((SlothRotationDriver.Submove)instance).duration;
            return startTime + duration;
        }

        public static void positionImpl(Object instance, double time, Object output) {
            double startTime = ((SlothRotationDriver.Submove)instance).startTime;
            double d = time - startTime;
            double duration = ((SlothRotationDriver.Submove)instance).duration;
            double d2 = d / duration;
            int i = d2 != 0.0 ? (!Double.isNaN(d2) && !Double.isNaN(0.0) ? Double.compare(d2, 0.0) : 1) : 0;
            if (i <= 0) {
                ((float[])output)[1] = 0.0F;
                ((float[])output)[0] = 0.0F;
            } else {
                int obj = d2 != 1.0 ? (!Double.isNaN(d2) && !Double.isNaN(1.0) ? Double.compare(d2, 1.0) : -1) : 0;
                if (obj >= 0) {
                    float yawDelta = ((SlothRotationDriver.Submove)instance).yawDelta;
                    ((float[])output)[0] = yawDelta;
                    float pitchDelta = ((SlothRotationDriver.Submove)instance).pitchDelta;
                    ((float[])output)[1] = pitchDelta;
                } else {
                    double timeExponent = ((SlothRotationDriver.Submove)instance).timeExponent;
                    float f = SlothRotationDriver.minimumJerk((float)Math.pow(d2, timeExponent));
                    double pi = Math.PI;
                    double d3 = f;
                    float f2 = (float)Math.sin(pi * d3);
                    float f3 = ((SlothRotationDriver.Submove)instance).yawDelta * f;
                    float f4 = ((SlothRotationDriver.Submove)instance).yawCurve * f2;
                    float f5 = f3 + f4;
                    ((float[])output)[0] = f5;
                    float f6 = ((SlothRotationDriver.Submove)instance).pitchDelta * f;
                    float f7 = ((SlothRotationDriver.Submove)instance).pitchCurve * f2;
                    float f8 = f6 + f7;
                    ((float[])output)[1] = f8;
                }
            }
        }
    }
}
