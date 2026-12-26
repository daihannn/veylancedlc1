package ru.veylance.client.neuro;
import ru.veylance.client.module.combat.killaura.AimMath;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import ru.veylance.client.util.Exceptions;

public final class NeuroMotionReplay {
    private static final int[] FEATURE_INDICES;
    private static final float[] FEATURE_WEIGHTS;
    public static final int FEATURE_COUNT;
    public static final int MAX_SAMPLES = 40000;
    public static final float ratio1263 = 1.8F;
    private static final int MAX_CANDIDATES = 16;
    private static final int RECENT_COUNT = 8;
    private static final int count585 = 12;
    private static final float ratio1264 = 32.0F;
    private final float[] featureMean;
    private final float[] featureScales;
    private final float[] standardizedFeatures;
    private final float[] yawDeltas;
    private final float[] pitchDeltas;
    private final int[] successorIndexes;
    private final int sampleCount;
    private float fallbackCost;

    private NeuroMotionReplay(int i) {
        int featureCount = FEATURE_COUNT;
        this.featureMean = new float[featureCount];
        int featureCount2 = FEATURE_COUNT;
        this.featureScales = new float[featureCount2];
        this.fallbackCost = Float.POSITIVE_INFINITY;
        this.sampleCount = i;
        int featureCount3 = FEATURE_COUNT;
        int i2 = i * featureCount3;
        this.standardizedFeatures = new float[i2];
        this.yawDeltas = new float[i];
        this.pitchDeltas = new float[i];
        this.successorIndexes = new int[i];
    }

    public int size() {
        Object instance = this;
        return ((NeuroMotionReplay)instance).sampleCount;
        }

    public float fallbackCost() {
        Object instance = this;
        return ((NeuroMotionReplay)instance).fallbackCost;
        }

