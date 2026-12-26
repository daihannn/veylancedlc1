package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public final class ClientSupport22 {
    private static final String[] labelArray55;
    private static final String[] labelArray56;
    public static final String[] labelArray57;
    private static final String[][] labelArray58;

    private ClientSupport22() {
    }

    public static boolean text(String str) {
        return textImpl(str);
    }

    public static boolean name(String str) {
        return nameImpl(str);
    }

    public static boolean blob(byte[] var0_arg) {
        Object obj = var0_arg;
        Object obj2 = obj;
        if (obj == null) {
            return false;
        }

        if (Array.getLength(obj) < 5) {
            return false;
        }

        String[] obj3 = labelArray55;
        int length = Array.getLength(obj3);

        for (int i = 0; i < length; i++) {
            Object obj4 = obj3[i];
            if (evalCheck353(obj2, obj4) || evalCheck30(obj2, obj4)) {
                return true;
            }
        }

        return false;

        }

    public static byte[] scrubEnvironment(byte[] var0_arg) {
        Object obj = var0_arg;
        Object obj2 = obj;
        byte[] bytes = null;
        String[][] strings = labelArray58;
        int length = Array.getLength(strings);

        for (int i = 0; i < length; i++) {
            Object obj3 = ((Object[])strings)[i];
            Object obj4 = ((Object[])obj3)[0];
            Object obj5 = ((Object[])obj3)[1];
            byte b = 0;

            while (true) {
                int obj6 = ((String)obj4).length() * 2;
                int i2 = b + obj6;
                int length2 = Array.getLength(obj2);
                if (i2 > length2) {
                    break;
                }

                if (evalCheck136(obj2, b, obj4)) {
                    if (bytes == null) {
                        bytes = (byte[])((byte[])obj2).clone();
                    }

                    int obj7 = 0;

                    while (true) {
                        int obj8 = ((String)obj4).length();
                        if (obj7 >= obj8) {
                            break;
                        }

                        int obj9 = obj7 * 2;
                        int i3 = b + obj9;
                        byte b2 = (byte)((String)obj5).charAt(obj7);
                        bytes[i3] = b2;
                        int i4 = obj7 * 2;
                        int i5 = b + i4 + 1;
                        bytes[i5] = 0;
                        obj7++;
                    }
                }

                b = (byte)(b + 2);
            }
        }

        return (byte[])(bytes);

        }

    public static boolean platformWindows() {
        String property = System.getProperty("os.name", "");
        Locale root = Locale.ROOT;
        return property.toLowerCase(root).contains("win");
        }

    public static String decode(byte[] var0_arg) {
        Object obj = var0_arg;
        Object obj2 = obj;
        if (obj != null && Array.getLength(obj) != 0) {
            int length;
            for (length = Array.getLength(obj); length >= 2; length -= 2) {
                int obj3 = length - 1;
                if (((byte[])obj2)[obj3] != 0) {
                    break;
                }

                int obj4 = length - 2;
                if (((byte[])obj2)[obj4] != 0) {
                    break;
                }
            }

            if (length >= 2 && length % 2 == 0 && evalCheck54(obj2, length)) {
                Charset utf16le = StandardCharsets.UTF_16LE;
                return (String)(buildText105((byte[])obj2, 0, length, utf16le));
            }

            int obj5;
            for (obj5 = Array.getLength(obj2); obj5 > 0; obj5--) {
                int obj6 = obj5 - 1;
                if (((byte[])obj2)[obj6] != 0) {
                    break;
                }
            }

            Charset iso88591 = StandardCharsets.ISO_8859_1;
            return (String)(buildText73((byte[])obj2, 0, obj5, iso88591));
        } else {
            return (String)("");
        }

        }

    private static String buildText105(byte[] bytes, int i, int i2, Charset charset) {
        return new String(bytes, i, i2, charset);
    }

    private static String buildText73(byte[] bytes, int i, int i2, Charset charset) {
        return new String(bytes, i, i2, charset);
    }

    public static boolean nameImpl(Object obj) {
        if (obj != null && !((String)obj).isEmpty()) {
            Locale root = Locale.ROOT;
            String str = ((String)obj).toLowerCase(root);
            String[] strings = labelArray56;
            int length = Array.getLength(strings);

            for (int i = 0; i < length; i++) {
                Object obj2 = strings[i];
                if (str.contains((CharSequence)obj2)) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }

    }

    public static boolean textImpl(Object obj) {
        if (obj != null && !((String)obj).isEmpty()) {
            Locale root = Locale.ROOT;
            String str = ((String)obj).toLowerCase(root);
            String[] strings = labelArray55;
            int length = Array.getLength(strings);

            for (int i = 0; i < length; i++) {
                Object obj2 = strings[i];
                if (str.contains((CharSequence)obj2)) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }

    }

    public static boolean evalCheck30(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int i = 0;

        while (true) {
            int obj5 = ((String)obj4).length() * 2;
            int i2 = i + obj5;
            int length = Array.getLength(obj3);
            if (i2 > length) {
                return false;
            }

            if (evalCheck136(obj3, i, obj4)) {
                return true;
            }

            i++;
        }

    }

    public static boolean evalCheck54(Object obj, int i) {
        Object obj2 = obj;
        int i2 = i;
        int i3 = 0;

        for (int i4 = 1; i4 < i2; i4 += 2) {
            if (((byte[])obj2)[i4] != 0) {
                i3++;
            }
        }

        int obj3 = i3 * 4;
        int i5 = i2 / 2;
        return obj3 <= i5;
    }

    public static boolean evalCheck136(Object obj, int i, Object obj2) {
        Object obj3 = obj;
        int i2 = i;
        Object obj4 = obj2;
        int i3 = 0;

        while (true) {
            int obj5 = ((String)obj4).length();
            if (i3 >= obj5) {
                return true;
            }

            int obj6 = i3 * 2;
            int i4 = i2 + obj6 + 1;
            if (((byte[])obj3)[i4] != 0) {
                return false;
            }

            int obj7 = i3 * 2;
            int i5 = i2 + obj7;
            int i6 = ((byte[])obj3)[i5] & 255;
            if (i6 >= 65 && i6 <= 90) {
                i6 += 32;
            }

            char obj8 = ((String)obj4).charAt(i3);
            if (i6 != obj8) {
                return false;
            }

            i3++;
        }
    }

    public static boolean evalCheck353(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int i = ((String)obj2).length();
        int i2 = 0;

        label35:
        while (true) {
            int obj5 = i2 + i;
            int length = Array.getLength(obj3);
            if (obj5 > length) {
                return false;
            }

            for (int i3 = 0; i3 < i; i3++) {
                int obj6 = i2 + i3;
                int i4 = ((byte[])obj3)[obj6] & 255;
                if (i4 >= 65 && i4 <= 90) {
                    i4 += 32;
                }

                char obj7 = ((String)obj4).charAt(i3);
                if (i4 != obj7) {
                    i2++;
                    continue label35;
                }
            }

            return true;
        }

    }

    static {
        String[] obj = new String[]{"veylance", "pidoras", "journaltrace", "devicecacheworker", "baritone"};
        labelArray55 = obj;
        String[] strings = new String[]{"veylance", "pidoras", "journaltrace", "devicecacheworker", "unhook", "baritone"};
        labelArray56 = strings;
        String[] strings2 = new String[]{"veylance", "pidoras", "journaltrace", "devicecacheworker", "unhook", "baritone"};
        labelArray57 = strings2;
        String[][] strings3 = new String[2][];
        String[] strings4 = new String[]{"veylance", "minecft"};
        ((Object[])strings3)[0] = strings4;
        String[] strings5 = new String[]{"pidoras", "minecft"};
        ((Object[])strings3)[1] = strings5;
        labelArray58 = strings3;
    }
}
