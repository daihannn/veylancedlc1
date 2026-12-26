package ru.veylance.client.util;

import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.UnaryOperator;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModOrigin;
import net.fabricmc.loader.api.metadata.ModOrigin.Kind;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ModContainerCloak {
    private static final Object LOGGER;
    private static final String CLIENT_MOD_ID = "veylance";
    private Object hiddenContainer;
    private int originalModIndex = -1;
    private Object originalModList;
    private Object originalModMap;
    private final ClientJarStash jarStash;
    private final ClientJarReadLock jarReadLock;
    private final ClientDataVisibility clientDataVisibility;
    private final ClientSupport18 cls_03331;
    private final ClientSupport10 cls_02691;
    private final ClientSupport14 cls_0310;
    private final ClientLaunchIdentity launchIdentity;
    private static final Object state354;

    public ModContainerCloak() {
        this.jarStash = new ClientJarStash();
        this.jarReadLock = new ClientJarReadLock();
        this.clientDataVisibility = new ClientDataVisibility();
        this.cls_03331 = new ClientSupport18();
        this.cls_02691 = new ClientSupport10();
        this.cls_0310 = new ClientSupport14();
        this.launchIdentity = new ClientLaunchIdentity();
    }

    public synchronized void hide() {
        hideImpl(this);
    }

    public synchronized void restore() {
        restoreImpl(this);
    }

    public static void scrubClientReports() {
        Path gameDir = FabricLoader.getInstance().getGameDir();
        ClientSupport9.scrub(gameDir.resolve("logs"));
        scrubCrashReportsImpl(gameDir.resolve("crash-reports"));
        }

    public static void refreshLegacyLaunch() {
        ClientSupport8.freshenQuietly();
        }

    private static String maskCommandLine(String commandLine_arg) {
        Object commandLine = commandLine_arg;
        String str = ClientSupport8.commandLine();
        if (str != null && !str.isBlank()) {
            return (String)(str);
        }

        Object extractExecutableResult = extractExecutableImpl(commandLine);
        if (((String)extractExecutableResult).isBlank()) {
            extractExecutableResult = quoteIfSpacedImpl(
                (System.getProperty("java.home", "C:\\Program Files\\Java\\jre1.8.0_51") + "\\bin\\javaw.exe")
            );
        }

        String obj = System.getenv("APPDATA");
        if (obj == null || obj.isBlank()) {
            obj = System.getProperty("user.home", "C:\\Users\\User");
        }

        String obj2 = (obj + "\\.minecraft");
        Object argumentOrDefaultResult = argumentOrDefaultImpl(commandLine, "--username", "Player");
        Object argumentOrDefaultResult2 = argumentOrDefaultImpl(commandLine, "--uuid", "00000000000000000000000000000000");
        Object argumentOrDefaultResult3 = argumentOrDefaultImpl(commandLine, "--version", "1.21.4");
        String str2 = (obj2 + "\\versions\\" + argumentOrDefaultResult3);
        Object quoteIfSpacedResult = quoteIfSpacedImpl((str2 + "\\natives"));
        Object quoteIfSpacedResult2 = quoteIfSpacedImpl((str2 + "\\" + argumentOrDefaultResult3 + ".jar"));
        Object quoteIfSpacedResult3 = quoteIfSpacedImpl(obj2);
        Object quoteIfSpacedResult4 = quoteIfSpacedImpl((obj2 + "\\assets"));
        return (String)((extractExecutableResult + " -Xmx2048M -Xms512M -XX:+UseG1GC -Dminecraft.launcher.brand=tlauncher -Dminecraft.launcher.version=2.9 -Djava.library.path=" + quoteIfSpacedResult + " -cp " + quoteIfSpacedResult2 + " net.minecraft.client.main.Main --username " + argumentOrDefaultResult + " --version " + argumentOrDefaultResult3 + " --gameDir " + quoteIfSpacedResult3 + " --assetsDir " + quoteIfSpacedResult4 + " --assetIndex " + argumentOrDefaultResult3 + " --uuid " + argumentOrDefaultResult2 + " --accessToken 0 --userType legacy --versionType release"));
        }

    private static UnaryOperator<String> commandLineMasker() {
        return ((UnaryOperator)((_p0) -> ModContainerCloak.readValue255((String)_p0)));
    }

    public static void hideImpl(Object instance) {
        try {
            Object obj = instance;
            if (((ModContainerCloak)instance).hiddenContainer == null) {
                try {
                    Object loaderInstanceResult = loaderInstanceImpl();
                    if (loaderInstanceResult == null) {
                        return;
                    }

                    removeFromModMapImpl(obj, loaderInstanceResult);
                    removeFromModListImpl(obj, loaderInstanceResult);
                    stashContainerOriginImpl(obj);
                    ClientDataVisibility.hideImpl(((ModContainerCloak)obj).clientDataVisibility);
                    ClientLaunchIdentity.spoofImpl(((ModContainerCloak)obj).launchIdentity);
                    ClientSupportSnapshot snapshot = ClientSupport8.get();
                    ClientSupport18 cls_0333 = ((ModContainerCloak)obj).cls_03331;
                    UnaryOperator unaryOperator = commandLineMasker();
                    String str;
                    if (snapshot == null) {
                        str = null;
                    } else {
                        str = ((Path)ClientSupportSnapshot.javawImpl(snapshot)).toString();
                    }

                    String obj2;
                    if (snapshot == null) {
                        obj2 = null;
                    } else {
                        obj2 = ((Path)ClientSupportSnapshot.gameDirImpl(snapshot)).toString();
                    }

                    ClientSupport18.maskImpl(cls_0333, unaryOperator, str, obj2);
                    ClientSupport10 cls_0269 = ((ModContainerCloak)obj).cls_02691;
                    Object obj3;
                    if (snapshot != null) {
                        obj3 = ClientSupportSnapshot.javawImpl(snapshot);
                    } else {
                        obj3 = UnhookRuntimeLocator.resolvePath5();
                    }

                    ClientSupport10.maskImpl(cls_0269, obj3);
                    ClientSupport14.hideImpl(((ModContainerCloak)obj).cls_0310);
                } catch (Throwable $normalizedCaught3102) {
                    if (!($normalizedCaught3102 instanceof RuntimeException) && !($normalizedCaught3102 instanceof ReflectiveOperationException)) {
                        throw Exceptions.rethrow($normalizedCaught3102);
                    }

                    Exception obj4 = (Exception)$normalizedCaught3102;
                    ((Logger)LOGGER).debug("Unable to hide mod container", obj4);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void restoreImpl(Object instance) {
        try {
            try {
                Object obj = instance;
                if (((ModContainerCloak)instance).hiddenContainer != null) {
                    label51: {
                        try {
                            try {
                                ClientSupport14.revealImpl(((ModContainerCloak)obj).cls_0310);
                                ClientSupport10.unmaskImpl(((ModContainerCloak)obj).cls_02691);
                                ClientSupport18.unmaskImpl(((ModContainerCloak)obj).cls_03331);
                                ClientJarReadLock.unlockImpl(((ModContainerCloak)obj).jarReadLock);
                                ClientLaunchIdentity.restoreImpl(((ModContainerCloak)obj).launchIdentity);
                                ClientDataVisibility.restoreImpl(((ModContainerCloak)obj).clientDataVisibility);
                                ClientJarStash.restoreImpl(((ModContainerCloak)obj).jarStash);
                                if (((ModContainerCloak)obj).originalModMap != null) {
                                    Object originalModMap = ((ModContainerCloak)obj).originalModMap;
                                    Object hiddenContainer = ((ModContainerCloak)obj).hiddenContainer;
                                    ((Map)originalModMap).put("veylance", hiddenContainer);
                                }

                                if (((ModContainerCloak)obj).originalModList != null) {
                                    int obj2;
                                    label44: {
                                        if (((ModContainerCloak)obj).originalModIndex >= 0) {
                                            int originalModIndex = ((ModContainerCloak)obj).originalModIndex;
                                            int i = ((List)((ModContainerCloak)obj).originalModList).size();
                                            if (originalModIndex <= i) {
                                                obj2 = ((ModContainerCloak)obj).originalModIndex;
                                                break label44;
                                            }
                                        }

                                        obj2 = ((List)((ModContainerCloak)obj).originalModList).size();
                                    }

                                    Object originalModList = ((ModContainerCloak)obj).originalModList;
                                    Object hiddenContainer2 = ((ModContainerCloak)obj).hiddenContainer;
                                    ((List)originalModList).add(obj2, hiddenContainer2);
                                }
                                break label51;
                            } catch (RuntimeException failure) {
                                ((Logger)LOGGER).debug("Unable to reveal mod container", failure);
                            }
                        } catch (Throwable failure2) {
                            ((ModContainerCloak)instance).hiddenContainer = null;
                            ((ModContainerCloak)instance).originalModMap = null;
                            ((ModContainerCloak)instance).originalModList = null;
                            ((ModContainerCloak)instance).originalModIndex = -1;
                            throw Exceptions.rethrow(failure2);
                        }

                        ((ModContainerCloak)instance).hiddenContainer = null;
                        ((ModContainerCloak)instance).originalModMap = null;
                        ((ModContainerCloak)instance).originalModList = null;
                        ((ModContainerCloak)instance).originalModIndex = -1;
                        return;
                    }

                    ((ModContainerCloak)instance).hiddenContainer = null;
                    ((ModContainerCloak)instance).originalModMap = null;
                    ((ModContainerCloak)instance).originalModList = null;
                    ((ModContainerCloak)instance).originalModIndex = -1;
                }
            } catch (Throwable failure3) {
                throw Exceptions.rethrow(failure3);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object loaderInstanceImpl() {
        try {
            try {
                Field declaredField = Class.forName("net.fabricmc.loader.impl.FabricLoaderImpl").getDeclaredField("INSTANCE");
                declaredField.setAccessible(true);
                return declaredField.get(null);
            } catch (Throwable failure) {
                if (failure instanceof ReflectiveOperationException reflectiveOperationException) {
                    return FabricLoader.getInstance();
                } else {
                    throw Exceptions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void scrubCrashReportsImpl(Object directory) {
        try {
            try {
                Object obj = directory;
                LinkOption[] linkOptionArr = new LinkOption[0];
                if (Files.isDirectory((Path)directory, linkOptionArr)) {
                    try (DirectoryStream directoryStream = Files.newDirectoryStream((Path)obj, "crash-*.txt")) {
                        for (Object obj2 : directoryStream) {
                            Path obj3 = (Path)obj2;
                            if (containsClientMarkersImpl(obj3)) {
                                try {
                                    Files.deleteIfExists(obj3);
                                } catch (Throwable failure) {
                                    if (!(failure instanceof IOException ioEx)) {
                                        throw Exceptions.rethrow(failure);
                                    }
                                }
                            }
                        }
                    } catch (Throwable failure4) {
                        if (!(failure4 instanceof IOException failure2)) {
                            throw Exceptions.rethrow(failure4);
                        }
                    }
                }
            } catch (Throwable failure5) {
                throw Exceptions.rethrow(failure5);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object quoteIfSpacedImpl(Object value) {
        Object obj = value;
        if (((String)value).indexOf(32) >= 0) {
            obj = ("" + ("\"") + value + ("\""));
        }

        return obj;
    }

    public static void removeFromModMapImpl(Object instance, Object loader) {
        try {
            try {
                Object findFieldResult = findFieldImpl(loader.getClass(), "modMap");
                if (findFieldResult != null) {
                    Object obj = ((Field)findFieldResult).get(loader);
                    boolean flag = obj instanceof Map;
                    if (flag) {
                        Map originalModMap = (Map)obj;
                        Object hiddenContainer = originalModMap.remove("veylance");
                        if (hiddenContainer != null) {
                            ((ModContainerCloak)instance).hiddenContainer = hiddenContainer;
                            ((ModContainerCloak)instance).originalModMap = originalModMap;
                        }
                    }
                }
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object argumentOrDefaultImpl(Object commandLine, Object argument, Object fallback) {
        try {
            Object obj = argument;
            if (commandLine == null) {
                return fallback;
            }

            String[] obj2 = ((String)commandLine).split("\\s+");
            int i = 0;

            while (true) {
                int obj3 = Array.getLength(obj2) - 1;
                if (i >= obj3) {
                    return fallback;
                }

                if (obj2[i].equals(obj)) {
                    int obj4 = i + 1;
                    if (!obj2[obj4].isBlank()) {
                        int obj5 = i + 1;
                        return obj2[obj5];
                    }
                }

                i++;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void removeFromModListImpl(Object instance, Object loader) {
        try {
            try {
                Object findFieldResult = findFieldImpl(loader.getClass(), "mods");
                if (findFieldResult != null) {
                    Object obj = ((Field)findFieldResult).get(loader);
                    boolean flag = obj instanceof List;
                    if (flag) {
                        List originalModList = (List)obj;
                        int originalModIndex = 0;

                        while (true) {
                            int obj2 = originalModList.size();
                            if (originalModIndex >= obj2) {
                                return;
                            }

                            Object hiddenContainer = originalModList.get(originalModIndex);
                            boolean flag2 = hiddenContainer instanceof ModContainer;
                            if (flag2) {
                                String id = ((ModContainer)hiddenContainer).getMetadata().getId();
                                if ("veylance".equals(id)) {
                                    if (((ModContainerCloak)instance).hiddenContainer == null) {
                                        ((ModContainerCloak)instance).hiddenContainer = hiddenContainer;
                                    }

                                    ((ModContainerCloak)instance).originalModList = originalModList;
                                    ((ModContainerCloak)instance).originalModIndex = originalModIndex;
                                    originalModList.remove(originalModIndex);
                                    return;
                                }
                            }

                            originalModIndex++;
                        }
                    }
                }
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void stashContainerOriginImpl(Object instance) {
        Object obj = instance;
        Object hiddenContainer = ((ModContainerCloak)instance).hiddenContainer;
        boolean flag = hiddenContainer instanceof ModContainer;
        if (flag) {
            ModContainer obj2 = (ModContainer)hiddenContainer;

            try {
                ModOrigin origin = obj2.getOrigin();
                if (origin != null) {
                    Kind kind = origin.getKind();
                    Kind path = Kind.PATH;
                    if (kind == path) {
                        for (Object obj3 : origin.getPaths()) {
                            Path obj4 = (Path)obj3;
                            boolean flag2 = ClientJarStash.stashImpl(((ModContainerCloak)obj).jarStash, obj4);
                            if (flag2) {
                                obj3 = ClientJarStash.currentPathImpl(((ModContainerCloak)obj).jarStash);
                                if (obj4.equals(obj3)) {
                                    ClientJarReadLock.lockImpl(((ModContainerCloak)obj).jarReadLock, obj4);
                                }

                                return;
                            }
                        }

                        return;
                    }
                }
            } catch (RuntimeException failure) {
                ((Logger)LOGGER).debug("Unable to stash client jar", failure);
            }
        }
    }

    public static Object extractExecutableImpl(Object commandLine) {
        if (commandLine == null) {
            return "";
        }

        String obj = ((String)commandLine).stripLeading();
        if (obj.isEmpty()) {
            return "";
        }

        if (obj.charAt(0) == '"') {
            int obj2 = obj.indexOf(34, 1);
            if (obj2 >= 0) {
                int obj3 = obj2 + 1;
                obj = obj.substring(0, obj3);
            }

            return obj;
        } else {
            int obj4 = obj.indexOf(32);
            if (obj4 >= 0) {
                obj = obj.substring(0, obj4);
            }

            return obj;
        }
    }

    public static boolean containsClientMarkersImpl(Object file) {
        try {
            Object obj = file;

            try {
                String obj2 = Files.readString((Path)obj);
                Locale root = Locale.ROOT;
                String str = obj2.toLowerCase(root);
                return str.contains("veylance") || str.contains("baritone");
            } catch (Throwable err) {
                if (!(err instanceof OutOfMemoryError) && !(err instanceof IOException)) {
                    throw Exceptions.rethrow(err);
                } else {
                    return false;
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object findFieldImpl(Object owner, Object name) {
        try {
            Object obj = owner;
            Object obj2 = name;

            while (obj != null) {
                try {
                    Field declaredField = ((Class)obj).getDeclaredField((String)obj2);
                    declaredField.setAccessible(true);
                    return declaredField;
                } catch (Throwable failure) {
                    if (!(failure instanceof NoSuchFieldException noSuchFieldException)) {
                        throw Exceptions.rethrow(failure);
                    }

                    obj = ((Class)obj).getSuperclass();
                }
            }

            return null;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static String readValue255(String str) {
        return maskCommandLine(str);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/cloak");
        LOGGER = logger;
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        state354 = linkedHashMap;
    }

}
