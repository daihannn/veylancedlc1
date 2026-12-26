package ru.veylance.client.neuro;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.util.ClientCommandManager;
import ru.veylance.client.module.ModuleRegistry;

import java.io.BufferedWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.veylance.client.util.Exceptions;

public final class NeuralRotationService {
    private static final String CSV_HEADER = "t,gcd,clean,yaw,pitch,dyaw,dpitch,has,tid,rx,ry,rz,bw,bh,dist,vis,on,atk,hp,ground,sprint\n";
    private static final int MIN_TRAINING_ROWS = 12000;
    private static final int TARGET_TAIL_TICKS = 40;
    private static final int RECENT_ATTACK_TICKS = 60;
    private static final int FLUSH_ROW_INTERVAL = 256;
    private static final double TARGET_RANGE = 5.0;
    private static Object instance;
    private final Map modelsByName;
    private volatile Object currentModel;
    private volatile boolean training;
    private Object trainingModelName;
    private Object recordingDatasetName;
    private boolean recording;
    private boolean pendingAttack;
    private boolean hasPreviousRotation;
    private Object recordingWriter;
    private Object recordingPath;
    private int recordingTick;
    private int recordedRows;
    private int rowsSinceFlush;
    private int recordedAttacks;
    private int targetTailTicks;
    private int recentAttackEntityId;
    private int recentAttackTick;
    private float previousYaw;
    private float previousPitch;
    private Object lastLevel;

    public static synchronized NeuralRotationService get() {
        return (NeuralRotationService)getImpl();
    }

    private NeuralRotationService() {
        this.modelsByName = new LinkedHashMap();
        this.recentAttackEntityId = -1;
        this.recentAttackTick = -1;
        initializeRecordingSupportImpl();
        reloadModelsImpl(this);
    }

    private static void initializeRecordingSupport() {
        initializeRecordingSupportImpl();
    }

    public boolean isRecording() {
        return isRecordingImpl(this);
    }

    public boolean isTraining() {
        return isTrainingImpl(this);
    }

    public NeuralRotationModel current() {
        return (NeuralRotationModel)currentImpl(this);
    }

    public synchronized Collection models() {
        Object obj = this;
        return (Collection)(List.copyOf(((NeuralRotationService)obj).modelsByName.values()));
        }

    public synchronized boolean load(String name) {
        return loadImpl(this, name);
    }

    public synchronized boolean delete(String name) {
        return deleteImpl(this, name);
    }

    public synchronized void startRecording(String name_arg) {
        Object obj = this;
        Object name = name_arg;
        if (!NeuralRotationModel.isValidName((String)name)) {
            replyErrorImpl("Neuro: имя — 1–32 буквы, цифры, «_», «.» или «-»");
        } else if (((NeuralRotationService)obj).training) {
            Object trainingModelName = ((NeuralRotationService)obj).trainingModelName;
            replyErrorImpl(("Neuro: сейчас обучается " + trainingModelName));
        } else if (((NeuralRotationService)obj).recording) {
            Object recordingDatasetName = ((NeuralRotationService)obj).recordingDatasetName;
            replyInfoImpl(("Neuro: уже пишется " + recordingDatasetName));
        } else if (openRecordingWriterImpl(obj, name)) {
            ((NeuralRotationService)obj).recordingDatasetName = name;
            ((NeuralRotationService)obj).targetTailTicks = 0;
            ((NeuralRotationService)obj).recordedAttacks = 0;
            ((NeuralRotationService)obj).rowsSinceFlush = 0;
            ((NeuralRotationService)obj).recordedRows = 0;
            ((NeuralRotationService)obj).recordingTick = 0;
            ((NeuralRotationService)obj).recentAttackTick = -1;
            ((NeuralRotationService)obj).recentAttackEntityId = -1;
            ((NeuralRotationService)obj).hasPreviousRotation = false;
            ((NeuralRotationService)obj).pendingAttack = false;
            ((NeuralRotationService)obj).recording = true;
            replyInfoImpl(("Neuro: пишу " + name + ". Пишется твой бой руками рядом с целью (камера, удары, дистанция)."));
            replyInfoImpl("Для обучения нужно минимум 10 минут боя");
        }
        }

    public synchronized void stopRecording() {
        Object obj = this;
        if (!((NeuralRotationService)obj).recording) {
            replyInfoImpl("Neuro: запись не идёт");
        } else {
            ((NeuralRotationService)obj).recording = false;
            closeRecordingWriterImpl(obj);
            Object recordingPath = ((NeuralRotationService)obj).recordingPath;
            int i;
            if (recordingPath == null) {
                i = ((NeuralRotationService)obj).recordedRows;
            } else {
                i = countRowsImpl(((NeuralRotationService)obj).recordingPath);
            }

            Object recordingDatasetName = ((NeuralRotationService)obj).recordingDatasetName;
            Object formatRecordedMinutesResult = formatRecordedMinutesImpl(((NeuralRotationService)obj).recordedRows);
            Object formatRecordedMinutesResult2 = formatRecordedMinutesImpl(i);
            int recordedAttacks = ((NeuralRotationService)obj).recordedAttacks;
            replyInfoImpl(
                ("Neuro: " + recordingDatasetName + ".csv — +" + formatRecordedMinutesResult + ", всего " + formatRecordedMinutesResult2 + ", ударов " + recordedAttacks)
            );
            if (i < 12000) {
                Object formatRecordedMinutesResult3 = formatRecordedMinutesImpl(12000 - i);
                replyInfoImpl(("До обучения не хватает " + formatRecordedMinutesResult3 + " записи"));
            }
        }
        }

