package ru.veylance.client.neuro;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.module.combat.killaura.MouseRotationQuantizer;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Base64.Encoder;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import ru.veylance.client.util.Exceptions;

public final class NeuralRotationModel {
    public static final int FEATURE_COUNT = 17;
    public static final String DEFAULT_NAME = "default";
    public static final Path MODEL_DIRECTORY;
    public static final Path DATA_DIRECTORY;
    private static final String DEFAULT_RESOURCE = "assets/veylance/neuro/default.json";
    public final String name;
    public final boolean bundled;
    private final float[][] inputWeights;
    private final float[][] recurrentWeights;
    private final float[] inputBias;
    private final float[] recurrentBias;
    private final float[][] outputWeights;
    private final float[] outputBias;
    private final float[] errorCurve;
    private final int hiddenUnits;
    private final int mixtureComponents;
    private final int freezeCut;
    private final float yawLimit;
    private final float pitchLimit;

    private NeuralRotationModel(String name, boolean bundled, JsonObject json) {
        this.name = name;
        this.bundled = bundled;
        this.hiddenUnits = json.get("hidden").getAsInt();
        this.mixtureComponents = json.get("mix").getAsInt();
        boolean flag = json.has("freezeCut");
        int freezeCut;
        if (flag) {
            freezeCut = json.get("freezeCut").getAsInt();
        } else {
            freezeCut = 12;
        }

        this.freezeCut = freezeCut;
        JsonArray asJsonArray = json.getAsJsonArray("limits");
        this.yawLimit = asJsonArray.get(0).getAsFloat();
        this.pitchLimit = asJsonArray.get(1).getAsFloat();
        boolean flag2 = json.has("error");
        Object errorCurve;
        if (flag2) {
            errorCurve = vectorImpl(json.getAsJsonArray("error"));
        } else {
            errorCurve = new float[0];
        }

        this.errorCurve = (float[])errorCurve;
        JsonObject asJsonObject = json.getAsJsonObject("gru");
        this.inputWeights = (float[][])matrixImpl(asJsonObject.getAsJsonArray("wi"));
        this.recurrentWeights = (float[][])matrixImpl(asJsonObject.getAsJsonArray("wh"));
        this.inputBias = (float[])vectorImpl(asJsonObject.getAsJsonArray("bi"));
        this.recurrentBias = (float[])vectorImpl(asJsonObject.getAsJsonArray("bh"));
        JsonObject asJsonObject2 = json.getAsJsonObject("out");
        this.outputWeights = (float[][])matrixImpl(asJsonObject2.getAsJsonArray("w"));
        this.outputBias = (float[])vectorImpl(asJsonObject2.getAsJsonArray("b"));
        validateShapesImpl(this);
    }

    public static NeuralRotationModel load(String name) {
        return (NeuralRotationModel)loadImpl(name);
    }

    public float[] newHiddenState() {
        return (float[])newHiddenStateImpl(this);
    }

    public float[] forward(float[] features, float[] hiddenState) {
        return (float[])forwardImpl(this, features, hiddenState);
    }

    public int selectMixture(float[] output, float uniformSample) {
        return selectMixtureImpl(this, output, uniformSample);
    }

    public float errorAt(float fraction) {
        return errorAtImpl(this, fraction);
    }

    public float sampleDelta(float mean, float logStandardDeviation, boolean yawAxis, float gaussian, float scale) {
        return sampleDeltaImpl(this, mean, logStandardDeviation, yawAxis, gaussian, scale);
    }

    public static float gcd() {
        return MouseRotationQuantizer.gcd();
        }

    public int freezeCut() {
        return freezeCutImpl(this);
    }

    public static float sigmoid(float value) {
        return sigmoidImpl(value);
    }

    public static float boundedCorrelation(float value) {
        return (float)Math.tanh(value) * 0.95F;
        }

    public static float gaussian() {
        return (float)ThreadLocalRandom.current().nextGaussian();
        }

    public static Path file(String name) {
        return (Path)fileImpl(name);
    }

    public static boolean isValidName(String name) {
        return isValidNameImpl(name);
    }

