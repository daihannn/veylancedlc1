package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.config.ClientPaths;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.client.util.Exceptions;

public final class CustomRotationProfiles {
    private static final Object LOGGER;
    private static final Object DIRECTORY;
    private static final Object GSON;
    private static final long MAX_PROFILE_SIZE = 65536L;
    public static final CustomRotationProfiles INSTANCE;
    private final List builtIns = CustomRotationProfile.builtIns();
    private final List userProfiles;
    private Object activeProfile;

    private CustomRotationProfiles() {
        this.userProfiles = new ArrayList();
        loadImpl(this);
    }

    public synchronized List builtIns() {
        return (List)builtInsImpl(this);
    }

    public synchronized List userProfiles() {
        return (List)userProfilesImpl(this);
    }

    public synchronized CustomRotationProfile active() {
        return (CustomRotationProfile)activeImpl(this);
    }

    public synchronized void select(CustomRotationProfile profile) {
        selectImpl(this, profile);
    }

    public synchronized CustomRotationProfile duplicate(CustomRotationProfile profile, String name) {
        return (CustomRotationProfile)duplicateImpl(this, profile, name);
    }

    public synchronized boolean rename(CustomRotationProfile profile, String name) {
        return renameImpl(this, profile, name);
    }

    public synchronized void remove(CustomRotationProfile profile) {
        removeImpl(this, profile);
    }

    public synchronized void save(CustomRotationProfile profile) {
        saveImpl(this, profile);
    }

    public String exportJson(CustomRotationProfile profile) {
        return (String)exportJsonImpl(this, profile);
    }

    public synchronized CustomRotationProfile importJson(String json) {
        return (CustomRotationProfile)importJsonImpl(this, json);
    }

    private void load() {
        loadImpl(this);
    }

    private static int lmb_load_0(CustomRotationProfile var0_arg, CustomRotationProfile var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        String name = ((CustomRotationProfile)obj).name;
        String name2 = ((CustomRotationProfile)obj2).name;
        return name.compareToIgnoreCase(name2);
        }

    private static Comparator<CustomRotationProfile> profileNameComparator() {
        return ((Comparator)((_p0, _p1) -> CustomRotationProfiles.readValue276((CustomRotationProfile)_p0, (CustomRotationProfile)_p1)));
    }

    public static Object activeImpl(Object instance) {
        return ((CustomRotationProfiles)instance).activeProfile;
    }

    public static void loadImpl(Object instance) {
        Object obj = instance;
        ((CustomRotationProfiles)instance).userProfiles.clear();

        try {
            Object directory = DIRECTORY;
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories((Path)directory, fileAttributeArr);

            try (DirectoryStream directoryStream = Files.newDirectoryStream((Path)DIRECTORY, "*.json")) {
                for (Object obj2 : directoryStream) {
                    Path obj3 = (Path)obj2;

                    try {
                        if (Long.compare(Files.size(obj3), 65536L) <= 0) {
                            Object gson = GSON;
                            Charset utf8 = StandardCharsets.UTF_8;
                            String str = Files.readString(obj3, utf8);
                            Class<CustomRotationProfile> clazz = CustomRotationProfile.class;
                            Object obj4 = ((Gson)gson).fromJson(str, clazz);
                            CustomRotationProfile customRotationProfile = (CustomRotationProfile)obj4;
                            if (customRotationProfile != null) {
                                customRotationProfile.builtIn = false;
                                CustomRotationProfile.sanitizeImpl(customRotationProfile);
                                String name = customRotationProfile.name;
                                if (!nameExistsImpl(obj, name)) {
                                    ((CustomRotationProfiles)obj).userProfiles.add(customRotationProfile);
                                }
                            }
                        }
                    } catch (Throwable failure) {
                        if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                            throw Exceptions.rethrow(failure);
                        }

                        Exception obj8 = (Exception)failure;
                        Object logger = LOGGER;
                        Path fileName = obj3.getFileName();
                        ((Logger)logger).warn("Skipping rotation preset {}", fileName, obj8);
                    }
                }
            }
        } catch (Throwable failure4) {
            if (!(failure4 instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure4);
            }

            Object logger2 = LOGGER;
            Object directory2 = DIRECTORY;
            ((Logger)logger2).warn("Unable to list {}", directory2, ioEx);
        }

        List userProfiles = ((CustomRotationProfiles)obj).userProfiles;
        Comparator comparator = profileNameComparator();
        userProfiles.sort(comparator);
        String str2 = "";

        try {
            Path obj5 = ((Path)DIRECTORY).resolve("active.txt");
            LinkOption[] linkOptionArr = new LinkOption[0];
            if (Files.isRegularFile(obj5, linkOptionArr)) {
                Charset utf82 = StandardCharsets.UTF_8;
                str2 = Files.readString(obj5, utf82).strip();
            }
        } catch (Throwable failure5) {
            if (!(failure5 instanceof IOException str)) {
                throw Exceptions.rethrow(failure5);
            }
        }