    public synchronized void startTrain(String name_arg, int epochs) {
        Object instance = this;
        Object name = name_arg;
        Object trainingModelName = name;
        if (name == null || ((String)name).isBlank()) {
            if (((NeuralRotationService)instance).currentModel != null && !((NeuralRotationModel)((NeuralRotationService)instance).currentModel).bundled) {
                trainingModelName = ((NeuralRotationModel)((NeuralRotationService)instance).currentModel).name;
            } else {
                trainingModelName = "aim";
            }
        }

        if (!NeuralRotationModel.isValidName((String)trainingModelName)) {
            replyErrorImpl("Neuro: плохое имя модели");
        } else if (((NeuralRotationService)instance).recording) {
            replyErrorImpl("Neuro: сначала останови текущую запись");
        } else if (((NeuralRotationService)instance).training) {
            Object trainingModelName2 = ((NeuralRotationService)instance).trainingModelName;
            replyInfoImpl(("Neuro: уже обучается " + trainingModelName2));
        } else {
            int countAllRowsResult = countAllRowsImpl();
            if (countAllRowsResult < 12000) {
                Object formatRecordedMinutesResult = formatRecordedMinutesImpl(countAllRowsResult);
                Object formatRecordedMinutesResult2 = formatRecordedMinutesImpl(12000);
                replyErrorImpl(("Neuro: мало записи — " + formatRecordedMinutesResult + ", нужно " + formatRecordedMinutesResult2));
            } else {
                ((NeuralRotationService)instance).training = true;
                ((NeuralRotationService)instance).trainingModelName = trainingModelName;
                String str;
                if (epochs <= 0) {
                    str = "auto";
                } else {
                    str = (epochs + " эпох");
                }

                replyInfoImpl(("Neuro: обучение " + trainingModelName + " запущено (" + str + ")"));
                Minecraft minecraft = Minecraft.getInstance();
                Consumer consumer = progressCallback(minecraft);
                BiConsumer biConsumer = completionCallback((NeuralRotationService)instance, minecraft, (String)trainingModelName);
                NeuralTrainerWorker.train((String)trainingModelName, epochs, consumer, biConsumer);
            }
        }
        }

    public List datasets() {
        Object instance = this;
        ArrayList obj = new ArrayList();

        try {
            Path dataDirectory = NeuralRotationModel.DATA_DIRECTORY;
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(dataDirectory, fileAttributeArr);

            try (Stream stream = Files.list(NeuralRotationModel.DATA_DIRECTORY)) {
                Predicate obj2 = datasetCsvFilter();
                Stream stream2 = stream.filter(obj2).sorted();
                Consumer consumer = datasetDisplayCollector(obj);
                stream2.forEach(consumer);
            }
        } catch (Throwable failure3) {
            if (!(failure3 instanceof Exception fileAttributeArr)) {
                throw Exceptions.rethrow(failure3);
            }
        }

        return (List)(obj);

        }

    public int totalRows() {
        Object obj = this;
        return countAllRowsImpl();
        }

    public String recordingName() {
        Object obj = this;
        return (String)(((NeuralRotationService)obj).recordingDatasetName);
        }

    public String trainingName() {
        Object obj = this;
        return (String)(((NeuralRotationService)obj).trainingModelName);
        }

    public int recordedRows() {
        Object obj = this;
        return ((NeuralRotationService)obj).recordedRows;
        }

    public void recordAttack(Entity entity) {
        recordAttackImpl(this, entity);
    }

    public void tickRecording(Minecraft minecraft) {
        tickRecordingImpl(this, minecraft);
    }

    private synchronized void reloadModels() {
        reloadModelsImpl(this);
    }

    private static boolean lmb_countRows_0(String line_arg) {
        Object line = line_arg;
        return !((String)line).isBlank() && !((String)line).startsWith("t,");
        }

    private static boolean lmb_countAllRows_0(Path path_arg) {
        Object path = path_arg;
        return ((Path)path).getFileName().toString().endsWith(".csv");
        }

    private void lmb_reloadModels_2(String name_arg) {
        Object service = this;
        Object name = name_arg;
        NeuralRotationModel neuralRotationModel = NeuralRotationModel.load((String)name);
        if (neuralRotationModel != null) {
            Map modelsByName = ((NeuralRotationService)service).modelsByName;
            Object modelKeyResult = modelKeyImpl(name);
            modelsByName.put(modelKeyResult, neuralRotationModel);
        }
        }

    private static String lmb_reloadModels_1(Path path_arg) {
        Object path = path_arg;
        return (String)(((Path)path).getFileName().toString().replaceFirst("\\.json$", ""));
        }

    private static boolean lmb_reloadModels_0(Path path_arg) {
        Object path = path_arg;
        return ((Path)path).getFileName().toString().endsWith(".json");
        }

    private static void lmb_datasets_1(List datasets_arg, Path path_arg) {
        Object datasets = datasets_arg;
        Object path = path_arg;
        int countRowsResult = countRowsImpl(path);
        String str = ((Path)path).getFileName().toString().replaceFirst("\\.csv$", "");
        Object formatRecordedMinutesResult = formatRecordedMinutesImpl(countRowsResult);
        Object datasetQualityResult = datasetQualityImpl(countRowsResult);
        String str2 = (str + " · " + formatRecordedMinutesResult + " · " + datasetQualityResult);
        ((List)datasets).add(str2);
        }

    private static boolean lmb_datasets_0(Path path_arg) {
        Object path = path_arg;
        return ((Path)path).getFileName().toString().endsWith(".csv");
        }

