package ru.veylance.client.util;
import ru.veylance.client.config.ClientPaths;

import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Properties;
import java.util.function.Predicate;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import org.slf4j.Logger;

public final class ClientSupport17 {
    private static final Object state139;
    private static final Object state140;
    private static Object state141;

    private ClientSupport17() {
    }

    public static boolean loaded() {
        return loadedImpl();
    }

    public static List versions() {
        return (List)versionsImpl();
    }

    public static Object target() {
        return targetImpl();
    }

    public static String targetName() {
        try {
            Object targetResult = targetImpl();
            if (targetResult == null) {
                return (String)("");
            }

            try {
                Object obj = resolveObject539();
                Class[] clazzArr = new Class[0];
                Method method = ((Class)obj).getMethod("getName", clazzArr);
                Object[] args = new Object[0];
                return (String)((String)method.invoke(targetResult, args));
            } catch (Throwable failure) {
                if (!(failure instanceof RuntimeException) && !(failure instanceof ReflectiveOperationException)) {
                    throw Exceptions.rethrow(failure);
                }

                Exception obj2 = (Exception)failure;
                return (String)(String.valueOf(targetResult));
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    public static void setTarget(ClientSupportVersion version) {
        setTargetImpl(version);
    }

    public static boolean autoDetect() {
        return autoDetectImpl();
    }

    public static void setAutoDetect(boolean flag) {
        try {
            Boolean obj = flag;
            state141 = obj;
            Properties properties = new Properties();
            String str = Boolean.toString(flag);
            properties.setProperty("autoDetect", str);

            try {
                Object obj2 = state140;
                OpenOption[] openOptionArr = new OpenOption[0];

                try (BufferedWriter bufferedWriter = Files.newBufferedWriter((Path)obj2, openOptionArr)) {
                    properties.store(bufferedWriter, "Veylance ViaFabric");
                }
            } catch (Throwable failure3) {
                if (!(failure3 instanceof Exception openOptionArr)) {
                    throw Exceptions.rethrow(failure3);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    public static void prepare(ServerData var0_arg) {
        Object obj = var0_arg;
        Object obj2 = obj;
        if (loadedImpl() && autoDetectImpl() && obj != null && ((ServerData)obj).protocol > 0) {
            for (Object obj3 : (List)versionsImpl()) {
                ClientSupportVersion obj4 = (ClientSupportVersion)obj3;
                int i = protocolImpl(ClientSupportVersion.handleImpl(obj4));
                int i2 = ((ServerData)obj2).protocol;
                if (i == i2) {
                    setTargetImpl(obj4);
                    return;
                }
            }
        }
        }

    public static int protocol(Object obj) {
        return protocolImpl(obj);
    }

    public static void openSettings(Screen var0_arg) {
        Object obj = var0_arg;
        try {
            Object obj2 = obj;

            try {
                Object obj3 = resolveObject747();
                Object obj4 = resolveObject417();
                Class[] clazzArr = new Class[1];
                Class<Screen> clazz = Screen.class;
                clazzArr[0] = clazz;
                Method method = ((Class)obj4).getMethod("openSettingsScreen", clazzArr);
                Object[] args = new Object[]{obj2};
                method.invoke(obj3, args);
            } catch (Throwable err) {
                if (!(err instanceof RuntimeException) && !(err instanceof LinkageError) && !(err instanceof ReflectiveOperationException)) {
                    throw Exceptions.rethrow(err);
                }

                ((Logger)state139).warn("Veylance: could not open ViaFabricPlus settings", err);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    private static int lmb_versions_1(Object obj, Object obj2) {
        return ((Comparable)obj2).compareTo(obj);
        }

    private static boolean lmb_versions_0(Method var0_arg, Object obj2) {
        Object obj = var0_arg;
        try {
            Object obj3 = obj;
            Object obj4 = obj2;

            try {
                Object[] obj5 = new Object[0];
                boolean flag = (Boolean)((Method)obj3).invoke(obj4, obj5);
                return !flag;
            } catch (Throwable failure) {
                if (failure instanceof ReflectiveOperationException reflectiveOperationException) {
                    return true;
                } else {
                    throw Exceptions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    private static Predicate<Object> resolvePredicate130(Method method) {
        return makeReturn335(method);
    }

    private static Comparator<Object> resolveComparator7() {
        return ((Comparator)((_p0, _p1) -> ClientSupport17.readValue666(_p0, _p1)));
    }

    public static boolean autoDetectImpl() {
        try {
            if (state141 == null) {
                Properties properties = new Properties();

                try (BufferedReader bufferedReader = Files.newBufferedReader((Path)state140)) {
                    properties.load(bufferedReader);
                } catch (Throwable failure3) {
                    if (!(failure3 instanceof Exception failure)) {
                        throw Exceptions.rethrow(failure3);
                    }
                }

                Boolean obj = Boolean.parseBoolean(properties.getProperty("autoDetect", "false"));
                state141 = obj;
            }

            return (Boolean)state141;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static boolean loadedImpl() {
        return FabricLoader.getInstance().isModLoaded("viafabricplus");
    }

    public static int protocolImpl(Object obj) {
        try {
            Object obj2 = obj;
            if (obj == null) {
                return -1;
            }

            try {
                Object obj3 = resolveObject539();
                Class[] clazzArr = new Class[0];
                Method method = ((Class)obj3).getMethod("getVersion", clazzArr);
                Object[] args = new Object[0];
                return (Integer)method.invoke(obj2, args);
            } catch (Throwable err) {
                if (!(err instanceof RuntimeException) && !(err instanceof LinkageError) && !(err instanceof ReflectiveOperationException)) {
                    throw Exceptions.rethrow(err);
                } else {
                    return -1;
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void setTargetImpl(Object obj) {
        try {
            Object obj2 = obj;

            try {
                Object obj3 = resolveObject747();
                Object obj4 = resolveObject417();
                Class[] clazzArr = new Class[1];
                Object obj5 = resolveObject539();
                clazzArr[0] = (Class)(obj5);
                Method method = ((Class)obj4).getMethod("setTargetVersion", clazzArr);
                Object[] args = new Object[1];
                Object handleResult = ClientSupportVersion.handleImpl(obj2);
                args[0] = handleResult;
                method.invoke(obj3, args);
            } catch (Throwable err) {
                if (!(err instanceof RuntimeException) && !(err instanceof LinkageError) && !(err instanceof ReflectiveOperationException)) {
                    throw Exceptions.rethrow(err);
                }

                Object obj6 = state139;
                Object nameResult = ClientSupportVersion.nameImpl(obj);
                ((Logger)obj6).warn("Veylance: could not switch ViaFabricPlus to {}", nameResult, err);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object targetImpl() {
        try {
            if (!loadedImpl()) {
                return null;
            }

            try {
                Object obj = resolveObject747();
                Object obj2 = resolveObject417();
                Class[] clazzArr = new Class[0];
                Method method = ((Class)obj2).getMethod("getTargetVersion", clazzArr);
                Object[] args = new Object[0];
                return method.invoke(obj, args);
            } catch (Throwable err) {
                if (!(err instanceof RuntimeException) && !(err instanceof LinkageError) && !(err instanceof ReflectiveOperationException)) {
                    throw Exceptions.rethrow(err);
                } else {
                    return null;
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object versionsImpl() {
        try {
            if (!loadedImpl()) {
                return List.of();
            }

            try {
                Object obj = resolveObject539();
                Class[] clazzArr = new Class[0];
                Method method = ((Class)obj).getMethod("getProtocols", clazzArr);
                Object[] args = new Object[0];
                List list = (List)method.invoke(null, args);
                ArrayList list2 = new ArrayList(list);
                Class[] clazzArr2 = new Class[0];
                Method method2 = ((Class)obj).getMethod("isKnown", clazzArr2);
                Class[] clazzArr3 = new Class[0];
                Method method3 = ((Class)obj).getMethod("getName", clazzArr3);
                Class[] clazzArr4 = new Class[0];
                Method method4 = ((Class)obj).getMethod("getVersionType", clazzArr4);
                Predicate pred = resolvePredicate130(method2);
                list2.removeIf(pred);
                Comparator comparator = resolveComparator7();
                list2.sort(comparator);
                ArrayList list3 = new ArrayList();

                for (Object obj2 : list2) {
                    Object[] obj3 = new Object[0];
                    String str = (String)method3.invoke(obj2, obj3);
                    Object[] args2 = new Object[0];
                    Object obj4 = resolveObject230(String.valueOf(method4.invoke(obj2, args2)));
                    ClientSupportVersion version = new ClientSupportVersion(str, (String)obj4, obj2);
                    list3.add(version);
                }

                return Collections.unmodifiableList(list3);
            } catch (Throwable err) {
                if (!(err instanceof RuntimeException) && !(err instanceof LinkageError) && !(err instanceof ReflectiveOperationException)) {
                    throw Exceptions.rethrow(err);
                }

                ((Logger)state139).warn("Veylance: could not list ViaFabricPlus versions", err);
                return List.of();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject230(Object obj) {
        byte obj2 = -1;
        int i = ((String)obj).hashCode();
        switch (i) {
            case -1364826420:
                if (((String)obj).equals("RELEASE_INITIAL")) {
                    obj2 = 1;
                }
                break;
            case -453106397:
                if (((String)obj).equals("ALPHA_INITIAL")) {
                    obj2 = 4;
                }
                break;
            case -176848853:
                if (((String)obj).equals("ALPHA_LATER")) {
                    obj2 = 5;
                }
                break;
            case 375826389:
                if (((String)obj).equals("BETA_INITIAL")) {
                    obj2 = 2;
                }
                break;
            case 472057693:
                if (((String)obj).equals("BETA_LATER")) {
                    obj2 = 3;
                }
                break;
            case 1571603570:
                if (((String)obj).equals("CLASSIC")) {
                    obj2 = 6;
                }
                break;
            case 1808577511:
                if (((String)obj).equals("RELEASE")) {
                    obj2 = 0;
                }
        }
        return switch (obj2) {
            case 0, 1 -> "Release";
            case 2, 3 -> "Beta";
            case 4, 5 -> "Alpha";
            case 6 -> "Classic";
            default -> "Особые";
        };
    }

    public static Object resolveObject417() {
        try {
            try {
                return Class.forName("com.viaversion.viafabricplus.api.ViaFabricPlusBase");
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject539() {
        try {
            try {
                return Class.forName("com.viaversion.viaversion.api.protocol.version.ProtocolVersion");
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject747() {
        try {
            try {
                Class obj = Class.forName("com.viaversion.viafabricplus.ViaFabricPlus");
                Class[] clazzArr = new Class[0];
                Method method = obj.getMethod("getImpl", clazzArr);
                Object[] args = new Object[0];
                return method.invoke(null, args);
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Predicate<Object> makeReturn335(Method method) {
        return (_p0) -> ClientSupport17.readValue665(method, _p0);
    }

    public static boolean readValue665(Method method, Object obj) {
        return lmb_versions_0(method, obj);
    }

    public static int readValue666(Object obj, Object obj2) {
        return lmb_versions_1(obj, obj2);
    }

    static {
        Logger logger = LogUtils.getLogger();
        state139 = logger;
        String[] strings = new String[0];
        Path path = ClientPaths.resolvePath("veylance-via.properties", strings);
        state140 = path;
    }
}