        Object first = ((CustomRotationProfiles)obj).builtIns.getFirst();
        CustomRotationProfile activeProfile = (CustomRotationProfile)first;
        ((CustomRotationProfiles)obj).activeProfile = activeProfile;
        boolean flag = str2.startsWith("builtin:");
        if (flag) {
            str2 = str2.substring(8);
        }

        List obj6;
        if (flag) {
            obj6 = ((CustomRotationProfiles)obj).builtIns;
        } else {
            obj6 = ((CustomRotationProfiles)obj).userProfiles;
        }

        for (Object obj7 : obj6) {
            CustomRotationProfile activeProfile2 = (CustomRotationProfile)obj7;
            if (activeProfile2.name.equals(str2)) {
                ((CustomRotationProfiles)obj).activeProfile = activeProfile2;
            }
        }

    }

    public static void removeImpl(Object instance, Object profile) {
        if (!((CustomRotationProfile)profile).builtIn) {
            ((CustomRotationProfiles)instance).userProfiles.remove(profile);
            deleteFileImpl(((CustomRotationProfile)profile).name);
            if (((CustomRotationProfiles)instance).activeProfile == profile) {
                Object first = ((CustomRotationProfiles)instance).builtIns.getFirst();
                CustomRotationProfile customRotationProfile = (CustomRotationProfile)first;
                selectImpl(instance, customRotationProfile);
            }
        }
    }

    public static void saveImpl(Object instance, Object profile) {
        Object obj = profile;
        if (!((CustomRotationProfile)profile).builtIn) {
            CustomRotationProfile.sanitizeImpl(profile);

            try {
                Object directory = DIRECTORY;
                FileAttribute[] fileAttributeArr = new FileAttribute[0];
                Files.createDirectories((Path)directory, fileAttributeArr);
                Object fileResult = fileImpl(((CustomRotationProfile)obj).name);
                String str = ((String.valueOf(((Path)fileResult).getFileName())) + ".part");
                Path path = ((Path)fileResult).resolveSibling(str);
                String str2 = ((Gson)GSON).toJson(obj);
                Charset utf8 = StandardCharsets.UTF_8;
                OpenOption[] openOptionArr = new OpenOption[0];
                Files.writeString(path, str2, utf8, openOptionArr);
                CopyOption[] copyOptionArr = new CopyOption[1];
                StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
                copyOptionArr[0] = replaceExisting;
                Files.move(path, (Path)fileResult, copyOptionArr);
            } catch (Throwable failure) {
                if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                    throw Exceptions.rethrow(failure);
                }

                Exception obj2 = (Exception)failure;
                Object logger = LOGGER;
                String name = ((CustomRotationProfile)profile).name;
                ((Logger)logger).warn("Unable to save rotation preset {}", name, obj2);
            }
        }

    }

    public static Object builtInsImpl(Object instance) {
        return List.copyOf(((CustomRotationProfiles)instance).builtIns);
    }

    public static Object duplicateImpl(Object instance, Object profile, Object name) {
        Object uniqueNameResult = uniqueNameImpl(instance, name);
        Object copyResult = CustomRotationProfile.copyImpl(profile, uniqueNameResult);
        CustomRotationProfile.sanitizeImpl(copyResult);
        ((CustomRotationProfiles)instance).userProfiles.add(copyResult);
        saveImpl(instance, copyResult);
        return copyResult;
    }

    public static Object exportJsonImpl(Object instance, Object profile) {
        return ((Gson)GSON).toJson(profile);
    }

    public static Object importJsonImpl(Object instance, Object json) {
        Object obj = instance;
        Object obj2 = json;
        if (json != null && Long.compare(((String)json).length(), 65536L) <= 0) {
            try {
                Object gson = GSON;
                Class<CustomRotationProfile> clazz = CustomRotationProfile.class;
                Object obj3 = ((Gson)gson).fromJson((String)obj2, clazz);
                CustomRotationProfile customRotationProfile = (CustomRotationProfile)obj3;
                if (customRotationProfile != null && customRotationProfile.curve != null && customRotationProfile.points != null) {
                    customRotationProfile.builtIn = false;
                    CustomRotationProfile.sanitizeImpl(customRotationProfile);
                    String name = customRotationProfile.name;
                    Object name2 = uniqueNameImpl(obj, name);
                    customRotationProfile.name = (String)name2;
                    ((CustomRotationProfiles)obj).userProfiles.add(customRotationProfile);
                    saveImpl(obj, customRotationProfile);
                    return customRotationProfile;
                } else {
                    return null;
                }
            } catch (RuntimeException failure) {
                return null;
            }
        } else {
            return null;
        }

    }

    public static Object userProfilesImpl(Object instance) {
        return List.copyOf(((CustomRotationProfiles)instance).userProfiles);
    }

    public static boolean renameImpl(Object instance, Object profile, Object obj) {
        String name;
        if (obj == null) {
            name = "";
        } else {
            name = ((String)obj).strip();
        }

        if (((CustomRotationProfile)profile).builtIn) {
            return false;
        }

        if (name.isEmpty()) {
            return false;
        }

        if (name.length() > 32) {
            return false;
        }

        String name2 = ((CustomRotationProfile)profile).name;
        if (name.equals(name2)) {
            return false;
        }

        if (nameExistsImpl(instance, name)) {
            return false;
        }

        deleteFileImpl(((CustomRotationProfile)profile).name);
        ((CustomRotationProfile)profile).name = name;
        saveImpl(instance, profile);
        if (((CustomRotationProfiles)instance).activeProfile == profile) {
            selectImpl(instance, profile);
        }

        return true;
    }

    public static void selectImpl(Object instance, Object profile) {
        Object obj = profile;
        if (profile != null) {
            ((CustomRotationProfiles)instance).activeProfile = profile;

            try {
                Object directory = DIRECTORY;
                FileAttribute[] fileAttributeArr = new FileAttribute[0];
                Files.createDirectories((Path)directory, fileAttributeArr);
                Path path = ((Path)DIRECTORY).resolve("active.txt");
                boolean builtIn = ((CustomRotationProfile)obj).builtIn;
                String str;
                if (builtIn) {
                    str = "builtin:";
                } else {
                    str = "";
                }

                String name = ((CustomRotationProfile)obj).name;
                String str2 = ("" + str + name);
                Charset utf8 = StandardCharsets.UTF_8;
                OpenOption[] openOptionArr = new OpenOption[0];
                Files.writeString(path, str2, utf8, openOptionArr);
            } catch (Throwable failure) {
                if (!(failure instanceof IOException ioEx)) {
                    throw Exceptions.rethrow(failure);
                }

                ((Logger)LOGGER).warn("Unable to save the active rotation", ioEx);
            }
        }

    }

    public static Object fileImpl(Object name) {
        StringBuilder stringBuilder = new StringBuilder();
        Locale root = Locale.ROOT;
        char[] chars = ((String)name).toLowerCase(root).toCharArray();
        int length = Array.getLength(chars);

        for (int i = 0; i < length; i++) {
            char obj = chars[i];
            if (!Character.isLetterOrDigit(obj) && obj != '-' && obj != '_') {
                obj = '_';
            }

            stringBuilder.append(obj);
        }

        Object directory = DIRECTORY;
        String str = String.valueOf(stringBuilder);
        String str2 = Integer.toHexString(((String)name).hashCode());
        String str3 = (str + "-" + str2 + ".json");
        return ((Path)directory).resolve(str3);

    }

    public static void deleteFileImpl(Object name) {
        Object obj = name;

        try {
            Files.deleteIfExists((Path)fileImpl(obj));
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static boolean nameExistsImpl(Object instance, Object name) {
        Object obj = name;

        for (Object obj2 : ((CustomRotationProfiles)instance).builtIns) {
            boolean obj3 = ((CustomRotationProfile)obj2).name.equalsIgnoreCase((String)obj);
            if (obj3) {
                return true;
            }
        }

        for (Object obj4 : ((CustomRotationProfiles)instance).userProfiles) {
            boolean obj5 = ((CustomRotationProfile)obj4).name.equalsIgnoreCase((String)obj);
            if (obj5) {
                return true;
            }
        }

        return false;
    }

    public static Object uniqueNameImpl(Object instance, Object name) {
        Object obj = instance;
        String str;
        if (name != null && !((String)name).isBlank()) {
            str = ((String)name).strip();
        } else {
            str = "Мой пресет";
        }

        if (str.length() > 28) {
            str = str.substring(0, 28);
        }

        if (!nameExistsImpl(instance, str)) {
            return str;
        }

        int obj2 = 2;

        while (true) {
            String obj3 = (str + " " + obj2);
            if (!nameExistsImpl(obj, obj3)) {
                return (str + " " + obj2);
            }

            obj2++;
        }
    }

    public static int readValue276(CustomRotationProfile customRotationProfile, CustomRotationProfile customRotationProfile2) {
        return lmb_load_0(customRotationProfile, customRotationProfile2);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/rotations");
        LOGGER = logger;
        String[] strings = new String[0];
        Path directory = ClientPaths.resolvePath("veylance", strings).resolve("rotations");
        DIRECTORY = directory;
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        GSON = gson;
        CustomRotationProfiles instance = new CustomRotationProfiles();
        INSTANCE = instance;
    }

}
