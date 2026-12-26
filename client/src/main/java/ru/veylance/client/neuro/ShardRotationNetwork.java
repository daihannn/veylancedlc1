package ru.veylance.client.neuro;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.util.Random;
import org.slf4j.LoggerFactory;
import ru.veylance.client.util.Exceptions;
import java.util.Arrays;
import java.util.Objects;

public final class ShardRotationNetwork {
    public static final String RESOURCE_PATH = "/assets/veylance/shard/brain.bin";
    public static final int FEATURE_COUNT = 15;
    public static final float YAW_SCALE = 10.0F;
    public static final float PITCH_SCALE = 5.0F;
    private static final int FILE_MAGIC = 1314411330;
    private static final int FILE_VERSION = 1;
    private static final float MIN_LOG_SIGMA = -6.0F;
    private static final float MAX_LOG_SIGMA = 3.0F;
    public final int projectionSize;
    public final int hiddenSize;
    public final int mixtureCount;
    private final float[] projectionWeights;
    private final float[] projectionBias;
    private final float[] recurrentInputWeights;
    private final float[] recurrentHiddenWeights;
    private final float[] recurrentInputBias;
    private final float[] recurrentHiddenBias;
    private final float[] outputWeights;
    private final float[] outputBias;
    private static Object bundledNetwork;
    private static boolean bundledLoadAttempted;

    private ShardRotationNetwork(int i, int i2, int i3) {
        this.projectionSize = i;
        this.hiddenSize = i2;
        this.mixtureCount = i3;
        int i4 = i * 15;
        this.projectionWeights = new float[i4];
        this.projectionBias = new float[i];
        int i5 = 3 * i2 * i;
        this.recurrentInputWeights = new float[i5];
        int i6 = 3 * i2 * i2;
        this.recurrentHiddenWeights = new float[i6];
        int i7 = 3 * i2;
        this.recurrentInputBias = new float[i7];
        int i8 = 3 * i2;
        this.recurrentHiddenBias = new float[i8];
        int i9 = outputsImpl(this) * i2;
        this.outputWeights = new float[i9];
        int outputsResult = outputsImpl(this);
        this.outputBias = new float[outputsResult];
    }

    public int outputs() {
        return outputsImpl(this);
    }

    public static synchronized ShardRotationNetwork bundled() {
        if (!bundledLoadAttempted) {
            bundledLoadAttempted = true;

            try (InputStream resourceAsStream = ShardRotationNetwork.class.getResourceAsStream("/assets/veylance/shard/brain.bin")) {
                if (resourceAsStream == null) {
                    throw Exceptions.rethrow(new IOException("нет ресурса /assets/veylance/shard/brain.bin"));
                }

                Object bundledNetwork2 = resolveObject88(resourceAsStream);
                bundledNetwork = bundledNetwork2;
            } catch (Throwable failure3) {
                if (!(failure3 instanceof RuntimeException) && !(failure3 instanceof IOException)) {
                    throw Exceptions.rethrow(failure3);
                }

                Exception obj = (Exception)failure3;
                LoggerFactory.getLogger("veylance/shard").error("Shard: веса сети не загрузились", obj);
            }
        }

        return (ShardRotationNetwork)(bundledNetwork);

        }

    public static ShardRotationNetwork read(InputStream input) throws IOException {
        return (ShardRotationNetwork)resolveObject88(input);

    }

    public ShardRotationNetwork$State newState() {
        return (ShardRotationNetwork$State)newStateImpl(this);
    }

    public void step(ShardRotationNetwork$State state, float[] features) {
        stepImpl(this, state, features);
    }

    public void sample(ShardRotationNetwork$State state, Random random, float temperature, float[] output) {
        sampleImpl(this, state, random, temperature, output);
    }

    public static Object newStateImpl(Object instance) {
        return new ShardRotationNetwork$State((ShardRotationNetwork)instance);
    }

