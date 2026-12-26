package ru.veylance.client.util;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.gui.KeybindNames;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;

public final class MacroManager {
    public static final MacroManager INSTANCE;
    private final Path configFile;
    private final List macros;
    private final List activeRuns;
    private String statusMessage;
    private long statusSetAtMillis;

    public static String seconds(float seconds) {
        return (String)secondsImpl(seconds);
    }

    private MacroManager() {
        String[] obj = new String[0];
        this.configFile = ClientPaths.resolvePath("veylance-macros.json", obj);
        this.macros = new ArrayList();
        this.activeRuns = new ArrayList();
        this.statusMessage = "";
        loadImpl(this);
    }

    public List macros() {
        Object instance = this;
        return (List)(((MacroManager)instance).macros);
        }

    public MacroManager.Macro create() {
        Object instance = this;
        MacroManager.Macro macro = new MacroManager.Macro();
        int i = 1;

        for (Object obj : ((MacroManager)instance).macros) {
            if (((MacroManager.Macro)obj).name.startsWith("Новый макрос")) {
                i++;
            }
        }

        if (i > 1) {
            String name = ("Новый макрос " + i);
            macro.name = name;
        }

        List steps = macro.steps;
        MacroManager.StepType command = MacroManager.StepType.COMMAND;
        MacroManager.Step step = new MacroManager.Step(command, "/home");
        steps.add(step);
        ((MacroManager)instance).macros.add(macro);
        saveImpl(instance);
        return (MacroManager.Macro)(macro);
        }

    public void delete(MacroManager.Macro macro) {
        deleteImpl(this, macro);
    }

    public boolean running(MacroManager.Macro macro) {
        return runningImpl(this, macro);
    }

    public String status() {
        return (String)statusImpl(this);
    }

    public void key(Minecraft minecraft, int key, int action, boolean shift, boolean ctrl, boolean alt) {
        keyImpl(this, minecraft, key, action, shift, ctrl, alt);
    }

    public void start(MacroManager.Macro macro, boolean repeat) {
        startImpl(this, macro, repeat);
    }

    public void stop(MacroManager.Macro macro) {
        stopImpl(this, macro);
    }

    public void tick(Minecraft minecraft) {
        tickImpl(this, minecraft);
    }

    public void save() {
        saveImpl(this);
    }

    private void load() {
        loadImpl(this);
    }

    private static boolean lmb_stop_0(MacroManager.Macro macro_arg, MacroManager.Run run_arg) {
        Object macro = macro_arg;
        Object run = run_arg;
        MacroManager.Macro macro2 = ((MacroManager.Run)run).macro;
        return macro2 == macro;
        }

    private static Predicate<MacroManager.Run> matchingRunPredicate(MacroManager.Macro macro) {
        return makeReturn571(macro);
    }

    public static void deleteImpl(Object instance, Object macro) {
        stopImpl(instance, macro);
        ((MacroManager)instance).macros.remove(macro);
        saveImpl(instance);
    }

    public static void keyImpl(Object instance, Object minecraft, int i, int action, boolean shift, boolean ctrl, boolean alt) {
        Object obj = instance;
        int i2 = i;
        int i3 = action;
        boolean flag = shift;
        boolean flag2 = ctrl;
        boolean flag3 = alt;
        if (((Minecraft)minecraft).player != null && ((Minecraft)minecraft).gui.screen() == null && action != -1) {
            int obj2 = -1;

            for (Object obj3 : ((MacroManager)instance).macros) {
                MacroManager.Macro obj4 = (MacroManager.Macro)obj3;
                if (obj4.enabled && obj4.key == i2 && (!obj4.shift || flag) && (!obj4.ctrl || flag2) && (!obj4.alt || flag3)) {
                    int modifierCountResult = MacroManager.Macro.modifierCountImpl(obj4);
                    obj2 = Math.max(obj2, modifierCountResult);
                }
            }

            for (Object obj5 : ((MacroManager)instance).macros) {
                MacroManager.Macro obj6 = (MacroManager.Macro)obj5;
                if (obj6.enabled && obj6.key == i2) {
                    if (i3 == 0) {
                        MacroManager.Mode mode = obj6.mode;
                        MacroManager.Mode hold = MacroManager.Mode.HOLD;
                        if (mode == hold) {
                            stopImpl(obj, obj6);
                        }
                    } else if ((!obj6.shift || flag)
                        && (!obj6.ctrl || flag2)
                        && (!obj6.alt || flag3)
                        && MacroManager.Macro.modifierCountImpl(obj6) == obj2) {
                        int obj7 = obj6.mode.ordinal();
                        switch (obj7) {
                            case 0:
                                startImpl(obj, obj6, false);
                                break;
                            case 1:
                                if (!runningImpl(obj, obj6)) {
                                    startImpl(obj, obj6, true);
                                }
                                break;
                            case 2:
                                if (runningImpl(obj, obj6)) {
                                    stopImpl(obj, obj6);
                                } else {
                                    startImpl(obj, obj6, true);
                                }
                        }
                    }
                }
            }
        }
    }

