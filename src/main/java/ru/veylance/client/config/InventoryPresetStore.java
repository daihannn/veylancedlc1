package ru.veylance.client.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.client.util.Exceptions;

public final class InventoryPresetStore {
    private static final Object LOGGER;
    public static final InventoryPresetStore INSTANCE;
    private final Path presetDirectory;
    private final Map presetsByName;
    private Object cachedNames;
    private Object activeName;
    private long revision;

    private InventoryPresetStore() {
        String[] obj = new String[0];
        this.presetDirectory = ClientPaths.resolvePath("veylance-inventory-presets", obj);
        this.presetsByName = new HashMap();
    }

    public long revision() {
        Object instance = this;
        return ((InventoryPresetStore)instance).revision;
        }

    public List names() {
        return (List)namesImpl(this);
    }

    public boolean exists(String name_arg) {
        Object instance = this;
        Object name = name_arg;
        Object obj = resolveObject457(instance, name);
        if (((String)obj).isEmpty()) {
            return false;
        }

        Path presetDirectory = ((InventoryPresetStore)instance).presetDirectory;
        String str = (obj + ".properties");
        Path path = presetDirectory.resolve(str);
        LinkOption[] linkOptionArr = new LinkOption[1];
        LinkOption nofollowLinks = LinkOption.NOFOLLOW_LINKS;
        linkOptionArr[0] = nofollowLinks;
        return Files.isRegularFile(path, linkOptionArr);
        }

    public InventoryPreset get(String name) {
        return (InventoryPreset)getImpl(this, name);
    }

    public boolean save(String name, InventoryPreset preset) {
        return saveImpl(this, name, preset);
    }

    public boolean delete(String name) {
        return deleteImpl(this, name);
    }

    public String active() {
        return (String)activeImpl(this);
    }

    public void setActive(String name) {
        setActiveImpl(this, name);
    }

    public InventoryPreset activePreset() {
        return (InventoryPreset)activePresetImpl(this);
    }

    public String freeName(String var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        String str = ConfigProfileStore.sanitizeProfileName((String)obj);
        if (str.isEmpty()) {
            str = "Пресет";
        }

        Object namesResult = namesImpl(instance);
        ArrayList list = new ArrayList((Collection)namesResult);
        Stream stream2 = list.stream();
        Predicate pred = resolvePredicate92(str);
        if (stream2.noneMatch(pred)) {
            return (String)(str);
        }

        int obj2 = 2;

        while (true) {
            String obj3 = (" " + obj2);
            int i = str.length();
            int i2 = obj3.length();
            int i3 = i + i2;
            String str2;
            if (i3 > 24) {
                int obj4 = obj3.length();
                int i4 = 24 - obj4;
                str2 = str.substring(0, i4);
            } else {
                str2 = str;
            }

            String obj5 = ("" + str2 + obj3);
            Stream stream3 = list.stream();
            Predicate pred2 = resolvePredicate77(obj5);
            if (stream3.noneMatch(pred2)) {
                return (String)(obj5);
            }

            obj2++;
        }
        }

    private static boolean lmb_freeName_1(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((String)obj2).equalsIgnoreCase((String)obj);
        }

    private static boolean lmb_freeName_0(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((String)obj2).equalsIgnoreCase((String)obj);
        }

    private static boolean lmb_active_0(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((String)obj2).equalsIgnoreCase((String)obj);
        }

    private static boolean lmb_existingName_0(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((String)obj2).equalsIgnoreCase((String)obj);
        }

    private static boolean lmb_scan_4(String var0_arg) {
        Object obj = var0_arg;
        boolean empty = ConfigProfileStore.sanitizeProfileName((String)obj).isEmpty();
        return !empty;
        }

    private static String lmb_scan_3(String var0_arg) {
        Object obj = var0_arg;
        int i = ((String)obj).length() - 11;
        return (String)(((String)obj).substring(0, i));
        }

