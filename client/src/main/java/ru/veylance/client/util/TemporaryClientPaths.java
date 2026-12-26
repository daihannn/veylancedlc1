package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.security.SecureRandom;
import java.util.Locale;

public final class TemporaryClientPaths {
    private static final Object RANDOM;
    private static final char[] ALPHABET;

    private TemporaryClientPaths() {
    }

    public static String nextName() {
        return (String)nextImpl();
    }

    private static String nameFromCharacters(char[] characters) {
        return new String(characters);
    }

    public static Object nextImpl() {
        try {
            char[] obj = new char[16];
            int i = 0;

            while (true) {
                int length = Array.getLength(obj);
                if (i >= length) {
                    return nameFromCharacters(obj);
                }

                char[] alphabet = ALPHABET;
                Object random = RANDOM;
                int length2 = Array.getLength(ALPHABET);
                int i2 = ((SecureRandom)random).nextInt(length2);
                char ch = alphabet[i2];
                obj[i] = ch;
                i++;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object createTempDirectoryImpl() {
        try {
            try {
                String[] obj = new String[5];
                String property = System.getProperty("java.io.tmpdir");
                obj[0] = property;
                Object environmentPathResult = environmentPathImpl("LOCALAPPDATA", "Temp");
                obj[1] = (String)(environmentPathResult);
                Object environmentPathResult2 = environmentPathImpl("TEMP", null);
                obj[2] = (String)(environmentPathResult2);
                Object environmentPathResult3 = environmentPathImpl("SystemRoot", "Temp");
                obj[3] = (String)(environmentPathResult3);
                obj[4] = "C:\\Windows\\Temp";
                int length = Array.getLength(obj);

                for (int i = 0; i < length; i++) {
                    Object obj2 = obj[i];
                    if (obj2 != null && !((String)obj2).isBlank()) {
                        try {
                            String[] obj3 = new String[0];
                            Path path = Path.of((String)obj2, obj3).toAbsolutePath().normalize();
                            Path root = path.getRoot();
                            if (root != null) {
                                String obj4 = root.toString();
                                Locale root2 = Locale.ROOT;
                                if (obj4.toUpperCase(root2).startsWith("C:")) {
                                    LinkOption[] obj5 = new LinkOption[0];
                                    if (Files.isDirectory(path, obj5)) {
                                        String obj6 = nextName();
                                        FileAttribute[] fileAttributeArr = new FileAttribute[0];
                                        return Files.createTempDirectory(path, obj6, fileAttributeArr);
                                    }
                                }
                            }
                        } catch (RuntimeException runtimeException) {
                        }
                    }
                }

                String obj7 = nextName();
                FileAttribute[] fileAttributeArr2 = new FileAttribute[0];
                return Files.createTempDirectory(obj7, fileAttributeArr2);
            } catch (Throwable failure2) {
                throw Exceptions.rethrow(failure2);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object environmentPathImpl(Object variable, Object child) {
        String obj = System.getenv((String)variable);
        if (obj != null && !obj.isBlank()) {
            if (child != null) {
                obj = (obj + "\\" + child);
            }

            return obj;
        } else {
            return null;
        }
    }

    static {
        SecureRandom secureRandom = new SecureRandom();
        RANDOM = secureRandom;
        char[] alphabet = "abcdefghijklmnopqrstuvwxyz0123456789".toCharArray();
        ALPHABET = alphabet;
    }
}