    public static void loadImpl(Object instance) {
        Object obj = instance;
        Path configFile = ((MacroManager)instance).configFile;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (Files.isRegularFile(configFile, linkOptionArr)) {
            try {
                Path configFile2 = ((MacroManager)obj).configFile;
                Charset utf8 = StandardCharsets.UTF_8;

                for (Object obj2 : JsonParser.parseString(Files.readString(configFile2, utf8)).getAsJsonObject().getAsJsonArray("macros")) {
                    JsonObject obj3 = ((JsonElement)obj2).getAsJsonObject();
                    MacroManager.Macro macro2 = new MacroManager.Macro();
                    String asString = obj3.get("name").getAsString();
                    macro2.name = asString;
                    boolean asBoolean = obj3.get("enabled").getAsBoolean();
                    macro2.enabled = asBoolean;
                    int key = KeybindNames.normalizeBind(obj3.get("key").getAsInt());
                    macro2.key = key;
                    boolean shift;
                    if (obj3.has("shift") && obj3.get("shift").getAsBoolean()) {
                        shift = true;
                    } else {
                        shift = false;
                    }

                    macro2.shift = shift;
                    boolean ctrl;
                    if (obj3.has("ctrl") && obj3.get("ctrl").getAsBoolean()) {
                        ctrl = true;
                    } else {
                        ctrl = false;
                    }

                    macro2.ctrl = ctrl;
                    boolean alt;
                    if (obj3.has("alt") && obj3.get("alt").getAsBoolean()) {
                        alt = true;
                    } else {
                        alt = false;
                    }

                    macro2.alt = alt;

                    try {
                        MacroManager.Mode mode = MacroManager.Mode.valueOf(obj3.get("mode").getAsString());
                        macro2.mode = mode;
                    } catch (RuntimeException runtimeException2) {
                    }

                    for (Object obj4 : obj3.getAsJsonArray("steps")) {
                        JsonObject asJsonObject = ((JsonElement)obj4).getAsJsonObject();

                        try {
                            List steps = macro2.steps;
                            MacroManager.StepType stepType = MacroManager.StepType.valueOf(asJsonObject.get("type").getAsString());
                            String asString2 = asJsonObject.get("value").getAsString();
                            MacroManager.Step step = new MacroManager.Step(stepType, asString2);
                            steps.add(step);
                        } catch (RuntimeException runtimeException) {
                        }
                    }

                    ((MacroManager)obj).macros.add(macro2);
                }
            } catch (Throwable failure3) {
                if (!(failure3 instanceof Exception ex)) {
                    throw Exceptions.rethrow(failure3);
                }

                setStatusImpl(obj, "Не удалось прочитать макросы");
            }
        }

    }

    public static boolean runningImpl(Object instance, Object macro) {
        Object obj = macro;

        for (Object obj2 : ((MacroManager)instance).activeRuns) {
            MacroManager.Macro obj3 = ((MacroManager.Run)obj2).macro;
            if (obj3 == obj) {
                return true;
            }
        }

        return false;
    }