    private static boolean lmb_scan_2(String var0_arg) {
        Object obj = var0_arg;
        return ((String)obj).endsWith(".properties");
        }

    private static String lmb_scan_1(Path var0_arg) {
        Object obj = var0_arg;
        return (String)(((Path)obj).getFileName().toString());
        }

    private static boolean lmb_scan_0(Path var0_arg) {
        Object obj = var0_arg;
        LinkOption[] linkOptionArr = new LinkOption[1];
        LinkOption nofollowLinks = LinkOption.NOFOLLOW_LINKS;
        linkOptionArr[0] = nofollowLinks;
        return Files.isRegularFile((Path)obj, linkOptionArr);
        }

    private static Predicate<Path> resolvePredicate16() {
        return ((Predicate)((_p0) -> InventoryPresetStore.readValue610((Path)_p0)));
    }

    private static Function<Path, String> resolveFunction42() {
        return ((Function)((_p0) -> InventoryPresetStore.readValue611((Path)_p0)));
    }

    private static Predicate<String> resolvePredicate156() {
        return ((Predicate)((_p0) -> InventoryPresetStore.readValue612((String)_p0)));
    }

    private static Function<String, String> resolveFunction84() {
        return ((Function)((_p0) -> InventoryPresetStore.readValue613((String)_p0)));
    }

    private static Predicate<String> resolvePredicate179() {
        return ((Predicate)((_p0) -> InventoryPresetStore.readValue614((String)_p0)));
    }

    private static Predicate<String> resolvePredicate180(String str) {
        return makeReturn322(str);
    }

    private static Predicate<String> resolvePredicate86(String str) {
        return makeReturn323(str);
    }

    private static Predicate<String> resolvePredicate92(String str) {
        return makeReturn324(str);
    }

    private static Predicate<String> resolvePredicate77(String str) {
        return makeReturn325(str);
    }

    public static Object activeImpl(Object instance) {
        Object obj = instance;
        if (((InventoryPresetStore)instance).activeName == null) {
            try {
                Object obj2 = resolveObject256(obj);
                LinkOption[] linkOptionArr = new LinkOption[0];
                boolean regularFile = Files.isRegularFile((Path)obj2, linkOptionArr);
                String str;
                if (regularFile) {
                    str = Files.readString((Path)resolveObject256(obj)).strip();
                } else {
                    str = "";
                }

                Stream obj3 = ((List)namesImpl(obj)).stream();
                Predicate pred = resolvePredicate86(str);
                Object obj4 = obj3.filter(pred).findFirst().orElse("");
                String activeName = (String)obj4;
                ((InventoryPresetStore)obj).activeName = activeName;
            } catch (Throwable failure) {
                if (!(failure instanceof IOException ioEx)) {
                    throw Exceptions.rethrow(failure);
                }

                ((InventoryPresetStore)instance).activeName = "";
            }
        }

        return ((InventoryPresetStore)instance).activeName;

    }

    public static boolean deleteImpl(Object instance, Object name) {
        Object obj = resolveObject457(instance, name);
        if (((String)obj).isEmpty()) {
            return false;
        }

        Path presetDirectory = ((InventoryPresetStore)instance).presetDirectory;
        String str = (obj + ".properties");
        Path path = presetDirectory.resolve(str);
        LinkOption[] linkOptionArr = new LinkOption[1];
        LinkOption nofollowLinks = LinkOption.NOFOLLOW_LINKS;
        linkOptionArr[0] = nofollowLinks;
        if (!Files.isRegularFile(path, linkOptionArr)) {
            return false;
        }

        try {
            Files.delete(path);
        } catch (Throwable failure) {
            if (failure instanceof IOException ioEx) {
                ((Logger)LOGGER).warn("Unable to delete inventory preset {}", obj, ioEx);
                return false;
            }

            throw Exceptions.rethrow(failure);
        }

        ((InventoryPresetStore)instance).presetsByName.remove(obj);
        ((InventoryPresetStore)instance).cachedNames = null;
        Object activeResult = activeImpl(instance);
        if (((String)obj).equalsIgnoreCase((String)activeResult)) {
            setActiveImpl(instance, "");
        }

        long revision = ((InventoryPresetStore)instance).revision + 1L;
        ((InventoryPresetStore)instance).revision = revision;
        return true;

    }

