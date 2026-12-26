package ru.veylance.client.util;

import com.mojang.logging.LogUtils;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;
import org.slf4j.Logger;

public final class ClientSupport5 {
    private static final Logger logger6;
    private static final String label289 = "/client/ru/veylance/cosmetics/kv.dat";
    private static final int count321 = 4096;
    private static final int count322 = 67108864;
    private static Map table55;

    private ClientSupport5() {
    }

    public static synchronized byte[] get(String str) {
        if (table55 == null) {
            table55 = load();
        }

        return (byte[])table55.get(str);
    }

    private static Map load() {
        try (InputStream inputStream = ClientSupport5.class.getResourceAsStream("/client/ru/veylance/cosmetics/kv.dat")) {
            if (inputStream == null) {
                logger6.warn("Knife bundle is missing");
                return Map.of();
            } else {
                return resolveMap2(inputStream.readAllBytes());
            }
        } catch (Throwable failure) {
            if (!(failure instanceof DataFormatException) && !(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj = (Exception)failure;
            logger6.warn("Unable to read the knife bundle", obj);
            return Map.of();
        }

    }

    public static Map resolveMap2(byte[] bytes) throws IOException, DataFormatException {
        if (bytes.length >= 9 && bytes[0] == 78 && bytes[1] == 88 && bytes[2] == 75 && bytes[3] == 86 && bytes[4] == 1) {
            int obj = (bytes[5] & 255) << 24 | (bytes[6] & 255) << 16 | (bytes[7] & 255) << 8 | bytes[8] & 255;
            byte[] bytes2 = new byte[bytes.length - 9];
            int i = obj;

            for (int i2 = 0; i2 < bytes2.length; i2++) {
                int obj6 = i ^ i << 13;
                int i6 = obj6 ^ obj6 >>> 17;
                i = i6 ^ i6 << 5;
                bytes2[i2] = (byte)(bytes[9 + i2] ^ i);
            }

            Inflater inflater = new Inflater();
            inflater.setInput(bytes2);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(bytes2.length * 3);
            byte[] bytes3 = new byte[65536];

            while (!inflater.finished()) {
                int obj2 = inflater.inflate(bytes3);
                if (obj2 == 0 && (inflater.needsInput() || inflater.needsDictionary())) {
                    throw Exceptions.rethrow(new IOException("truncated knife bundle"));
                }

                byteArrayOutputStream.write(bytes3, 0, obj2);
                if (byteArrayOutputStream.size() > 67108864) {
                    throw Exceptions.rethrow(new IOException("knife bundle too large"));
                }
            }

            inflater.end();
            DataInputStream dataInputStream = new DataInputStream(new ByteArrayInputStream(byteArrayOutputStream.toByteArray()));
            int i3 = dataInputStream.readInt();
            if (i3 >= 0 && i3 <= 4096) {
                HashMap obj3 = new HashMap();

                for (int i4 = 0; i4 < i3; i4++) {
                    byte[] obj4 = new byte[dataInputStream.readUnsignedShort()];
                    dataInputStream.readFully(obj4);
                    int i5 = dataInputStream.readInt();
                    if (i5 < 0 || i5 > dataInputStream.available()) {
                        throw Exceptions.rethrow(new IOException("bad entry length " + i5));
                    }

                    byte[] obj5 = new byte[i5];
                    dataInputStream.readFully(obj5);
                    obj3.put(new String(obj4, StandardCharsets.UTF_8), obj5);
                }

                return obj3;
            } else {
                throw Exceptions.rethrow(new IOException("bad entry count " + i3));
            }
        } else {
            throw Exceptions.rethrow(new IOException("not a knife bundle"));
        }

    }

    static {
        Logger logger = LogUtils.getLogger();
        logger6 = logger;
    }
}
