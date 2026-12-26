package ru.veylance.client.neuro;
import ru.veylance.client.module.combat.killaura.AimMath;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Array;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Arrays;
import java.util.Random;
import ru.veylance.client.util.Exceptions;
import java.util.Objects;

public final class NeuroRotationModel {
    public static final int MIXTURE_COUNT = 4;
    public static final int OUTPUT_SIZE = 21;
    private static final int FILE_MAGIC = 1314410066;
    private static final int FILE_VERSION = 2;
    public static final float MIN_LOG_SIGMA = -6.0F;
    public static final float MAX_LOG_SIGMA = 3.0F;
    private static final float LOG_TWO_PI;
    private static final float MAX_SAMPLED_YAW_STEP = 60.0F;
    private static final float MAX_SAMPLED_PITCH_STEP = 45.0F;
    public final int inputSize;
    public final int hidden1Size;
    public final int hidden2Size;
    public final float[] weights;
    public final float[] featureMean;
    public final float[] featureInverseStd;
    public final int inputWeightsOffset;
    public final int hidden1BiasOffset;
    public final int hidden2WeightsOffset;
    public final int hidden2BiasOffset;
    public final int outputWeightsOffset;
    public final int outputBiasOffset;
    public int maxStillTicks = 12;
    public int sampleCount;
    public float validationLoss = Float.intBitsToFloat(2143289344);
    public float humanHitboxRate;
    public float modelHitboxRate;
    public float humanMeanStep;
    public float modelMeanStep;
    public float humanStationaryFraction;
    public float modelStationaryFraction;
    public float replayFraction;
    public float meanReplayRun;
    public Object motionReplay;
    public long createdMillis;

    public NeuroRotationModel(int i, int i2, int i3) {
        this.inputSize = i;
        this.hidden1Size = i2;
        this.hidden2Size = i3;
        this.inputWeightsOffset = 0;
        int inputWeightsOffset = this.inputWeightsOffset;
        int i4 = i2 * i;
        this.hidden1BiasOffset = inputWeightsOffset + i4;
        this.hidden2WeightsOffset = this.hidden1BiasOffset + i2;
        int hidden2WeightsOffset = this.hidden2WeightsOffset;
        int i5 = i3 * i2;
        this.hidden2BiasOffset = hidden2WeightsOffset + i5;
        this.outputWeightsOffset = this.hidden2BiasOffset + i3;
        int outputWeightsOffset = this.outputWeightsOffset;
        int i6 = 21 * i3;
        this.outputBiasOffset = outputWeightsOffset + i6;
        int i7 = this.outputBiasOffset + 21;
        this.weights = new float[i7];
        this.featureMean = new float[i];
        this.featureInverseStd = new float[i];
        Arrays.fill(this.featureInverseStd, 1.0F);
    }

    public static NeuroRotationModel create(int i, int i2, int i3, long seed) {
        NeuroRotationModel neuroRotationModel = new NeuroRotationModel(i, i2, i3);
        Random random = new Random(seed);
        int inputWeightsOffset = neuroRotationModel.inputWeightsOffset;
        execStep921(neuroRotationModel, random, inputWeightsOffset, i2, i);
        int hidden2WeightsOffset = neuroRotationModel.hidden2WeightsOffset;
        execStep921(neuroRotationModel, random, hidden2WeightsOffset, i3, i2);
        int outputWeightsOffset = neuroRotationModel.outputWeightsOffset;
        execStep921(neuroRotationModel, random, outputWeightsOffset, 21, i3);
        return (NeuroRotationModel)(neuroRotationModel);
        }

    public int maxStillTicks() {
        return maxStillTicksImpl(this);
    }

    public int sampleCount() {
        return sampleCountImpl(this);
    }

    public float validationLoss() {
        return validationLossImpl(this);
    }

    public float humanHitboxRate() {
        return humanHitboxRateImpl(this);
    }

    public float modelHitboxRate() {
        return modelHitboxRateImpl(this);
    }

    public float humanMeanStep() {
        return humanMeanStepImpl(this);
    }

    public float modelMeanStep() {
        return modelMeanStepImpl(this);
    }

    public float humanStationaryFraction() {
        return humanStationaryFractionImpl(this);
    }

    public float modelStationaryFraction() {
        return modelStationaryFractionImpl(this);
    }

    public long created() {
        Object instance = this;
        return ((NeuroRotationModel)instance).createdMillis;
        }

    public float replayFraction() {
        return replayFractionImpl(this);
    }

    public float meanReplayRun() {
        return meanReplayRunImpl(this);
    }

    public NeuroMotionReplay motionReplay() {
        return (NeuroMotionReplay)motionReplayImpl(this);
    }

    public NeuroRotationModel$Work newWork() {
        return (NeuroRotationModel$Work)newWorkImpl(this);
    }

    public void normalize(float[] features, int offset, float[] output) {
        normalizeImpl(this, features, offset, output);
    }

    public void forward(NeuroRotationModel$Work work) {
        forwardImpl(this, work);
    }

    public float loss(NeuroRotationModel$Work work, float targetYaw, float targetPitch, boolean stationary, boolean computeGradients) {
        return lossImpl(this, work, targetYaw, targetPitch, stationary, computeGradients);
    }

    public void backward(NeuroRotationModel$Work work, float[] gradients) {
        backwardImpl(this, work, gradients);
    }

    public void sample(float[] features, NeuroRotationModel$Work work, Random random, float temperature, boolean allowStationary, float[] output) {
        sampleImpl(this, features, work, random, temperature, allowStationary, output);
    }

    public void sampleConstrained(
        float[] features,
        NeuroRotationModel$Work work,
        Random random,
        float temperature,
        boolean allowStationary,
        boolean urgent,
        float yawError,
        float pitchError,
        float yawHalfSize,
        float pitchHalfSize,
        float[] output
    ) {
        sampleConstrainedImpl(this, features, work, random, temperature, allowStationary, urgent, yawError, pitchError, yawHalfSize, pitchHalfSize, output);
    }

