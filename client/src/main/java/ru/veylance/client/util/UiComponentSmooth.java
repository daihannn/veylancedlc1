package ru.veylance.client.util;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

public final class UiComponentSmooth {
    private final Identifier resourceId1;
    private DynamicTexture dynamicTexture1;
    private int count57 = -1;
    private String label97 = "";
    private static final UiComponentSmooth smooth1;
    private static final UiComponentSmooth smooth4;
    private static final UiComponentSmooth smooth5;

    private UiComponentSmooth(String str) {
        this.resourceId1 = UiComponent3.readValue987("smooth_" + str);
    }

    public static void ring(UiComponentSmooth smooth, GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, int i) {
        int obj = (int)Math.ceil(2.0F * (f3 + f4) + 4.0F);
        int i2 = (int)Math.floor(f - obj / 2.0F);
        int i3 = (int)Math.floor(f2 - obj / 2.0F);
        float f6 = f - i2;
        float f7 = f2 - i3;
        String str = obj
            + "|"
            + Math.round(f3 * 20.0F)
            + "|"
            + Math.round(f4 * 20.0F)
            + "|"
            + Math.round(f5 * 2000.0F)
            + "|"
            + Math.round(f6 * 10.0F)
            + "|"
            + Math.round(f7 * 10.0F);
        smooth.process21(obj, str, makeConsumer3(f5, f4, f6, f3, f7, obj));
        smooth.render11(graphics, i2, i3, i);
    }

    public static void disc(GuiGraphicsExtractor graphics, float f, float f2, float f3, int i) {
        int obj = (int)Math.ceil(f3 + 4.0F);
        int i2 = (int)Math.floor(f - obj / 2.0F);
        int i3 = (int)Math.floor(f2 - obj / 2.0F);
        float f4 = f - i2;
        float f5 = f2 - i3;
        String str = obj + "|" + Math.round(f3 * 20.0F) + "|" + Math.round(f4 * 10.0F) + "|" + Math.round(f5 * 10.0F);
        smooth5.process21(obj, str, makeConsumer4(obj, f4, f5, f3));
        smooth5.render11(graphics, i2, i3, i);
    }

    private void process21(int i, String str, Consumer consumer) {
        if (this.dynamicTexture1 == null || !str.equals(this.label97)) {
            if (this.dynamicTexture1 != null && this.count57 == i) {
                NativeImage pixels = this.dynamicTexture1.getPixels();
                if (pixels == null) {
                    return;
                }

                consumer.accept(pixels);
                this.dynamicTexture1.upload();
            } else {
                NativeImage nativeImage = new NativeImage(i, i, true);
                consumer.accept(nativeImage);
                DynamicTexture dynamicTexture = new DynamicTexture(LambdaAdapterCallback3.INSTANCE, nativeImage);
                Minecraft.getInstance().getTextureManager().register(this.resourceId1, dynamicTexture);
                this.dynamicTexture1 = dynamicTexture;
                this.count57 = i;
            }

            this.label97 = str;
        }
    }

    private void render11(GuiGraphicsExtractor graphics, int i, int i2, int i3) {
        if (this.dynamicTexture1 != null) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.resourceId1, i, i2, 0.0F, 0.0F, this.count57, this.count57, this.count57, this.count57, this.count57, this.count57, i3);
        }
    }

    private static String lmb_prepare_0() {
        return "Veylance loading shape";
    }

    private static void lmb_disc_0(int i, float f, float f2, float f3, NativeImage nativeImage) {
        for (int i2 = 0; i2 < i; i2++) {
            for (int i3 = 0; i3 < i; i3++) {
                double obj = Math.hypot(i3 + 0.5 - f, i2 + 0.5 - f2);
                int i4 = (int)Math.round(255.0 * Math.max(0.0, Math.min(1.0, f3 / 2.0 + 0.5 - obj)));
                nativeImage.setPixel(i3, i2, i4 << 24 | 16777215);
            }
        }
    }

    private static void lmb_ring_0(float f, float f2, float f3, float f4, float f5, int i, NativeImage nativeImage) {
        double obj = (Math.PI * 2) * Math.min(1.0F, f);
        double d = f2 / 2.0;
        double d2 = f3 + f4 * Math.sin(obj);
        double d3 = f5 - f4 * Math.cos(obj);
        double d4 = f3;
        double d5 = f5 - f4;

        for (int i2 = 0; i2 < i; i2++) {
            for (int i3 = 0; i3 < i; i3++) {
                double obj2 = i3 + 0.5 - f3;
                double d6 = i2 + 0.5 - f5;
                double d7 = Math.sqrt(obj2 * obj2 + d6 * d6);
                double d8 = Math.atan2(obj2, -d6);
                if (d8 < 0.0) {
                    d8 += Math.PI * 2;
                }

                double obj3;
                if (!(f >= 1.0F) && !(d8 <= obj)) {
                    double obj4 = Math.hypot(i3 + 0.5 - d4, i2 + 0.5 - d5);
                    double d9 = Math.hypot(i3 + 0.5 - d2, i2 + 0.5 - d3);
                    obj3 = d + 0.5 - Math.min(obj4, d9);
                } else {
                    obj3 = d + 0.5 - Math.abs(d7 - f4);
                }

                int obj5 = (int)Math.round(255.0 * Math.max(0.0, Math.min(1.0, obj3)));
                nativeImage.setPixel(i3, i2, obj5 << 24 | 16777215);
            }
        }
    }

    public static Consumer<NativeImage> makeConsumer3(float f, float f2, float f3, float f4, float f5, int i) {
        return new LambdaAdapterCallback(f, f2, f3, f4, f5, i);
    }

    public static Consumer<NativeImage> makeConsumer4(int i, float f, float f2, float f3) {
        return new LambdaAdapterCallback2(i, f, f2, f3);
    }

    public static UiComponentSmooth readValue954() {
        return smooth1;
    }

    public static UiComponentSmooth readValue955() {
        return smooth4;
    }

    public static void writeValue385(float f, float f2, float f3, float f4, float f5, int i, NativeImage nativeImage) {
        lmb_ring_0(f, f2, f3, f4, f5, i, nativeImage);
    }

    public static void writeValue386(int i, float f, float f2, float f3, NativeImage nativeImage) {
        lmb_disc_0(i, f, f2, f3, nativeImage);
    }

    public static String readValue525() {
        return lmb_prepare_0();
    }

    static {
        UiComponentSmooth smooth = new UiComponentSmooth("track");
        smooth1 = smooth;
        UiComponentSmooth smooth2 = new UiComponentSmooth("arc");
        smooth4 = smooth2;
        UiComponentSmooth smooth3 = new UiComponentSmooth("disc");
        smooth5 = smooth3;
    }
}