    private void validateShapes() {
        validateShapesImpl(this);
    }

    private static float[][] matrix(JsonArray json) {
        return (float[][])matrixImpl(json);
    }

    private static float[] vector(JsonArray json) {
        return (float[])vectorImpl(json);
    }

    public static Object fileImpl(Object obj) {
        Path modelDirectory = MODEL_DIRECTORY;
        String str = (obj + ".json");
        return modelDirectory.resolve(str);
    }

    public static int freezeCutImpl(Object instance) {
        return ((NeuralRotationModel)instance).freezeCut;
    }

    public static Object loadImpl(Object obj) {
        Object obj2 = obj;
        if (!isValidNameImpl(obj)) {
            return null;
        }

        try {
            Object obj3;
            boolean flag2;
            boolean flag;
            label88: {
                obj3 = fileImpl(obj2);
                if ("default".equals(obj2)) {
                    LinkOption[] obj4 = new LinkOption[0];
                    if (!Files.isRegularFile((Path)obj3, obj4)) {
                        flag = true;
                        flag2 = true;
                        break label88;
                    }
                }

                flag = false;
                flag2 = false;
            }

            JsonObject obj6;
            if (!flag2) {
                LinkOption[] obj5 = new LinkOption[0];
                if (!Files.isRegularFile((Path)obj3, obj5)) {
                    return null;
                }

                Charset utf8 = StandardCharsets.UTF_8;
                obj6 = JsonParser.parseString(Files.readString((Path)obj3, utf8)).getAsJsonObject();
            } else {
                try (InputStream inputStream = NeuralRotationModel.class.getClassLoader().getResourceAsStream("assets/veylance/neuro/default.json")) {
                    if (inputStream == null) {
                        return null;
                    }

                    Charset utf82 = StandardCharsets.UTF_8;
                    obj6 = JsonParser.parseReader(new InputStreamReader(inputStream, utf82)).getAsJsonObject();
                }
            }

            if (obj6.has("features") && obj6.get("features").getAsInt() == 17 && obj6.has("mix")) {
                if (obj6.has("units")) {
                    String asString = obj6.get("units").getAsString();
                    if ("deg".equals(asString)) {
                        return new NeuralRotationModel((String)obj2, flag, obj6);
                    }
                }

                return null;
            } else {
                return null;
            }
        } catch (Throwable failure3) {
            if (failure3 instanceof Exception ex) {
                return null;
            } else {
                throw Exceptions.rethrow(failure3);
            }
        }

    }

    public static Object vectorImpl(Object json) {
        Object obj = json;
        int i = ((JsonArray)json).size();
        float[] floats = new float[i];
        int i2 = 0;

        while (true) {
            int obj2 = ((JsonArray)obj).size();
            if (i2 >= obj2) {
                return floats;
            }

            float asFloat = ((JsonArray)obj).get(i2).getAsFloat();
            floats[i2] = asFloat;
            i2++;
        }
    }

    public static int selectMixtureImpl(Object instance, Object output, float uniformSample) {
        Object obj = instance;
        Object obj2 = output;
        float f = ((float[])output)[1];
        int i = 1;

        while (true) {
            int mixtureComponents = ((NeuralRotationModel)obj).mixtureComponents;
            if (i >= mixtureComponents) {
                float obj4 = 0.0F;
                int i3 = 0;

                while (true) {
                    int mixtureComponents2 = ((NeuralRotationModel)obj).mixtureComponents;
                    if (i3 >= mixtureComponents2) {
                        float obj6 = uniformSample * obj4;
                        int i5 = 0;

                        while (true) {
                            int mixtureComponents3 = ((NeuralRotationModel)obj).mixtureComponents;
                            if (i5 >= mixtureComponents3) {
                                return ((NeuralRotationModel)obj).mixtureComponents - 1;
                            }

                            int obj7 = 6 * i5;
                            int i6 = 1 + obj7;
                            float f4 = (float)Math.exp(((float[])obj2)[i6] - f);
                            obj6 -= f4;
                            int i7 = obj6 != 0.0F ? (!Float.isNaN(obj6) && !Float.isNaN(0.0F) ? Float.compare(obj6, 0.0F) : 1) : 0;
                            if (i7 <= 0) {
                                return i5;
                            }

                            i5++;
                        }
                    }

                    int obj5 = 6 * i3;
                    int i4 = 1 + obj5;
                    float f3 = (float)Math.exp(((float[])obj2)[i4] - f);
                    obj4 += f3;
                    i3++;
                }
            }

            int obj3 = 6 * i;
            int i2 = 1 + obj3;
            float f2 = ((float[])obj2)[i2];
            f = Math.max(f, f2);
            i++;
        }
    }

