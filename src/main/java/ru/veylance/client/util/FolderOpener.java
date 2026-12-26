package ru.veylance.client.util;

import com.mojang.blaze3d.Blaze3D;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FolderOpener {
    private static final Object LOGGER;

    private FolderOpener() {
    }

    public static void open(Path path) {
        openImpl(path);
    }

    private static void lmb_open_0(Path var0_arg) {
        Object obj = var0_arg;
        execStep442(obj);
        }

    private static Runnable resolveRunnable206(Path path) {
        return makeReturn632(path);
    }

    public static void openImpl(Object obj) {
        Object obj2 = obj;
        if (obj != null) {
            Path obj3;
            try {
                obj3 = ((Path)obj2).toAbsolutePath().normalize();
            } catch (RuntimeException failure) {
                ((Logger)LOGGER).warn("Unable to resolve folder {}", obj, failure);
                return;
            }

            Runnable obj4 = resolveRunnable206(obj3);
            Thread thread = new Thread(obj4, "veylance-open-folder");
            thread.setDaemon(true);
            thread.start();
        }
    }

    public static void execStep442(Object obj) {
        Object obj2 = obj;

        try {
            FileAttribute[] obj3 = new FileAttribute[0];
            Files.createDirectories((Path)obj2, obj3);
        } catch (Throwable failure) {
            if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj4 = (Exception)failure;
            ((Logger)LOGGER).warn("Unable to create folder {}", obj, obj4);
        }

        if (!evalCheck275() || !evalCheck322(obj)) {
            Blaze3D.openUri(((Path)obj).toUri());
        }

    }

    public static boolean evalCheck275() {
        String property = System.getProperty("os.name", "");
        Locale root = Locale.ROOT;
        return property.toLowerCase(root).contains("win");
    }

    public static boolean evalCheck322(Object obj) {
        Object obj2 = obj;

        try {
            String[] obj3 = new String[]{"explorer.exe", null};
            String str = ((Path)obj2).toString();
            obj3[1] = str;
            Process process = new ProcessBuilder(obj3).start();
            TimeUnit seconds = TimeUnit.SECONDS;
            process.waitFor(5L, seconds);
            return true;
        } catch (Throwable failure) {
            if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                if (failure instanceof InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    return true;
                } else {
                    throw Exceptions.rethrow(failure);
                }
            } else {
                Exception obj4 = (Exception)failure;
                ((Logger)LOGGER).warn("Unable to open {} in Explorer", obj, obj4);
                return false;
            }
        }

    }

    public static Runnable makeReturn632(Path path) {
        return () -> { FolderOpener.writeValue92(path); };
    }

    public static void writeValue92(Path path) {
        lmb_open_0(path);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/unhook/folder");
        LOGGER = logger;
    }

}
