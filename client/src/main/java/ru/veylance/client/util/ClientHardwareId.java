package ru.veylance.client.util;

import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.WinReg;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;

public final class ClientHardwareId {
    private static volatile Object cachedId;

    private ClientHardwareId() {
    }

    public static String get() {
        return (String)getImpl();
    }

    public static Object getImpl() {
        Object cachedId = ClientHardwareId.cachedId;
        if (cachedId != null) {
            return cachedId;
        }

        Object cachedId2 = System.getProperty("veylance.hwid", "").strip();
        if (((String)cachedId2).length() < 8) {
            String obj = System.getenv("NX_HWID");
            if (obj != null) {
                cachedId2 = obj.strip();
            }
        }

        if (((String)cachedId2).length() < 8) {
            cachedId2 = platformIdImpl();
        }

        ClientHardwareId.cachedId = cachedId2;
        return cachedId2;
    }

    public static Object platformIdImpl() {
        String property = System.getProperty("os.name", "");
        Locale root = Locale.ROOT;
        String str = property.toLowerCase(root);
        StringBuilder sb = new StringBuilder(str).append('|');
        String property2 = System.getProperty("os.arch", "");
        StringBuilder sb2 = sb.append(property2);

        try {
            if (str.contains("win")) {
                StringBuilder obj = sb2.append('|');
                String str2 = Advapi32Util.registryGetStringValue(WinReg.HKEY_LOCAL_MACHINE, "SOFTWARE\\Microsoft\\Cryptography", "MachineGuid");
                obj.append(str2);
                StringBuilder sb3 = sb2.append('|');
                Object orDefault = System.getenv().getOrDefault("PROCESSOR_IDENTIFIER", "");
                String str3 = (String)orDefault;
                sb3.append(str3);
            } else if (str.contains("mac")) {
                String[] obj2 = new String[]{"ioreg", "-rd1", "-c", "IOPlatformExpertDevice"};
                Process process = new ProcessBuilder(obj2).start();
                InputStream inputStream = process.getInputStream();
                Charset utf8 = StandardCharsets.UTF_8;
                InputStreamReader inputStreamReader = new InputStreamReader(inputStream, utf8);

                try (BufferedReader bufferedReader = new BufferedReader(inputStreamReader)) {
                    while (true) {
                        String obj3 = bufferedReader.readLine();
                        if (obj3 == null) {
                            break;
                        }

                        if (obj3.contains("IOPlatformUUID")) {
                            StringBuilder obj4 = sb2.append('|');
                            String str4 = obj3.strip();
                            obj4.append(str4);
                        }
                    }
                }
            } else {
                String[] obj5 = new String[]{"/etc/machine-id", "/var/lib/dbus/machine-id"};
                int length = Array.getLength(obj5);

                for (int i = 0; i < length; i++) {
                    Object obj6 = obj5[i];
                    String[] strings = new String[0];
                    Path path = Path.of((String)obj6, strings);
                    if (Files.isReadable(path)) {
                        StringBuilder obj7 = sb2.append('|');
                        String str5 = Files.readString(path).strip();
                        obj7.append(str5);
                        break;
                    }
                }
            }
        } catch (Throwable err) {
            if (!(err instanceof LinkageError) && !(err instanceof Exception)) {
                throw Exceptions.rethrow(err);
            }

            StringBuilder obj8 = sb2.append('|');
            String property3 = System.getProperty("user.name", "");
            StringBuilder sb4 = obj8.append(property3).append('|');
            int i2 = Runtime.getRuntime().availableProcessors();
            sb4.append(i2);
        }

        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            String str6 = sb2.toString();
            Charset utf82 = StandardCharsets.UTF_8;
            byte[] bytes = str6.getBytes(utf82);
            byte[] bytes2 = messageDigest.digest(bytes);
            return HexFormat.of().formatHex(bytes2, 0, 16);
        } catch (Throwable failure4) {
            if (failure4 instanceof Exception ex) {
                return ((Integer.toHexString(sb2.toString().hashCode())) + "veylance");
            } else {
                throw Exceptions.rethrow(failure4);
            }
        }


    }
}
