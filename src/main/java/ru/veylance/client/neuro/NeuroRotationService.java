package ru.veylance.client.neuro;
import ru.veylance.client.util.ClientCommandManager;
import ru.veylance.client.config.ClientPaths;

import com.mojang.blaze3d.Blaze3D;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import ru.veylance.client.util.Exceptions;

public final class NeuroRotationService {
    public static final Path ROOT_DIRECTORY;
    public static final Path DATA_DIRECTORY;
    public static final Path MODELS_DIRECTORY;
    private static final Object ACTIVE_MODEL_FILE;
    private static final Object PENDING_MODEL_FILE;
    private static final String MODEL_EXTENSION = ".nrm";
    private static final String DATA_EXTENSION = ".csv";
    private static Object instance;
    private final NeuroRotationRecorder recorder;
    private volatile Object currentModel;
    private volatile Object currentModelName;
    private volatile Object trainingModelName;
    private volatile boolean training;
    private boolean initialized;
    private Object pendingRecordingName;

    public static synchronized NeuroRotationService get() {
        return (NeuroRotationService)getImpl();
    }

    private NeuroRotationService() {
        this.recorder = new NeuroRotationRecorder();
    }

    public static void say(String message, boolean error) {
        sayImpl(message, error);
    }

    public static boolean isValidName(String name) {
        return isValidNameImpl(name);
    }

    public boolean isRecording() {
        return isRecordingImpl(this);
    }

    public NeuroRotationModel current() {
        return (NeuroRotationModel)currentImpl(this);
    }

    public void onAttack(Entity target) {
        onAttackImpl(this, target);
    }

    public void tick(Minecraft minecraft) {
        tickImpl(this, minecraft);
    }

    public synchronized void record(String name) {
        recordImpl(this, name);
    }

    public synchronized void stop(String name) {
        stopImpl(this, name);
    }

    public synchronized void save() {
        saveImpl(this);
    }

    public synchronized void load(String name) {
        loadImpl(this, name);
    }

    public List modelNames() {
        return (List)modelNamesImpl(this);
    }

    public synchronized void delete(String name) {
        deleteImpl(this, name);
    }

    public void openDirectory() {
        openDirectoryImpl(this);
    }

    public void list() {
        listImpl(this);
    }

    public void info() {
        infoImpl(this);
    }

    private static String lmb_modelNames_2(String var0_arg) {
        Object obj = var0_arg;
        int i = ((String)obj).length();
        int i2 = ".nrm".length();
        int i3 = i - i2;
        return (String)(((String)obj).substring(0, i3));
        }

    private static boolean lmb_modelNames_1(String var0_arg) {
        Object obj = var0_arg;
        return ((String)obj).endsWith(".nrm");
        }

    private static String lmb_modelNames_0(Path var0_arg) {
        Object obj = var0_arg;
        return (String)(((Path)obj).getFileName().toString());
        }

    private void lmb_runTraining_4(String var1_arg, NeuroRotationModel var2_arg, String var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        execStep422(obj, obj2, obj3, obj4);
        }

    private static void lmb_runTraining_2(Minecraft var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Runnable task = chatMessageTask((String)obj2);
        ((Minecraft)obj).execute(task);
        }

    private static void lmb_runTraining_3(String var0_arg) {
        Object obj = var0_arg;
        sayImpl(("Neuro: " + obj), false);
        }

    private static boolean lmb_runTraining_1() {
        return false;
        }

    private static void lmb_runTraining_0(List var0_arg, int i) {
        Object obj = var0_arg;
        int i2 = ((List)obj).size();
        String str = NeuroRotationDataset.formatDuration(i);
        sayImpl(("Neuro: боёв " + i2 + ", боевых тиков " + i + " (" + str + ")"), false);
        }