    public static float errorAtImpl(Object instance, float fraction) {
        if (Array.getLength(((NeuralRotationModel)instance).errorCurve) == 0) {
            return 0.0F;
        } else {
            float obj = Math.min(1.0F, fraction);
            float f = Math.max(0.0F, obj);
            float f2 = Array.getLength(((NeuralRotationModel)instance).errorCurve) - 1;
            float f3 = f * f2;
            int i = (int)f3;
            int i2 = Array.getLength(((NeuralRotationModel)instance).errorCurve) - 1;
            if (i >= i2) {
                float[] errorCurve = ((NeuralRotationModel)instance).errorCurve;
                int i3 = Array.getLength(((NeuralRotationModel)instance).errorCurve) - 1;
                return errorCurve[i3];
            } else {
                float obj2 = ((NeuralRotationModel)instance).errorCurve[i];
                float[] errorCurve2 = ((NeuralRotationModel)instance).errorCurve;
                int i4 = i + 1;
                float f4 = errorCurve2[i4];
                float f5 = ((NeuralRotationModel)instance).errorCurve[i];
                float f6 = f4 - f5;
                float f7 = i;
                float f8 = f3 - f7;
                float f9 = f6 * f8;
                return obj2 + f9;
            }
        }

    }

    public static Object forwardImpl(Object instance, Object features, Object hiddenState) {
        Object obj = instance;
        Object obj2 = hiddenState;
        if (Array.getLength(features) == 17) {
            int length = Array.getLength(hiddenState);
            int hiddenUnits = ((NeuralRotationModel)instance).hiddenUnits;
            if (length == hiddenUnits) {
                float[][] inputWeights = ((NeuralRotationModel)instance).inputWeights;
                float[] inputBias = ((NeuralRotationModel)instance).inputBias;
                Object affineResult = affineImpl(inputWeights, inputBias, features);
                float[][] recurrentWeights = ((NeuralRotationModel)instance).recurrentWeights;
                float[] recurrentBias = ((NeuralRotationModel)instance).recurrentBias;
                Object affineResult2 = affineImpl(recurrentWeights, recurrentBias, hiddenState);
                int i = 0;

                while (true) {
                    int hiddenUnits2 = ((NeuralRotationModel)obj).hiddenUnits;
                    if (i >= hiddenUnits2) {
                        float[][] outputWeights = ((NeuralRotationModel)obj).outputWeights;
                        float[] outputBias = ((NeuralRotationModel)obj).outputBias;
                        return affineImpl(outputWeights, outputBias, obj2);
                    }

                    float obj3 = ((float[])affineResult)[i];
                    float f = ((float[])affineResult2)[i];
                    float sigmoidResult = sigmoidImpl(obj3 + f);
                    int i2 = ((NeuralRotationModel)obj).hiddenUnits + i;
                    float f2 = ((float[])affineResult)[i2];
                    int i3 = ((NeuralRotationModel)obj).hiddenUnits + i;
                    float f3 = ((float[])affineResult2)[i3];
                    float sigmoidResult2 = sigmoidImpl(f2 + f3);
                    int hiddenUnits3 = ((NeuralRotationModel)obj).hiddenUnits;
                    int i4 = 2 * hiddenUnits3 + i;
                    float f4 = ((float[])affineResult)[i4];
                    int hiddenUnits4 = ((NeuralRotationModel)obj).hiddenUnits;
                    int i5 = 2 * hiddenUnits4 + i;
                    float f5 = ((float[])affineResult2)[i5];
                    float f6 = sigmoidResult * f5;
                    float f7 = (float)Math.tanh(f4 + f6);
                    float f8 = (1.0F - sigmoidResult2) * f7;
                    float f9 = ((float[])obj2)[i];
                    float f10 = sigmoidResult2 * f9;
                    float f11 = f8 + f10;
                    ((float[])obj2)[i] = f11;
                    i++;
                }
            }
        }

        throw Exceptions.rethrow(new IllegalArgumentException("Invalid Neuro state or feature count"));


    }

