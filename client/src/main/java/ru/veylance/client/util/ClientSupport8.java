package ru.veylance.client.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.DirectoryStream.Filter;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.ToLongFunction;
import java.util.stream.Stream;
import java.util.zip.GZIPOutputStream;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientSupport8 {
    private static final Object state377;
    private static final String label378 = "Player";
    private static final String label379 = "00000000000000000000000000000000";
    private static final Object state378;
    private static volatile Object state379;

    private ClientSupport8() {
    }

    public static ClientSupportSnapshot get() {
        return (ClientSupportSnapshot)getImpl();
    }

    public static String commandLine() {
        return (String)commandLineImpl();
    }

    public static void freshenQuietly() {
        try {
            try {
                execStep407();
            } catch (Throwable $normalizedCaught3440) {
                if (!($normalizedCaught3440 instanceof RuntimeException) && !($normalizedCaught3440 instanceof IOException)) {
                    throw Exceptions.rethrow($normalizedCaught3440);
                }

                Exception obj = (Exception)$normalizedCaught3440;
                ((Logger)state377).debug("Unable to freshen the legacy launch trail", obj);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    private static String formatText13(ClientSupportSnapshot var0_arg) {
        Object obj = var0_arg;
        Path path = ((Path)ClientSupportSnapshot.gameDirImpl(obj)).resolve("versions");
        Object versionResult = ClientSupportSnapshot.versionImpl(obj);
        String str = path.resolve((String)versionResult).resolve("natives").toString();
        StringBuilder stringBuilder = new StringBuilder(32768);
        Object obj2 = resolveObject181(((Path)ClientSupportSnapshot.javawImpl(obj)).toString());
        stringBuilder.append((String)obj2);
        stringBuilder.append(" -Xmx4G -Xms1G -XX:+UseG1GC -XX:-UseAdaptiveSizePolicy -XX:-OmitStackTraceInFastThrow");
        StringBuilder sb = stringBuilder.append(' ');
        Object obj3 = resolveObject682("-Djava.library.path=", str);
        sb.append((String)obj3);
        StringBuilder sb2 = stringBuilder.append(' ');
        Object obj4 = resolveObject682("-Djna.tmpdir=", str);
        sb2.append((String)obj4);
        StringBuilder sb3 = stringBuilder.append(' ');
        Object obj5 = resolveObject682("-Dorg.lwjgl.system.SharedLibraryExtractPath=", str);
        sb3.append((String)obj5);
        StringBuilder sb4 = stringBuilder.append(' ');
        Object obj6 = resolveObject682("-Dio.netty.native.workdir=", str);
        sb4.append((String)obj6);
        stringBuilder.append(" -Dminecraft.launcher.brand=tlauncher -Dminecraft.launcher.version=2.9");
        StringBuilder sb5 = stringBuilder.append(" -cp ");
        Object obj7 = resolveObject181(ClientSupportSnapshot.classpathImpl(obj));
        sb5.append((String)obj7);
        Object mainClassResult = ClientSupportSnapshot.mainClassImpl(obj);
        Locale root = Locale.ROOT;
        if (((String)mainClassResult).toLowerCase(root).contains("knot")) {
            stringBuilder.append(" \"-DFabricMcEmu= net.minecraft.client.main.Main\"");
        }

        StringBuilder obj8 = stringBuilder.append(' ');
        Object mainClassResult2 = ClientSupportSnapshot.mainClassImpl(obj);
        obj8.append((String)mainClassResult2);
        StringBuilder sb6 = stringBuilder.append(' ');
        Object gameArgumentsResult = ClientSupportSnapshot.gameArgumentsImpl(obj);
        sb6.append((String)gameArgumentsResult);
        return (String)(stringBuilder.toString());
        }

    private static long computeKey11(Path path) {
        return runStep77(path);
    }

    private static boolean lmb_chooseVersion_0(Path path) throws IOException {
        try {
            return runStep179(path);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static Filter resolveFilter() {
        return ((Filter)((_p0) -> ClientSupport8.readValue322((Path)_p0)));
    }

    private static ToLongFunction resolveToLongFunction3() {
        return ((ToLongFunction)((_p0) -> ClientSupport8.readValue323((Path)_p0)));
    }

    public static String readValue964(ClientSupportSnapshot snapshot) {
        return formatText13(snapshot);
    }

    public static Object commandLineImpl() {
        Object obj = getImpl();
        Object obj2;
        if (obj == null) {
            obj2 = null;
        } else {
            obj2 = ClientSupportSnapshot.commandLineImpl(obj);
        }

        return obj2;
    }

    public static Object getImpl() {
        Object obj = state379;
        if (obj != null) {
            return obj;
        }

        synchronized (ClientSupport8.class) {
            if (state379 == null) {
                Object obj2 = resolveObject170();
                state379 = obj2;
            }

            return state379;
        }
    }

    public static boolean runStep179(Object obj) throws IOException {
        LinkOption[] obj2 = new LinkOption[0];
        return Files.isDirectory((Path)obj, obj2);
    }

    public static long runStep77(Object obj) {
        try {
            Object obj2 = obj;

            try {
                LinkOption[] obj3 = new LinkOption[0];
                return Files.getLastModifiedTime((Path)obj2, obj3).toMillis();
            } catch (Throwable failure) {
                if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                    throw Exceptions.rethrow(failure);
                }

                Exception obj4 = (Exception)failure;
                return 0L;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject170() {
        Object obj = resolveObject91();
        if (obj == null) {
            return null;
        }

        Path obj2 = ((Path)obj).resolve("game");
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (!Files.isDirectory(obj2, linkOptionArr)) {
            return null;
        }

        Path obj3 = UnhookRuntimeLocator.resolvePath5();
        if (obj3 != null) {
            LinkOption[] obj4 = new LinkOption[0];
            if (Files.isRegularFile(obj3, obj4)) {
                Object obj5 = resolveObject98(obj2);
                if (obj5 == null) {
                    return null;
                }

                Object obj6 = resolveObject10(obj2);
                Object obj7 = ((Object[])obj6)[0];
                Object obj8 = resolveObject181(ClientSupportProfile2.versionImpl(obj5));
                Object obj9 = resolveObject181(obj2.toString());
                Object obj10 = resolveObject181(obj2.resolve("assets").toString());
                Object assetIndexResult = ClientSupportProfile2.assetIndexImpl(obj5);
                Object obj11 = ((Object[])obj6)[1];
                String str = ("--username " + obj7 + " --version " + obj8 + " --gameDir " + obj9 + " --assetsDir " + obj10 + " --assetIndex " + assetIndexResult + " --uuid " + obj11 + " --accessToken 0 --userType legacy --versionType release");
                Object versionResult = ClientSupportProfile2.versionImpl(obj5);
                Object assetIndexResult2 = ClientSupportProfile2.assetIndexImpl(obj5);
                Object mainClassResult = ClientSupportProfile2.mainClassImpl(obj5);
                Object classpathResult = ClientSupportProfile2.classpathImpl(obj5);
                ClientSupportSnapshot snapshot = new ClientSupportSnapshot(
                    obj2, obj3, (String)versionResult, (String)assetIndexResult2, (String)mainClassResult, (String)classpathResult, str
                );
                Object obj12 = state377;
                Object versionResult2 = ClientSupportProfile2.versionImpl(obj5);
                ((Logger)obj12).debug("Legacy launch resolved: {} via {}", versionResult2, obj3);
                return snapshot;
            }
        }

        return null;
    }

    public static Object resolveObject181(Object obj) {
        Object obj2 = obj;
        if (obj == null) {
            return "";
        }

        if (((String)obj).indexOf(32) >= 0) {
            obj2 = ("" + ("\"") + obj + ("\""));
        }

        return obj2;
    }

    public static void execStep407() {
        try {
            try {
                Object obj = getImpl();
                if (obj != null) {
                    Path obj2 = FabricLoader.getInstance().getGameDir().toAbsolutePath().normalize().resolve("logs");
                    Path path = ((Path)ClientSupportSnapshot.gameDirImpl(obj)).toAbsolutePath().normalize().resolve("logs");
                    LinkOption[] linkOptionArr = new LinkOption[0];
                    if (Files.isDirectory(obj2, linkOptionArr) && !obj2.equals(path)) {
                        FileAttribute[] obj3 = new FileAttribute[0];
                        Files.createDirectories(path, obj3);
                        execStep163(path.resolve("latest.log"));
                        Path path2 = obj2.resolve("latest.log");
                        Path path3 = path.resolve("latest.log");
                        Object gameDirResult = ClientSupportSnapshot.gameDirImpl(obj);
                        ClientSupport9.execStep350(path2, path3, gameDirResult);
                        Path path4 = obj2.resolve("debug.log");
                        Path path5 = path.resolve("debug.log");
                        Object gameDirResult2 = ClientSupportSnapshot.gameDirImpl(obj);
                        ClientSupport9.execStep350(path4, path5, gameDirResult2);
                        execStep464(((Path)ClientSupportSnapshot.gameDirImpl(obj)).resolve("options.txt"));
                        execStep464(((Path)ClientSupportSnapshot.gameDirImpl(obj)).resolve("usercache.json"));
                        execStep464(((Path)ClientSupportSnapshot.gameDirImpl(obj)).resolve("launcher_profiles.json"));
                        execStep464(((Path)ClientSupportSnapshot.gameDirImpl(obj)).resolve("tlauncher_profiles.json"));
                        return;
                    }
                }
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject682(Object obj, Object obj2) {
        Object obj3 = ("" + obj + obj2);
        if (((String)obj3).indexOf(32) >= 0) {
            obj3 = resolveObject181(obj3);
        }

        return obj3;
    }

    public static Object resolveObject10(Object obj) {
        try {
            Path obj2 = ((Path)obj).resolve("tlauncher_profiles.json");
            LinkOption[] linkOptionArr = new LinkOption[0];
            if (!Files.isRegularFile(obj2, linkOptionArr)) {
                return new String[]{"Player", "00000000000000000000000000000000"};
            }

            try {
                Charset utf8 = StandardCharsets.UTF_8;
                Object obj3 = resolveObject85(JsonParser.parseString(Files.readString(obj2, utf8)).getAsJsonObject(), "userSet");
                Object obj4;
                if (obj3 == null) {
                    obj4 = null;
                } else {
                    obj4 = resolveObject85(obj3, "selected");
                }

                Object obj5;
                if (obj4 == null) {
                    obj5 = null;
                } else {
                    obj5 = resolveObject447(obj4, "username", null);
                }

                Object obj6 = null;
                JsonArray jsonArray;
                if (obj3 == null) {
                    jsonArray = null;
                } else {
                    jsonArray = ((JsonObject)obj3).getAsJsonArray("list");
                }

                if (jsonArray != null && obj5 != null && !((String)obj5).isBlank()) {
                    for (Object obj7 : jsonArray) {
                        JsonElement obj8 = (JsonElement)obj7;
                        if (obj8.isJsonObject()) {
                            JsonObject asJsonObject = obj8.getAsJsonObject();
                            Object obj9 = resolveObject447(asJsonObject, "username", "");
                            if (((String)obj5).equalsIgnoreCase((String)obj9)) {
                                obj6 = resolveObject447(asJsonObject, "uuid", null);
                                break;
                            }
                        }
                    }
                }

                if (obj5 == null || ((String)obj5).isBlank()) {
                    obj5 = "Player";
                }

                if (obj6 == null || ((String)obj6).isBlank()) {
                    obj6 = "00000000000000000000000000000000";
                }

                String[] obj10 = new String[2];
                obj10[0] = (String)(obj5);
                String str = ((String)obj6).replace("-", "");
                obj10[1] = str;
                return obj10;
            } catch (Throwable failure) {
                if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                    throw Exceptions.rethrow(failure);
                }

                Exception obj11 = (Exception)failure;
                ((Logger)state377).debug("Unable to read the legacy account", obj11);
                return new String[]{"Player", "00000000000000000000000000000000"};
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject91() {
        String obj = System.getenv("APPDATA");
        if (obj != null && !obj.isBlank()) {
            String[] obj2 = new String[]{".tlauncher", "legacy", "Minecraft"};
            return Path.of(obj, obj2);
        } else {
            return null;
        }
    }

    public static Object resolveObject98(Object obj) {
        try {
            Object obj2 = obj;
            Path path = ((Path)obj).resolve("versions");
            LinkOption[] linkOptionArr = new LinkOption[0];
            if (!Files.isDirectory(path, linkOptionArr)) {
                return null;
            }

            Object obj3 = resolveObject70(path);
            if (obj3 == null) {
                return null;
            }

            Object obj4 = resolveObject32(obj3);
            if (obj4 == null) {
                return null;
            }

            try {
                Charset utf8 = StandardCharsets.UTF_8;
                JsonObject asJsonObject = JsonParser.parseString(Files.readString((Path)obj4, utf8)).getAsJsonObject();
                Object obj5 = resolveObject447(asJsonObject, "mainClass", "net.minecraft.client.main.Main");
                Object obj6 = "legacy";
                Object obj7 = resolveObject85(asJsonObject, "assetIndex");
                if (obj7 != null) {
                    obj6 = resolveObject447(obj7, "id", obj6);
                }

                String obj8 = ((Path)obj4).getFileName().toString();
                int i = obj8.lastIndexOf(46);
                if (i > 0) {
                    obj8 = obj8.substring(0, i);
                }

                String obj9 = (obj8 + ".jar");
                Path path2 = ((Path)obj3).resolve(obj9);
                Object obj10 = resolveObject639(obj2, asJsonObject, path2);
                if (((String)obj10).isBlank()) {
                    return null;
                }

                String obj11 = ((Path)obj3).getFileName().toString();
                return new ClientSupportProfile2(obj11, (String)obj6, (String)obj5, (String)obj10);
            } catch (Throwable failure) {
                if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                    throw Exceptions.rethrow(failure);
                }

                Exception obj12 = (Exception)failure;
                ((Logger)state377).debug("Unable to read the legacy version profile", obj12);
                return null;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep163(Object obj) {
        try {
            try {
                Object obj2 = obj;
                LinkOption[] linkOptionArr = new LinkOption[0];
                if (Files.isRegularFile((Path)obj, linkOptionArr)) {
                    LinkOption[] obj3 = new LinkOption[0];
                    Instant instant = Files.getLastModifiedTime((Path)obj, obj3).toInstant();
                    ZoneId zoneId = ZoneId.systemDefault();
                    LocalDate localDate = instant.atZone(zoneId).toLocalDate();
                    LocalDate localDate2 = LocalDate.now();
                    if (!localDate.equals(localDate2)) {
                        Path parent = ((Path)obj).getParent();
                        if (parent != null) {
                            String obj4 = localDate.toString();

                            for (int i = 1; i <= 32; i++) {
                                String obj5 = (obj4 + "-" + i + ".log.gz");
                                Path path = parent.resolve(obj5);
                                LinkOption[] linkOptionArr2 = new LinkOption[0];
                                if (!Files.exists(path, linkOptionArr2)) {
                                    try {
                                        OpenOption[] obj6 = new OpenOption[0];
                                        OutputStream outputStream = Files.newOutputStream(path, obj6);

                                        try (GZIPOutputStream gzipOutputStream = new GZIPOutputStream(outputStream)) {
                                            byte[] obj7 = Files.readAllBytes((Path)obj2);
                                            gzipOutputStream.write(obj7);
                                        }
                                    } catch (Throwable failure3) {
                                        if (failure3 instanceof IOException ioEx) {
                                            Files.deleteIfExists(path);
                                            throw Exceptions.rethrow(ioEx);
                                        }

                                        throw Exceptions.rethrow(failure3);
                                    }

                                    Files.deleteIfExists((Path)obj);
                                    return;
                                }
                            }

                            return;
                        }
                    }
                }
            } catch (Throwable failure4) {
                throw Exceptions.rethrow(failure4);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep464(Object obj) {
        try {
            Object obj2 = obj;

            try {
                LinkOption[] obj3 = new LinkOption[0];
                if (Files.isRegularFile((Path)obj2, obj3)) {
                    FileTime ioEx = FileTime.fromMillis(System.currentTimeMillis());
                    Files.setLastModifiedTime((Path)obj2, ioEx);
                }
            } catch (Throwable failure) {
                if (!(failure instanceof IOException ioEx)) {
                    throw Exceptions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject32(Object obj) {
        try {
            try {
                Object obj2 = obj;
                String str = ((String.valueOf(((Path)obj).getFileName())) + ".json");
                Path path = ((Path)obj).resolve(str);
                LinkOption[] linkOptionArr = new LinkOption[0];
                if (Files.isRegularFile(path, linkOptionArr)) {
                    return path;
                }

                Path obj3 = null;
                long minValue = Long.MIN_VALUE;

                try (DirectoryStream directoryStream = Files.newDirectoryStream((Path)obj2, "*.json")) {
                    for (Object obj4 : directoryStream) {
                        Path obj5 = (Path)obj4;
                        long l = runStep77(obj5);
                        if (Long.compare(l, minValue) > 0) {
                            minValue = l;
                            obj3 = obj5;
                        }
                    }
                } catch (Throwable failure3) {
                    if (failure3 instanceof IOException ioEx) {
                        return null;
                    }

                    throw Exceptions.rethrow(failure3);
                }

                return obj3;
            } catch (Throwable failure4) {
                throw Exceptions.rethrow(failure4);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject70(Object obj) {
        try {
            try {
                Object obj2 = obj;
                ArrayList list = new ArrayList();

                try {
                    Filter obj3 = resolveFilter();

                    try (DirectoryStream directoryStream = Files.newDirectoryStream((Path)obj2, obj3)) {
                        for (Object obj4 : directoryStream) {
                            Path obj5 = (Path)obj4;
                            list.add(obj5);
                        }
                    }
                } catch (Throwable failure3) {
                    if (failure3 instanceof IOException ioEx) {
                        return null;
                    }

                    throw Exceptions.rethrow(failure3);
                }

                if (list.isEmpty()) {
                    return null;
                }

                Object obj6 = resolveObject525();
                if (obj6 != null && !((String)obj6).isBlank()) {
                    for (Object obj7 : list) {
                        Path obj8 = (Path)obj7;
                        if (obj8.getFileName().toString().equalsIgnoreCase((String)obj6)) {
                            return obj8;
                        }
                    }

                    Locale root = Locale.ROOT;
                    String str = ((String)obj6).toLowerCase(root);

                    for (Object obj9 : list) {
                        Path obj10 = (Path)obj9;
                        String str2 = obj10.getFileName().toString();
                        Locale root2 = Locale.ROOT;
                        boolean flag = str2.toLowerCase(root2).contains(str);
                        if (flag) {
                            return obj10;
                        }
                    }
                }

                for (Object obj11 : (List)state378) {
                    String obj12 = (String)obj11;

                    for (Object obj13 : list) {
                        Path obj14 = (Path)obj13;
                        boolean flag2 = obj14.getFileName().toString().equalsIgnoreCase(obj12);
                        if (flag2) {
                            return obj14;
                        }
                    }
                }

                Stream obj15 = list.stream();
                Comparator comparator = Comparator.comparingLong(resolveToLongFunction3());
                Optional opt = obj15.max(comparator);
                Object obj16 = list.get(0);
                Path path = (Path)obj16;
                Object obj17 = opt.orElse(path);
                return (Path)obj17;
            } catch (Throwable failure4) {
                throw Exceptions.rethrow(failure4);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject85(Object obj, Object obj2) {
        JsonElement obj3 = ((JsonObject)obj).get((String)obj2);
        return obj3 != null && obj3.isJsonObject() ? obj3.getAsJsonObject() : null;
    }

    public static Object resolveObject447(Object obj, Object obj2, Object obj3) {
        JsonElement obj4 = ((JsonObject)obj).get((String)obj2);
        if (obj4 != null && !obj4.isJsonNull()) {
            try {
                return obj4.getAsString();
            } catch (RuntimeException failure) {
                return obj3;
            }
        } else {
            return obj3;
        }
    }

    public static Object resolveObject639(Object obj, Object obj2, Object obj3) {
        Path obj4 = ((Path)obj).resolve("libraries");
        ArrayList list = new ArrayList();
        JsonArray asJsonArray = ((JsonObject)obj2).getAsJsonArray("libraries");
        if (asJsonArray != null) {
            for (Object obj5 : asJsonArray) {
                JsonElement obj6 = (JsonElement)obj5;
                if (obj6.isJsonObject()) {
                    JsonObject asJsonObject = obj6.getAsJsonObject();
                    Object obj7 = null;
                    Object obj8 = resolveObject85(asJsonObject, "downloads");
                    if (obj8 != null) {
                        Object obj9 = resolveObject85(obj8, "artifact");
                        if (obj9 != null) {
                            obj7 = resolveObject447(obj9, "path", null);
                        }
                    }

                    if (obj7 == null || ((String)obj7).isBlank()) {
                        obj7 = resolveObject150(resolveObject447(asJsonObject, "name", ""));
                    }

                    if (obj7 != null && !((String)obj7).isBlank()) {
                        Path obj10 = obj4.resolve((String)obj7);
                        LinkOption[] linkOptionArr = new LinkOption[0];
                        if (Files.isRegularFile(obj10, linkOptionArr)) {
                            String obj11 = obj10.toString();
                            list.add(obj11);
                        }
                    }
                }
            }
        }

        if (obj3 != null) {
            LinkOption[] obj12 = new LinkOption[0];
            if (Files.isRegularFile((Path)obj3, obj12)) {
                String obj13 = ((Path)obj3).toString();
                list.add(obj13);
            }
        }

        return String.join(File.pathSeparator, list);
    }

    public static Object resolveObject150(Object obj) {
        try {
            if (obj != null && !((String)obj).isBlank()) {
                String[] obj2 = ((String)obj).split(":");
                if (Array.getLength(obj2) < 3) {
                    return null;
                }

                String obj3 = obj2[0].replace('.', '/');
                Object obj4 = obj2[1];
                Object obj5 = obj2[2];
                String str;
                if (Array.getLength(obj2) > 3 && !obj2[3].isBlank()) {
                    Object obj6 = obj2[3];
                    str = ("-" + obj6);
                } else {
                    str = "";
                }

                return (obj3 + "/" + obj4 + "/" + obj5 + "/" + obj4 + "-" + obj5 + str + ".jar");
            } else {
                return null;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject525() {
        try {
            Optional modContainer = FabricLoader.getInstance().getModContainer("minecraft");
            if (modContainer.isPresent()) {
                Object obj = modContainer.get();
                return ((ModContainer)obj).getMetadata().getVersion().getFriendlyString();
            }
        } catch (RuntimeException runtimeException) {
        }

        try {
            return Minecraft.getInstance().getLaunchedVersion();
        } catch (RuntimeException failure2) {
            return null;
        }
    }

    public static boolean readValue322(Path path) {
        try {
            return lmb_chooseVersion_0(path);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static long readValue323(Path path) {
        return computeKey11(path);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/legacy");
        state377 = logger;
        List list = List.of("Fabric 26.3", "Fabric 1.21.5", "Fabric 1.21", "Fabric 1.20.1", "1.21.5", "1.20.1");
        state378 = list;
    }
}