    public static int outputsImpl(Object instance) {
        int mixtureCount = ((ShardRotationNetwork)instance).mixtureCount;
        int i = 5 * mixtureCount;
        return 1 + i;
    }

    public static Object resolveObject88(Object obj) throws IOException {
        BufferedInputStream bufferedInputStream = new BufferedInputStream((InputStream)obj);
        DataInputStream dataInputStream = new DataInputStream(bufferedInputStream);
        if (dataInputStream.readInt() != 1314411330) {
            throw Exceptions.rethrow(new IOException("не файл весов Shard"));
        }

        if (dataInputStream.readInt() != 1) {
            throw Exceptions.rethrow(new IOException("неизвестная версия весов Shard"));
        }

        int obj2 = dataInputStream.readInt();
        int i = dataInputStream.readInt();
        int i2 = dataInputStream.readInt();
        int i3 = dataInputStream.readInt();
        if (obj2 == 15 && i >= 1 && i <= 1024 && i2 >= 1 && i2 <= 1024 && i3 >= 1 && i3 <= 32) {
            ShardRotationNetwork shardRotationNetwork = new ShardRotationNetwork(i, i2, i3);
            float[][] floats = new float[8][];
            float[] projectionWeights = shardRotationNetwork.projectionWeights;
            ((Object[])floats)[0] = projectionWeights;
            float[] projectionBias = shardRotationNetwork.projectionBias;
            ((Object[])floats)[1] = projectionBias;
            float[] recurrentInputWeights = shardRotationNetwork.recurrentInputWeights;
            ((Object[])floats)[2] = recurrentInputWeights;
            float[] recurrentHiddenWeights = shardRotationNetwork.recurrentHiddenWeights;
            ((Object[])floats)[3] = recurrentHiddenWeights;
            float[] recurrentInputBias = shardRotationNetwork.recurrentInputBias;
            ((Object[])floats)[4] = recurrentInputBias;
            float[] recurrentHiddenBias = shardRotationNetwork.recurrentHiddenBias;
            ((Object[])floats)[5] = recurrentHiddenBias;
            float[] outputWeights = shardRotationNetwork.outputWeights;
            ((Object[])floats)[6] = outputWeights;
            float[] outputBias = shardRotationNetwork.outputBias;
            ((Object[])floats)[7] = outputBias;
            int length = Array.getLength(floats);

            for (int i4 = 0; i4 < length; i4++) {
                Object obj4 = ((Object[])floats)[i4];
                int i5 = 0;

                while (true) {
                    int length2 = Array.getLength(obj4);
                    if (i5 >= length2) {
                        break;
                    }

                    float obj5 = dataInputStream.readFloat();
                    if (!Float.isFinite(obj5)) {
                        throw Exceptions.rethrow(new IOException("нечисловой вес"));
                    }

                    ((float[])obj4)[i5] = obj5;
                    i5++;
                }
            }

            if (dataInputStream.read() != -1) {
                throw Exceptions.rethrow(new IOException("лишние байты в весах Shard"));
            } else {
                return shardRotationNetwork;
            }
        } else {
            String obj3 = ("размеры сети не те: " + obj2 + "/" + i + "/" + i2 + "/" + i3);
            throw Exceptions.rethrow(new IOException(obj3));
        }


    }

