package ru.veylance.client.api;
import ru.veylance.client.ClientProfile;
import ru.veylance.client.module.misc.DiscordRPCModule;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import ru.veylance.client.util.Exceptions;

public final class DiscordNicknameResolver {
    private static final Object state148;
    private static final Object state149;
    private static final Object state150;
    private static final long stamp113 = 67108864L;
    private static volatile Object state151;

    private DiscordNicknameResolver() {
    }

    public static String nick() {
        return (String)nickImpl();
    }

    public static void process104(String var0_arg) {
        Object obj = var0_arg;
        Object obj2 = ((Map)state149).get(obj);
        String str = (String)obj2;
        if (str != null) {
            Object obj3 = state151;
            if (!str.equals(obj3)) {
                state151 = str;
                String str2 = ClientProfile.name();
                if (!str.equalsIgnoreCase(str2)) {
                    VeylanceApiClient.reconnect();
                }

                return;
            }
        }
        }

    private static String buildText42(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    public static Object nickImpl() {
        Object obj = state151;
        if (obj != null && !((String)obj).isEmpty()) {
            return obj;
        }

        Object obj2 = resolveObject524();
        if (obj2 != null) {
            state151 = obj2;
            return obj2;
        }

        if (obj != null) {
            return null;
        }

        boolean developmentEnvironment = FabricLoader.getInstance().isDevelopmentEnvironment();
        Object obj3;
        if (developmentEnvironment) {
            obj3 = resolveObject218();
        } else {
            obj3 = null;
        }

        Object obj4;
        if (obj3 == null) {
            obj4 = "";
        } else {
            obj4 = obj3;
        }

        state151 = obj4;
        return obj3;
    }

    public static Object resolveObject218() {
        String obj = System.getenv("APPDATA");
        if (obj == null) {
            return null;
        }

        Object obj2 = state148;
        String str = String.join("|", (Iterable<? extends CharSequence>)obj2);
        Pattern pattern = Pattern.compile(("" + ("\"(?:username|global_name)\" *: *\"(") + str + (")\"")), 2);

        for (Object obj3 : (List)state150) {
            String obj4 = (String)obj3;
            String[] strings = new String[]{obj4, "Local Storage", "leveldb"};
            Path path = Path.of(obj, strings);
            LinkOption[] linkOptionArr = new LinkOption[0];
            if (Files.isDirectory(path, linkOptionArr)) {
                try (DirectoryStream directoryStream = Files.newDirectoryStream(path, "*.{log,ldb}")) {
                    for (Object obj5 : directoryStream) {
                        Path obj6 = (Path)obj5;
                        if (Long.compare(Files.size(obj6), 67108864L) <= 0) {
                            byte[] obj7 = Files.readAllBytes(obj6);
                            Charset iso88591 = StandardCharsets.ISO_8859_1;
                            String str2 = buildText42(obj7, iso88591);
                            Matcher matcher2 = pattern.matcher(str2);
                            if (matcher2.find()) {
                                String obj8 = matcher2.group(1);
                                Locale root = Locale.ROOT;
                                return obj8.toLowerCase(root);
                            }
                        }
                    }
                } catch (Throwable failure3) {
                    if (!(failure3 instanceof IOException failure)) {
                        throw Exceptions.rethrow(failure3);
                    }
                }
            }
        }

        return null;


    }

    public static Object resolveObject524() {
        Object obj = DiscordRPCModule.resolveLabel45();
        if (((String)obj).isEmpty()) {
            DiscordIpcConnection obj2 = DiscordIpcConnection.connect(DiscordRPCModule.APPLICATION_ID);
            if (obj2 == null) {
                return null;
            }

            obj = DiscordIpcConnection.resolveObject270(obj2);
            DiscordIpcConnection.closeImpl(obj2);
        }

        Object obj3 = ((Map)state149).get(obj);
        return (String)obj3;
    }

    static {
        List obj = List.of("safurai4ik", "akarachiok");
        state148 = obj;
        Map map = Map.of("1142359429090648134", "safurai4ik");
        state149 = map;
        List list = List.of("discord", "discordptb", "discordcanary");
        state150 = list;
    }
}
