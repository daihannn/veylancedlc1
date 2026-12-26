package ru.veylance.client.script;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.misc.ScriptModule;
import ru.veylance.client.module.misc.UnhookModule;

import com.mojang.logging.LogUtils;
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
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;
import org.lwjgl.sdl.SDLClipboard;
import org.slf4j.Logger;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class ScriptRepository {
    private static final Logger LOGGER;
    public static final ScriptRepository INSTANCE;
    private static final Object state126;
    private final Path scriptDirectory;
    private final Path enabledFile;
    private final Set enabledScripts;
    private final Deque logLines;
    private List cachedScripts;
    private long stamp92;
    private long stamp93;

    private ScriptRepository() {
        String[] obj = new String[0];
        this.scriptDirectory = ClientPaths.resolvePath("veylance-scripts", obj);
        this.enabledFile = this.scriptDirectory.resolve(".enabled");
        this.enabledScripts = new HashSet();
        this.logLines = new ArrayDeque();
        List cachedScripts = List.of();
        this.cachedScripts = cachedScripts;

        try {
            Path enabledFile = this.enabledFile;
            LinkOption[] linkOptionArr = new LinkOption[0];
            if (Files.isRegularFile(enabledFile, linkOptionArr)) {
                Set enabledScripts = this.enabledScripts;
                Path enabledFile2 = this.enabledFile;
                Charset utf8 = StandardCharsets.UTF_8;
                List list = Files.readAllLines(enabledFile2, utf8);
                enabledScripts.addAll(list);
            }
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }

            LOGGER.warn("Unable to read enabled scripts", ioEx);
        }

    }

    public Path directory() {
        return (Path)directoryImpl(this);
    }

    public List scripts() {
        return (List)scriptsImpl(this);
    }

    public boolean enabled(ScriptRepository.Script script) {
        return enabledImpl(this, script);
    }

    public void toggle(ScriptRepository.Script script) {
        toggleImpl(this, script);
    }

    public void setEnabled(String str, boolean flag) {
        setEnabledImpl(this, str, flag);
    }

    public void process81() {
        execStep151(this);
    }

    public void reload(ScriptRepository.Script script) {
        reloadImpl(this, script);
    }

    public boolean delete(ScriptRepository.Script script) {
        return deleteImpl(this, script);
    }

    public String importText(String var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = instance;
        Object obj3 = obj;
        if (obj != null && !((String)obj).isBlank()) {
            long obj4 = System.currentTimeMillis() % 100000L;
            String str = ("script-" + obj4 + ".lua");

            for (Object obj5 : ((String)obj).lines().limit(20L).toList()) {
                String obj6 = ((String)obj5).strip().replaceFirst("^(--|//)\\s*", "");
                if (obj6.startsWith("@name")) {
                    String obj7 = obj6.substring(5).strip().replaceAll("[^\\p{L}\\p{N}._ -]", "");
                    Locale root = Locale.ROOT;
                    if (obj7.toLowerCase(root).matches(".+\\.(lua|js)")) {
                        str = obj7;
                    }
                }
            }

            try {
                Path obj8 = ((Path)directoryImpl(obj2)).resolve(str);
                Charset utf8 = StandardCharsets.UTF_8;
                OpenOption[] openOptionArr = new OpenOption[0];
                Files.writeString(obj8, (CharSequence)obj3, utf8, openOptionArr);
                ((ScriptRepository)obj2).stamp92 = 0L;
                String str2 = ("Загружен " + str);
                execStep515(obj2, str2, true);
                return (String)(str);
            } catch (Throwable failure) {
                if (failure instanceof IOException ioEx) {
                    return (String)("");
                } else {
                    throw Exceptions.rethrow(failure);
                }
            }
        } else {
            return (String)("");
        }

        }

    public String create() {
        Object instance = this;
        Object obj = instance;
        int i = 1;

        while (true) {
            Object directoryResult = directoryImpl(obj);
            String str = ("script-" + i + ".lua");
            Path path = ((Path)directoryResult).resolve(str);
            LinkOption[] linkOptionArr = new LinkOption[0];
            if (!Files.exists(path, linkOptionArr)) {
                String obj2 = ("script-" + i + ".lua");
                CharSequence[] charSequenceArr = new CharSequence[26];
                String str2 = ("-- @name " + obj2);
                charSequenceArr[0] = str2;
                charSequenceArr[1] = "-- @version 1.0";
                charSequenceArr[2] = "-- @author you";
                charSequenceArr[3] = "-- @description Что делает скрипт";
                charSequenceArr[4] = "-- @module Мой модуль";
                charSequenceArr[5] = "-- @setting toggle notify \"Уведомления\" true";
                charSequenceArr[6] = "-- @setting slider range \"Дистанция\" 1 6 3 блоков";
                charSequenceArr[7] = "-- @setting mode style \"Стиль\" Мягкий|Жёсткий Мягкий";
                charSequenceArr[8] = "";
                charSequenceArr[9] = "-- Вызывается при включении модуля";
                charSequenceArr[10] = "function onEnable()";
                charSequenceArr[11] = "    print(\"включён\")";
                charSequenceArr[12] = "end";
                charSequenceArr[13] = "";
                charSequenceArr[14] = "-- Каждый игровой тик (20 раз в секунду)";
                charSequenceArr[15] = "function onTick()";
                charSequenceArr[16] = "end";
                charSequenceArr[17] = "";
                charSequenceArr[18] = "-- Сообщение в чате";
                charSequenceArr[19] = "function onChat(message)";
                charSequenceArr[20] = "end";
                charSequenceArr[21] = "";
                charSequenceArr[22] = "-- Вызывается при выключении модуля";
                charSequenceArr[23] = "function onDisable()";
                charSequenceArr[24] = "end";
                charSequenceArr[25] = "";
                String str3 = String.join("\n", charSequenceArr);

                try {
                    Path obj3 = ((Path)directoryImpl(obj)).resolve(obj2);
                    Charset utf8 = StandardCharsets.UTF_8;
                    OpenOption[] openOptionArr = new OpenOption[0];
                    Files.writeString(obj3, str3, utf8, openOptionArr);
                    ((ScriptRepository)obj).stamp92 = 0L;
                    String str4 = ("Создан " + obj2);
                    execStep515(obj, str4, true);
                    return (String)(obj2);
                } catch (Throwable failure) {
                    if (failure instanceof IOException ioEx) {
                        return (String)("");
                    } else {
                        throw Exceptions.rethrow(failure);
                    }
                }
            }

            i++;
        }

        }

    public boolean save(String str, String str2) {
        return saveImpl(this, str, str2);
    }

    public boolean copySource(String var1_arg, String var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        Object obj3 = instance;
        Object obj4 = obj;
        Object obj5 = obj2;

        try {
            if (obj5 == null) {
                Path obj6 = ((Path)directoryImpl(obj3)).resolve((String)obj4);
                Charset utf8 = StandardCharsets.UTF_8;
                obj5 = Files.readString(obj6, utf8);
            }

            return SDLClipboard.SDL_SetClipboardText((CharSequence)obj5);
        } catch (Throwable failure) {
            if (failure instanceof IOException ioEx) {
                LOGGER.warn("Unable to copy script {}", obj, ioEx);
                return false;
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

        }

    public void log(String str, boolean flag) {
        execStep515(this, str, flag);
    }

    public List log() {
        Object obj = this;
        return (List)(List.copyOf(((ScriptRepository)obj).logLines));
        }

    public void clearLog() {
        Object instance = this;
        ((ScriptRepository)instance).logLines.clear();
        }

    public static boolean deleteImpl(Object instance, Object obj) {
        Object obj2 = instance;
        Object obj3 = obj;

        try {
            Path obj4 = ((ScriptRepository)obj2).scriptDirectory.resolve(".deleted");
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(obj4, fileAttributeArr);
            LuaScriptRuntime instance2 = LuaScriptRuntime.INSTANCE;
            Object fileResult = ScriptRepository.Script.fileImpl(obj3);
            LuaScriptRuntime.stopImpl(instance2, fileResult, true);
            Path scriptDirectory = ((ScriptRepository)obj2).scriptDirectory;
            Object fileResult2 = ScriptRepository.Script.fileImpl(obj3);
            Path path = scriptDirectory.resolve((String)fileResult2);
            long l = System.currentTimeMillis();
            Object fileResult3 = ScriptRepository.Script.fileImpl(obj3);
            String str = (l + "-" + fileResult3);
            Path path2 = obj4.resolve(str);
            CopyOption[] copyOptionArr = new CopyOption[1];
            StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
            copyOptionArr[0] = replaceExisting;
            Files.move(path, path2, copyOptionArr);
            Set enabledScripts = ((ScriptRepository)obj2).enabledScripts;
            Object fileResult4 = ScriptRepository.Script.fileImpl(obj3);
            enabledScripts.remove(fileResult4);
            execStep24(obj2);
            ((ScriptRepository)obj2).stamp92 = 0L;
            Object fileResult5 = ScriptRepository.Script.fileImpl(obj3);
            String str2 = ("Удалён " + fileResult5);
            execStep515(obj2, str2, false);
            return true;
        } catch (Throwable failure) {
            if (failure instanceof IOException ioEx) {
                Object fileResult6 = ScriptRepository.Script.fileImpl(obj);
                String str3 = ("Не удалось удалить " + fileResult6);
                execStep515(instance, str3, false);
                return false;
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static Object directoryImpl(Object instance) {
        Object obj = instance;

        try {
            Path scriptDirectory = ((ScriptRepository)obj).scriptDirectory;
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(scriptDirectory, fileAttributeArr);
        } catch (Throwable failure) {
            if (!(failure instanceof IOException fileAttributeArr)) {
                throw Exceptions.rethrow(failure);
            }
        }

        return ((ScriptRepository)instance).scriptDirectory;

    }

    public static boolean enabledImpl(Object instance, Object obj) {
        Set enabledScripts = ((ScriptRepository)instance).enabledScripts;
        Object fileResult = ScriptRepository.Script.fileImpl(obj);
        return enabledScripts.contains(fileResult);
    }

    public static void execStep515(Object obj, Object obj2, boolean flag) {
        Object obj3 = obj;
        Deque logLines = ((ScriptRepository)obj).logLines;
        LocalTime localTime = LocalTime.now();
        Object obj4 = state126;
        String str = localTime.format((DateTimeFormatter)obj4);
        ScriptRepository.LogLine logLine = new ScriptRepository.LogLine(str, (String)obj2, flag);
        logLines.addFirst(logLine);

        while (((ScriptRepository)obj3).logLines.size() > 40) {
            ((ScriptRepository)obj3).logLines.removeLast();
        }
    }

    public static void reloadImpl(Object instance, Object obj) {
        ((ScriptRepository)instance).stamp92 = 0L;
        Object fileResult = ScriptRepository.Script.fileImpl(obj);
        String str = ("Перезагружен " + fileResult);
        execStep515(instance, str, true);
        LuaScriptRuntime instance2 = LuaScriptRuntime.INSTANCE;
        Object fileResult2 = ScriptRepository.Script.fileImpl(obj);
        LuaScriptRuntime.reloadImpl(instance2, fileResult2);
    }

    public static boolean saveImpl(Object instance, Object obj, Object obj2) {
        Object obj3 = instance;
        Object obj4 = obj;
        Object obj5 = obj2;

        try {
            Path obj6 = ((Path)directoryImpl(obj3)).resolve((String)obj4);
            Charset utf8 = StandardCharsets.UTF_8;
            OpenOption[] openOptionArr = new OpenOption[0];
            Files.writeString(obj6, (CharSequence)obj5, utf8, openOptionArr);
            ((ScriptRepository)obj3).stamp92 = 0L;
            String str = ("Сохранён " + obj4);
            execStep515(obj3, str, true);
            LuaScriptRuntime.reloadImpl(LuaScriptRuntime.INSTANCE, obj4);
            return true;
        } catch (Throwable failure) {
            if (failure instanceof IOException ioEx) {
                String obj7 = ("Не удалось сохранить " + obj);
                execStep515(instance, obj7, false);
                return false;
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static Object scriptsImpl(Object instance) {
        long obj = System.nanoTime();
        long l = ((ScriptRepository)instance).stamp92;
        if (Long.compare(obj - l, 500000000L) > 0) {
            ((ScriptRepository)instance).stamp92 = obj;
            Object cachedScripts = resolveObject12(instance);
            ((ScriptRepository)instance).cachedScripts = (List)cachedScripts;
        }

        return ((ScriptRepository)instance).cachedScripts;
    }

    public static void setEnabledImpl(Object instance, Object obj, boolean flag) {
        boolean obj2 = flag;
        boolean flag2;
        if (obj2) {
            flag2 = ((ScriptRepository)instance).enabledScripts.add(obj);
        } else {
            flag2 = ((ScriptRepository)instance).enabledScripts.remove(obj);
        }

        if (flag2) {
            String obj3;
            if (obj2) {
                obj3 = "Включён ";
            } else {
                obj3 = "Выключен ";
            }

            String obj4 = ("" + obj3 + obj);
            execStep515(instance, obj4, flag);
            execStep24(instance);
        }
    }

    public static void toggleImpl(Object instance, Object obj) {
        ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
        String str = ScriptModule.id((String)ScriptRepository.Script.fileImpl(obj));
        ClientModule byId = instance2.getById(str);
        if (byId != null) {
            byId.toggle();
        } else {
            Object fileResult = ScriptRepository.Script.fileImpl(obj);
            boolean enabledResult = enabledImpl(instance, obj);
            boolean flag = !enabledResult;
            setEnabledImpl(instance, fileResult, flag);
        }
    }

    public static void execStep151(Object obj) {
        Object obj2 = obj;
        if (!UnhookModule.check149()) {
            long obj3 = System.nanoTime();
            long l = ((ScriptRepository)obj).stamp93;
            if (Long.compare(obj3 - l, 2000000000L) >= 0) {
                ((ScriptRepository)obj).stamp93 = obj3;
                ModuleRegistry instance = ModuleRegistry.INSTANCE;
                HashSet set = new HashSet();

                for (Object obj4 : (List)scriptsImpl(obj)) {
                    ScriptRepository.Script obj5 = (ScriptRepository.Script)obj4;
                    String str = ScriptModule.id((String)ScriptRepository.Script.fileImpl(obj5));
                    set.add(str);
                    ClientModule byId = instance.getById(str);
                    boolean empty = ((String)ScriptRepository.Script.moduleImpl(obj5)).isEmpty();
                    Object obj6;
                    if (empty) {
                        obj6 = ((String)ScriptRepository.Script.fileImpl(obj5)).replaceFirst("[.](lua|js)$", "");
                    } else {
                        obj6 = ScriptRepository.Script.moduleImpl(obj5);
                    }

                    boolean obj7 = byId instanceof ScriptModule;
                    if (obj7) {
                        ScriptModule obj8 = (ScriptModule)byId;
                        Object settingsResult = ScriptRepository.Script.settingsImpl(obj5);
                        if (!ScriptModule.matchesImpl(obj8, obj6, settingsResult)) {
                            boolean enabled = obj8.isEnabled();
                            instance.unregister(str);
                            Object fileResult = ScriptRepository.Script.fileImpl(obj5);
                            Object settingsResult2 = ScriptRepository.Script.settingsImpl(obj5);
                            ScriptModule scriptModule = new ScriptModule((String)fileResult, (String)obj6, (List)settingsResult2);
                            instance.register(scriptModule);
                            ClientModule byId2 = instance.getById(str);
                            if (byId2 != null && enabled && !byId2.isEnabled()) {
                                byId2.setEnabled(true);
                            }
                            continue;
                        }
                    }

                    if (byId == null) {
                        Object fileResult2 = ScriptRepository.Script.fileImpl(obj5);
                        Object settingsResult3 = ScriptRepository.Script.settingsImpl(obj5);
                        ScriptModule scriptModule2 = new ScriptModule((String)fileResult2, (String)obj6, (List)settingsResult3);
                        instance.register(scriptModule2);
                        ClientModule byId3 = instance.getById(str);
                        if (byId3 != null && enabledImpl(obj2, obj5) && !byId3.isEnabled()) {
                            byId3.setEnabled(true);
                        }
                    }
                }

                for (Object obj9 : List.copyOf(instance.getModules())) {
                    ClientModule obj10 = (ClientModule)obj9;
                    boolean flag = obj10 instanceof ScriptModule;
                    if (flag) {
                        String id = obj10.getId();
                        if (!set.contains(id)) {
                            String id2 = obj10.getId();
                            instance.unregister(id2);
                        }
                    }
                }

                return;
            }
        }
    }

    public static Object resolveObject12(Object obj) {
        Object obj2 = obj;
        ArrayList list2 = new ArrayList();
        Path scriptDirectory = ((ScriptRepository)obj).scriptDirectory;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (!Files.isDirectory(scriptDirectory, linkOptionArr)) {
            return list2;
        }

        try (Stream stream = Files.list(((ScriptRepository)obj2).scriptDirectory)) {
            for (Object obj3 : stream.sorted().toList()) {
                Path obj4 = (Path)obj3;
                String str = obj4.getFileName().toString();
                Locale root = Locale.ROOT;
                String str2 = str.toLowerCase(root);
                LinkOption[] linkOptionArr2 = new LinkOption[0];
                if (Files.isRegularFile(obj4, linkOptionArr2) && (str2.endsWith(".lua") || str2.endsWith(".js"))) {
                    Object obj5 = resolveObject231(obj4);
                    list2.add(obj5);
                }
            }
        } catch (Throwable failure3) {
            if (!(failure3 instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure3);
            }

            LOGGER.warn("Unable to list scripts", ioEx);
        }

        return list2;


    }

    public static void execStep24(Object obj) {
        Object obj2 = obj;

        try {
            Path scriptDirectory = ((ScriptRepository)obj2).scriptDirectory;
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(scriptDirectory, fileAttributeArr);
            Path enabledFile = ((ScriptRepository)obj2).enabledFile;
            Set enabledScripts = ((ScriptRepository)obj2).enabledScripts;
            Charset utf8 = StandardCharsets.UTF_8;
            OpenOption[] openOptionArr = new OpenOption[0];
            Files.write(enabledFile, enabledScripts, utf8, openOptionArr);
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }

            LOGGER.warn("Unable to save enabled scripts", ioEx);
        }

    }

    public static Object resolveObject231(Object obj) {
        Object obj2 = obj;

        List list;
        try {
            if (Long.compare(Files.size((Path)obj2), 256000L) > 0) {
                list = List.of("-- файл слишком большой для просмотра");
            } else {
                Charset utf8 = StandardCharsets.UTF_8;
                list = Files.readAllLines((Path)obj2, utf8);
            }
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }

            list = List.of("-- не удалось прочитать файл");
        }

        String obj3 = "";
        String str = "";
        String str2 = "";
        String str3 = "";
        ArrayList list2 = new ArrayList();
        int i = list.size();
        int i2 = Math.min(60, i);

        for (Object obj4 : list.subList(0, i2)) {
            String obj5 = ((String)obj4).strip().replaceFirst("^(--|//)\\s*", "");
            if (obj5.startsWith("@version")) {
                obj3 = obj5.substring(8).strip();
            } else if (obj5.startsWith("@author")) {
                str = obj5.substring(7).strip();
            } else if (obj5.startsWith("@description")) {
                str2 = obj5.substring(12).strip();
            } else if (obj5.startsWith("@module")) {
                str3 = obj5.substring(7).strip();
            } else if (obj5.startsWith("@setting")) {
                String obj6 = obj5.substring(8).strip();
                list2.add(obj6);
            }
        }

        String obj7 = ((Path)obj).getFileName().toString();
        List list3 = List.copyOf(list);
        List list4 = List.copyOf(list2);
        return new ScriptRepository.Script(obj7, obj3, str, str2, list3, str3, list4);

    }

    static {
        Logger logger = LogUtils.getLogger();
        LOGGER = logger;
        ScriptRepository instance = new ScriptRepository();
        INSTANCE = instance;
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        state126 = dateTimeFormatter;
    }

    public record LogLine(String time, String text, boolean good) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public String time() {
            return (String)timeImpl(this);
        }

        public String text() {
            return (String)textImpl(this);
        }

        public boolean good() {
            Object instance = this;
            return ((ScriptRepository.LogLine)instance).good;
                }

        private static String buildText18(ScriptRepository.LogLine logLine) {
            return RecordSupport.toString(logLine, ScriptRepository.LogLine.class, "time;text;good", "1:time\n1:text\n1:good");
        }

        private static int calcNum267(ScriptRepository.LogLine logLine) {
            return RecordSupport.hashCode(logLine, ScriptRepository.LogLine.class, "time;text;good", "1:time\n1:text\n1:good");
        }

        private static boolean evalCheck541(ScriptRepository.LogLine logLine, Object obj) {
            return RecordSupport.equals(logLine, obj, ScriptRepository.LogLine.class, "time;text;good", "1:time\n1:text\n1:good");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck541((ScriptRepository.LogLine)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum267((ScriptRepository.LogLine)instance);
        }

        public static Object textImpl(Object instance) {
            return ((ScriptRepository.LogLine)instance).text;
        }

        public static Object timeImpl(Object instance) {
            return ((ScriptRepository.LogLine)instance).time;
        }

        public static Object toStringImpl(Object instance) {
            return buildText18((ScriptRepository.LogLine)instance);
        }
    }

    public record Script(String file, String version, String author, String description, List<String> lines, String module, List<String> settings) {
        public String language() {
            Object instance = this;
            String file = ((ScriptRepository.Script)instance).file;
            Locale root = Locale.ROOT;
            boolean flag = file.toLowerCase(root).endsWith(".js");
            String str;
            if (flag) {
                str = "js";
            } else {
                str = "lua";
            }

            return (String)(str);
                }

        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public String file() {
            return (String)fileImpl(this);
        }

        public String version() {
            return (String)versionImpl(this);
        }

        public String author() {
            Object instance = this;
            return (String)(((ScriptRepository.Script)instance).author);
                }

        public String description() {
            Object instance = this;
            return (String)(((ScriptRepository.Script)instance).description);
                }

        public List<String> lines() {
            return (List<String>)linesImpl(this);
        }

        public String module() {
            return (String)moduleImpl(this);
        }

        public List<String> settings() {
            return (List<String>)settingsImpl(this);
        }

        private static String buildText44(ScriptRepository.Script script) {
            return RecordSupport.toString(
                script,
                ScriptRepository.Script.class,
                "file;version;author;description;lines;module;settings",
                "1:file\n1:version\n1:author\n1:description\n1:lines\n1:module\n1:settings"
            );
        }

        private static int calcNum248(ScriptRepository.Script script) {
            return RecordSupport.hashCode(
                script,
                ScriptRepository.Script.class,
                "file;version;author;description;lines;module;settings",
                "1:file\n1:version\n1:author\n1:description\n1:lines\n1:module\n1:settings"
            );
        }

        private static boolean evalCheck515(ScriptRepository.Script script, Object obj) {
            return RecordSupport.equals(
                script,
                obj,
                ScriptRepository.Script.class,
                "file;version;author;description;lines;module;settings",
                "1:file\n1:version\n1:author\n1:description\n1:lines\n1:module\n1:settings"
            );
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck515((ScriptRepository.Script)instance, obj);
        }

        public static Object fileImpl(Object instance) {
            return ((ScriptRepository.Script)instance).file;
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum248((ScriptRepository.Script)instance);
        }

        public static Object linesImpl(Object instance) {
            return ((ScriptRepository.Script)instance).lines;
        }

        public static Object moduleImpl(Object instance) {
            return ((ScriptRepository.Script)instance).module;
        }

        public static Object settingsImpl(Object instance) {
            return ((ScriptRepository.Script)instance).settings;
        }

        public static Object toStringImpl(Object instance) {
            return buildText44((ScriptRepository.Script)instance);
        }

        public static Object versionImpl(Object instance) {
            return ((ScriptRepository.Script)instance).version;
        }
    }
}
