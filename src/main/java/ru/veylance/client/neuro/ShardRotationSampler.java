package ru.veylance.client.neuro;

import java.lang.reflect.Array;
import java.util.Random;

public final class ShardRotationSampler {
    private static final double coord141 = 5.0;
    private static final int count561 = 30;
    private static final float ratio1151 = 45.0F;
    public static final int count562 = 20;
    private static final int count563 = 8;
    private static final int count564 = 4;
    private static final int count565 = 2;
    private static final float ratio1152 = 1.0F;
    private static final float[] ratioArray75;
    public static final float[] ratioArray76;
    public static final float[] ratioArray77;
    public static final float ratio1153 = 32.0F;
    public static final float ratio1154 = 0.38F;
    public static final float ratio1155 = 2.0F;
    public static final float ratio1156 = 4.0F;
    public static final float ratio1157 = 1.0F;
    public static final float ratio1158 = 8.0F;
    private static final int count566 = 32;
    public static final float[] ratioArray78;
    private final ShardRotationNetwork network;
    private final ShardRotationNetwork$State state;
    private final Random random;
    private final float[] features = new float[15];
    private final float[] sampledDelta = new float[2];
    private boolean enabled198;
    private float ratio1159;
    private float ratio1160;
    private float ratio1161;
    private float ratio1162;
    private float ratio1163;
    private float ratio1164;
    private float ratio1165;
    private int count567 = 30;
    private int count568;
    private int count569;
    private boolean enabled199;