    public static void sampleImpl(Object instance, Object state, Object random, float temperature, Object output) {
        Object obj = instance;
        float f = temperature;
        float[] output2 = ((ShardRotationNetwork$State)state).output;
        float f2 = ((Random)random).nextFloat();
        float f3 = calcScalar50(output2[0]);
        int i = f2 != f3 ? (!Float.isNaN(f2) && !Float.isNaN(f3) ? Float.compare(f2, f3) : 1) : 0;
        if (i < 0) {
            ((float[])output)[1] = 0.0F;
            ((float[])output)[0] = 0.0F;
        } else {
            float negativeInfinity = Float.NEGATIVE_INFINITY;
            int i2 = 0;

            while (true) {
                int mixtureCount = ((ShardRotationNetwork)obj).mixtureCount;
                if (i2 >= mixtureCount) {
                    float obj3 = 0.0F;
                    int i4 = 0;

                    while (true) {
                        int mixtureCount2 = ((ShardRotationNetwork)obj).mixtureCount;
                        if (i4 >= mixtureCount2) {
                            float obj5 = ((Random)random).nextFloat() * obj3;
                            int i6 = ((ShardRotationNetwork)obj).mixtureCount - 1;
                            int i7 = 0;

                            while (true) {
                                int mixtureCount3 = ((ShardRotationNetwork)obj).mixtureCount;
                                if (i7 >= mixtureCount3) {
                                    break;
                                }

                                int obj6 = 5 * i7;
                                int i8 = 1 + obj6;
                                float f6 = (float)Math.exp(output2[i8] / f - negativeInfinity);
                                obj5 -= f6;
                                int i9 = obj5 != 0.0F ? (!Float.isNaN(obj5) && !Float.isNaN(0.0F) ? Float.compare(obj5, 0.0F) : 1) : 0;
                                if (i9 <= 0) {
                                    i6 = i7;
                                    break;
                                }

                                i7++;
                            }

                            int obj7 = 5 * i6;
                            int i10 = 1 + obj7;
                            int i11 = i10 + 3;
                            float f7 = output2[i11];
                            float f8 = -6.0F;
                            float f9 = (float)Math.exp(calcScalar35(f7, f8, 3.0F)) * f;
                            int i12 = i10 + 4;
                            float f10 = output2[i12];
                            float f11 = -6.0F;
                            float f12 = (float)Math.exp(calcScalar35(f10, f11, 3.0F)) * f;
                            int i13 = i10 + 1;
                            float f13 = output2[i13];
                            float f14 = (float)((Random)random).nextGaussian();
                            float f15 = f9 * f14;
                            float f16 = (f13 + f15) * 10.0F;
                            ((float[])output)[0] = f16;
                            int i14 = i10 + 2;
                            float f17 = output2[i14];
                            float f18 = (float)((Random)random).nextGaussian();
                            float f19 = f12 * f18;
                            float f20 = (f17 + f19) * 5.0F;
                            ((float[])output)[1] = f20;
                            return;
                        }

                        int obj4 = 5 * i4;
                        int i5 = 1 + obj4;
                        float f5 = (float)Math.exp(output2[i5] / f - negativeInfinity);
                        obj3 += f5;
                        i4++;
                    }
                }

                int obj2 = 5 * i2;
                int i3 = 1 + obj2;
                float f4 = output2[i3] / f;
                negativeInfinity = Math.max(negativeInfinity, f4);
                i2++;
            }
        }
    }