    public static boolean isValidNameImpl(Object obj) {
        return obj != null && ((String)obj).matches("[\\p{L}\\p{N}_.-]{1,32}") && !((String)obj).equals(".") && !((String)obj).equals("..");
    }

    public static Object matrixImpl(Object json) {
        Object obj = json;
        int i = ((JsonArray)json).size();
        float[][] floats = new float[i][];
        int i2 = 0;

        while (true) {
            int obj2 = ((JsonArray)obj).size();
            if (i2 >= obj2) {
                return floats;
            }

            Object vectorResult = vectorImpl(((JsonArray)obj).get(i2).getAsJsonArray());
            ((Object[])floats)[i2] = vectorResult;
            i2++;
        }
    }

    public static Object newHiddenStateImpl(Object instance) {
        int hiddenUnits = ((NeuralRotationModel)instance).hiddenUnits;
        return new float[hiddenUnits];
    }

    public static float sampleDeltaImpl(Object instance, float mean, float logStandardDeviation, boolean yawAxis, float f, float scale) {
        boolean obj = yawAxis;
        float f2 = -4.0F;
        float f3 = Math.min(1.5F, logStandardDeviation);
        float f4 = (float)Math.exp(Math.max(f2, f3));
        float f5 = -8.0F;
        float f6 = f * f4 * scale;
        float f7 = mean + f6;
        float f8 = Math.min(8.0F, f7);
        float f9 = Math.max(f5, f8);
        float f10;
        if (obj) {
            f10 = ((NeuralRotationModel)instance).yawLimit;
        } else {
            f10 = ((NeuralRotationModel)instance).pitchLimit;
        }

        float obj2 = -f10;
        float f11 = (float)Math.sinh(f9);
        float f12 = Math.min(f10, f11);
        return Math.max(obj2, f12);
    }

    public static float sigmoidImpl(float value) {
        float obj = (float)Math.exp(-value);
        float f = 1.0F + obj;
        return 1.0F / f;
    }

    public static void validateShapesImpl(Object instance) {
        int hiddenUnits = ((NeuralRotationModel)instance).hiddenUnits;
        int i = 3 * hiddenUnits;
        if (((NeuralRotationModel)instance).hiddenUnits > 0
            && ((NeuralRotationModel)instance).mixtureComponents > 0
            && ((NeuralRotationModel)instance).freezeCut > 0) {
            requireMatrixShapeImpl(((NeuralRotationModel)instance).inputWeights, i, 17);
            float[][] recurrentWeights = ((NeuralRotationModel)instance).recurrentWeights;
            int hiddenUnits2 = ((NeuralRotationModel)instance).hiddenUnits;
            requireMatrixShapeImpl(recurrentWeights, i, hiddenUnits2);
            requireVectorLengthImpl(((NeuralRotationModel)instance).inputBias, i);
            requireVectorLengthImpl(((NeuralRotationModel)instance).recurrentBias, i);
            float[][] outputWeights = ((NeuralRotationModel)instance).outputWeights;
            int mixtureComponents = ((NeuralRotationModel)instance).mixtureComponents;
            int i2 = 6 * mixtureComponents;
            int i3 = 1 + i2;
            int hiddenUnits3 = ((NeuralRotationModel)instance).hiddenUnits;
            requireMatrixShapeImpl(outputWeights, i3, hiddenUnits3);
            float[] outputBias = ((NeuralRotationModel)instance).outputBias;
            int mixtureComponents2 = ((NeuralRotationModel)instance).mixtureComponents;
            int i4 = 6 * mixtureComponents2;
            int i5 = 1 + i4;
            requireVectorLengthImpl(outputBias, i5);
        } else {
            throw Exceptions.rethrow(new IllegalArgumentException("Invalid Neuro dimensions"));
        }


    }

