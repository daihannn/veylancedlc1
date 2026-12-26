package ru.veylance.client.util;

import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.DirectoryStream.Filter;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.ToLongFunction;

public final class UnhookRuntimeLocator {
    private UnhookRuntimeLocator() {
    }

    public static Path resolvePath4() {
        return (Path)resolveObject392();
    }

    public static Path resolvePath5() {
        Object obj = resolveObject392();
        if (obj == null) {
            return null;
        }

        Object obj2 = ((Path)obj).resolveSibling("javaw.exe");
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (!Files.isRegularFile((Path)obj2, linkOptionArr)) {
            obj2 = obj;
        }

        return (Path)(obj2);
        }

    public static Path resolvePath6() {
        try {
            Object obj = resolveObject243();

            for (Object obj2 : (List)obj) {
                Path obj3 = ((Path)obj2).resolve("resourcepacks");
                LinkOption[] linkOptionArr = new LinkOption[0];
                boolean flag = Files.isDirectory(obj3, linkOptionArr);
                if (flag) {
                    return (Path)(obj3);
                }
            }

            for (Object obj4 : (List)obj) {
                Path obj5 = (Path)obj4;
                LinkOption[] linkOptionArr2 = new LinkOption[0];
                if (Files.isDirectory(obj5, linkOptionArr2)) {
                    Path obj6 = obj5.resolve("resourcepacks");

                    try {
                        FileAttribute[] obj7 = new FileAttribute[0];
                        Files.createDirectories(obj6, obj7);
                        return (Path)(obj6);
                    } catch (Throwable failure2) {
                        if (!(failure2 instanceof IOException ioEx)) {
                            throw Exceptions.rethrow(failure2);
                        }
                    }
                }
            }

            Path obj8 = ((Path)resolveObject48()).resolve("resourcepacks");

            try {
                FileAttribute[] obj9 = new FileAttribute[0];
                Files.createDirectories(obj8, obj9);
            } catch (Throwable failure) {
                if (!(failure instanceof IOException ioEx2)) {
                    throw Exceptions.rethrow(failure);
                }
            }

            return (Path)(obj8);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    private static long computeKey10(Path var0_arg) {
        Object obj = var0_arg;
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

    private static boolean lmb_legacyGames_0(Path path) throws IOException {
        try {
            return runStep176(path);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static Filter resolveFilter2() {
        return ((Filter)((_p0) -> UnhookRuntimeLocator.readValue1165((Path)_p0)));
    }

    private static ToLongFunction resolveToLongFunction2() {
        return ((ToLongFunction)((_p0) -> UnhookRuntimeLocator.readValue1166((Path)_p0)));
    }

    public static boolean runStep176(Object obj) throws IOException {
        LinkOption[] obj2 = new LinkOption[0];
        return Files.isDirectory((Path)obj, obj2);
    }

    public static Object resolveObject392() {
        String obj = System.getProperty("veylance.unhook.javaPath", "").strip();
        if (obj.isEmpty()) {
            obj = System.getenv("NX_LEGACY_JAVA");
        }

        if (obj != null && !obj.isBlank()) {
            try {
                String obj2 = obj.strip();
                String[] strings = new String[0];
                Path path = Path.of(obj2, strings).toAbsolutePath().normalize();
                LinkOption[] linkOptionArr = new LinkOption[0];
                if (!Files.isRegularFile(path, linkOptionArr)) {
                    path = null;
                }

                return path;
            } catch (RuntimeException failure) {
                return null;
            }
        } else {
            Object obj3 = resolveObject716();
            if (obj3 == null) {
                return null;
            }

            for (Object obj4 : List.of(
                "Minecraft/jre/x64/bin/java.exe",
                "Minecraft/jre/java-runtime-delta/windows-x64/java-runtime-delta/bin/java.exe",
                "Minecraft/jre/java-runtime-gamma/windows-x64/java-runtime-gamma/bin/java.exe"
            )) {
                String obj5 = (String)obj4;
                Path path2 = ((Path)obj3).resolve(obj5);
                LinkOption[] linkOptionArr2 = new LinkOption[0];
                boolean flag = Files.isRegularFile(path2, linkOptionArr2);
                if (flag) {
                    return path2;
                }
            }

            return null;
        }
    }

    public static Object resolveObject48() {
        String property = System.getProperty("os.name", "");
        Locale root = Locale.ROOT;
        String str = property.toLowerCase(root);
        if (str.contains("win")) {
            String obj = System.getenv("APPDATA");
            if (obj != null && !obj.isEmpty()) {
                String[] obj2 = new String[]{".minecraft"};
                return Path.of(obj, obj2);
            }
        }

        String property2 = System.getProperty("user.home", ".");
        if (str.contains("mac")) {
            String[] obj3 = new String[]{"Library", "Application Support", "minecraft"};
            return Path.of(property2, obj3);
        } else {
            String[] obj4 = new String[]{".minecraft"};
            return Path.of(property2, obj4);
        }
    }

    public static Object resolveObject243() {
        Object obj = resolveObject411();
        ArrayList list = new ArrayList((Collection)obj);
        Object obj2 = resolveObject48();
        if (!list.contains(obj2)) {
            list.add(obj2);
        }

        return list;
    }

    public static Object resolveObject716() {
        String obj = System.getenv("APPDATA");
        if (obj != null && !obj.isBlank()) {
            String[] obj2 = new String[]{".tlauncher", "legacy"};
            return Path.of(obj, obj2);
        } else {
            return null;
        }
    }

    public static Object resolveObject411() {
        try {
            try {
                Object obj = resolveObject716();
                if (obj != null) {
                    LinkOption[] obj2 = new LinkOption[0];
                    if (Files.isDirectory((Path)obj, obj2)) {
                        ArrayList obj3 = new ArrayList();

                        try {
                            Filter obj4 = resolveFilter2();

                            try (DirectoryStream directoryStream = Files.newDirectoryStream((Path)obj, obj4)) {
                                for (Object obj5 : directoryStream) {
                                    Path obj6 = (Path)obj5;
                                    obj3.add(obj6);
                                }
                            }
                        } catch (Throwable failure3) {
                            if (!(failure3 instanceof RuntimeException) && !(failure3 instanceof IOException)) {
                                throw Exceptions.rethrow(failure3);
                            }

                            Exception obj11 = (Exception)failure3;
                            return List.of();
                        }

                        Comparator obj7 = Comparator.comparingLong(resolveToLongFunction2());
                        Comparator comparator = obj7.reversed();
                        obj3.sort(comparator);
                        ArrayList list = new ArrayList();

                        for (Object obj8 : obj3) {
                            Path obj9 = (Path)obj8;
                            String[] strings = new String[]{"game", "gameOptiFine"};
                            int length = Array.getLength(strings);

                            for (int i = 0; i < length; i++) {
                                Object obj10 = strings[i];
                                Path path = obj9.resolve((String)obj10);
                                LinkOption[] linkOptionArr = new LinkOption[0];
                                if (Files.isDirectory(path, linkOptionArr) && !list.contains(path)) {
                                    list.add(path);
                                }
                            }
                        }

                        return list;
                    }
                }

                return List.of();
            } catch (Throwable failure4) {
                throw Exceptions.rethrow(failure4);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static boolean readValue1165(Path path) {
        try {
            return lmb_legacyGames_0(path);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static long readValue1166(Path path) {
        return computeKey10(path);
    }

}
