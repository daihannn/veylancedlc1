package ru.veylance.client.neuro;
import ru.veylance.client.module.combat.killaura.AimMath;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;
import ru.veylance.client.util.Exceptions;

public final class NeuroRotationTrainer {
    public static final int MIN_TRAINING_TICKS = 6000;
    public static final int DEFAULT_EPOCHS = 60;
    public static final int count581 = 500;
    private static final int HIDDEN_SIZE = 96;
    private static final int BATCH_SIZE = 256;
    private static final int count582 = 10;
    private static final int count583 = 200;
    private static final int count584 = 10;
    private static final int MAX_EVALUATION_TICKS = 8000;
    private static final float INITIAL_LEARNING_RATE = 0.002F;
    private static final float MIN_LEARNING_RATE = 1.0E-4F;
    private static final float WEIGHT_DECAY = 1.0E-5F;
    private static final float ratio1262 = 5.0F;

    private NeuroRotationTrainer() {
    }

    public static NeuroRotationTrainer.Samples build(List sequences, boolean mirror) {
        return (NeuroRotationTrainer.Samples)buildImpl(sequences, mirror);
    }

    public static int countTransitions(List sequences_arg) {
        Object sequences = sequences_arg;
        int i = 0;

        for (Object obj : (List)sequences) {
            int obj2 = ((List)obj).size() - 1;
            i += obj2;
        }

        return i;
        }