    public void save(Path path) throws IOException {
        try {
            execStep577(this, path);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static NeuroRotationModel load(Path path) throws IOException {
        try {
            return (NeuroRotationModel)resolveObject626(path);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static float sigmoid(float value) {
        return sigmoidImpl(value);
    }

    public static float softplus(float value) {
        return softplusImpl(value);
    }

    public static float clampSigma(float logSigma) {
        return clampSigmaImpl(logSigma);
    }

    public static float clamp(float value, float minimum, float maximum) {
        return clampImpl(value, minimum, maximum);
    }

    public static void backwardImpl(Object instance, Object work, Object gradients) {
        Object obj = instance;
        Object obj2 = work;
        Object obj3 = gradients;
        float[] weights = ((NeuroRotationModel)instance).weights;
        Arrays.fill(((NeuroRotationModel$Work)work).hidden2Gradients, 0.0F);

        for (int i = 0; i < 21; i++) {
            float obj4 = ((NeuroRotationModel$Work)obj2).outputGradients[i];
            int i2 = obj4 != 0.0F ? (!Float.isNaN(obj4) && !Float.isNaN(0.0F) ? Float.compare(obj4, 0.0F) : -1) : 0;
            if (i2 != 0) {
                int obj5 = ((NeuroRotationModel)obj).outputBiasOffset + i;
                float f = ((float[])obj3)[obj5] + obj4;
                ((float[])obj3)[obj5] = f;
                int outputWeightsOffset = ((NeuroRotationModel)obj).outputWeightsOffset;
                int hidden2Size2 = ((NeuroRotationModel)obj).hidden2Size;
                int i3 = i * hidden2Size2;
                int i4 = outputWeightsOffset + i3;
                int i5 = 0;

                while (true) {
                    int hidden2Size3 = ((NeuroRotationModel)obj).hidden2Size;
                    if (i5 >= hidden2Size3) {
                        break;
                    }

                    int obj6 = i4 + i5;
                    float f2 = ((float[])obj3)[obj6];
                    float f3 = ((NeuroRotationModel$Work)obj2).hidden2[i5];
                    float f4 = obj4 * f3;
                    float f5 = f2 + f4;
                    ((float[])obj3)[obj6] = f5;
                    float[] hidden2Gradients = ((NeuroRotationModel$Work)obj2).hidden2Gradients;
                    float f6 = hidden2Gradients[i5];
                    int i6 = i4 + i5;
                    float f7 = weights[i6] * obj4;
                    float f8 = f6 + f7;
                    hidden2Gradients[i5] = f8;
                    i5++;
                }
            }
        }

        Arrays.fill(((NeuroRotationModel$Work)obj2).hidden1Gradients, 0.0F);
        int i7 = 0;

        while (true) {
            int hidden2Size = ((NeuroRotationModel)obj).hidden2Size;
            if (i7 >= hidden2Size) {
                int obj9 = 0;

                while (true) {
                    int hidden1Size = ((NeuroRotationModel)obj).hidden1Size;
                    if (obj9 >= hidden1Size) {
                        return;
                    }

                    float obj10 = ((NeuroRotationModel$Work)obj2).hidden1Gradients[obj9];
                    float f22 = ((NeuroRotationModel$Work)obj2).hidden1[obj9];
                    float f23 = ((NeuroRotationModel$Work)obj2).hidden1[obj9];
                    float f24 = f22 * f23;
                    float f25 = 1.0F - f24;
                    float f26 = obj10 * f25;
                    int i13 = ((NeuroRotationModel)obj).hidden1BiasOffset + obj9;
                    float f27 = ((float[])obj3)[i13] + f26;
                    ((float[])obj3)[i13] = f27;
                    int inputWeightsOffset = ((NeuroRotationModel)obj).inputWeightsOffset;
                    int inputSize = ((NeuroRotationModel)obj).inputSize;
                    int i14 = obj9 * inputSize;
                    int i15 = inputWeightsOffset + i14;
                    int i16 = 0;

                    while (true) {
                        int inputSize2 = ((NeuroRotationModel)obj).inputSize;
                        if (i16 >= inputSize2) {
                            obj9++;
                            break;
                        }

                        int obj11 = i15 + i16;
                        float f28 = ((float[])obj3)[obj11];
                        float f29 = ((NeuroRotationModel$Work)obj2).normalizedInput[i16];
                        float f30 = f26 * f29;
                        float f31 = f28 + f30;
                        ((float[])obj3)[obj11] = f31;
                        i16++;
                    }
                }
            }

            float obj7 = ((NeuroRotationModel$Work)obj2).hidden2Gradients[i7];
            float f9 = ((NeuroRotationModel$Work)obj2).hidden2[i7];
            float f10 = ((NeuroRotationModel$Work)obj2).hidden2[i7];
            float f11 = f9 * f10;
            float f12 = 1.0F - f11;
            float f13 = obj7 * f12;
            int i8 = ((NeuroRotationModel)obj).hidden2BiasOffset + i7;
            float f14 = ((float[])obj3)[i8] + f13;
            ((float[])obj3)[i8] = f14;
            int hidden2WeightsOffset = ((NeuroRotationModel)obj).hidden2WeightsOffset;
            int hidden1Size2 = ((NeuroRotationModel)obj).hidden1Size;
            int i9 = i7 * hidden1Size2;
            int i10 = hidden2WeightsOffset + i9;
            int i11 = 0;

            while (true) {
                int hidden1Size3 = ((NeuroRotationModel)obj).hidden1Size;
                if (i11 >= hidden1Size3) {
                    i7++;
                    break;
                }

                int obj8 = i10 + i11;
                float f15 = ((float[])obj3)[obj8];
                float f16 = ((NeuroRotationModel$Work)obj2).hidden1[i11];
                float f17 = f13 * f16;
                float f18 = f15 + f17;
                ((float[])obj3)[obj8] = f18;
                float[] hidden1Gradients = ((NeuroRotationModel$Work)obj2).hidden1Gradients;
                float f19 = hidden1Gradients[i11];
                int i12 = i10 + i11;
                float f20 = weights[i12] * f13;
                float f21 = f19 + f20;
                hidden1Gradients[i11] = f21;
                i11++;
            }
        }
    }

    public static float clampImpl(float value, float minimum, float maximum) {
        float obj = Math.min(maximum, value);
        return Math.max(minimum, obj);
    }

    public static float clampSigmaImpl(float logSigma) {
        float obj = -6.0F;
        return clampImpl(logSigma, obj, 3.0F);
    }

    public static void forwardImpl(Object instance, Object work) {
        Object obj = instance;
        Object obj2 = work;
        float[] weights = ((NeuroRotationModel)instance).weights;
        int i = 0;

        while (true) {
            int hidden1Size = ((NeuroRotationModel)obj).hidden1Size;
            if (i >= hidden1Size) {
                int obj5 = 0;

                while (true) {
                    int hidden2Size = ((NeuroRotationModel)obj).hidden2Size;
                    if (obj5 >= hidden2Size) {
                        for (int i8 = 0; i8 < 21; i8++) {
                            int obj8 = ((NeuroRotationModel)obj).outputBiasOffset + i8;
                            float f11 = weights[obj8];
                            int outputWeightsOffset = ((NeuroRotationModel)obj).outputWeightsOffset;
                            int hidden2Size2 = ((NeuroRotationModel)obj).hidden2Size;
                            int i9 = i8 * hidden2Size2;
                            int i10 = outputWeightsOffset + i9;
                            int i11 = 0;

                            while (true) {
                                int hidden2Size3 = ((NeuroRotationModel)obj).hidden2Size;
                                if (i11 >= hidden2Size3) {
                                    float[] outputs = ((NeuroRotationModel$Work)obj2).outputs;
                                    outputs[i8] = f11;
                                    break;
                                }

                                int obj9 = i10 + i11;
                                float f12 = weights[obj9];
                                float f13 = ((NeuroRotationModel$Work)obj2).hidden2[i11];
                                float f14 = f12 * f13;
                                f11 += f14;
                                i11++;
                            }
                        }

                        return;
                    }

                    int obj6 = ((NeuroRotationModel)obj).hidden2BiasOffset + obj5;
                    float f6 = weights[obj6];
                    int hidden2WeightsOffset = ((NeuroRotationModel)obj).hidden2WeightsOffset;
                    int hidden1Size2 = ((NeuroRotationModel)obj).hidden1Size;
                    int i5 = obj5 * hidden1Size2;
                    int i6 = hidden2WeightsOffset + i5;
                    int i7 = 0;

                    while (true) {
                        int hidden1Size3 = ((NeuroRotationModel)obj).hidden1Size;
                        if (i7 >= hidden1Size3) {
                            float[] hidden2 = ((NeuroRotationModel$Work)obj2).hidden2;
                            float f10 = (float)Math.tanh(f6);
                            hidden2[obj5] = f10;
                            obj5++;
                            break;
                        }

                        int obj7 = i6 + i7;
                        float f7 = weights[obj7];
                        float f8 = ((NeuroRotationModel$Work)obj2).hidden1[i7];
                        float f9 = f7 * f8;
                        f6 += f9;
                        i7++;
                    }
                }
            }

            int obj3 = ((NeuroRotationModel)obj).hidden1BiasOffset + i;
            float f = weights[obj3];
            int inputWeightsOffset = ((NeuroRotationModel)obj).inputWeightsOffset;
            int inputSize = ((NeuroRotationModel)obj).inputSize;
            int i2 = i * inputSize;
            int i3 = inputWeightsOffset + i2;
            int i4 = 0;

            while (true) {
                int inputSize2 = ((NeuroRotationModel)obj).inputSize;
                if (i4 >= inputSize2) {
                    float[] hidden1 = ((NeuroRotationModel$Work)obj2).hidden1;
                    float f5 = (float)Math.tanh(f);
                    hidden1[i] = f5;
                    i++;
                    break;
                }

                int obj4 = i3 + i4;
                float f2 = weights[obj4];
                float f3 = ((NeuroRotationModel$Work)obj2).normalizedInput[i4];
                float f4 = f2 * f3;
                f += f4;
                i4++;
            }
        }
    }

    public static Object resolveObject626(Object obj) throws IOException {
        try {
            try {
                OpenOption[] obj2 = new OpenOption[0];
                InputStream inputStream = Files.newInputStream((Path)obj, obj2);
                BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream);

                NeuroRotationModel neuroRotationModel;
                try (DataInputStream dataInputStream = new DataInputStream(bufferedInputStream)) {
                    if (dataInputStream.readInt() != 1314410066) {
                        throw Exceptions.rethrow(new IOException("не файл модели Neuro"));
                    }

                    int obj3 = dataInputStream.readInt();
                    if (obj3 != 2) {
                        String obj4 = ("версия модели " + obj3 + ", нужна 2");
                        throw Exceptions.rethrow(new IOException(obj4));
                    }

                    int obj5 = dataInputStream.readInt();
                    int i = dataInputStream.readInt();
                    int i2 = dataInputStream.readInt();
                    int i3 = dataInputStream.readInt();
                    if (obj5 != 29 || i3 != 4 || i < 1 || i > 1024 || i2 < 1 || i2 > 1024) {
                        String obj6 = ("модель другой формы (" + obj5 + " входов, " + i3 + " компонент)");
                        throw Exceptions.rethrow(new IOException(obj6));
                    }

                    neuroRotationModel = new NeuroRotationModel(obj5, i, i2);
                    int maxStillTicks = dataInputStream.readInt();
                    neuroRotationModel.maxStillTicks = maxStillTicks;
                    int sampleCount = dataInputStream.readInt();
                    neuroRotationModel.sampleCount = sampleCount;
                    float validationLoss = dataInputStream.readFloat();
                    neuroRotationModel.validationLoss = validationLoss;
                    float humanHitboxRate = dataInputStream.readFloat();
                    neuroRotationModel.humanHitboxRate = humanHitboxRate;
                    float modelHitboxRate = dataInputStream.readFloat();
                    neuroRotationModel.modelHitboxRate = modelHitboxRate;
                    float humanMeanStep = dataInputStream.readFloat();
                    neuroRotationModel.humanMeanStep = humanMeanStep;
                    float modelMeanStep = dataInputStream.readFloat();
                    neuroRotationModel.modelMeanStep = modelMeanStep;
                    float humanStationaryFraction = dataInputStream.readFloat();
                    neuroRotationModel.humanStationaryFraction = humanStationaryFraction;
                    float modelStationaryFraction = dataInputStream.readFloat();
                    neuroRotationModel.modelStationaryFraction = modelStationaryFraction;
                    float replayFraction = dataInputStream.readFloat();
                    neuroRotationModel.replayFraction = replayFraction;
                    float meanReplayRun = dataInputStream.readFloat();
                    neuroRotationModel.meanReplayRun = meanReplayRun;
                    long createdMillis = dataInputStream.readLong();
                    neuroRotationModel.createdMillis = createdMillis;
                    float[] featureMean = neuroRotationModel.featureMean;
                    execStep340(dataInputStream, featureMean);
                    float[] featureInverseStd = neuroRotationModel.featureInverseStd;
                    execStep340(dataInputStream, featureInverseStd);
                    float[] weights = neuroRotationModel.weights;
                    execStep340(dataInputStream, weights);
                    NeuroMotionReplay motionReplay = NeuroMotionReplay.read(dataInputStream);
                    neuroRotationModel.motionReplay = motionReplay;
                    if (dataInputStream.read() != -1) {
                        throw Exceptions.rethrow(new IOException("лишние данные в конце файла"));
                    }

                    if (neuroRotationModel.maxStillTicks < 1 || neuroRotationModel.maxStillTicks > 200) {
                        throw Exceptions.rethrow(new IOException("испорченные метаданные"));
                    }
                }

                return neuroRotationModel;
            } catch (Throwable failure3) {
                throw Exceptions.rethrow(failure3);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static float lossImpl(Object instance, Object work, float targetYaw, float targetPitch, boolean stationary, boolean computeGradients) {
        Object obj = work;
        float f = targetYaw;
        float f2 = targetPitch;
        boolean flag = stationary;
        boolean flag2 = computeGradients;
        float[] outputs = ((NeuroRotationModel$Work)work).outputs;
        float[] outputGradients = ((NeuroRotationModel$Work)work).outputGradients;
        float f3 = outputs[0];
        float f4;
        if (flag) {
            f4 = softplusImpl(-f3);
        } else {
            f4 = softplusImpl(f3);
        }

        if (flag2) {
            Arrays.fill(outputGradients, 0.0F);
            float sigmoidResult = sigmoidImpl(f3);
            float f5;
            if (flag) {
                f5 = 1.0F;
            } else {
                f5 = 0.0F;
            }

            float obj2 = sigmoidResult - f5;
            outputGradients[0] = obj2;
        }

        if (flag) {
            return f4;
        }

        double negativeInfinity = Double.NEGATIVE_INFINITY;

        for (int i = 0; i < 4; i++) {
            int obj3 = 5 * i;
            int i2 = 1 + obj3;
            double d = outputs[i2];
            negativeInfinity = Math.max(negativeInfinity, d);
        }

        double obj4 = 0.0;

        for (int i3 = 0; i3 < 4; i3++) {
            int obj5 = 5 * i3;
            int i4 = 1 + obj5;
            double d2 = Math.exp(outputs[i4] - negativeInfinity);
            obj4 += d2;
        }

        double obj6 = Math.log(obj4);
        double d3 = negativeInfinity + obj6;
        double negativeInfinity2 = Double.NEGATIVE_INFINITY;

        for (int i5 = 0; i5 < 4; i5++) {
            int obj7 = 5 * i5;
            int i6 = 1 + obj7;
            int i7 = i6 + 3;
            float clampSigmaResult3 = clampSigmaImpl(outputs[i7]);
            int i8 = i6 + 4;
            float clampSigmaResult4 = clampSigmaImpl(outputs[i8]);
            int i9 = i6 + 1;
            float f6 = outputs[i9];
            double d4 = f - f6;
            double d5 = Math.exp(-clampSigmaResult3);
            double d6 = d4 * d5;
            int i10 = i6 + 2;
            float f7 = outputs[i10];
            double d7 = f2 - f7;
            double d8 = Math.exp(-clampSigmaResult4);
            double d9 = d7 * d8;
            double[] mixtureWeights = ((NeuroRotationModel$Work)obj).mixtureWeights;
            double d10 = outputs[i6] - d3;
            double d11 = d6 * d6;
            double d12 = d9 * d9;
            double d13 = d11 + d12;
            double d14 = 0.5 * d13;
            double d15 = d10 - d14;
            double d16 = clampSigmaResult3;
            double d17 = d15 - d16;
            double d18 = clampSigmaResult4;
            double d19 = d17 - d18;
            double logTwoPi = LOG_TWO_PI;
            double d20 = d19 - logTwoPi;
            mixtureWeights[i5] = d20;
            double d21 = ((NeuroRotationModel$Work)obj).mixtureWeights[i5];
            negativeInfinity2 = Math.max(negativeInfinity2, d21);
        }

        double obj8 = 0.0;

        for (int i11 = 0; i11 < 4; i11++) {
            double obj9 = Math.exp(((NeuroRotationModel$Work)obj).mixtureWeights[i11] - negativeInfinity2);
            obj8 += obj9;
        }

        double obj10 = Math.log(obj8);
        double d22 = negativeInfinity2 + obj10;
        float f8 = (float)(-d22);
        float f9 = f4 + f8;
        if (flag2) {
            for (int i12 = 0; i12 < 4; i12++) {
                int obj11 = 5 * i12;
                int i13 = 1 + obj11;
                float f10 = (float)Math.exp(((NeuroRotationModel$Work)obj).mixtureWeights[i12] - d22);
                float f11 = (float)Math.exp(outputs[i13] - d3);
                int i14 = i13 + 3;
                float clampSigmaResult = clampSigmaImpl(outputs[i14]);
                int i15 = i13 + 4;
                float clampSigmaResult2 = clampSigmaImpl(outputs[i15]);
                float f12 = (float)Math.exp(-2.0F * clampSigmaResult);
                float f13 = (float)Math.exp(-2.0F * clampSigmaResult2);
                int i16 = i13 + 1;
                float f14 = outputs[i16];
                float f15 = f - f14;
                int i17 = i13 + 2;
                float f16 = outputs[i17];
                float f17 = f2 - f16;
                float f18 = f11 - f10;
                outputGradients[i13] = f18;
                int i18 = i13 + 1;
                float f19 = -f10 * f15 * f12;
                outputGradients[i18] = f19;
                int i19 = i13 + 2;
                float f20 = -f10 * f17 * f13;
                outputGradients[i19] = f20;
                int i20 = i13 + 3;
                int i21 = i13 + 3;
                boolean flag3 = evalCheck329(outputs[i21]);
                float f22;
                if (flag3) {
                    float obj12 = f15 * f15 * f12;
                    float f21 = 1.0F - obj12;
                    f22 = f10 * f21;
                } else {
                    f22 = 0.0F;
                }

                outputGradients[i20] = f22;
                int i22 = i13 + 4;
                int i23 = i13 + 4;
                boolean flag4 = evalCheck329(outputs[i23]);
                float f24;
                if (flag4) {
                    float obj13 = f17 * f17 * f13;
                    float f23 = 1.0F - obj13;
                    f24 = f10 * f23;
                } else {
                    f24 = 0.0F;
                }

                outputGradients[i22] = f24;
            }
        }

        return f9;
    }

    public static void normalizeImpl(Object instance, Object features, int offset, Object output) {
        Object obj = instance;
        Object obj2 = features;
        int i = offset;
        Object obj3 = output;
        int i2 = 0;

        while (true) {
            int inputSize = ((NeuroRotationModel)obj).inputSize;
            if (i2 >= inputSize) {
                return;
            }

            int obj4 = i + i2;
            float f = ((float[])obj2)[obj4];
            float f2 = ((NeuroRotationModel)obj).featureMean[i2];
            float f3 = f - f2;
            float f4 = ((NeuroRotationModel)obj).featureInverseStd[i2];
            float f5 = f3 * f4;
            ((float[])obj3)[i2] = f5;
            i2++;
        }
    }

    public static void execStep577(Object obj, Object obj2) throws IOException {
        try {
            try {
                Object obj3 = obj;
                Path parent = ((Path)obj2).getParent();
                FileAttribute[] fileAttributeArr = new FileAttribute[0];
                Files.createDirectories(parent, fileAttributeArr);
                String str = ((String.valueOf(((Path)obj2).getFileName())) + ".part");
                Path path = ((Path)obj2).resolveSibling(str);
                OpenOption[] openOptionArr = new OpenOption[0];
                OutputStream outputStream = Files.newOutputStream(path, openOptionArr);
                BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(outputStream);

                try (DataOutputStream dataOutputStream = new DataOutputStream(bufferedOutputStream)) {
                    dataOutputStream.writeInt(1314410066);
                    dataOutputStream.writeInt(2);
                    int inputSize = ((NeuroRotationModel)obj3).inputSize;
                    dataOutputStream.writeInt(inputSize);
                    int hidden1Size = ((NeuroRotationModel)obj3).hidden1Size;
                    dataOutputStream.writeInt(hidden1Size);
                    int hidden2Size = ((NeuroRotationModel)obj3).hidden2Size;
                    dataOutputStream.writeInt(hidden2Size);
                    dataOutputStream.writeInt(4);
                    int maxStillTicks = ((NeuroRotationModel)obj3).maxStillTicks;
                    dataOutputStream.writeInt(maxStillTicks);
                    int sampleCount = ((NeuroRotationModel)obj3).sampleCount;
                    dataOutputStream.writeInt(sampleCount);
                    float[] floats = new float[9];
                    float validationLoss = ((NeuroRotationModel)obj3).validationLoss;
                    floats[0] = validationLoss;
                    float humanHitboxRate = ((NeuroRotationModel)obj3).humanHitboxRate;
                    floats[1] = humanHitboxRate;
                    float modelHitboxRate = ((NeuroRotationModel)obj3).modelHitboxRate;
                    floats[2] = modelHitboxRate;
                    float humanMeanStep = ((NeuroRotationModel)obj3).humanMeanStep;
                    floats[3] = humanMeanStep;
                    float modelMeanStep = ((NeuroRotationModel)obj3).modelMeanStep;
                    floats[4] = modelMeanStep;
                    float humanStationaryFraction = ((NeuroRotationModel)obj3).humanStationaryFraction;
                    floats[5] = humanStationaryFraction;
                    float modelStationaryFraction = ((NeuroRotationModel)obj3).modelStationaryFraction;
                    floats[6] = modelStationaryFraction;
                    float replayFraction = ((NeuroRotationModel)obj3).replayFraction;
                    floats[7] = replayFraction;
                    float meanReplayRun = ((NeuroRotationModel)obj3).meanReplayRun;
                    floats[8] = meanReplayRun;
                    int length = Array.getLength(floats);

                    for (int i = 0; i < length; i++) {
                        float obj4 = floats[i];
                        dataOutputStream.writeFloat(obj4);
                    }

                    long createdMillis = ((NeuroRotationModel)obj3).createdMillis;
                    dataOutputStream.writeLong(createdMillis);
                    float[] featureMean = ((NeuroRotationModel)obj3).featureMean;
                    int length2 = Array.getLength(featureMean);

                    for (int i2 = 0; i2 < length2; i2++) {
                        float obj5 = featureMean[i2];
                        dataOutputStream.writeFloat(obj5);
                    }

                    float[] featureInverseStd = ((NeuroRotationModel)obj3).featureInverseStd;
                    int length3 = Array.getLength(featureInverseStd);

                    for (int i3 = 0; i3 < length3; i3++) {
                        float obj6 = featureInverseStd[i3];
                        dataOutputStream.writeFloat(obj6);
                    }

                    float[] weights = ((NeuroRotationModel)obj3).weights;
                    int length4 = Array.getLength(weights);

                    for (int i4 = 0; i4 < length4; i4++) {
                        float obj7 = weights[i4];
                        dataOutputStream.writeFloat(obj7);
                    }

                    NeuroMotionReplay.execStep525(((NeuroRotationModel)obj3).motionReplay, dataOutputStream);
                }

                CopyOption[] obj8 = new CopyOption[2];
                StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
                obj8[0] = replaceExisting;
                StandardCopyOption atomicMove = StandardCopyOption.ATOMIC_MOVE;
                obj8[1] = atomicMove;
                Files.move(path, (Path)obj2, obj8);
            } catch (Throwable failure3) {
                throw Exceptions.rethrow(failure3);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static float sigmoidImpl(float value) {
        float obj = (float)Math.exp(-value);
        float f = 1.0F + obj;
        return 1.0F / f;
    }

    public static float softplusImpl(float value) {
        int obj = value != 0.0F ? (!Float.isNaN(value) && !Float.isNaN(0.0F) ? Float.compare(value, 0.0F) : -1) : 0;
        float f;
        if (obj > 0) {
            float obj2 = (float)Math.log1p(Math.exp(-value));
            f = value + obj2;
        } else {
            f = (float)Math.log1p(Math.exp(value));
        }

        return f;
    }

    public static float meanReplayRunImpl(Object instance) {
        return ((NeuroRotationModel)instance).meanReplayRun;
    }

    public static Object motionReplayImpl(Object instance) {
        return ((NeuroRotationModel)instance).motionReplay;
    }

    public static float replayFractionImpl(Object instance) {
        return ((NeuroRotationModel)instance).replayFraction;
    }

    public static float humanHitboxRateImpl(Object instance) {
        return ((NeuroRotationModel)instance).humanHitboxRate;
    }

    public static float humanMeanStepImpl(Object instance) {
        return ((NeuroRotationModel)instance).humanMeanStep;
    }

    public static float humanStationaryFractionImpl(Object instance) {
        return ((NeuroRotationModel)instance).humanStationaryFraction;
    }

    public static int maxStillTicksImpl(Object instance) {
        return ((NeuroRotationModel)instance).maxStillTicks;
    }

    public static float modelHitboxRateImpl(Object instance) {
        return ((NeuroRotationModel)instance).modelHitboxRate;
    }

    public static float modelMeanStepImpl(Object instance) {
        return ((NeuroRotationModel)instance).modelMeanStep;
    }

    public static float modelStationaryFractionImpl(Object instance) {
        return ((NeuroRotationModel)instance).modelStationaryFraction;
    }

    public static void sampleImpl(Object instance, Object features, Object work, Object random, float temperature, boolean allowStationary, Object output) {
        label154: {
            boolean obj = allowStationary;
            float[] normalizedInput = ((NeuroRotationModel$Work)work).normalizedInput;
            normalizeImpl(instance, features, 0, normalizedInput);
            forwardImpl(instance, work);
            float[] outputs = ((NeuroRotationModel$Work)work).outputs;
            int i = temperature != 0.05F ? (!Float.isNaN(temperature) && !Float.isNaN(0.05F) ? Float.compare(temperature, 0.05F) : 1) : 0;
            boolean flag = i < 0;
            float sigmoidResult = sigmoidImpl(outputs[0]);
            if (obj) {
                if (flag) {
                    int obj2 = sigmoidResult != 0.5F ? (!Float.isNaN(sigmoidResult) && !Float.isNaN(0.5F) ? Float.compare(sigmoidResult, 0.5F) : -1) : 0;
                    if (obj2 > 0) {
                        break label154;
                    }
                } else {
                    float obj3 = ((Random)random).nextFloat();
                    int i2 = obj3 != sigmoidResult ? (!Float.isNaN(obj3) && !Float.isNaN(sigmoidResult) ? Float.compare(obj3, sigmoidResult) : 1) : 0;
                    if (i2 < 0) {
                        break label154;
                    }
                }
            }

            int obj4 = 0;
            double negativeInfinity = Double.NEGATIVE_INFINITY;

            for (int i3 = 0; i3 < 4; i3++) {
                int obj5 = 5 * i3;
                int i4 = 1 + obj5;
                double d = outputs[i4];
                int i5 = d != negativeInfinity
                    ? (!Double.isNaN(d) && !Double.isNaN(negativeInfinity) ? Double.compare(d, negativeInfinity) : -1)
                    : 0;
                if (i5 > 0) {
                    int obj6 = 5 * i3;
                    int i6 = 1 + obj6;
                    negativeInfinity = outputs[i6];
                    obj4 = i3;
                }
            }

            if (!flag) {
                double obj7 = 0.0;

                for (int i7 = 0; i7 < 4; i7++) {
                    int obj8 = 5 * i7;
                    int i8 = 1 + obj8;
                    double d2 = Math.exp(outputs[i8] - negativeInfinity);
                    obj7 += d2;
                }

                double obj9 = ((Random)random).nextDouble() * obj7;

                for (int i9 = 0; i9 < 4; i9++) {
                    int obj10 = 5 * i9;
                    int i10 = 1 + obj10;
                    double d3 = Math.exp(outputs[i10] - negativeInfinity);
                    obj9 -= d3;
                    int i11 = obj9 != 0.0 ? (!Double.isNaN(obj9) && !Double.isNaN(0.0) ? Double.compare(obj9, 0.0) : 1) : 0;
                    if (i11 <= 0) {
                        obj4 = i9;
                        break;
                    }
                }
            }

            int obj11 = 5 * obj4;
            int i12 = 1 + obj11;
            int i13 = i12 + 1;
            float f = outputs[i13];
            int i14 = i12 + 2;
            float f2 = outputs[i14];
            if (!flag) {
                float obj12 = (float)((Random)random).nextGaussian();
                int i15 = i12 + 3;
                float f3 = (float)Math.exp(clampSigmaImpl(outputs[i15]));
                float f4 = obj12 * f3 * temperature;
                f += f4;
                float f5 = (float)((Random)random).nextGaussian();
                int i16 = i12 + 4;
                float f6 = (float)Math.exp(clampSigmaImpl(outputs[i16]));
                float f7 = f5 * f6 * temperature;
                f2 += f7;
            }

            float obj13 = -8.0F;
            float f8 = AimMath.sinhScaled(clampImpl(f, obj13, 8.0F));
            float f9 = -60.0F;
            float clampResult = clampImpl(f8, f9, 60.0F);
            ((float[])output)[0] = clampResult;
            float f10 = -8.0F;
            float f11 = AimMath.sinhScaled(clampImpl(f2, f10, 8.0F));
            float f12 = -45.0F;
            float clampResult2 = clampImpl(f11, f12, 45.0F);
            ((float[])output)[1] = clampResult2;
            return;
        }

        ((float[])output)[1] = 0.0F;
        ((float[])output)[0] = 0.0F;
    }

    public static void sampleConstrainedImpl(
        Object instance,
        Object features,
        Object work,
        Object random,
        float temperature,
        boolean allowStationary,
        boolean urgent,
        float yawError,
        float pitchError,
        float yawHalfSize,
        float pitchHalfSize,
        Object output
    ) {
        float obj;
        boolean flag;
        boolean flag2;
        float f;
        float f2;
        float f3;
        float f4;
        Object obj2;
        Object obj3;
        float[] floats;
        boolean flag3;
        label350: {
            obj2 = work;
            obj3 = random;
            obj = temperature;
            flag = allowStationary;
            flag2 = urgent;
            f = yawError;
            f2 = pitchError;
            f3 = yawHalfSize;
            f4 = pitchHalfSize;
            float[] normalizedInput = ((NeuroRotationModel$Work)work).normalizedInput;
            normalizeImpl(instance, features, 0, normalizedInput);
            forwardImpl(instance, work);
            floats = ((NeuroRotationModel$Work)work).outputs;
            float f5 = Math.abs(yawError);
            float f6 = yawHalfSize * 0.85F;
            int i = f5 != f6 ? (!Float.isNaN(f5) && !Float.isNaN(f6) ? Float.compare(f5, f6) : 1) : 0;
            if (i <= 0) {
                float obj4 = Math.abs(pitchError);
                float f7 = pitchHalfSize * 0.85F;
                int i2 = obj4 != f7 ? (!Float.isNaN(obj4) && !Float.isNaN(f7) ? Float.compare(obj4, f7) : 1) : 0;
                if (i2 <= 0) {
                    flag3 = true;
                    break label350;
                }
            }

            flag3 = false;
        }

        if (flag && !flag2 && flag3) {
            float obj5 = ((Random)random).nextFloat();
            float sigmoidResult = sigmoidImpl(floats[0]);
            int i3 = obj5 != sigmoidResult ? (!Float.isNaN(obj5) && !Float.isNaN(sigmoidResult) ? Float.compare(obj5, sigmoidResult) : 1) : 0;
            if (i3 < 0) {
                ((float[])output)[1] = 0.0F;
                ((float[])output)[0] = 0.0F;
                return;
            }
        }

        int obj6 = 0;
        double negativeInfinity = Double.NEGATIVE_INFINITY;

        for (int i4 = 0; i4 < 4; i4++) {
            int obj7 = 5 * i4;
            int i5 = 1 + obj7;
            double d = floats[i5];
            int i6 = d != negativeInfinity
                ? (!Double.isNaN(d) && !Double.isNaN(negativeInfinity) ? Double.compare(d, negativeInfinity) : -1)
                : 0;
            if (i6 > 0) {
                int obj8 = 5 * i4;
                int i7 = 1 + obj8;
                negativeInfinity = floats[i7];
                obj6 = i4;
            }
        }

        double obj9 = 0.0;

        for (int i8 = 0; i8 < 4; i8++) {
            double[] mixtureWeights = ((NeuroRotationModel$Work)obj2).mixtureWeights;
            int i9 = 5 * i8;
            int i10 = 1 + i9;
            double d2 = Math.exp(floats[i10] - negativeInfinity);
            mixtureWeights[i8] = d2;
            double d3 = ((NeuroRotationModel$Work)obj2).mixtureWeights[i8];
            obj9 += d3;
        }

        float obj10 = 0.0F;
        float f8 = 0.0F;
        float positiveInfinity = Float.POSITIVE_INFINITY;
        float f9;
        if (flag2) {
            f9 = 0.9F;
        } else {
            f9 = 1.15F;
        }

        float obj11 = yawHalfSize * f9;
        float f10;
        if (flag2) {
            f10 = 0.0F;
        } else {
            f10 = 3.5F;
        }

        float obj12 = Math.max(obj11, f10);
        float f11;
        if (flag2) {
            f11 = 0.9F;
        } else {
            f11 = 1.15F;
        }

        float obj13 = pitchHalfSize * f11;
        float f12;
        if (flag2) {
            f12 = 0.0F;
        } else {
            f12 = 3.5F;
        }

        float obj14 = Math.max(obj13, f12);

        for (int i11 = 0; i11 < 8; i11++) {
            int obj15 = obj6;
            if (i11 > 0) {
                double obj16 = ((Random)obj3).nextDouble() * obj9;

                for (int i12 = 0; i12 < 4; i12++) {
                    double obj17 = ((NeuroRotationModel$Work)obj2).mixtureWeights[i12];
                    obj16 -= obj17;
                    int i13 = obj16 != 0.0 ? (!Double.isNaN(obj16) && !Double.isNaN(0.0) ? Double.compare(obj16, 0.0) : 1) : 0;
                    if (i13 <= 0) {
                        obj15 = i12;
                        break;
                    }
                }
            }

            int obj18 = 5 * obj15;
            int i14 = 1 + obj18;
            int i15 = i14 + 1;
            float f13 = floats[i15];
            int i16 = i14 + 2;
            float f14 = floats[i16];
            if (i11 > 0) {
                int obj19 = obj != 0.05F ? (!Float.isNaN(obj) && !Float.isNaN(0.05F) ? Float.compare(obj, 0.05F) : -1) : 0;
                if (obj19 >= 0) {
                    int obj20 = i14 + 3;
                    float f15 = Math.min((float)Math.exp(clampSigmaImpl(floats[obj20])), 1.6F) * obj;
                    int i17 = i14 + 4;
                    float f16 = Math.min((float)Math.exp(clampSigmaImpl(floats[i17])), 1.6F) * obj;
                    float f17 = (float)((Random)obj3).nextGaussian() * f15;
                    f13 += f17;
                    float f18 = (float)((Random)obj3).nextGaussian() * f16;
                    f14 += f18;
                }
            }

            float obj21 = -8.0F;
            float f19 = AimMath.sinhScaled(clampImpl(f13, obj21, 8.0F));
            float f20 = -60.0F;
            float clampResult = clampImpl(f19, f20, 60.0F);
            float f21 = -8.0F;
            float f22 = AimMath.sinhScaled(clampImpl(f14, f21, 8.0F));
            float f23 = -45.0F;
            float clampResult2 = clampImpl(f22, f23, 45.0F);
            float f24 = AimMath.wrapDegrees(f - clampResult);
            float f25 = f2 - clampResult2;
            float f26 = Math.abs(f24);
            float f27 = f3 * 0.7F;
            float f28 = f26 - f27;
            float f29 = Math.max(0.0F, f28) / f3;
            float f30 = Math.abs(f25);
            float f31 = f4 * 0.7F;
            float f32 = f30 - f31;
            float f33 = Math.max(0.0F, f32) / f4;
            double d4 = f29;
            double d5 = f33;
            float f34 = (float)Math.hypot(d4, d5);
            float f35 = Math.abs(f);
            float f36 = f3 * 0.85F;
            int i18 = f35 != f36 ? (!Float.isNaN(f35) && !Float.isNaN(f36) ? Float.compare(f35, f36) : -1) : 0;
            if (i18 > 0) {
                float obj22 = clampResult * f;
                int i19 = obj22 != 0.0F ? (!Float.isNaN(obj22) && !Float.isNaN(0.0F) ? Float.compare(obj22, 0.0F) : 1) : 0;
                if (i19 < 0) {
                    float obj23 = Math.abs(clampResult);
                    int i20 = obj23 != 0.75F ? (!Float.isNaN(obj23) && !Float.isNaN(0.75F) ? Float.compare(obj23, 0.75F) : -1) : 0;
                    if (i20 > 0) {
                        float obj24 = Math.abs(clampResult) / f3;
                        float f37 = 8.0F + obj24;
                        f34 += f37;
                    }
                }
            }

            float obj25 = Math.abs(f2);
            float f38 = f4 * 0.85F;
            int i21 = obj25 != f38 ? (!Float.isNaN(obj25) && !Float.isNaN(f38) ? Float.compare(obj25, f38) : -1) : 0;
            if (i21 > 0) {
                float obj26 = clampResult2 * f2;
                int i22 = obj26 != 0.0F ? (!Float.isNaN(obj26) && !Float.isNaN(0.0F) ? Float.compare(obj26, 0.0F) : 1) : 0;
                if (i22 < 0) {
                    float obj27 = Math.abs(clampResult2);
                    int i23 = obj27 != 0.75F ? (!Float.isNaN(obj27) && !Float.isNaN(0.75F) ? Float.compare(obj27, 0.75F) : -1) : 0;
                    if (i23 > 0) {
                        float obj28 = Math.abs(clampResult2) / f4;
                        float f39 = 8.0F + obj28;
                        f34 += f39;
                    }
                }
            }

            float obj29 = f * f24;
            int i24 = obj29 != 0.0F ? (!Float.isNaN(obj29) && !Float.isNaN(0.0F) ? Float.compare(obj29, 0.0F) : 1) : 0;
            if (i24 < 0) {
                float obj30 = Math.abs(f24);
                int i25 = obj30 != obj12 ? (!Float.isNaN(obj30) && !Float.isNaN(obj12) ? Float.compare(obj30, obj12) : -1) : 0;
                if (i25 > 0) {
                    float obj31 = Math.abs(f24) / f3;
                    float f40 = 6.0F + obj31;
                    f34 += f40;
                }
            }

            float obj32 = f2 * f25;
            int i26 = obj32 != 0.0F ? (!Float.isNaN(obj32) && !Float.isNaN(0.0F) ? Float.compare(obj32, 0.0F) : 1) : 0;
            if (i26 < 0) {
                float obj33 = Math.abs(f25);
                int i27 = obj33 != obj14 ? (!Float.isNaN(obj33) && !Float.isNaN(obj14) ? Float.compare(obj33, obj14) : -1) : 0;
                if (i27 > 0) {
                    float obj34 = Math.abs(f25) / f4;
                    float f41 = 6.0F + obj34;
                    f34 += f41;
                }
            }

            int obj35 = f34 != 0.01F ? (!Float.isNaN(f34) && !Float.isNaN(0.01F) ? Float.compare(f34, 0.01F) : 1) : 0;
            if (obj35 < 0) {
                float obj36 = ((Random)obj3).nextFloat() * 0.08F;
                f34 += obj36;
            }

            int obj37 = f34 != positiveInfinity
                ? (!Float.isNaN(f34) && !Float.isNaN(positiveInfinity) ? Float.compare(f34, positiveInfinity) : 1)
                : 0;
            if (obj37 < 0) {
                positiveInfinity = f34;
                obj10 = clampResult;
                f8 = clampResult2;
            }
        }

        ((float[])output)[0] = obj10;
        ((float[])output)[1] = f8;
    }

    public static int sampleCountImpl(Object instance) {
        return ((NeuroRotationModel)instance).sampleCount;
    }

    public static float validationLossImpl(Object instance) {
        return ((NeuroRotationModel)instance).validationLoss;
    }

    public static Object newWorkImpl(Object instance) {
        return new NeuroRotationModel$Work((NeuroRotationModel)instance);
    }

    public static void execStep340(Object obj, Object obj2) {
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
                        throw Exceptions.rethrow(new IOException("в весах nan/inf"));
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

    public static boolean evalCheck329(float f) {
        float obj = -6.0F;
        int i = f != obj ? (!Float.isNaN(f) && !Float.isNaN(obj) ? Float.compare(f, obj) : -1) : 0;
        if (i <= 0) {
            return false;
        }

        int obj2 = f != 3.0F ? (!Float.isNaN(f) && !Float.isNaN(3.0F) ? Float.compare(f, 3.0F) : 1) : 0;
        return obj2 < 0;
    }

    public static void execStep921(Object obj, Object obj2, int i, int i2, int i3) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int i4 = i;
        int i5 = i2;
        int i6 = i3;
        double d = i2 + i3;
        float f = (float)Math.sqrt(6.0 / d);
        int i7 = 0;

        while (true) {
            int obj5 = i5 * i6;
            if (i7 >= obj5) {
                return;
            }

            float[] weights = ((NeuroRotationModel)obj3).weights;
            int i8 = i4 + i7;
            float f2 = (((Random)obj4).nextFloat() * 2.0F - 1.0F) * f;
            weights[i8] = f2;
            i7++;
        }
    }

    static {
        float logTwoPi = (float)Math.log(Math.PI * 2);
        LOG_TWO_PI = logTwoPi;
    }
}

final class NeuroRotationModel$Work {
    public final float[] normalizedInput;
    public final float[] hidden1;
    public final float[] hidden2;
    public final float[] outputs;
    public final float[] outputGradients;
    public final float[] hidden2Gradients;
    public final float[] hidden1Gradients;
    public final double[] mixtureWeights;
    public final NeuroRotationModel model;

    public NeuroRotationModel$Work(NeuroRotationModel neuroRotationModel) {
        Objects.requireNonNull(neuroRotationModel);
        this.model = neuroRotationModel;
        super();
        int i = this.model.inputSize;
        this.normalizedInput = new float[i];
        int i2 = this.model.hidden1Size;
        this.hidden1 = new float[i2];
        int i3 = this.model.hidden2Size;
        this.hidden2 = new float[i3];
        this.outputs = new float[21];
        this.outputGradients = new float[21];
        int i4 = this.model.hidden2Size;
        this.hidden2Gradients = new float[i4];
        int i5 = this.model.hidden1Size;
        this.hidden1Gradients = new float[i5];
        this.mixtureWeights = new double[4];
    }
}
