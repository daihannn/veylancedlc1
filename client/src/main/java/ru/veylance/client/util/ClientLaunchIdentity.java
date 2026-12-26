package ru.veylance.client.util;

import java.io.File;
import java.lang.reflect.Array;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientLaunchIdentity {
    private static final Object LOGGER;
    private static final String[] EXCLUDED_CLASSPATH_MARKERS;
    private final Map originalProperties;
    private boolean spoofed;

    public ClientLaunchIdentity() {
        this.originalProperties = new HashMap();
    }

    public synchronized void spoof() {
        spoofImpl(this);
    }

    public synchronized void restore() {
        restoreImpl(this);
    }

    public static void restoreImpl(Object instance) {
        if (((ClientLaunchIdentity)instance).spoofed) {
            for (Object obj : ((ClientLaunchIdentity)instance).originalProperties.entrySet()) {
                Entry obj2 = (Entry)obj;
                Object obj3 = obj2.getValue();
                if (obj3 == null) {
                    Object key = obj2.getKey();
                    System.clearProperty((String)key);
                } else {
                    Object key2 = obj2.getKey();
                    String str = (String)key2;
                    Object obj4 = obj2.getValue();
                    String str2 = (String)obj4;
                    System.setProperty(str, str2);
                }
            }

            ((ClientLaunchIdentity)instance).originalProperties.clear();
            ((ClientLaunchIdentity)instance).spoofed = false;
        }
    }

    public static void spoofImpl(Object instance) {
        Object obj = instance;
        if (!((ClientLaunchIdentity)instance).spoofed) {
            ((ClientLaunchIdentity)instance).spoofed = true;

            try {
                ClientSupportSnapshot obj2 = ClientSupport8.get();
                Object obj3;
                Object obj4;
                if (obj2 != null) {
                    obj3 = ClientSupportSnapshot.mainCommandImpl(obj2);
                    obj4 = ClientSupportSnapshot.classpathImpl(obj2);
                } else {
                    Path obj5 = FabricLoader.getInstance().getGameDir().toAbsolutePath();
                    Object clientVersionResult = clientVersionImpl();
                    Object clientNameResult = clientNameImpl();
                    Path path = obj5.resolve("assets");
                    String str = String.valueOf(obj5);
                    String str2 = String.valueOf(path);
                    obj3 = ("net.minecraft.client.main.Main --username " + clientNameResult + " --version " + clientVersionResult + " --gameDir " + str + " --assetsDir " + str2 + " --assetIndex " + clientVersionResult + " --userType legacy --versionType release");
                    obj4 = filteredClasspathImpl(obj5, clientVersionResult);
                }

                setRetainedPropertyImpl(obj, "sun.java.command", obj3);
                setRetainedPropertyImpl(obj, "minecraft.launcher.brand", "tlauncher");
                setRetainedPropertyImpl(obj, "minecraft.launcher.version", "2.9");
                setRetainedPropertyImpl(obj, "java.class.path", obj4);
            } catch (RuntimeException failure) {
                ((Logger)LOGGER).debug("Unable to spoof launch identity", failure);
            }
        }
    }

    public static Object filteredClasspathImpl(Object gameDir, Object version) {
        String pathSeparator = File.pathSeparator;
        String property = System.getProperty("java.class.path", "");
        ArrayList list = new ArrayList();
        String str = Pattern.quote(pathSeparator);
        String[] strings = property.split(str);
        int length = Array.getLength(strings);

        for (int i = 0; i < length; i++) {
            Object obj = strings[i];
            if (!((String)obj).isBlank()) {
                Locale root = Locale.ROOT;
                String str2 = ((String)obj).toLowerCase(root);
                boolean flag = false;
                String[] excludedClasspathMarkers = EXCLUDED_CLASSPATH_MARKERS;
                int length2 = Array.getLength(excludedClasspathMarkers);

                for (int i2 = 0; i2 < length2; i2++) {
                    Object obj2 = excludedClasspathMarkers[i2];
                    if (str2.contains((CharSequence)obj2)) {
                        flag = true;
                        break;
                    }
                }

                if (!flag) {
                    String separator = File.separator;
                    String separator2 = File.separator;
                    String str3 = (separator + "mods" + separator2);
                    if (!str2.contains(str3)) {
                        String separator3 = File.separator;
                        String separator4 = File.separator;
                        String str4 = (separator3 + "build" + separator4);
                        if (!str2.contains(str4)) {
                            list.add(obj);
                        }
                    }
                }
            }
        }

        Path obj3 = ((Path)gameDir).resolve("versions").resolve((String)version);
        String str5 = (version + ".jar");
        String str6 = obj3.resolve(str5).toString();
        list.add(str6);
        return String.join(pathSeparator, list);

    }

    public static Object clientVersionImpl() {
        try {
            String launchedVersion = Minecraft.getInstance().getLaunchedVersion();
            if (launchedVersion != null && !launchedVersion.isBlank()) {
                return launchedVersion.strip();
            }
        } catch (RuntimeException runtimeException) {
        }

        return "1.21";
    }

    public static Object clientNameImpl() {
        try {
            String name = Minecraft.getInstance().getUser().getName();
            if (name != null && !name.isBlank()) {
                return name.strip();
            }
        } catch (RuntimeException runtimeException) {
        }

        return "Player";
    }

    public static void setRetainedPropertyImpl(Object instance, Object key, Object value) {
        if (!((ClientLaunchIdentity)instance).originalProperties.containsKey(key)) {
            Map originalProperties = ((ClientLaunchIdentity)instance).originalProperties;
            String property = System.getProperty((String)key);
            originalProperties.put(key, property);
        }

        System.setProperty((String)key, (String)value);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/launch");
        LOGGER = logger;
        String[] excludedClasspathMarkers = new String[]{"veylance", "fabric", "loom", "quilt", ".gradle"};
        EXCLUDED_CLASSPATH_MARKERS = excludedClasspathMarkers;
    }
}
