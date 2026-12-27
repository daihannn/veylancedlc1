package ru.veylance.client.config;
import ru.veylance.client.gui.ClickGuiSettings;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.hud.HudSettings;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ThemeManager;
import ru.veylance.client.module.misc.UnhookModule;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.CopyOption;
import java.nio.file.StandardCopyOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileAttribute;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;
import java.util.UUID;
import java.security.MessageDigest;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.client.util.Exceptions;

public final class ConfigProfileStore {
    private static final String PROFILE_EXTENSION = ".vey";
    private static final String LEGACY_PROFILE_EXTENSION = ".properties";
    private static final Object LOGGER;
    public static final ConfigProfileStore INSTANCE;
    private final Path profileDirectory;
    private long changeCounter;

    private ConfigProfileStore() {
        String[] obj = new String[0];
        this.profileDirectory = ClientPaths.resolvePath("veylance-hud-presets", obj);
        migrateLegacyProfiles();
    }

    private void migrateLegacyProfiles() {
        try {
            if (!Files.isDirectory(profileDirectory)) return;
            try (Stream<Path> files = Files.list(profileDirectory)) {
                files.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(LEGACY_PROFILE_EXTENSION))
                    .forEach(path -> {
                        String fileName = path.getFileName().toString();
                        String base = fileName.substring(0, fileName.length() - LEGACY_PROFILE_EXTENSION.length());
                        String safe = sanitizeProfileNameImpl(base).toString();
                        if (safe.isEmpty()) return;
                        Path target = profileDirectory.resolve(safe + PROFILE_EXTENSION);
                        try {
                            if (!Files.exists(target)) Files.copy(path, target, StandardCopyOption.COPY_ATTRIBUTES);
                        } catch (IOException failure) {
                            ((Logger)LOGGER).warn("Unable to migrate legacy profile {}", path, failure);
                        }
                    });
            }
        } catch (IOException failure) {
            ((Logger)LOGGER).warn("Unable to scan legacy profiles", failure);
        }
    }

    public long getChangeCounter() {
        Object instance = this;
        return ((ConfigProfileStore)instance).changeCounter;
        }

    public Path profileDirectory() {
        return (Path)profileDirectoryImpl(this);
    }

    public static String sanitizeProfileName(String str) {
        return (String)sanitizeProfileNameImpl(str);
    }

    public List names() {
        return (List)namesImpl(this);
    }

    public boolean save(String str) {
        return saveImpl(this, str);
    }

    public boolean load(String str) {
        return loadImpl(this, str);
    }

    public boolean delete(String str) {
        return deleteImpl(this, str);
    }

    public String active() {
        return (String)activeImpl(this);
    }

    /** Stable local exchange code derived from the profile contents. It never leaves the machine. */
    public String localCode(String name) {
        String safe = sanitizeProfileName(name);
        if (safe.isEmpty()) return "";
        try {
            byte[] data = Files.readAllBytes(profileDirectory.resolve(safe + PROFILE_EXTENSION));
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(data);
            StringBuilder code = new StringBuilder("VEY-");
            for (int i = 0; i < 2; i++) code.append(String.format(Locale.ROOT, "%02X", digest[i] & 0xFF));
            return code.toString();
        } catch (IOException | java.security.NoSuchAlgorithmException failure) {
            return "";
        }
    }

    public String profileForLocalCode(String code) {
        if (code == null || !code.matches("VEY-[A-F0-9]{4}")) return "";
        for (Object value : names()) {
            String name = String.valueOf(value);
            if (code.equalsIgnoreCase(localCode(name))) return name;
        }
        return "";
    }

    public void rememberActiveProfile(String var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = instance;
        Object obj3 = resolveObject33(instance, obj);

        try {
            Path obj4 = ((ConfigProfileStore)obj2).profileDirectory;
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(obj4, fileAttributeArr);
            Object obj5 = resolveObject368(obj2);
            OpenOption[] openOptionArr = new OpenOption[0];
            Files.writeString((Path)obj5, (CharSequence)obj3, openOptionArr);
            long l = ((ConfigProfileStore)obj2).changeCounter + 1L;
            ((ConfigProfileStore)obj2).changeCounter = l;
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }

            ((Logger)LOGGER).warn("Unable to remember active profile", ioEx);
        }

        }

    public long modifiedTime(String str) {
        return modifiedTimeImpl(this, str);
    }

    public long size(String var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = instance;
        Object obj3 = resolveObject33(instance, obj);

        try {
            boolean empty = ((String)obj3).isEmpty();
            long l;
            if (empty) {
                l = 0L;
            } else {
                Path obj4 = ((ConfigProfileStore)obj2).profileDirectory;
                String str = (obj3 + PROFILE_EXTENSION);
                l = Files.size(obj4.resolve(str));
            }

            return l;
        } catch (Throwable failure) {
            if (failure instanceof IOException ioEx) {
                return 0L;
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

        }

    public long created(String var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = instance;
        Object obj3 = resolveObject33(instance, obj);
        if (((String)obj3).isEmpty()) {
            return 0L;
        }

        try {
            Path obj4 = ((ConfigProfileStore)obj2).profileDirectory;
            String str = (obj3 + PROFILE_EXTENSION);
            Path path = obj4.resolve(str);
            Class<BasicFileAttributes> clazz = BasicFileAttributes.class;
            LinkOption[] linkOptionArr = new LinkOption[0];
            BasicFileAttributes basicFileAttributes = Files.readAttributes(path, clazz, linkOptionArr);
            return basicFileAttributes.creationTime().toMillis();
        } catch (Throwable failure) {
            if (failure instanceof IOException ioEx) {
                return modifiedTimeImpl(instance, obj);
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

        }

    public int enabledModuleCount(String var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = instance;
        Object obj3 = resolveObject33(instance, obj);
        if (((String)obj3).isEmpty()) {
            return 0;
        }

        try {
            Path obj4 = ((ConfigProfileStore)obj2).profileDirectory;
            String str = (obj3 + PROFILE_EXTENSION);
            Properties properties = AtomicProperties.load(obj4.resolve(str));
            int i = 0;

            for (Object obj5 : ModuleRegistry.INSTANCE.getModules()) {
                ClientModule obj6 = (ClientModule)obj5;
                String id = obj6.getId();
                String str2 = ("modules." + id + ".enabled");
                String property = properties.getProperty(str2);
                if (property == null ? obj6.isEnabledByDefault() && obj6.isStatePersistent() : "true".equals(property)) {
                    i++;
                }
            }

            return i;
        } catch (Throwable failure) {
            if (!(failure instanceof IllegalArgumentException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj7 = (Exception)failure;
            return 0;
        }

        }

    public int boundKeyCount(String var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = instance;
        Object obj3 = resolveObject33(instance, obj);
        if (((String)obj3).isEmpty()) {
            return 0;
        }

        try {
            Path obj4 = ((ConfigProfileStore)obj2).profileDirectory;
            String str = (obj3 + PROFILE_EXTENSION);
            Properties properties = AtomicProperties.load(obj4.resolve(str));
            int i = 0;

            for (Object obj5 : properties.stringPropertyNames()) {
                String obj6 = (String)obj5;
                if (obj6.startsWith("modules.") && obj6.endsWith(".bind")) {
                    String property = properties.getProperty(obj6);
                    if (!"-1".equals(property)) {
                        i++;
                    }
                }
            }

            return i;
        } catch (Throwable failure) {
            if (!(failure instanceof IllegalArgumentException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj7 = (Exception)failure;
            return 0;
        }

        }

    public String readProfile(String str) {
        return (String)readProfileImpl(this, str);
    }

    public String importProfile(String str, String str2) {
        return (String)importProfileImpl(this, str, str2);
    }

    public String resolveLabel29(String var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = resolveObject33(obj, obj2);
        if (((String)obj3).isEmpty()) {
            return (String)("");
        }

        Object obj4 = readProfileImpl(obj, obj3);
        return (String)(importProfileImpl(obj, obj4, obj3));
        }

    public String date(String var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = instance;
        Object obj3 = resolveObject33(instance, obj);
        if (((String)obj3).isEmpty()) {
            return (String)("Saved locally");
        }

        try {
            DateTimeFormatter obj4 = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            ZoneId zoneId = ZoneId.systemDefault();
            DateTimeFormatter dateTimeFormatter = obj4.withZone(zoneId);
            Path path = ((ConfigProfileStore)obj2).profileDirectory;
            String str = (obj3 + PROFILE_EXTENSION);
            Path path2 = path.resolve(str);
            LinkOption[] linkOptionArr = new LinkOption[0];
            Instant instant = Files.getLastModifiedTime(path2, linkOptionArr).toInstant();
            return (String)(dateTimeFormatter.format(instant));
        } catch (Throwable failure) {
            if (failure instanceof IOException ioEx) {
                return (String)("Saved locally");
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

        }

    private static boolean lmb_free0_1(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((String)obj2).equalsIgnoreCase((String)obj);
        }

    private static boolean lmb_free0_0(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((String)obj2).equalsIgnoreCase((String)obj);
        }

    private static boolean lmb_active_0(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((String)obj2).equalsIgnoreCase((String)obj);
        }

    private static boolean lmb_save_0(String var0_arg) {
        Object obj = var0_arg;
        return ((String)obj).startsWith("expanded") || ((String)obj).startsWith("choice-closed");
        }

    private static boolean lmb_existingName_0(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((String)obj2).equalsIgnoreCase((String)obj);
        }

    private static boolean lmb_names_4(String var0_arg) {
        Object obj = var0_arg;
        boolean empty = ((String)sanitizeProfileNameImpl(obj)).isEmpty();
        return !empty;
        }

    private static String lmb_names_3(String var0_arg) {
        Object obj = var0_arg;
        int i = ((String)obj).length() - PROFILE_EXTENSION.length();
        return (String)(((String)obj).substring(0, i));
        }

    private static boolean lmb_names_2(String var0_arg) {
        Object obj = var0_arg;
        return ((String)obj).endsWith(PROFILE_EXTENSION);
        }

    private static String lmb_names_1(Path var0_arg) {
        Object obj = var0_arg;
        return (String)(((Path)obj).getFileName().toString());
        }

    private static boolean lmb_names_0(Path var0_arg) {
        Object obj = var0_arg;
        LinkOption[] linkOptionArr = new LinkOption[1];
        LinkOption nofollowLinks = LinkOption.NOFOLLOW_LINKS;
        linkOptionArr[0] = nofollowLinks;
        return Files.isRegularFile((Path)obj, linkOptionArr);
        }

    private static Predicate<Path> resolvePredicate149() {
        return ((Predicate)((_p0) -> ConfigProfileStore.readValue256((Path)_p0)));
    }

    private static Function<Path, String> resolveFunction22() {
        return ((Function)((_p0) -> ConfigProfileStore.readValue257((Path)_p0)));
    }

    private static Predicate<String> resolvePredicate47() {
        return ((Predicate)((_p0) -> ConfigProfileStore.readValue258((String)_p0)));
    }

    private static Function<String, String> resolveFunction34() {
        return ((Function)((_p0) -> ConfigProfileStore.readValue259((String)_p0)));
    }

    private static Predicate<String> resolvePredicate117() {
        return ((Predicate)((_p0) -> ConfigProfileStore.readValue260((String)_p0)));
    }

    private static Predicate<String> resolvePredicate221(String str) {
        return makeReturn50(str);
    }

    private static Predicate<String> resolvePredicate134() {
        return ((Predicate)((_p0) -> ConfigProfileStore.readValue263((String)_p0)));
    }

    private static Consumer<String> resolveConsumer6(Properties properties) {
        return makeReturn51(properties);
    }

    private static Predicate<String> resolvePredicate145(String str) {
        return makeReturn52(str);
    }

    private static Predicate<String> resolvePredicate162(String str) {
        return makeReturn53(str);
    }

    private static Predicate<String> resolvePredicate214(String str) {
        return makeReturn54(str);
    }

    public static Object activeImpl(Object instance) {
        Object obj = instance;

        try {
            Object obj2 = resolveObject368(obj);
            LinkOption[] linkOptionArr = new LinkOption[0];
            boolean regularFile = Files.isRegularFile((Path)obj2, linkOptionArr);
            String str;
            if (regularFile) {
                str = Files.readString((Path)resolveObject368(obj)).strip();
            } else {
                str = "";
            }

            Stream obj3 = ((List)namesImpl(obj)).stream();
            Predicate pred = resolvePredicate145(str);
            Object obj4 = obj3.filter(pred).findFirst().orElse("");
            return (String)obj4;
        } catch (Throwable failure) {
            if (failure instanceof IOException ioEx) {
                return "";
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static boolean deleteImpl(Object instance, Object obj) {
        Object obj2 = instance;
        Object obj3 = resolveObject33(instance, obj);
        if (((String)obj3).isEmpty()) {
            return false;
        }

        Path obj4 = ((ConfigProfileStore)instance).profileDirectory;
        String str = (obj3 + PROFILE_EXTENSION);
        Path path = obj4.resolve(str);
        LinkOption[] linkOptionArr = new LinkOption[1];
        LinkOption nofollowLinks = LinkOption.NOFOLLOW_LINKS;
        linkOptionArr[0] = nofollowLinks;
        if (!Files.isRegularFile(path, linkOptionArr)) {
            return false;
        }

        try {
            Path obj5 = ((ConfigProfileStore)obj2).profileDirectory.resolve(".deleted");
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(obj5, fileAttributeArr);
            long l = System.currentTimeMillis();
            String str2 = String.valueOf(UUID.randomUUID());
            String str3 = ("-" + l + "-" + str2);
            String str4 = ("" + obj3 + str3 + PROFILE_EXTENSION);
            Path path2 = obj5.resolve(str4);
            CopyOption[] copyOptionArr = new CopyOption[0];
            Files.move(path, path2, copyOptionArr);
            Path path3 = ((ConfigProfileStore)obj2).profileDirectory;
            String str5 = (obj3 + ".gui");
            Path path4 = path3.resolve(str5);
            LinkOption[] linkOptionArr2 = new LinkOption[1];
            LinkOption nofollowLinks2 = LinkOption.NOFOLLOW_LINKS;
            linkOptionArr2[0] = nofollowLinks2;
            if (Files.isRegularFile(path4, linkOptionArr2)) {
                try {
                    String obj6 = ("" + obj3 + str3 + ".gui");
                    Path path5 = obj5.resolve(obj6);
                    CopyOption[] copyOptionArr2 = new CopyOption[0];
                    Files.move(path4, path5, copyOptionArr2);
                } catch (Throwable failure) {
                    if (!(failure instanceof IOException ioEx)) {
                        throw Exceptions.rethrow(failure);
                    }

                    ((Logger)LOGGER).warn("Unable to archive legacy GUI sidecar", ioEx);
                }
            }

            long obj7 = ((ConfigProfileStore)obj2).changeCounter + 1L;
            ((ConfigProfileStore)obj2).changeCounter = obj7;
            return true;
        } catch (Throwable failure2) {
            if (failure2 instanceof IOException ioEx2) {
                ((Logger)LOGGER).warn("Unable to remove profile {}", obj3, ioEx2);
                return false;
            } else {
                throw Exceptions.rethrow(failure2);
            }
        }

    }

    public static boolean loadImpl(Object instance, Object obj) {
        Object obj2 = instance;
        if (UnhookModule.check149()) {
            return false;
        }

        Object obj3 = resolveObject33(instance, obj);
        if (((String)obj3).isEmpty()) {
            return false;
        }

        Path obj4 = ((ConfigProfileStore)instance).profileDirectory;
        String str = (obj3 + PROFILE_EXTENSION);
        Path path = obj4.resolve(str);
        LinkOption[] linkOptionArr = new LinkOption[1];
        LinkOption nofollowLinks = LinkOption.NOFOLLOW_LINKS;
        linkOptionArr[0] = nofollowLinks;
        if (!Files.isRegularFile(path, linkOptionArr)) {
            return false;
        }

        Properties properties = new Properties();

        Object obj6;
        Object obj7;
        Object obj8;
        try {
            Properties obj5 = AtomicProperties.load(path);
            String property = obj5.getProperty("profile.version");
            if (property != null && !property.equals("2")) {
                return false;
            }

            obj6 = resolveObject369(obj5, "modules.");
            obj7 = resolveObject369(obj5, "gui.");
            obj8 = resolveObject369(obj5, "themes.");

            for (Object obj9 : obj5.stringPropertyNames()) {
                String obj10 = (String)obj9;
                if (!obj10.startsWith("modules.") && !obj10.startsWith("gui.") && !obj10.startsWith("themes.") && !obj10.startsWith("profile.")) {
                    String property3 = obj5.getProperty(obj10);
                    properties.setProperty(obj10, property3);
                }
            }

            Path obj11 = ((ConfigProfileStore)obj2).profileDirectory;
            String str2 = (obj3 + ".gui");
            Path path2 = obj11.resolve(str2);
            if (property == null && ((Properties)obj7).isEmpty()) {
                LinkOption[] obj12 = new LinkOption[1];
                LinkOption nofollowLinks2 = LinkOption.NOFOLLOW_LINKS;
                obj12[0] = nofollowLinks2;
                if (Files.isRegularFile(path2, obj12)) {
                    Properties obj13 = AtomicProperties.load(path2);
                    obj7 = ClickGuiSettings.INSTANCE.toProperties();

                    for (Object obj14 : List.of("scale", "scaleVersion")) {
                        String obj15 = (String)obj14;
                        if (obj13.containsKey(obj15)) {
                            String property2 = obj13.getProperty(obj15);
                            ((Properties)obj7).setProperty(obj15, property2);
                        }
                    }
                }
            }
        } catch (Throwable failure) {
            if (!(failure instanceof IllegalArgumentException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj17 = (Exception)failure;
            ((Logger)LOGGER).warn("Unable to read profile {}", obj3, obj17);
            return false;
        }

        Properties obj16 = ModuleRegistry.INSTANCE.resolveProperties2();
        Properties properties2 = HudSettings.INSTANCE.toProperties();
        Properties properties3 = ClickGuiSettings.INSTANCE.toProperties();
        Properties properties4 = ThemeManager.INSTANCE.toProperties();

        try {
            HudSettings.INSTANCE.loadAndSaveProperties(properties);
            if (!((Properties)obj7).isEmpty()) {
                ClickGuiSettings.INSTANCE.applyAndSaveProperties((Properties)obj7);
            }

            if (!((Properties)obj8).isEmpty()) {
                ThemeManager.INSTANCE.loadAndSaveProperties((Properties)obj8);
            }

            if (!((Properties)obj6).isEmpty()) {
                ModuleRegistry.INSTANCE.process145((Properties)obj6);
            }

            return true;
        } catch (RuntimeException failure2) {
            HudSettings.INSTANCE.loadAndSaveProperties(properties2);
            ClickGuiSettings.INSTANCE.applyAndSaveProperties(properties3);
            ThemeManager.INSTANCE.loadAndSaveProperties(properties4);
            ModuleRegistry.INSTANCE.process145(obj16);
            ((Logger)LOGGER).warn("Unable to apply profile {}", obj3, failure2);
            return false;
        }

    }

    public static boolean saveImpl(Object instance, Object obj) {
        Object obj2 = instance;
        Object obj3 = resolveObject33(instance, obj);
        if (((String)obj3).isEmpty()) {
            return false;
        }

        Properties obj4 = HudSettings.INSTANCE.toProperties();
        obj4.setProperty("profile.version", "2");
        Properties properties = ModuleRegistry.INSTANCE.resolveProperties();
        execStep777(obj4, "modules.", properties);
        Properties properties2 = ClickGuiSettings.INSTANCE.toProperties();
        Stream stream2 = properties2.stringPropertyNames().stream();
        Predicate pred = resolvePredicate134();
        Stream stream3 = stream2.filter(pred);
        Objects.requireNonNull(properties2);
        Consumer consumer = resolveConsumer6(properties2);
        stream3.forEach(consumer);
        execStep777(obj4, "gui.", properties2);
        Properties properties3 = ThemeManager.INSTANCE.toProperties();
        execStep777(obj4, "themes.", properties3);

        try {
            Path obj5 = ((ConfigProfileStore)obj2).profileDirectory;
            String str = (obj3 + PROFILE_EXTENSION);
            AtomicProperties.store(obj5.resolve(str), obj4, "Veylance complete profile");
            long l = ((ConfigProfileStore)obj2).changeCounter + 1L;
            ((ConfigProfileStore)obj2).changeCounter = l;
            return true;
        } catch (Throwable failure) {
            if (failure instanceof IOException ioEx) {
                ((Logger)LOGGER).warn("Unable to save profile {}", obj3, ioEx);
                return false;
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static Object profileDirectoryImpl(Object instance) {
        return ((ConfigProfileStore)instance).profileDirectory;
    }

    public static Object readProfileImpl(Object instance, Object obj) {
        Object obj2 = instance;
        Object obj3 = resolveObject33(instance, obj);

        try {
            boolean empty = ((String)obj3).isEmpty();
            String str;
            if (empty) {
                str = "";
            } else {
                Path obj4 = ((ConfigProfileStore)obj2).profileDirectory;
                String str2 = (obj3 + PROFILE_EXTENSION);
                str = Files.readString(obj4.resolve(str2));
            }

            return str;
        } catch (Throwable failure) {
            if (failure instanceof IOException ioEx) {
                return "";
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static Object importProfileImpl(Object instance, Object obj, Object obj2) {
        Object obj3 = instance;
        Object obj4 = obj;
        if (obj != null && ((String)obj).contains("profile.version")) {
            Properties properties = new Properties();

            try {
                StringReader stringReader = new StringReader((String)obj4);
                properties.load(stringReader);
            } catch (Throwable failure) {
                if (!(failure instanceof IllegalArgumentException) && !(failure instanceof IOException)) {
                    throw Exceptions.rethrow(failure);
                }

                Exception obj8 = (Exception)failure;
                return "";
            }

            String property = properties.getProperty("profile.version");
            if (!"2".equals(property)) {
                return "";
            }

            boolean empty = ((String)sanitizeProfileNameImpl(obj2)).isEmpty();
            Object obj5;
            if (empty) {
                obj5 = "Импорт";
            } else {
                obj5 = sanitizeProfileNameImpl(obj2);
            }

            Object namesResult = namesImpl(instance);
            Object obj6 = resolveObject60(obj5, namesResult);
            if (((String)sanitizeProfileNameImpl(obj6)).isEmpty()) {
                return "";
            }

            try {
                Path obj7 = ((ConfigProfileStore)obj3).profileDirectory;
                String str = (obj6 + PROFILE_EXTENSION);
                AtomicProperties.store(obj7.resolve(str), properties, "Veylance complete profile");
                long l = ((ConfigProfileStore)obj3).changeCounter + 1L;
                ((ConfigProfileStore)obj3).changeCounter = l;
                return obj6;
            } catch (Throwable failure2) {
                if (failure2 instanceof IOException ioEx) {
                    ((Logger)LOGGER).warn("Unable to import profile", ioEx);
                    return "";
                } else {
                    throw Exceptions.rethrow(failure2);
                }
            }
        } else {
            return "";
        }

    }

    public static long modifiedTimeImpl(Object instance, Object obj) {
        Object obj2 = instance;
        Object obj3 = resolveObject33(instance, obj);

        try {
            boolean empty = ((String)obj3).isEmpty();
            long l;
            if (empty) {
                l = 0L;
            } else {
                Path obj4 = ((ConfigProfileStore)obj2).profileDirectory;
                String str = (obj3 + PROFILE_EXTENSION);
                Path path = obj4.resolve(str);
                LinkOption[] linkOptionArr = new LinkOption[0];
                l = Files.getLastModifiedTime(path, linkOptionArr).toMillis();
            }

            return l;
        } catch (Throwable failure) {
            if (failure instanceof IOException ioEx) {
                return 0L;
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static Object namesImpl(Object instance) {
        Object obj = instance;
        Path path = ((ConfigProfileStore)instance).profileDirectory;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (!Files.isDirectory(path, linkOptionArr)) {
            return List.of();
        }

        try (Stream stream = Files.list(((ConfigProfileStore)obj).profileDirectory)) {
            Predicate obj2 = resolvePredicate149();
            Stream stream2 = stream.filter(obj2);
            Function func = resolveFunction22();
            Stream stream3 = stream2.map(func);
            Predicate pred = resolvePredicate47();
            Stream stream4 = stream3.filter(pred);
            Function func2 = resolveFunction34();
            Stream stream5 = stream4.map(func2);
            Predicate pred2 = resolvePredicate117();
            Stream stream6 = stream5.filter(pred2);
            Comparator caseInsensitiveOrder = String.CASE_INSENSITIVE_ORDER;
            return stream6.sorted(caseInsensitiveOrder).toList();
        } catch (Throwable failure3) {
            if (failure3 instanceof IOException ioEx) {
                ((Logger)LOGGER).warn("Unable to list profiles", ioEx);
                return List.of();
            } else {
                throw Exceptions.rethrow(failure3);
            }
        }

    }

    public static Object sanitizeProfileNameImpl(Object obj) {
        if (obj == null) {
            return "";
        }

        String obj2 = ((String)obj).strip();
        if (!obj2.matches("[\\p{L}\\p{N} _-]{1,24}")) {
            return "";
        }

        Locale root = Locale.ROOT;
        return obj2.toLowerCase(root).matches("con|prn|aux|nul|com[1-9]|lpt[1-9]") ? "" : obj2;
    }

    public static Object resolveObject33(Object obj, Object obj2) {
        Object obj3 = sanitizeProfileNameImpl(obj2);
        if (((String)obj3).isEmpty()) {
            return "";
        }

        Stream obj4 = ((List)namesImpl(obj)).stream();
        Predicate pred = resolvePredicate221((String)obj3);
        Object obj5 = obj4.filter(pred).findFirst().orElse(obj3);
        return (String)obj5;
    }

    public static Object resolveObject60(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        Stream stream2 = ((List)obj2).stream();
        Predicate pred = resolvePredicate162((String)obj);
        if (stream2.noneMatch(pred)) {
            return obj;
        }

        int obj5 = 2;

        while (true) {
            Object obj6 = resolveObject742(obj3, obj5);
            Stream stream3 = ((List)obj4).stream();
            Predicate pred2 = resolvePredicate214((String)obj6);
            if (stream3.noneMatch(pred2)) {
                return obj6;
            }

            obj5++;
        }
    }

    public static Object resolveObject368(Object obj) {
        return ((ConfigProfileStore)obj).profileDirectory.resolve(".active");
    }

    public static Object resolveObject369(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        Properties properties = new Properties();

        for (Object obj5 : ((Properties)obj).stringPropertyNames()) {
            String obj6 = (String)obj5;
            if (obj6.startsWith((String)obj4)) {
                int obj7 = ((String)obj4).length();
                String str = obj6.substring(obj7);
                String property = ((Properties)obj3).getProperty(obj6);
                properties.setProperty(str, property);
            }
        }

        return properties;
    }

    public static void execStep777(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;

        for (Object obj7 : ((Properties)obj3).stringPropertyNames()) {
            String obj8 = (String)obj7;
            String str = ("" + obj5 + obj8);
            String property = ((Properties)obj6).getProperty(obj8);
            ((Properties)obj4).setProperty(str, property);
        }
    }

    public static Object resolveObject742(Object obj, int i) {
        Object obj2 = obj;
        String str = (" " + i);
        int i2 = ((String)obj).length();
        int i3 = str.length();
        if (i2 + i3 > 24) {
            int obj3 = str.length();
            int i4 = 24 - obj3;
            obj2 = ((String)obj).substring(0, i4);
        }

        return ("" + obj2 + str);
    }

    public static Predicate<String> makeReturn50(String str) {
        return (_p0) -> ConfigProfileStore.readValue261(str, (String)_p0);
    }

    public static Consumer<String> makeReturn51(Properties properties) {
        return (_p0) -> { properties.remove((String)_p0); };
    }

    public static Predicate<String> makeReturn52(String str) {
        return (_p0) -> ConfigProfileStore.readValue264(str, (String)_p0);
    }

    public static Predicate<String> makeReturn53(String str) {
        return (_p0) -> ConfigProfileStore.readValue265(str, (String)_p0);
    }

    public static Predicate<String> makeReturn54(String str) {
        return (_p0) -> ConfigProfileStore.readValue266(str, (String)_p0);
    }

    public static boolean readValue256(Path path) {
        return lmb_names_0(path);
    }

    public static String readValue257(Path path) {
        return lmb_names_1(path);
    }

    public static boolean readValue258(String str) {
        return lmb_names_2(str);
    }

    public static String readValue259(String str) {
        return lmb_names_3(str);
    }

    public static boolean readValue260(String str) {
        return lmb_names_4(str);
    }

    public static boolean readValue261(String str, String str2) {
        return lmb_existingName_0(str, str2);
    }

    public static boolean readValue263(String str) {
        return lmb_save_0(str);
    }

    public static boolean readValue264(String str, String str2) {
        return lmb_active_0(str, str2);
    }

    public static boolean readValue265(String str, String str2) {
        return lmb_free0_0(str, str2);
    }

    public static boolean readValue266(String str, String str2) {
        return lmb_free0_1(str, str2);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/config");
        LOGGER = logger;
        ConfigProfileStore instance = new ConfigProfileStore();
        INSTANCE = instance;
    }

}
