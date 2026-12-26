package ru.veylance.client.util;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ProcessBuilder.Redirect;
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
import java.nio.file.DirectoryStream.Filter;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DecoyJavaProcess {
    private static final Object state371;
    private static final String label377 = "/veylance/unhook/java.exe";
    private static final String[] labelArray50;
    private static Object state372;
    private static Object state373;
    private static Object state374;
    private static long stamp282;
    private static volatile Object state375 = "";
    private static Object state376;
    private static boolean enabled278;

    private DecoyJavaProcess() {
    }

    public static String resolveLabel52() {
        return (String)(state375);
        }

    public static synchronized boolean check174() {
        Object obj = resolveObject515();
        return obj != null;
        }

    public static synchronized void reset27() {
        enabled278 = false;
        state376 = null;
        }

    public static synchronized void start() {
        startImpl();
    }

    public static synchronized void stop() {
        stopImpl();
    }

    private static boolean lmb_scanVendor_0(Path path) throws IOException {
        try {
            return runStep245(path);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static void lmb_start_0(Process var0_arg, long l) {
        Object obj = var0_arg;
        try {
            Object obj2 = obj;
            long l2 = l;

            try {
                int obj3 = ((Process)obj2).waitFor();
                synchronized (DecoyJavaProcess.class) {
                    if (Long.compare(stamp282, l2) == 0 && state372 == obj2) {
                        Object obj4 = state371;
                        Integer i = obj3;
                        ((Logger)obj4).warn("Fake java decoy exited with code {}", i);
                        String str = ("приманка java.exe завершилась с кодом " + obj3);
                        state375 = str;
                        state372 = null;
                    }
                }
            } catch (Throwable failure) {
                if (!(failure instanceof InterruptedException interruptedException)) {
                    throw Exceptions.rethrow(failure);
                }

                Thread.currentThread().interrupt();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    private static Runnable resolveRunnable96(Process process, long l) {
        return makeReturn565(process, l);
    }

    private static Filter resolveFilter3() {
        return ((Filter)((_p0) -> DecoyJavaProcess.readValue8((Path)_p0)));
    }

    private static String buildText37(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    private static Runnable resolveRunnable103() {
        return ((Runnable)(() -> { DecoyJavaProcess.stop(); }));
    }

    public static boolean runStep245(Object obj) throws IOException {
        LinkOption[] obj2 = new LinkOption[0];
        return Files.isDirectory((Path)obj, obj2);
    }

    public static void startImpl() {
        try {
            if (state372 == null || !((Process)state372).isAlive()) {
                if (evalCheck354()) {
                    Object obj = resolveObject515();
                    if (obj == null) {
                        state375 = "Java не найдена";
                    } else {
                        stopImpl();
                        state375 = "";
                        long l = stamp282 + 1L;
                        stamp282 = l;

                        try {
                            String obj2 = TemporaryClientPaths.nextName();
                            FileAttribute[] fileAttributeArr = new FileAttribute[0];
                            Path path = Files.createTempDirectory(obj2, fileAttributeArr);
                            state373 = path;
                            Path path2 = ((Path)state373).resolve("java.exe");

                            try (InputStream resourceAsStream = DecoyJavaProcess.class.getResourceAsStream("/veylance/unhook/java.exe")) {
                                if (resourceAsStream == null) {
                                    throw Exceptions.rethrow(new IOException("Missing decoy resource /veylance/unhook/java.exe"));
                                }

                                CopyOption[] obj3 = new CopyOption[1];
                                StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
                                obj3[0] = replaceExisting;
                                Files.copy(resourceAsStream, path2, obj3);
                            }

                            String obj4 = String.valueOf(DecoyJavaProcess.Runtime.jvmImpl(obj));
                            String str = String.valueOf(DecoyJavaProcess.Runtime.binImpl(obj));
                            String str2 = (obj4 + "\r\n" + str + "\r\n");
                            Path path3 = ((Path)state373).resolve("options.txt");
                            Charset utf16le = StandardCharsets.UTF_16LE;
                            byte[] bytes = str2.getBytes(utf16le);
                            OpenOption[] openOptionArr = new OpenOption[0];
                            Files.write(path3, bytes, openOptionArr);
                            Object obj5 = resolveObject191(path2);
                            ProcessBuilder processBuilder = new ProcessBuilder((List<String>)obj5);
                            File file = ((Path)state373).toFile();
                            ProcessBuilder processBuilder2 = processBuilder.directory(file);
                            Redirect discard = Redirect.DISCARD;
                            ProcessBuilder processBuilder3 = processBuilder2.redirectOutput(discard);
                            Redirect discard2 = Redirect.DISCARD;
                            Process process = processBuilder3.redirectError(discard2).start();
                            state372 = process;
                            Runnable task = resolveRunnable96(process, l);
                            Thread thread = new Thread(task, "veylance-fake-java-watch");
                            state374 = thread;
                            ((Thread)state374).setDaemon(true);
                            ((Thread)state374).start();
                        } catch (Throwable failure3) {
                            if (!(failure3 instanceof RuntimeException) && !(failure3 instanceof IOException)) {
                                throw Exceptions.rethrow(failure3);
                            }

                            Exception obj6 = (Exception)failure3;
                            String message = obj6.getMessage();
                            String str3;
                            if (message == null) {
                                str3 = "не удалось запустить приманку java.exe";
                            } else {
                                str3 = obj6.getMessage();
                            }

                            state375 = str3;
                            ((Logger)state371).warn("Unable to start the fake java decoy", obj6);
                            stopImpl();
                        }
                    }
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void stopImpl() {
        try {
            long obj = stamp282 + 1L;
            stamp282 = obj;
            if (state372 != null) {
                ((Process)state372).destroy();

                try {
                    Object obj2 = state372;
                    TimeUnit seconds = TimeUnit.SECONDS;
                    if (!((Process)obj2).waitFor(2L, seconds)) {
                        ((Process)state372).destroyForcibly();
                    }
                } catch (Throwable failure) {
                    if (!(failure instanceof InterruptedException interruptedException)) {
                        throw Exceptions.rethrow(failure);
                    }

                    Thread.currentThread().interrupt();
                    ((Process)state372).destroyForcibly();
                }

                state372 = null;
            }

            if (state374 != null) {
                ((Thread)state374).interrupt();
                state374 = null;
            }

            if (state373 != null) {
                execStep776(state373);
                state373 = null;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject191(Object obj) {
        String obj2 = System.getenv("APPDATA");
        if (obj2 == null || obj2.isBlank()) {
            obj2 = System.getProperty("user.home", "C:\\Users\\User");
        }

        String obj3 = (obj2 + "\\.minecraft");
        String str = (obj3 + "\\versions\\" + "1.21.4");
        ArrayList list = new ArrayList();
        String str2 = ((Path)obj).toString();
        list.add(str2);
        list.add("-Xmx2048M");
        list.add("-Xms512M");
        list.add("-XX:+UseG1GC");
        String str3 = ("-Djava.library.path=" + str + "\\natives");
        list.add(str3);
        list.add("-cp");
        String str4 = (str + "\\" + "1.21.4" + ".jar");
        list.add(str4);
        list.add("net.minecraft.client.main.Main");
        list.add("--username");
        list.add("Player");
        list.add("--version");
        list.add("1.21.4");
        list.add("--gameDir");
        list.add(obj3);
        list.add("--assetsDir");
        String str5 = (obj3 + "\\assets");
        list.add(str5);
        list.add("--assetIndex");
        list.add("1.21.4");
        list.add("--uuid");
        list.add("00000000000000000000000000000000");
        list.add("--accessToken");
        list.add("0");
        list.add("--userType");
        list.add("legacy");
        list.add("--versionType");
        list.add("release");
        return list;
    }

    public static Object resolveObject515() {
        if (!enabled278) {
            boolean obj = evalCheck354();
            Object obj2;
            if (obj) {
                obj2 = resolveObject679();
            } else {
                obj2 = null;
            }

            state376 = obj2;
            enabled278 = true;
        }

        return state376;
    }

    public static void execStep776(Object obj) {
        try {
            try {
                Object obj2 = obj;

                try (DirectoryStream directoryStream = Files.newDirectoryStream((Path)obj2)) {
                    for (Object obj3 : directoryStream) {
                        Path obj4 = (Path)obj3;
                        LinkOption[] linkOptionArr = new LinkOption[0];
                        if (Files.isDirectory(obj4, linkOptionArr)) {
                            execStep776(obj4);
                        } else {
                            try {
                                Files.deleteIfExists(obj4);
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

                try {
                    Files.deleteIfExists((Path)obj2);
                } catch (Throwable failure5) {
                    if (!(failure5 instanceof IOException ioEx2)) {
                        throw Exceptions.rethrow(failure5);
                    }
                }
            } catch (Throwable failure6) {
                throw Exceptions.rethrow(failure6);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static boolean evalCheck354() {
        String property = System.getProperty("os.name", "");
        Locale root = Locale.ROOT;
        return property.toLowerCase(root).contains("win");
    }

    public static Object resolveObject679() {
        try {
            Object obj = resolveObject485(System.getenv("JAVA_HOME"));
            if (obj != null) {
                return obj;
            }

            Object obj2 = resolveObject449(System.getenv("ProgramFiles"));
            Object obj3 = resolveObject449(System.getenv("ProgramFiles(x86)"));
            String str = ((resolveObject449(System.getenv("LOCALAPPDATA"))) + "\\Programs");

            for (Object obj4 : List.of(obj2, obj3, str)) {
                String obj5 = (String)obj4;
                if (obj5 != null && !obj5.isBlank()) {
                    String[] obj6 = labelArray50;
                    int length2 = Array.getLength(obj6);

                    for (int i = 0; i < length2; i++) {
                        Object obj7 = obj6[i];
                        String[] strings = new String[1];
                        strings[0] = (String)(obj7);
                        Object obj8 = resolveObject340(Path.of(obj5, strings));
                        if (obj8 != null) {
                            return obj8;
                        }
                    }
                }
            }

            String[] obj9 = new String[]{"javaw.exe", "java.exe"};
            int length = Array.getLength(obj9);

            for (int i2 = 0; i2 < length; i2++) {
                Object obj10 = resolveObject588(obj9[i2]);
                if (obj10 != null) {
                    return obj10;
                }
            }

            return null;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject340(Object obj) {
        try {
            try {
                Object obj2 = obj;
                LinkOption[] linkOptionArr = new LinkOption[0];
                if (!Files.isDirectory((Path)obj, linkOptionArr)) {
                    return null;
                }

                try {
                    Filter obj3 = resolveFilter3();

                    Object obj6;
                    try (DirectoryStream directoryStream = Files.newDirectoryStream((Path)obj2, obj3)) {
                        Iterator obj4 = directoryStream.iterator();

                        do {
                            if (!obj4.hasNext()) {
                                return null;
                            }

                            Object obj5 = obj4.next();
                            obj6 = resolveObject485(((Path)obj5).toString());
                        } while (obj6 == null);
                    }

                    return obj6;
                } catch (Throwable failure3) {
                    if (!(failure3 instanceof RuntimeException) && !(failure3 instanceof IOException)) {
                        throw Exceptions.rethrow(failure3);
                    }

                    Exception obj7 = (Exception)failure3;
                    ((Logger)state371).debug("Unable to scan {}", obj, obj7);
                    return null;
                }
            } catch (Throwable failure4) {
                throw Exceptions.rethrow(failure4);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject449(Object obj) {
        Object obj2 = obj;
        if (obj == null) {
            obj2 = "";
        }

        return obj2;
    }

    public static Object resolveObject485(Object obj) {
        try {
            if (obj != null && !((String)obj).isBlank()) {
                String obj2 = ((String)obj).strip();
                String[] strings = new String[]{"bin"};
                Path path = Path.of(obj2, strings);
                String[] strings2 = new String[]{"server", "client"};
                int length = Array.getLength(strings2);

                for (int i = 0; i < length; i++) {
                    Object obj3 = strings2[i];
                    Path path2 = path.resolve((String)obj3).resolve("jvm.dll");
                    LinkOption[] linkOptionArr = new LinkOption[0];
                    if (Files.isRegularFile(path2, linkOptionArr)) {
                        return new DecoyJavaProcess.Runtime(path2, path);
                    }
                }

                return null;
            } else {
                return null;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject588(Object obj) {
        try {
            Object obj2 = obj;

            try {
                String[] obj3 = new String[]{"where", null};
                obj3[1] = (String)(obj2);
                ProcessBuilder processBuilder = new ProcessBuilder(obj3);
                Redirect discard = Redirect.DISCARD;
                Process process = processBuilder.redirectError(discard).start();
                byte[] bytes = process.getInputStream().readAllBytes();
                Charset utf8 = StandardCharsets.UTF_8;
                String str = buildText37(bytes, utf8);
                TimeUnit seconds = TimeUnit.SECONDS;
                if (!process.waitFor(3L, seconds)) {
                    process.destroyForcibly();
                    return null;
                }

                String[] obj4 = str.split("\\R");
                int length = Array.getLength(obj4);

                for (int i = 0; i < length; i++) {
                    String obj5 = obj4[i].strip();
                    if (!obj5.isEmpty()) {
                        String[] obj6 = new String[0];
                        Path parent = Path.of(obj5, obj6).getParent();
                        if (parent != null) {
                            Path parent2 = parent.getParent();
                            Object obj7;
                            if (parent2 == null) {
                                obj7 = null;
                            } else {
                                obj7 = resolveObject485(parent2.toString());
                            }

                            if (obj7 != null) {
                                return obj7;
                            }
                        }
                    }
                }
            } catch (Throwable failure) {
                if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                    if (!(failure instanceof InterruptedException interruptedException)) {
                        throw Exceptions.rethrow(failure);
                    }

                    Thread.currentThread().interrupt();
                } else {
                    Exception obj8 = (Exception)failure;
                    ((Logger)state371).debug("Unable to resolve {} through where", obj, obj8);
                }
            }

            return null;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Runnable makeReturn565(Process process, long l) {
        return () -> { DecoyJavaProcess.writeValue5(process, l); };
    }

    public static void writeValue5(Process process, long l) {
        lmb_start_0(process, l);
    }

    public static boolean readValue8(Path path) {
        try {
            return lmb_scanVendor_0(path);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/unhook/fakejava");
        state371 = logger;
        String[] strings = new String[]{
            "Java", "Eclipse Adoptium", "Eclipse Foundation", "Zulu", "Amazon Corretto", "Microsoft", "Semeru", "BellSoft", "AdoptOpenJDK"
        };
        labelArray50 = strings;
        java.lang.Runtime runtime = java.lang.Runtime.getRuntime();
        Runnable runnable = resolveRunnable103();
        Thread thread = new Thread(runnable, "veylance-fake-java-shutdown");
        runtime.addShutdownHook(thread);
    }

    public record Runtime(Path jvm, Path bin) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText66((DecoyJavaProcess.Runtime)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum285((DecoyJavaProcess.Runtime)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public Path jvm() {
            return (Path)jvmImpl(this);
        }

        public Path bin() {
            return (Path)binImpl(this);
        }

        private static String buildText66(DecoyJavaProcess.Runtime runtime) {
            return RecordSupport.toString(runtime, DecoyJavaProcess.Runtime.class, "jvm;bin", "1:jvm\n1:bin");
        }

        private static int calcNum285(DecoyJavaProcess.Runtime runtime) {
            return RecordSupport.hashCode(runtime, DecoyJavaProcess.Runtime.class, "jvm;bin", "1:jvm\n1:bin");
        }

        private static boolean evalCheck478(DecoyJavaProcess.Runtime runtime, Object obj) {
            return RecordSupport.equals(runtime, obj, DecoyJavaProcess.Runtime.class, "jvm;bin", "1:jvm\n1:bin");
        }

        public static Object binImpl(Object instance) {
            return ((DecoyJavaProcess.Runtime)instance).bin;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck478((DecoyJavaProcess.Runtime)instance, obj);
        }

        public static Object jvmImpl(Object instance) {
            return ((DecoyJavaProcess.Runtime)instance).jvm;
        }

    }
}
