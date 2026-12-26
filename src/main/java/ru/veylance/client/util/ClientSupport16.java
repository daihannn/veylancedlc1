package ru.veylance.client.util;
import ru.veylance.client.api.EndpointBlockerController;

import java.io.IOException;
import java.lang.ProcessBuilder.Redirect;
import java.lang.reflect.Array;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientSupport16 {
    private static final Object state369;
    private static final String label370 = "Everything.exe";
    private static final String[] labelArray48;

    private ClientSupport16() {
    }

    public static void hide() {
        hideImpl();
    }

    private static boolean lmb_scrubHistory_0(String var0_arg) {
        Object obj = var0_arg;
        return !((String)obj).isEmpty() && ClientSupport22.text((String)obj);
        }

    private static boolean lmb_locate_2(Path var0_arg) {
        Object obj = var0_arg;
        if (((Path)obj).getFileName() == null) {
            return false;
        }

        String obj2 = ((Path)obj).getFileName().toString();
        if (!"Everything.exe".equalsIgnoreCase(obj2)) {
            return false;
        }

        LinkOption[] obj3 = new LinkOption[0];
        return Files.isRegularFile((Path)obj, obj3);
        }

    private static Path lmb_locate_1(ProcessHandle var0_arg) {
        Object obj = var0_arg;
        Object obj2 = ((ProcessHandle)obj).info().command().orElse("");
        String str = (String)obj2;
        String[] strings = new String[0];
        return (Path)(Path.of(str, strings));
        }

    private static boolean lmb_locate_0(ProcessHandle var0_arg) {
        Object obj = var0_arg;
        return ((ProcessHandle)obj).info().command().isPresent();
        }

    private static Predicate<ProcessHandle> resolvePredicate84() {
        return ((Predicate)((_p0) -> ClientSupport16.readValue621((ProcessHandle)_p0)));
    }

    private static Function<ProcessHandle, Path> resolveFunction43() {
        return ((Function)((_p0) -> ClientSupport16.readValue622((ProcessHandle)_p0)));
    }

    private static Predicate<Path> resolvePredicate200() {
        return ((Predicate)((_p0) -> ClientSupport16.readValue623((Path)_p0)));
    }

    private static String buildText132(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    private static String buildText99(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    private static String buildText52(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    private static String buildText103(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    private static Predicate<String> resolvePredicate78() {
        return ((Predicate)((_p0) -> ClientSupport16.readValue624((String)_p0)));
    }

    private static String buildText27(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    private static String buildText75(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    public static void hideImpl() {
        if (ClientSupport22.platformWindows()) {
            Object obj = resolveObject31();
            Object obj2 = resolveObject402();
            Object obj3 = resolveObject124();
            boolean flag = evalCheck274("Everything.exe");
            boolean flag2 = false;
            boolean flag3 = false;
            if (flag) {
                flag2 = evalCheck195();
                if (flag2) {
                    if (evalCheck22()) {
                        flag3 = evalCheck278(obj3);
                    }

                    if (flag3) {
                        execStep632(30000L);
                    }
                } else {
                    ((Logger)state369).warn("Everything is running but the name shield did not attach");
                }

                execStep670(obj3);
            }

            if (!flag2 || !flag3) {
                Path obj4;
                if (obj == null) {
                    obj4 = null;
                } else {
                    obj4 = ((Path)obj).resolve("Everything.ini");
                }

                Path[] obj5 = new Path[2];
                obj5[0] = (Path)(obj);
                obj5[1] = (Path)(obj2);
                execStep813(obj4, obj5);
            }

            Path[] obj6 = new Path[3];
            obj6[0] = (Path)(obj);
            obj6[1] = (Path)(obj2);
            Path path;
            if (obj3 == null) {
                path = null;
            } else {
                path = ((Path)obj3).getParent();
            }

            obj6[2] = path;
            int length = Array.getLength(obj6);

            for (int i = 0; i < length; i++) {
                execStep679(obj6[i]);
            }
        }

    }

    public static Object resolveObject31() {
        String obj = System.getenv("APPDATA");
        if (obj != null && !obj.isBlank()) {
            String[] obj2 = new String[]{"Everything"};
            return Path.of(obj, obj2);
        } else {
            return null;
        }
    }

    public static boolean evalCheck22() {
        try {
            String[] obj = new String[]{"tasklist.exe", "/FI", "IMAGENAME eq Everything.exe", "/V", "/FO", "CSV", "/NH"};
            Process process = new ProcessBuilder(obj).start();
            byte[] bytes = process.getInputStream().readAllBytes();
            Charset iso88591 = StandardCharsets.ISO_8859_1;
            String str = buildText52(bytes, iso88591);
            TimeUnit seconds = TimeUnit.SECONDS;
            process.waitFor(5L, seconds);
            String[] strings = str.split("\\R");
            int length = Array.getLength(strings);

            for (int i = 0; i < length; i++) {
                Object obj2 = strings[i];
                if (!((String)obj2).isBlank() && ((String)obj2).startsWith("\"")) {
                    String[] obj3 = ((String)obj2).split("\",\"");
                    if (Array.getLength(obj3) >= 7) {
                        int obj4 = Array.getLength(obj3) - 1;
                        String str2 = obj3[obj4].replace("\"", "").strip();
                        if (!str2.isEmpty() && !"N/A".equalsIgnoreCase(str2)) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable failure) {
            if (!(failure instanceof InterruptedException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            boolean obj5 = (Exception)failure instanceof InterruptedException;
            if (obj5) {
                Thread.currentThread().interrupt();
            }
        }

        return false;

    }

    public static Object resolveObject124() {
        String[] obj = labelArray48;
        int length = Array.getLength(obj);

        for (int i = 0; i < length; i++) {
            Object obj2 = obj[i];
            String[] strings = new String[0];
            Path path = Path.of((String)obj2, strings);
            LinkOption[] linkOptionArr = new LinkOption[0];
            if (Files.isRegularFile(path, linkOptionArr)) {
                return path;
            }
        }

        try {
            String[] obj3 = new String[]{"reg.exe", "query", "HKLM\\SOFTWARE\\Microsoft\\Windows\\CurrentVersion\\App Paths\\Everything.exe", "/ve"};
            Process process = new ProcessBuilder(obj3).start();
            byte[] bytes = process.getInputStream().readAllBytes();
            Charset iso88591 = StandardCharsets.ISO_8859_1;
            String str = buildText132(bytes, iso88591);
            TimeUnit seconds = TimeUnit.SECONDS;
            process.waitFor(3L, seconds);
            String[] strings2 = str.split("\\R");
            int length2 = Array.getLength(strings2);

            for (int i2 = 0; i2 < length2; i2++) {
                Object obj4 = strings2[i2];
                int i3 = ((String)obj4).indexOf("REG_SZ");
                if (i3 >= 0) {
                    int obj5 = i3 + 6;
                    String str2 = ((String)obj4).substring(obj5).strip();
                    if (!str2.isEmpty()) {
                        String[] obj6 = new String[0];
                        Path path2 = Path.of(str2, obj6);
                        LinkOption[] linkOptionArr2 = new LinkOption[0];
                        if (Files.isRegularFile(path2, linkOptionArr2)) {
                            String[] obj7 = new String[0];
                            return Path.of(str2, obj7);
                        }
                    }
                }
            }
        } catch (Throwable failure) {
            if (!(failure instanceof InterruptedException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            boolean obj8 = (Exception)failure instanceof InterruptedException;
            if (obj8) {
                Thread.currentThread().interrupt();
            }
        }

        try {
            Stream obj9 = ProcessHandle.allProcesses();
            Predicate pred = resolvePredicate84();
            Stream stream = obj9.filter(pred);
            Function func = resolveFunction43();
            Stream stream2 = stream.map(func);
            Predicate pred2 = resolvePredicate200();
            Object obj10 = stream2.filter(pred2).findFirst().orElse(null);
            return (Path)obj10;
        } catch (RuntimeException failure2) {
            return null;
        }

    }

    public static boolean evalCheck195() {
        long obj = System.nanoTime();
        long l = TimeUnit.SECONDS.toNanos(15L);
        long l2 = obj + l;

        while (Long.compare(System.nanoTime(), l2) < 0) {
            String[] obj2 = EndpointBlockerController.resolveLabel50("guard", 12000L).split(" ");
            if (Array.getLength(obj2) >= 3) {
                Object obj3 = obj2[0];
                if ("GUARD".equals(obj3)) {
                    try {
                        int obj4 = Integer.parseInt(obj2[1]);
                        int i = Integer.parseInt(obj2[2]);
                        if (i == 0) {
                            return true;
                        }

                        if (obj4 >= i) {
                            return true;
                        }
                    } catch (NumberFormatException numberFormatException) {
                    }
                }
            }

            if (!evalCheck274("Everything.exe")) {
                return true;
            }

            try {
                Thread.sleep(250L);
            } catch (Throwable failure2) {
                if (failure2 instanceof InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    return false;
                }

                throw Exceptions.rethrow(failure2);
            }
        }

        return false;

    }

    public static Object resolveObject402() {
        String obj = System.getenv("LOCALAPPDATA");
        if (obj != null && !obj.isBlank()) {
            String[] obj2 = new String[]{"Everything"};
            return Path.of(obj, obj2);
        } else {
            return null;
        }
    }

    public static boolean evalCheck274(Object obj) {
        Object obj2 = obj;

        try {
            String[] obj3 = new String[]{"tasklist.exe", "/FI", null, null};
            String str = ("IMAGENAME eq " + obj2);
            obj3[2] = str;
            obj3[3] = "/NH";
            Process process = new ProcessBuilder(obj3).start();
            byte[] bytes = process.getInputStream().readAllBytes();
            Charset iso88591 = StandardCharsets.ISO_8859_1;
            String str2 = buildText99(bytes, iso88591);
            TimeUnit seconds = TimeUnit.SECONDS;
            process.waitFor(5L, seconds);
            Locale root = Locale.ROOT;
            String str3 = str2.toLowerCase(root);
            Locale root2 = Locale.ROOT;
            String str4 = ((String)obj2).toLowerCase(root2);
            return str3.contains(str4);
        } catch (Throwable failure) {
            if (!(failure instanceof InterruptedException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            boolean obj4 = (Exception)failure instanceof InterruptedException;
            if (obj4) {
                Thread.currentThread().interrupt();
            }

            return false;
        }

    }

    public static boolean evalCheck278(Object obj) {
        Object obj2 = obj;
        if (obj == null) {
            return false;
        }

        try {
            String[] obj3 = new String[2];
            String str = ((Path)obj2).toString();
            obj3[0] = str;
            obj3[1] = "-reindex";
            ProcessBuilder processBuilder = new ProcessBuilder(obj3).redirectErrorStream(true);
            Redirect discard = Redirect.DISCARD;
            Process process = processBuilder.redirectOutput(discard).start();
            TimeUnit seconds = TimeUnit.SECONDS;
            if (!process.waitFor(8L, seconds)) {
                process.destroy();
            }

            return true;
        } catch (Throwable failure) {
            if (failure instanceof IOException ioEx) {
                ((Logger)state369).debug("Unable to request an Everything reindex", ioEx);
            } else {
                if (!(failure instanceof InterruptedException interruptedException)) {
                    throw Exceptions.rethrow(failure);
                }

                Thread.currentThread().interrupt();
            }

            return false;
        }

    }

    public static void execStep632(long l) {
        long obj = l;

        try {
            Thread.sleep(obj);
        } catch (Throwable failure) {
            if (!(failure instanceof InterruptedException interruptedException)) {
                throw Exceptions.rethrow(failure);
            }

            Thread.currentThread().interrupt();
        }

    }

    public static void execStep670(Object obj) {
        Object obj2 = obj;
        if (obj != null) {
            try {
                String[] obj3 = new String[2];
                String str = ((Path)obj2).toString();
                obj3[0] = str;
                obj3[1] = "-exit";
                ProcessBuilder processBuilder = new ProcessBuilder(obj3).redirectErrorStream(true);
                Redirect discard = Redirect.DISCARD;
                Process process = processBuilder.redirectOutput(discard).start();
                TimeUnit seconds = TimeUnit.SECONDS;
                if (!process.waitFor(8L, seconds)) {
                    process.destroy();
                }
            } catch (Throwable failure) {
                if (failure instanceof IOException ioEx) {
                    ((Logger)state369).debug("Unable to close Everything", ioEx);
                } else {
                    if (!(failure instanceof InterruptedException interruptedException)) {
                        throw Exceptions.rethrow(failure);
                    }

                    Thread.currentThread().interrupt();
                }
            }
        }

        EndpointBlockerController.resolveLabel50("svc stop Everything", 20000L);

        for (int i = 0; i < 50 && evalCheck274("Everything.exe"); i++) {
            execStep632(100L);
        }

    }

    public static void execStep679(Object obj) {
        Object obj2 = obj;
        if (obj != null) {
            LinkOption[] obj3 = new LinkOption[0];
            if (Files.isDirectory((Path)obj, obj3)) {
                String[] obj4 = new String[]{"Run History.csv", "Run History.backup.csv", "Search History.csv", "Search History.backup.csv"};
                int length = Array.getLength(obj4);

                for (int i = 0; i < length; i++) {
                    Object obj5 = obj4[i];
                    execStep696(((Path)obj2).resolve((String)obj5));
                }

                String[] obj6 = new String[]{
                    "Session.json", "Session.backup.json", "Everything.ini", "Everything.backup.ini", "Bookmarks.csv", "Filters.csv"
                };
                int length2 = Array.getLength(obj6);

                for (int i2 = 0; i2 < length2; i2++) {
                    Object obj7 = obj6[i2];
                    execStep263(((Path)obj2).resolve((String)obj7));
                }

                return;
            }
        }

    }

    public static void execStep813(Object obj, Object obj2) {
        Object obj3 = obj2;
        ArrayList list = new ArrayList();
        Object obj4;
        if (obj == null) {
            obj4 = null;
        } else {
            obj4 = resolveObject52(obj, "db_location");
        }

        if (obj4 != null && !((String)obj4).isBlank()) {
            String[] obj5 = new String[0];
            Path path = Path.of((String)obj4, obj5);
            LinkOption[] linkOptionArr = new LinkOption[0];
            if (!Files.isDirectory(path, linkOptionArr) && path.getParent() != null) {
                path = path.getParent();
            }

            list.add(path);
        }

        int length = Array.getLength(obj2);

        for (int i = 0; i < length; i++) {
            Object obj6 = ((Object[])obj3)[i];
            if (obj6 != null) {
                list.add(obj6);
            }
        }

        for (Object obj7 : list) {
            Path obj8 = (Path)obj7;
            LinkOption[] linkOptionArr2 = new LinkOption[0];
            if (Files.isDirectory(obj8, linkOptionArr2)) {
                try (DirectoryStream directoryStream = Files.newDirectoryStream(obj8, "Everything*.db*")) {
                    for (Object obj9 : directoryStream) {
                        Path obj10 = (Path)obj9;

                        try {
                            Files.deleteIfExists(obj10);
                        } catch (Throwable failure) {
                            if (!(failure instanceof IOException ioEx)) {
                                throw Exceptions.rethrow(failure);
                            }

                            ((Logger)state369).debug("Unable to remove {}", obj10, ioEx);
                        }
                    }
                } catch (Throwable failure4) {
                    if (!(failure4 instanceof IOException ioEx2)) {
                        throw Exceptions.rethrow(failure4);
                    }

                    ((Logger)state369).debug("Unable to list {}", obj8, ioEx2);
                }
            }
        }


    }

    public static Object resolveObject52(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (!Files.isRegularFile((Path)obj, linkOptionArr)) {
            return null;
        }

        try {
            byte[] obj5 = Files.readAllBytes((Path)obj3);
            Object obj6 = resolveObject120(obj5);
            String str = buildText103(obj5, (Charset)obj6);
            String str2 = (obj4 + "=");
            String[] strings = str.split("\\R");
            int length = Array.getLength(strings);

            for (int i = 0; i < length; i++) {
                Object obj7 = strings[i];
                if (((String)obj7).startsWith(str2)) {
                    int obj8 = str2.length();
                    return ((String)obj7).substring(obj8).strip();
                }
            }
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }

            ((Logger)state369).debug("Unable to read {}", obj, ioEx);
        }

        return null;

    }

    public static void execStep263(Object obj) {
        Object obj2 = obj;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (Files.isRegularFile((Path)obj, linkOptionArr)) {
            try {
                byte[] obj3 = Files.readAllBytes((Path)obj2);
                Object obj4 = resolveObject120(obj3);
                String str = buildText75(obj3, (Charset)obj4);
                Object obj5 = resolveObject354(str);
                if (!((String)obj5).equals(str)) {
                    byte[] bytes = ((String)obj5).getBytes((Charset)obj4);
                    OpenOption[] openOptionArr = new OpenOption[0];
                    Files.write((Path)obj2, bytes, openOptionArr);
                }
            } catch (Throwable failure) {
                if (!(failure instanceof IOException ioEx)) {
                    throw Exceptions.rethrow(failure);
                }

                ((Logger)state369).debug("Unable to scrub {}", obj, ioEx);
            }
        }

    }

    public static void execStep696(Object obj) {
        Object obj2 = obj;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (Files.isRegularFile((Path)obj, linkOptionArr)) {
            try {
                byte[] obj3 = Files.readAllBytes((Path)obj2);
                Object obj4 = resolveObject120(obj3);
                List list = List.of(buildText27(obj3, (Charset)obj4).split("\\R", -1));
                ArrayList list2 = new ArrayList(list);
                int i = list2.size();
                Predicate pred = resolvePredicate78();
                list2.removeIf(pred);
                if (list2.size() == i) {
                    return;
                }

                byte[] bytes = String.join("\r\n", list2).getBytes((Charset)obj4);
                OpenOption[] openOptionArr = new OpenOption[0];
                Files.write((Path)obj2, bytes, openOptionArr);
            } catch (Throwable failure) {
                if (!(failure instanceof IOException ioEx)) {
                    throw Exceptions.rethrow(failure);
                }

                ((Logger)state369).debug("Unable to scrub {}", obj, ioEx);
            }
        }

    }

    public static Object resolveObject120(Object obj) {
        Object obj2 = obj;

        try {
            CharsetDecoder obj3 = StandardCharsets.UTF_8.newDecoder();
            ByteBuffer byteBuffer = ByteBuffer.wrap((byte[])obj2);
            obj3.decode(byteBuffer);
            return StandardCharsets.UTF_8;
        } catch (Throwable failure) {
            if (failure instanceof Exception ex) {
                return Charset.forName("windows-1251");
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static Object resolveObject354(Object obj) {
        Object obj2 = obj;
        String[] strings = new String[]{"Veylance", "veylance", "VEYLANCE"};
        int length = Array.getLength(strings);

        for (int i = 0; i < length; i++) {
            Object obj3 = strings[i];
            if (((String)obj2).contains((CharSequence)obj3)) {
                obj2 = ((String)obj2).replace((CharSequence)obj3, "minecft");
            }
        }

        return obj2;

    }

    public static boolean readValue621(ProcessHandle processHandle) {
        return lmb_locate_0(processHandle);
    }

    public static Path readValue622(ProcessHandle processHandle) {
        return lmb_locate_1(processHandle);
    }

    public static boolean readValue623(Path path) {
        return lmb_locate_2(path);
    }

    public static boolean readValue624(String str) {
        return lmb_scrubHistory_0(str);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/unhook/everything");
        state369 = logger;
        String[] strings = new String[]{"C:\\Program Files\\Everything\\Everything.exe", "C:\\Program Files (x86)\\Everything\\Everything.exe"};
        labelArray48 = strings;
    }
}
