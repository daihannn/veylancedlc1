package ru.veylance.client.util;
import ru.veylance.client.config.ClientPaths;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientDataVisibility {
    private static final Object LOGGER;
    private static final String CLIENT_DATA_PATTERN = "veylance*";
    private final List concealedPaths;
    private boolean restoreHookRegistered;

    public ClientDataVisibility() {
        this.concealedPaths = new ArrayList();
    }

    public synchronized void hide() {
        hideImpl(this);
    }

    public synchronized void restore() {
        restoreImpl(this);
    }

    private static Runnable restoreTask(ClientDataVisibility visibility) {
        return makeReturn291(visibility);
    }

    public static void hideImpl(Object instance) {
        Object obj = instance;
        FabricLoader fabricLoader = FabricLoader.getInstance();
        Path gameDir = fabricLoader.getGameDir();
        Path configDir = fabricLoader.getConfigDir();
        Path path = ClientPaths.root();

        for (Object obj2 : (List)collectDataPathsImpl(configDir, path, gameDir)) {
            Path obj3 = (Path)obj2;
            if (!((ClientDataVisibility)obj).concealedPaths.contains(obj3)) {
                if (WindowsFileVisibility.conceal(obj3)) {
                    ((ClientDataVisibility)obj).concealedPaths.add(obj3);
                } else {
                    ((Logger)LOGGER).debug("Unable to hide {}", obj3);
                }
            }
        }

        if (!((ClientDataVisibility)obj).concealedPaths.isEmpty()) {
            registerRestoreHookImpl(obj);
        }
    }

    public static void restoreImpl(Object instance) {
        for (Object obj : ((ClientDataVisibility)instance).concealedPaths) {
            WindowsFileVisibility.reveal((Path)obj);
        }

        ((ClientDataVisibility)instance).concealedPaths.clear();
    }

    public static void registerRestoreHookImpl(Object instance) {
        if (!((ClientDataVisibility)instance).restoreHookRegistered) {
            ((ClientDataVisibility)instance).restoreHookRegistered = true;
            Runtime runtime = Runtime.getRuntime();
            Runnable task = restoreTask((ClientDataVisibility)instance);
            Thread thread = new Thread(task, "veylance-config-restore");
            runtime.addShutdownHook(thread);
        }
    }

    public static Object collectDataPathsImpl(Object configDir, Object clientRoot, Object gameDir) {
        ArrayList obj = new ArrayList();
        appendClientDataPathsImpl(configDir, obj);
        Path path = ((Path)clientRoot).toAbsolutePath().normalize();
        Path path2 = ((Path)configDir).toAbsolutePath().normalize();
        if (!path.equals(path2)) {
            appendClientDataPathsImpl(clientRoot, obj);
        }

        Path obj2 = ((Path)gameDir).resolve("baritone");
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (Files.exists(obj2, linkOptionArr)) {
            obj.add(obj2);
        }

        return obj;
    }

    public static void appendClientDataPathsImpl(Object directory, Object paths) {
        Object obj = directory;
        Object obj2 = paths;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (Files.isDirectory((Path)directory, linkOptionArr)) {
            try (DirectoryStream directoryStream = Files.newDirectoryStream((Path)obj, "veylance*")) {
                for (Object obj3 : directoryStream) {
                    Path obj4 = (Path)obj3;
                    ((List)obj2).add(obj4);
                }
            } catch (Throwable failure3) {
                if (!(failure3 instanceof RuntimeException) && !(failure3 instanceof IOException)) {
                    throw Exceptions.rethrow(failure3);
                }

                Exception obj5 = (Exception)failure3;
                ((Logger)LOGGER).debug("Unable to list client data in {}", directory, obj5);
            }
        }


    }

    public static Runnable makeReturn291(ClientDataVisibility clientDataVisibility) {
        return () -> { clientDataVisibility.restore(); };
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/stash");
        LOGGER = logger;
    }

}
