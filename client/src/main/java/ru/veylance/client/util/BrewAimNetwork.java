package ru.veylance.client.util;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Array;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public final class BrewAimNetwork {
    public static final int INPUTS = 6;
    public static final int HIDDEN_UNITS = 32;
    public static final int OUTPUTS = 4;
    private static final int FILE_MAGIC = 1314406734;
    private static final float[] WEIGHT_SCALES;
    private static final float OUTPUT_SCALE = 10.0F;
    public final float[] inputWeights = new float[192];
    public final float[] inputBias = new float[32];
    public final float[] hiddenWeights = new float[1024];
    public final float[] hiddenBias = new float[32];
    public final float[] outputWeights = new float[128];
    public final float[] outputBias = new float[4];
    public float loss = Float.intBitsToFloat(2143289344);
    public int sampleCount;

    private BrewAimNetwork() {
    }

    public static BrewAimNetwork random(Random random) {
        return (BrewAimNetwork)randomImpl(random);
    }

    public float lossValue() {
        return lossValueImpl(this);
    }

    public int samples() {
        return samplesImpl(this);
    }

    public float[] predict(float[] features, float scale) {
        return (float[])predictImpl(this, features, scale);
    }

    public static BrewAimNetwork train(List inputs_arg, List targets_arg, int iterations, long seed, BrewAimNetwork.Progress progress_arg) {
        Object inputs = inputs_arg;
        Object targets = targets_arg;
        Object progress = progress_arg;
        Object obj = inputs;
        Object obj2 = targets;
        int i = iterations;
        Object obj3 = progress;
        Random random = new Random(seed);
        int sampleCount = ((List)inputs).size();
        int[] ints = new int[sampleCount];
        int i2 = 0;

        while (i2 < sampleCount) {
            ints[i2] = i2++;
        }

        shuffleIndicesImpl(ints, random);
        int i3 = sampleCount * 15 / 100;
        int i4 = Math.max(1, i3);
        int i5 = sampleCount - i4;
        Object randomResult = randomImpl(random);
        Object obj4 = null;
        float maxValue = Float.MAX_VALUE;
        BrewAimNetwork.Adam adam = new BrewAimNetwork.Adam((BrewAimNetwork)randomResult);
        BrewAimNetwork.Grad grad = new BrewAimNetwork.Grad();
        BrewAimNetwork.Pass pass = new BrewAimNetwork.Pass();

        for (int i6 = 0; i6 < i; i6++) {
            int[] obj5 = Arrays.copyOf(ints, i5);
            shuffleIndicesImpl(obj5, random);

            for (int i7 = 0; i7 < i5; i7 += 64) {
                BrewAimNetwork.Grad.clearImpl(grad);
                int i8 = i7 + 64;
                int i9 = Math.min(i5, i8);

                for (int i10 = i7; i10 < i9; i10++) {
                    int obj6 = obj5[i10];
                    Object obj7 = ((List)obj).get(obj6);
                    float[] floats = (float[])obj7;
                    int i11 = obj5[i10];
                    Object obj8 = ((List)obj2).get(i11);
                    float[] floats2 = (float[])obj8;
                    BrewAimNetwork.Pass.accumulateGradientImpl(randomResult, floats, floats2, pass, grad);
                }

                float obj9 = i9 - i7;
                float f = 1.0F / obj9;
                float f2 = i6;
                float f3 = 0.8F * f2;
                float f4 = i;
                float f5 = f3 / f4;
                float f6 = 1.0F - f5;
                float f7 = 0.003F * f6;
                BrewAimNetwork.Adam.applyImpl(adam, randomResult, grad, f, f7);
            }

            float obj10 = 0.0F;

            for (int i12 = i5; i12 < sampleCount; i12++) {
                int obj11 = ints[i12];
                Object obj12 = ((List)obj).get(obj11);
                float[] floats3 = (float[])obj12;
                int i13 = ints[i12];
                Object obj13 = ((List)obj2).get(i13);
                float[] floats4 = (float[])obj13;
                float validationLossResult = BrewAimNetwork.Pass.validationLossImpl(randomResult, floats3, floats4, pass);
                obj10 += validationLossResult;
            }

            float obj14 = i4;
            float f8 = obj10 / obj14;
            int i14 = f8 != maxValue ? (!Float.isNaN(f8) && !Float.isNaN(maxValue) ? Float.compare(f8, maxValue) : 1) : 0;
            if (i14 < 0) {
                maxValue = f8;
                obj4 = copyNetworkImpl(randomResult);
            }

            if (obj3 != null) {
                float obj15 = i6 + 1;
                float f9 = i;
                float f10 = obj15 / f9;
                ((BrewAimNetwork.Progress)obj3).onProgress(f10);
            }
        }

        ((BrewAimNetwork)obj4).loss = maxValue;
        ((BrewAimNetwork)obj4).sampleCount = sampleCount;
        return (BrewAimNetwork)(obj4);
        }

    private float[][] parameterArrays() {
        return (float[][])networkArraysImpl(this);
    }

    private static float clamp(float value, float minimum, float maximum) {
        return clampImpl(value, minimum, maximum);
    }

    public void save(Path path) throws IOException {
        execStep625(this, path);

    }

    public static BrewAimNetwork load(Path path) {
        return (BrewAimNetwork)loadImpl(path);
    }

    public static float readValue1099(float f, float f2, float f3) {
        return clamp(f, f2, f3);
    }

    public static Object loadImpl(Object path) {
        Object obj = path;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (!Files.isRegularFile((Path)path, linkOptionArr)) {
            return null;
        }

        try {
            OpenOption[] obj2 = new OpenOption[0];
            InputStream inputStream = Files.newInputStream((Path)obj, obj2);
            BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream);

            try (DataInputStream dataInputStream = new DataInputStream(bufferedInputStream)) {
                if (dataInputStream.readInt() == 1314406734) {
                    BrewAimNetwork obj3 = new BrewAimNetwork();
                    float loss = dataInputStream.readFloat();
                    obj3.loss = loss;
                    int sampleCount = dataInputStream.readInt();
                    obj3.sampleCount = sampleCount;
                    Object networkArraysResult = networkArraysImpl(obj3);
                    int length = Array.getLength(networkArraysResult);
                    int i = 0;

                    while (i < length) {
                        Object obj4 = ((Object[])networkArraysResult)[i];
                        int i2 = 0;

                        while (true) {
                            int length2 = Array.getLength(obj4);
                            if (i2 >= length2) {
                                i++;
                                break;
                            }

                            float obj5 = dataInputStream.readFloat();
                            ((float[])obj4)[i2] = obj5;
                            i2++;
                        }
                    }

                    return obj3;
                } else {
                    return null;
                }
            }
        } catch (Throwable failure3) {
            if (failure3 instanceof Exception ex) {
                return null;
            } else {
                throw Exceptions.rethrow(failure3);
            }
        }

    }

    public static Object randomImpl(Object obj) {
        BrewAimNetwork brewAimNetwork = new BrewAimNetwork();
        fillRandomImpl(brewAimNetwork.inputWeights, 6, obj);
        fillRandomImpl(brewAimNetwork.hiddenWeights, 32, obj);
        fillRandomImpl(brewAimNetwork.outputWeights, 32, obj);
        int i = 0;

        while (true) {
            int length = Array.getLength(brewAimNetwork.outputWeights);
            if (i >= length) {
                float[] outputBias = brewAimNetwork.outputBias;
                float[] outputBias2 = brewAimNetwork.outputBias;
                float f2 = -1.0F;
                outputBias2[3] = f2;
                outputBias[2] = f2;
                return brewAimNetwork;
            }

            float[] outputWeights = brewAimNetwork.outputWeights;
            float f = outputWeights[i] * 0.1F;
            outputWeights[i] = f;
            i++;
        }

    }

    public static int samplesImpl(Object instance) {
        return ((BrewAimNetwork)instance).sampleCount;
    }

    public static void execStep625(Object obj, Object obj2) throws IOException {
        Object obj3 = obj;
        Path parent = ((Path)obj2).getParent();
        FileAttribute[] fileAttributeArr = new FileAttribute[0];
        Files.createDirectories(parent, fileAttributeArr);
        OpenOption[] openOptionArr = new OpenOption[0];
        OutputStream outputStream = Files.newOutputStream((Path)obj2, openOptionArr);
        BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(outputStream);

        try (DataOutputStream dataOutputStream = new DataOutputStream(bufferedOutputStream)) {
            dataOutputStream.writeInt(1314406734);
            float loss = ((BrewAimNetwork)obj3).loss;
            dataOutputStream.writeFloat(loss);
            int sampleCount = ((BrewAimNetwork)obj3).sampleCount;
            dataOutputStream.writeInt(sampleCount);
            Object networkArraysResult = networkArraysImpl(obj3);
            int length = Array.getLength(networkArraysResult);

            for (int i = 0; i < length; i++) {
                Object obj4 = ((Object[])networkArraysResult)[i];
                int length2 = Array.getLength(obj4);

                for (int i2 = 0; i2 < length2; i2++) {
                    float obj5 = ((float[])obj4)[i2];
                    dataOutputStream.writeFloat(obj5);
                }
            }
        }


    }

    public static float clampImpl(float value, float minimum, float maximum) {
        float obj = minimum;
        int i = value != minimum ? (!Float.isNaN(value) && !Float.isNaN(minimum) ? Float.compare(value, minimum) : 1) : 0;
        if (i >= 0) {
            int obj2 = value != maximum ? (!Float.isNaN(value) && !Float.isNaN(maximum) ? Float.compare(value, maximum) : -1) : 0;
            if (obj2 > 0) {
                obj = maximum;
            } else {
                obj = value;
            }
        }

        return obj;
    }

    public static float lossValueImpl(Object instance) {
        return ((BrewAimNetwork)instance).loss;
    }

    public static Object networkArraysImpl(Object instance) {
        float[][] obj = new float[6][];
        float[] inputWeights = ((BrewAimNetwork)instance).inputWeights;
        ((Object[])obj)[0] = inputWeights;
        float[] inputBias = ((BrewAimNetwork)instance).inputBias;
        ((Object[])obj)[1] = inputBias;
        float[] hiddenWeights = ((BrewAimNetwork)instance).hiddenWeights;
        ((Object[])obj)[2] = hiddenWeights;
        float[] hiddenBias = ((BrewAimNetwork)instance).hiddenBias;
        ((Object[])obj)[3] = hiddenBias;
        float[] outputWeights = ((BrewAimNetwork)instance).outputWeights;
        ((Object[])obj)[4] = outputWeights;
        float[] outputBias = ((BrewAimNetwork)instance).outputBias;
        ((Object[])obj)[5] = outputBias;
        return obj;
    }

    public static Object predictImpl(Object instance, Object features, float scale) {
        BrewAimNetwork.Pass pass = new BrewAimNetwork.Pass();
        forwardImpl(instance, features, pass);
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        float f = pass.output[0];
        float f2 = (float)Math.exp(pass.output[2]);
        float f3 = (float)threadLocalRandom.nextGaussian();
        float f4 = f2 * f3 * scale;
        float f5 = (f + f4) * 10.0F;
        float f6 = pass.output[1];
        float f7 = (float)Math.exp(pass.output[3]);
        float f8 = (float)threadLocalRandom.nextGaussian();
        float f9 = f7 * f8 * scale;
        float f10 = (f6 + f9) * 10.0F;
        return new float[]{f5, f10};
    }

    public static void forwardImpl(Object network, Object features, Object pass) {
        Object obj = network;
        Object obj2 = features;
        Object obj3 = pass;

        for (int i = 0; i < 6; i++) {
            float[] input = ((BrewAimNetwork.Pass)obj3).input;
            float f = ((float[])obj2)[i];
            float f2 = WEIGHT_SCALES[i];
            float f3 = f * f2;
            input[i] = f3;
        }

        for (int i2 = 0; i2 < 32; i2++) {
            float obj4 = ((BrewAimNetwork)obj).inputBias[i2];

            for (int i3 = 0; i3 < 6; i3++) {
                float[] inputWeights = ((BrewAimNetwork)obj).inputWeights;
                int i4 = i2 * 6 + i3;
                float f4 = inputWeights[i4];
                float f5 = ((BrewAimNetwork.Pass)obj3).input[i3];
                float f6 = f4 * f5;
                obj4 += f6;
            }

            float[] hidden = ((BrewAimNetwork.Pass)obj3).hidden;
            float f7 = (float)Math.tanh(obj4);
            hidden[i2] = f7;
        }

        for (int i5 = 0; i5 < 32; i5++) {
            float obj5 = ((BrewAimNetwork)obj).hiddenBias[i5];

            for (int i6 = 0; i6 < 32; i6++) {
                float[] hiddenWeights = ((BrewAimNetwork)obj).hiddenWeights;
                int i7 = i5 * 32 + i6;
                float f8 = hiddenWeights[i7];
                float f9 = ((BrewAimNetwork.Pass)obj3).hidden[i6];
                float f10 = f8 * f9;
                obj5 += f10;
            }

            float[] hiddenScratch = ((BrewAimNetwork.Pass)obj3).hiddenScratch;
            float f11 = (float)Math.tanh(obj5);
            hiddenScratch[i5] = f11;
        }

        for (int i8 = 0; i8 < 4; i8++) {
            float obj6 = ((BrewAimNetwork)obj).outputBias[i8];

            for (int i9 = 0; i9 < 32; i9++) {
                float[] outputWeights = ((BrewAimNetwork)obj).outputWeights;
                int i10 = i8 * 32 + i9;
                float f12 = outputWeights[i10];
                float f13 = ((BrewAimNetwork.Pass)obj3).hiddenScratch[i9];
                float f14 = f12 * f13;
                obj6 += f14;
            }

            float[] output3 = ((BrewAimNetwork.Pass)obj3).output;
            output3[i8] = obj6;
        }

        float[] output = ((BrewAimNetwork.Pass)obj3).output;
        float f15 = ((BrewAimNetwork.Pass)obj3).output[2];
        float f16 = -5.0F;
        float clampResult = clampImpl(f15, f16, 2.0F);
        output[2] = clampResult;
        float[] output2 = ((BrewAimNetwork.Pass)obj3).output;
        float f17 = ((BrewAimNetwork.Pass)obj3).output[3];
        float f18 = -5.0F;
        float clampResult2 = clampImpl(f17, f18, 2.0F);
        output2[3] = clampResult2;
    }

    public static void fillRandomImpl(Object array, int fanIn, Object random) {
        Object obj = array;
        Object obj2 = random;
        double d = fanIn;
        float f = (float)Math.sqrt(1.0 / d);
        int i = 0;

        while (true) {
            int length = Array.getLength(obj);
            if (i >= length) {
                return;
            }

            float obj3 = (float)((Random)obj2).nextGaussian() * f;
            ((float[])obj)[i] = obj3;
            i++;
        }

    }

    public static Object copyNetworkImpl(Object network) {
        BrewAimNetwork brewAimNetwork = new BrewAimNetwork();
        Object networkArraysResult = networkArraysImpl(network);
        Object networkArraysResult2 = networkArraysImpl(brewAimNetwork);
        int i = 0;

        while (true) {
            int length = Array.getLength(networkArraysResult);
            if (i >= length) {
                return brewAimNetwork;
            }

            Object obj = ((Object[])networkArraysResult)[i];
            Object obj2 = ((Object[])networkArraysResult2)[i];
            int length2 = Array.getLength(((Object[])networkArraysResult)[i]);
            System.arraycopy(obj, 0, obj2, 0, length2);
            i++;
        }

    }

    public static void shuffleIndicesImpl(Object indices, Object random) {
        Object obj = indices;
        Object obj2 = random;
        int length = Array.getLength(indices);

        for (int i = length - 1; i > 0; i--) {
            int obj3 = i + 1;
            int i2 = ((Random)obj2).nextInt(obj3);
            int i3 = ((int[])obj)[i];
            int i4 = ((int[])obj)[i2];
            ((int[])obj)[i] = i4;
            ((int[])obj)[i2] = i3;
        }

    }

    static {
        float[] weightScales = new float[]{0.033333335F, 0.033333335F, 0.1F, 0.1F, 0.1F, 0.1F};
        WEIGHT_SCALES = weightScales;
    }

    public static final class Adam {
        public final float[][] firstMoments;
        public final float[][] secondMoments;
        public int step;

        public Adam(BrewAimNetwork network) {
            Object networkArraysResult = BrewAimNetwork.networkArraysImpl(network);
            int length = Array.getLength(networkArraysResult);
            this.firstMoments = new float[length][];
            int length2 = Array.getLength(networkArraysResult);
            this.secondMoments = new float[length2][];
            int i = 0;

            while (true) {
                int length3 = Array.getLength(networkArraysResult);
                if (i >= length3) {
                    return;
                }

                float[][] firstMoments = this.firstMoments;
                int length4 = Array.getLength(((Object[])networkArraysResult)[i]);
                float[] floats = new float[length4];
                ((Object[])firstMoments)[i] = floats;
                float[][] secondMoments = this.secondMoments;
                int length5 = Array.getLength(((Object[])networkArraysResult)[i]);
                float[] floats2 = new float[length5];
                ((Object[])secondMoments)[i] = floats2;
                i++;
            }

        }

        public void apply(BrewAimNetwork network, BrewAimNetwork.Grad gradient, float batchScale, float learningRate) {
            applyImpl(this, network, gradient, batchScale, learningRate);
        }

        public static void applyImpl(Object instance, Object network, Object gradient, float batchScale, float learningRate) {
            Object obj = instance;
            float f = batchScale;
            float f2 = learningRate;
            int step = ((BrewAimNetwork.Adam)instance).step + 1;
            ((BrewAimNetwork.Adam)instance).step = step;
            Object networkArraysResult = BrewAimNetwork.networkArraysImpl(network);
            float[][] floats = new float[6][];
            float[] inputWeights = ((BrewAimNetwork.Grad)gradient).inputWeights;
            ((Object[])floats)[0] = inputWeights;
            float[] inputBias = ((BrewAimNetwork.Grad)gradient).inputBias;
            ((Object[])floats)[1] = inputBias;
            float[] hiddenWeights = ((BrewAimNetwork.Grad)gradient).hiddenWeights;
            ((Object[])floats)[2] = hiddenWeights;
            float[] hiddenBias = ((BrewAimNetwork.Grad)gradient).hiddenBias;
            ((Object[])floats)[3] = hiddenBias;
            float[] outputWeights = ((BrewAimNetwork.Grad)gradient).outputWeights;
            ((Object[])floats)[4] = outputWeights;
            float[] outputBias = ((BrewAimNetwork.Grad)gradient).outputBias;
            ((Object[])floats)[5] = outputBias;
            double step2 = ((BrewAimNetwork.Adam)instance).step;
            float f3 = (float)Math.pow(0.9, step2);
            float f4 = 1.0F - f3;
            double step3 = ((BrewAimNetwork.Adam)instance).step;
            float f5 = (float)Math.pow(0.999, step3);
            float f6 = 1.0F - f5;
            int i = 0;

            while (true) {
                int length = Array.getLength(networkArraysResult);
                if (i >= length) {
                    return;
                }

                int obj2 = 0;

                while (true) {
                    int length2 = Array.getLength(((Object[])networkArraysResult)[i]);
                    if (obj2 >= length2) {
                        i++;
                        break;
                    }

                    float obj3 = ((float[])((Object[])floats)[i])[obj2] * f;
                    float f7 = -5.0F;
                    float f8 = BrewAimNetwork.readValue1099(obj3, f7, 5.0F);
                    Object obj4 = ((Object[])((BrewAimNetwork.Adam)obj).firstMoments)[i];
                    float f9 = ((float[])((Object[])((BrewAimNetwork.Adam)obj).firstMoments)[i])[obj2];
                    float f10 = 0.9F * f9;
                    float f11 = 0.1F * f8;
                    float f12 = f10 + f11;
                    ((float[])obj4)[obj2] = f12;
                    Object obj5 = ((Object[])((BrewAimNetwork.Adam)obj).secondMoments)[i];
                    float f13 = ((float[])((Object[])((BrewAimNetwork.Adam)obj).secondMoments)[i])[obj2];
                    float f14 = 0.999F * f13;
                    float f15 = 0.001F * f8 * f8;
                    float f16 = f14 + f15;
                    ((float[])obj5)[obj2] = f16;
                    Object obj6 = ((Object[])networkArraysResult)[i];
                    float f17 = ((float[])obj6)[obj2];
                    float f18 = ((float[])((Object[])((BrewAimNetwork.Adam)obj).firstMoments)[i])[obj2] / f4;
                    float f19 = f2 * f18;
                    float f20 = (float)Math.sqrt(((float[])((Object[])((BrewAimNetwork.Adam)obj).secondMoments)[i])[obj2] / f6) + 1.0E-8F;
                    float f21 = f19 / f20;
                    float f22 = f17 - f21;
                    ((float[])obj6)[obj2] = f22;
                    obj2++;
                }
            }

        }
    }

    public static final class Grad {
        public final float[] inputWeights = new float[192];
        public final float[] inputBias = new float[32];
        public final float[] hiddenWeights = new float[1024];
        public final float[] hiddenBias = new float[32];
        public final float[] outputWeights = new float[128];
        public final float[] outputBias = new float[4];

        public void clear() {
            clearImpl(this);
        }

        public static void clearImpl(Object instance) {
            Arrays.fill(((BrewAimNetwork.Grad)instance).inputWeights, 0.0F);
            Arrays.fill(((BrewAimNetwork.Grad)instance).inputBias, 0.0F);
            Arrays.fill(((BrewAimNetwork.Grad)instance).hiddenWeights, 0.0F);
            Arrays.fill(((BrewAimNetwork.Grad)instance).hiddenBias, 0.0F);
            Arrays.fill(((BrewAimNetwork.Grad)instance).outputWeights, 0.0F);
            Arrays.fill(((BrewAimNetwork.Grad)instance).outputBias, 0.0F);
        }
    }

    public static final class Pass {
        public final float[] input = new float[6];
        public final float[] hidden = new float[32];
        public final float[] hiddenScratch = new float[32];
        public final float[] output = new float[4];

        public static float validationLossImpl(Object network, Object features, Object target, Object pass) {
            Object obj = target;
            Object obj2 = pass;
            BrewAimNetwork.forwardImpl(network, features, pass);
            float f = 0.0F;

            for (int i = 0; i < 2; i++) {
                float obj3 = ((float[])obj)[i] / 10.0F;
                float f2 = ((BrewAimNetwork.Pass)obj2).output[i];
                float[] output = ((BrewAimNetwork.Pass)obj2).output;
                int i2 = 2 + i;
                float f3 = output[i2];
                float f4 = obj3 - f2;
                float f5 = (float)Math.exp(f3);
                float f6 = f4 / f5;
                float f7 = 0.5F * f6 * f6 + f3;
                f += f7;
            }

            return f;
        }

        public static void accumulateGradientImpl(Object network, Object features, Object target, Object pass, Object gradient) {
            Object obj = network;
            Object obj2 = target;
            Object obj3 = pass;
            Object obj4 = gradient;
            BrewAimNetwork.forwardImpl(network, features, pass);
            float[] floats = new float[4];

            for (int i = 0; i < 2; i++) {
                float obj5 = ((float[])obj2)[i] / 10.0F;
                float f = ((BrewAimNetwork.Pass)obj3).output[i];
                float[] output = ((BrewAimNetwork.Pass)obj3).output;
                int i2 = 2 + i;
                float f2 = output[i2];
                float f3 = (float)Math.exp(-2.0F * f2);
                float f4 = obj5 - f;
                float f5 = -f4 * f3;
                floats[i] = f5;
                int i3 = 2 + i;
                float f6 = f4 * f4 * f3;
                float f7 = 1.0F - f6;
                floats[i3] = f7;
            }

            float[] obj6 = new float[32];

            for (int i4 = 0; i4 < 4; i4++) {
                float[] outputBias = ((BrewAimNetwork.Grad)obj4).outputBias;
                float f8 = outputBias[i4];
                float f9 = floats[i4];
                float f10 = f8 + f9;
                outputBias[i4] = f10;

                for (int i5 = 0; i5 < 32; i5++) {
                    float[] outputWeights = ((BrewAimNetwork.Grad)obj4).outputWeights;
                    int i6 = i4 * 32 + i5;
                    float f11 = outputWeights[i6];
                    float f12 = floats[i4];
                    float f13 = ((BrewAimNetwork.Pass)obj3).hiddenScratch[i5];
                    float f14 = f12 * f13;
                    float f15 = f11 + f14;
                    outputWeights[i6] = f15;
                    float f16 = obj6[i5];
                    float f17 = floats[i4];
                    float[] outputWeights2 = ((BrewAimNetwork)obj).outputWeights;
                    int i7 = i4 * 32 + i5;
                    float f18 = outputWeights2[i7];
                    float f19 = f17 * f18;
                    float f20 = f16 + f19;
                    obj6[i5] = f20;
                }
            }

            float[] obj7 = new float[32];

            for (int i8 = 0; i8 < 32; i8++) {
                float obj8 = obj6[i8];
                float f21 = ((BrewAimNetwork.Pass)obj3).hiddenScratch[i8];
                float f22 = ((BrewAimNetwork.Pass)obj3).hiddenScratch[i8];
                float f23 = f21 * f22;
                float f24 = 1.0F - f23;
                float f25 = obj8 * f24;
                float[] hiddenBias = ((BrewAimNetwork.Grad)obj4).hiddenBias;
                float f26 = hiddenBias[i8] + f25;
                hiddenBias[i8] = f26;

                for (int i9 = 0; i9 < 32; i9++) {
                    float[] hiddenWeights = ((BrewAimNetwork.Grad)obj4).hiddenWeights;
                    int i10 = i8 * 32 + i9;
                    float f27 = hiddenWeights[i10];
                    float f28 = ((BrewAimNetwork.Pass)obj3).hidden[i9];
                    float f29 = f25 * f28;
                    float f30 = f27 + f29;
                    hiddenWeights[i10] = f30;
                    float f31 = obj7[i9];
                    float[] hiddenWeights2 = ((BrewAimNetwork)obj).hiddenWeights;
                    int i11 = i8 * 32 + i9;
                    float f32 = hiddenWeights2[i11];
                    float f33 = f25 * f32;
                    float f34 = f31 + f33;
                    obj7[i9] = f34;
                }
            }

            for (int i12 = 0; i12 < 32; i12++) {
                float obj9 = obj7[i12];
                float f35 = ((BrewAimNetwork.Pass)obj3).hidden[i12];
                float f36 = ((BrewAimNetwork.Pass)obj3).hidden[i12];
                float f37 = f35 * f36;
                float f38 = 1.0F - f37;
                float f39 = obj9 * f38;
                float[] inputBias = ((BrewAimNetwork.Grad)obj4).inputBias;
                float f40 = inputBias[i12] + f39;
                inputBias[i12] = f40;

                for (int i13 = 0; i13 < 6; i13++) {
                    float[] inputWeights = ((BrewAimNetwork.Grad)obj4).inputWeights;
                    int i14 = i12 * 6 + i13;
                    float f41 = inputWeights[i14];
                    float f42 = ((BrewAimNetwork.Pass)obj3).input[i13];
                    float f43 = f39 * f42;
                    float f44 = f41 + f43;
                    inputWeights[i14] = f44;
                }
            }
        }
    }

    public interface Progress {
        public void onProgress(float f);
    }
}
