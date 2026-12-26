package ru.veylance.client.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientJarStash {
    private static final Object LOGGER;
    private Object originalPath;
    private Object stashedPath;
    private Object concealedPath;
    private boolean restoreHookRegistered;

    public synchronized Path currentPath() {
        return (Path)currentPathImpl(this);
    }

    public synchronized boolean stash(Path jarPath) {
        return stashImpl(this, jarPath);
    }

    public synchronized void restore() {
        restoreImpl(this);
    }

    private static Runnable restoreTask(ClientJarStash stash) {
        return makeReturn520(stash);
    }

    public static Object currentPathImpl(Object instance) {
        Object stashedPath = ((ClientJarStash)instance).stashedPath;
        Object obj;
        if (stashedPath != null) {
            obj = ((ClientJarStash)instance).stashedPath;
        } else {
            obj = ((ClientJarStash)instance).concealedPath;
        }

        return obj;
    }

    public static void restoreImpl(Object instance) {
        Object obj = instance;
        if (((ClientJarStash)instance).concealedPath != null) {
            WindowsFileVisibility.reveal((Path)((ClientJarStash)instance).concealedPath);
            ((ClientJarStash)instance).concealedPath = null;
        }

        if (((ClientJarStash)instance).stashedPath != null && ((ClientJarStash)instance).originalPath != null) {
            label52: {
                label51: {
                    try {
                        try {
                            Object stashedPath = ((ClientJarStash)obj).stashedPath;
                            LinkOption[] linkOptionArr = new LinkOption[0];
                            if (!Files.isRegularFile((Path)stashedPath, linkOptionArr)) {
                                break label51;
                            }

                            Path parent = ((Path)((ClientJarStash)obj).originalPath).getParent();
                            FileAttribute[] fileAttributeArr = new FileAttribute[0];
                            Files.createDirectories(parent, fileAttributeArr);
                            Object stashedPath2 = ((ClientJarStash)obj).stashedPath;
                            Object originalPath = ((ClientJarStash)obj).originalPath;
                            if (WindowsFileVisibility.move((Path)stashedPath2, (Path)originalPath)) {
                                WindowsFileVisibility.reveal((Path)((ClientJarStash)obj).originalPath);
                                break label51;
                            }

                            Object logger = LOGGER;
                            Object originalPath2 = ((ClientJarStash)obj).originalPath;
                            ((Logger)logger).debug("Unable to restore client jar to {}", originalPath2);
                        } catch (Throwable failure) {
                            if (!(failure instanceof IOException ioEx)) {
                                throw Exceptions.rethrow(failure);
                            }

                            ((Logger)LOGGER).debug("Unable to restore client jar", ioEx);
                            break label52;
                        }
                    } catch (Throwable failure2) {
                        ((ClientJarStash)instance).stashedPath = null;
                        ((ClientJarStash)instance).originalPath = null;
                        throw Exceptions.rethrow(failure2);
                    }

                    ((ClientJarStash)instance).stashedPath = null;
                    ((ClientJarStash)instance).originalPath = null;
                    return;
                }

                ((ClientJarStash)instance).stashedPath = null;
                ((ClientJarStash)instance).originalPath = null;
                return;
            }

            ((ClientJarStash)instance).stashedPath = null;
            ((ClientJarStash)instance).originalPath = null;
        }

    }

    public static boolean stashImpl(Object instance, Object jarPath) {
        Object obj = instance;
        Object obj2 = jarPath;
        if (((ClientJarStash)instance).stashedPath == null && ((ClientJarStash)instance).concealedPath == null && jarPath != null) {
            Path fileName = ((Path)jarPath).getFileName();
            Path parent = ((Path)jarPath).getParent();
            if (fileName != null && parent != null) {
                String obj3 = fileName.toString();
                Locale root = Locale.ROOT;
                if (!obj3.toLowerCase(root).endsWith(".jar")) {
                    return false;
                }

                String obj4 = String.valueOf(parent.getFileName());
                if (!"mods".equalsIgnoreCase(obj4)) {
                    return false;
                }

                LinkOption[] obj5 = new LinkOption[0];
                if (!Files.isRegularFile((Path)jarPath, obj5)) {
                    return false;
                }

                try {
                    Path obj6 = WindowsFileVisibility.hiddenFolder(parent.resolveSibling(".cache"));
                    String str = (TemporaryClientPaths.nextName() + ".bin");
                    Path stashedPath = obj6.resolve(str);
                    if (WindowsFileVisibility.move((Path)obj2, stashedPath)) {
                        ((ClientJarStash)obj).originalPath = obj2;
                        ((ClientJarStash)obj).stashedPath = stashedPath;
                        registerRestoreHookImpl(obj);
                        return true;
                    } else if (WindowsFileVisibility.conceal((Path)obj2)) {
                        ((ClientJarStash)obj).concealedPath = obj2;
                        registerRestoreHookImpl(obj);
                        return true;
                    } else {
                        ((Logger)LOGGER).debug("Unable to take {} out of the mods folder", obj2);
                        return false;
                    }
                } catch (Throwable failure) {
                    if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                        throw Exceptions.rethrow(failure);
                    }

                    Exception obj7 = (Exception)failure;
                    ((Logger)LOGGER).debug("Unable to stash client jar", obj7);
                    return false;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }

    }

    public static void registerRestoreHookImpl(Object instance) {
        if (!((ClientJarStash)instance).restoreHookRegistered) {
            ((ClientJarStash)instance).restoreHookRegistered = true;
            Runtime runtime = Runtime.getRuntime();
            Runnable task = restoreTask((ClientJarStash)instance);
            Thread thread = new Thread(task, "veylance-stash-restore");
            runtime.addShutdownHook(thread);
        }
    }

    public static Runnable makeReturn520(ClientJarStash clientJarStash) {
        return () -> { clientJarStash.restore(); };
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/stash");
        LOGGER = logger;
    }

}
