package ru.veylance.client.cosmetic;
import ru.veylance.client.gui.GuiShapeRenderer;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import ru.veylance.client.util.Exceptions;

public final class CosmeticIconCache {
    private static final Object LOGGER;
    private static final Object shapeRenderer;
    private static final int ICON_SIZE = 256;
    private static final int SMALL_ICON_SIZE = 64;
    private static final int count54 = 2;
    private static final int count55 = 2;
    private static final int count56 = 48;
    private static final Object iconsByKey;
    private static final Object pendingIcons;
    private static long uploadWindowStartedNanos;
    private static int remainingUploads;

    private CosmeticIconCache() {
    }

    public static boolean draw(GuiGraphicsExtractor graphics, CosmeticManager.Item item, float x, float y, float width, float height, float extra) {
        return drawImpl(graphics, item, x, y, width, height, extra);
    }

    private static void runRasterWorker() {
        while (true) {
            CosmeticIconCache.Icon obj2;
            try {
                Object obj = ((LinkedBlockingDeque)pendingIcons).takeFirst();
                obj2 = (CosmeticIconCache.Icon)obj;
            } catch (Throwable failure) {
                if (failure instanceof InterruptedException interruptedException) {
                    return;
                }

                throw Exceptions.rethrow(failure);
            }

            label40: {
                try {
                    try {
                        Object pixels = CosmeticManager.Item.resolveObject419(obj2);
                        if (pixels == null) {
                            obj2.failed = true;
                        } else {
                            obj2.pixels = (int[])pixels;
                        }
                        break label40;
                    } catch (Throwable failure2) {
                        Object logger = LOGGER;
                        String cacheKey = obj2.cacheKey;
                        ((Logger)logger).warn("Unable to draw the cosmetic icon {}", cacheKey, failure2);
                        obj2.failed = true;
                    }
                } catch (Throwable failure3) {
                    obj2.queued = false;
                    throw Exceptions.rethrow(failure3);
                }

                obj2.queued = false;
                continue;
            }

            obj2.queued = false;
        }


        }

    private static String lmb_register_0() {
        return (String)("Veylance cosmetic icon");
        }

    private static CosmeticIconCache.Icon lmb_draw_0(CosmeticManager.Item var0_arg, String var1_arg, String var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        return (CosmeticIconCache.Icon)(new CosmeticIconCache.Icon((String)obj3, (CosmeticManager.Item)obj, (String)obj2));
        }

    private static Function<String, CosmeticIconCache.Icon> resolveFunction49(CosmeticManager.Item item2, String str) {
        return makeReturn92(item2, str);
    }

    private static Supplier<String> resolveSupplier40() {
        return ((Supplier)(() -> CosmeticIconCache.readValue331()));
    }

    private static Runnable resolveRunnable36() {
        return ((Runnable)(() -> { CosmeticIconCache.writeValue216(); }));
    }

    public static boolean drawImpl(Object graphics, Object item, float x, float y, float width, float height, float extra) {
        CosmeticManager.Slot obj = ((CosmeticManager.Item)item).slot();
        CosmeticManager.Slot knife = CosmeticManager.Slot.KNIFE;
        boolean flag = obj == knife;
        String str;
        if (flag) {
            str = CosmeticManager.INSTANCE.resolveLabel17();
        } else {
            str = "";
        }

        String obj2 = ((((CosmeticManager.Item)item).id()) + "|" + str);
        Object iconsByKey2 = iconsByKey;
        Function func = resolveFunction49((CosmeticManager.Item)item, str);
        Object obj3 = ((Map)iconsByKey2).computeIfAbsent(obj2, func);
        CosmeticIconCache.Icon icon = (CosmeticIconCache.Icon)obj3;
        if (icon.failed) {
            return false;
        }

        if (icon.textureId == null) {
            boolean uploaded = icon.uploaded;
            if (!uploaded) {
                int[] pixels = icon.pixels;
                long uploadWindowStartedNanos2 = System.nanoTime();
                long uploadWindowStartedNanos3 = uploadWindowStartedNanos;
                if (Long.compare(uploadWindowStartedNanos2 - uploadWindowStartedNanos3, 6000000L) > 0) {
                    uploadWindowStartedNanos = uploadWindowStartedNanos2;
                    remainingUploads = 2;
                }

                if (pixels != null && remainingUploads > 0) {
                    int remainingUploads2 = remainingUploads - 1;
                    remainingUploads = remainingUploads2;
                    CosmeticIconCache.Icon.execStep255(icon, pixels);
                } else if (pixels == null && !icon.queued) {
                    icon.queued = true;
                    ((LinkedBlockingDeque)pendingIcons).addFirst(icon);

                    while (((LinkedBlockingDeque)pendingIcons).size() > 48) {
                        Object obj4 = ((LinkedBlockingDeque)pendingIcons).pollLast();
                        CosmeticIconCache.Icon icon2 = (CosmeticIconCache.Icon)obj4;
                        if (icon2 != null) {
                            icon2.queued = false;
                        }
                    }
                }
            }
        }

        if (icon.textureId == null) {
            return true;
        }

        float obj5 = Math.min(width, height);
        Object shapeRenderer2 = shapeRenderer;
        int i = obj5 != 48.0F ? (!Float.isNaN(obj5) && !Float.isNaN(48.0F) ? Float.compare(obj5, 48.0F) : 1) : 0;
        Object obj6;
        if (i <= 0) {
            obj6 = icon.smallTextureId;
        } else {
            obj6 = icon.textureId;
        }

        float obj7 = (width - obj5) / 2.0F;
        float f = x + obj7;
        float f2 = (height - obj5) / 2.0F;
        float f3 = y + f2;
        ((GuiShapeRenderer)shapeRenderer2).render187((GuiGraphicsExtractor)graphics, (Identifier)obj6, f, f3, obj5, obj5, 0.0F, 1.0F, 0.0F, 1.0F, -1);
        return true;
    }

