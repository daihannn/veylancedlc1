package ru.veylance.client.util;
import ru.veylance.client.gui.MenuTheme;
import ru.veylance.client.api.VeylanceApiClient;
import ru.veylance.client.gui.UiDrawing;

import com.mojang.blaze3d.platform.NativeImage;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.RenderingHints.Key;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.io.ByteArrayInputStream;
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
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

public final class AvatarTextures {
    private static final Object HTTP_CLIENT;
    private static final Object texturesByUrl;
    private static final Object requestedUrls;
    private static final Object FAILED_LOAD;

    private AvatarTextures() {
    }

    public static void draw(GuiGraphicsExtractor graphics, String accountName, float x, float y, float size, float radius) {
        drawImpl(graphics, accountName, x, y, size, radius);
    }

    public static boolean drawUrl(GuiGraphicsExtractor graphics_arg, String url_arg, float x, float y, float size, float radius) {
        Object graphics = graphics_arg;
        Object url = url_arg;
        Object obj = resolveObject738(url);
        if (obj == null) {
            return false;
        }

        UiDrawing.guiShapeRenderer20.render190((GuiGraphicsExtractor)graphics, (Identifier)obj, x, y, size, size, radius, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
        return true;
        }

    private static void lmb_load_0(BufferedImage var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = obj;
        NativeImage nativeImage = new NativeImage(64, 64, true);

        for (int i = 0; i < 64; i++) {
            for (int i2 = 0; i2 < 64; i2++) {
                int rgb = ((BufferedImage)obj3).getRGB(i2, i);
                nativeImage.setPixel(i2, i, rgb);
            }
        }

        String obj4 = Integer.toHexString(((String)obj2).hashCode());
        String str = ("avatars/" + obj4);
        Identifier id = Identifier.fromNamespaceAndPath("veylance", str);
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        Supplier supplier = resolveSupplier75();
        DynamicTexture dynamicTexture = new DynamicTexture(supplier, nativeImage);
        textureManager.register(id, dynamicTexture);
        ((Map)texturesByUrl).put(obj2, id);
        }

    private static String lmb_load_1() {
        return (String)("Veylance avatar");
        }

    private static void lmb_texture_0(String var0_arg) {
        Object obj = var0_arg;
        execStep728(obj);
        }

    private static Runnable resolveRunnable220(String str) {
        return makeReturn575(str);
    }

    private static Runnable resolveRunnable226(BufferedImage bufferedImage, String str) {
        return makeReturn576(bufferedImage, str);
    }

    private static Supplier<String> resolveSupplier75() {
        return ((Supplier)(() -> AvatarTextures.readValue30()));
    }

    public static void drawImpl(Object graphics, Object accountName, float x, float y, float size, float radius) {
        Object obj = resolveObject738(VeylanceApiClient.avatar((String)accountName));
        if (obj == null) {
            MenuTheme.avatar((GuiGraphicsExtractor)graphics, (String)accountName, x, y, size, radius);
        } else {
            UiDrawing.guiShapeRenderer20.render190((GuiGraphicsExtractor)graphics, (Identifier)obj, x, y, size, size, radius, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
        }
    }

    public static void execStep728(Object obj) {
        Object obj2 = obj;

        try {
            Object httpClient = HTTP_CLIENT;
            Builder builder = HttpRequest.newBuilder(URI.create((String)obj2));
            Duration duration = Duration.ofSeconds(10L);
            HttpRequest httpRequest = builder.timeout(duration).build();
            BodyHandler bodyHandler = BodyHandlers.ofByteArray();
            HttpResponse httpResponse = ((HttpClient)httpClient).send(httpRequest, bodyHandler);
            int i = httpResponse.statusCode();
            BufferedImage bufferedImage2;
            if (i == 200) {
                Object obj3 = httpResponse.body();
                byte[] bytes = (byte[])obj3;
                bufferedImage2 = ImageIO.read(new ByteArrayInputStream(bytes));
            } else {
                bufferedImage2 = null;
            }

            if (bufferedImage2 == null) {
                Object texturesByUrl2 = texturesByUrl;
                Object failedLoad = FAILED_LOAD;
                ((Map)texturesByUrl2).put(obj2, failedLoad);
                return;
            }

            int width = bufferedImage2.getWidth();
            int height = bufferedImage2.getHeight();
            int i2 = Math.min(width, height);
            int i3 = (bufferedImage2.getWidth() - i2) / 2;
            int i4 = (bufferedImage2.getHeight() - i2) / 2;
            BufferedImage bufferedImage = new BufferedImage(64, 64, 2);
            Graphics2D graphics2D = bufferedImage.createGraphics();
            Key keyInterpolation = RenderingHints.KEY_INTERPOLATION;
            Object valueInterpolationBicubic = RenderingHints.VALUE_INTERPOLATION_BICUBIC;
            graphics2D.setRenderingHint(keyInterpolation, valueInterpolationBicubic);
            int i5 = i3 + i2;
            int i6 = i4 + i2;
            graphics2D.drawImage(bufferedImage2, 0, 0, 64, 64, i3, i4, i5, i6, (ImageObserver)null);
            graphics2D.dispose();
            Minecraft minecraft = Minecraft.getInstance();
            Runnable task = resolveRunnable226(bufferedImage, (String)obj2);
            minecraft.execute(task);
        } catch (Throwable err) {
            if (!(err instanceof LinkageError) && !(err instanceof Exception)) {
                throw Exceptions.rethrow(err);
            }

            Object texturesByUrl3 = texturesByUrl;
            Object failedLoad2 = FAILED_LOAD;
            ((Map)texturesByUrl3).put(obj, failedLoad2);
        }

    }

    public static Object resolveObject738(Object obj) {
        if (obj != null && !((String)obj).isBlank()) {
            Object obj2 = ((Map)texturesByUrl).get(obj);
            Identifier id = (Identifier)obj2;
            if (id != null) {
                Object failedLoad = FAILED_LOAD;
                if (id == failedLoad) {
                    id = null;
                }

                return id;
            } else {
                Object requestedUrls2 = requestedUrls;
                Boolean flag = true;
                Object obj3 = ((Map)requestedUrls2).putIfAbsent(obj, flag);
                if (obj3 == null) {
                    Runnable obj4 = resolveRunnable220((String)obj);
                    Thread thread = new Thread(obj4, "Veylance avatar");
                    thread.setDaemon(true);
                    thread.start();
                }

                return null;
            }
        } else {
            return null;
        }
    }

    public static Runnable makeReturn575(String str) {
        return () -> { AvatarTextures.writeValue13(str); };
    }

    public static Runnable makeReturn576(BufferedImage bufferedImage, String str) {
        return () -> { AvatarTextures.writeValue14(bufferedImage, str); };
    }

    public static void writeValue13(String str) {
        lmb_texture_0(str);
    }

    public static void writeValue14(BufferedImage bufferedImage, String str) {
        lmb_load_0(bufferedImage, str);
    }

    public static String readValue30() {
        return lmb_load_1();
    }

    static {
        java.net.http.HttpClient.Builder obj = HttpClient.newBuilder();
        Duration duration = Duration.ofSeconds(6L);
        java.net.http.HttpClient.Builder builder = obj.connectTimeout(duration);
        Redirect normal = Redirect.NORMAL;
        HttpClient httpClient = builder.followRedirects(normal).build();
        HTTP_CLIENT = httpClient;
        ConcurrentHashMap texturesByUrl2 = new ConcurrentHashMap();
        texturesByUrl = texturesByUrl2;
        ConcurrentHashMap requestedUrls2 = new ConcurrentHashMap();
        requestedUrls = requestedUrls2;
        Identifier failedLoad = Identifier.fromNamespaceAndPath("veylance", "avatars/none");
        FAILED_LOAD = failedLoad;
    }

}
