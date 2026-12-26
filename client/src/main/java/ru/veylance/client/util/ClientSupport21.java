package ru.veylance.client.util;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.api.EndpointBlockerController;

import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientSupport21 {
    private static final Object state417;
    private static final long stamp297;
    private static final Object state418;
    private static final String label382 = "Software\\Microsoft\\Windows\\CurrentVersion\\Explorer";
    private static final String label383 = "Software\\Classes\\Local Settings\\Software\\Microsoft\\Windows\\Shell";

    private ClientSupport21() {
    }

    public static void process217() {
        if (ClientSupport22.platformWindows()) {
            long obj = System.nanoTime();
            ClientSupport16.hide();
            int i = calcNum143();
            int i2 = ClientSupport3.calcNum77();
            int i3 = calcNum(2147483649L, "Software\\Classes\\Local Settings\\Software\\Microsoft\\Windows\\Shell\\MuiCache");
            int i4 = ClientSupport3.calcNum45();
            int i5 = calcNum(2147483649L, "Software\\Microsoft\\Windows\\CurrentVersion\\Explorer\\RecentDocs");
            int i6 = calcNum(2147483649L, "Software\\Microsoft\\Windows\\CurrentVersion\\Explorer\\ComDlg32");
            int i7 = calcNum18();
            int i8 = calcNum(2147483649L, "Software\\Microsoft\\Windows NT\\CurrentVersion\\AppCompatFlags\\Compatibility Assistant\\Store");
            int i9 = calcNum93();
            int i10 = calcNum43();
            int i11 = calcNum60();
            int i12 = calcNum140();
            int i13 = calcNum129();
            int i14 = calcNum89();
            String str = EndpointBlockerController.resolveLabel50("usn", 30000L);
            ClientSupport8.freshenQuietly();
            Object obj2 = state417;
            Object[] args = new Object[16];
            Integer i15 = i;
            args[0] = i15;
            Integer i16 = i2;
            args[1] = i16;
            Integer i17 = i3;
            args[2] = i17;
            Integer i18 = i4;
            args[3] = i18;
            Integer i19 = i5;
            args[4] = i19;
            Integer i20 = i6;
            args[5] = i20;
            Integer i21 = i7;
            args[6] = i21;
            Integer i22 = i8;
            args[7] = i22;
            Integer i23 = i9;
            args[8] = i23;
            Integer i24 = i10;
            args[9] = i24;
            Integer i25 = i11;
            args[10] = i25;
            Integer i26 = i12;
            args[11] = i26;
            Integer i27 = i13;
            args[12] = i27;
            Integer i28 = i14;
            args[13] = i28;
            args[14] = str;
            Long l = (System.nanoTime() - obj) / 1000000L;
            args[15] = l;
            ((Logger)obj2)
                .info(
                    "Trace scrub: prefetch={} userassist={} muicache={} runmru={} recent={} comdlg={} shellbags={} compat={} bam={} links={} jumplists={} ps={} temp={} zone={} usn=[{}] in {}ms",
                    args
                );
        }
        }

    public static void process216() {
        if (ClientSupport22.platformWindows()) {
            long obj = System.nanoTime();
            long l = ((AtomicLong)state418).get();
            if (Long.compare(l, 0L) != 0) {
                long obj2 = obj - l;
                long l2 = stamp297;
                if (Long.compare(obj2, l2) < 0) {
                    return;
                }
            }

            if (((AtomicLong)state418).compareAndSet(l, obj)) {
                try {
                    calcNum143();
                    EndpointBlockerController.resolveLabel50("usn", 30000L);
                    ClientSupport8.freshenQuietly();
                } catch (RuntimeException failure) {
                    ((Logger)state417).debug("Unable to reassert the trace scrub", failure);
                }
            }
        }
        }

    private static Predicate<String> resolvePredicate165() {
        return ((Predicate)((_p0) -> ClientSupport22.text((String)_p0)));
    }

    private static String buildText91(char[] chars) {
        return new String(chars);
    }

    public static int calcNum(long l, Object obj) {
        return ClientSupport3.calcNum163(l, obj, 0);
    }

    public static int calcNum18() {
        int obj = calcNum(2147483649L, "Software\\Microsoft\\Windows\\Shell\\BagMRU");
        int i = obj;
        int i2 = calcNum(2147483649L, "Software\\Microsoft\\Windows\\Shell\\Bags");
        int i3 = i + i2;
        int i4 = calcNum(2147483649L, "Software\\Classes\\Local Settings\\Software\\Microsoft\\Windows\\Shell\\BagMRU");
        int i5 = i3 + i4;
        int i6 = calcNum(2147483649L, "Software\\Classes\\Local Settings\\Software\\Microsoft\\Windows\\Shell\\Bags");
        return i5 + i6;
    }

    public static int calcNum43() {
        Object obj = resolveObject514("Microsoft\\Windows\\Recent");
        if (obj == null) {
            return 0;
        }

        int obj2 = 0;

        try (DirectoryStream directoryStream = Files.newDirectoryStream((Path)obj, "*.lnk")) {
            for (Object obj3 : directoryStream) {
                Path obj4 = (Path)obj3;
                if ((ClientSupport22.name(obj4.getFileName().toString()) || evalCheck268(obj4)) && evalCheck2(obj4)) {
                    obj2++;
                }
            }
        } catch (Throwable failure3) {
            if (!(failure3 instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure3);
            }

            ((Logger)state417).debug("Unable to list {}", obj, ioEx);
        }

        return obj2;


    }

    public static int calcNum60() {
        Object obj = resolveObject514("Microsoft\\Windows\\Recent");
        if (obj == null) {
            return 0;
        }

        int obj2 = 0;
        String[] strings = new String[]{"AutomaticDestinations", "CustomDestinations"};
        int length = Array.getLength(strings);

        for (int i = 0; i < length; i++) {
            Object obj3 = strings[i];
            Path path = ((Path)obj).resolve((String)obj3);
            LinkOption[] linkOptionArr = new LinkOption[0];
            if (Files.isDirectory(path, linkOptionArr)) {
                try (DirectoryStream directoryStream = Files.newDirectoryStream(path)) {
                    for (Object obj4 : directoryStream) {
                        Path obj5 = (Path)obj4;
                        if (evalCheck268(obj5) && evalCheck2(obj5)) {
                            obj2++;
                        }
                    }
                } catch (Throwable failure3) {
                    if (!(failure3 instanceof IOException ioEx)) {
                        throw Exceptions.rethrow(failure3);
                    }

                    ((Logger)state417).debug("Unable to list {}", path, ioEx);
                }
            }
        }

        return obj2;


    }

    public static int calcNum89() {
        ArrayList obj = new ArrayList();
        Path path = FabricLoader.getInstance().getGameDir().toAbsolutePath().normalize().resolve(".cache");
        obj.add(path);
        Path path2 = ClientPaths.root();
        obj.add(path2);
        int i = 0;

        for (Object obj2 : obj) {
            int obj3 = calcNum149((Path)obj2, 0);
            i += obj3;
        }

        return i;
    }

    public static int calcNum93() {
        int obj = calcNum(2147483650L, "SYSTEM\\CurrentControlSet\\Services\\bam\\State\\UserSettings");
        int i = obj;
        int i2 = calcNum(2147483650L, "SYSTEM\\CurrentControlSet\\Services\\bam\\UserSettings");
        return i + i2;
    }

    public static int calcNum129() {
        String property = System.getProperty("java.io.tmpdir");
        if (property != null && !property.isBlank()) {
            String[] obj = new String[0];
            Path path = Path.of(property, obj);
            LinkOption[] linkOptionArr = new LinkOption[0];
            if (!Files.isDirectory(path, linkOptionArr)) {
                return 0;
            }

            int obj2 = 0;

            try (DirectoryStream directoryStream = Files.newDirectoryStream(path)) {
                for (Object obj3 : directoryStream) {
                    Path obj4 = (Path)obj3;
                    if (ClientSupport22.name(obj4.getFileName().toString())) {
                        LinkOption[] obj5 = new LinkOption[0];
                        if (Files.isDirectory(obj4, obj5)) {
                            if (evalCheck374(obj4)) {
                                obj2++;
                            }
                        } else if (evalCheck2(obj4)) {
                            obj2++;
                        }
                    }
                }
            } catch (Throwable failure3) {
                if (!(failure3 instanceof IOException ioEx)) {
                    throw Exceptions.rethrow(failure3);
                }

                ((Logger)state417).debug("Unable to list {}", path, ioEx);
            }

            return obj2;
        } else {
            return 0;
        }


    }

    public static int calcNum140() {
        Object obj = resolveObject514("Microsoft\\Windows\\PowerShell\\PSReadLine");
        if (obj == null) {
            return 0;
        }

        Path obj2 = ((Path)obj).resolve("ConsoleHost_history.txt");
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (!Files.isRegularFile(obj2, linkOptionArr)) {
            return 0;
        }

        try {
            Charset utf8 = StandardCharsets.UTF_8;
            List list = Files.readAllLines(obj2, utf8);
            ArrayList list2 = new ArrayList(list);
            int i = list2.size();
            Predicate pred = resolvePredicate165();
            list2.removeIf(pred);
            if (list2.size() == i) {
                return 0;
            }

            String obj3 = String.join(System.lineSeparator(), list2);
            Charset utf82 = StandardCharsets.UTF_8;
            byte[] bytes = obj3.getBytes(utf82);
            OpenOption[] openOptionArr = new OpenOption[0];
            Files.write(obj2, bytes, openOptionArr);
            int i2 = list2.size();
            return i - i2;
        } catch (Throwable failure) {
            if (failure instanceof IOException ioEx) {
                ((Logger)state417).debug("Unable to scrub the PowerShell history", ioEx);
                return 0;
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static int calcNum143() {
        String[] obj = ClientSupport22.labelArray57;
        String str = String.join(",", obj);
        return calcNum114(EndpointBlockerController.resolveLabel50(("prefetch " + str), 20000L), "PREFETCH ");
    }

    public static boolean evalCheck2(Object obj) {
        Object obj2 = obj;

        try {
            return Files.deleteIfExists((Path)obj2);
        } catch (Throwable failure) {
            if (failure instanceof IOException ioEx) {
                return false;
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static Object resolveObject119(Object obj) {
        if (obj == null) {
            return "";
        }

        char[] obj2 = ((String)obj).toCharArray();
        int i = 0;

        while (true) {
            int length = Array.getLength(obj2);
            if (i >= length) {
                return buildText91(obj2);
            }

            char obj3 = obj2[i];
            if (obj3 >= 'a' && obj3 <= 'z') {
                int obj4 = (obj3 - 'a' + 13) % 26;
                char ch = (char)(97 + obj4);
                obj2[i] = ch;
            } else if (obj3 >= 'A' && obj3 <= 'Z') {
                int obj5 = (obj3 - 'A' + 13) % 26;
                char ch2 = (char)(65 + obj5);
                obj2[i] = ch2;
            }

            i++;
        }

    }

    public static boolean evalCheck268(Object obj) {
        Object obj2 = obj;

        try {
            long obj3 = Files.size((Path)obj2);
            return Long.compare(obj3, 0L) > 0 && Long.compare(obj3, 4194304L) <= 0 ? ClientSupport22.blob(Files.readAllBytes((Path)obj2)) : false;
        } catch (Throwable failure) {
            if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj4 = (Exception)failure;
            return false;
        }

    }

    public static int calcNum114(Object obj, Object obj2) {
        if (obj != null && ((String)obj).startsWith((String)obj2)) {
            int obj3 = ((String)obj2).length();
            String str = ((String)obj).substring(obj3).strip();
            int i = str.indexOf(32);
            if (i >= 0) {
                str = str.substring(0, i);
            }

            try {
                return Integer.parseInt(str);
            } catch (NumberFormatException failure) {
                return 0;
            }
        } else {
            return 0;
        }

    }

    public static Object resolveObject514(Object obj) {
        String obj2 = System.getenv("APPDATA");
        if (obj2 != null && !obj2.isBlank()) {
            String[] obj3 = new String[1];
            obj3[0] = (String)(obj);
            return Path.of(obj2, obj3);
        } else {
            return null;
        }
    }

    public static int calcNum149(Object obj, int i) {
        Object obj2 = obj;
        int i2 = i;
        if (i <= 4 && obj != null) {
            LinkOption[] obj3 = new LinkOption[0];
            if (Files.isDirectory((Path)obj, obj3)) {
                int obj4 = 0;

                try (DirectoryStream directoryStream = Files.newDirectoryStream((Path)obj2)) {
                    for (Object obj5 : directoryStream) {
                        Path obj6 = (Path)obj5;
                        LinkOption[] linkOptionArr = new LinkOption[0];
                        if (Files.isDirectory(obj6, linkOptionArr)) {
                            int obj7 = i2 + 1;
                            int i3 = calcNum149(obj6, obj7);
                            obj4 += i3;
                        } else if (WindowsAlternateStreams.deleteStream(obj6, "Zone.Identifier")) {
                            obj4++;
                        }
                    }
                } catch (Throwable failure3) {
                    if (!(failure3 instanceof IOException ioEx)) {
                        throw Exceptions.rethrow(failure3);
                    }

                    ((Logger)state417).debug("Unable to walk {}", obj, ioEx);
                }

                return obj4;
            }
        }

        return 0;


    }

    public static boolean evalCheck374(Object obj) {
        Object obj2 = obj;
        boolean flag = true;

        try (DirectoryStream directoryStream = Files.newDirectoryStream((Path)obj2)) {
            for (Object obj3 : directoryStream) {
                Path obj4 = (Path)obj3;
                LinkOption[] linkOptionArr = new LinkOption[0];
                if (Files.isDirectory(obj4, linkOptionArr)) {
                    boolean obj5 = evalCheck374(obj4);
                    flag &= obj5;
                } else {
                    boolean obj6 = evalCheck2(obj4);
                    flag &= obj6;
                }
            }
        } catch (Throwable failure3) {
            if (failure3 instanceof IOException ioEx2) {
                return false;
            }

            throw Exceptions.rethrow(failure3);
        }

        if (!flag) {
            return false;
        }

        try {
            return Files.deleteIfExists((Path)obj2);
        } catch (Throwable failure4) {
            if (failure4 instanceof IOException ioEx) {
                return false;
            } else {
                throw Exceptions.rethrow(failure4);
            }
        }


    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/unhook/trace");
        state417 = logger;
        long l = TimeUnit.SECONDS.toNanos(120L);
        stamp297 = l;
        AtomicLong atomicLong = new AtomicLong();
        state418 = atomicLong;
    }
}
