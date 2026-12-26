package ru.veylance.client.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandler;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import org.slf4j.Logger;

public final class ClientSupport7 {
    private static final Object state142;
    private static final Object state143;
    private static final String label272 = "Veylance client (ViaFabricPlus installer)";
    public static volatile Object state144;
    public static volatile float ratio671;
    public static volatile Object state145 = "";
    public static volatile Object state146 = "";

    private ClientSupport7() {
    }

    public static boolean needed() {
        return !ClientSupport17.loaded() && System.getProperty("fabric.addMods") == null && !Boolean.getBoolean("veylance.noViaInstall");
        }

    public static synchronized void start() {
        startImpl();
    }

    private static void lmb_start_0() {
        try {
            try {
                execStep48();
                ClientKindState done = ClientKindState.DONE;
                state144 = done;
            } catch (Throwable failure) {
                if (!(failure instanceof Exception ex)) {
                    throw Exceptions.rethrow(failure);
                }

                ((Logger)state142).warn("Veylance: ViaFabricPlus download failed", ex);
                String message = ex.getMessage();
                String str;
                if (message == null) {
                    str = ex.getClass().getSimpleName();
                } else {
                    str = ex.getMessage();
                }

                state145 = str;
                ClientKindState failed = ClientKindState.FAILED;
                state144 = failed;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    private static Runnable resolveRunnable174() {
        return ((Runnable)(() -> { ClientSupport7.writeValue199(); }));
    }

    public static void startImpl() {
        Object obj = state144;
        ClientKindState downloading = ClientKindState.DOWNLOADING;
        if (obj != downloading) {
            Object obj2 = state144;
            ClientKindState done = ClientKindState.DONE;
            if (obj2 != done) {
                ClientKindState downloading2 = ClientKindState.DOWNLOADING;
                state144 = downloading2;
                ratio671 = 0.0F;
                state145 = "";
                CompletableFuture.runAsync(resolveRunnable174());
                return;
            }
        }
    }

    public static void execStep48() {
        try {
            try {
                Object obj = FabricLoader.getInstance().getModContainer("minecraft").orElseThrow();
                String friendlyString = ((ModContainer)obj).getMetadata().getVersion().getFriendlyString();
                Charset utf8 = StandardCharsets.UTF_8;
                String str = URLEncoder.encode("[\"fabric\"]", utf8);
                String str2 = ("" + ("[\"") + friendlyString + ("\"]"));
                Charset utf82 = StandardCharsets.UTF_8;
                String str3 = URLEncoder.encode(str2, utf82);
                String str4 = ("loaders=" + str + "&game_versions=" + str3);
                Object obj2 = state143;
                HttpRequest httpRequest = ((Builder)resolveObject355(("https://api.modrinth.com/v2/project/viafabricplus/version?" + str4)))
                    .build();
                BodyHandler bodyHandler = BodyHandlers.ofString(StandardCharsets.UTF_8);
                HttpResponse httpResponse = ((HttpClient)obj2).send(httpRequest, bodyHandler);
                if (httpResponse.statusCode() != 200) {
                    int obj3 = httpResponse.statusCode();
                    String str5 = ("Modrinth ответил " + obj3);
                    throw Exceptions.rethrow(new IllegalStateException(str5));
                }

                Object obj4 = httpResponse.body();
                JsonArray asJsonArray = JsonParser.parseString((String)obj4).getAsJsonArray();
                JsonObject jsonObject = null;

                for (Object obj5 : asJsonArray) {
                    JsonObject asJsonObject = ((JsonElement)obj5).getAsJsonObject();
                    if (jsonObject == null) {
                        jsonObject = asJsonObject;
                    }

                    String asString = asJsonObject.get("version_type").getAsString();
                    if ("release".equals(asString)) {
                        jsonObject = asJsonObject;
                        break;
                    }
                }

                if (jsonObject == null) {
                    String obj6 = ("Нет версии ViaFabricPlus для " + friendlyString);
                    throw Exceptions.rethrow(new IllegalStateException(obj6));
                }

                JsonObject obj7 = null;

                for (Object obj8 : jsonObject.getAsJsonArray("files")) {
                    JsonObject asJsonObject2 = ((JsonElement)obj8).getAsJsonObject();
                    if (obj7 == null || asJsonObject2.get("primary").getAsBoolean()) {
                        obj7 = asJsonObject2;
                    }
                }

                if (obj7 == null) {
                    throw Exceptions.rethrow(new IllegalStateException("У версии нет файла"));
                }

                String obj9 = obj7.get("filename").getAsString().replaceAll("[\\\\/:*?\"<>|]", "_");
                String asString2 = obj7.getAsJsonObject("hashes").get("sha512").getAsString();
                long asLong = obj7.get("size").getAsLong();
                state146 = obj9;
                Path path = FabricLoader.getInstance().getGameDir().resolve("mods");
                FileAttribute[] fileAttributeArr = new FileAttribute[0];
                Files.createDirectories(path, fileAttributeArr);
                Path path2 = path.resolve(obj9);
                LinkOption[] linkOptionArr = new LinkOption[0];
                if (Files.exists(path2, linkOptionArr)) {
                    Object obj10 = resolveObject35(path2);
                    if (asString2.equalsIgnoreCase((String)obj10)) {
                        ratio671 = 1.0F;
                        return;
                    }
                }

                String obj11 = (obj9 + ".part");
                Path path3 = path.resolve(obj11);
                Object obj12 = state143;
                HttpRequest httpRequest2 = ((Builder)resolveObject355(obj7.get("url").getAsString())).build();
                BodyHandler bodyHandler2 = BodyHandlers.ofInputStream();
                HttpResponse httpResponse2 = ((HttpClient)obj12).send(httpRequest2, bodyHandler2);
                if (httpResponse2.statusCode() != 200) {
                    int obj13 = httpResponse2.statusCode();
                    String str6 = ("Загрузка: код " + obj13);
                    throw Exceptions.rethrow(new IllegalStateException(str6));
                }

                MessageDigest messageDigest = MessageDigest.getInstance("SHA-512");
                Object obj14 = httpResponse2.body();

                try (InputStream inputStream = (InputStream)obj14) {
                    OpenOption[] obj15 = new OpenOption[0];

                    try (OutputStream outputStream = Files.newOutputStream(path3, obj15)) {
                        byte[] obj16 = new byte[65536];
                        long l = 0L;

                        while (true) {
                            int obj17 = inputStream.read(obj16);
                            if (obj17 <= 0) {
                                break;
                            }

                            outputStream.write(obj16, 0, obj17);
                            messageDigest.update(obj16, 0, obj17);
                            long l2 = obj17;
                            l += l2;
                            if (Long.compare(asLong, 0L) > 0) {
                                float obj18 = (float)l;
                                float f = (float)asLong;
                                float f2 = obj18 / f;
                                float f3 = Math.min(0.99F, f2);
                                ratio671 = f3;
                            }
                        }
                    }
                }

                HexFormat obj19 = HexFormat.of();
                byte[] bytes = messageDigest.digest();
                String str7 = obj19.formatHex(bytes);
                if (!asString2.equalsIgnoreCase(str7)) {
                    Files.deleteIfExists(path3);
                    throw Exceptions.rethrow(new IllegalStateException("Файл повреждён (SHA-512 не совпал)"));
                }

                CopyOption[] obj20 = new CopyOption[1];
                StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
                obj20[0] = replaceExisting;
                Files.move(path3, path2, obj20);
                ratio671 = 1.0F;
                ((Logger)state142).info("Veylance: installed {} into {}", obj9, path);
            } catch (Throwable failure5) {
                throw Exceptions.rethrow(failure5);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject35(Object obj) {
        try {
            try {
                MessageDigest messageDigest = MessageDigest.getInstance("SHA-512");
                OpenOption[] openOptionArr = new OpenOption[0];

                try (InputStream inputStream = Files.newInputStream((Path)obj, openOptionArr)) {
                    byte[] obj2 = new byte[65536];

                    while (true) {
                        int obj3 = inputStream.read(obj2);
                        if (obj3 <= 0) {
                            break;
                        }

                        messageDigest.update(obj2, 0, obj3);
                    }
                }

                HexFormat obj4 = HexFormat.of();
                byte[] bytes = messageDigest.digest();
                return obj4.formatHex(bytes);
            } catch (Throwable failure3) {
                throw Exceptions.rethrow(failure3);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject355(Object obj) {
        Builder obj2 = HttpRequest.newBuilder(URI.create((String)obj));
        Duration duration = Duration.ofSeconds(60L);
        return obj2.timeout(duration).header("User-Agent", "Veylance client (ViaFabricPlus installer)").GET();
    }

    public static void writeValue199() {
        lmb_start_0();
    }

    static {
        Logger logger = LogUtils.getLogger();
        state142 = logger;
        java.net.http.HttpClient.Builder builder = HttpClient.newBuilder();
        Duration duration = Duration.ofSeconds(15L);
        java.net.http.HttpClient.Builder builder2 = builder.connectTimeout(duration);
        Redirect normal = Redirect.NORMAL;
        HttpClient httpClient = builder2.followRedirects(normal).build();
        state143 = httpClient;
        ClientKindState idle = ClientKindState.IDLE;
        state144 = idle;
    }
}