    public static Object readActiveNameImpl() {
        try {
            Path obj = MODEL_DIRECTORY.resolve("active.txt");
            LinkOption[] linkOptionArr = new LinkOption[0];
            boolean regularFile = Files.isRegularFile(obj, linkOptionArr);
            String str;
            if (regularFile) {
                Charset utf8 = StandardCharsets.UTF_8;
                str = Files.readString(obj, utf8).trim();
            } else {
                str = "";
            }

            if (str.isEmpty()) {
                str = "default";
            }

            return str;
        } catch (Throwable failure) {
            if (failure instanceof Exception ex) {
                return "default";
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static void runTrainerProcessImpl(Object name, int epochs, Object progress, Object completion) {
        Object obj = name;
        int i = epochs;
        Object obj2 = progress;
        Object obj3 = completion;

        try {
            Path modelDirectory = MODEL_DIRECTORY;
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(modelDirectory, fileAttributeArr);
            ArrayList list = new ArrayList();
            Object pythonExecutableResult = pythonExecutableImpl();
            list.add(pythonExecutableResult);
            list.add("-u");
            list.add("-");
            list.add("--data");
            String str = DATA_DIRECTORY.toString();
            list.add(str);
            list.add("--out");
            String str2 = file((String)obj).toString();
            list.add(str2);
            list.add("--epochs");
            String str3 = Integer.toString(i);
            list.add(str3);
            ProcessBuilder processBuilder = new ProcessBuilder(list).redirectErrorStream(true);
            processBuilder.environment().put("PYTHONIOENCODING", "utf-8");
            processBuilder.environment().put("PYTHONDONTWRITEBYTECODE", "1");
            Process process = processBuilder.start();

            try (OutputStream outputStream = process.getOutputStream()) {
                Object trainerBootstrapResult = trainerBootstrapImpl();
                Charset utf8 = StandardCharsets.UTF_8;
                byte[] bytes = ((String)trainerBootstrapResult).getBytes(utf8);
                outputStream.write(bytes);
            }

            InputStream inputStream = process.getInputStream();
            Charset utf82 = StandardCharsets.UTF_8;
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream, utf82);
            BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

            try {
                while (true) {
                    String obj4 = bufferedReader.readLine();
                    if (obj4 == null) {
                        break;
                    }

                    String obj5 = obj4.strip();
                    if (!obj5.isEmpty()) {
                        if (obj5.startsWith("!! ")) {
                            obj5 = obj5.substring(3);
                        } else if (obj5.startsWith("! ")) {
                            obj5 = obj5.substring(2);
                        }

                        ((Consumer)obj2).accept(obj5);
                    }
                }
            } catch (Throwable failure3) {
                try {
                    bufferedReader.close();
                } catch (Throwable failure4) {
                    failure3.addSuppressed(failure4);
                }

                throw Exceptions.rethrow(failure3);
            }

            bufferedReader.close();
            int i2 = process.waitFor();
            boolean flag = i2 == 0;
            Boolean flag2 = flag;
            String str4;
            if (i2 == 0) {
                str4 = null;
            } else {
                str4 = ("Python завершился с кодом " + i2);
            }

            ((BiConsumer)obj3).accept(flag2, str4);
        } catch (Throwable failure5) {
            if (!(failure5 instanceof Exception ex)) {
                throw Exceptions.rethrow(failure5);
            }

            Boolean obj6 = false;
            String str5 = (ex.getMessage() + ". Нужен Python с numpy и torch; путь можно задать через VEYLANCE_NEURO_PYTHON.");
            ((BiConsumer)completion).accept(obj6, str5);
        }


    }

    public static Object affineImpl(Object weights, Object bias, Object input) {
        Object obj = weights;
        Object obj2 = bias;
        Object obj3 = input;
        int length = Array.getLength(weights);
        float[] floats = new float[length];
        int i = 0;

        while (true) {
            int length2 = Array.getLength(obj);
            if (i >= length2) {
                return floats;
            }

            float obj4 = ((float[])obj2)[i];
            int i2 = 0;

            while (true) {
                int length3 = Array.getLength(((Object[])obj)[i]);
                if (i2 >= length3) {
                    floats[i] = obj4;
                    i++;
                    break;
                }

                float obj5 = ((float[])((Object[])obj)[i])[i2];
                float f = ((float[])obj3)[i2];
                float f2 = obj5 * f;
                obj4 += f2;
                i2++;
            }
        }

    }

    public static void requireVectorLengthImpl(Object vector, int length) {
        if (Array.getLength(vector) != length) {
            throw Exceptions.rethrow(new IllegalArgumentException("Invalid Neuro vector length"));
        }


    }

    public static void writeActiveNameImpl(Object name) {
        Object obj = name;

        try {
            Path modelDirectory = MODEL_DIRECTORY;
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(modelDirectory, fileAttributeArr);
            Path path = MODEL_DIRECTORY.resolve("active.txt");
            Charset utf8 = StandardCharsets.UTF_8;
            OpenOption[] openOptionArr = new OpenOption[0];
            Files.writeString(path, (CharSequence)obj, utf8, openOptionArr);
        } catch (Throwable failure) {
            if (!(failure instanceof Exception fileAttributeArr)) {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static void requireMatrixShapeImpl(Object matrix, int rows, int columns) {
        Object obj = matrix;
        int i = columns;
        if (Array.getLength(matrix) != rows) {
            throw Exceptions.rethrow(new IllegalArgumentException("Invalid Neuro matrix row count"));
        }

        int length = Array.getLength(matrix);

        for (int i2 = 0; i2 < length; i2++) {
            if (Array.getLength(((Object[])obj)[i2]) != i) {
                throw Exceptions.rethrow(new IllegalArgumentException("Invalid Neuro matrix column count"));
            }
        }


    }

    public static Object trainerBootstrapImpl() {
        Encoder encoder = Base64.getEncoder();
        Object readTrainerResourceResult = NeuralTrainerWorker.readTrainerResourceImpl("common.py");
        Charset utf8 = StandardCharsets.UTF_8;
        byte[] bytes = ((String)readTrainerResourceResult).getBytes(utf8);
        String str = encoder.encodeToString(bytes);
        Encoder encoder2 = Base64.getEncoder();
        Object readTrainerResourceResult2 = NeuralTrainerWorker.readTrainerResourceImpl("train_aura.py");
        Charset utf82 = StandardCharsets.UTF_8;
        byte[] bytes2 = ((String)readTrainerResourceResult2).getBytes(utf82);
        String str2 = encoder2.encodeToString(bytes2);
        return ("import base64, sys, types\n__nx_common = types.ModuleType('common')\n__nx_common.__file__ = 'common.py'\nexec(compile(base64.b64decode('" + str + "').decode('utf-8'), 'common.py', 'exec'), __nx_common.__dict__)\nsys.modules['common'] = __nx_common\n__nx_globals = {'__name__': '__main__', '__file__': 'train_aura.py'}\nexec(compile(base64.b64decode('" + str2 + "').decode('utf-8'), 'train_aura.py', 'exec'), __nx_globals)\n");
    }

    public static Object pythonExecutableImpl() {
        String obj = System.getenv("VEYLANCE_NEURO_PYTHON");
        if (obj == null || obj.isBlank()) {
            obj = System.getProperty("veylance.neuro.python");
        }

        return obj != null && !obj.isBlank() ? obj : "python";
    }

    static {
        String[] obj = new String[0];
        Path modelDirectory = ClientPaths.resolvePath("veylance", obj).resolve("neuro");
        MODEL_DIRECTORY = modelDirectory;
        Path dataDirectory = MODEL_DIRECTORY.resolve("data");
        DATA_DIRECTORY = dataDirectory;
    }
}