    public static Object getImpl(Object instance, Object name) {
        Object obj = instance;
        Object obj2 = resolveObject457(instance, name);
        if (((String)obj2).isEmpty()) {
            return null;
        }

        Object obj3 = ((InventoryPresetStore)instance).presetsByName.get(obj2);
        InventoryPreset inventoryPreset = (InventoryPreset)obj3;
        if (inventoryPreset != null) {
            return inventoryPreset;
        }

        Path presetDirectory = ((InventoryPresetStore)instance).presetDirectory;
        String str = (obj2 + ".properties");
        Path path = presetDirectory.resolve(str);
        LinkOption[] linkOptionArr = new LinkOption[1];
        LinkOption nofollowLinks = LinkOption.NOFOLLOW_LINKS;
        linkOptionArr[0] = nofollowLinks;
        if (!Files.isRegularFile(path, linkOptionArr)) {
            return null;
        }

        try {
            InventoryPreset obj4 = InventoryPreset.fromProperties(AtomicProperties.load(path));
            ((InventoryPresetStore)obj).presetsByName.put(obj2, obj4);
            return obj4;
        } catch (Throwable failure) {
            if (!(failure instanceof IllegalArgumentException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj5 = (Exception)failure;
            ((Logger)LOGGER).warn("Unable to read inventory preset {}", obj2, obj5);
            return null;
        }

    }

    public static boolean saveImpl(Object instance, Object name, Object preset) {
        Object obj = instance;
        Object obj2 = preset;
        Object obj3 = resolveObject457(instance, name);
        if (!((String)obj3).isEmpty() && preset != null) {
            try {
                Path presetDirectory = ((InventoryPresetStore)obj).presetDirectory;
                String str = (obj3 + ".properties");
                Path path = presetDirectory.resolve(str);
                Object toPropertiesResult = InventoryPreset.toPropertiesImpl(obj2);
                AtomicProperties.store(path, (Properties)toPropertiesResult, "Veylance inventory preset");
            } catch (Throwable failure) {
                if (failure instanceof IOException ioEx) {
                    ((Logger)LOGGER).warn("Unable to save inventory preset {}", obj3, ioEx);
                    return false;
                }

                throw Exceptions.rethrow(failure);
            }

            ((InventoryPresetStore)instance).presetsByName.put(obj3, preset);
            ((InventoryPresetStore)instance).cachedNames = null;
            long revision = ((InventoryPresetStore)instance).revision + 1L;
            ((InventoryPresetStore)instance).revision = revision;
            return true;
        } else {
            return false;
        }

    }

    public static Object activePresetImpl(Object instance) {
        Object activeResult = activeImpl(instance);
        boolean empty = ((String)activeResult).isEmpty();
        Object obj;
        if (empty) {
            obj = null;
        } else {
            obj = getImpl(instance, activeResult);
        }

        return obj;
    }

    public static Object namesImpl(Object instance) {
        if (((InventoryPresetStore)instance).cachedNames == null) {
            Object cachedNames = resolveObject597(instance);
            ((InventoryPresetStore)instance).cachedNames = cachedNames;
        }

        return ((InventoryPresetStore)instance).cachedNames;
    }

    public static void setActiveImpl(Object instance, Object name) {
        Object obj = instance;
        Object activeName;
        if (name != null && !((String)name).isEmpty()) {
            activeName = resolveObject457(instance, name);
        } else {
            activeName = "";
        }

        ((InventoryPresetStore)instance).activeName = activeName;

        try {
            Path presetDirectory = ((InventoryPresetStore)obj).presetDirectory;
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(presetDirectory, fileAttributeArr);
            Object obj2 = resolveObject256(obj);
            OpenOption[] openOptionArr = new OpenOption[0];
            Files.writeString((Path)obj2, (CharSequence)activeName, openOptionArr);
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }

            ((Logger)LOGGER).warn("Unable to remember the active inventory preset", ioEx);
        }

        long revision = ((InventoryPresetStore)instance).revision + 1L;
        ((InventoryPresetStore)instance).revision = revision;

    }

    public static Object resolveObject256(Object obj) {
        return ((InventoryPresetStore)obj).presetDirectory.resolve(".active");
    }

    public static Object resolveObject457(Object obj, Object obj2) {
        String obj3 = ConfigProfileStore.sanitizeProfileName((String)obj2);
        if (obj3.isEmpty()) {
            return "";
        }

        Stream obj4 = ((List)namesImpl(obj)).stream();
        Predicate pred = resolvePredicate180(obj3);
        Object obj5 = obj4.filter(pred).findFirst().orElse(obj3);
        return (String)obj5;
    }

    public static Object resolveObject597(Object obj) {
        Object obj2 = obj;
        Path presetDirectory = ((InventoryPresetStore)obj).presetDirectory;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (!Files.isDirectory(presetDirectory, linkOptionArr)) {
            return List.of();
        }

        try (Stream stream = Files.list(((InventoryPresetStore)obj2).presetDirectory)) {
            Predicate obj3 = resolvePredicate16();
            Stream stream2 = stream.filter(obj3);
            Function func = resolveFunction42();
            Stream stream3 = stream2.map(func);
            Predicate pred = resolvePredicate156();
            Stream stream4 = stream3.filter(pred);
            Function func2 = resolveFunction84();
            Stream stream5 = stream4.map(func2);
            Predicate pred2 = resolvePredicate179();
            Stream stream6 = stream5.filter(pred2);
            Comparator caseInsensitiveOrder = String.CASE_INSENSITIVE_ORDER;
            return stream6.sorted(caseInsensitiveOrder).toList();
        } catch (Throwable failure3) {
            if (failure3 instanceof IOException ioEx) {
                ((Logger)LOGGER).warn("Unable to list inventory presets", ioEx);
                return List.of();
            } else {
                throw Exceptions.rethrow(failure3);
            }
        }


    }

    public static Predicate<String> makeReturn322(String str) {
        return (_p0) -> InventoryPresetStore.readValue615(str, (String)_p0);
    }

    public static Predicate<String> makeReturn323(String str) {
        return (_p0) -> InventoryPresetStore.readValue617(str, (String)_p0);
    }

    public static Predicate<String> makeReturn324(String str) {
        return (_p0) -> InventoryPresetStore.readValue618(str, (String)_p0);
    }

    public static Predicate<String> makeReturn325(String str) {
        return (_p0) -> InventoryPresetStore.readValue619(str, (String)_p0);
    }

    public static boolean readValue610(Path path) {
        return lmb_scan_0(path);
    }

    public static String readValue611(Path path) {
        return lmb_scan_1(path);
    }

    public static boolean readValue612(String str) {
        return lmb_scan_2(str);
    }

    public static String readValue613(String str) {
        return lmb_scan_3(str);
    }

    public static boolean readValue614(String str) {
        return lmb_scan_4(str);
    }

    public static boolean readValue615(String str, String str2) {
        return lmb_existingName_0(str, str2);
    }

    public static boolean readValue617(String str, String str2) {
        return lmb_active_0(str, str2);
    }

    public static boolean readValue618(String str, String str2) {
        return lmb_freeName_0(str, str2);
    }

    public static boolean readValue619(String str, String str2) {
        return lmb_freeName_1(str, str2);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/inventory-presets");
        LOGGER = logger;
        InventoryPresetStore instance = new InventoryPresetStore();
        INSTANCE = instance;
    }

}