    private void lmb_startTrain_2(Minecraft minecraft_arg, String name_arg, Boolean success_arg, String failureMessage_arg) {
        Object service = this;
        Object minecraft = minecraft_arg;
        Object name = name_arg;
        Object success = success_arg;
        Object failureMessage = failureMessage_arg;
        Runnable task = trainingCompletionTask((NeuralRotationService)service, (String)name, (Boolean)success, (String)failureMessage);
        ((Minecraft)minecraft).execute(task);
        }

    private void lmb_startTrain_3(String name_arg, Boolean success_arg, String failureMessage_arg) {
        Object service = this;
        Object name = name_arg;
        Object success = success_arg;
        Object failureMessage = failureMessage_arg;
        boolean flag = (Boolean)success;
        finishTrainingImpl(service, name, flag, failureMessage);
        }

    private static void lmb_startTrain_0(Minecraft minecraft_arg, String message_arg) {
        Object minecraft = minecraft_arg;
        Object message = message_arg;
        Runnable task = trainingProgressTask((String)message);
        ((Minecraft)minecraft).execute(task);
        }

    private static void lmb_startTrain_1(String message_arg) {
        Object message = message_arg;
        replyInfoImpl(("Neuro: " + message));
        }

    private static Consumer<String> progressCallback(Minecraft minecraft) {
        return makeReturn510(minecraft);
    }

    private static BiConsumer<Boolean, String> completionCallback(NeuralRotationService service, Minecraft minecraft, String name) {
        return makeReturn511(service, minecraft, name);
    }

    private static Predicate<Path> datasetCsvFilter() {
        return ((Predicate)((_p0) -> NeuralRotationService.readValue1156((Path)_p0)));
    }

    private static Consumer<Path> datasetDisplayCollector(List datasets) {
        return makeReturn512(datasets);
    }

    private static Predicate<Path> modelJsonFilter() {
        return ((Predicate)((_p0) -> NeuralRotationService.readValue1157((Path)_p0)));
    }

    private static Function<Path, String> modelNameMapper() {
        return ((Function)((_p0) -> NeuralRotationService.readValue1158((Path)_p0)));
    }

    private static Predicate<String> modelNameFilter() {
        return ((Predicate)((_p0) -> NeuralRotationModel.isValidName((String)_p0)));
    }

    private static Consumer<String> modelLoader(NeuralRotationService service) {
        return makeReturn513(service);
    }

    private static Predicate<Path> countCsvFilter() {
        return ((Predicate)((_p0) -> NeuralRotationService.readValue1159((Path)_p0)));
    }

    private static Predicate<String> dataRowFilter() {
        return ((Predicate)((_p0) -> NeuralRotationService.readValue1160((String)_p0)));
    }

    private static Runnable trainingCompletionTask(NeuralRotationService service, String name, Boolean success, String failureMessage) {
        return makeReturn514(service, name, success, failureMessage);
    }

    private static Runnable trainingProgressTask(String message) {
        return makeReturn515(message);
    }

    public static Object currentImpl(Object instance) {
        return ((NeuralRotationService)instance).currentModel;
    }

    public static boolean deleteImpl(Object instance, Object name) {
        Object obj = instance;
        if (((NeuralRotationService)instance).training) {
            return false;
        }

        if (((NeuralRotationService)instance).recording) {
            return false;
        }

        if (!NeuralRotationModel.isValidName((String)name)) {
            return false;
        }

        if ("default".equalsIgnoreCase((String)name)) {
            return false;
        }

        Map modelsByName = ((NeuralRotationService)instance).modelsByName;
        Object modelKeyResult = modelKeyImpl(name);
        Object obj2 = modelsByName.remove(modelKeyResult);
        NeuralRotationModel neuralRotationModel = (NeuralRotationModel)obj2;
        if (neuralRotationModel == null) {
            return false;
        }

        if (neuralRotationModel.bundled) {
            return false;
        }

        try {
            if (!Files.deleteIfExists(NeuralRotationModel.file(neuralRotationModel.name))) {
                Map modelsByName2 = ((NeuralRotationService)obj).modelsByName;
                Object modelKeyResult2 = modelKeyImpl(neuralRotationModel.name);
                modelsByName2.put(modelKeyResult2, neuralRotationModel);
                return false;
            }
        } catch (Throwable failure) {
            if (failure instanceof Exception ex) {
                Map modelsByName3 = ((NeuralRotationService)instance).modelsByName;
                Object modelKeyResult3 = modelKeyImpl(neuralRotationModel.name);
                modelsByName3.put(modelKeyResult3, neuralRotationModel);
                return false;
            }

            throw Exceptions.rethrow(failure);
        }

        if (((NeuralRotationService)instance).currentModel == neuralRotationModel) {
            Map modelsByName4 = ((NeuralRotationService)instance).modelsByName;
            Object modelKeyResult4 = modelKeyImpl("default");
            Object obj3 = modelsByName4.get(modelKeyResult4);
            NeuralRotationModel currentModel = (NeuralRotationModel)obj3;
            ((NeuralRotationService)instance).currentModel = currentModel;
            Object currentModel2 = ((NeuralRotationService)instance).currentModel;
            String str;
            if (currentModel2 == null) {
                str = "default";
            } else {
                str = ((NeuralRotationModel)((NeuralRotationService)instance).currentModel).name;
            }

            NeuralRotationModel.writeActiveNameImpl(str);
        }

        return true;

    }

    public static Object getImpl() {
        if (NeuralRotationService.instance == null) {
            NeuralRotationService instance = new NeuralRotationService();
            NeuralRotationService.instance = instance;
        }

        return NeuralRotationService.instance;
    }

