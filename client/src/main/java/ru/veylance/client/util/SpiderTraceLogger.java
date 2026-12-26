package ru.veylance.client.util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalDateTime;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public final class SpiderTraceLogger {
    private static final int MAX_INACTIVE_TICKS = 40;
    private Object writer;
    private long startedMillis;
    private int tickCount;
    private int inactiveTicks;

    public synchronized boolean active() {
        return activeImpl(this);
    }

    public synchronized void begin(Minecraft minecraft, String header) {
        beginImpl(this, minecraft, header);
    }

    public synchronized void tick(boolean active) {
        tickImpl(this, active);
    }

    public synchronized void line(String tag, String message) {
        lineImpl(this, tag, message);
    }

    public synchronized void end() {
        endImpl(this);
    }

    public static boolean activeImpl(Object instance) {
        Object writer = ((SpiderTraceLogger)instance).writer;
        return writer != null;
    }

    public static void beginImpl(Object instance, Object minecraft, Object header) {
        Object obj = instance;
        if (((SpiderTraceLogger)instance).writer != null) {
            ((SpiderTraceLogger)instance).inactiveTicks = 0;
        } else {
            Path obj2 = ((Minecraft)minecraft).gameDirectory.toPath().resolve("logs").resolve("spider-trace.log");

            try {
                Path parent = obj2.getParent();
                FileAttribute[] fileAttributeArr = new FileAttribute[0];
                Files.createDirectories(parent, fileAttributeArr);
                Charset utf8 = StandardCharsets.UTF_8;
                OpenOption[] openOptionArr = new OpenOption[2];
                StandardOpenOption create = StandardOpenOption.CREATE;
                openOptionArr[0] = create;
                StandardOpenOption append = StandardOpenOption.APPEND;
                openOptionArr[1] = append;
                BufferedWriter writer = Files.newBufferedWriter(obj2, utf8, openOptionArr);
                ((SpiderTraceLogger)obj).writer = writer;
            } catch (Throwable failure) {
                if (failure instanceof IOException ioEx) {
                    ((SpiderTraceLogger)instance).writer = null;
                    return;
                }

                throw Exceptions.rethrow(failure);
            }

            long startedMillis = System.currentTimeMillis();
            ((SpiderTraceLogger)instance).startedMillis = startedMillis;
            ((SpiderTraceLogger)instance).tickCount = 0;
            ((SpiderTraceLogger)instance).inactiveTicks = 0;
            String str = String.valueOf(LocalDateTime.now());
            String str2 = ("==== Spider run " + str + " ====");
            execStep595(instance, str2);
            execStep595(instance, header);
        }

    }

    public static void endImpl(Object instance) {
        Object obj = instance;
        if (((SpiderTraceLogger)instance).writer != null) {
            lineImpl(instance, "SPIDER", "END");

            try {
                ((BufferedWriter)((SpiderTraceLogger)obj).writer).close();
            } catch (Throwable failure) {
                if (!(failure instanceof IOException ioEx)) {
                    throw Exceptions.rethrow(failure);
                }
            }

            ((SpiderTraceLogger)instance).writer = null;
        }

    }

    public static void lineImpl(Object instance, Object tag, Object message) {
        if (((SpiderTraceLogger)instance).writer != null) {
            Locale root = Locale.ROOT;
            Object[] args = new Object[4];
            long l = System.currentTimeMillis();
            long startedMillis = ((SpiderTraceLogger)instance).startedMillis;
            Long l2 = l - startedMillis;
            args[0] = l2;
            Integer tickCount = ((SpiderTraceLogger)instance).tickCount;
            args[1] = tickCount;
            args[2] = tag;
            args[3] = message;
            String str = String.format(root, "%7d t%-5d %s %s", args);
            execStep595(instance, str);
        }
    }

    public static void tickImpl(Object instance, boolean flag) {
        boolean obj = flag;
        if (((SpiderTraceLogger)instance).writer != null) {
            int tickCount = ((SpiderTraceLogger)instance).tickCount + 1;
            ((SpiderTraceLogger)instance).tickCount = tickCount;
            if (obj) {
                ((SpiderTraceLogger)instance).inactiveTicks = 0;
            } else {
                int inactiveTicks = ((SpiderTraceLogger)instance).inactiveTicks + 1;
                ((SpiderTraceLogger)instance).inactiveTicks = inactiveTicks;
                if (inactiveTicks > 40) {
                    endImpl(instance);
                }
            }
        }
    }

    public static void execStep595(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;

        try {
            ((BufferedWriter)((SpiderTraceLogger)obj3).writer).write((String)obj4);
            ((BufferedWriter)((SpiderTraceLogger)obj3).writer).newLine();
            ((BufferedWriter)((SpiderTraceLogger)obj3).writer).flush();
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx2)) {
                throw Exceptions.rethrow(failure);
            }

            try {
                ((BufferedWriter)((SpiderTraceLogger)obj3).writer).close();
            } catch (Throwable failure2) {
                if (!(failure2 instanceof IOException ioEx)) {
                    throw Exceptions.rethrow(failure2);
                }
            }

            ((SpiderTraceLogger)obj).writer = null;
        }

    }
}