    public ShardRotationSampler(ShardRotationNetwork shardRotationNetwork, Random rng) {
        this.network = shardRotationNetwork;
        this.random = rng;
        this.state = (ShardRotationNetwork$State)ShardRotationNetwork.newStateImpl(shardRotationNetwork);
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

    public float[] step(float f, float f2, double[] doubles, float f3, boolean flag, int i, double d) {
        return (float[])resolveObject73(this, f, f2, doubles, f3, flag, i, d);
    }

    public float[] step(float f, float f2, double[] doubles, double[] doubles2, float f3, boolean flag, int i, double d) {
        return (float[])runStep17(this, f, f2, doubles, doubles2, f3, flag, i, d);
    }

    public static float envelope(float[] values, float time) {
        return envelopeImpl(values, time);
    }

    public static float quantize(float delta, float step) {
        return quantizeImpl(delta, step);
    }

    public static float miss(double[] bounds, float yaw, float pitch) {
        return missImpl(bounds, yaw, pitch);
    }

    public static double distance(double[] bounds) {
        return distanceImpl(bounds);
    }

    public static boolean rayHits(double[] bounds, float yaw, float pitch, double range) {
        return rayHitsImpl(bounds, yaw, pitch, range);
    }

    public static float pitchTo(double vertical, double horizontal) {
        return pitchToImpl(vertical, horizontal);
    }

    public static float wrap(float degrees) {
        return wrapImpl(degrees);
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

    public static float envelopeImpl(Object values, float time) {
        float obj = time;
        float f = ratioArray75[0];
        int i = time != f ? (!Float.isNaN(time) && !Float.isNaN(f) ? Float.compare(time, f) : 1) : 0;
        if (i <= 0) {
            return ((float[])values)[0];
        }

        int obj2 = 1;

        while (true) {
            int length = Array.getLength(ratioArray75);
            if (obj2 >= length) {
                int obj5 = Array.getLength(values) - 1;
                return ((float[])values)[obj5];
            }

            float obj3 = ratioArray75[obj2];
            int i2 = obj != obj3 ? (!Float.isNaN(obj) && !Float.isNaN(obj3) ? Float.compare(obj, obj3) : 1) : 0;
            if (i2 <= 0) {
                float[] obj4 = ratioArray75;
                int i3 = obj2 - 1;
                float f2 = obj4[i3];
                float f3 = obj - f2;
                float f4 = ratioArray75[obj2];
                float[] floats = ratioArray75;
                int i4 = obj2 - 1;
                float f5 = floats[i4];
                float f6 = f4 - f5;
                float f7 = f3 / f6;
                int i5 = obj2 - 1;
                float f8 = ((float[])values)[i5];
                float f9 = ((float[])values)[obj2];
                int i6 = obj2 - 1;
                float f10 = ((float[])values)[i6];
                float f11 = f9 - f10;
                float f12 = f7 * f11;
                return f8 + f12;
            }

            obj2++;
        }

    }

    public static float missImpl(Object bounds, float yaw, float pitch) {
        double obj = ((double[])bounds)[0];
        double d = ((double[])bounds)[3];
        double d2 = (obj + d) * 0.5;
        double d3 = ((double[])bounds)[1];
        double d4 = ((double[])bounds)[4];
        double d5 = (d3 + d4) * 0.5;
        double d6 = ((double[])bounds)[2];
        double d7 = ((double[])bounds)[5];
        double d8 = (d6 + d7) * 0.5;
        double d9 = Math.max(Math.hypot(d2, d8), 0.05);
        float f = (float)Math.toDegrees(Math.atan2(d8, d2)) - 90.0F;
        double d10 = ((double[])bounds)[3];
        double d11 = ((double[])bounds)[0];
        float f2 = (float)Math.toDegrees(Math.atan2((d10 - d11) * 0.5, d9));
        float pitchToResult = pitchToImpl(((double[])bounds)[1], d9);
        float pitchToResult2 = pitchToImpl(((double[])bounds)[4], d9);
        float f3 = (pitchToResult - pitchToResult2) * 0.5F;
        float f4 = Math.abs(wrapImpl(f - yaw)) - f2;
        float f5 = Math.max(0.0F, f4);
        float f6 = Math.abs(pitchToImpl(d5, d9) - pitch) - f3;
        float f7 = Math.max(0.0F, f6);
        double d12 = f5;
        double d13 = f7;
        return (float)Math.hypot(d12, d13);
    }

    public static void onAttackImpl(Object instance) {
        ((ShardRotationSampler)instance).count567 = 0;
    }

    public static float pitchToImpl(double vertical, double horizontal) {
        return (float)(-Math.toDegrees(Math.atan2(vertical, horizontal)));
    }

    public static float quantizeImpl(float delta, float f) {
        float obj = delta;
        int i = f != 0.0F ? (!Float.isNaN(f) && !Float.isNaN(0.0F) ? Float.compare(f, 0.0F) : -1) : 0;
        if (i > 0) {
            obj = Math.round(delta / f) * f;
        }

        return obj;
    }

    public static boolean rayHitsImpl(Object bounds, float yaw, float pitch, double range) {
        Object obj = bounds;
        double d = range;
        double d2 = ((double[])bounds)[0];
        int i = d2 != 0.0 ? (!Double.isNaN(d2) && !Double.isNaN(0.0) ? Double.compare(d2, 0.0) : 1) : 0;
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
        double d3 = Math.toRadians(pitch);
        double[] doubles = new double[3];
        double d4 = -Math.sin(obj7);
        double d5 = Math.cos(d3);
        double d6 = d4 * d5;
        doubles[0] = d6;
        double d7 = -Math.sin(d3);
        doubles[1] = d7;
        double d8 = Math.cos(obj7);
        double d9 = Math.cos(d3);
        double d10 = d8 * d9;
        doubles[2] = d10;
        double d11 = 0.0;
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
                double d12 = ((double[])obj)[obj10];
                int i10 = 0.0 != d12 ? (!Double.isNaN(0.0) && !Double.isNaN(d12) ? Double.compare(0.0, d12) : -1) : 0;
                if (i10 > 0) {
                    break;
                }
            } else {
                double obj11 = ((double[])obj)[i7];
                double d13 = doubles[i7];
                double d14 = obj11 / d13;
                int i11 = i7 + 3;
                double d15 = ((double[])obj)[i11];
                double d16 = doubles[i7];
                double d17 = d15 / d16;
                double d18 = Math.min(d14, d17);
                d11 = Math.max(d11, d18);
                double d19 = Math.max(d14, d17);
                d = Math.min(d, d19);
                int i12 = d11 != d ? (!Double.isNaN(d11) && !Double.isNaN(d) ? Double.compare(d11, d) : -1) : 0;
                if (i12 > 0) {
                    return false;
                }
            }

            i7++;
        }

        return false;
    }