    public static NeuroMotionReplay build(List sequences_arg, long seed) {
        Object sequences = sequences_arg;
        int i = AimMath.calcNum138(sequences, true);
        boolean flag = i >= 100;
        if (!flag) {
            i = AimMath.calcNum138(sequences, false);
        }

        int obj = i - 40000;
        int i2 = Math.max(0, obj);
        int i3 = i - i2;
        NeuroMotionReplay neuroMotionReplay = new NeuroMotionReplay(i3);
        float[] floats = new float[29];
        int sampleCount = neuroMotionReplay.sampleCount;
        int featureCount = FEATURE_COUNT;
        int i4 = sampleCount * featureCount;
        float[] floats2 = new float[i4];
        int sampleCount2 = neuroMotionReplay.sampleCount;
        int[] ints = new int[sampleCount2];
        int i5 = 0;
        int i6 = 0;
        int i7 = 0;

        for (Object obj2 : (List)sequences) {
            List obj3 = (List)obj2;

            for (int i8 = 0; i8 < 2; i8++) {
                AimMath.History history = new AimMath.History();
                Object obj5;
                if (i8 == 0) {
                    Object obj4 = obj3.get(0);
                    obj5 = (NeuroRotationSample)obj4;
                } else {
                    Object obj6 = obj3.get(0);
                    obj5 = NeuroRotationSample.mirroredImpl((NeuroRotationSample)obj6);
                }

                float targetYawResult = NeuroRotationSample.targetYawImpl(obj5);
                float targetPitchResult = NeuroRotationSample.targetPitchImpl(obj5);
                AimMath.History.seedImpl(history, targetYawResult, targetPitchResult);
                int i9 = -1;
                int i10 = 1;

                while (true) {
                    int obj7 = obj3.size();
                    if (i10 >= obj7) {
                        break;
                    }

                    Object obj9;
                    if (i8 == 0) {
                        Object obj8 = obj3.get(i10);
                        obj9 = (NeuroRotationSample)obj8;
                    } else {
                        Object obj10 = obj3.get(i10);
                        obj9 = NeuroRotationSample.mirroredImpl((NeuroRotationSample)obj10);
                    }

                    float obj11;
                    boolean flag2;
                    float f;
                    label107: {
                        float yawResult = NeuroRotationSample.yawImpl(obj5);
                        float pitchResult = NeuroRotationSample.pitchImpl(obj5);
                        float targetYawResult2 = NeuroRotationSample.targetYawImpl(obj9);
                        float targetPitchResult2 = NeuroRotationSample.targetPitchImpl(obj9);
                        float sizeYawResult = NeuroRotationSample.sizeYawImpl(obj9);
                        float sizePitchResult = NeuroRotationSample.sizePitchImpl(obj9);
                        float distanceResult = NeuroRotationSample.distanceImpl(obj9);
                        float cooldownResult = NeuroRotationSample.cooldownImpl(obj5);
                        boolean groundResult = NeuroRotationSample.groundImpl(obj5);
                        AimMath.History.featuresImpl(
                            history,
                            yawResult,
                            pitchResult,
                            targetYawResult2,
                            targetPitchResult2,
                            sizeYawResult,
                            sizePitchResult,
                            distanceResult,
                            cooldownResult,
                            groundResult,
                            floats
                        );
                        float yawResult2 = NeuroRotationSample.yawImpl(obj9);
                        float yawResult3 = NeuroRotationSample.yawImpl(obj5);
                        f = AimMath.wrapDegrees(yawResult2 - yawResult3);
                        float pitchResult2 = NeuroRotationSample.pitchImpl(obj9);
                        float pitchResult3 = NeuroRotationSample.pitchImpl(obj5);
                        obj11 = pitchResult2 - pitchResult3;
                        float targetYawResult3 = NeuroRotationSample.targetYawImpl(obj9);
                        float yawResult4 = NeuroRotationSample.yawImpl(obj5);
                        float f2 = AimMath.wrapDegrees(targetYawResult3 - yawResult4);
                        float targetPitchResult3 = NeuroRotationSample.targetPitchImpl(obj9);
                        float pitchResult4 = NeuroRotationSample.pitchImpl(obj5);
                        float f3 = targetPitchResult3 - pitchResult4;
                        if (flag) {
                            float sizeYawResult2 = NeuroRotationSample.sizeYawImpl(obj9);
                            float sizePitchResult2 = NeuroRotationSample.sizePitchImpl(obj9);
                            if (!AimMath.check115(f2, f3, f, obj11, sizeYawResult2, sizePitchResult2)) {
                                flag2 = false;
                                break label107;
                            }
                        }

                        flag2 = true;
                    }

                    if (!flag2) {
                        i9 = -1;
                    } else if (i6++ < i2) {
                        i9 = -1;
                    } else {
                        int obj12 = 0;

                        while (true) {
                            int featureCount7 = FEATURE_COUNT;
                            if (obj12 >= featureCount7) {
                                float[] yawDeltas = neuroMotionReplay.yawDeltas;
                                yawDeltas[i5] = f;
                                float[] pitchDeltas = neuroMotionReplay.pitchDeltas;
                                pitchDeltas[i5] = obj11;
                                int[] successorIndexes = neuroMotionReplay.successorIndexes;
                                successorIndexes[i5] = -1;
                                if (i9 >= 0) {
                                    int[] successorIndexes2 = neuroMotionReplay.successorIndexes;
                                    successorIndexes2[i9] = i5;
                                }

                                ints[i5] = i7;
                                i9 = i5++;
                                break;
                            }

                            int featureCount8 = FEATURE_COUNT;
                            int i11 = i5 * featureCount8 + obj12;
                            int i12 = FEATURE_INDICES[obj12];
                            float f4 = floats[i12];
                            floats2[i11] = f4;
                            obj12++;
                        }
                    }

                    float targetYawResult4 = NeuroRotationSample.targetYawImpl(obj9);
                    float targetPitchResult4 = NeuroRotationSample.targetPitchImpl(obj9);
                    AimMath.History.execStep195(history, f, obj11, targetYawResult4, targetPitchResult4);
                    if (NeuroRotationSample.attackImpl(obj9)) {
                        AimMath.History.execStep67(history);
                    }

                    obj5 = obj9;
                    i10++;
                }
            }

            i7++;
        }

        int obj13 = 0;

        while (true) {
            int featureCount2 = FEATURE_COUNT;
            if (obj13 >= featureCount2) {
                int obj15 = 0;

                while (true) {
                    int sampleCount3 = neuroMotionReplay.sampleCount;
                    if (obj15 >= sampleCount3) {
                        Random random = new Random(seed);
                        float fallbackCost = calcScalar115(neuroMotionReplay, ints, random);
                        neuroMotionReplay.fallbackCost = fallbackCost;
                        return (NeuroMotionReplay)(neuroMotionReplay);
                    }

                    int obj16 = 0;

                    while (true) {
                        int featureCount3 = FEATURE_COUNT;
                        if (obj16 >= featureCount3) {
                            obj15++;
                            break;
                        }

                        float[] standardizedFeatures = neuroMotionReplay.standardizedFeatures;
                        int featureCount4 = FEATURE_COUNT;
                        int i15 = obj15 * featureCount4 + obj16;
                        int featureCount5 = FEATURE_COUNT;
                        int i16 = obj15 * featureCount5 + obj16;
                        float f7 = floats2[i16];
                        float f8 = neuroMotionReplay.featureMean[obj16];
                        float f9 = f7 - f8;
                        float f10 = neuroMotionReplay.featureScales[obj16];
                        float f11 = f9 * f10;
                        standardizedFeatures[i15] = f11;
                        obj16++;
                    }
                }
            }

            double obj14 = 0.0;
            double d = 0.0;
            int i13 = 0;

            while (true) {
                int sampleCount4 = neuroMotionReplay.sampleCount;
                if (i13 >= sampleCount4) {
                    int sampleCount5 = neuroMotionReplay.sampleCount;
                    double d4;
                    if (sampleCount5 == 0) {
                        d4 = 0.0;
                    } else {
                        double sampleCount6 = neuroMotionReplay.sampleCount;
                        d4 = obj14 / sampleCount6;
                    }

                    int sampleCount7 = neuroMotionReplay.sampleCount;
                    double d5;
                    if (sampleCount7 == 0) {
                        d5 = 1.0;
                    } else {
                        double sampleCount8 = neuroMotionReplay.sampleCount;
                        double d6 = d / sampleCount8;
                        double d7 = d4 * d4;
                        double d8 = d6 - d7;
                        d5 = Math.max(0.0, d8);
                    }

                    float[] featureMean = neuroMotionReplay.featureMean;
                    float f5 = (float)d4;
                    featureMean[obj13] = f5;
                    float[] featureScales = neuroMotionReplay.featureScales;
                    double d9 = FEATURE_WEIGHTS[obj13];
                    double d10 = Math.sqrt(Math.max(d5, 1.0E-6));
                    float f6 = (float)(d9 / d10);
                    featureScales[obj13] = f6;
                    obj13++;
                    break;
                }

                int featureCount6 = FEATURE_COUNT;
                int i14 = i13 * featureCount6 + obj13;
                double d2 = floats2[i14];
                obj14 += d2;
                double d3 = d2 * d2;
                d += d3;
                i13++;
            }
        }
        }