    public static boolean loadImpl(Object instance, Object name) {
        if (((NeuralRotationService)instance).recording) {
            return false;
        }

        if (((NeuralRotationService)instance).training) {
            return false;
        }

        if (!NeuralRotationModel.isValidName((String)name)) {
            return false;
        }

        Map modelsByName = ((NeuralRotationService)instance).modelsByName;
        Object modelKeyResult = modelKeyImpl(name);
        Object obj = modelsByName.get(modelKeyResult);
        NeuralRotationModel currentModel = (NeuralRotationModel)obj;
        if (currentModel == null) {
            currentModel = NeuralRotationModel.load((String)name);
        }

        if (currentModel == null) {
            return false;
        }

        Map modelsByName2 = ((NeuralRotationService)instance).modelsByName;
        Object modelKeyResult2 = modelKeyImpl(currentModel.name);
        modelsByName2.put(modelKeyResult2, currentModel);
        ((NeuralRotationService)instance).currentModel = currentModel;
        NeuralRotationModel.writeActiveNameImpl(currentModel.name);
        return true;
    }

    public static boolean isRecordingImpl(Object obj) {
        return ((NeuralRotationService)obj).recording;
    }

    public static boolean isTrainingImpl(Object obj) {
        return ((NeuralRotationService)obj).training;
    }

    public static void recordAttackImpl(Object obj, Object entity) {
        if (((NeuralRotationService)obj).recording) {
            boolean obj2 = entity instanceof LivingEntity;
            if (obj2) {
                LivingEntity obj3 = (LivingEntity)entity;
                LocalPlayer player = Minecraft.getInstance().player;
                if (obj3 != player) {
                    int id = obj3.getId();
                    ((NeuralRotationService)obj).recentAttackEntityId = id;
                    int recentAttackTick = ((NeuralRotationService)obj).recordingTick;
                    ((NeuralRotationService)obj).recentAttackTick = recentAttackTick;
                    ((NeuralRotationService)obj).pendingAttack = true;
                }
            }
        }
    }

    public static void reloadModelsImpl(Object instance) {
        Object obj = instance;
        ((NeuralRotationService)instance).modelsByName.clear();

        try {
            Path modelDirectory = NeuralRotationModel.MODEL_DIRECTORY;
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(modelDirectory, fileAttributeArr);
        } catch (Throwable failure) {
            if (!(failure instanceof Exception modelsByName2)) {
                throw Exceptions.rethrow(failure);
            }
        }

        NeuralRotationModel obj2 = NeuralRotationModel.load("default");
        if (obj2 != null) {
            Map modelsByName = ((NeuralRotationService)instance).modelsByName;
            Object modelKeyResult = modelKeyImpl(obj2.name);
            modelsByName.put(modelKeyResult, obj2);
        }

        try (Stream stream = Files.list(NeuralRotationModel.MODEL_DIRECTORY)) {
            Predicate obj3 = modelJsonFilter();
            Stream stream2 = stream.filter(obj3);
            Function func = modelNameMapper();
            Stream stream3 = stream2.map(func);
            Predicate pred = modelNameFilter();
            Stream stream4 = stream3.filter(pred).sorted();
            Consumer consumer = modelLoader((NeuralRotationService)obj);
            stream4.forEach(consumer);
        } catch (Throwable failure4) {
            if (!(failure4 instanceof Exception ex)) {
                throw Exceptions.rethrow(failure4);
            }
        }

        Map modelsByName2 = ((NeuralRotationService)instance).modelsByName;
        Object modelKeyResult2 = modelKeyImpl(NeuralRotationModel.readActiveNameImpl());
        Object obj4 = modelsByName2.get(modelKeyResult2);
        NeuralRotationModel currentModel = (NeuralRotationModel)obj4;
        ((NeuralRotationService)instance).currentModel = currentModel;
        if (((NeuralRotationService)instance).currentModel == null) {
            Map modelsByName3 = ((NeuralRotationService)instance).modelsByName;
            Object modelKeyResult3 = modelKeyImpl("aim");
            Object obj5 = modelsByName3.get(modelKeyResult3);
            NeuralRotationModel currentModel2 = (NeuralRotationModel)obj5;
            ((NeuralRotationService)instance).currentModel = currentModel2;
        }

        if (((NeuralRotationService)instance).currentModel == null) {
            Map modelsByName4 = ((NeuralRotationService)instance).modelsByName;
            Object modelKeyResult4 = modelKeyImpl("default");
            Object obj6 = modelsByName4.get(modelKeyResult4);
            NeuralRotationModel currentModel3 = (NeuralRotationModel)obj6;
            ((NeuralRotationService)instance).currentModel = currentModel3;
        }

    }