    public static void resetImpl(Object instance, float yaw, float pitch) {
        boolean obj2;
        label35: {
            ShardRotationNetwork$State.clearImpl(((ShardRotationSampler)instance).state);
            ((ShardRotationSampler)instance).enabled198 = false;
            ((ShardRotationSampler)instance).ratio1161 = yaw;
            ((ShardRotationSampler)instance).ratio1162 = pitch;
            double d = yaw;
            double d2 = pitch;
            float f = (float)Math.hypot(d, d2);
            ((ShardRotationSampler)instance).ratio1163 = f;
            ((ShardRotationSampler)instance).ratio1165 = 0.0F;
            ((ShardRotationSampler)instance).ratio1164 = 0.0F;
            ((ShardRotationSampler)instance).count567 = 30;
            ((ShardRotationSampler)instance).count568 = 0;
            int i = yaw != 0.0F ? (!Float.isNaN(yaw) && !Float.isNaN(0.0F) ? Float.compare(yaw, 0.0F) : -1) : 0;
            if (i == 0) {
                int obj = pitch != 0.0F ? (!Float.isNaN(pitch) && !Float.isNaN(0.0F) ? Float.compare(pitch, 0.0F) : -1) : 0;
                if (obj == 0) {
                    obj2 = true;
                    break label35;
                }
            }

            obj2 = false;
        }

        ((ShardRotationSampler)instance).enabled199 = obj2;
        if (((ShardRotationSampler)instance).enabled199) {
            execStep101(instance);
        }
    }

    public static void retargetImpl(Object instance) {
        ((ShardRotationSampler)instance).enabled198 = false;
    }

    public static Object resolveObject73(Object obj, float f, float f2, Object obj2, float f3, boolean flag, int i, double d) {
        return runStep17(obj, f, f2, obj2, obj2, f3, flag, i, d);
    }