    public boolean sample(float[] features, NeuroMotionReplay.Cursor cursor, boolean allowStationary, float[] output) {
        return sampleImpl(this, features, cursor, allowStationary, output);
    }

    public boolean sampleConstrained(
        float[] features,
        NeuroMotionReplay.Cursor cursor,
        float yawError,
        float pitchError,
        float yawHalfSize,
        float pitchHalfSize,
        boolean allowStationary,
        boolean urgent,
        float[] output
    ) {
        return sampleConstrainedImpl(this, features, cursor, yawError, pitchError, yawHalfSize, pitchHalfSize, allowStationary, urgent, output);
    }

    public void write(DataOutputStream output) throws IOException {
        try {
            execStep525(this, output);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static NeuroMotionReplay read(DataInputStream input) throws IOException {
        try {
            return (NeuroMotionReplay)resolveObject290(input);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject290(Object obj) throws IOException {
        try {
            try {
                Object obj2 = obj;
                int i = ((DataInputStream)obj).readInt();
                int i2 = ((DataInputStream)obj).readInt();
                if (i >= 0 && i <= 40000) {
                    int featureCount = FEATURE_COUNT;
                    if (i2 == featureCount) {
                        NeuroMotionReplay neuroMotionReplay = new NeuroMotionReplay(i);
                        float fallbackCost = ((DataInputStream)obj).readFloat();
                        neuroMotionReplay.fallbackCost = fallbackCost;
                        if (!Float.isNaN(neuroMotionReplay.fallbackCost)) {
                            float fallbackCost2 = neuroMotionReplay.fallbackCost;
                            int i3 = fallbackCost2 != 0.0F
                                ? (!Float.isNaN(fallbackCost2) && !Float.isNaN(0.0F) ? Float.compare(fallbackCost2, 0.0F) : 1)
                                : 0;
                            if (i3 >= 0) {
                                float[] featureMean = neuroMotionReplay.featureMean;
                                execStep656(obj, featureMean);
                                float[] featureScales = neuroMotionReplay.featureScales;
                                execStep656(obj, featureScales);
                                float[] standardizedFeatures = neuroMotionReplay.standardizedFeatures;
                                execStep656(obj, standardizedFeatures);
                                int i4 = 0;

                                while (true) {
                                    if (i4 >= i) {
                                        return neuroMotionReplay;
                                    }

                                    float[] yawDeltas = neuroMotionReplay.yawDeltas;
                                    float f = ((DataInputStream)obj2).readFloat();
                                    yawDeltas[i4] = f;
                                    float[] pitchDeltas = neuroMotionReplay.pitchDeltas;
                                    float f2 = ((DataInputStream)obj2).readFloat();
                                    pitchDeltas[i4] = f2;
                                    int[] successorIndexes = neuroMotionReplay.successorIndexes;
                                    int i5 = ((DataInputStream)obj2).readInt();
                                    successorIndexes[i4] = i5;
                                    if (!Float.isFinite(neuroMotionReplay.yawDeltas[i4]) || !Float.isFinite(neuroMotionReplay.pitchDeltas[i4])) {
                                        break;
                                    }

                                    float obj3 = Math.abs(neuroMotionReplay.yawDeltas[i4]);
                                    int i6 = obj3 != 180.0F ? (!Float.isNaN(obj3) && !Float.isNaN(180.0F) ? Float.compare(obj3, 180.0F) : -1) : 0;
                                    if (i6 > 0) {
                                        break;
                                    }

                                    float obj4 = Math.abs(neuroMotionReplay.pitchDeltas[i4]);
                                    int i7 = obj4 != 180.0F ? (!Float.isNaN(obj4) && !Float.isNaN(180.0F) ? Float.compare(obj4, 180.0F) : -1) : 0;
                                    if (i7 > 0 || neuroMotionReplay.successorIndexes[i4] < -1 || neuroMotionReplay.successorIndexes[i4] >= i) {
                                        break;
                                    }

                                    i4++;
                                }

                                String obj5 = ("испорченное движение #" + i4);
                                throw Exceptions.rethrow(new IOException(obj5));
                            }
                        }

                        throw Exceptions.rethrow(new IOException("испорченный порог"));
                    }
                }

                throw Exceptions.rethrow(new IOException("испорченная запись движений в модели"));
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep525(Object obj, Object obj2) throws IOException {
        try {
            Object obj3 = obj;
            Object obj4 = obj2;
            int sampleCount = ((NeuroMotionReplay)obj).sampleCount;
            ((DataOutputStream)obj2).writeInt(sampleCount);
            int featureCount = FEATURE_COUNT;
            ((DataOutputStream)obj2).writeInt(featureCount);
            float fallbackCost = ((NeuroMotionReplay)obj).fallbackCost;
            ((DataOutputStream)obj2).writeFloat(fallbackCost);
            float[] featureMean = ((NeuroMotionReplay)obj).featureMean;
            int length = Array.getLength(featureMean);

            for (int i = 0; i < length; i++) {
                float obj5 = featureMean[i];
                ((DataOutputStream)obj4).writeFloat(obj5);
            }

            float[] featureScales = ((NeuroMotionReplay)obj).featureScales;
            int length2 = Array.getLength(featureScales);

            for (int i2 = 0; i2 < length2; i2++) {
                float obj6 = featureScales[i2];
                ((DataOutputStream)obj4).writeFloat(obj6);
            }

            float[] standardizedFeatures = ((NeuroMotionReplay)obj).standardizedFeatures;
            int length3 = Array.getLength(standardizedFeatures);

            for (int i3 = 0; i3 < length3; i3++) {
                float obj7 = standardizedFeatures[i3];
                ((DataOutputStream)obj4).writeFloat(obj7);
            }

            int obj8 = 0;

            while (true) {
                int sampleCount2 = ((NeuroMotionReplay)obj3).sampleCount;
                if (obj8 >= sampleCount2) {
                    return;
                }

                float obj9 = ((NeuroMotionReplay)obj3).yawDeltas[obj8];
                ((DataOutputStream)obj4).writeFloat(obj9);
                float f = ((NeuroMotionReplay)obj3).pitchDeltas[obj8];
                ((DataOutputStream)obj4).writeFloat(f);
                int i4 = ((NeuroMotionReplay)obj3).successorIndexes[obj8];
                ((DataOutputStream)obj4).writeInt(i4);
                obj8++;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static boolean sampleConstrainedImpl(
        Object instance,
        Object features,
        Object cursor,
        float yawError,
        float pitchError,
        float yawHalfSize,
        float pitchHalfSize,
        boolean allowStationary,
        boolean urgent,
        Object output
    ) {
        Object obj = instance;
        Object obj2 = features;
        Object obj3 = cursor;
        float f = yawError;
        float f2 = pitchError;
        float f3 = yawHalfSize;
        float f4 = pitchHalfSize;
        boolean flag = allowStationary;
        boolean flag2 = urgent;
        if (((NeuroMotionReplay)instance).sampleCount == 0) {
            return false;
        }

        float[] obj4 = NeuroMotionReplay.Cursor.readQueryFeatures((NeuroMotionReplay.Cursor)cursor);
        int i = 0;

        while (true) {
            int featureCount = FEATURE_COUNT;
            if (i >= featureCount) {
                float obj6 = Math.min(((NeuroMotionReplay)obj).fallbackCost, 32.0F);
                int[] ints = NeuroMotionReplay.Cursor.readCandidateIndexes((NeuroMotionReplay.Cursor)cursor);
                float[] floats = NeuroMotionReplay.Cursor.readCandidateCosts((NeuroMotionReplay.Cursor)cursor);
                int i2 = 0;
                float f10 = obj6;
                int i3 = 0;
                int i4 = 0;

                while (true) {
                    int sampleCount = ((NeuroMotionReplay)obj).sampleCount;
                    if (i4 >= sampleCount) {
                        int obj11 = -1;
                        float positiveInfinity = Float.POSITIVE_INFINITY;

                        for (int i10 = 0; i10 < i2; i10++) {
                            int obj12 = ints[i10];
                            float f12 = floats[i10];
                            float f13 = ((NeuroMotionReplay)obj).yawDeltas[obj12];
                            float f14 = ((NeuroMotionReplay)obj).pitchDeltas[obj12];
                            float f15 = AimMath.calcScalar53(f12, f13, f14, f, f2, f3, f4, flag2);
                            int i11 = f15 != positiveInfinity
                                ? (!Float.isNaN(f15) && !Float.isNaN(positiveInfinity) ? Float.compare(f15, positiveInfinity) : 1)
                                : 0;
                            if (i11 < 0) {
                                positiveInfinity = f15;
                                obj11 = obj12;
                            }
                        }

                        int obj13 = obj11;
                        int i13;
                        if (NeuroMotionReplay.Cursor.readIndex((NeuroMotionReplay.Cursor)obj3) >= 0
                            && NeuroMotionReplay.Cursor.readRun((NeuroMotionReplay.Cursor)obj3) < 12) {
                            int[] successorIndexes = ((NeuroMotionReplay)obj).successorIndexes;
                            int i12 = NeuroMotionReplay.Cursor.readIndex((NeuroMotionReplay.Cursor)obj3);
                            i13 = successorIndexes[i12];
                        } else {
                            i13 = -1;
                        }

                        if (i13 >= 0 && i13 != obj11) {
                            boolean recentIndex = NeuroMotionReplay.Cursor.isRecentIndexImpl(obj3, i13);
                            label131:
                            if (!recentIndex) {
                                if (!flag) {
                                    float obj14 = ((NeuroMotionReplay)obj).yawDeltas[i13];
                                    float f16 = ((NeuroMotionReplay)obj).pitchDeltas[i13];
                                    if (AimMath.check116(obj14, f16)) {
                                        break label131;
                                    }
                                }

                                float obj15 = calcScalar22(obj, obj4, i13, obj6);
                                int i14 = obj15 != obj6 ? (!Float.isNaN(obj15) && !Float.isNaN(obj6) ? Float.compare(obj15, obj6) : 1) : 0;
                                if (i14 < 0) {
                                    float obj16 = ((NeuroMotionReplay)obj).yawDeltas[i13];
                                    float f17 = ((NeuroMotionReplay)obj).pitchDeltas[i13];
                                    float f18 = AimMath.calcScalar53(obj15, obj16, f17, f, f2, f3, f4, flag2);
                                    boolean finite = Float.isFinite(f18);
                                    label118:
                                    if (finite) {
                                        if (obj11 >= 0) {
                                            float obj17 = positiveInfinity + 1.8F;
                                            int i15 = f18 != obj17
                                                ? (!Float.isNaN(f18) && !Float.isNaN(obj17) ? Float.compare(f18, obj17) : 1)
                                                : 0;
                                            if (i15 > 0) {
                                                break label118;
                                            }
                                        }

                                        obj13 = i13;
                                    }
                                }
                            }
                        }

                        if (obj13 < 0) {
                            NeuroMotionReplay.Cursor.resetImpl(obj3);
                            return false;
                        }

                        int obj18;
                        if (obj13 == i13) {
                            obj18 = NeuroMotionReplay.Cursor.readRun((NeuroMotionReplay.Cursor)obj3) + 1;
                        } else {
                            obj18 = 1;
                        }

                        NeuroMotionReplay.Cursor.writeValue582((NeuroMotionReplay.Cursor)obj3, obj18);
                        NeuroMotionReplay.Cursor.writeValue584((NeuroMotionReplay.Cursor)obj3, obj13);
                        NeuroMotionReplay.Cursor.rememberIndexImpl(obj3, obj13);
                        float f19 = ((NeuroMotionReplay)obj).yawDeltas[obj13];
                        ((float[])output)[0] = f19;
                        float f20 = ((NeuroMotionReplay)obj).pitchDeltas[obj13];
                        ((float[])output)[1] = f20;
                        return true;
                    }

                    label207: {
                        if (!flag) {
                            float obj7 = ((NeuroMotionReplay)obj).yawDeltas[i4];
                            float f11 = ((NeuroMotionReplay)obj).pitchDeltas[i4];
                            if (AimMath.check116(obj7, f11)) {
                                break label207;
                            }
                        }

                        if (!NeuroMotionReplay.Cursor.isRecentIndexImpl(obj3, i4)) {
                            float obj8 = calcScalar22(obj, obj4, i4, f10);
                            int i5 = obj8 != f10 ? (!Float.isNaN(obj8) && !Float.isNaN(f10) ? Float.compare(obj8, f10) : -1) : 0;
                            if (i5 < 0) {
                                if (i2 < 16) {
                                    ints[i2] = i4;
                                    floats[i2] = obj8;
                                    if (++i2 == 16) {
                                        f10 = floats[0];
                                        i3 = 0;

                                        for (int i6 = 1; i6 < 16; i6++) {
                                            float obj9 = floats[i6];
                                            int i7 = obj9 != f10 ? (!Float.isNaN(obj9) && !Float.isNaN(f10) ? Float.compare(obj9, f10) : -1) : 0;
                                            if (i7 > 0) {
                                                f10 = floats[i6];
                                                i3 = i6;
                                            }
                                        }
                                    }
                                } else {
                                    ints[i3] = i4;
                                    floats[i3] = obj8;
                                    f10 = floats[0];
                                    i3 = 0;

                                    for (int i8 = 1; i8 < 16; i8++) {
                                        float obj10 = floats[i8];
                                        int i9 = obj10 != f10 ? (!Float.isNaN(obj10) && !Float.isNaN(f10) ? Float.compare(obj10, f10) : -1) : 0;
                                        if (i9 > 0) {
                                            f10 = floats[i8];
                                            i3 = i8;
                                        }
                                    }
                                }
                            }
                        }
                    }

                    i4++;
                }
            }

            int obj5 = FEATURE_INDICES[i];
            float f5 = ((float[])obj2)[obj5];
            float f6 = ((NeuroMotionReplay)obj).featureMean[i];
            float f7 = f5 - f6;
            float f8 = ((NeuroMotionReplay)obj).featureScales[i];
            float f9 = f7 * f8;
            obj4[i] = f9;
            i++;
        }
    }

    public static boolean sampleImpl(Object instance, Object features, Object cursor, boolean allowStationary, Object output) {
        return sampleConstrainedImpl(instance, features, cursor, 0.0F, 0.0F, 180.0F, 180.0F, allowStationary, false, output);
    }

    public static float calcScalar22(Object obj, Object obj2, int i, float f) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f2 = f;
        float f3 = 0.0F;
        int featureCount = FEATURE_COUNT;
        int i2 = i * featureCount;
        int i3 = 0;

        while (true) {
            int featureCount2 = FEATURE_COUNT;
            if (i3 >= featureCount2) {
                return f3;
            }

            float obj5 = ((float[])obj4)[i3];
            float[] standardizedFeatures = ((NeuroMotionReplay)obj3).standardizedFeatures;
            int i4 = i2 + i3;
            float f4 = standardizedFeatures[i4];
            float f5 = obj5 - f4;
            float f6 = f5 * f5;
            f3 += f6;
            int i5 = f3 != f2 ? (!Float.isNaN(f3) && !Float.isNaN(f2) ? Float.compare(f3, f2) : -1) : 0;
            if (i5 >= 0) {
                return f3;
            }

            i3++;
        }
    }

    public static void execStep656(Object obj, Object obj2) {
        try {
            try {
                Object obj3 = obj;
                Object obj4 = obj2;
                int i = 0;

                while (true) {
                    int length = Array.getLength(obj4);
                    if (i >= length) {
                        return;
                    }

                    float obj5 = ((DataInputStream)obj3).readFloat();
                    if (!Float.isFinite(obj5)) {
                        throw Exceptions.rethrow(new IOException("в записи движений nan/inf"));
                    }

                    ((float[])obj4)[i] = obj5;
                    i++;
                }
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static float calcScalar115(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        if (((NeuroMotionReplay)obj).sampleCount < 100) {
            return Float.POSITIVE_INFINITY;
        }

        int sampleCount = ((NeuroMotionReplay)obj).sampleCount;
        int i = Math.min(1500, sampleCount);
        float[] floats = new float[i];
        int featureCount = FEATURE_COUNT;
        float[] floats2 = new float[featureCount];

        for (int i2 = 0; i2 < i; i2++) {
            int sampleCount2 = ((NeuroMotionReplay)obj4).sampleCount;
            int i3 = ((Random)obj6).nextInt(sampleCount2);
            float[] standardizedFeatures = ((NeuroMotionReplay)obj4).standardizedFeatures;
            int featureCount2 = FEATURE_COUNT;
            int i4 = i3 * featureCount2;
            int featureCount3 = FEATURE_COUNT;
            System.arraycopy(standardizedFeatures, i4, floats2, 0, featureCount3);
            float positiveInfinity = Float.POSITIVE_INFINITY;
            int i5 = 0;

            while (true) {
                int sampleCount3 = ((NeuroMotionReplay)obj4).sampleCount;
                if (i5 >= sampleCount3) {
                    floats[i2] = positiveInfinity;
                    break;
                }

                int obj7 = ((int[])obj5)[i5];
                int i6 = ((int[])obj5)[i3];
                if (obj7 != i6) {
                    float obj8 = calcScalar22(obj4, floats2, i5, positiveInfinity);
                    positiveInfinity = Math.min(positiveInfinity, obj8);
                }

                i5++;
            }
        }

        Arrays.sort(floats);
        int i7 = (int)(i * 0.9F) - 1;
        int i8 = Math.max(0, i7);
        float f = floats[i8];
        boolean finite = Float.isFinite(f);
        float f2;
        if (finite) {
            f2 = f * 1.4F + 0.5F;
        } else {
            f2 = Float.POSITIVE_INFINITY;
        }

        return f2;
    }

    static {
        try {
            int[] featureIndices = new int[]{2, 3, 0, 1, 4, 5, 6, 7, 8, 9, 10, 11, 25, 26, 22};
            FEATURE_INDICES = featureIndices;
            float[] featureWeights = new float[]{2.4F, 1.9F, 1.4F, 1.1F, 1.0F, 0.6F, 0.9F, 0.6F, 0.45F, 0.3F, 0.25F, 0.2F, 0.5F, 0.5F, 0.4F};
            FEATURE_WEIGHTS = featureWeights;
            int length = Array.getLength(FEATURE_INDICES);
            FEATURE_COUNT = length;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static final class Cursor {
        private int index = -1;
        private int run;
        private int recentWriteIndex;
        private final float[] queryFeatures;
        private final int[] recentIndexes;
        private final int[] candidateIndexes;
        private final float[] candidateCosts;

        public Cursor() {
            int featureCount = NeuroMotionReplay.FEATURE_COUNT;
            this.queryFeatures = new float[featureCount];
            this.recentIndexes = new int[8];
            this.candidateIndexes = new int[16];
            this.candidateCosts = new float[16];
            Arrays.fill(this.recentIndexes, -1);
        }

        public void reset() {
            resetImpl(this);
        }

        public int run() {
            return runImpl(this);
        }

        public static float[] readQueryFeatures(NeuroMotionReplay.Cursor cursor) {
            return cursor.queryFeatures;
        }

        public static int[] readCandidateIndexes(NeuroMotionReplay.Cursor cursor) {
            return cursor.candidateIndexes;
        }

        public static float[] readCandidateCosts(NeuroMotionReplay.Cursor cursor) {
            return cursor.candidateCosts;
        }

        public static int readIndex(NeuroMotionReplay.Cursor cursor) {
            return cursor.index;
        }

        public static int readRun(NeuroMotionReplay.Cursor cursor) {
            return cursor.run;
        }

        public static void writeValue582(NeuroMotionReplay.Cursor cursor, int i) {
            cursor.run = i;
        }

        public static void writeValue584(NeuroMotionReplay.Cursor cursor, int i) {
            cursor.index = i;
        }

        public static void resetImpl(Object instance) {
            ((NeuroMotionReplay.Cursor)instance).index = -1;
            ((NeuroMotionReplay.Cursor)instance).run = 0;
            ((NeuroMotionReplay.Cursor)instance).recentWriteIndex = 0;
            Arrays.fill(((NeuroMotionReplay.Cursor)instance).recentIndexes, -1);
        }

        public static int runImpl(Object instance) {
            return ((NeuroMotionReplay.Cursor)instance).run;
        }

        public static void rememberIndexImpl(Object instance, int index) {
            int[] recentIndexes = ((NeuroMotionReplay.Cursor)instance).recentIndexes;
            int recentWriteIndex = ((NeuroMotionReplay.Cursor)instance).recentWriteIndex;
            recentIndexes[recentWriteIndex] = index;
            int recentWriteIndex2 = (((NeuroMotionReplay.Cursor)instance).recentWriteIndex + 1) % 8;
            ((NeuroMotionReplay.Cursor)instance).recentWriteIndex = recentWriteIndex2;
        }

        public static boolean isRecentIndexImpl(Object instance, int index) {
            try {
                int obj = index;
                int[] recentIndexes = ((NeuroMotionReplay.Cursor)instance).recentIndexes;
                int length = Array.getLength(recentIndexes);

                for (int i = 0; i < length; i++) {
                    if (recentIndexes[i] == obj) {
                        return true;
                    }
                }

                return false;
            } catch (Throwable recoveredFailure) {
                throw Exceptions.rethrow(recoveredFailure);
            }
        }
    }
}