    public static void tickRecordingImpl(Object obj, Object minecraft) {
        ClientLevel level = ((Minecraft)minecraft).level;
        Object lastLevel = ((NeuralRotationService)obj).lastLevel;
        if (level != lastLevel) {
            ClientLevel level2 = ((Minecraft)minecraft).level;
            ((NeuralRotationService)obj).lastLevel = level2;
            ((NeuralRotationService)obj).hasPreviousRotation = false;
            ((NeuralRotationService)obj).recentAttackTick = -1;
            ((NeuralRotationService)obj).recentAttackEntityId = -1;
            ((NeuralRotationService)obj).pendingAttack = false;
            ((NeuralRotationService)obj).targetTailTicks = 0;
            int recordingTick = ((NeuralRotationService)obj).recordingTick + 100;
            ((NeuralRotationService)obj).recordingTick = recordingTick;
            if (((NeuralRotationService)obj).recording) {
                flushRecordingWriterImpl(obj);
            }
        }

        if (((NeuralRotationService)obj).recording
            && ((NeuralRotationService)obj).recordingWriter != null
            && ((Minecraft)minecraft).player != null
            && ((Minecraft)minecraft).level != null) {
            int recordingTick2 = ((NeuralRotationService)obj).recordingTick + 1;
            ((NeuralRotationService)obj).recordingTick = recordingTick2;
            ModuleRegistry instance = ModuleRegistry.INSTANCE;
            Class<AttackAuraModule> clazz = AttackAuraModule.class;
            AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
            boolean flag;
            if (attackAuraModule != null && attackAuraModule.isEnabled()) {
                flag = true;
            } else {
                flag = false;
            }

            float previousYaw;
            if (flag) {
                LocalPlayer player = ((Minecraft)minecraft).player;
                previousYaw = AttackAuraModule.runStep279(attackAuraModule, player);
            } else {
                previousYaw = ((Minecraft)minecraft).player.getYRot();
            }

            float previousPitch;
            if (flag) {
                LocalPlayer player2 = ((Minecraft)minecraft).player;
                previousPitch = AttackAuraModule.runStep372(attackAuraModule, player2);
            } else {
                previousPitch = ((Minecraft)minecraft).player.getXRot();
            }

            boolean hasPreviousRotation = ((NeuralRotationService)obj).hasPreviousRotation;
            float f;
            if (hasPreviousRotation) {
                float previousYaw2 = ((NeuralRotationService)obj).previousYaw;
                f = Mth.wrapDegrees(previousYaw - previousYaw2);
            } else {
                f = 0.0F;
            }

            boolean hasPreviousRotation2 = ((NeuralRotationService)obj).hasPreviousRotation;
            float f2;
            if (hasPreviousRotation2) {
                float previousPitch2 = ((NeuralRotationService)obj).previousPitch;
                f2 = previousPitch - previousPitch2;
            } else {
                f2 = 0.0F;
            }

            ((NeuralRotationService)obj).previousYaw = previousYaw;
            ((NeuralRotationService)obj).previousPitch = previousPitch;
            ((NeuralRotationService)obj).hasPreviousRotation = true;
            Object selectRecordingTargetResult = selectRecordingTargetImpl(obj, minecraft);
            if (selectRecordingTargetResult == null) {
                int targetTailTicks = ((NeuralRotationService)obj).targetTailTicks;
                int targetTailTicks2 = targetTailTicks - 1;
                ((NeuralRotationService)obj).targetTailTicks = targetTailTicks2;
                if (targetTailTicks > 0) {
                    writeRecordingRowImpl(obj, minecraft, previousYaw, previousPitch, f, f2, null);
                }

                ((NeuralRotationService)obj).pendingAttack = false;
            } else {
                ((NeuralRotationService)obj).targetTailTicks = 40;
                writeRecordingRowImpl(obj, minecraft, previousYaw, previousPitch, f, f2, selectRecordingTargetResult);
            }
        }
    }

    public static void initializeRecordingSupportImpl() {
    }

    public static void finishTrainingImpl(Object service, Object name, boolean success, Object failureMessage) {
        boolean obj = success;
        Object obj2 = failureMessage;
        ((NeuralRotationService)service).training = false;
        ((NeuralRotationService)service).trainingModelName = null;
        if (!obj) {
            if (failureMessage == null) {
                obj2 = "неизвестная ошибка";
            }

            replyErrorImpl(("Neuro: обучение сорвалось: " + obj2));
        } else {
            reloadModelsImpl(service);
            if (loadImpl(service, name)) {
                replyInfoImpl(("Neuro: модель " + name + " обучена и включена"));
            } else {
                replyErrorImpl("Neuro: модель обучена, но файл не прочитался");
            }
        }
    }

    public static Object datasetQualityImpl(int rows) {
        String obj;
        if (rows < 6000) {
            obj = "мало";
        } else if (rows < 18000) {
            obj = "маловато";
        } else if (rows < 36000) {
            obj = "нормально";
        } else {
            obj = "хорошо";
        }

        return obj;
    }

    public static void writeRecordingRowImpl(Object service, Object minecraft, float yaw, float pitch, float yawDelta, float pitchDelta, Object target) {
        Object obj = service;
        float f = yaw;
        float f2 = pitch;
        float f3 = yawDelta;
        float f4 = pitchDelta;
        Object obj2 = target;
        boolean pendingAttack = ((NeuralRotationService)service).pendingAttack;
        ((NeuralRotationService)service).pendingAttack = false;
        if (pendingAttack) {
            int recordedAttacks = ((NeuralRotationService)service).recordedAttacks + 1;
            ((NeuralRotationService)service).recordedAttacks = recordedAttacks;
        }

        LocalPlayer player = ((Minecraft)minecraft).player;
        Vec3 eyePosition = player.getEyePosition();
        AABB box;
        if (target == null) {
            box = null;
        } else {
            box = ((LivingEntity)target).getBoundingBox();
        }

        Vec3 obj3;
        if (box == null) {
            obj3 = Vec3.ZERO;
        } else {
            obj3 = box.getCenter().subtract(eyePosition);
        }

        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AttackAuraModule> clazz = AttackAuraModule.class;
        AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);