    public static NeuroRotationModel train(List sequences, int epochs, int workers, long seed, BooleanSupplier cancelled, Consumer progress) throws InterruptedException {
        try {
            return (NeuroRotationModel)resolveObject40(sequences, epochs, workers, seed, cancelled, progress);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void evaluate(NeuroRotationModel model, List sequences, long seed) {
        evaluateImpl(model, sequences, seed);
    }

    private static Double lmb_run_0(
        boolean flag, float[] floats, int i, int i2, int[] ints, NeuroRotationModel neuroRotationModel, NeuroRotationTrainer.Samples samples, NeuroRotationModel$Work work
    ) throws Exception {
        try {
            return (Double)resolveObject305(flag, floats, i, i2, ints, neuroRotationModel, samples, work);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static Thread lmb_train_0(Runnable var0_arg) {
        Object obj = var0_arg;
        Thread thread = new Thread((Runnable)obj, "Veylance-Neuro-Worker");
        thread.setDaemon(true);
        thread.setPriority(1);
        return (Thread)(thread);
        }

    private static ToIntFunction integerValueFunction() {
        return ((ToIntFunction)((_p0) -> (Integer)_p0));
    }

    private static ThreadFactory trainingThreadFactory() {
        return ((ThreadFactory)((_p0) -> NeuroRotationTrainer.readValue67(_p0)));
    }

    private static Callable<Double> resolveCallable(
        boolean flag, float[] floats, int i, int i2, int[] ints, NeuroRotationModel neuroRotationModel, NeuroRotationTrainer.Samples samples, NeuroRotationModel$Work work
    ) {
        return makeReturn617(flag, floats, i, i2, ints, neuroRotationModel, samples, work);
    }

    public static Object buildImpl(Object sequences, boolean mirror) {
        boolean obj = mirror;
        int i = 0;

        for (Object obj2 : (List)sequences) {
            int obj3 = ((List)obj2).size() - 1;
            byte b;
            if (obj) {
                b = 2;
            } else {
                b = 1;
            }

            int obj4 = obj3 * b;
            i += obj4;
        }

        Object obj5 = NeuroRotationTrainer.Samples.resolveObject503(sequences, mirror, i, true);
        if (((NeuroRotationTrainer.Samples)obj5).count < 100) {
            obj5 = NeuroRotationTrainer.Samples.resolveObject503(sequences, mirror, i, false);
        }

        return obj5;
    }

    public static void evaluateImpl(Object model, Object sequences, long seed) {
        try {
            Object obj2 = model;
            Object obj3 = sequences;
            ArrayList list = new ArrayList();
            ArrayList list2 = new ArrayList();
            int i = 0;

            while (true) {
                int obj4 = ((List)obj3).size();
                if (i >= obj4) {
                    if (list.isEmpty()) {
                        list = list2;
                    }

                    Object motionReplay = ((NeuroRotationModel)model).motionReplay;
                    NeuroMotionReplay motionReplay2 = NeuroMotionReplay.build(list2, seed);
                    ((NeuroRotationModel)model).motionReplay = motionReplay2;
                    Random random = new Random(seed);
                    NeuroRotationDriver neuroRotationDriver = new NeuroRotationDriver(random);
                    float[] floats = new float[5];
                    float[] floats2 = new float[2];
                    long l = 0L;
                    long l2 = 0L;
                    long l3 = 0L;
                    long l4 = 0L;
                    long l5 = 0L;
                    long l6 = 0L;
                    double d = 0.0;
                    double d2 = 0.0;

                    try {
                        for (Object obj7 : list) {
                            List obj8 = (List)obj7;
                            if (Long.compare(l, 8000L) >= 0) {
                                break;
                            }

                            NeuroRotationDriver.resetImpl(neuroRotationDriver);
                            Object obj9 = obj8.get(0);
                            float yawResult = NeuroRotationSample.yawImpl((NeuroRotationSample)obj9);
                            Object obj10 = obj8.get(0);
                            float pitchResult = NeuroRotationSample.pitchImpl((NeuroRotationSample)obj10);
                            int i2 = 1;

                            while (true) {
                                int obj11 = obj8.size();
                                if (i2 >= obj11 || Long.compare(l, 8000L) >= 0) {
                                    break;
                                }

                                boolean obj;
                                NeuroRotationSample neuroRotationSample;
                                NeuroRotationSample neuroRotationSample2;
                                boolean flag2;
                                label120: {
                                    label119: {
                                        int obj12 = i2 - 1;
                                        Object obj13 = obj8.get(obj12);
                                        neuroRotationSample = (NeuroRotationSample)obj13;
                                        Object obj14 = obj8.get(i2);
                                        neuroRotationSample2 = (NeuroRotationSample)obj14;
                                        float targetYawResult = NeuroRotationSample.targetYawImpl(neuroRotationSample2);
                                        floats[0] = targetYawResult;
                                        float targetPitchResult = NeuroRotationSample.targetPitchImpl(neuroRotationSample2);
                                        floats[1] = targetPitchResult;
                                        float sizeYawResult = NeuroRotationSample.sizeYawImpl(neuroRotationSample2);
                                        floats[2] = sizeYawResult;
                                        float sizePitchResult = NeuroRotationSample.sizePitchImpl(neuroRotationSample2);
                                        floats[3] = sizePitchResult;
                                        float distanceResult = NeuroRotationSample.distanceImpl(neuroRotationSample2);
                                        floats[4] = distanceResult;
                                        obj = NeuroRotationSample.attackImpl(neuroRotationSample2);
                                        boolean flag = obj;
                                        if (!flag) {
                                            float distanceResult2 = NeuroRotationSample.distanceImpl(neuroRotationSample2);
                                            int i3 = distanceResult2 != 3.5F
                                                ? (!Float.isNaN(distanceResult2) && !Float.isNaN(3.5F) ? Float.compare(distanceResult2, 3.5F) : 1)
                                                : 0;
                                            if (i3 > 0) {
                                                break label119;
                                            }

                                            float cooldownResult = NeuroRotationSample.cooldownImpl(neuroRotationSample);
                                            int i4 = cooldownResult != 0.72F
                                                ? (!Float.isNaN(cooldownResult) && !Float.isNaN(0.72F) ? Float.compare(cooldownResult, 0.72F) : -1)
                                                : 0;
                                            if (i4 < 0) {
                                                break label119;
                                            }
                                        }

                                        flag2 = true;
                                        break label120;
                                    }

                                    flag2 = false;
                                }

                                float cooldownResult2 = NeuroRotationSample.cooldownImpl(neuroRotationSample);
                                boolean groundResult = NeuroRotationSample.groundImpl(neuroRotationSample);
                                NeuroRotationDriver.stepWithAttackStateImpl(
                                    neuroRotationDriver, obj2, yawResult, pitchResult, floats, cooldownResult2, groundResult, obj, flag2, 0.0F, floats2
                                );
                                float f = floats2[0];
                                yawResult += f;
                                float f2 = floats2[1];
                                pitchResult += f2;
                                if (NeuroRotationSample.attackImpl(neuroRotationSample2)) {
                                    NeuroRotationDriver.onAttackImpl(neuroRotationDriver);
                                }

                                l++;
                                if (NeuroRotationDriver.usingReplayImpl(neuroRotationDriver)) {
                                    l5++;
                                }

                                if (NeuroRotationDriver.runImpl(neuroRotationDriver) == 1 && NeuroRotationDriver.usingReplayImpl(neuroRotationDriver)) {
                                    l6++;
                                }

                                float yawResult2 = NeuroRotationSample.yawImpl(neuroRotationSample2);
                                float pitchResult2 = NeuroRotationSample.pitchImpl(neuroRotationSample2);
                                if (AimMath.evalCheck174(neuroRotationSample2, yawResult2, pitchResult2)) {
                                    l2++;
                                }

                                if (AimMath.evalCheck174(neuroRotationSample2, yawResult, pitchResult)) {
                                    l3++;
                                }

                                float obj15 = floats2[0];
                                float f3 = floats2[1];
                                if (AimMath.check116(obj15, f3)) {
                                    l4++;
                                }

                                float yawResult3 = NeuroRotationSample.yawImpl(neuroRotationSample2);
                                float yawResult4 = NeuroRotationSample.yawImpl(neuroRotationSample);
                                double d3 = AimMath.wrapDegrees(yawResult3 - yawResult4);
                                float pitchResult3 = NeuroRotationSample.pitchImpl(neuroRotationSample2);
                                float pitchResult4 = NeuroRotationSample.pitchImpl(neuroRotationSample);
                                double d4 = pitchResult3 - pitchResult4;
                                double d5 = Math.hypot(d3, d4);
                                d += d5;
                                double d6 = floats2[0];
                                double d7 = floats2[1];
                                double d8 = Math.hypot(d6, d7);
                                d2 += d8;
                                i2++;
                            }
                        }
                    } catch (Throwable failure) {
                        ((NeuroRotationModel)obj2).motionReplay = motionReplay;
                        throw Exceptions.rethrow(failure);
                    }

                    ((NeuroRotationModel)obj2).motionReplay = motionReplay;
                    if (Long.compare(l, 0L) == 0) {
                        return;
                    }

                    float obj16 = (float)l2;
                    float f4 = (float)l;
                    float humanHitboxRate = obj16 / f4;
                    ((NeuroRotationModel)obj2).humanHitboxRate = humanHitboxRate;
                    float f5 = (float)l3;
                    float f6 = (float)l;
                    float modelHitboxRate = f5 / f6;
                    ((NeuroRotationModel)obj2).modelHitboxRate = modelHitboxRate;
                    double d9 = l;
                    float humanMeanStep = (float)(d / d9);
                    ((NeuroRotationModel)obj2).humanMeanStep = humanMeanStep;
                    double d10 = l;
                    float modelMeanStep = (float)(d2 / d10);
                    ((NeuroRotationModel)obj2).modelMeanStep = modelMeanStep;
                    float f7 = (float)l4;
                    float f8 = (float)l;
                    float modelStationaryFraction = f7 / f8;
                    ((NeuroRotationModel)obj2).modelStationaryFraction = modelStationaryFraction;
                    float f9 = (float)l5;
                    float f10 = (float)l;
                    float replayFraction = f9 / f10;
                    ((NeuroRotationModel)obj2).replayFraction = replayFraction;
                    int i5 = Long.compare(l6, 0L);
                    float meanReplayRun;
                    if (i5 == 0) {
                        meanReplayRun = 0.0F;
                    } else {
                        float obj17 = (float)l5;
                        float f11 = (float)l6;
                        meanReplayRun = obj17 / f11;
                    }

                    ((NeuroRotationModel)obj2).meanReplayRun = meanReplayRun;
                    return;
                }

                ArrayList obj5;
                if (((List)obj3).size() >= 5 && i % 5 == 4) {
                    obj5 = list;
                } else {
                    obj5 = list2;
                }

                Object obj6 = ((List)obj3).get(i);
                List list3 = (List)obj6;
                obj5.add(list3);
                i++;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject305(boolean flag, Object obj, int i, int i2, Object obj2, Object obj3, Object obj4, Object obj5) throws Exception {
        boolean obj6 = flag;
        boolean flag2 = flag;
        Object obj7 = obj;
        int i3 = i;
        int i4 = i2;
        Object obj8 = obj2;
        Object obj9 = obj3;
        Object obj10 = obj4;
        Object obj11 = obj5;
        if (flag2) {
            Arrays.fill((float[])obj, 0.0F);
        }

        double obj12 = 0.0;

        while (i3 < i4) {
            int obj13 = ((int[])obj8)[i3];
            float[] features = ((NeuroRotationTrainer.Samples)obj10).features;
            int i5 = obj13 * 29;
            float[] normalizedInput = ((NeuroRotationModel$Work)obj11).normalizedInput;
            NeuroRotationModel.normalizeImpl(obj9, features, i5, normalizedInput);
            NeuroRotationModel.forwardImpl(obj9, obj11);
            float f = ((NeuroRotationTrainer.Samples)obj10).targetYaw[obj13];
            float f2 = ((NeuroRotationTrainer.Samples)obj10).targetPitch[obj13];
            boolean flag3 = ((NeuroRotationTrainer.Samples)obj10).stationary[obj13];
            double lossResult = NeuroRotationModel.lossImpl(obj9, obj11, f, f2, flag3, obj6);
            obj12 += lossResult;
            if (flag2) {
                NeuroRotationModel.backwardImpl(obj9, obj11, obj7);
            }

            i3++;
        }

        return obj12;
    }

    public static Object resolveObject40(Object obj, int i, int i2, long l, Object obj2, Object obj3) throws InterruptedException {
        try {
            try {
                int obj4 = i;
                Object obj5 = obj2;
                Object obj6 = obj3;
                Object buildResult = buildImpl(obj, true);
                if (Array.getLength(((NeuroRotationTrainer.Samples)buildResult).trainingIndexes) == 0) {
                    throw Exceptions.rethrow(new IllegalArgumentException("нет обучающих примеров"));
                }

                NeuroRotationModel obj7 = NeuroRotationModel.create(29, 96, 96, l);
                NeuroRotationTrainer.Samples.execStep62(obj7, buildResult);
                int maxStillTicks = ((NeuroRotationTrainer.Samples)buildResult).maxStillTicks;
                obj7.maxStillTicks = maxStillTicks;
                int sampleCount = ((NeuroRotationTrainer.Samples)buildResult).count / 2;
                obj7.sampleCount = sampleCount;
                int length = Array.getLength(obj7.weights);
                float[] floats = new float[length];
                float[] floats2 = new float[length];
                float[] floats3 = (float[])obj7.weights.clone();
                float positiveInfinity = Float.POSITIVE_INFINITY;
                int i3 = 0;
                int i4 = 0;
                Random random = new Random(l);
                int[] ints = (int[])((NeuroRotationTrainer.Samples)buildResult).trainingIndexes.clone();
                int i5 = Math.max(1, i2);
                ThreadFactory threadFactory = trainingThreadFactory();
                ExecutorService executorService = Executors.newFixedThreadPool(i5, threadFactory);

                try {
                    float[][] obj8 = new float[i5][length];
                    NeuroRotationModel$Work[] workArr = new NeuroRotationModel$Work[i5];

                    for (int i6 = 0; i6 < i5; i6++) {
                        Object newWorkResult = NeuroRotationModel.newWorkImpl(obj7);
                        workArr[i6] = (NeuroRotationModel$Work)(newWorkResult);
                    }

                    Locale root = Locale.ROOT;
                    Object[] args = new Object[4];
                    Integer length2 = Array.getLength(((NeuroRotationTrainer.Samples)buildResult).trainingIndexes);
                    args[0] = length2;
                    Integer length3 = Array.getLength(((NeuroRotationTrainer.Samples)buildResult).validationIndexes);
                    args[1] = length3;
                    Integer i7 = length;
                    args[2] = i7;
                    Integer i8 = i5;
                    args[3] = i8;
                    String str = String.format(root, "примеров %d (с зеркалом), проверочных %d, параметров %d, потоков %d", args);
                    ((Consumer)obj6).accept(str);

                    label155:
                    for (int i9 = 0; i9 < obj4; i9++) {
                        execStep530(ints, random);
                        double pi = Math.PI;
                        double d = i9;
                        double d2 = pi * d;
                        double d3 = Math.max(1, obj4);
                        double d4 = Math.cos(d2 / d3);
                        float f = (float)(1.0 + d4);
                        float f2 = 9.500001E-4F * f;
                        float f3 = 1.0E-4F + f2;
                        double d5 = 0.0;
                        int i10 = 0;

                        while (true) {
                            int length4 = Array.getLength(ints);
                            if (i10 >= length4) {
                                double length5 = Array.getLength(ints);
                                double d10 = d5 / length5;
                                int length6 = Array.getLength(((NeuroRotationTrainer.Samples)buildResult).validationIndexes);
                                float f31;
                                if (length6 == 0) {
                                    f31 = (float)d10;
                                } else {
                                    int[] validationIndexes = ((NeuroRotationTrainer.Samples)buildResult).validationIndexes;
                                    int length7 = Array.getLength(((NeuroRotationTrainer.Samples)buildResult).validationIndexes);
                                    double d11 = calcScalar28(executorService, obj7, buildResult, validationIndexes, 0, length7, workArr, obj8, false);
                                    double length8 = Array.getLength(((NeuroRotationTrainer.Samples)buildResult).validationIndexes);
                                    f31 = (float)(d11 / length8);
                                }

                                if (!Float.isFinite(f31)) {
                                    throw Exceptions.rethrow(new IllegalStateException("обучение разошлось (nan)"));
                                }

                                float obj17 = positiveInfinity - 1.0E-4F;
                                int i17 = f31 != obj17 ? (!Float.isNaN(f31) && !Float.isNaN(obj17) ? Float.compare(f31, obj17) : 1) : 0;
                                boolean flag = i17 < 0;
                                if (flag) {
                                    positiveInfinity = f31;
                                    System.arraycopy(obj7.weights, 0, floats3, 0, length);
                                    i3 = 0;
                                } else {
                                    i3++;
                                }

                                label169: {
                                    if (i9 != 0 && (i9 + 1) % 5 != 0) {
                                        int obj18 = obj4 - 1;
                                        if (i9 != obj18) {
                                            break label169;
                                        }
                                    }

                                    Locale root2 = Locale.ROOT;
                                    Object[] args2 = new Object[5];
                                    Integer i18 = i9 + 1;
                                    args2[0] = i18;
                                    Integer i19 = obj4;
                                    args2[1] = i19;
                                    Double d12 = d10;
                                    args2[2] = d12;
                                    Float f32 = f31;
                                    args2[3] = f32;
                                    String str2;
                                    if (flag) {
                                        str2 = " · лучшая";
                                    } else {
                                        str2 = "";
                                    }

                                    args2[4] = str2;
                                    String str3 = String.format(root2, "эпоха %d/%d · обучение %.3f · проверка %.3f%s", args2);
                                    ((Consumer)obj6).accept(str3);
                                }

                                if (i3 >= 10) {
                                    int obj19 = i9 + 1;
                                    int i20 = obj4 * 3 / 4;
                                    if (obj19 >= i20) {
                                        int obj20 = i9 + 1;
                                        String str4 = ("проверочная ошибка не падает 10 эпох — остановка на эпохе " + obj20);
                                        ((Consumer)obj6).accept(str4);
                                        break label155;
                                    }
                                }
                                break;
                            }

                            if (((BooleanSupplier)obj5).getAsBoolean()) {
                                throw Exceptions.rethrow(new NeuroRotationTrainer.Cancelled());
                            }

                            int length9 = Array.getLength(ints);
                            int i11 = i10 + 256;
                            int i12 = Math.min(length9, i11);
                            double d6 = calcScalar28(executorService, obj7, buildResult, ints, i10, i12, workArr, obj8, true);
                            d5 += d6;
                            Object obj9 = ((Object[])obj8)[0];

                            for (int i13 = 1; i13 < i5; i13++) {
                                for (int i14 = 0; i14 < length; i14++) {
                                    float obj10 = ((float[])obj9)[i14];
                                    float f4 = ((float[])((Object[])obj8)[i13])[i14];
                                    float f5 = obj10 + f4;
                                    ((float[])obj9)[i14] = f5;
                                }
                            }

                            float obj11 = i12 - i10;
                            float f6 = 1.0F / obj11;
                            double d7 = 0.0;

                            for (int i15 = 0; i15 < length; i15++) {
                                float obj12 = ((float[])obj9)[i15] * f6;
                                ((float[])obj9)[i15] = obj12;
                                float f7 = ((float[])obj9)[i15];
                                float f8 = ((float[])obj9)[i15];
                                double d8 = f7 * f8;
                                d7 += d8;
                            }

                            int obj13 = d7 != 25.0 ? (!Double.isNaN(d7) && !Double.isNaN(25.0) ? Double.compare(d7, 25.0) : -1) : 0;
                            float f9;
                            if (obj13 > 0) {
                                double obj14 = Math.sqrt(d7);
                                f9 = (float)(5.0 / obj14);
                            } else {
                                f9 = 1.0F;
                            }

                            double obj15 = ++i4;
                            float f10 = (float)Math.pow(0.9, obj15);
                            float f11 = 1.0F - f10;
                            double d9 = i4;
                            float f12 = (float)Math.pow(0.999, d9);
                            float f13 = 1.0F - f12;

                            for (int i16 = 0; i16 < length; i16++) {
                                float obj16 = ((float[])obj9)[i16] * f9;
                                float f14 = obj7.weights[i16];
                                float f15 = 1.0E-5F * f14;
                                float f16 = obj16 + f15;
                                float f17 = floats[i16];
                                float f18 = 0.9F * f17;
                                float f19 = 0.1F * f16;
                                float f20 = f18 + f19;
                                floats[i16] = f20;
                                float f21 = floats2[i16];
                                float f22 = 0.999F * f21;
                                float f23 = 0.001F * f16 * f16;
                                float f24 = f22 + f23;
                                floats2[i16] = f24;
                                float[] weights = obj7.weights;
                                float f25 = weights[i16];
                                float f26 = floats[i16] / f11;
                                float f27 = f3 * f26;
                                float f28 = (float)Math.sqrt(floats2[i16] / f13) + 1.0E-8F;
                                float f29 = f27 / f28;
                                float f30 = f25 - f29;
                                weights[i16] = f30;
                            }

                            i10 += 256;
                        }
                    }
                } catch (Throwable failure) {
                    executorService.shutdownNow();
                    throw Exceptions.rethrow(failure);
                }

                executorService.shutdownNow();
                float[] weights2 = obj7.weights;
                System.arraycopy(floats3, 0, weights2, 0, length);
                obj7.validationLoss = positiveInfinity;
                float humanStationaryFraction = ((NeuroRotationTrainer.Samples)buildResult).stationaryFraction;
                obj7.humanStationaryFraction = humanStationaryFraction;
                NeuroMotionReplay motionReplay = NeuroMotionReplay.build((List)obj, l);
                obj7.motionReplay = motionReplay;
                long l2 = l ^ 25214903917L;
                evaluateImpl(obj7, obj, l2);
                long createdMillis = System.currentTimeMillis();
                obj7.createdMillis = createdMillis;
                return obj7;
            } catch (Throwable failure2) {
                throw Exceptions.rethrow(failure2);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static double calcScalar28(Object obj, Object obj2, Object obj3, Object obj4, int i, int i2, Object obj5, Object obj6, boolean flag) {
        try {
            try {
                Object obj7 = obj;
                Object obj8 = obj2;
                Object obj9 = obj3;
                Object obj10 = obj4;
                int i3 = i;
                Object obj11 = obj5;
                Object obj12 = obj6;
                boolean flag2 = flag;
                int length = Array.getLength(obj5);
                int i4 = i2 - i;
                ArrayList list = new ArrayList(length);

                for (int i5 = 0; i5 < length; i5++) {
                    long obj13 = i4;
                    long l = i5;
                    long l2 = obj13 * l;
                    long l3 = length;
                    int i6 = (int)(l2 / l3);
                    int i7 = i3 + i6;
                    long l4 = i4;
                    long l5 = i5 + 1;
                    long l6 = l4 * l5;
                    long l7 = length;
                    int i8 = (int)(l6 / l7);
                    int i9 = i3 + i8;
                    Object obj14 = ((Object[])obj11)[i5];
                    Object obj15 = ((Object[])obj12)[i5];
                    Callable callable = resolveCallable(
                        flag2,
                        (float[])obj15,
                        i7,
                        i9,
                        (int[])obj10,
                        (NeuroRotationModel)obj8,
                        (NeuroRotationTrainer.Samples)obj9,
                        (NeuroRotationModel$Work)obj14
                    );
                    list.add(callable);
                }

                double obj16 = 0.0;

                try {
                    for (Object obj17 : ((ExecutorService)obj7).invokeAll(list)) {
                        Object obj18 = ((Future)obj17).get();
                        double d = (Double)obj18;
                        obj16 += d;
                    }

                    return obj16;
                } catch (Throwable failure) {
                    if (failure instanceof ExecutionException) {
                        Throwable cause = ((ExecutionException)failure).getCause();
                        boolean flag3 = cause instanceof RuntimeException;
                        if (flag3) {
                            throw Exceptions.rethrow((RuntimeException)cause);
                        }

                        throw Exceptions.rethrow(new IllegalStateException(cause));
                    } else {
                        throw Exceptions.rethrow(failure);
                    }
                }
            } catch (Throwable failure2) {
                throw Exceptions.rethrow(failure2);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep530(Object obj, Object obj2) {
        try {
            Object obj3 = obj;
            Object obj4 = obj2;
            int length = Array.getLength(obj);

            for (int i = length - 1; i > 0; i--) {
                int obj5 = i + 1;
                int i2 = ((Random)obj4).nextInt(obj5);
                int i3 = ((int[])obj3)[i];
                int i4 = ((int[])obj3)[i2];
                ((int[])obj3)[i] = i4;
                ((int[])obj3)[i2] = i3;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static ToIntFunction readValue191() {
        return integerValueFunction();
    }

    public static Callable<Double> makeReturn617(
        boolean flag, float[] floats, int i, int i2, int[] ints, NeuroRotationModel neuroRotationModel, NeuroRotationTrainer.Samples samples, NeuroRotationModel$Work work
    ) {
        return () -> {
            return NeuroRotationTrainer.readValue68(
            flag, floats, i, i2, ints, neuroRotationModel, samples, work
            );
        };
    }

    public static Thread readValue67(Runnable task) {
        return lmb_train_0(task);
    }

    public static Double readValue68(
        boolean flag, float[] floats, int i, int i2, int[] ints, NeuroRotationModel neuroRotationModel, NeuroRotationTrainer.Samples samples, NeuroRotationModel$Work work
    ) {
        try {
            return lmb_run_0(flag, floats, i, i2, ints, neuroRotationModel, samples, work);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static final class Cancelled extends RuntimeException {
        public Cancelled() {
            super("обучение остановлено");
        }
    }

    public static final class Samples {
        public float[] features;
        public float[] targetYaw;
        public float[] targetPitch;
        public boolean[] stationary;
        public int[] trainingIndexes;
        public int[] validationIndexes;
        public int count;
        public int maxStillTicks = 12;
        public float stationaryFraction;

        public Samples() {
        }

        public static void execStep62(Object obj, Object obj2) {
            try {
                Object obj3 = obj;
                Object obj4 = obj2;
                int length = Array.getLength(((NeuroRotationTrainer.Samples)obj2).trainingIndexes);
                byte b = 29;
                double[] doubles = new double[b];
                double[] doubles2 = new double[b];
                int[] trainingIndexes = ((NeuroRotationTrainer.Samples)obj2).trainingIndexes;
                int length2 = Array.getLength(trainingIndexes);

                for (int i = 0; i < length2; i++) {
                    int obj5 = trainingIndexes[i];

                    for (int i2 = 0; i2 < b; i2++) {
                        float[] features = ((NeuroRotationTrainer.Samples)obj4).features;
                        int i3 = obj5 * b + i2;
                        double d = features[i3];
                        double d2 = doubles[i2] + d;
                        doubles[i2] = d2;
                        double d3 = doubles2[i2];
                        double d4 = d * d;
                        double d5 = d3 + d4;
                        doubles2[i2] = d5;
                    }
                }

                for (int i4 = 0; i4 < b; i4++) {
                    double obj6 = doubles[i4];
                    double d6 = length;
                    double d7 = obj6 / d6;
                    double d8 = doubles2[i4];
                    double d9 = length;
                    double d10 = d8 / d9;
                    double d11 = d7 * d7;
                    double d12 = d10 - d11;
                    double d13 = Math.max(0.0, d12);
                    float[] featureMean = ((NeuroRotationModel)obj3).featureMean;
                    float f = (float)d7;
                    featureMean[i4] = f;
                    float[] featureInverseStd = ((NeuroRotationModel)obj3).featureInverseStd;
                    int i5 = d13 != 1.0E-10 ? (!Double.isNaN(d13) && !Double.isNaN(1.0E-10) ? Double.compare(d13, 1.0E-10) : 1) : 0;
                    float f2;
                    if (i5 < 0) {
                        f2 = 1.0F;
                    } else {
                        double obj7 = Math.sqrt(d13);
                        f2 = (float)(1.0 / obj7);
                    }

                    featureInverseStd[i4] = f2;
                }
            } catch (Throwable recoveredFailure) {
                throw Exceptions.rethrow(recoveredFailure);
            }
        }

        public static Object resolveObject503(Object obj, boolean flag, int i, boolean flag2) {
            try {
                boolean obj2 = flag;
                boolean flag3 = flag2;
                NeuroRotationTrainer.Samples samples = new NeuroRotationTrainer.Samples();
                int i2 = i * 29;
                float[] features = new float[i2];
                samples.features = features;
                float[] targetYaw = new float[i];
                samples.targetYaw = targetYaw;
                float[] targetPitch = new float[i];
                samples.targetPitch = targetPitch;
                boolean[] stationary = new boolean[i];
                samples.stationary = stationary;
                boolean[] flags = new boolean[i];
                ArrayList list = new ArrayList();
                float[] floats = new float[29];
                int i3 = 0;
                int i4 = 0;
                long l = 0L;

                for (Object obj3 : (List)obj) {
                    List obj4 = (List)obj3;
                    int i5 = 0;

                    while (true) {
                        byte obj5;
                        if (obj2) {
                            obj5 = 2;
                        } else {
                            obj5 = 1;
                        }

                        if (i5 >= obj5) {
                            long obj17 = obj4.size();
                            l += obj17;
                            break;
                        }

                        AimMath.History history = new AimMath.History();
                        Object obj7;
                        if (i5 == 0) {
                            Object obj6 = obj4.get(0);
                            obj7 = (NeuroRotationSample)obj6;
                        } else {
                            Object obj8 = obj4.get(0);
                            obj7 = NeuroRotationSample.mirroredImpl((NeuroRotationSample)obj8);
                        }

                        float targetYawResult = NeuroRotationSample.targetYawImpl(obj7);
                        float targetPitchResult = NeuroRotationSample.targetPitchImpl(obj7);
                        AimMath.History.seedImpl(history, targetYawResult, targetPitchResult);
                        int i6 = 0;
                        int i7 = 1;

                        while (true) {
                            int obj9 = obj4.size();
                            if (i7 >= obj9) {
                                if (i5 == 0 && i6 > 0) {
                                    Integer obj16 = i6;
                                    list.add(obj16);
                                }

                                i5++;
                                break;
                            }

                            Object obj11;
                            if (i5 == 0) {
                                Object obj10 = obj4.get(i7);
                                obj11 = (NeuroRotationSample)obj10;
                            } else {
                                Object obj12 = obj4.get(i7);
                                obj11 = NeuroRotationSample.mirroredImpl((NeuroRotationSample)obj12);
                            }

                            float obj13;
                            float f;
                            label147: {
                                float yawResult = NeuroRotationSample.yawImpl(obj7);
                                float pitchResult = NeuroRotationSample.pitchImpl(obj7);
                                float targetYawResult2 = NeuroRotationSample.targetYawImpl(obj11);
                                float targetPitchResult2 = NeuroRotationSample.targetPitchImpl(obj11);
                                float sizeYawResult = NeuroRotationSample.sizeYawImpl(obj11);
                                float sizePitchResult = NeuroRotationSample.sizePitchImpl(obj11);
                                float distanceResult = NeuroRotationSample.distanceImpl(obj11);
                                float cooldownResult = NeuroRotationSample.cooldownImpl(obj7);
                                boolean groundResult = NeuroRotationSample.groundImpl(obj7);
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
                                float yawResult2 = NeuroRotationSample.yawImpl(obj11);
                                float yawResult3 = NeuroRotationSample.yawImpl(obj7);
                                f = AimMath.wrapDegrees(yawResult2 - yawResult3);
                                float pitchResult2 = NeuroRotationSample.pitchImpl(obj11);
                                float pitchResult3 = NeuroRotationSample.pitchImpl(obj7);
                                obj13 = pitchResult2 - pitchResult3;
                                float targetYawResult3 = NeuroRotationSample.targetYawImpl(obj11);
                                float yawResult4 = NeuroRotationSample.yawImpl(obj7);
                                float f2 = AimMath.wrapDegrees(targetYawResult3 - yawResult4);
                                float targetPitchResult3 = NeuroRotationSample.targetPitchImpl(obj11);
                                float pitchResult4 = NeuroRotationSample.pitchImpl(obj7);
                                float f3 = targetPitchResult3 - pitchResult4;
                                if (flag3) {
                                    float sizeYawResult2 = NeuroRotationSample.sizeYawImpl(obj11);
                                    float sizePitchResult2 = NeuroRotationSample.sizePitchImpl(obj11);
                                    if (!AimMath.check115(f2, f3, f, obj13, sizeYawResult2, sizePitchResult2)) {
                                        if (i5 == 0 && i6 > 0) {
                                            Integer obj15 = i6;
                                            list.add(obj15);
                                            i6 = 0;
                                        }
                                        break label147;
                                    }
                                }

                                int count5 = samples.count;
                                int count6 = count5 + 1;
                                samples.count = count6;
                                float[] features2 = samples.features;
                                int i8 = count5 * 29;
                                System.arraycopy(floats, 0, features2, i8, 29);
                                float[] targetYaw2 = samples.targetYaw;
                                float f4 = AimMath.asinhScaled(f);
                                targetYaw2[count5] = f4;
                                float[] targetPitch2 = samples.targetPitch;
                                float f5 = AimMath.asinhScaled(obj13);
                                targetPitch2[count5] = f5;
                                boolean[] stationary2 = samples.stationary;
                                boolean flag4 = AimMath.check116(f, obj13);
                                stationary2[count5] = flag4;
                                long l2 = i7;
                                int i9 = Long.compare((l + l2) / 200L % 10L, 9L);
                                boolean flag5 = i9 == 0;
                                flags[count5] = flag5;
                                if (i5 == 0) {
                                    i4++;
                                    if (samples.stationary[count5]) {
                                        i6++;
                                        i3++;
                                    } else if (i6 > 0) {
                                        Integer obj14 = i6;
                                        list.add(obj14);
                                        i6 = 0;
                                    }
                                }
                            }

                            float targetYawResult4 = NeuroRotationSample.targetYawImpl(obj11);
                            float targetPitchResult4 = NeuroRotationSample.targetPitchImpl(obj11);
                            AimMath.History.execStep195(history, f, obj13, targetYawResult4, targetPitchResult4);
                            if (NeuroRotationSample.attackImpl(obj11)) {
                                AimMath.History.execStep67(history);
                            }

                            obj7 = obj11;
                            i7++;
                        }
                    }
                }

                int obj18 = 0;
                int i10 = 0;

                while (true) {
                    int count = samples.count;
                    if (i10 >= count) {
                        if (obj18 == 0 && samples.count >= 10) {
                            int count2 = samples.count;
                            int i11 = samples.count / 10;
                            int i12 = count2 - i11;

                            while (true) {
                                int count3 = samples.count;
                                if (i12 >= count3) {
                                    obj18 = samples.count / 10;
                                    break;
                                }

                                flags[i12] = true;
                                i12++;
                            }
                        }

                        int obj19 = samples.count - obj18;
                        int[] trainingIndexes = new int[obj19];
                        samples.trainingIndexes = trainingIndexes;
                        int[] validationIndexes = new int[obj18];
                        samples.validationIndexes = validationIndexes;
                        int i13 = 0;
                        int i14 = 0;
                        int i15 = 0;

                        while (true) {
                            int count4 = samples.count;
                            if (i13 >= count4) {
                                if (!list.isEmpty()) {
                                    Stream obj20 = list.stream();
                                    ToIntFunction toIntFunction = NeuroRotationTrainer.readValue191();
                                    int[] ints = obj20.mapToInt(toIntFunction).sorted().toArray();
                                    int i18 = Array.getLength(ints) - 1;
                                    int i19 = (int)(Array.getLength(ints) * 0.95);
                                    int i20 = Math.min(i18, i19);
                                    int i21 = ints[i20] + 1;
                                    int i22 = Math.min(8, i21);
                                    int maxStillTicks = Math.max(2, i22);
                                    samples.maxStillTicks = maxStillTicks;
                                } else {
                                    samples.maxStillTicks = 4;
                                }

                                float stationaryFraction;
                                if (i4 == 0) {
                                    stationaryFraction = 0.0F;
                                } else {
                                    float obj21 = i3;
                                    float f6 = i4;
                                    stationaryFraction = obj21 / f6;
                                }

                                samples.stationaryFraction = stationaryFraction;
                                return samples;
                            }

                            if (flags[i13]) {
                                int[] validationIndexes2 = samples.validationIndexes;
                                int i16 = i15++;
                                validationIndexes2[i16] = i13;
                            } else {
                                int[] trainingIndexes2 = samples.trainingIndexes;
                                int i17 = i14++;
                                trainingIndexes2[i17] = i13;
                            }

                            i13++;
                        }
                    }

                    if (flags[i10]) {
                        obj18++;
                    }

                    i10++;
                }
            } catch (Throwable recoveredFailure) {
                throw Exceptions.rethrow(recoveredFailure);
            }
        }
    }
}