    public static void stepImpl(Object instance, Object state, Object features) {
        Object obj = instance;
        Object obj2 = state;
        Object obj3 = features;
        int i = 0;

        while (true) {
            int projectionSize = ((ShardRotationNetwork)obj).projectionSize;
            if (i >= projectionSize) {
                int obj6 = 0;

                label60:
                while (true) {
                    int hiddenSize = ((ShardRotationNetwork)obj).hiddenSize;
                    int i4 = 3 * hiddenSize;
                    if (obj6 >= i4) {
                        int obj10 = 0;

                        while (true) {
                            int hiddenSize2 = ((ShardRotationNetwork)obj).hiddenSize;
                            if (obj10 >= hiddenSize2) {
                                float[] obj12 = ShardRotationNetwork$State.readNextHidden((ShardRotationNetwork$State)obj2);
                                float[] hidden = ((ShardRotationNetwork$State)obj2).hidden;
                                int hiddenSize3 = ((ShardRotationNetwork)obj).hiddenSize;
                                System.arraycopy(obj12, 0, hidden, 0, hiddenSize3);
                                int i12 = 0;

                                while (true) {
                                    int outputsResult = outputsImpl(obj);
                                    if (i12 >= outputsResult) {
                                        return;
                                    }

                                    float obj13 = ((ShardRotationNetwork)obj).outputBias[i12];
                                    int i13 = 0;

                                    while (true) {
                                        int hiddenSize4 = ((ShardRotationNetwork)obj).hiddenSize;
                                        if (i13 >= hiddenSize4) {
                                            float[] output = ((ShardRotationNetwork$State)obj2).output;
                                            output[i12] = obj13;
                                            i12++;
                                            break;
                                        }

                                        float[] outputWeights = ((ShardRotationNetwork)obj).outputWeights;
                                        int hiddenSize5 = ((ShardRotationNetwork)obj).hiddenSize;
                                        int i14 = i12 * hiddenSize5 + i13;
                                        float f25 = outputWeights[i14];
                                        float f26 = ((ShardRotationNetwork$State)obj2).hidden[i13];
                                        float f27 = f25 * f26;
                                        obj13 += f27;
                                        i13++;
                                    }
                                }
                            }

                            float obj11 = ShardRotationNetwork$State.readInputGates((ShardRotationNetwork$State)obj2)[obj10];
                            float f12 = ShardRotationNetwork$State.readHiddenGates((ShardRotationNetwork$State)obj2)[obj10];
                            float f13 = calcScalar50(obj11 + f12);
                            float[] floats2 = ShardRotationNetwork$State.readInputGates((ShardRotationNetwork$State)obj2);
                            int i8 = ((ShardRotationNetwork)obj).hiddenSize + obj10;
                            float f14 = floats2[i8];
                            float[] floats3 = ShardRotationNetwork$State.readHiddenGates((ShardRotationNetwork$State)obj2);
                            int i9 = ((ShardRotationNetwork)obj).hiddenSize + obj10;
                            float f15 = floats3[i9];
                            float f16 = calcScalar50(f14 + f15);
                            float[] floats4 = ShardRotationNetwork$State.readInputGates((ShardRotationNetwork$State)obj2);
                            int hiddenSize6 = ((ShardRotationNetwork)obj).hiddenSize;
                            int i10 = 2 * hiddenSize6 + obj10;
                            float f17 = floats4[i10];
                            float[] floats5 = ShardRotationNetwork$State.readHiddenGates((ShardRotationNetwork$State)obj2);
                            int hiddenSize7 = ((ShardRotationNetwork)obj).hiddenSize;
                            int i11 = 2 * hiddenSize7 + obj10;
                            float f18 = floats5[i11];
                            float f19 = f13 * f18;
                            float f20 = (float)Math.tanh(f17 + f19);
                            float[] floats6 = ShardRotationNetwork$State.readNextHidden((ShardRotationNetwork$State)obj2);
                            float f21 = (1.0F - f16) * f20;
                            float f22 = ((ShardRotationNetwork$State)obj2).hidden[obj10];
                            float f23 = f16 * f22;
                            float f24 = f21 + f23;
                            floats6[obj10] = f24;
                            obj10++;
                        }
                    }

                    float obj7 = ((ShardRotationNetwork)obj).recurrentInputBias[obj6];
                    float f5 = ((ShardRotationNetwork)obj).recurrentHiddenBias[obj6];
                    int i5 = 0;

                    while (true) {
                        int projectionSize2 = ((ShardRotationNetwork)obj).projectionSize;
                        if (i5 >= projectionSize2) {
                            int obj8 = 0;

                            while (true) {
                                int hiddenSize8 = ((ShardRotationNetwork)obj).hiddenSize;
                                if (obj8 >= hiddenSize8) {
                                    float[] obj9 = ShardRotationNetwork$State.readInputGates((ShardRotationNetwork$State)obj2);
                                    obj9[obj6] = obj7;
                                    float[] floats = ShardRotationNetwork$State.readHiddenGates((ShardRotationNetwork$State)obj2);
                                    floats[obj6] = f5;
                                    obj6++;
                                    continue label60;
                                }

                                float[] recurrentHiddenWeights = ((ShardRotationNetwork)obj).recurrentHiddenWeights;
                                int hiddenSize9 = ((ShardRotationNetwork)obj).hiddenSize;
                                int i7 = obj6 * hiddenSize9 + obj8;
                                float f9 = recurrentHiddenWeights[i7];
                                float f10 = ((ShardRotationNetwork$State)obj2).hidden[obj8];
                                float f11 = f9 * f10;
                                f5 += f11;
                                obj8++;
                            }
                        }

                        float[] recurrentInputWeights = ((ShardRotationNetwork)obj).recurrentInputWeights;
                        int projectionSize3 = ((ShardRotationNetwork)obj).projectionSize;
                        int i6 = obj6 * projectionSize3 + i5;
                        float f6 = recurrentInputWeights[i6];
                        float f7 = ShardRotationNetwork$State.readProjection((ShardRotationNetwork$State)obj2)[i5];
                        float f8 = f6 * f7;
                        obj7 += f8;
                        i5++;
                    }
                }
            }

            float obj4 = ((ShardRotationNetwork)obj).projectionBias[i];

            for (int i2 = 0; i2 < 15; i2++) {
                float[] projectionWeights = ((ShardRotationNetwork)obj).projectionWeights;
                int i3 = i * 15 + i2;
                float f = projectionWeights[i3];
                float f2 = ((float[])obj3)[i2];
                float f3 = f * f2;
                obj4 += f3;
            }

            float[] obj5 = ShardRotationNetwork$State.readProjection((ShardRotationNetwork$State)obj2);
            float f4 = (float)Math.tanh(obj4);
            obj5[i] = f4;
            i++;
        }
    }

