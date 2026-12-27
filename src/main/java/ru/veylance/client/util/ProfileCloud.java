package ru.veylance.client.util;

import com.google.gson.JsonObject;
import com.google.gson.Gson;
import java.io.*;
import java.nio.file.*;
import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import ru.veylance.client.api.VeylanceApiClient.CloudConfig;
import ru.veylance.client.config.ClientPaths;

final class ProfileCloud {
    private static final java.util.concurrent.Executor IO = Executors.newSingleThreadExecutor(
        Thread.ofPlatform().name("Veylance profiles").daemon().factory());
    private static String owner() throws IOException {
        Path file = ClientPaths.resolvePath("veylance-profile-owner");
        if (Files.notExists(file)) {
            byte[] random = new byte[32];
            new SecureRandom().nextBytes(random);
            Files.writeString(file, HexFormat.of().formatHex(random), StandardOpenOption.CREATE_NEW);
        }
        String id = Files.readString(file).strip();
        if (!id.matches("[0-9a-f]{64}")) throw new IOException("Повреждён ключ облака");
        return id;
    }

    static String portable(String text) throws IOException {
        if (text == null || text.length() > 262144) throw new IOException("Недопустимый размер конфига");
        Properties p = new Properties();
        p.load(new StringReader(text));
        if (!"2".equals(p.getProperty("profile.version"))) throw new IOException("Нужен конфиг версии 2");
        p.keySet().removeIf(k -> k.toString().toLowerCase(Locale.ROOT).matches(
            ".*(token|password|secret|webhook|apikey|account|modules\\.globals\\.|modules\\.party\\.).*"));
        StringWriter writer = new StringWriter();
        p.store(writer, "Veylance shared profile");
        return writer.toString();
    }

    private static void request(String op, String name, String data, String code,
                                Consumer<JsonObject> ok, Consumer<String> fail) {
        Minecraft mc = Minecraft.getInstance();
        IO.execute(() -> {
            try {
                JsonObject req = new JsonObject();
                req.addProperty("op",op);
                if (!op.equals("get")) req.addProperty("owner",owner());
                if (code != null) req.addProperty("code",code);
                if (name != null) req.addProperty("name",name);
                if (data != null) req.addProperty("data",portable(data));
                JsonObject result;
                try (var connection = new ChatConnection(8445)) {
                    result = connection.exchange(req, JsonObject.class);
                }
                if (result.has("error")) throw new IOException(result.get("error").getAsString());
                if (op.equals("get")) result.addProperty("data",portable(result.get("data").getAsString()));
                mc.execute(() -> ok.accept(result));
            } catch (Exception ex) {
                mc.execute(() -> fail.accept(Objects.toString(ex.getMessage(),"VDS недоступна")));
            }
        });
    }

    static void uploadConfig(String name,String data,Consumer<String> ok,Consumer<String> fail) {
        request("put",name,data,null,r -> ok.accept(r.get("code").getAsString()),fail);
    }
    static void download(String code,Consumer<JsonObject> ok,Consumer<String> fail) {
        request("get",null,null,code,ok,fail);
    }
    static void deleteConfig(String code,Runnable ok,Consumer<String> fail) {
        request("delete",null,null,code,r -> ok.run(),fail);
    }
    static void myConfigs(Consumer<List> ok,Consumer<String> fail) {
        request("list",null,null,null,r -> ok.accept(Arrays.asList(new Gson().fromJson(
            r.get("items"),CloudConfig[].class))),fail);
    }
}
