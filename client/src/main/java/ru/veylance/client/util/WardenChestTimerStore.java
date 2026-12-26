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
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.Base64.Encoder;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WardenChestTimerStore {
    private static final Object LOGGER;
    private static final long MAX_AGE_MILLIS = 21600000L;
    private final Path configPath;
    private final MillisTimer millisTimer22;
    private Object state431;
    private Map table83;
    private String label385;

    public WardenChestTimerStore() {
        String[] obj = new String[0];
        this.configPath = ClientPaths.resolvePath("veylance-warden-chests.properties", obj);
        this.millisTimer22 = new MillisTimer();
        this.table83 = new HashMap();
        this.label385 = "";
    }

    public void load(Minecraft minecraft, WardenWorldState worldState) {
        loadImpl(this, minecraft, worldState);
    }

    public void save(WardenWorldState wardenWorldState) {
        saveImpl(this, wardenWorldState);
    }

    private boolean lmb_save_0(Object obj2) {
        Object obj = this;
        boolean flag = obj2 instanceof String;
        if (!flag) {
            return false;
        }

        String obj3 = (String)obj2;
        String str = ((WardenChestTimerStore)obj).label385;
        return obj3.startsWith(str);
        }

    private static Predicate<Object> resolvePredicate189(WardenChestTimerStore wardenChestTimerStore) {
        return makeReturn229(wardenChestTimerStore);
    }

    private static BiConsumer<String, String> resolveBiConsumer10(Properties properties) {
        return makeReturn230(properties);
    }

    public static void saveImpl(Object instance, Object obj) {
        Object obj2 = instance;
        if (((WardenChestTimerStore)instance).state431 != null && !((WardenChestTimerStore)instance).label385.isEmpty()) {
            long obj3 = System.currentTimeMillis();
            HashMap map = new HashMap();

            for (Object obj4 : ((WardenWorldState)obj).chestsByAnarchy.entrySet()) {
                Entry obj5 = (Entry)obj4;
                Object obj6 = obj5.getValue();

                for (Object obj7 : ((Map)obj6).entrySet()) {
                    Entry obj8 = (Entry)obj7;
                    Object obj9 = obj8.getValue();
                    long openingTimestampMillisResult = WardenChestState.openingTimestampMillisImpl((WardenChestState)obj9);
                    Object obj10 = obj8.getValue();
                    if (WardenChestState.runStep131((WardenChestState)obj10) && Long.compare(openingTimestampMillisResult, obj3) > 0) {
                        String obj11 = ((WardenChestTimerStore)obj2).label385;
                        Object key = obj5.getKey();
                        String str = String.valueOf(key);
                        Object key2 = obj8.getKey();
                        long l = BlockPos.containing((Position)key2).asLong();
                        String str2 = ("" + obj11 + str + "." + l);
                        String str3 = Long.toString(openingTimestampMillisResult);
                        map.put(str2, str3);
                    }
                }
            }

            Map obj12 = ((WardenChestTimerStore)obj2).table83;
            if (!map.equals(obj12)) {
                ((WardenChestTimerStore)obj2).table83 = map;
                Set set = ((Properties)((WardenChestTimerStore)obj2).state431).keySet();
                Predicate pred = resolvePredicate189((WardenChestTimerStore)obj2);
                set.removeIf(pred);
                Object obj13 = ((WardenChestTimerStore)obj2).state431;
                Objects.requireNonNull(obj13);
                BiConsumer biConsumer = resolveBiConsumer10((Properties)obj13);
                map.forEach(biConsumer);

                try {
                    Path configPath = ((WardenChestTimerStore)obj2).configPath;
                    Object obj14 = ((WardenChestTimerStore)obj2).state431;
                    AtomicProperties.store(configPath, (Properties)obj14, "Warden chest opening times by server and anarchy");
                } catch (Throwable failure) {
                    if (!(failure instanceof IOException ioEx)) {
                        throw Exceptions.rethrow(failure);
                    }

                    ((Logger)LOGGER).warn("Cannot save Warden chest timers", ioEx);
                }
            }
        }

    }

    public static void loadImpl(Object instance, Object minecraft, Object worldState) {
        if (((Minecraft)minecraft).getConnection() != null && ((Minecraft)minecraft).getConnection().getServerData() != null) {
            String ip = ((Minecraft)minecraft).getConnection().getServerData().ip;
            Locale root = Locale.ROOT;
            String str = ((resolveObject384(ip.toLowerCase(root))) + ".");
            String str2 = ((WardenChestTimerStore)instance).label385;
            if (!str.equals(str2)) {
                ((WardenChestTimerStore)instance).label385 = str;
                execStep511(instance, worldState);
            } else {
                if (MillisTimer.pollImpl(((WardenChestTimerStore)instance).millisTimer22, 5000L)) {
                    saveImpl(instance, worldState);
                }
            }
        }
    }

    public static Object resolveObject384(Object obj) {
        Encoder obj2 = Base64.getUrlEncoder().withoutPadding();
        Charset utf8 = StandardCharsets.UTF_8;
        byte[] bytes = ((String)obj).getBytes(utf8);
        return obj2.encodeToString(bytes);
    }

    public static void execStep511(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        if (((WardenChestTimerStore)obj).state431 == null) {
            Object obj5 = resolveObject412(obj);
            ((WardenChestTimerStore)obj).state431 = obj5;
        }

        HashMap obj6 = new HashMap();
        ((WardenChestTimerStore)obj).table83 = obj6;
        long l = System.currentTimeMillis();

        for (Object obj7 : ((Properties)((WardenChestTimerStore)obj).state431).stringPropertyNames()) {
            String obj8 = (String)obj7;
            String str = ((WardenChestTimerStore)obj3).label385;
            if (obj8.startsWith(str)) {
                try {
                    int obj9 = ((WardenChestTimerStore)obj3).label385.length();
                    String[] strings = obj8.substring(obj9).split("\\.", 2);
                    if (Array.getLength(strings) == 2) {
                        int obj10 = Integer.parseInt(strings[0]);
                        Vec3 vec = Vec3.atCenterOf(BlockPos.of(Long.parseLong(strings[1])));
                        long l2 = Long.parseLong(((Properties)((WardenChestTimerStore)obj3).state431).getProperty(obj8));
                        List anarchies = WardenAnarchyPresets.ANARCHIES;
                        Integer i = obj10;
                        if (anarchies.contains(i)
                            && WardenChestRoutes.find(vec) != null
                            && Long.compare(l2, l) > 0
                            && Long.compare(l2 - l, 21600000L) <= 0) {
                            WardenWorldState.register_routesImpl(obj4, obj10);
                            Object obj11 = ((Map)WardenWorldState.chestsImpl(obj4, obj10)).get(vec);
                            WardenChestState.restoreOpeningTimestampImpl((WardenChestState)obj11, l2);
                            Map map = ((WardenChestTimerStore)obj3).table83;
                            String str2 = Long.toString(l2);
                            map.put(obj8, str2);
                        }
                    }
                } catch (IllegalArgumentException failure) {
                    ((Logger)LOGGER).warn("Cannot read Warden chest timer {}", obj8, failure);
                }
            }
        }

    }

    public static Object resolveObject412(Object obj) {
        Object obj2 = obj;
        Path configPath = ((WardenChestTimerStore)obj).configPath;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (!Files.isRegularFile(configPath, linkOptionArr)) {
            return new Properties();
        }

        try {
            return AtomicProperties.load(((WardenChestTimerStore)obj2).configPath);
        } catch (Throwable failure) {
            if (!(failure instanceof IllegalArgumentException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj3 = (Exception)failure;
            ((Logger)LOGGER).warn("Cannot read Warden chest timers", obj3);
            return new Properties();
        }

    }

    public static Predicate<Object> makeReturn229(WardenChestTimerStore wardenChestTimerStore) {
        return (_p0) -> WardenChestTimerStore.readValue483(wardenChestTimerStore, _p0);
    }

    public static BiConsumer<String, String> makeReturn230(Properties properties) {
        return (_p0, _p1) -> { properties.setProperty((String)_p0, (String)_p1); };
    }

    public static boolean readValue483(WardenChestTimerStore wardenChestTimerStore, Object obj) {
        return wardenChestTimerStore.lmb_save_0(obj);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/warden-chests");
        LOGGER = logger;
    }

}