    public static void saveImpl(Object instance) {
        Object obj = instance;
        JsonArray jsonArray = new JsonArray();

        for (Object obj2 : ((MacroManager)instance).macros) {
            MacroManager.Macro obj3 = (MacroManager.Macro)obj2;
            JsonObject jsonObject2 = new JsonObject();
            String name = obj3.name;
            jsonObject2.addProperty("name", name);
            Boolean enabled = obj3.enabled;
            jsonObject2.addProperty("enabled", enabled);
            Integer key = obj3.key;
            jsonObject2.addProperty("key", key);
            Boolean shift = obj3.shift;
            jsonObject2.addProperty("shift", shift);
            Boolean ctrl = obj3.ctrl;
            jsonObject2.addProperty("ctrl", ctrl);
            Boolean alt = obj3.alt;
            jsonObject2.addProperty("alt", alt);
            String str = obj3.mode.name();
            jsonObject2.addProperty("mode", str);
            JsonArray jsonArray2 = new JsonArray();

            for (Object obj4 : obj3.steps) {
                MacroManager.Step obj5 = (MacroManager.Step)obj4;
                JsonObject jsonObject3 = new JsonObject();
                String str2 = obj5.type.name();
                jsonObject3.addProperty("type", str2);
                String str3 = obj5.value;
                jsonObject3.addProperty("value", str3);
                jsonArray2.add(jsonObject3);
            }

            jsonObject2.add("steps", jsonArray2);
            jsonArray.add(jsonObject2);
        }

        JsonObject jsonObject = new JsonObject();
        jsonObject.add("macros", jsonArray);

        try {
            Path parent = ((MacroManager)obj).configFile.getParent();
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(parent, fileAttributeArr);
            Path configFile = ((MacroManager)obj).configFile;
            String str4 = new GsonBuilder().setPrettyPrinting().create().toJson(jsonObject);
            Charset utf8 = StandardCharsets.UTF_8;
            OpenOption[] openOptionArr = new OpenOption[0];
            Files.writeString(configFile, str4, utf8, openOptionArr);
        } catch (Throwable failure) {
            if (!(failure instanceof Exception ex)) {
                throw Exceptions.rethrow(failure);
            }

            setStatusImpl(instance, "Не удалось сохранить макросы");
        }

    }

    public static Object secondsImpl(float f) {
        float obj = Math.round(f);
        int i = f != obj ? (!Float.isNaN(f) && !Float.isNaN(obj) ? Float.compare(f, obj) : -1) : 0;
        String str;
        if (i == 0) {
            str = Integer.toString(Math.round(f));
        } else {
            Locale root = Locale.ROOT;
            Object[] args = new Object[1];
            Float f2 = f;
            args[0] = f2;
            str = String.format(root, "%.1f", args).replace('.', ',');
        }

        return str;
    }

    public static void startImpl(Object instance, Object macro, boolean repeat) {
        stopImpl(instance, macro);
        if (((MacroManager.Macro)macro).steps.isEmpty()) {
            setStatusImpl(instance, "В макросе нет действий");
        } else {
            List activeRuns = ((MacroManager)instance).activeRuns;
            MacroManager.Run run = new MacroManager.Run((MacroManager.Macro)macro, repeat);
            activeRuns.add(run);
        }
    }

    public static Object statusImpl(Object instance) {
        long obj = System.currentTimeMillis();
        long statusSetAtMillis = ((MacroManager)instance).statusSetAtMillis;
        int i = Long.compare(obj - statusSetAtMillis, 2500L);
        String str;
        if (i < 0) {
            str = ((MacroManager)instance).statusMessage;
        } else {
            str = "";
        }

        return str;
    }

    public static void stopImpl(Object instance, Object macro) {
        List activeRuns = ((MacroManager)instance).activeRuns;
        Predicate pred = matchingRunPredicate((MacroManager.Macro)macro);
        activeRuns.removeIf(pred);
    }

