package ru.veylance.client.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientSupport9 {
    private static final Object state380;
    private static final Object state381;
    private static final String[] labelArray51;

    private ClientSupport9() {
    }

    public static void scrub(Path var0_arg) {
        Object obj = var0_arg;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (Files.isDirectory((Path)obj, linkOptionArr)) {
            execStep365(((Path)obj).resolve("latest.log"));
            execStep365(((Path)obj).resolve("debug.log"));
            execStep365(((Path)obj).resolve("console.log"));
            execStep582(obj);
        }
        }

    public static String filter(String str) {
        return (String)filterImpl(str);
    }

    private static String buildText(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    private static String buildText109(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    public static Object filterImpl(Object obj) {
        try {
            String[] obj2 = ((String)obj).split("\n", -1);
            int i = ((String)obj).length();
            StringBuilder stringBuilder = new StringBuilder(i);
            ArrayList list = new ArrayList();
            byte b = 1;
            int i2 = 0;

            while (true) {
                int length = Array.getLength(obj2);
                if (i2 >= length) {
                    evalCheck222(stringBuilder, list, (b & 1) != 0);
                    if (((String)obj).endsWith("\n") && stringBuilder.length() > 0) {
                        int obj4 = stringBuilder.length() - 1;
                        if (stringBuilder.charAt(obj4) != '\n') {
                            stringBuilder.append('\n');
                        }
                    }

                    return stringBuilder.toString();
                }

                Object obj3 = obj2[i2];
                int i3 = Array.getLength(obj2) - 1;
                boolean flag = i2 == i3;
                if (!flag || !((String)obj3).isEmpty()) {
                    if (((Pattern)state381).matcher((CharSequence)obj3).find() && !list.isEmpty()) {
                        b = (byte)(evalCheck222(stringBuilder, list, (b & 1) != 0) ? 1 : 0);
                        list.clear();
                    }

                    list.add(obj3);
                }

                i2++;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep365(Object obj) {
        try {
            try {
                Object obj2 = obj;
                LinkOption[] linkOptionArr = new LinkOption[0];
                if (Files.isRegularFile((Path)obj, linkOptionArr)) {
                    byte[] obj3;
                    try {
                        obj3 = Files.readAllBytes((Path)obj2);
                    } catch (Throwable err) {
                        if (!(err instanceof OutOfMemoryError) && !(err instanceof IOException)) {
                            throw Exceptions.rethrow(err);
                        }

                        return;
                    }

                    Charset utf8 = StandardCharsets.UTF_8;
                    Object filterResult = filterImpl(buildText(obj3, utf8));
                    Charset utf82 = StandardCharsets.UTF_8;
                    byte[] bytes = ((String)filterResult).getBytes(utf82);
                    int length = Array.getLength(bytes);
                    int length2 = Array.getLength(obj3);
                    if (length != length2) {
                        try {
                            OpenOption[] obj4 = new OpenOption[1];
                            StandardOpenOption write = StandardOpenOption.WRITE;
                            obj4[0] = write;

                            try (FileChannel fileChannel = FileChannel.open((Path)obj2, obj4)) {
                                fileChannel.truncate(0L);
                                ByteBuffer byteBuffer = ByteBuffer.wrap(bytes);
                                fileChannel.write(byteBuffer);
                            }
                        } catch (Throwable failure4) {
                            if (!(failure4 instanceof IOException ioEx)) {
                                throw Exceptions.rethrow(failure4);
                            }

                            ((Logger)state380).debug("Unable to filter {}", obj, ioEx);
                        }
                    }
                }
            } catch (Throwable failure5) {
                throw Exceptions.rethrow(failure5);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static boolean evalCheck222(Object obj, Object obj2, boolean flag) {
        Object obj3 = obj;
        Object obj4 = obj2;
        boolean flag2 = flag;
        if (!((List)obj2).isEmpty() && !evalCheck76(obj2)) {
            if (!flag2) {
                ((StringBuilder)obj).append('\n');
            }

            int obj5 = 0;

            while (true) {
                int obj6 = ((List)obj4).size();
                if (obj5 >= obj6) {
                    return false;
                }

                if (obj5 > 0) {
                    ((StringBuilder)obj3).append('\n');
                }

                Object obj7 = ((List)obj4).get(obj5);
                String str = (String)obj7;
                ((StringBuilder)obj3).append(str);
                obj5++;
            }
        } else {
            return flag;
        }
    }

    public static void execStep582(Object obj) {
        try {
            try {
                Object obj2 = obj;

                try (DirectoryStream directoryStream = Files.newDirectoryStream((Path)obj2, "*.log.gz")) {
                    for (Object obj3 : directoryStream) {
                        execStep438((Path)obj3);
                    }
                } catch (Throwable failure3) {
                    if (!(failure3 instanceof RuntimeException) && !(failure3 instanceof IOException)) {
                        throw Exceptions.rethrow(failure3);
                    }

                    Exception failure = (Exception)failure3;
                }
            } catch (Throwable failure4) {
                throw Exceptions.rethrow(failure4);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static boolean evalCheck76(Object obj) {
        try {
            for (Object obj2 : (List)obj) {
                String obj3 = (String)obj2;
                Locale root = Locale.ROOT;
                String str = obj3.toLowerCase(root);
                String[] strings = labelArray51;
                int length = Array.getLength(strings);

                for (int i = 0; i < length; i++) {
                    Object obj4 = strings[i];
                    if (str.contains((CharSequence)obj4)) {
                        return true;
                    }
                }
            }

            return false;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep350(Object obj, Object obj2, Object obj3) {
        try {
            try {
                LinkOption[] obj4 = new LinkOption[0];
                if (Files.isRegularFile((Path)obj, obj4)) {
                    long obj5 = Files.size((Path)obj);
                    if (Long.compare(obj5, 0L) > 0 && Long.compare(obj5, 67108864L) <= 0) {
                        Charset utf8 = StandardCharsets.UTF_8;
                        Object obj6 = resolveObject130(filter(Files.readString((Path)obj, utf8)), obj3);
                        Charset utf82 = StandardCharsets.UTF_8;
                        OpenOption[] openOptionArr = new OpenOption[3];
                        StandardOpenOption create = StandardOpenOption.CREATE;
                        openOptionArr[0] = create;
                        StandardOpenOption truncateExisting = StandardOpenOption.TRUNCATE_EXISTING;
                        openOptionArr[1] = truncateExisting;
                        StandardOpenOption write = StandardOpenOption.WRITE;
                        openOptionArr[2] = write;
                        Files.writeString((Path)obj2, (CharSequence)obj6, utf82, openOptionArr);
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

    public static void execStep438(Object obj) {
        try {
            try {
                Object obj2 = obj;

                String str;
                try {
                    OpenOption[] obj3 = new OpenOption[0];
                    InputStream inputStream = Files.newInputStream((Path)obj2, obj3);

                    try (GZIPInputStream gzipInputStream = new GZIPInputStream(inputStream)) {
                        byte[] obj4 = gzipInputStream.readAllBytes();
                        Charset utf8 = StandardCharsets.UTF_8;
                        str = buildText109(obj4, utf8);
                    }
                } catch (Throwable err) {
                    if (!(err instanceof OutOfMemoryError) && !(err instanceof IOException)) {
                        throw Exceptions.rethrow(err);
                    }

                    return;
                }

                Object filterResult = filterImpl(str);
                if (!((String)filterResult).equals(str)) {
                    try {
                        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

                        try (GZIPOutputStream gzipOutputStream = new GZIPOutputStream(byteArrayOutputStream)) {
                            Charset utf82 = StandardCharsets.UTF_8;
                            byte[] bytes = ((String)filterResult).getBytes(utf82);
                            gzipOutputStream.write(bytes);
                        }

                        byte[] obj5 = byteArrayOutputStream.toByteArray();
                        OpenOption[] openOptionArr = new OpenOption[2];
                        StandardOpenOption truncateExisting = StandardOpenOption.TRUNCATE_EXISTING;
                        openOptionArr[0] = truncateExisting;
                        StandardOpenOption write = StandardOpenOption.WRITE;
                        openOptionArr[1] = write;
                        Files.write((Path)obj2, obj5, openOptionArr);
                    } catch (Throwable failure6) {
                        if (!(failure6 instanceof IOException ioEx)) {
                            throw Exceptions.rethrow(failure6);
                        }

                        ((Logger)state380).debug("Unable to filter {}", obj, ioEx);
                    }
                }
            } catch (Throwable failure7) {
                throw Exceptions.rethrow(failure7);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject130(Object obj, Object obj2) {
        if (obj != null && !((String)obj).isEmpty()) {
            String obj3 = Matcher.quoteReplacement(((((Path)obj2).resolve("libraries").toString().replace('\\', '/')) + "/"));
            return ((String)obj)
                .replaceAll("(?i)[a-z]:[/\\\\]users[/\\\\][^\\s/\\\\]+[/\\\\]\\.gradle[/\\\\]caches[/\\\\]modules-2[/\\\\]files-2\\.1[/\\\\]", obj3)
                .replaceAll("(?i)(/libraries/[^\\s\"'<>]+?)/[0-9a-f]{32,40}(?=/)", "$1");
        } else {
            return obj;
        }
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/cloak");
        state380 = logger;
        Pattern pattern = Pattern.compile("^\\[\\d{2}:\\d{2}:\\d{2}\\]");
        state381 = pattern;
        String[] strings = new String[]{"veylance", "baritone", "doublejoiner", "doublejoin", "127.0.0.1", "38473", "funtime.su", "spookytime.su", "dexland.org"};
        labelArray51 = strings;
    }
}
