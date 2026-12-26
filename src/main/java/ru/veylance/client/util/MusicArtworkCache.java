package ru.veylance.client.util;

import com.mojang.blaze3d.platform.NativeImage;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.reflect.Array;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandler;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

public final class MusicArtworkCache {
    private static final Object HTTP_CLIENT;
    private static final Object texturesByUrl;
    private static final Object loadingUrls;
    private static final Object failedAtNanos;
    private static int textureSequence;

    private MusicArtworkCache() {
    }

    public static NativeImage decodeImage(byte[] bytes) throws IOException {
        return (NativeImage)resolveObject286(bytes);

    }

    public static Identifier get(String url) {
        return (Identifier)getImpl(url);
    }

    private static Void lmb_get_3(String var0_arg, Throwable var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        markFailedImpl(obj);
        return null;
        }

    private static void lmb_get_0(String var0_arg, HttpResponse var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = obj;
        Object obj4 = obj2;
        if (((HttpResponse)obj2).statusCode() != 200) {
            markFailedImpl(obj);
        } else {
            try {
                Object obj5 = ((HttpResponse)obj4).body();
                Object obj6 = resolveObject286((byte[])obj5);
                Minecraft minecraft = Minecraft.getInstance();
                Runnable task = uploadTask((NativeImage)obj6, (String)obj3);
                minecraft.execute(task);
            } catch (Throwable failure) {
                if (!(failure instanceof Exception ex)) {
                    throw Exceptions.rethrow(failure);
                }

                markFailedImpl(obj);
            }
        }

        }

    private static void lmb_get_1(NativeImage var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        int textureSequence2 = textureSequence;
        int textureSequence3 = textureSequence2 + 1;
        textureSequence = textureSequence3;
        String str = ("music/list_cover_" + textureSequence2);
        Identifier id = Identifier.fromNamespaceAndPath("veylance", str);
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        Supplier supplier = textureLabelSupplier();
        DynamicTexture dynamicTexture = new DynamicTexture(supplier, (NativeImage)obj);
        textureManager.register(id, dynamicTexture);
        ((Map)texturesByUrl).put(obj2, id);
        }

    private static String lmb_get_2() {
        return (String)("Veylance list cover");
        }

    private static Consumer<HttpResponse> responseConsumer(String url) {
        return makeReturn420(url);
    }

    private static Function<Throwable, Void> failureFunction(String url) {
        return makeReturn421(url);
    }

    private static Runnable uploadTask(NativeImage image, String url) {
        return makeReturn422(image, url);
    }

    private static Supplier<String> textureLabelSupplier() {
        return ((Supplier)(() -> MusicArtworkCache.readValue820()));
    }

    public static Object getImpl(Object url) {
        if (url != null && !((String)url).isEmpty()) {
            Object obj = ((Map)texturesByUrl).get(url);
            Identifier id = (Identifier)obj;
            if (id != null) {
                return id;
            }

            Object obj2 = ((Map)failedAtNanos).get(url);
            Long l = (Long)obj2;
            if (l != null) {
                long obj3 = System.nanoTime();
                long l2 = l;
                if (Long.compare(obj3 - l2, 10000000000L) < 0) {
                    return null;
                }
            }

            if (!((Set)loadingUrls).add(url)) {
                return null;
            }

            Builder obj4 = HttpRequest.newBuilder(URI.create((String)url));
            Duration duration = Duration.ofSeconds(10L);
            HttpRequest httpRequest = obj4.timeout(duration).GET().build();
            Object httpClient = HTTP_CLIENT;
            BodyHandler bodyHandler = BodyHandlers.ofByteArray();
            CompletableFuture completableFuture = ((HttpClient)httpClient).sendAsync(httpRequest, bodyHandler);
            Consumer consumer = responseConsumer((String)url);
            CompletableFuture completableFuture2 = completableFuture.thenAccept(consumer);
            Function func = failureFunction((String)url);
            completableFuture2.exceptionally(func);
            return null;
        } else {
            return null;
        }
    }

    public static Object resolveObject286(Object obj) throws IOException {
        if (Array.getLength(obj) > 8
            && (((byte[])obj)[0] & 255) == 137
            && ((byte[])obj)[1] == 80
            && ((byte[])obj)[2] == 78
            && ((byte[])obj)[3] == 71) {
            return NativeImage.read((byte[])obj);
        }

        BufferedImage obj2 = ImageIO.read(new ByteArrayInputStream((byte[])obj));
        if (obj2 == null) {
            throw Exceptions.rethrow(new IOException("Unsupported image"));
        }

        int width = obj2.getWidth();
        int height = obj2.getHeight();
        NativeImage nativeImage = new NativeImage(width, height, false);
        int i = 0;

        while (true) {
            int height2 = obj2.getHeight();
            if (i >= height2) {
                return nativeImage;
            }

            int obj3 = 0;

            while (true) {
                int width2 = obj2.getWidth();
                if (obj3 >= width2) {
                    i++;
                    break;
                }

                int rgb = obj2.getRGB(obj3, i);
                boolean alpha = obj2.getColorModel().hasAlpha();
                int i2;
                if (alpha) {
                    i2 = 0;
                } else {
                    i2 = -16777216;
                }

                int obj4 = rgb | i2;
                nativeImage.setPixel(obj3, i, obj4);
                obj3++;
            }
        }


    }

    public static void markFailedImpl(Object url) {
        Object failedAtNanos2 = failedAtNanos;
        Long l = System.nanoTime();
        ((Map)failedAtNanos2).put(url, l);
        ((Set)loadingUrls).remove(url);
    }

    public static Consumer<HttpResponse> makeReturn420(String str) {
        return (_p0) -> { MusicArtworkCache.writeValue507(str, (HttpResponse)_p0); };
    }

    public static Function<Throwable, Void> makeReturn421(String str) {
        return (_p0) -> MusicArtworkCache.readValue819(str, (Throwable)_p0);
    }

    public static Runnable makeReturn422(NativeImage nativeImage, String str) {
        return () -> { MusicArtworkCache.writeValue508(nativeImage, str); };
    }

    public static void writeValue507(String str, HttpResponse httpResponse) {
        lmb_get_0(str, httpResponse);
    }

    public static Void readValue819(String str, Throwable err) {
        return lmb_get_3(str, err);
    }

    public static void writeValue508(NativeImage nativeImage, String str) {
        lmb_get_1(nativeImage, str);
    }

    public static String readValue820() {
        return lmb_get_2();
    }

    static {
        java.net.http.HttpClient.Builder obj = HttpClient.newBuilder();
        ProxySelector proxySelector = HttpProxyDiscovery.selector();
        java.net.http.HttpClient.Builder builder = obj.proxy(proxySelector);
        Duration duration = Duration.ofSeconds(8L);
        java.net.http.HttpClient.Builder builder2 = builder.connectTimeout(duration);
        Redirect normal = Redirect.NORMAL;
        HttpClient httpClient = builder2.followRedirects(normal).build();
        HTTP_CLIENT = httpClient;
        ConcurrentHashMap concurrentHashMap = new ConcurrentHashMap();
        texturesByUrl = concurrentHashMap;
        KeySetView loadingUrls2 = ConcurrentHashMap.newKeySet();
        loadingUrls = loadingUrls2;
        ConcurrentHashMap concurrentHashMap2 = new ConcurrentHashMap();
        failedAtNanos = concurrentHashMap2;
    }

}
