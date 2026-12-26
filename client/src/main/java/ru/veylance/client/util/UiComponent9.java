package ru.veylance.client.util;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class UiComponent9 {
    private static final int count303 = 128;
    private static final int count304 = 72;
    private static final Identifier resourceId7;
    private static ClientSupportField field1;
    private static long stamp109;
    private static final long stamp110;
    private static final float[][] ratioArray46;
    private static final float[][] ratioArray47;
    private static final float[][] ratioArray48;

    private UiComponent9() {
    }

    public static void draw(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, boolean flag) {
        if (field1 == null) {
            field1 = new ClientSupportField();
            Minecraft.getInstance().getTextureManager().register(resourceId7, field1);
        }

        long obj = System.nanoTime();
        if (obj - stamp109 > 16000000L) {
            stamp109 = obj;
            process98(field1.getPixels(), (float)(obj - stamp110) / 1.0E9F, f4, flag);
            field1.upload();
        }

        int obj2 = Math.round(255.0F * Math.max(0.0F, Math.min(1.0F, f3)));
        float f5 = Math.max(f / 128.0F, f2 / 72.0F) * 1.04F;
        float f6 = 128.0F * f5;
        float f7 = 72.0F * f5;
        graphics.pose().pushMatrix();
        graphics.pose().translate((f - f6) / 2.0F, (f2 - f7) / 2.0F);
        graphics.pose().scale(f5, f5);
        graphics.blit(RenderPipelines.GUI_TEXTURED, resourceId7, 0, 0, 0.0F, 0.0F, 128, 72, 128, 72, 128, 72, obj2 << 24 | 16777215);
        graphics.pose().popMatrix();
        int i = flag ? 15263980 : 986898;
        graphics.fill(0, 0, Math.round(f) + 1, Math.round(f2) + 1, Math.round(0.5F * obj2) << 24 | i);
    }

    private static void process98(NativeImage nativeImage, float f, float f2, boolean flag) {
        float[][] obj = flag ? ratioArray47 : ratioArray46;
        float f3 = flag ? 0.88F : 0.035F;
        float f4 = f2 > 2.25F && f2 < 9.0F ? (float)Math.exp(-(f2 - 2.25F) * 1.6F) * 0.55F : 0.0F;
        float[] floats = new float[ratioArray48.length];
        float[] floats2 = new float[ratioArray48.length];

        for (int i = 0; i < ratioArray48.length; i++) {
            float[] obj2 = ratioArray48[i];
            float f5 = f * obj2[4] * 6.2832F + obj2[5];
            floats[i] = obj2[0] + obj2[2] * (float)Math.sin(f5);
            floats2[i] = obj2[1] + obj2[3] * (float)Math.cos(f5 * 1.31F + 0.7F);
        }

        for (int i3 = 0; i3 < 72; i3++) {
            float obj5 = (i3 + 0.5F) / 72.0F;

            for (int i4 = 0; i4 < 128; i4++) {
                float obj3 = (i4 + 0.5F) / 128.0F;
                float f6 = obj3 + 0.035F * (float)Math.sin(obj5 * 5.1F + f * 0.23F) + 0.02F * (float)Math.sin(obj5 * 11.3F - f * 0.17F);
                float f7 = obj5 + 0.035F * (float)Math.cos(obj3 * 4.3F - f * 0.19F) + 0.02F * (float)Math.sin(obj3 * 9.7F + f * 0.29F);
                float f8 = f3;
                float f9 = f3;
                float f10 = f3;

                for (int i2 = 0; i2 < ratioArray48.length; i2++) {
                    float[] obj4 = ratioArray48[i2];
                    float f11 = (f6 - floats[i2]) * 1.7777778F;
                    float f12 = f7 - floats2[i2];
                    float f13 = obj4[6];
                    float f14 = (float)Math.exp(-(f11 * f11 + f12 * f12) / (f13 * f13)) * obj4[8];
                    float[] floats3 = obj[(int)obj4[7]];
                    if (flag) {
                        f8 -= (1.0F - floats3[0]) * f14 * 0.5F;
                        f9 -= (1.0F - floats3[1]) * f14 * 0.5F;
                        f10 -= (1.0F - floats3[2]) * f14 * 0.5F;
                    } else {
                        f8 += floats3[0] * f14;
                        f9 += floats3[1] * f14;
                        f10 += floats3[2] * f14;
                    }
                }

                if (f4 > 0.0F) {
                    float obj6 = (obj3 - 0.5F) * 1.7777778F;
                    float f15 = obj5 - 0.5F;
                    float f17 = (float)Math.exp(-(obj6 * obj6 + f15 * f15) / 0.18F) * f4;
                    if (flag) {
                        f8 += f17 * 0.08F;
                        f9 += f17 * 0.08F;
                        f10 += f17 * 0.08F;
                    } else {
                        f8 += 0.45F * f17;
                        f9 += 0.48F * f17;
                        f10 += 0.6F * f17;
                    }
                }

                float obj7 = obj3 - 0.5F;
                float f16 = obj5 - 0.5F;
                float f18 = 1.0F - 1.2F * (obj7 * obj7 + f16 * f16);
                if (!flag) {
                    f8 *= f18;
                    f9 *= f18;
                    f10 *= f18;
                }

                nativeImage.setPixel(i4, i3, 0xFF000000 | channel(f8) << 16 | channel(f9) << 8 | channel(f10));
            }
        }
    }

    private static int channel(float f) {
        float obj = Math.max(0.0F, f);
        obj /= 1.0F + 0.35F * obj;
        return Math.min(255, Math.round((float)Math.pow(obj, 0.9090909F) * 255.0F));
    }

    static {
        Identifier obj = Identifier.fromNamespaceAndPath("veylance", "splash/backdrop_field");
        resourceId7 = obj;
        long l = System.nanoTime();
        stamp110 = l;
        float[][] floats = new float[5][];
        float[] floats2 = new float[]{0.11F, 0.12F, 0.27F};
        ((Object[])floats)[0] = floats2;
        float[] floats3 = new float[]{0.17F, 0.23F, 0.36F};
        ((Object[])floats)[1] = floats3;
        float[] floats4 = new float[]{0.25F, 0.16F, 0.37F};
        ((Object[])floats)[2] = floats4;
        float[] floats5 = new float[]{0.08F, 0.22F, 0.27F};
        ((Object[])floats)[3] = floats5;
        float[] floats6 = new float[]{0.48F, 0.52F, 0.64F};
        ((Object[])floats)[4] = floats6;
        ratioArray46 = floats;
        float[][] floats7 = new float[5][];
        float[] floats8 = new float[]{0.8F, 0.82F, 0.95F};
        ((Object[])floats7)[0] = floats8;
        float[] floats9 = new float[]{0.86F, 0.9F, 0.97F};
        ((Object[])floats7)[1] = floats9;
        float[] floats10 = new float[]{0.9F, 0.84F, 0.96F};
        ((Object[])floats7)[2] = floats10;
        float[] floats11 = new float[]{0.8F, 0.92F, 0.94F};
        ((Object[])floats7)[3] = floats11;
        float[] floats12 = new float[]{1.0F, 1.0F, 1.0F};
        ((Object[])floats7)[4] = floats12;
        ratioArray47 = floats7;
        float[][] floats13 = new float[5][];
        float[] floats14 = new float[]{0.22F, 0.7F, 0.2F, 0.14F, 0.05F, 0.0F, 0.42F, 0.0F, 1.0F};
        ((Object[])floats13)[0] = floats14;
        float[] floats15 = new float[]{0.78F, 0.3F, 0.18F, 0.16F, 0.041F, 1.7F, 0.4F, 1.0F, 0.9F};
        ((Object[])floats13)[1] = floats15;
        float[] floats16 = new float[]{0.62F, 0.82F, 0.24F, 0.1F, 0.036F, 3.1F, 0.46F, 2.0F, 0.85F};
        ((Object[])floats13)[2] = floats16;
        float[] floats17 = new float[]{0.3F, 0.22F, 0.16F, 0.12F, 0.058F, 4.4F, 0.34F, 3.0F, 0.7F};
        ((Object[])floats13)[3] = floats17;
        float[] floats18 = new float[]{0.5F, 0.95F, 0.3F, 0.06F, 0.03F, 2.2F, 0.5F, 4.0F, 0.55F};
        ((Object[])floats13)[4] = floats18;
        ratioArray48 = floats13;
    }
}
