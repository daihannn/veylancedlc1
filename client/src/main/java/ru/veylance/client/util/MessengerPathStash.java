package ru.veylance.client.util;

import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.file.DirectoryStream;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MessengerPathStash {
    private static final Object state382;
    private static final String[] labelArray52;
    private static final Object state383;
    private static boolean enabled279;
    private static boolean enabled280;

    private MessengerPathStash() {
    }

    public static synchronized void hide() {
        hideImpl();
    }

    public static synchronized void reset28() {
        if (enabled279) {
            enabled279 = false;

            for (Object obj : (List)state383) {
                WindowsFileVisibility.reveal((Path)obj);
            }

            ((List)state383).clear();
        }
        }

    public static List targets() {
        return (List)targetsImpl();
    }

    private static boolean check175(Path path) {
        return runStep207(path);
    }

    private static Runnable resolveRunnable228() {
        return ((Runnable)(() -> { MessengerPathStash.reset28(); }));
    }

    private static Predicate<Path> resolvePredicate73() {
        return ((Predicate)((_p0) -> MessengerPathStash.readValue755((Path)_p0)));
    }

    private static Consumer<Path> resolveConsumer4(List list) {
        return makeReturn392(list);
    }

    public static void hideImpl() {
        if (!enabled279 && ClientSupport22.platformWindows()) {
            enabled279 = true;
            if (!enabled280) {
                Runtime runtime = Runtime.getRuntime();
                Runnable task = resolveRunnable228();
                Thread thread = new Thread(task, "veylance-messenger-restore");
                runtime.addShutdownHook(thread);
                enabled280 = true;
            }

            for (Object obj : (List)targetsImpl()) {
                Path obj2 = (Path)obj;
                if (WindowsFileVisibility.conceal(obj2)) {
                    ((List)state383).add(obj2);
                }
            }

            Object obj3 = state382;
            Integer i = ((List)state383).size();
            ((Logger)obj3).info("Messengers stashed: {} paths hidden", i);
        }
    }

    public static Object targetsImpl() {
        ArrayList obj = new ArrayList();

        for (Object obj2 : (List)resolveObject237()) {
            execStep822((Path)obj2, 1, obj);
        }

        for (Object obj3 : (List)resolveObject559()) {
            execStep822((Path)obj3, 3, obj);
        }

        return obj;
    }

    public static boolean runStep207(Object obj) {
        Path fileName = ((Path)obj).getFileName();
        return fileName != null && evalCheck318(fileName.toString());
    }

    public static Object resolveObject237() {
        ArrayList obj = new ArrayList();
        String str = System.getenv("LOCALAPPDATA");
        execStep629(obj, str);
        String str2 = System.getenv("APPDATA");
        execStep629(obj, str2);
        Object obj2 = resolveObject701("LOCALAPPDATA", "Programs");
        execStep629(obj, obj2);
        String str3 = System.getenv("ProgramFiles");
        execStep629(obj, str3);
        String str4 = System.getenv("ProgramFiles(x86)");
        execStep629(obj, str4);
        return obj;
    }

    public static boolean evalCheck318(Object obj) {
        if (obj != null && !((String)obj).isEmpty()) {
            Locale root = Locale.ROOT;
            String str = ((String)obj).toLowerCase(root);
            String[] strings = labelArray52;
            int length = Array.getLength(strings);

            for (int i = 0; i < length; i++) {
                Object obj2 = strings[i];
                if (str.contains((CharSequence)obj2)) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }

    }

    public static Object resolveObject559() {
        ArrayList obj = new ArrayList();
        Object obj2 = resolveObject701("USERPROFILE", "Desktop");
        execStep629(obj, obj2);
        Object obj3 = resolveObject701("PUBLIC", "Desktop");
        execStep629(obj, obj3);
        Object obj4 = resolveObject701("APPDATA", "Microsoft\\Windows\\Start Menu\\Programs");
        execStep629(obj, obj4);
        Object obj5 = resolveObject701("ProgramData", "Microsoft\\Windows\\Start Menu\\Programs");
        execStep629(obj, obj5);
        Object obj6 = resolveObject701("APPDATA", "Microsoft\\Internet Explorer\\Quick Launch\\User Pinned\\TaskBar");
        execStep629(obj, obj6);
        return obj;
    }

    public static void execStep822(Object obj, int i, Object obj2) {
        Object obj3 = obj;
        int i2 = i;
        Object obj4 = obj2;
        if (obj != null) {
            LinkOption[] obj5 = new LinkOption[0];
            if (Files.isDirectory((Path)obj, obj5)) {
                if (i <= 1) {
                    try (DirectoryStream directoryStream = Files.newDirectoryStream((Path)obj3)) {
                        for (Object obj6 : directoryStream) {
                            Path obj7 = (Path)obj6;
                            if (runStep207(obj7)) {
                                ((List)obj4).add(obj7);
                            }
                        }
                    } catch (Throwable failure3) {
                        if (!(failure3 instanceof RuntimeException) && !(failure3 instanceof IOException)) {
                            throw Exceptions.rethrow(failure3);
                        }

                        Exception obj10 = (Exception)failure3;
                        ((Logger)state382).debug("Unable to list {}", obj, obj10);
                    }

                    return;
                }

                try {
                    FileVisitOption[] obj8 = new FileVisitOption[0];

                    try (Stream stream = Files.walk((Path)obj3, i2, obj8)) {
                        Predicate obj9 = resolvePredicate73();
                        Stream stream2 = stream.filter(obj9);
                        Objects.requireNonNull(obj4);
                        Consumer consumer = resolveConsumer4((List)obj4);
                        stream2.forEach(consumer);
                    }
                } catch (Throwable failure6) {
                    if (!(failure6 instanceof RuntimeException) && !(failure6 instanceof IOException)) {
                        throw Exceptions.rethrow(failure6);
                    }

                    Exception obj11 = (Exception)failure6;
                    ((Logger)state382).debug("Unable to walk {}", obj, obj11);
                }

                return;
            }
        }


    }

    public static void execStep629(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        if (obj2 != null && !((String)obj2).isBlank()) {
            try {
                String[] obj5 = new String[0];
                Path path = Path.of((String)obj4, obj5);
                LinkOption[] linkOptionArr = new LinkOption[0];
                if (Files.isDirectory(path, linkOptionArr)) {
                    ((List)obj3).add(path);
                }
            } catch (RuntimeException runtimeException) {
            }
        }
    }

    public static Object resolveObject701(Object obj, Object obj2) {
        String obj3 = System.getenv((String)obj);
        return obj3 != null && !obj3.isBlank() ? (obj3 + "\\" + obj2) : null;
    }

    public static Consumer<Path> makeReturn392(List list) {
        return (_p0) -> { list.add((Path)_p0); };
    }

    public static boolean readValue755(Path path) {
        return check175(path);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/unhook/messengers");
        state382 = logger;
        String[] strings = new String[]{"discord", "telegram"};
        labelArray52 = strings;
        ArrayList arrayList = new ArrayList();
        state383 = arrayList;
    }

}
