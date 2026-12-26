package ru.veylance.client.util;
import ru.veylance.client.config.AtomicProperties;
import ru.veylance.client.config.ClientPaths;

import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.Base64.Decoder;
import java.util.Base64.Encoder;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WardenHomeStore {
    private static final Object LOGGER;
    private final Path configPath;
    private Object state450;
    private String label388;

    public WardenHomeStore() {
        String[] obj = new String[0];
        this.configPath = ClientPaths.resolvePath("veylance-warden-homes.properties", obj);
        this.label388 = "";
    }

    public boolean load(Minecraft mc, WardenWorldState wardenWorldState) {
        return loadImpl(this, mc, wardenWorldState);
    }

    private boolean lmb_save_0(Object obj2) {
        Object obj = this;
        boolean flag = obj2 instanceof String;
        if (!flag) {
            return false;
        }

        String obj3 = (String)obj2;
        String str = ((WardenHomeStore)obj).label388;
        return obj3.startsWith(str);
        }

    private void lmb_load_0(WardenWorldState var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        execStep650(obj, obj2);
        }

    private static Runnable resolveRunnable97(WardenHomeStore wardenHomeStore, WardenWorldState wardenWorldState) {
        return makeReturn169(wardenHomeStore, wardenWorldState);
    }

    private static IntPredicate resolveIntPredicate() {
        return ((IntPredicate)((_p0) -> Character.isWhitespace(_p0)));
    }

    private static String buildText117(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    private static Predicate<Object> resolvePredicate57(WardenHomeStore wardenHomeStore) {
        return makeReturn170(wardenHomeStore);
    }

    public static boolean loadImpl(Object instance, Object obj, Object obj2) {
        Object obj3 = instance;
        Object obj4 = obj2;
        if (((Minecraft)obj).player != null && ((Minecraft)obj).getConnection() != null && ((Minecraft)obj).getConnection().getServerData() != null) {
            String ip = ((Minecraft)obj).getConnection().getServerData().ip;
            Locale root = Locale.ROOT;
            Object obj5 = resolveObject307(ip.toLowerCase(root));
            String str = String.valueOf(((Minecraft)obj).player.getUUID());
            String str2 = (obj5 + "." + str + ".");
            String str3 = ((WardenHomeStore)instance).label388;
            if (str2.equals(str3)) {
                return false;
            }

            ((WardenHomeStore)instance).label388 = str2;
            if (((WardenHomeStore)instance).state450 == null) {
                Object obj6 = resolveObject349(instance);
                ((WardenHomeStore)instance).state450 = obj6;
            }

            ((WardenWorldState)obj2).homesByAnarchy.clear();

            for (Object obj7 : ((Properties)((WardenHomeStore)instance).state450).stringPropertyNames()) {
                String obj8 = (String)obj7;
                String str4 = ((WardenHomeStore)obj3).label388;
                if (obj8.startsWith(str4)) {
                    String property = ((Properties)((WardenHomeStore)obj3).state450).getProperty(obj8);
                    execStep724(obj3, obj4, obj8, property);
                }
            }

            Runnable obj9 = resolveRunnable97((WardenHomeStore)obj3, (WardenWorldState)obj4);
            WardenWorldState.setHomeChangeListenerImpl(obj4, obj9);
            return true;
        } else {
            return false;
        }
    }

    public static Object resolveObject307(Object obj) {
        Encoder obj2 = Base64.getUrlEncoder().withoutPadding();
        Charset utf8 = StandardCharsets.UTF_8;
        byte[] bytes = ((String)obj).getBytes(utf8);
        return obj2.encodeToString(bytes);
    }

    public static Object resolveObject349(Object obj) {
        Object obj2 = obj;
        Path configPath = ((WardenHomeStore)obj).configPath;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (!Files.isRegularFile(configPath, linkOptionArr)) {
            return new Properties();
        }

        try {
            return AtomicProperties.load(((WardenHomeStore)obj2).configPath);
        } catch (Throwable failure) {
            if (!(failure instanceof IllegalArgumentException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj3 = (Exception)failure;
            ((Logger)LOGGER).warn("Cannot read Warden homes", obj3);
            return new Properties();
        }

    }

    public static void execStep650(Object obj, Object obj2) {
        Object obj3 = obj;
        if (((WardenHomeStore)obj).state450 != null && !((WardenHomeStore)obj).label388.isEmpty()) {
            Set obj4 = ((Properties)((WardenHomeStore)obj).state450).keySet();
            Predicate pred = resolvePredicate57((WardenHomeStore)obj);
            obj4.removeIf(pred);

            for (Object obj5 : ((WardenWorldState)obj2).homesByAnarchy.values()) {
                for (Object obj6 : (List)obj5) {
                    WardenHome obj7 = (WardenHome)obj6;
                    Object positionResult = WardenHome.positionImpl(obj7);
                    String str = ((WardenHomeStore)obj3).label388;
                    int anarchyResult = WardenHome.anarchyImpl(obj7);
                    Object obj8 = resolveObject307(WardenHome.nameImpl(obj7));
                    String str2 = ("" + str + anarchyResult + "." + obj8);
                    Object obj9 = ((WardenHomeStore)obj3).state450;
                    double x = ((Vec3)positionResult).x;
                    double y = ((Vec3)positionResult).y;
                    double z = ((Vec3)positionResult).z;
                    String str3 = (x + "," + y + "," + z);
                    ((Properties)obj9).setProperty(str2, str3);
                }
            }

            try {
                Path configPath = ((WardenHomeStore)obj3).configPath;
                Object obj10 = ((WardenHomeStore)obj3).state450;
                AtomicProperties.store(configPath, (Properties)obj10, "Warden homes by server, account and anarchy");
            } catch (Throwable failure) {
                if (!(failure instanceof IOException ioEx)) {
                    throw Exceptions.rethrow(failure);
                }

                ((Logger)LOGGER).warn("Cannot save Warden homes", ioEx);
            }
        }

    }

    public static void execStep724(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj;
        Object obj6 = obj2;
        Object obj7 = obj3;
        Object obj8 = obj4;

        try {
            int obj9 = ((WardenHomeStore)obj5).label388.length();
            String[] strings = ((String)obj7).substring(obj9).split("\\.", 2);
            String[] strings2 = ((String)obj8).split(",");
            if (Array.getLength(strings) == 2 && Array.getLength(strings2) == 3) {
                int obj10 = Integer.parseInt(strings[0]);
                Decoder urlDecoder = Base64.getUrlDecoder();
                Object obj11 = strings[1];
                byte[] bytes = urlDecoder.decode((String)obj11);
                Charset utf8 = StandardCharsets.UTF_8;
                String str = buildText117(bytes, utf8);
                double d = Double.parseDouble(strings2[0]);
                double d2 = Double.parseDouble(strings2[1]);
                double d3 = Double.parseDouble(strings2[2]);
                if (!str.isBlank()) {
                    IntStream obj12 = str.chars();
                    IntPredicate intPredicate = resolveIntPredicate();
                    if (!obj12.anyMatch(intPredicate) && Double.isFinite(d) && Double.isFinite(d2) && Double.isFinite(d3)) {
                        Object homesResult = WardenWorldState.homesImpl(obj6, obj10);
                        Vec3 vec3 = new Vec3(d, d2, d3);
                        MillisTimer millisTimer = new MillisTimer();
                        WardenHome wardenHome = new WardenHome(str, vec3, obj10, millisTimer);
                        ((List)homesResult).add(wardenHome);
                        return;
                    }
                }

                return;
            }
        } catch (IllegalArgumentException failure) {
            ((Logger)LOGGER).warn("Cannot read Warden home {}", obj3, failure);
        }

    }

    public static Runnable makeReturn169(WardenHomeStore wardenHomeStore, WardenWorldState wardenWorldState) {
        return () -> { WardenHomeStore.writeValue250(wardenHomeStore, wardenWorldState); };
    }

    public static Predicate<Object> makeReturn170(WardenHomeStore wardenHomeStore) {
        return (_p0) -> WardenHomeStore.readValue406(wardenHomeStore, _p0);
    }

    public static void writeValue250(WardenHomeStore wardenHomeStore, WardenWorldState wardenWorldState) {
        wardenHomeStore.lmb_load_0(wardenWorldState);
    }

    public static boolean readValue406(WardenHomeStore wardenHomeStore, Object obj) {
        return wardenHomeStore.lmb_save_0(obj);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/warden-homes");
        LOGGER = logger;
    }

}