    public static Object runStep17(Object obj, float f, float f2, Object obj2, Object obj3, float f3, boolean flag, int i, double d) {
        execStep226(obj, f, f2, obj2, flag);
        ShardRotationNetwork network = ((ShardRotationSampler)obj).network;
        ShardRotationNetwork$State state = ((ShardRotationSampler)obj).state;
        float[] features = ((ShardRotationSampler)obj).features;
        ShardRotationNetwork.stepImpl(network, state, features);
        if (!evalCheck218(obj, f, f2, obj3, f3, i, d)) {
            execStep58(obj);
        }

        float obj4;
        float f4;
        label115: {
            obj4 = 0.0F;
            f4 = 0.0F;
            float f5 = ((ShardRotationSampler)obj).sampledDelta[0];
            int i2 = f5 != 0.0F ? (!Float.isNaN(f5) && !Float.isNaN(0.0F) ? Float.compare(f5, 0.0F) : -1) : 0;
            if (i2 == 0) {
                float obj5 = ((ShardRotationSampler)obj).sampledDelta[1];
                int i3 = obj5 != 0.0F ? (!Float.isNaN(obj5) && !Float.isNaN(0.0F) ? Float.compare(obj5, 0.0F) : -1) : 0;
                if (i3 == 0) {
                    ((ShardRotationSampler)obj).ratio1165 = 0.0F;
                    ((ShardRotationSampler)obj).ratio1164 = 0.0F;
                    break label115;
                }
            }

            float obj6 = ((ShardRotationSampler)obj).sampledDelta[0];
            float f6 = ((ShardRotationSampler)obj).ratio1164;
            float f7 = obj6 + f6;
            float f8 = ((ShardRotationSampler)obj).sampledDelta[1];
            float f9 = ((ShardRotationSampler)obj).ratio1165;
            float f10 = f8 + f9;
            obj4 = quantizeImpl(f7, f3);
            f4 = quantizeImpl(f10, f3);
            int i4 = f3 != 0.0F ? (!Float.isNaN(f3) && !Float.isNaN(0.0F) ? Float.compare(f3, 0.0F) : -1) : 0;
            float f12;
            if (i4 > 0) {
                float obj7 = f7 - obj4;
                float f11 = -f3;
                f12 = calcScalar52(obj7, f11, f3);
            } else {
                f12 = 0.0F;
            }

            ((ShardRotationSampler)obj).ratio1164 = f12;
            int i5 = f3 != 0.0F ? (!Float.isNaN(f3) && !Float.isNaN(0.0F) ? Float.compare(f3, 0.0F) : -1) : 0;
            float f14;
            if (i5 > 0) {
                float obj8 = f10 - f4;
                float f13 = -f3;
                f14 = calcScalar52(obj8, f13, f3);
            } else {
                f14 = 0.0F;
            }

            ((ShardRotationSampler)obj).ratio1165 = f14;
        }

        float obj10;
        label71: {
            float obj9 = f2 + f4;
            float f15 = -90.0F;
            obj10 = calcScalar52(obj9, f15, 90.0F);
            double d2 = ((ShardRotationSampler)obj).ratio1161;
            double d3 = ((ShardRotationSampler)obj).ratio1162;
            float f16 = (float)Math.hypot(d2, d3);
            ((ShardRotationSampler)obj).ratio1163 = f16;
            ((ShardRotationSampler)obj).ratio1161 = obj4;
            float f17 = obj10 - f2;
            ((ShardRotationSampler)obj).ratio1162 = f17;
            float f18 = ((ShardRotationSampler)obj).ratio1161;
            int i6 = f18 != 0.0F ? (!Float.isNaN(f18) && !Float.isNaN(0.0F) ? Float.compare(f18, 0.0F) : -1) : 0;
            if (i6 == 0) {
                float obj11 = ((ShardRotationSampler)obj).ratio1162;
                int i7 = obj11 != 0.0F ? (!Float.isNaN(obj11) && !Float.isNaN(0.0F) ? Float.compare(obj11, 0.0F) : -1) : 0;
                if (i7 == 0) {
                    int obj12 = ((ShardRotationSampler)obj).count568 + 1;
                    ((ShardRotationSampler)obj).count568 = obj12;
                    break label71;
                }
            }

            ((ShardRotationSampler)obj).enabled199 = false;
        }

        float[] obj13 = new float[2];
        float f19 = f + obj4;
        obj13[0] = f19;
        obj13[1] = obj10;
        return obj13;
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

    public static void execStep58(Object obj) {
        Object obj2 = obj;
        float f = 0.0F;
        float f2 = 0.0F;
        float positiveInfinity = Float.POSITIVE_INFINITY;

        for (int i = 0; i < 32; i++) {
            ShardRotationNetwork network = ((ShardRotationSampler)obj2).network;
            ShardRotationNetwork$State state = ((ShardRotationSampler)obj2).state;
            Random random = ((ShardRotationSampler)obj2).random;
            float[] sampledDelta3 = ((ShardRotationSampler)obj2).sampledDelta;
            ShardRotationNetwork.sampleImpl(network, state, random, 1.0F, sampledDelta3);
            if (Float.isFinite(((ShardRotationSampler)obj2).sampledDelta[0]) && Float.isFinite(((ShardRotationSampler)obj2).sampledDelta[1])) {
                float obj3 = ((ShardRotationSampler)obj2).sampledDelta[0];
                float f3 = ((ShardRotationSampler)obj2).sampledDelta[1];
                float f4 = calcScalar6(obj2, obj3, f3);
                int i2 = f4 != 0.0F ? (!Float.isNaN(f4) && !Float.isNaN(0.0F) ? Float.compare(f4, 0.0F) : -1) : 0;
                if (i2 == 0) {
                    return;
                }

                int obj4 = f4 != positiveInfinity
                    ? (!Float.isNaN(f4) && !Float.isNaN(positiveInfinity) ? Float.compare(f4, positiveInfinity) : 1)
                    : 0;
                if (obj4 < 0) {
                    positiveInfinity = f4;
                    f = ((ShardRotationSampler)obj2).sampledDelta[0];
                    f2 = ((ShardRotationSampler)obj2).sampledDelta[1];
                }
            }
        }

        float[] sampledDelta = ((ShardRotationSampler)obj2).sampledDelta;
        sampledDelta[0] = f;
        float[] sampledDelta2 = ((ShardRotationSampler)obj2).sampledDelta;
        sampledDelta2[1] = f2;
    }

    public static void execStep101(Object obj) {
        ((ShardRotationSampler)obj).count568 = 1;
        float f = ((ShardRotationSampler)obj).random.nextFloat();
        int length = Array.getLength(ratioArray78);
        ((ShardRotationSampler)obj).count569 = length;
        int i = 0;

        while (true) {
            int length2 = Array.getLength(ratioArray78);
            if (i >= length2) {
                break;
            }

            float obj2 = ratioArray78[i];
            int i2 = f != obj2 ? (!Float.isNaN(f) && !Float.isNaN(obj2) ? Float.compare(f, obj2) : 1) : 0;
            if (i2 <= 0) {
                int obj3 = i + 1;
                ((ShardRotationSampler)obj).count569 = obj3;
                break;
            }

            i++;
        }

    }

    public static void execStep226(Object obj, float f, float f2, Object obj2, boolean flag) {
        boolean obj3 = flag;
        double d = ((double[])obj2)[0];
        double d2 = ((double[])obj2)[3];
        double d3 = (d + d2) * 0.5;
        double d4 = ((double[])obj2)[1];
        double d5 = ((double[])obj2)[4];
        double d6 = (d4 + d5) * 0.5;
        double d7 = ((double[])obj2)[2];
        double d8 = ((double[])obj2)[5];
        double d9 = (d7 + d8) * 0.5;
        double d10 = Math.max(Math.hypot(d3, d9), 0.05);
        float f3 = (float)Math.toDegrees(Math.atan2(d9, d3)) - 90.0F;
        float pitchToResult = pitchToImpl(d6, d10);
        double d11 = ((double[])obj2)[3];
        double d12 = ((double[])obj2)[0];
        float f4 = (float)Math.toDegrees(Math.atan2((d11 - d12) * 0.5, d10));
        float pitchToResult2 = pitchToImpl(((double[])obj2)[1], d10);
        float pitchToResult3 = pitchToImpl(((double[])obj2)[4], d10);
        float f5 = (pitchToResult2 - pitchToResult3) * 0.5F;
        boolean flag2 = ((ShardRotationSampler)obj).enabled198;
        float f7;
        if (flag2) {
            float obj4 = ((ShardRotationSampler)obj).ratio1159;
            float wrapResult = wrapImpl(f3 - obj4);
            float f6 = -45.0F;
            f7 = calcScalar52(wrapResult, f6, 45.0F);
        } else {
            f7 = 0.0F;
        }

        boolean obj5 = ((ShardRotationSampler)obj).enabled198;
        float f10;
        if (obj5) {
            float obj6 = ((ShardRotationSampler)obj).ratio1160;
            float f8 = pitchToResult - obj6;
            float f9 = -45.0F;
            f10 = calcScalar52(f8, f9, 45.0F);
        } else {
            f10 = 0.0F;
        }

        float[] features = ((ShardRotationSampler)obj).features;
        float f11 = wrapImpl(f3 - f) / 45.0F;
        features[0] = f11;
        float[] features2 = ((ShardRotationSampler)obj).features;
        float f12 = (pitchToResult - f2) / 30.0F;
        features2[1] = f12;
        float[] features3 = ((ShardRotationSampler)obj).features;
        float f13 = f4 / 20.0F;
        features3[2] = f13;
        float[] features4 = ((ShardRotationSampler)obj).features;
        float f14 = f5 / 30.0F;
        features4[3] = f14;
        float[] features5 = ((ShardRotationSampler)obj).features;
        float f15 = f7 / 10.0F;
        features5[4] = f15;
        float[] features6 = ((ShardRotationSampler)obj).features;
        float f16 = f10 / 5.0F;
        features6[5] = f16;
        float[] features7 = ((ShardRotationSampler)obj).features;
        float f17 = (float)Math.min(distanceImpl(obj2), 6.0) / 3.0F;
        features7[6] = f17;
        float[] features8 = ((ShardRotationSampler)obj).features;
        float f18 = f2 / 45.0F;
        features8[7] = f18;
        float[] features9 = ((ShardRotationSampler)obj).features;
        float f19 = ((ShardRotationSampler)obj).ratio1161 / 10.0F;
        float f20 = -8.0F;
        float f21 = calcScalar52(f19, f20, 8.0F);
        features9[8] = f21;
        float[] features10 = ((ShardRotationSampler)obj).features;
        float f22 = ((ShardRotationSampler)obj).ratio1162 / 5.0F;
        float f23 = -8.0F;
        float f24 = calcScalar52(f22, f23, 8.0F);
        features10[9] = f24;
        float[] features11 = ((ShardRotationSampler)obj).features;
        boolean rayHitsResult = rayHitsImpl(obj2, f, f2, 5.0);
        float f25;
        if (rayHitsResult) {
            f25 = 1.0F;
        } else {
            f25 = 0.0F;
        }

        features11[10] = f25;
        float[] features12 = ((ShardRotationSampler)obj).features;
        float f26 = Math.min(((ShardRotationSampler)obj).count567, 30) / 15.0F;
        features12[11] = f26;
        float[] features13 = ((ShardRotationSampler)obj).features;
        float f27;
        if (obj3) {
            f27 = 1.0F;
        } else {
            f27 = 0.0F;
        }

        float[] obj7;
        byte b;
        float f29;
        label50: {
            features13[12] = f27;
            float[] features14 = ((ShardRotationSampler)obj).features;
            features14[13] = 1.0F;
            obj7 = ((ShardRotationSampler)obj).features;
            b = 14;
            float f28 = ((ShardRotationSampler)obj).ratio1161;
            int i = f28 != 0.0F ? (!Float.isNaN(f28) && !Float.isNaN(0.0F) ? Float.compare(f28, 0.0F) : -1) : 0;
            if (i == 0) {
                float obj8 = ((ShardRotationSampler)obj).ratio1162;
                int i2 = obj8 != 0.0F ? (!Float.isNaN(obj8) && !Float.isNaN(0.0F) ? Float.compare(obj8, 0.0F) : -1) : 0;
                if (i2 == 0) {
                    f29 = 1.0F;
                    break label50;
                }
            }

            f29 = 0.0F;
        }

        obj7[b] = f29;
        ((ShardRotationSampler)obj).ratio1159 = f3;
        ((ShardRotationSampler)obj).ratio1160 = pitchToResult;
        ((ShardRotationSampler)obj).enabled198 = true;
        int i3 = Math.min(((ShardRotationSampler)obj).count567 + 1, 31);
        ((ShardRotationSampler)obj).count567 = i3;
    }

    public static float calcScalar52(float f, float f2, float f3) {
        float obj = f2;
        int i = f != f2 ? (!Float.isNaN(f) && !Float.isNaN(f2) ? Float.compare(f, f2) : 1) : 0;
        if (i >= 0) {
            obj = Math.min(f, f3);
        }

        return obj;
    }

    public static boolean evalCheck218(Object obj, float f, float f2, Object obj2, float f3, int i, double d) {
        Object obj3 = obj;
        float f4 = f;
        float f5 = f2;
        Object obj4 = obj2;
        float f6 = f3;
        int i2 = i;
        double d2 = d;
        float f7 = 0.0F;
        byte b;
        if (i <= 0) {
            b = 8;
        } else {
            if (i > 2) {
                return false;
            }

            b = 4;
            f7 = missImpl(obj2, f, f2);
        }

        boolean obj5 = false;
        boolean flag = false;
        float f8 = 0.0F;
        float f9 = 0.0F;
        int i3 = 0;

        while (true) {
            if (i3 >= b) {
                float[] sampledDelta = ((ShardRotationSampler)obj3).sampledDelta;
                sampledDelta[0] = f8;
                float[] sampledDelta2 = ((ShardRotationSampler)obj3).sampledDelta;
                sampledDelta2[1] = f9;
                return obj5;
            }

            ShardRotationNetwork network = ((ShardRotationSampler)obj3).network;
            ShardRotationNetwork$State state = ((ShardRotationSampler)obj3).state;
            Random random = ((ShardRotationSampler)obj3).random;
            float[] sampledDelta3 = ((ShardRotationSampler)obj3).sampledDelta;
            ShardRotationNetwork.sampleImpl(network, state, random, 1.0F, sampledDelta3);
            if (Float.isFinite(((ShardRotationSampler)obj3).sampledDelta[0]) && Float.isFinite(((ShardRotationSampler)obj3).sampledDelta[1])) {
                float obj6 = ((ShardRotationSampler)obj3).sampledDelta[0];
                float f10 = ((ShardRotationSampler)obj3).sampledDelta[1];
                float f11 = calcScalar6(obj3, obj6, f10);
                int i4 = f11 != 0.0F ? (!Float.isNaN(f11) && !Float.isNaN(0.0F) ? Float.compare(f11, 0.0F) : -1) : 0;
                if (i4 <= 0) {
                    if (!flag) {
                        obj5 = true;
                        flag = true;
                        f8 = ((ShardRotationSampler)obj3).sampledDelta[0];
                        f9 = ((ShardRotationSampler)obj3).sampledDelta[1];
                    }

                    float obj7;
                    float f12;
                    label96: {
                        obj7 = f4;
                        f12 = f5;
                        float f13 = ((ShardRotationSampler)obj3).sampledDelta[0];
                        int i5 = f13 != 0.0F ? (!Float.isNaN(f13) && !Float.isNaN(0.0F) ? Float.compare(f13, 0.0F) : -1) : 0;
                        if (i5 == 0) {
                            float obj8 = ((ShardRotationSampler)obj3).sampledDelta[1];
                            int i6 = obj8 != 0.0F ? (!Float.isNaN(obj8) && !Float.isNaN(0.0F) ? Float.compare(obj8, 0.0F) : -1) : 0;
                            if (i6 == 0) {
                                break label96;
                            }
                        }

                        float obj9 = ((ShardRotationSampler)obj3).sampledDelta[0];
                        float f14 = ((ShardRotationSampler)obj3).ratio1164;
                        float quantizeResult = quantizeImpl(obj9 + f14, f6);
                        obj7 = f4 + quantizeResult;
                        float f15 = ((ShardRotationSampler)obj3).sampledDelta[1];
                        float f16 = ((ShardRotationSampler)obj3).ratio1165;
                        float quantizeResult2 = quantizeImpl(f15 + f16, f6);
                        float f17 = f5 + quantizeResult2;
                        float f18 = -90.0F;
                        f12 = calcScalar52(f17, f18, 90.0F);
                    }

                    if (i2 <= 0) {
                        if (rayHitsImpl(obj4, obj7, f12, d2)) {
                            break;
                        }
                    } else {
                        int obj10 = f7 != 0.0F ? (!Float.isNaN(f7) && !Float.isNaN(0.0F) ? Float.compare(f7, 0.0F) : -1) : 0;
                        if (obj10 == 0) {
                            break;
                        }

                        float missResult = missImpl(obj4, obj7, f12);
                        int i7 = missResult != f7 ? (!Float.isNaN(missResult) && !Float.isNaN(f7) ? Float.compare(missResult, f7) : 1) : 0;
                        if (i7 < 0) {
                            break;
                        }
                    }
                }
            }

            i3++;
        }

        return true;
    }

    public static float calcScalar6(Object obj, float f, float f2) {
        float obj3;
        boolean flag;
        label134: {
            double obj2 = ((ShardRotationSampler)obj).ratio1161;
            double d = ((ShardRotationSampler)obj).ratio1162;
            obj3 = (float)Math.hypot(obj2, d);
            if (((ShardRotationSampler)obj).enabled199) {
                int obj4 = ((ShardRotationSampler)obj).count568;
                int i = ((ShardRotationSampler)obj).count569;
                if (obj4 >= i) {
                    float obj5 = ((ShardRotationSampler)obj).features[10];
                    int i2 = obj5 != 0.0F ? (!Float.isNaN(obj5) && !Float.isNaN(0.0F) ? Float.compare(obj5, 0.0F) : -1) : 0;
                    if (i2 == 0) {
                        flag = true;
                        break label134;
                    }
                }
            }

            flag = false;
        }

        double obj6 = f;
        double d2 = f2;
        float f3 = (float)Math.hypot(obj6, d2);
        float f4 = ((ShardRotationSampler)obj).ratio1161;
        double d3 = f - f4;
        float f5 = ((ShardRotationSampler)obj).ratio1162;
        double d4 = f2 - f5;
        float f6 = (float)Math.hypot(d3, d4);
        float envelopeResult = envelopeImpl(ratioArray76, obj3);
        float f7 = f3 - envelopeResult;
        float f8 = Math.max(0.0F, f7);
        float envelopeResult2 = envelopeImpl(ratioArray77, obj3);
        float f9 = f6 - envelopeResult2;
        float f10 = Math.max(0.0F, f9);
        float f11 = f8 + f10;
        int i3 = obj3 != 32.0F ? (!Float.isNaN(obj3) && !Float.isNaN(32.0F) ? Float.compare(obj3, 32.0F) : -1) : 0;
        float f12;
        if (i3 >= 0) {
            float obj7 = 0.38F - f3;
            f12 = Math.max(0.0F, obj7);
        } else {
            f12 = 0.0F;
        }

        float obj10;
        float f13;
        label108: {
            f13 = f11 + f12;
            int i4 = obj3 != 0.0F ? (!Float.isNaN(obj3) && !Float.isNaN(0.0F) ? Float.compare(obj3, 0.0F) : -1) : 0;
            if (i4 == 0) {
                float obj8 = ((ShardRotationSampler)obj).ratio1163;
                int i5 = obj8 != 2.0F ? (!Float.isNaN(obj8) && !Float.isNaN(2.0F) ? Float.compare(obj8, 2.0F) : -1) : 0;
                if (i5 >= 0) {
                    float obj9 = f3 - 4.0F;
                    obj10 = Math.max(0.0F, obj9);
                    break label108;
                }
            }

            obj10 = 0.0F;
        }

        float obj11;
        float f15;
        label90: {
            obj11 = f13 + obj10;
            float f14 = ((ShardRotationSampler)obj).ratio1163;
            int i6 = f14 != 1.0F ? (!Float.isNaN(f14) && !Float.isNaN(1.0F) ? Float.compare(f14, 1.0F) : 1) : 0;
            if (i6 <= 0) {
                int obj12 = obj3 != 8.0F ? (!Float.isNaN(obj3) && !Float.isNaN(8.0F) ? Float.compare(obj3, 8.0F) : -1) : 0;
                if (obj12 >= 0) {
                    float obj13 = 1.0F - f3;
                    f15 = Math.max(0.0F, obj13);
                    break label90;
                }
            }

            f15 = 0.0F;
        }

        float obj14;
        byte b;
        label78: {
            obj14 = obj11 + f15;
            if (flag) {
                int obj15 = f3 != 0.0F ? (!Float.isNaN(f3) && !Float.isNaN(0.0F) ? Float.compare(f3, 0.0F) : -1) : 0;
                if (obj15 == 0) {
                    b = 1;
                    break label78;
                }
            }

            b = 0;
        }

        float obj16 = b;
        return obj14 + obj16;
    }

    static {
        float[] obj = new float[]{0.0F, 0.75F, 1.5F, 3.0F, 6.0F, 12.0F, 24.0F, 48.0F, 96.0F};
        ratioArray75 = obj;
        float[] floats = new float[]{17.2F, 25.2F, 26.7F, 34.3F, 41.4F, 54.4F, 75.3F, 112.5F, 164.3F};
        ratioArray76 = floats;
        float[] floats2 = new float[]{17.2F, 24.4F, 27.2F, 31.2F, 35.8F, 47.1F, 57.7F, 78.2F, 286.1F};
        ratioArray77 = floats2;
        float[] floats3 = new float[]{0.408F, 0.592F, 0.767F, 0.899F, 0.955F, 0.979F, 0.986F, 1.0F};
        ratioArray78 = floats3;
    }
}
