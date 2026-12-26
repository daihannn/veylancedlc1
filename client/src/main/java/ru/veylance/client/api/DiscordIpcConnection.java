package ru.veylance.client.api;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.lang.reflect.Array;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import ru.veylance.client.util.Exceptions;

public final class DiscordIpcConnection implements AutoCloseable {
    private static final Object state147;
    private static final int count311 = 0;
    private static final int count312 = 1;
    private static final int count313 = 2;
    private static final int count314 = 65536;
    private final RandomAccessFile pipe;
    private String label282 = "";
    private String label283 = "";

    private DiscordIpcConnection(RandomAccessFile randomAccessFile) {
        this.pipe = randomAccessFile;
    }

    public static DiscordIpcConnection connect(String clientId_arg) {
        Object clientId = clientId_arg;
        try {
            Object obj = clientId;

            for (int i = 0; i < 10; i++) {
                RandomAccessFile obj3;
                try {
                    String obj2 = ("\\\\.\\pipe\\discord-ipc-" + i);
                    obj3 = new RandomAccessFile(obj2, "rw");
                } catch (Throwable failure) {
                    if (failure instanceof IOException ioEx) {
                        continue;
                    }

                    throw Exceptions.rethrow(failure);
                }

                DiscordIpcConnection discordIpcConnection = new DiscordIpcConnection(obj3);

                try {
                    JsonObject jsonObject = new JsonObject();
                    Integer i2 = 1;
                    jsonObject.addProperty("v", i2);
                    jsonObject.addProperty("client_id", (String)obj);
                    execStep850(discordIpcConnection, 0, jsonObject);
                    Object obj4 = resolveObject723(discordIpcConnection);
                    if (obj4 != null) {
                        Object obj5 = resolveObject28(obj4, "evt");
                        if ("READY".equals(obj5)) {
                            if (((JsonObject)obj4).has("data")
                                && ((JsonObject)obj4).get("data").isJsonObject()
                                && ((JsonObject)obj4).getAsJsonObject("data").has("user")
                                && ((JsonObject)obj4).getAsJsonObject("data").get("user").isJsonObject()) {
                                JsonObject asJsonObject = ((JsonObject)obj4).getAsJsonObject("data").getAsJsonObject("user");
                                Object obj6 = resolveObject28(asJsonObject, "id");
                                discordIpcConnection.label282 = (String)obj6;
                                Object obj7 = resolveObject28(asJsonObject, "username");
                                discordIpcConnection.label283 = (String)obj7;
                            }

                            return (DiscordIpcConnection)(discordIpcConnection);
                        }
                    }
                } catch (Throwable $normalizedCaught3267) {
                    if (!($normalizedCaught3267 instanceof IOException i2)) {
                        throw Exceptions.rethrow($normalizedCaught3267);
                    }
                }

                closeImpl(discordIpcConnection);
            }

            return null;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    public String resolveLabel25() {
        return (String)resolveObject270(this);
    }

    public String username() {
        Object instance = this;
        return (String)(((DiscordIpcConnection)instance).label283);
        }

    public boolean setActivity(JsonObject activity) {
        return setActivityImpl(this, activity);
    }

    @Override
    public void close() {
        closeImpl(this);
    }

    private static String buildText43(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    public static void closeImpl(Object instance) {
        try {
            Object obj = instance;

            try {
                JsonObject jsonObject = new JsonObject();
                execStep850(obj, 2, jsonObject);
            } catch (Throwable $normalizedCaught1913) {
                if (!($normalizedCaught1913 instanceof IOException ioEx)) {
                    throw Exceptions.rethrow($normalizedCaught1913);
                }
            }

            try {
                ((DiscordIpcConnection)obj).pipe.close();
            } catch (Throwable failure) {
                if (!(failure instanceof IOException ioEx2)) {
                    throw Exceptions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static boolean setActivityImpl(Object instance, Object activity) {
        try {
            Object obj = instance;
            JsonObject jsonObject = new JsonObject();
            Long l = ProcessHandle.current().pid();
            jsonObject.addProperty("pid", l);
            jsonObject.add("activity", (JsonElement)activity);
            JsonObject jsonObject2 = new JsonObject();
            jsonObject2.addProperty("cmd", "SET_ACTIVITY");
            jsonObject2.add("args", jsonObject);
            String str = UUID.randomUUID().toString();
            jsonObject2.addProperty("nonce", str);

            try {
                execStep850(obj, 1, jsonObject2);
                Object obj2 = resolveObject723(obj);
                if (obj2 == null) {
                    return false;
                }

                Object obj3 = resolveObject28(obj2, "evt");
                if ("ERROR".equals(obj3)) {
                    JsonObject reply = (JsonObject)obj2;
                    JsonObject data = reply.has("data") && reply.get("data").isJsonObject() ? reply.getAsJsonObject("data") : new JsonObject();
                    org.slf4j.LoggerFactory.getLogger("Veylance/RPC").warn("Discord rejected activity: code={}, message={}",
                        resolveObject28(data, "code"), resolveObject28(data, "message"));
                    return false;
                }
                return true;
            } catch (Throwable $normalizedCaught7148) {
                if ($normalizedCaught7148 instanceof IOException ioEx) {
                    return false;
                } else {
                    throw Exceptions.rethrow($normalizedCaught7148);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject270(Object obj) {
        return ((DiscordIpcConnection)obj).label282;
    }

    public static Object resolveObject28(Object obj, Object obj2) {
        return ((JsonObject)obj).has((String)obj2) && ((JsonObject)obj).get((String)obj2).isJsonPrimitive()
            ? ((JsonObject)obj).get((String)obj2).getAsString()
            : "";
    }

    public static void execStep850(Object obj, int i, Object obj2) {
        try {
            try {
                String obj3 = ((Gson)state147).toJson((JsonElement)obj2);
                Charset utf8 = StandardCharsets.UTF_8;
                byte[] bytes = obj3.getBytes(utf8);
                int length = Array.getLength(bytes);
                ByteBuffer byteBuffer = ByteBuffer.allocate(8 + length);
                ByteOrder littleEndian = ByteOrder.LITTLE_ENDIAN;
                ByteBuffer byteBuffer2 = byteBuffer.order(littleEndian);
                ByteBuffer byteBuffer3 = byteBuffer2.putInt(i);
                int length2 = Array.getLength(bytes);
                byteBuffer3.putInt(length2).put(bytes);
                RandomAccessFile pipe = ((DiscordIpcConnection)obj).pipe;
                byte[] bytes2 = byteBuffer2.array();
                pipe.write(bytes2);
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject723(Object obj) {
        try {
            try {
                byte[] obj2 = new byte[8];
                ((DiscordIpcConnection)obj).pipe.readFully(obj2);
                ByteBuffer byteBuffer = ByteBuffer.wrap(obj2);
                ByteOrder littleEndian = ByteOrder.LITTLE_ENDIAN;
                ByteBuffer byteBuffer2 = byteBuffer.order(littleEndian);
                int i = byteBuffer2.getInt();
                int i2 = byteBuffer2.getInt();
                if (i2 >= 0 && i2 <= 65536) {
                    byte[] obj4 = new byte[i2];
                    ((DiscordIpcConnection)obj).pipe.readFully(obj4);
                    if (i == 2) {
                        throw Exceptions.rethrow(new IOException("Discord closed the pipe"));
                    } else {
                        Object obj5 = state147;
                        Charset utf8 = StandardCharsets.UTF_8;
                        String str = buildText43(obj4, utf8);
                        Class<JsonObject> clazz = JsonObject.class;
                        Object obj6 = ((Gson)obj5).fromJson(str, clazz);
                        return (JsonObject)obj6;
                    }
                } else {
                    String obj3 = ("Discord IPC frame of " + i2 + " bytes");
                    throw Exceptions.rethrow(new IOException(obj3));
                }
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    static {
        Gson gson = new Gson();
        state147 = gson;
    }
}
