package ru.veylance.client.account;
import ru.veylance.client.config.ClientPaths;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.sun.jna.Platform;
import com.sun.jna.platform.win32.Crypt32Util;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Base64.Decoder;
import java.util.Base64.Encoder;
import org.slf4j.Logger;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class ProxyManager {
    private static final Object LOGGER;
    public static final ProxyManager INSTANCE;
    private final List proxies;
    private int selectedIndex;
    private boolean enabled;
    private boolean loaded;

    private ProxyManager() {
        this.proxies = new ArrayList();
        this.selectedIndex = -1;
    }

    public synchronized List proxies() {
        return (List)proxiesImpl(this);
    }

    public synchronized int selectedIndex() {
        return selectedIndexImpl(this);
    }

    public synchronized boolean enabled() {
        return enabledImpl(this);
    }

    public synchronized ProxyManager.Proxy active() {
        return (ProxyManager.Proxy)activeImpl(this);
    }

    public synchronized void setEnabled(boolean enabled) {
        setEnabledImpl(this, enabled);
    }

    public synchronized void select(int index) {
        selectImpl(this, index);
    }

    public synchronized void add(ProxyManager.Proxy proxy) {
        addImpl(this, proxy);
    }

    public synchronized void remove(int index) {
        removeImpl(this, index);
    }

    public static ProxyManager.Proxy parse(ProxyManager.Type type_arg, String address_arg, String user_arg, String password_arg) {
        Object type = type_arg;
        Object address = address_arg;
        Object user = user_arg;
        Object password = password_arg;
        String str = ((String)address).strip();
        if (str.contains("://")) {
            int obj = str.indexOf("://") + 3;
            str = str.substring(obj);
        }

        ProxyManager.Type obj2 = ProxyManager.Type.HTTP;
        int i;
        if (type == obj2) {
            i = 8080;
        } else {
            i = 1080;
        }

        String obj3 = str;
        if (str.startsWith("[")) {
            int obj4 = str.indexOf(93);
            if (obj4 < 0) {
                return null;
            }

            obj3 = str.substring(1, obj4);
            int i2 = str.length();
            int i3 = obj4 + 2;
            if (i2 > i3) {
                int obj5 = obj4 + 1;
                if (str.charAt(obj5) == ':') {
                    int obj6 = obj4 + 2;
                    i = parsePortImpl(str.substring(obj6));
                }
            }
        } else if (str.indexOf(58) >= 0) {
            int obj7 = str.indexOf(58);
            int i4 = str.lastIndexOf(58);
            if (obj7 == i4) {
                int obj8 = str.indexOf(58);
                obj3 = str.substring(0, obj8);
                int i5 = str.indexOf(58) + 1;
                i = parsePortImpl(str.substring(i5));
            }
        }

        if (!obj3.isBlank() && i > 0 && i <= 65535) {
            Locale obj9 = Locale.ROOT;
            String str2 = obj3.toLowerCase(obj9);
            String str3 = ((String)user).strip();
            return (ProxyManager.Proxy)(new ProxyManager.Proxy((ProxyManager.Type)type, str2, i, str3, (String)password));
        } else {
            return null;
        }
        }

    private static String decodeString(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    public static Object activeImpl(Object instance) {
        ensureLoadedImpl(instance);
        if (((ProxyManager)instance).enabled && ((ProxyManager)instance).selectedIndex >= 0) {
            int obj = ((ProxyManager)instance).selectedIndex;
            int i = ((ProxyManager)instance).proxies.size();
            if (obj < i) {
                List obj2 = ((ProxyManager)instance).proxies;
                int i2 = ((ProxyManager)instance).selectedIndex;
                Object obj3 = obj2.get(i2);
                return (ProxyManager.Proxy)obj3;
            }
        }

        return null;
    }

    public static void addImpl(Object instance, Object proxy) {
        Object obj = instance;
        Object obj2 = proxy;
        ensureLoadedImpl(instance);
        int i = 0;

        while (true) {
            int obj3 = ((ProxyManager)obj).proxies.size();
            if (i >= obj3) {
                ((ProxyManager)obj).proxies.add(obj2);
                int i2 = ((ProxyManager)obj).proxies.size() - 1;
                ((ProxyManager)obj).selectedIndex = i2;
                saveImpl(obj);
                return;
            }

            Object obj4 = ((ProxyManager)obj).proxies.get(i);
            ProxyManager.Proxy proxy2 = (ProxyManager.Proxy)obj4;
            Object obj5 = ProxyManager.Proxy.addressImpl(proxy2);
            Object obj6 = ProxyManager.Proxy.addressImpl(obj2);
            if (((String)obj5).equalsIgnoreCase((String)obj6)) {
                Object obj7 = ProxyManager.Proxy.userImpl(proxy2);
                Object obj8 = ProxyManager.Proxy.userImpl(obj2);
                if (((String)obj7).equals(obj8)) {
                    ((ProxyManager)obj).proxies.set(i, obj2);
                    ((ProxyManager)obj).selectedIndex = i;
                    saveImpl(obj);
                    return;
                }
            }

            i++;
        }
    }

    public static boolean enabledImpl(Object instance) {
        ensureLoadedImpl(instance);
        return ((ProxyManager)instance).enabled;
    }

    public static Object proxiesImpl(Object instance) {
        ensureLoadedImpl(instance);
        return List.copyOf(((ProxyManager)instance).proxies);
    }

    public static void removeImpl(Object instance, int index) {
        ensureLoadedImpl(instance);
        if (index >= 0) {
            int obj = ((ProxyManager)instance).proxies.size();
            if (index < obj) {
                ((ProxyManager)instance).proxies.remove(index);
                if (((ProxyManager)instance).selectedIndex == index) {
                    boolean obj2 = ((ProxyManager)instance).proxies.isEmpty();
                    byte b;
                    if (obj2) {
                        b = -1;
                    } else {
                        b = 0;
                    }

                    ((ProxyManager)instance).selectedIndex = b;
                    if (((ProxyManager)instance).selectedIndex < 0) {
                        ((ProxyManager)instance).enabled = false;
                    }
                } else if (((ProxyManager)instance).selectedIndex > index) {
                    int obj3 = ((ProxyManager)instance).selectedIndex - 1;
                    ((ProxyManager)instance).selectedIndex = obj3;
                }

                saveImpl(instance);
                return;
            }
        }
    }

    public static void selectImpl(Object instance, int index) {
        ensureLoadedImpl(instance);
        if (index >= 0) {
            int obj = ((ProxyManager)instance).proxies.size();
            if (index < obj) {
                ((ProxyManager)instance).selectedIndex = index;
                saveImpl(instance);
                return;
            }
        }
    }

    public static int selectedIndexImpl(Object instance) {
        ensureLoadedImpl(instance);
        return ((ProxyManager)instance).selectedIndex;
    }

    public static void setEnabledImpl(Object instance, boolean flag) {
        boolean obj = flag;
        ensureLoadedImpl(instance);
        boolean flag2;
        if (obj && ((ProxyManager)instance).selectedIndex >= 0) {
            flag2 = true;
        } else {
            flag2 = false;
        }

        ((ProxyManager)instance).enabled = flag2;
        saveImpl(instance);
    }

    public static void ensureLoadedImpl(Object instance) {
        Object obj = instance;
        if (!((ProxyManager)instance).loaded) {
            ((ProxyManager)instance).loaded = true;
            Object obj2 = fileImpl(instance);
            LinkOption[] linkOptionArr = new LinkOption[0];
            if (Files.isRegularFile((Path)obj2, linkOptionArr)) {
                try {
                    Charset obj3 = StandardCharsets.UTF_8;
                    JsonObject jsonObject = JsonParser.parseString(Files.readString((Path)obj2, obj3)).getAsJsonObject();

                    for (Object obj4 : jsonObject.getAsJsonArray("proxies")) {
                        JsonObject obj5 = ((JsonElement)obj4).getAsJsonObject();

                        ProxyManager.Type type;
                        try {
                            type = ProxyManager.Type.valueOf(obj5.get("type").getAsString());
                        } catch (RuntimeException runtimeException) {
                            type = ProxyManager.Type.SOCKS5;
                        }

                        List obj6 = ((ProxyManager)obj).proxies;
                        String str = obj5.get("host").getAsString();
                        int i = obj5.get("port").getAsInt();
                        boolean flag = obj5.has("user");
                        String str2;
                        if (flag) {
                            str2 = obj5.get("user").getAsString();
                        } else {
                            str2 = "";
                        }

                        Object obj7 = readPasswordPropertyImpl(obj5);
                        ProxyManager.Proxy proxy = new ProxyManager.Proxy(type, str, i, str2, (String)obj7);
                        obj6.add(proxy);
                    }

                    boolean obj8 = jsonObject.has("selected");
                    int i2;
                    if (obj8) {
                        i2 = jsonObject.get("selected").getAsInt();
                    } else {
                        i2 = -1;
                    }

                    ((ProxyManager)obj).selectedIndex = i2;
                    int i3 = ((ProxyManager)obj).selectedIndex;
                    int i4 = ((ProxyManager)obj).proxies.size();
                    if (i3 >= i4) {
                        boolean obj9 = ((ProxyManager)obj).proxies.isEmpty();
                        byte b;
                        if (obj9) {
                            b = -1;
                        } else {
                            b = 0;
                        }

                        ((ProxyManager)obj).selectedIndex = b;
                    }

                    boolean obj10;
                    if (jsonObject.has("enabled") && jsonObject.get("enabled").getAsBoolean() && ((ProxyManager)obj).selectedIndex >= 0) {
                        obj10 = true;
                    } else {
                        obj10 = false;
                    }

                    ((ProxyManager)obj).enabled = obj10;
                } catch (Throwable $recoveredCaught10545) {
                    if (!($recoveredCaught10545 instanceof Exception ex)) {
                        throw Exceptions.rethrow($recoveredCaught10545);
                    }

                    ((Logger)LOGGER).warn("Veylance: unreadable proxy list {}", obj2, ex);
                }
            }
        }

    }

    public static void saveImpl(Object instance) {
        JsonObject obj = new JsonObject();
        JsonArray jsonArray = new JsonArray();

        for (Object obj2 : ((ProxyManager)instance).proxies) {
            ProxyManager.Proxy obj3 = (ProxyManager.Proxy)obj2;
            JsonObject jsonObject = new JsonObject();
            String str = ((ProxyManager.Type)ProxyManager.Proxy.typeImpl(obj3)).name();
            jsonObject.addProperty("type", str);
            Object obj4 = ProxyManager.Proxy.hostImpl(obj3);
            jsonObject.addProperty("host", (String)obj4);
            Integer i = ProxyManager.Proxy.portImpl(obj3);
            jsonObject.addProperty("port", i);
            if (ProxyManager.Proxy.hasLoginImpl(obj3)) {
                Object obj5 = ProxyManager.Proxy.userImpl(obj3);
                jsonObject.addProperty("user", (String)obj5);
            }

            Object obj6 = ProxyManager.Proxy.passwordImpl(obj3);
            writePasswordPropertyImpl(jsonObject, obj6);
            jsonArray.add(jsonObject);
        }

        obj.add("proxies", jsonArray);
        Integer i2 = ((ProxyManager)instance).selectedIndex;
        obj.addProperty("selected", i2);
        Boolean flag = ((ProxyManager)instance).enabled;
        obj.addProperty("enabled", flag);
        Object obj7 = fileImpl(instance);
        String str2 = ((String.valueOf(((Path)obj7).getFileName())) + ".tmp");
        Path path = ((Path)obj7).resolveSibling(str2);

        try {
            Path obj8 = ((Path)obj7).getParent();
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(obj8, fileAttributeArr);
            String str3 = new GsonBuilder().setPrettyPrinting().create().toJson(obj);
            Charset charset = StandardCharsets.UTF_8;
            OpenOption[] openOptionArr = new OpenOption[0];
            Files.writeString(path, str3, charset, openOptionArr);
            CopyOption[] copyOptionArr = new CopyOption[1];
            StandardCopyOption standardCopyOption = StandardCopyOption.REPLACE_EXISTING;
            copyOptionArr[0] = standardCopyOption;
            Files.move(path, (Path)obj7, copyOptionArr);
        } catch (Throwable $recoveredCaught16135) {
            if (!($recoveredCaught16135 instanceof Exception ex)) {
                throw Exceptions.rethrow($recoveredCaught16135);
            }

            ((Logger)LOGGER).warn("Veylance: could not save proxies", ex);
        }

    }

    public static int parsePortImpl(Object text) {
        Object obj = text;

        try {
            return Integer.parseInt(((String)obj).strip());
        } catch (NumberFormatException numberFormatException) {
            return -1;
        }

    }

    public static void writePasswordPropertyImpl(Object json, Object password) {
        Object obj2 = json;
        Object obj3 = password;
        if (!((String)password).isEmpty()) {
            if (Platform.isWindows()) {
                try {
                    Encoder obj4 = Base64.getEncoder();
                    Charset charset = StandardCharsets.UTF_8;
                    byte[] bytes = Crypt32Util.cryptProtectData(((String)obj3).getBytes(charset));
                    String str = obj4.encodeToString(bytes);
                    ((JsonObject)obj2).addProperty("sealed", str);
                    return;
                } catch (LinkageError | RuntimeException obj) {
                }
            }

            ((JsonObject)json).addProperty("password", (String)password);
        }
    }

    public static Object fileImpl(Object instance) {
        String[] obj = new String[0];
        return ClientPaths.resolvePath("veylance-proxies.json", obj);
    }

    public static Object readPasswordPropertyImpl(Object json) {
        Object obj = json;
        if (((JsonObject)json).has("sealed") && Platform.isWindows()) {
            try {
                Decoder obj2 = Base64.getDecoder();
                String str = ((JsonObject)obj).get("sealed").getAsString();
                byte[] bytes = Crypt32Util.cryptUnprotectData(obj2.decode(str));
                Charset charset = StandardCharsets.UTF_8;
                return decodeString(bytes, charset);
            } catch (LinkageError | RuntimeException obj4) {
                return "";
            }
        } else {
            boolean obj3 = ((JsonObject)json).has("password");
            String str2;
            if (obj3) {
                str2 = ((JsonObject)json).get("password").getAsString();
            } else {
                str2 = "";
            }

            return str2;
        }
    }

    static {
        Logger obj = LogUtils.getLogger();
        LOGGER = obj;
        ProxyManager proxyManager = new ProxyManager();
        INSTANCE = proxyManager;
    }

    public record Proxy(ProxyManager.Type type, String host, int port, String user, String password) {
        public String address() {
            return (String)addressImpl(this);
        }

        public boolean hasLogin() {
            return hasLoginImpl(this);
        }

        @Override
        public final String toString() {
            Object instance = this;
            return (String)(recordToString((ProxyManager.Proxy)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return recordHashCode((ProxyManager.Proxy)instance);
                }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public ProxyManager.Type type() {
            return (ProxyManager.Type)typeImpl(this);
        }

        public String host() {
            return (String)hostImpl(this);
        }

        public int port() {
            return portImpl(this);
        }

        public String user() {
            return (String)userImpl(this);
        }

        public String password() {
            return (String)passwordImpl(this);
        }

        private static String recordToString(ProxyManager.Proxy proxy) {
            return RecordSupport.toString(proxy, ProxyManager.Proxy.class, "type;host;port;user;password", "1:type\n1:host\n1:port\n1:user\n1:password");
        }

        private static int recordHashCode(ProxyManager.Proxy proxy) {
            return RecordSupport.hashCode(proxy, ProxyManager.Proxy.class, "type;host;port;user;password", "1:type\n1:host\n1:port\n1:user\n1:password");
        }

        private static boolean recordEquals(ProxyManager.Proxy proxy, Object other) {
            return RecordSupport.equals(proxy, other, ProxyManager.Proxy.class, "type;host;port;user;password", "1:type\n1:host\n1:port\n1:user\n1:password");
        }

        public static Object addressImpl(Object instance) {
            String obj = ((ProxyManager.Proxy)instance).host;
            int i = ((ProxyManager.Proxy)instance).port;
            return (obj + ":" + i);
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return recordEquals((ProxyManager.Proxy)instance, other);
        }

        public static boolean hasLoginImpl(Object instance) {
            boolean obj = ((ProxyManager.Proxy)instance).user.isEmpty();
            return !obj;
        }

        public static Object hostImpl(Object instance) {
            return ((ProxyManager.Proxy)instance).host;
        }

        public static Object passwordImpl(Object instance) {
            return ((ProxyManager.Proxy)instance).password;
        }

        public static int portImpl(Object instance) {
            return ((ProxyManager.Proxy)instance).port;
        }

        public static Object typeImpl(Object instance) {
            return ((ProxyManager.Proxy)instance).type;
        }

        public static Object userImpl(Object instance) {
            return ((ProxyManager.Proxy)instance).user;
        }
    }

    public enum Type {
        SOCKS5("SOCKS5"),
        SOCKS4("SOCKS4"),
        HTTP("HTTP");

        public final String label;

        Type(String str) {
            this.label = str;
        }

        public ProxyManager.Type next() {
            return (ProxyManager.Type)nextImpl(this);
        }

        public static Object nextImpl(Object instance) {
            Object obj = resolveObject734();
            int i = ((ProxyManager.Type)instance).ordinal() + 1;
            int i2 = Array.getLength(resolveObject734());
            int i3 = i % i2;
            return ((Object[])obj)[i3];

        }

        public static Object resolveObject550(Object obj) {
            Enum obj2 = Enum.valueOf(ProxyManager.Type.class, (String)obj);
            return (ProxyManager.Type)obj2;
        }

        public static Object resolveObject734() {
            return (ProxyManager.Type[])values().clone();
        }

        public static Object resolveObject670() {
            ProxyManager.Type[] obj = new ProxyManager.Type[3];
            ProxyManager.Type type = SOCKS5;
            obj[0] = type;
            ProxyManager.Type type2 = SOCKS4;
            obj[1] = type2;
            ProxyManager.Type type3 = HTTP;
            obj[2] = type3;
            return obj;
        }
    }
}