    public static void tickImpl(Object instance, Object minecraft) {
        Object obj = instance;
        Object obj2 = minecraft;
        if (!((MacroManager)instance).activeRuns.isEmpty()) {
            if (((Minecraft)minecraft).player != null && ((Minecraft)minecraft).getConnection() != null) {
                long obj3 = System.currentTimeMillis();
                List activeRuns = ((MacroManager)instance).activeRuns;

                for (Object obj4 : new ArrayList(activeRuns)) {
                    MacroManager.Run obj5 = (MacroManager.Run)obj4;
                    int i = 32;

                    while (true) {
                        long resumeAtMillis = obj5.resumeAtMillis;
                        if (Long.compare(obj3, resumeAtMillis) < 0) {
                            break;
                        }

                        int obj6 = i--;
                        if (obj6 <= 0) {
                            break;
                        }

                        int stepIndex = obj5.stepIndex;
                        int i2 = obj5.macro.steps.size();
                        if (stepIndex >= i2) {
                            if (obj5.repeat && !obj5.macro.steps.isEmpty()) {
                                obj5.stepIndex = 0;
                                long resumeAtMillis2 = obj5.resumeAtMillis;
                                long l = obj3 + 50L;
                                long resumeAtMillis3 = Math.max(resumeAtMillis2, l);
                                obj5.resumeAtMillis = resumeAtMillis3;
                            } else {
                                ((MacroManager)obj).activeRuns.remove(obj5);
                            }
                            break;
                        }

                        List steps = obj5.macro.steps;
                        int stepIndex2 = obj5.stepIndex;
                        int stepIndex3 = stepIndex2 + 1;
                        obj5.stepIndex = stepIndex3;
                        Object obj7 = steps.get(stepIndex2);
                        MacroManager.Step step = (MacroManager.Step)obj7;
                        MacroManager.StepType type = step.type;
                        MacroManager.StepType wait = MacroManager.StepType.WAIT;
                        if (type == wait) {
                            long obj8 = Math.round(MacroManager.Step.secondsImpl(step) * 1000.0F);
                            long resumeAtMillis4 = obj3 + obj8;
                            obj5.resumeAtMillis = resumeAtMillis4;
                            break;
                        }

                        ClientCommandManager.executeMacroStepImpl(obj, obj2, step);
                    }
                }

                return;
            }

            ((MacroManager)instance).activeRuns.clear();
        }
    }

    public static void setStatusImpl(Object instance, Object message) {
        ((MacroManager)instance).statusMessage = (String)message;
        long statusSetAtMillis = System.currentTimeMillis();
        ((MacroManager)instance).statusSetAtMillis = statusSetAtMillis;
    }

    public static Predicate<MacroManager.Run> makeReturn571(MacroManager.Macro macro2) {
        return (_p0) -> MacroManager.readValue25(macro2, (MacroManager.Run)_p0);
    }

    public static boolean readValue25(MacroManager.Macro macro2, MacroManager.Run run) {
        return lmb_stop_0(macro2, run);
    }

    static {
        MacroManager instance = new MacroManager();
        INSTANCE = instance;
    }

    public static final class Macro {
        public String name = "Новый макрос";
        public boolean enabled = true;
        public boolean shift;
        public boolean ctrl;
        public boolean alt;
        public int key = -1;
        public MacroManager.Mode mode = MacroManager.Mode.PRESS;
        public final List steps;

        public Macro() {
            this.steps = new ArrayList();
        }

        public List bindParts() {
            Object instance = this;
            ArrayList list = new ArrayList();
            if (((MacroManager.Macro)instance).key < 0) {
                return (List)(list);
            }

            if (((MacroManager.Macro)instance).ctrl) {
                list.add("CTRL");
            }

            if (((MacroManager.Macro)instance).alt) {
                list.add("ALT");
            }

            if (((MacroManager.Macro)instance).shift) {
                list.add("SHIFT");
            }

            String obj = KeybindNames.bind(((MacroManager.Macro)instance).key);
            Locale root = Locale.ROOT;
            String str = obj.toUpperCase(root);
            list.add(str);
            return (List)(list);
                }

        public String summary() {
            return (String)summaryImpl(this);
        }

        public static Object summaryImpl(Object instance) {
            if (((MacroManager.Macro)instance).steps.isEmpty()) {
                return "нет действий";
            }

            StringBuilder stringBuilder = new StringBuilder();

            for (Object obj : ((MacroManager.Macro)instance).steps) {
                MacroManager.Step obj2 = (MacroManager.Step)obj;
                if (!stringBuilder.isEmpty()) {
                    stringBuilder.append(" → ");
                }

                Object summaryResult = MacroManager.Step.summaryImpl(obj2);
                stringBuilder.append((String)summaryResult);
            }

            return stringBuilder.toString();
        }

        public static int modifierCountImpl(Object instance) {
            boolean shift = ((MacroManager.Macro)instance).shift;
            byte b;
            if (shift) {
                b = 1;
            } else {
                b = 0;
            }

            boolean ctrl = ((MacroManager.Macro)instance).ctrl;
            byte b2;
            if (ctrl) {
                b2 = 1;
            } else {
                b2 = 0;
            }

            int obj = b + b2;
            boolean alt = ((MacroManager.Macro)instance).alt;
            byte b3;
            if (alt) {
                b3 = 1;
            } else {
                b3 = 0;
            }

            return obj + b3;
        }
    }

    public enum Mode {
        PRESS("Нажатие"),
        HOLD("Удержание"),
        REPEAT("Повтор");