        try {
            Object recordingWriter = ((NeuralRotationService)obj).recordingWriter;
            Locale root = Locale.ROOT;
            Object[] args = new Object[21];
            Integer recordingTick = ((NeuralRotationService)obj).recordingTick;
            args[0] = recordingTick;
            Float f5 = NeuralRotationModel.gcd();
            args[1] = f5;
            byte b = 1;
            Integer i = Integer.valueOf(b);
            args[2] = i;
            Float f6 = f;
            args[3] = f6;
            Float f7 = f2;
            args[4] = f7;
            Float f8 = f3;
            args[5] = f8;
            Float f9 = f4;
            args[6] = f9;
            byte b2;
            if (obj2 == null) {
                b2 = 0;
            } else {
                b2 = 1;
            }

            Integer obj4 = Integer.valueOf(b2);
            args[7] = obj4;
            int i2;
            if (obj2 == null) {
                i2 = -1;
            } else {
                i2 = ((LivingEntity)obj2).getId();
            }

            Integer obj5 = i2;
            args[8] = obj5;
            Double x = obj3.x;
            args[9] = x;
            Double y = obj3.y;
            args[10] = y;
            Double z = obj3.z;
            args[11] = z;
            double d;
            if (box == null) {
                d = 0.0;
            } else {
                double maxX = box.maxX;
                double minX = box.minX;
                d = maxX - minX;
            }

            Double obj6 = d;
            args[12] = obj6;
            double d2;
            if (box == null) {
                d2 = 0.0;
            } else {
                double maxY = box.maxY;
                double minY = box.minY;
                d2 = maxY - minY;
            }

            Double obj7 = d2;
            args[13] = obj7;
            double d3;
            if (box == null) {
                d3 = -1.0;
            } else {
                d3 = distanceToBoxImpl(eyePosition, box);
            }

            Double obj8 = d3;
            args[14] = obj8;
            byte b3 = 15;
            byte b4;
            if (obj2 != null && player.hasLineOfSight((Entity)obj2)) {
                b4 = 1;
            } else {
                b4 = 0;
            }

            Integer obj9 = Integer.valueOf(b4);
            args[b3] = obj9;
            byte b5 = 16;
            byte b6;
            if (box != null && rayHitsTargetImpl(f, f2, eyePosition, box)) {
                b6 = 1;
            } else {
                b6 = 0;
            }

            obj9 = Integer.valueOf(b6);
            args[b5] = obj9;
            byte b7;
            if (pendingAttack) {
                b7 = 1;
            } else {
                b7 = 0;
            }

            Integer obj10 = Integer.valueOf(b7);
            args[17] = obj10;
            float f10;
            if (obj2 == null) {
                f10 = -1.0F;
            } else {
                f10 = ((LivingEntity)obj2).getHealth();
            }

            Float obj11 = f10;
            args[18] = obj11;
            boolean flag = player.onGround();
            byte b8;
            if (flag) {
                b8 = 1;
            } else {
                b8 = 0;
            }

            Integer obj12 = Integer.valueOf(b8);
            args[19] = obj12;
            boolean sprinting = player.isSprinting();
            byte b9;
            if (sprinting) {
                b9 = 1;
            } else {
                b9 = 0;
            }

            Integer obj13 = Integer.valueOf(b9);
            args[20] = obj13;
            String str = String.format(root, "%d,%.6f,%d,%.4f,%.4f,%.4f,%.4f,%d,%d,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%d,%d,%d,%.1f,%d,%d%n", args);
            ((BufferedWriter)recordingWriter).write(str);
            int recordedRows = ((NeuralRotationService)obj).recordedRows + 1;
            ((NeuralRotationService)obj).recordedRows = recordedRows;
            int rowsSinceFlush = ((NeuralRotationService)obj).rowsSinceFlush + 1;
            ((NeuralRotationService)obj).rowsSinceFlush = rowsSinceFlush;
            if (rowsSinceFlush >= 256) {
                ((NeuralRotationService)obj).rowsSinceFlush = 0;
                ((BufferedWriter)((NeuralRotationService)obj).recordingWriter).flush();
            }
        } catch (Throwable failure) {
            if (!(failure instanceof Exception ex)) {
                throw Exceptions.rethrow(failure);
            }

            ((NeuralRotationService)service).recording = false;
            closeRecordingWriterImpl(service);
            String message = ex.getMessage();
            replyErrorImpl(("Neuro: запись остановлена: " + message));
        }

    }

    public static int countRowsImpl(Object path) {
        Object obj = path;

        try {
            Charset utf8 = StandardCharsets.UTF_8;

            try (Stream stream = Files.lines((Path)obj, utf8)) {
                Predicate obj2 = dataRowFilter();
                return (int)stream.filter(obj2).count();
            }
        } catch (Throwable failure3) {
            if (failure3 instanceof Exception ex) {
                return 0;
            } else {
                throw Exceptions.rethrow(failure3);
            }
        }


    }

    public static Object formatRecordedMinutesImpl(int rows) {
        Locale root = Locale.ROOT;
        Object[] args = new Object[1];
        Double d = rows / 1200.0;
        args[0] = d;
        return String.format(root, "%.1f мин", args);
    }

    public static Object selectRecordingTargetImpl(Object service, Object minecraft) {
        Object obj = minecraft;
        Vec3 eyePosition = ((Minecraft)minecraft).player.getEyePosition();
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AttackAuraModule> clazz = AttackAuraModule.class;
        AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
        if (attackAuraModule != null && attackAuraModule.isEnabled()) {
            Object obj2 = AttackAuraModule.resolveObject236(attackAuraModule);
            boolean flag = obj2 instanceof LivingEntity;
            if (flag) {
                LocalPlayer player = ((Minecraft)minecraft).player;
                if (obj2 != player && ((LivingEntity)obj2).isAlive()) {
                    AABB boundingBox = ((LivingEntity)obj2).getBoundingBox();
                    double distanceToBoxResult = distanceToBoxImpl(eyePosition, boundingBox);
                    int i = distanceToBoxResult != 6.0
                        ? (!Double.isNaN(distanceToBoxResult) && !Double.isNaN(6.0) ? Double.compare(distanceToBoxResult, 6.0) : 1)
                        : 0;
                    if (i <= 0) {
                        return obj2;
                    }
                }
            }
        }

        if (((NeuralRotationService)service).recentAttackEntityId >= 0) {
            int recordingTick = ((NeuralRotationService)service).recordingTick;
            int recentAttackTick = ((NeuralRotationService)service).recentAttackTick;
            if (recordingTick - recentAttackTick <= 60) {
                ClientLevel level = ((Minecraft)minecraft).level;
                int recentAttackEntityId = ((NeuralRotationService)service).recentAttackEntityId;
                Entity entity = level.getEntity(recentAttackEntityId);
                boolean flag2 = entity instanceof LivingEntity;
                if (flag2) {
                    LivingEntity obj3 = (LivingEntity)entity;
                    if (isRecordingTargetImpl(minecraft, obj3, eyePosition, false)) {
                        return obj3;
                    }
                }
            }
        }

        LivingEntity obj4 = null;
        double d = 5.0;

        for (Object obj5 : ((Minecraft)minecraft).level.entitiesForRendering()) {
            Entity obj6 = (Entity)obj5;
            boolean flag3 = obj6 instanceof LivingEntity;
            if (flag3) {
                LivingEntity obj7 = (LivingEntity)obj6;
                if (isRecordingTargetImpl(obj, obj7, eyePosition, true)) {
                    AABB boundingBox2 = obj7.getBoundingBox();
                    double distanceToBoxResult2 = distanceToBoxImpl(eyePosition, boundingBox2);
                    int i2 = distanceToBoxResult2 != d
                        ? (!Double.isNaN(distanceToBoxResult2) && !Double.isNaN(d) ? Double.compare(distanceToBoxResult2, d) : 1)
                        : 0;
                    if (i2 <= 0) {
                        d = distanceToBoxResult2;
                        obj4 = obj7;
                    }
                }
            }
        }

        return obj4;
    }

    public static int countAllRowsImpl() {
        int obj = 0;

        try {
            Path dataDirectory = NeuralRotationModel.DATA_DIRECTORY;
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(dataDirectory, fileAttributeArr);

            try (Stream stream = Files.list(NeuralRotationModel.DATA_DIRECTORY)) {
                Predicate obj2 = countCsvFilter();

                for (Object obj3 : stream.filter(obj2).toList()) {
                    int countRowsResult = countRowsImpl((Path)obj3);
                    obj += countRowsResult;
                }
            }
        } catch (Throwable failure3) {
            if (!(failure3 instanceof Exception fileAttributeArr)) {
                throw Exceptions.rethrow(failure3);
            }
        }

        return obj;


    }

    public static void replyErrorImpl(Object message) {
        ClientCommandManager.reply((String)message, true);
    }

    public static void closeRecordingWriterImpl(Object service) {
        Object obj = service;

        try {
            if (((NeuralRotationService)obj).recordingWriter != null) {
                ((BufferedWriter)((NeuralRotationService)obj).recordingWriter).flush();
                ((BufferedWriter)((NeuralRotationService)obj).recordingWriter).close();
            }
        } catch (Throwable failure) {
            if (!(failure instanceof Exception ex)) {
                throw Exceptions.rethrow(failure);
            }
        }

        ((NeuralRotationService)service).recordingWriter = null;

    }

    public static Object modelKeyImpl(Object name) {
        Locale root = Locale.ROOT;
        return ((String)name).toLowerCase(root);
    }

    public static void flushRecordingWriterImpl(Object service) {
        Object obj = service;

        try {
            if (((NeuralRotationService)obj).recordingWriter != null) {
                ((BufferedWriter)((NeuralRotationService)obj).recordingWriter).flush();
            }
        } catch (Throwable failure) {
            if (!(failure instanceof Exception ex)) {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static boolean openRecordingWriterImpl(Object service, Object name) {
        Object obj = service;
        Object obj2 = name;

        try {
            Path dataDirectory = NeuralRotationModel.DATA_DIRECTORY;
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(dataDirectory, fileAttributeArr);
            Path dataDirectory2 = NeuralRotationModel.DATA_DIRECTORY;
            String str = (obj2 + ".csv");
            Path recordingPath = dataDirectory2.resolve(str);
            LinkOption[] linkOptionArr = new LinkOption[0];
            boolean flag;
            if (Files.isRegularFile(recordingPath, linkOptionArr) && Long.compare(Files.size(recordingPath), 0L) != 0) {
                flag = false;
            } else {
                flag = true;
            }

            Charset utf8 = StandardCharsets.UTF_8;
            OpenOption[] openOptionArr = new OpenOption[2];
            StandardOpenOption create = StandardOpenOption.CREATE;
            openOptionArr[0] = create;
            StandardOpenOption append = StandardOpenOption.APPEND;
            openOptionArr[1] = append;
            BufferedWriter recordingWriter = Files.newBufferedWriter(recordingPath, utf8, openOptionArr);
            ((NeuralRotationService)obj).recordingWriter = recordingWriter;
            if (flag) {
                ((BufferedWriter)((NeuralRotationService)obj).recordingWriter)
                    .write("t,gcd,clean,yaw,pitch,dyaw,dpitch,has,tid,rx,ry,rz,bw,bh,dist,vis,on,atk,hp,ground,sprint\n");
            }

            ((NeuralRotationService)obj).recordingPath = recordingPath;
            return true;
        } catch (Throwable failure) {
            if (failure instanceof Exception ex) {
                closeRecordingWriterImpl(service);
                String message = ex.getMessage();
                replyErrorImpl(("Neuro: не удалось открыть датасет: " + message));
                return false;
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static void replyInfoImpl(Object message) {
        ClientCommandManager.reply((String)message, false);
    }

    public static boolean isRecordingTargetImpl(Object minecraft, Object target, Object eye, boolean requireSight) {
        boolean obj = requireSight;
        LocalPlayer player = ((Minecraft)minecraft).player;
        if (target == player) {
            return false;
        } else if (!((LivingEntity)target).isAlive()) {
            return false;
        } else {
            AABB boundingBox = ((LivingEntity)target).getBoundingBox();
            double distanceToBoxResult = distanceToBoxImpl(eye, boundingBox);
            int i = distanceToBoxResult != 5.0
                ? (!Double.isNaN(distanceToBoxResult) && !Double.isNaN(5.0) ? Double.compare(distanceToBoxResult, 5.0) : 1)
                : 0;
            if (i > 0) {
                return false;
            } else {
                return !obj ? true : ((Minecraft)minecraft).player.hasLineOfSight((Entity)target);
            }
        }
    }

    public static boolean rayHitsTargetImpl(float yaw, float pitch, Object eye, Object box) {
        if (((AABB)box).contains((Vec3)eye)) {
            return true;
        }

        double obj = Math.toRadians(yaw);
        double d = Math.toRadians(pitch);
        double d2 = Math.cos(d);
        double d3 = -Math.sin(obj) * d2;
        double d4 = -Math.sin(d);
        double d5 = Math.cos(obj) * d2;
        Vec3 vec = new Vec3(d3, d4, d5).scale(5.0);
        Vec3 vec2 = ((Vec3)eye).add(vec);
        return ((AABB)box).clip((Vec3)eye, vec2).isPresent();
    }

    public static double distanceToBoxImpl(Object eye, Object box) {
        double minX = ((AABB)box).minX;
        double x = ((Vec3)eye).x;
        double d = Math.max(minX - x, 0.0);
        double x2 = ((Vec3)eye).x;
        double maxX = ((AABB)box).maxX;
        double d2 = x2 - maxX;
        double d3 = Math.max(d, d2);
        double minY = ((AABB)box).minY;
        double y = ((Vec3)eye).y;
        double d4 = Math.max(minY - y, 0.0);
        double y2 = ((Vec3)eye).y;
        double maxY = ((AABB)box).maxY;
        double d5 = y2 - maxY;
        double d6 = Math.max(d4, d5);
        double minZ = ((AABB)box).minZ;
        double z = ((Vec3)eye).z;
        double d7 = Math.max(minZ - z, 0.0);
        double z2 = ((Vec3)eye).z;
        double maxZ = ((AABB)box).maxZ;
        double d8 = z2 - maxZ;
        double d9 = Math.max(d7, d8);
        double d10 = d3 * d3;
        double d11 = d6 * d6;
        double d12 = d10 + d11;
        double d13 = d9 * d9;
        return Math.sqrt(d12 + d13);
    }

    public static Consumer<String> makeReturn510(Minecraft mc) {
        return (_p0) -> { NeuralRotationService.writeValue875(mc, (String)_p0); };
    }

    public static BiConsumer<Boolean, String> makeReturn511(NeuralRotationService neuralRotationService, Minecraft mc, String str) {
        return (_p0, _p1) -> { NeuralRotationService.writeValue876(neuralRotationService, mc, str, (Boolean)_p0, (String)_p1); };
    }

    public static Consumer<Path> makeReturn512(List list) {
        return (_p0) -> { NeuralRotationService.writeValue877(list, (Path)_p0); };
    }

    public static Consumer<String> makeReturn513(NeuralRotationService neuralRotationService) {
        return (_p0) -> { NeuralRotationService.writeValue878(neuralRotationService, (String)_p0); };
    }

    public static Runnable makeReturn514(NeuralRotationService neuralRotationService, String str, Boolean flag, String str2) {
        return () -> { NeuralRotationService.writeValue879(neuralRotationService, str, flag, str2); };
    }

    public static Runnable makeReturn515(String str) {
        return () -> { NeuralRotationService.writeValue880(str); };
    }

    public static void writeValue875(Minecraft mc, String str) {
        lmb_startTrain_0(mc, str);
    }

    public static void writeValue876(NeuralRotationService neuralRotationService, Minecraft mc, String str, Boolean flag, String str2) {
        neuralRotationService.lmb_startTrain_2(mc, str, flag, str2);
    }

    public static boolean readValue1156(Path path) {
        return lmb_datasets_0(path);
    }

    public static void writeValue877(List list, Path path) {
        lmb_datasets_1(list, path);
    }

    public static boolean readValue1157(Path path) {
        return lmb_reloadModels_0(path);
    }

    public static String readValue1158(Path path) {
        return lmb_reloadModels_1(path);
    }

    public static void writeValue878(NeuralRotationService neuralRotationService, String str) {
        neuralRotationService.lmb_reloadModels_2(str);
    }

    public static boolean readValue1159(Path path) {
        return lmb_countAllRows_0(path);
    }

    public static boolean readValue1160(String str) {
        return lmb_countRows_0(str);
    }

    public static void writeValue879(NeuralRotationService neuralRotationService, String str, Boolean flag, String str2) {
        neuralRotationService.lmb_startTrain_3(str, flag, str2);
    }

    public static void writeValue880(String str) {
        lmb_startTrain_1(str);
    }

}