    public static float calcScalar35(float f, float f2, float f3) {
        float obj = f2;
        int i = f != f2 ? (!Float.isNaN(f) && !Float.isNaN(f2) ? Float.compare(f, f2) : 1) : 0;
        if (i >= 0) {
            obj = Math.min(f, f3);
        }

        return obj;
    }

    public static float calcScalar50(float f) {
        float obj = (float)Math.exp(-f);
        float f2 = 1.0F + obj;
        return 1.0F / f2;
    }
}

final class ShardRotationNetwork$State {
    public final ShardRotationNetwork this$0;
    public final float[] hidden;
    private final float[] projection;
    private final float[] inputGates;
    private final float[] hiddenGates;
    private final float[] nextHidden;
    public final float[] output;

    public ShardRotationNetwork$State(ShardRotationNetwork shardRotationNetwork) {
        Objects.requireNonNull(shardRotationNetwork);
        this.this$0 = shardRotationNetwork;
        super();
        int i = this.this$0.hiddenSize;
        this.hidden = new float[i];
        int i2 = this.this$0.projectionSize;
        this.projection = new float[i2];
        int i3 = this.this$0.hiddenSize;
        int i4 = 3 * i3;
        this.inputGates = new float[i4];
        int i5 = this.this$0.hiddenSize;
        int i6 = 3 * i5;
        this.hiddenGates = new float[i6];
        int i7 = this.this$0.hiddenSize;
        this.nextHidden = new float[i7];
        int outputsResult = ShardRotationNetwork.outputsImpl(this.this$0);
        this.output = new float[outputsResult];
    }

    public void clear() {
        clearImpl(this);
    }

    public static void clearImpl(Object instance) {
        Arrays.fill(((ShardRotationNetwork$State)instance).hidden, 0.0F);
    }

    public static float[] readProjection(ShardRotationNetwork$State state) {
        return state.projection;
    }

    public static float[] readInputGates(ShardRotationNetwork$State state) {
        return state.inputGates;
    }

    public static float[] readHiddenGates(ShardRotationNetwork$State state) {
        return state.hiddenGates;
    }

    public static float[] readNextHidden(ShardRotationNetwork$State state) {
        return state.nextHidden;
    }
}