    public static Object resolveObject7(Object obj, Object obj2, int i) {
        Object obj3 = obj2;
        int i2 = i;
        NativeImage nativeImage = new NativeImage(i, i, true);

        for (int i3 = 0; i3 < i2; i3++) {
            for (int i4 = 0; i4 < i2; i4++) {
                int obj4 = i3 * i2 + i4;
                int i5 = ((int[])obj3)[obj4];
                nativeImage.setPixel(i4, i3, i5);
            }
        }

        Identifier obj5 = Identifier.fromNamespaceAndPath("veylance", (String)obj);
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        Supplier supplier = resolveSupplier40();
        DynamicTexture dynamicTexture = new DynamicTexture(supplier, nativeImage);
        textureManager.register(obj5, dynamicTexture);
        return obj5;
    }

    public static Function<String, CosmeticIconCache.Icon> makeReturn92(CosmeticManager.Item item2, String str) {
        return (_p0) -> CosmeticIconCache.readValue330(item2, str, (String)_p0);
    }

    public static CosmeticIconCache.Icon readValue330(CosmeticManager.Item item2, String str, String str2) {
        return lmb_draw_0(item2, str, str2);
    }

    public static String readValue331() {
        return lmb_register_0();
    }

    public static void writeValue216() {
        runRasterWorker();
    }

    static {
        Logger logger = LogUtils.getLogger();
        LOGGER = logger;
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        shapeRenderer = instance;
        ConcurrentHashMap concurrentHashMap = new ConcurrentHashMap();
        iconsByKey = concurrentHashMap;
        LinkedBlockingDeque linkedBlockingDeque = new LinkedBlockingDeque();
        pendingIcons = linkedBlockingDeque;
        Runnable runnable = resolveRunnable36();
        Thread thread = new Thread(runnable, "Veylance cosmetic icons");
        thread.setDaemon(true);
        thread.setPriority(2);
        thread.start();
    }

    public static final class Icon {
        public final String cacheKey;
        public final CosmeticManager.Item item;
        public final String skinId;
        public Object textureId;
        public Object smallTextureId;
        public volatile int[] pixels;
        public volatile boolean failed;
        public volatile boolean queued;
        public volatile boolean uploaded;

        public Icon(String str, CosmeticManager.Item item2, String str2) {
            this.cacheKey = str;
            this.item = item2;
            this.skinId = str2;
        }

        public static void execStep255(Object obj, Object obj2) {
            String obj3 = Integer.toHexString(((CosmeticIconCache.Icon)obj).cacheKey.hashCode());
            String str = Integer.toHexString(System.identityHashCode(obj));
            String str2 = (obj3 + "_" + str);
            String str3 = ("cosmetics/icon_small_" + str2);
            Object obj4 = resolveObject611(obj2);
            Object smallTextureId = CosmeticIconCache.resolveObject7(str3, obj4, 64);
            ((CosmeticIconCache.Icon)obj).smallTextureId = smallTextureId;
            Object textureId = CosmeticIconCache.resolveObject7(("cosmetics/icon_" + str2), obj2, 256);
            ((CosmeticIconCache.Icon)obj).textureId = textureId;
            ((CosmeticIconCache.Icon)obj).pixels = (int[])null;
            ((CosmeticIconCache.Icon)obj).uploaded = true;
        }

        public static Object resolveObject611(Object obj) {
            Object obj2 = obj;
            byte b = 4;
            int[] ints = new int[4096];

            for (int i = 0; i < 64; i++) {
                for (int i2 = 0; i2 < 64; i2++) {
                    float obj3 = 0.0F;
                    float f = 0.0F;
                    float f2 = 0.0F;
                    float f3 = 0.0F;

                    for (int i3 = 0; i3 < b; i3++) {
                        for (int i4 = 0; i4 < b; i4++) {
                            int obj4 = (i * b + i3) * 256;
                            int i5 = i2 * b;
                            int i6 = obj4 + i5 + i4;
                            int i7 = ((int[])obj2)[i6];
                            float f4 = (i7 >>> 24) / 255.0F;
                            obj3 += f4;
                            float f5 = (i7 >> 16 & 0xFF) * f4;
                            f += f5;
                            float f6 = (i7 >> 8 & 0xFF) * f4;
                            f2 += f6;
                            float f7 = (i7 & 0xFF) * f4;
                            f3 += f7;
                        }
                    }

                    int obj5 = obj3 != 0.0F ? (!Float.isNaN(obj3) && !Float.isNaN(0.0F) ? Float.compare(obj3, 0.0F) : 1) : 0;
                    if (obj5 > 0) {
                        int obj6 = i * 64 + i2;
                        float f8 = b * b;
                        int i8 = Math.round(obj3 / f8 * 255.0F) << 24;
                        int i9 = Math.round(f / obj3) << 16;
                        int i10 = i8 | i9;
                        int i11 = Math.round(f2 / obj3) << 8;
                        int i12 = i10 | i11;
                        int i13 = Math.round(f3 / obj3);
                        int i14 = i12 | i13;
                        ints[obj6] = i14;
                    }
                }
            }

            return ints;
        }
    }

}