        public final String label;

        Mode(String str) {
            this.label = str;
        }

        public static Object resolveObject155(Object obj) {
            Enum obj2 = Enum.valueOf(MacroManager.Mode.class, (String)obj);
            return (MacroManager.Mode)obj2;
        }

        public static Object resolveObject498() {
            return (MacroManager.Mode[])values().clone();
        }

        public static Object resolveObject66() {
            MacroManager.Mode[] obj = new MacroManager.Mode[3];
            MacroManager.Mode press = PRESS;
            obj[0] = press;
            MacroManager.Mode hold = HOLD;
            obj[1] = hold;
            MacroManager.Mode repeat = REPEAT;
            obj[2] = repeat;
            return obj;
        }
    }

    public static final class Run {
        public final MacroManager.Macro macro;
        public final boolean repeat;
        public int stepIndex;
        public long resumeAtMillis;

        public Run(MacroManager.Macro macro, boolean repeat) {
            this.macro = macro;
            this.repeat = repeat;
        }
    }

    public static final class Step {
        public MacroManager.StepType type;
        public String value;

        public Step(MacroManager.StepType type, String value) {
            this.type = type;
            this.value = value;
        }

        public MacroManager.Step copy() {
            return (MacroManager.Step)copyImpl(this);
        }

        public float seconds() {
            return secondsImpl(this);
        }

        public String summary() {
            return (String)summaryImpl(this);
        }

        public static Object copyImpl(Object instance) {
            MacroManager.StepType type = ((MacroManager.Step)instance).type;
            String str = ((MacroManager.Step)instance).value;
            return new MacroManager.Step(type, str);
        }

        public static float secondsImpl(Object instance) {
            Object obj = instance;

            try {
                float obj2 = Float.parseFloat(((MacroManager.Step)obj).value.replace(',', '.').strip());
                float f = Math.min(600.0F, obj2);
                return Math.max(0.05F, f);
            } catch (NumberFormatException failure) {
                return 1.0F;
            }

        }

        public static Object summaryImpl(Object instance) {
            int obj = ((MacroManager.Step)instance).type.ordinal();

            return switch (obj) {
                case 0 -> ((MacroManager.Step)instance).value.strip();
                case 1 -> {
                    String obj2 = MacroManager.seconds(secondsImpl(instance));
                    yield ("ждать " + obj2 + " с");
                }
                case 2 -> {
                    String obj3 = ((MacroManager.Step)instance).value.strip();
                    yield ("«" + obj3 + "»");
                }
                case 3 -> {
                    String obj4 = ((MacroManager.Step)instance).value.strip();
                    yield ("слот " + obj4);
                }
                case 4 -> ((MacroManager.Step)instance).value.strip();
                default -> {
                    throw Exceptions.rethrow(new MatchException((String)null, (Throwable)null));
                }
            };

        }
    }

    public enum StepType {
        COMMAND("Команда", "Команда", "terminal", -9586689, "/home"),
        WAIT("Ждать", "Задержка", "clock", -11413, "1.0"),
        MESSAGE("Сообщение", "Сообщение", "chat", -3697942, "привет"),
        SLOT("Слот", "Свап слота", "grid", -9508952, "1"),
        CLICK("Клик", "Клик", "target", -19129, "ЛКМ");

        public final String label;
        public final String menuLabel;
        public final String icon;
        public final String defaultValue;
        public final int color;

        StepType(String str, String str2, String str3, int i, String str4) {
            this.label = str;
            this.menuLabel = str2;
            this.icon = str3;
            this.color = i;
            this.defaultValue = str4;
        }

        public static Object resolveObject241(Object obj) {
            Enum obj2 = Enum.valueOf(MacroManager.StepType.class, (String)obj);
            return (MacroManager.StepType)obj2;
        }

        public static Object resolveObject401() {
            return (MacroManager.StepType[])values().clone();
        }

        public static Object resolveObject511() {
            MacroManager.StepType[] obj = new MacroManager.StepType[5];
            MacroManager.StepType command = COMMAND;
            obj[0] = command;
            MacroManager.StepType wait = WAIT;
            obj[1] = wait;
            MacroManager.StepType message = MESSAGE;
            obj[2] = message;
            MacroManager.StepType slot = SLOT;
            obj[3] = slot;
            MacroManager.StepType click = CLICK;
            obj[4] = click;
            return obj;
        }
    }
}