    private void lmb_save_0(Minecraft var1_arg, String var2_arg, int i) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        execStep819(obj, obj2, obj3, i);
        }

    private static Runnable trainingTask(NeuroRotationService service, Minecraft minecraft, String name, int workers) {
        return makeReturn361(service, minecraft, name, workers);
    }

    private static Runnable datasetSummaryTask(List sequences, int rowCount) {
        return makeReturn362(sequences, rowCount);
    }

    private static BooleanSupplier cancellationSupplier() {
        return ((BooleanSupplier)(() -> NeuroRotationService.readValue694()));
    }

    private static Consumer<String> trainingProgressConsumer(Minecraft minecraft) {
        return makeReturn363(minecraft);
    }

    private static Runnable trainingResultTask(NeuroRotationService service, String name, NeuroRotationModel model, String message) {
        return makeReturn364(service, name, model, message);
    }

    private static Function<Path, String> filenameFunction() {
        return ((Function)((_p0) -> NeuroRotationService.readValue696((Path)_p0)));
    }

    private static Predicate<String> modelExtensionPredicate() {
        return ((Predicate)((_p0) -> NeuroRotationService.readValue697((String)_p0)));
    }

    private static Function<String, String> stripModelExtensionFunction() {
        return ((Function)((_p0) -> NeuroRotationService.readValue698((String)_p0)));
    }

    private static Predicate<String> validNamePredicate() {
        return ((Predicate)((_p0) -> NeuroRotationService.isValidName((String)_p0)));
    }

    private static Consumer<String> modelNameConsumer(List names) {
        return makeReturn365(names);
    }

    private static Runnable chatMessageTask(String message) {
        return makeReturn366(message);
    }

    public static Object currentImpl(Object instance) {
        if (!((NeuroRotationService)instance).initialized) {
            execStep203(instance);
        }

        return ((NeuroRotationService)instance).currentModel;
    }

    public static void deleteImpl(Object instance, Object name) {
        execStep203(instance);
        if (!isValidNameImpl(name)) {
            sayImpl("Neuro: плохое имя", true);
        } else if (NeuroRotationRecorder.activeImpl(((NeuroRotationService)instance).recorder)
            && ((String)NeuroRotationRecorder.nameImpl(((NeuroRotationService)instance).recorder)).equalsIgnoreCase((String)name)) {
            sayImpl(("Neuro: «" + name + "» сейчас пишется. Сначала .neuro stop " + name), true);
        } else {
            if (((NeuroRotationService)instance).training) {
                Object trainingModelName = ((NeuroRotationService)instance).trainingModelName;
                if (((String)name).equalsIgnoreCase((String)trainingModelName)) {
                    sayImpl(("Neuro: «" + name + "» сейчас обучается, подожди"), true);
                    return;
                }
            }

            ArrayList obj = new ArrayList();
            Object obj2 = resolveObject554(name);
            Object obj3 = resolveObject320(name);
            Path dataDirectory = DATA_DIRECTORY;
            String str = (name + ".prev.csv");
            Path path = dataDirectory.resolve(str);

            for (Object obj4 : List.of(obj2, obj3, path)) {
                Path obj5 = (Path)obj4;

                try {
                    if (Files.deleteIfExists(obj5)) {
                        String obj6 = ROOT_DIRECTORY.relativize(obj5).toString();
                        obj.add(obj6);
                    }
                } catch (Throwable failure3) {
                    if (!(failure3 instanceof IOException ioEx3)) {
                        throw Exceptions.rethrow(failure3);
                    }

                    String obj7 = String.valueOf(obj5.getFileName());
                    String message = ioEx3.getMessage();
                    sayImpl(("Neuro: не удалось удалить " + obj7 + ": " + message), true);
                }
            }

            if (obj.isEmpty()) {
                sayImpl(("Neuro: ни модели, ни записи «" + name + "» нет. Список: .neuro list"), true);
            } else {
                Object currentModelName = ((NeuroRotationService)instance).currentModelName;
                if (((String)name).equals(currentModelName)) {
                    ((NeuroRotationService)instance).currentModel = null;
                    ((NeuroRotationService)instance).currentModelName = null;

                    try {
                        Files.deleteIfExists((Path)ACTIVE_MODEL_FILE);
                    } catch (Throwable failure) {
                        if (!(failure instanceof IOException ioEx)) {
                            throw Exceptions.rethrow(failure);
                        }
                    }
                }

                Object pendingRecordingName = ((NeuroRotationService)instance).pendingRecordingName;
                if (((String)name).equals(pendingRecordingName)) {
                    ((NeuroRotationService)instance).pendingRecordingName = null;

                    try {
                        Files.deleteIfExists((Path)PENDING_MODEL_FILE);
                    } catch (Throwable failure2) {
                        if (!(failure2 instanceof IOException ioEx2)) {
                            throw Exceptions.rethrow(failure2);
                        }
                    }
                }

                String obj8 = String.join(", ", obj);
                sayImpl(("Neuro: «" + name + "» удалено: " + obj8), false);
            }
        }

    }

    public static Object getImpl() {
        if (instance == null) {
            NeuroRotationService instance2 = new NeuroRotationService();
            instance = instance2;
        }

        return instance;
    }

    public static void infoImpl(Object instance) {
        execStep203(instance);
        if (((NeuroRotationService)instance).currentModel == null) {
            sayImpl("Neuro: модель не загружена — Aura в режиме Neuro просто плавно доводит до цели", false);
        } else {
            Object currentModelName = ((NeuroRotationService)instance).currentModelName;
            sayImpl(("Neuro: включена модель «" + currentModelName + "»"), false);
            execStep744(((NeuroRotationService)instance).currentModel);
        }

        if (NeuroRotationRecorder.activeImpl(((NeuroRotationService)instance).recorder)) {
            Object nameResult = NeuroRotationRecorder.nameImpl(((NeuroRotationService)instance).recorder);
            String str = NeuroRotationDataset.formatDuration(NeuroRotationRecorder.sessionRowsImpl(((NeuroRotationService)instance).recorder));
            int sessionAttacksResult = NeuroRotationRecorder.sessionAttacksImpl(((NeuroRotationService)instance).recorder);
            Object nameResult2 = NeuroRotationRecorder.nameImpl(((NeuroRotationService)instance).recorder);
            sayImpl(
                ("Neuro: идёт запись «" + nameResult + "» — " + str + ", ударов " + sessionAttacksResult + ". Стоп: .neuro stop " + nameResult2),
                false
            );
        } else if (((NeuroRotationService)instance).pendingRecordingName != null) {
            Object obj = resolveObject320(((NeuroRotationService)instance).pendingRecordingName);
            LinkOption[] linkOptionArr = new LinkOption[0];
            if (Files.isRegularFile((Path)obj, linkOptionArr)) {
                Object pendingRecordingName = ((NeuroRotationService)instance).pendingRecordingName;
                String str2 = NeuroRotationDataset.formatDuration(
                    NeuroRotationDataset.countRows((Path)resolveObject320(((NeuroRotationService)instance).pendingRecordingName))
                );
                sayImpl(("Neuro: запись «" + pendingRecordingName + "» (" + str2 + ") ждёт обучения: .neuro save"), false);
            }
        }

        if (((NeuroRotationService)instance).training) {
            Object trainingModelName = ((NeuroRotationService)instance).trainingModelName;
            sayImpl(("Neuro: обучается «" + trainingModelName + "»"), false);
        }
    }

    public static void listImpl(Object instance) {
        Object obj = instance;
        execStep203(instance);
        Object modelNamesResult = modelNamesImpl(instance);
        if (((List)modelNamesResult).isEmpty()) {
            sayImpl("Neuro: обученных моделей нет. .neuro record <имя> → .neuro stop <имя> → .neuro save", false);
        } else {
            sayImpl("Neuro: обученные модели (> — включена)", false);

            for (Object obj2 : (List)modelNamesResult) {
                String obj3 = (String)obj2;

                String str;
                try {
                    Object currentModelName = ((NeuroRotationService)obj).currentModelName;
                    Object obj4;
                    if (obj3.equals(currentModelName) && ((NeuroRotationService)obj).currentModel != null) {
                        obj4 = ((NeuroRotationService)obj).currentModel;
                    } else {
                        obj4 = NeuroRotationModel.load((Path)resolveObject554(obj3));
                    }

                    currentModelName = NeuroRotationDataset.formatDuration(NeuroRotationModel.sampleCountImpl(obj4));
                    float modelHitboxRateResult = NeuroRotationModel.modelHitboxRateImpl(obj4);
                    int i = Math.round(100.0F * modelHitboxRateResult);
                    float humanHitboxRateResult = NeuroRotationModel.humanHitboxRateImpl(obj4);
                    int i2 = Math.round(100.0F * humanHitboxRateResult);
                    str = (currentModelName + " записи, на цели " + i + "% (рука " + i2 + "%)");
                } catch (Throwable failure) {
                    if (!(failure instanceof IOException)) {
                        throw Exceptions.rethrow(failure);
                    }

                    String message = ((IOException)failure).getMessage();
                    str = ("не читается: " + message);
                }

                Object currentModelName2 = ((NeuroRotationService)obj).currentModelName;
                boolean flag = obj3.equals(currentModelName2);
                String str2;
                if (flag) {
                    str2 = " > ";
                } else {
                    str2 = " · ";
                }

                sayImpl(("" + str2 + obj3 + " — " + str), false);
            }
        }

    }

    public static void loadImpl(Object instance, Object name) {
        Object obj = instance;
        Object obj2 = name;
        execStep203(instance);
        if (isValidNameImpl(name)) {
            Object obj3 = resolveObject554(name);
            LinkOption[] linkOptionArr = new LinkOption[0];
            if (Files.isRegularFile((Path)obj3, linkOptionArr)) {
                try {
                    NeuroRotationModel obj4 = NeuroRotationModel.load((Path)resolveObject554(obj2));
                    execStep26(obj, obj2, obj4);
                    sayImpl(("Neuro: загружена модель «" + obj2 + "»"), false);
                    execStep744(((NeuroRotationService)obj).currentModel);
                } catch (Throwable failure) {
                    if (!(failure instanceof IOException)) {
                        throw Exceptions.rethrow(failure);
                    }

                    String message = ((IOException)failure).getMessage();
                    sayImpl(("Neuro: модель «" + name + "» не читается: " + message), true);
                }

                return;
            }
        }

        sayImpl(("Neuro: обученной модели «" + name + "» нет. Список: .neuro list"), true);

    }

    public static void recordImpl(Object instance, Object name) {
        Object obj = instance;
        Object obj2 = name;
        execStep203(instance);
        if (!isValidNameImpl(name)) {
            sayImpl("Neuro: имя — 1–32 буквы, цифры, «_», «.» или «-»", true);
        } else if (NeuroRotationRecorder.activeImpl(((NeuroRotationService)instance).recorder)) {
            Object nameResult = NeuroRotationRecorder.nameImpl(((NeuroRotationService)instance).recorder);
            Object nameResult2 = NeuroRotationRecorder.nameImpl(((NeuroRotationService)instance).recorder);
            sayImpl(("Neuro: уже пишется «" + nameResult + "». Стоп: .neuro stop " + nameResult2), false);
        } else {
            if (((NeuroRotationService)instance).training) {
                Object trainingModelName = ((NeuroRotationService)instance).trainingModelName;
                if (((String)name).equalsIgnoreCase((String)trainingModelName)) {
                    sayImpl(("Neuro: на «" + name + "» сейчас идёт обучение"), true);
                    return;
                }
            }

            Object obj3 = resolveObject320(name);

            try {
                LinkOption[] obj4 = new LinkOption[0];
                if (Files.isRegularFile((Path)obj3, obj4)) {
                    Path dataDirectory = DATA_DIRECTORY;
                    String str = (obj2 + ".prev.csv");
                    Path path = dataDirectory.resolve(str);
                    CopyOption[] copyOptionArr = new CopyOption[1];
                    StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
                    copyOptionArr[0] = replaceExisting;
                    Files.move((Path)obj3, path, copyOptionArr);
                }

                NeuroRotationRecorder.execStep736(((NeuroRotationService)obj).recorder, obj3, obj2);
            } catch (Throwable failure) {
                if (failure instanceof IOException ioEx) {
                    String obj5 = String.valueOf(((Path)obj3).getFileName());
                    String message = ioEx.getMessage();
                    sayImpl(("Neuro: не удалось открыть " + obj5 + ": " + message), true);
                    return;
                }

                throw Exceptions.rethrow(failure);
            }

            sayImpl(
                ("Neuro: пишу «" + name + "» с нуля. Дерись руками как обычно: пишутся камера, цель и удары, только когда рядом есть цель."),
                false
            );
            sayImpl(("Нужно от 5 минут боя, для копии 1 в 1 — 15–25. Потом: .neuro stop " + name + " и .neuro save"), false);
        }

    }

    public static void saveImpl(Object instance) {
        execStep203(instance);
        if (NeuroRotationRecorder.activeImpl(((NeuroRotationService)instance).recorder)) {
            Object nameResult = NeuroRotationRecorder.nameImpl(((NeuroRotationService)instance).recorder);
            sayImpl(("Neuro: сначала останови запись: .neuro stop " + nameResult), true);
        } else if (((NeuroRotationService)instance).training) {
            Object trainingModelName = ((NeuroRotationService)instance).trainingModelName;
            sayImpl(("Neuro: уже обучается «" + trainingModelName + "», подожди"), false);
        } else {
            if (((NeuroRotationService)instance).pendingRecordingName != null) {
                Object obj = resolveObject320(((NeuroRotationService)instance).pendingRecordingName);
                LinkOption[] linkOptionArr = new LinkOption[0];
                if (Files.isRegularFile((Path)obj, linkOptionArr)) {
                    Object trainingModelName2 = ((NeuroRotationService)instance).pendingRecordingName;
                    ((NeuroRotationService)instance).training = true;
                    ((NeuroRotationService)instance).trainingModelName = trainingModelName2;
                    int i = Runtime.getRuntime().availableProcessors() / 2;
                    int i2 = Math.min(6, i);
                    int i3 = Math.max(1, i2);
                    Minecraft minecraft = Minecraft.getInstance();
                    sayImpl(("Neuro: обучаю «" + trainingModelName2 + "» только на этой записи. Играть можно, это займёт до минуты."), false);
                    Runnable task = trainingTask((NeuroRotationService)instance, minecraft, (String)trainingModelName2, i3);
                    Thread thread = new Thread(task, "Veylance-Neuro-Train");
                    thread.setDaemon(true);
                    thread.setPriority(1);
                    thread.start();
                    return;
                }
            }

            sayImpl("Neuro: нет остановленной записи. Сначала .neuro record <имя>, потом .neuro stop <имя>", true);
        }
    }

    public static void sayImpl(Object message, boolean error) {
        ClientCommandManager.reply((String)message, error);
    }

    public static void stopImpl(Object instance, Object name) {
        Object obj = instance;
        execStep203(instance);
        if (!NeuroRotationRecorder.activeImpl(((NeuroRotationService)instance).recorder)) {
            sayImpl("Neuro: запись не идёт", false);
        } else if (!((String)NeuroRotationRecorder.nameImpl(((NeuroRotationService)instance).recorder)).equalsIgnoreCase((String)name)) {
            Object nameResult = NeuroRotationRecorder.nameImpl(((NeuroRotationService)instance).recorder);
            sayImpl(("Neuro: сейчас пишется «" + nameResult + "», а не «" + name + "»"), true);
        } else {
            Object nameResult2 = NeuroRotationRecorder.nameImpl(((NeuroRotationService)instance).recorder);
            int sessionRowsResult = NeuroRotationRecorder.sessionRowsImpl(((NeuroRotationService)instance).recorder);
            int sessionAttacksResult = NeuroRotationRecorder.sessionAttacksImpl(((NeuroRotationService)instance).recorder);

            try {
                NeuroRotationRecorder.execStep598(((NeuroRotationService)obj).recorder);
            } catch (Throwable failure) {
                if (!(failure instanceof IOException)) {
                    throw Exceptions.rethrow(failure);
                }

                String message = ((IOException)failure).getMessage();
                sayImpl(("Neuro: при закрытии файла: " + message), true);
            }

            ((NeuroRotationService)instance).pendingRecordingName = nameResult2;
            execStep142(PENDING_MODEL_FILE, nameResult2);
            String str = NeuroRotationDataset.formatDuration(sessionRowsResult);
            sayImpl(("Neuro: «" + nameResult2 + "» записано: " + str + " боя, ударов " + sessionAttacksResult), false);
            if (sessionRowsResult < 6000) {
                String obj2 = NeuroRotationDataset.formatDuration(6000);
                sayImpl(("Этого мало для обучения (нужно от " + obj2 + "). Запиши заново подольше."), true);
            } else {
                sayImpl("Обучить на этой записи: .neuro save", false);
            }
        }

    }

    public static boolean isRecordingImpl(Object obj) {
        return NeuroRotationRecorder.activeImpl(((NeuroRotationService)obj).recorder);
    }

    public static boolean isValidNameImpl(Object name) {
        return name != null && ((String)name).matches("[\\p{L}\\p{N}_.-]{1,32}") && !((String)name).equals(".") && !((String)name).equals("..");
    }

    public static Object modelNamesImpl(Object instance) {
        ArrayList obj = new ArrayList();
        Path modelsDirectory = MODELS_DIRECTORY;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (!Files.isDirectory(modelsDirectory, linkOptionArr)) {
            return obj;
        }

        try (Stream stream = Files.list(MODELS_DIRECTORY)) {
            Function obj2 = filenameFunction();
            Stream stream2 = stream.map(obj2);
            Predicate pred = modelExtensionPredicate();
            Stream stream3 = stream2.filter(pred);
            Function func = stripModelExtensionFunction();
            Stream stream4 = stream3.map(func);
            Predicate pred2 = validNamePredicate();
            Stream stream5 = stream4.filter(pred2);
            Comparator caseInsensitiveOrder = String.CASE_INSENSITIVE_ORDER;
            Stream stream6 = stream5.sorted(caseInsensitiveOrder);
            Objects.requireNonNull(obj);
            Consumer consumer = modelNameConsumer(obj);
            stream6.forEach(consumer);
        } catch (Throwable failure3) {
            if (!(failure3 instanceof IOException failure)) {
                throw Exceptions.rethrow(failure3);
            }
        }

        return obj;

    }

    public static void onAttackImpl(Object obj, Object target) {
        NeuroRotationRecorder.onAttackImpl(((NeuroRotationService)obj).recorder, target);
    }

    public static void openDirectoryImpl(Object obj) {
        try {
            Path dataDirectory = DATA_DIRECTORY;
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(dataDirectory, fileAttributeArr);
            Path modelsDirectory = MODELS_DIRECTORY;
            FileAttribute[] fileAttributeArr2 = new FileAttribute[0];
            Files.createDirectories(modelsDirectory, fileAttributeArr2);
        } catch (Throwable failure) {
            if (failure instanceof IOException) {
                String message = ((IOException)failure).getMessage();
                sayImpl(("Neuro: папка не создаётся: " + message), true);
                return;
            }

            throw Exceptions.rethrow(failure);
        }

        Blaze3D.openPath(ROOT_DIRECTORY);
        String str = String.valueOf(ROOT_DIRECTORY);
        sayImpl(("Neuro: " + str + " (data — записи, models — модели)"), false);

    }

    public static void tickImpl(Object obj, Object minecraft) {
        Object tickResult = NeuroRotationRecorder.tickImpl(((NeuroRotationService)obj).recorder, minecraft);
        if (tickResult != null) {
            sayImpl(("Neuro: запись остановлена, файл не пишется: " + tickResult), true);
        }
    }

    public static void execStep26(Object obj, Object obj2, Object obj3) {
        ((NeuroRotationService)obj).currentModel = obj3;
        ((NeuroRotationService)obj).currentModelName = obj2;
        ((NeuroRotationService)obj).initialized = true;
        execStep142(ACTIVE_MODEL_FILE, obj2);
    }

    public static void execStep142(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;

        try {
            Path rootDirectory = ROOT_DIRECTORY;
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(rootDirectory, fileAttributeArr);
            Charset utf8 = StandardCharsets.UTF_8;
            OpenOption[] openOptionArr = new OpenOption[0];
            Files.writeString((Path)obj3, (CharSequence)obj4, utf8, openOptionArr);
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }

            String obj5 = String.valueOf(((Path)obj).getFileName());
            String message = ioEx.getMessage();
            sayImpl(("Neuro: не удалось записать " + obj5 + ": " + message), true);
        }

    }

    public static void execStep203(Object obj) {
        Object obj2 = obj;
        if (!((NeuroRotationService)obj).initialized) {
            ((NeuroRotationService)obj).initialized = true;
            Object pendingRecordingName = resolveObject425(PENDING_MODEL_FILE);
            ((NeuroRotationService)obj).pendingRecordingName = pendingRecordingName;
            Object currentModelName = resolveObject425(ACTIVE_MODEL_FILE);
            if (currentModelName != null) {
                Object obj3 = resolveObject554(currentModelName);
                LinkOption[] linkOptionArr = new LinkOption[0];
                if (Files.isRegularFile((Path)obj3, linkOptionArr)) {
                    try {
                        NeuroRotationModel currentModel = NeuroRotationModel.load((Path)resolveObject554(currentModelName));
                        ((NeuroRotationService)obj2).currentModel = currentModel;
                        ((NeuroRotationService)obj2).currentModelName = currentModelName;
                    } catch (Throwable failure) {
                        if (!(failure instanceof IOException)) {
                            throw Exceptions.rethrow(failure);
                        }

                        String message = ((IOException)failure).getMessage();
                        sayImpl(
                            ("Neuro: модель «" + currentModelName + "» не читается: " + message + ". Обучи заново: .neuro record / stop / save"),
                            true
                        );
                    }

                    return;
                }
            }
        }

    }

    public static Object resolveObject320(Object obj) {
        Path dataDirectory = DATA_DIRECTORY;
        String str = (obj + ".csv");
        return dataDirectory.resolve(str);
    }

    public static void execStep422(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj4;
        ((NeuroRotationService)obj).training = false;
        ((NeuroRotationService)obj).trainingModelName = null;
        if (obj4 == null && obj3 != null) {
            execStep26(obj, obj2, obj3);
            sayImpl(("Neuro: модель «" + obj2 + "» обучена, сохранена и включена."), false);
            execStep744(obj3);
        } else {
            if (obj4 == null) {
                obj5 = "обучение не дало модели";
            }

            sayImpl(("Neuro: " + obj5), true);
        }
    }

    public static Object resolveObject554(Object obj) {
        Path modelsDirectory = MODELS_DIRECTORY;
        String str = (obj + ".nrm");
        return modelsDirectory.resolve(str);
    }

    public static void execStep744(Object obj) {
        Locale root = Locale.ROOT;
        Object[] args = new Object[3];
        String str = NeuroRotationDataset.formatDuration(NeuroRotationModel.sampleCountImpl(obj));
        args[0] = str;
        float replayFractionResult = NeuroRotationModel.replayFractionImpl(obj);
        Float f = 100.0F * replayFractionResult;
        args[1] = f;
        Float meanReplayRunResult = NeuroRotationModel.meanReplayRunImpl(obj);
        args[2] = meanReplayRunResult;
        sayImpl(String.format(root, "  обучена на %s боя · копий твоих движений %.0f%%, отрезками по %.1f тика", args), false);
        Locale root2 = Locale.ROOT;
        Object[] args2 = new Object[2];
        float humanHitboxRateResult = NeuroRotationModel.humanHitboxRateImpl(obj);
        Float f2 = 100.0F * humanHitboxRateResult;
        args2[0] = f2;
        float modelHitboxRateResult = NeuroRotationModel.modelHitboxRateImpl(obj);
        Float f3 = 100.0F * modelHitboxRateResult;
        args2[1] = f3;
        sayImpl(String.format(root2, "  прицел на хитбоксе: рука %.0f%% · модель %.0f%%", args2), false);
        Locale root3 = Locale.ROOT;
        Object[] args3 = new Object[2];
        Float humanMeanStepResult = NeuroRotationModel.humanMeanStepImpl(obj);
        args3[0] = humanMeanStepResult;
        Float modelMeanStepResult = NeuroRotationModel.modelMeanStepImpl(obj);
        args3[1] = modelMeanStepResult;
        sayImpl(String.format(root3, "  средний шаг за тик: рука %.2f° · модель %.2f°", args3), false);
        Locale root4 = Locale.ROOT;
        Object[] args4 = new Object[2];
        float humanStationaryFractionResult = NeuroRotationModel.humanStationaryFractionImpl(obj);
        Float f4 = 100.0F * humanStationaryFractionResult;
        args4[0] = f4;
        float modelStationaryFractionResult = NeuroRotationModel.modelStationaryFractionImpl(obj);
        Float f5 = 100.0F * modelStationaryFractionResult;
        args4[1] = f5;
        sayImpl(String.format(root4, "  тиков без движения: рука %.0f%% · модель %.0f%%", args4), false);
    }

    public static void execStep819(Object obj, Object obj2, Object obj3, int i) {
        Object obj4 = obj2;
        Object obj5 = obj3;
        int i2 = i;
        String str = null;
        NeuroRotationModel neuroRotationModel = null;

        try {
            List obj6 = NeuroRotationDataset.splitSequences(NeuroRotationDataset.readRows((Path)resolveObject320(obj5)), 20);
            int i3 = NeuroRotationTrainer.countTransitions(obj6);
            if (i3 < 6000) {
                String obj7 = NeuroRotationDataset.formatDuration(i3);
                String str2 = NeuroRotationDataset.formatDuration(6000);
                str = ("мало боя: " + obj7 + " годных тиков в записи, нужно от " + str2 + " (лучше 15–25 мин). Запиши заново: .neuro record " + obj5);
            } else {
                Runnable obj8 = datasetSummaryTask(obj6, i3);
                ((Minecraft)obj4).execute(obj8);
                long l = System.nanoTime();
                BooleanSupplier booleanSupplier = cancellationSupplier();
                Consumer consumer = trainingProgressConsumer((Minecraft)obj4);
                NeuroRotationModel neuroRotationModel2 = NeuroRotationTrainer.train(obj6, 60, i2, l, booleanSupplier, consumer);
                neuroRotationModel = neuroRotationModel2;
                Object obj9 = resolveObject554(obj5);
                NeuroRotationModel.execStep577(neuroRotationModel2, obj9);
            }
        } catch (Throwable failure) {
            if (failure instanceof InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
                str = "обучение прервано";
            } else {
                if (!(failure instanceof Exception ex)) {
                    throw Exceptions.rethrow(failure);
                }

                String simpleName = ex.getClass().getSimpleName();
                String message = ex.getMessage();
                str = (simpleName + ": " + message);
            }
        }

        Runnable obj10 = trainingResultTask((NeuroRotationService)obj, (String)obj3, neuroRotationModel, str);
        ((Minecraft)obj2).execute(obj10);

    }

    public static Object resolveObject425(Object obj) {
        Object obj2 = obj;

        try {
            LinkOption[] obj3 = new LinkOption[0];
            if (!Files.isRegularFile((Path)obj2, obj3)) {
                return null;
            }

            Charset utf8 = StandardCharsets.UTF_8;
            String str = Files.readString((Path)obj2, utf8).trim();
            if (!isValidNameImpl(str)) {
                str = null;
            }

            return str;
        } catch (Throwable failure) {
            if (failure instanceof IOException ioEx) {
                return null;
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static Runnable makeReturn361(NeuroRotationService neuroRotationService, Minecraft mc, String str, int i) {
        return () -> { NeuroRotationService.writeValue473(neuroRotationService, mc, str, i); };
    }

    public static Runnable makeReturn362(List list, int i) {
        return () -> { NeuroRotationService.writeValue474(list, i); };
    }

    public static Consumer<String> makeReturn363(Minecraft mc) {
        return (_p0) -> { NeuroRotationService.writeValue475(mc, (String)_p0); };
    }

    public static Runnable makeReturn364(NeuroRotationService neuroRotationService, String str, NeuroRotationModel neuroRotationModel, String str2) {
        return () -> { NeuroRotationService.writeValue476(neuroRotationService, str, neuroRotationModel, str2); };
    }

    public static Consumer<String> makeReturn365(List list) {
        return (_p0) -> { list.add((String)_p0); };
    }

    public static Runnable makeReturn366(String str) {
        return () -> { NeuroRotationService.writeValue477(str); };
    }

    public static void writeValue473(NeuroRotationService neuroRotationService, Minecraft mc, String str, int i) {
        neuroRotationService.lmb_save_0(mc, str, i);
    }

    public static void writeValue474(List list, int i) {
        lmb_runTraining_0(list, i);
    }

    public static boolean readValue694() {
        return lmb_runTraining_1();
    }

    public static void writeValue475(Minecraft mc, String str) {
        lmb_runTraining_2(mc, str);
    }

    public static void writeValue476(NeuroRotationService neuroRotationService, String str, NeuroRotationModel neuroRotationModel, String str2) {
        neuroRotationService.lmb_runTraining_4(str, neuroRotationModel, str2);
    }

    public static String readValue696(Path path) {
        return lmb_modelNames_0(path);
    }

    public static boolean readValue697(String str) {
        return lmb_modelNames_1(str);
    }

    public static String readValue698(String str) {
        return lmb_modelNames_2(str);
    }

    public static void writeValue477(String str) {
        lmb_runTraining_3(str);
    }

    static {
        String[] obj = new String[]{"neuro", "rotation"};
        Path rootDirectory = ClientPaths.resolvePath("veylance", obj);
        ROOT_DIRECTORY = rootDirectory;
        Path dataDirectory = ROOT_DIRECTORY.resolve("data");
        DATA_DIRECTORY = dataDirectory;
        Path modelsDirectory = ROOT_DIRECTORY.resolve("models");
        MODELS_DIRECTORY = modelsDirectory;
        Path activeModelFile = ROOT_DIRECTORY.resolve("active.txt");
        ACTIVE_MODEL_FILE = activeModelFile;
        Path pendingModelFile = ROOT_DIRECTORY.resolve("pending.txt");
        PENDING_MODEL_FILE = pendingModelFile;
    }

}
