package ru.veylance.client.util;
import ru.veylance.client.gui.MenuTheme;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

public final class UiComponent3 {
    public static final float ratio81 = 650.0F;
    private static final int count58 = -16447732;
    private static final int count59 = -9586689;
    private static final int count60 = -9508952;
    private static final float[] ratioArray8;
    private static final int[][] countArray2;
    private static final int[][] countArray3;
    private static final float ratio82 = -9.155F;
    private static final float ratio83 = -9.229F;
    private static final float ratio84 = -8.3F;
    private static final float ratio85 = -61.764F;
    private static final float ratio86 = 51.0F;
    private static final float ratio87 = 70.0F;
    private static final float ratio88 = 227.842F;
    private static final float ratio89 = 46.0F;
    private static final float ratio90 = 60.0F;
    private static final float ratio91 = 14.0F;
    private static final Identifier[] resourceIdArray;
    private static final Identifier[] resourceIdArray2;
    private static final Identifier resourceId2;
    private static final String[] labelArray8;
    private static final String[] labelArray9;
    private static final Map table7;
    private static volatile long stamp10;
    private static final long stamp11;
    private static final float[] ratioArray9;

    private UiComponent3() {
    }

    private static Identifier id(String str) {
        return Identifier.fromNamespaceAndPath("veylance", "textures/gui/loading/" + str + ".png");
    }

    public static void process20(TextureManager textureManager) {
        for (Identifier id2 : resourceIdArray) {
            textureManager.registerAndLoad(id2, new ClientSupportBundledTexture(id2));
        }

        for (Identifier id3 : resourceIdArray2) {
            textureManager.registerAndLoad(id3, new ClientSupportBundledTexture(id3));
        }

        textureManager.registerAndLoad(resourceId2, new ClientSupportBundledTexture(resourceId2));

        for (String str : labelArray8) {
            if (table7.containsKey(str)) {
                textureManager.registerAndLoad(id(str), new ClientSupportBundledTexture(id(str)));
            }
        }

        for (Identifier piece : ru.veylance.client.gui.LoadingLogo.textures()) {
            textureManager.registerAndLoad(piece, new ClientSupportBundledTexture(piece));
        }
        for (Identifier id4 : StartupSplash.textures()) {
            textureManager.registerAndLoad(id4, new ClientSupportBundledTexture(id4));
        }
    }

    public static boolean check13() {
        return System.nanoTime() - stamp10 < 120000000L;
    }

    public static void process19() {
        stamp10 = System.nanoTime();
    }

    public static float smooth(float f) {
        return MenuTheme.smooth(f);
    }

    public static void draw(GuiGraphicsExtractor graphics, float f, float f2, float f3, double d, float seconds, float departure) {
        int obj = graphics.guiWidth();
        int i = graphics.guiHeight();
        float f4 = (float)(obj * d);
        float f5 = (float)(i * d);
        boolean flag = false;

        try {
            graphics.pose().pushMatrix();
            flag = true;
            graphics.pose().scale((float)(1.0 / d), (float)(1.0 / d));
            if (f > 0.002F) {
                graphics.fill(0, 0, Math.round(f4), Math.round(f5), invoke1(StartupSplash.backdrop(), f));
            }

            if (f2 > 0.002F) {
                float scale = Math.min(f4 / 1920F, f5 / 1080F);
                ru.veylance.client.gui.LoadingLogo.draw(graphics, f4/2, f5/2-24*scale, 270*scale, seconds, departure, f);
                int barWidth = Math.round(240*scale), barX = Math.round((f4-barWidth)/2), barY = Math.round(f5/2+100*scale);
                graphics.fill(barX, barY, barX+barWidth, barY+Math.max(2,Math.round(3*scale)), invoke1(0xFFFFFF, f*0.12F));
                graphics.fill(barX, barY, barX+Math.round(barWidth*f3), barY+Math.max(2,Math.round(3*scale)), invoke1(0xFF63AE, f));
            }
        } catch (IllegalStateException failure) {
            graphics.pose().clear();
            flag = false;
        } finally {
            if (flag) {
                try {
                    graphics.pose().popMatrix();
                } catch (IllegalStateException failure2) {
                    graphics.pose().clear();
                }
            }
        }
    }

    private static void render5(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4) {
        float obj = Math.min(f / 1920.0F, f2 / 1080.0F);
        ClientSupportFrame frame = new ClientSupportFrame((f - 1920.0F * obj) * 0.5F, (f2 - 1080.0F * obj) * 0.5F, obj);
        ClientSupportFrame frame2 = frame.around(960.0F, 540.0F);
        float f5 = frame2.unit();
        float f6 = StartupSplash.time();
        float f7 = Math.max(0.0F, Math.min(1.0F, (f6 - 1.75F) / 1.8F));
        f7 = f7 * f7 * (3.0F - 2.0F * f7);
        float f21 = Math.min(f4, f7);
        boolean flag = StartupSplash.light();
        int i = flag ? -16119285 : -1;
        int i2 = flag ? -11907236 : -6643020;
        int i3 = accent();
        float f8 = compute2(f6, 0.15F, 0.6F);
        if (f8 > 0.002F) {
            float obj2 = (1.0F - compute2(f6, 0.15F, 0.9F)) * 36.0F;
            float f9 = -70.0F * (1.0F - back((f6 - 0.15F) / 1.0F));
            float f10 = 2.0392158F;
            float f11 = ratioArray8[1];
            graphics.pose().pushMatrix();

            try {
                graphics.pose().translate(frame2.x(960.0F), frame2.y(430.0F + obj2));
                graphics.pose().rotate((float)Math.toRadians(-f9));
                render6(
                    graphics,
                    resourceIdArray[1],
                    (-52.0F + -9.155F * f10) * f5,
                    (-52.0F + -9.229F * f10) * f5,
                    countArray2[1][0] / f11 * f10 * f5,
                    countArray2[1][1] / f11 * f10 * f5,
                    countArray2[1],
                    invoke1(i3, f8 * f3)
                );
            } finally {
                graphics.pose().popMatrix();
            }
        }

        float obj4 = compute2(f6, 0.9F, 0.5F);
        if (obj4 > 0.002F) {
            UiComponentSmooth.ring(
                UiComponentSmooth.readValue954(),
                graphics,
                frame2.x(960.0F),
                frame2.y(430.0F),
                98.0F * f5,
                Math.max(1.0F, 1.4F * f5),
                1.0F,
                invoke1(i, 0.07F * obj4 * f3)
            );
        }

        float obj5 = compute2(f6, 1.7F, 0.2F);
        if (obj5 > 0.002F) {
            float obj6 = Math.max(0.01F, f21);
            UiComponentSmooth.ring(
                UiComponentSmooth.readValue955(),
                graphics,
                frame2.x(960.0F),
                frame2.y(430.0F),
                98.0F * f5,
                Math.max(1.2F, 2.4F * f5),
                obj6,
                invoke1(i3, obj5 * f3)
            );
            double d = (Math.PI * 2) * obj6;
            float f12 = 960.0F + 98.0F * (float)Math.sin(d);
            float f13 = 430.0F - 98.0F * (float)Math.cos(d);
            UiComponentSmooth.disc(graphics, frame2.x(f12), frame2.y(f13), Math.max(3.0F, 7.0F * f5), invoke1(-3552001, obj5 * f3));
        }

        float obj7 = StartupSplash.letterPadding;
        float f22 = 852.45F;

        for (int i4 = 0; i4 < 7; i4++) {
            float obj9 = 1.0F + i4 * 0.07F;
            float f14 = compute2(f6, obj9, 0.45F);
            if (!(f14 <= 0.002F)) {
                float obj3 = 18.0F * (1.0F - f14);
                float f15 = 1.0F - compute2(f6, obj9, 0.3F);
                float f16 = frame2.x(f22 + (StartupSplash.letterOffsetsX[i4] - obj7) * 0.9F);
                float f17 = frame2.y(544.0F + obj3 - obj7 * 0.9F);
                float f18 = (StartupSplash.letterWidths[i4] + obj7 * 2.0F) * 0.9F * f5;
                float f19 = (94.0F + obj7 * 2.0F) * 0.9F * f5;
                int[] ints = StartupSplash.letterTextureSizes[i4];
                if (f15 > 0.01F) {
                    render6(graphics, StartupSplash.letterBlurTextures[i4], f16, f17, f18, f19, ints, invoke1(i, f14 * f15 * f3));
                }

                render6(graphics, StartupSplash.letterTextures[i4], f16, f17, f18, f19, ints, invoke1(i, f14 * (1.0F - f15) * f3));
            }
        }

        float obj8 = compute2(f6, 1.65F, 0.4F);
        if (obj8 > 0.002F) {
            float obj10 = StartupSplash.versionWidth * 0.8F;
            float f23 = StartupSplash.versionHeight * 0.8F;
            float f24 = StartupSplash.versionPadding * 0.8F;
            render6(
                graphics,
                StartupSplash.versionTexture,
                frame2.x(960.0F - obj10 / 2.0F - f24),
                frame2.y(636.0F + 6.0F * (1.0F - obj8) - f24),
                (obj10 + f24 * 2.0F) * f5,
                (f23 + f24 * 2.0F) * f5,
                new int[]{StartupSplash.versionTextureWidth, StartupSplash.versionTextureHeight},
                invoke1(i, 0.4F * obj8 * f3)
            );
        }

        float obj11 = compute2(f6, 2.3F, 0.5F);
        if (obj11 > 0.002F) {
            render7(graphics, frame.around(0.0F, 1080.0F), "version", 48.0F, 1024.0F, invoke1(i, 0.3F * obj11 * f3));
            ClientSupportFrame frame3 = frame.around(1920.0F, 1080.0F);
            Runtime runtime = Runtime.getRuntime();
            double d2 = (runtime.totalMemory() - runtime.freeMemory()) / 1.0737418E9F;
            double d3 = runtime.maxMemory() / 1.0737418E9F;
            String str = String.format(Locale.ROOT, "%.1f / %.1f ГБ", d2, d3);
            float f20 = 1852.0F - compute1(str) * 11.0F / 12.0F;
            render7(graphics, frame3, "icon_chip", f20, 1026.0F, invoke1(i, 0.3F * obj11 * f3));
            digits(graphics, frame3, str, f20 + 20.0F, 1035.96F, invoke1(i, 0.3F * obj11 * f3), 11.0F);
        }
    }

    private static void arc(GuiGraphicsExtractor graphics, ClientSupportFrame frame, float f, float f2, float f3, float f4, float f5, int i) {
        float obj = frame.unit();
        float f6 = Math.max(1.0F, f5 * obj);
        int i2 = Math.max(8, Math.round((float)((Math.PI * 2) * f3 * obj * f4) / Math.max(0.6F, f6 * 0.45F)));

        for (int i3 = 0; i3 <= i2; i3++) {
            double obj2 = (Math.PI * 2) * f4 * i3 / i2;
            float f7 = frame.x(f + f3 * (float)Math.sin(obj2));
            float f8 = frame.y(f2 - f3 * (float)Math.cos(obj2));
            render3(graphics, f7 - f6 / 2.0F, f8 - f6 / 2.0F, f6, i);
        }
    }

    private static float compute2(float f, float f2, float f3) {
        float obj = Math.max(0.0F, Math.min(1.0F, (f - f2) / f3));
        float f4 = 1.0F - obj;
        return 1.0F - f4 * f4 * f4;
    }

    private static float back(float f) {
        f = Math.max(0.0F, Math.min(1.0F, f));
        float f2 = 2.70158F;
        float f3 = f - 1.0F;
        return 1.0F + f2 * f3 * f3 * f3 + 1.70158F * f3 * f3;
    }

    private static void render4(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4) {
        float obj = Math.min(f / 1920.0F, f2 / 1080.0F);
        ClientSupportFrame frame = new ClientSupportFrame((f - 1920.0F * obj) * 0.5F, (f2 - 1080.0F * obj) * 0.5F, obj);
        ClientSupportFrame frame2 = frame.around(960.0F, 540.0F);
        obj = frame2.unit();
        int i = accent();
        float f5 = (1.0F - smooth(f3)) * 10.0F;
        float f6 = 255.29314F;
        float f7 = 960.0F - f6 * 0.5F;
        float f8 = 426.5F + f5;
        int i2 = obj * 1.6F <= ratioArray8[0] * 1.05F ? 0 : 1;
        float f9 = ratioArray8[i2];
        float f10 = obj * 46.0F / 51.0F;
        float f11 = obj * 60.0F / 70.0F;
        render6(
            graphics,
            resourceIdArray[i2],
            frame2.x(f7) + -9.155F * f10,
            frame2.y(f8) + -9.229F * f10,
            countArray2[i2][0] / f9 * f10,
            countArray2[i2][1] / f9 * f10,
            countArray2[i2],
            invoke1(i, f3)
        );
        float f12 = f7 + 46.0F + 14.0F;
        float f13 = 470.8F + f5;
        render6(
            graphics,
            resourceIdArray2[i2],
            frame2.x(f12) + -8.3F * f11,
            frame2.y(f13) + -61.764F * f11,
            countArray3[i2][0] / f9 * f11,
            countArray3[i2][1] / f9 * f11,
            countArray3[i2],
            invoke1(-1, f3)
        );
        if (table7.isEmpty()) {
            render2(graphics, frame2, 760.0F, 545.0F + f5, 400.0F, f4, i, f3);
        } else {
            float obj2 = f5 * 0.7F;
            render7(graphics, frame2, "status", 760.0F, 532.32F + obj2, invoke1(-1, 0.9F * f3));
            String str = Math.round(f4 * 100.0F) + "%";
            digits(graphics, frame2, str, 1160.0F - compute1(str), 532.32F + obj2, invoke1(i, f3));
            render2(graphics, frame2, 760.0F, 545.0F + obj2, 400.0F, f4, i, f3);
            boolean flag = f4 >= 0.999F;
            float[] floats = new float[labelArray9.length];
            float f14 = 8 * (labelArray9.length - 1);

            for (int i3 = 0; i3 < labelArray9.length; i3++) {
                float obj3 = i3 >= 2 && (i3 != 2 || !flag) ? (i3 != 2 && !flag ? 8.0F : 12.0F) : 14.0F;
                floats[i3] = 9.0F + obj3 + 6.0F + advance(labelArray9[i3]) + 11.0F;
                f14 += floats[i3];
            }

            float obj7 = 960.0F - f14 * 0.5F;
            float f22 = 584.0F + f5 * 0.5F;
            float f15 = (float)(System.nanoTime() - stamp11) / 1.0E9F * 360.0F;

            for (int i4 = 0; i4 < labelArray9.length; i4++) {
                boolean obj4 = i4 < 2 || i4 == 2 && flag;
                boolean flag2 = i4 == 2 && !flag || i4 == 3 && flag;
                float f16 = floats[i4];
                if (flag2) {
                    render9(graphics, frame2.x(obj7), frame2.y(f22), f16 * obj, 24.0F * obj, invoke1(i, 0.4F * f3));
                    render9(graphics, frame2.x(obj7) + obj, frame2.y(f22) + obj, (f16 - 2.0F) * obj, 22.0F * obj, invoke1(mix(-16052972, i, 0.14F), f3));
                } else {
                    render9(graphics, frame2.x(obj7), frame2.y(f22), f16 * obj, 24.0F * obj, invoke1(-1, 0.05F * f3));
                }

                float obj5 = obj7 + 9.0F;
                float f17 = f22 + 12.0F;
                if (obj4) {
                    dot(graphics, frame2, obj5, f17 - 7.0F, 14.0F, invoke1(-9508952, 0.2F * f3));
                    render7(graphics, frame2, "icon_check", obj5 + 2.5F, f17 - 4.5F, invoke1(-9508952, f3));
                } else if (flag2) {
                    graphics.pose().pushMatrix();

                    try {
                        graphics.pose().translate(frame2.x(obj5 + 6.0F), frame2.y(f17));
                        graphics.pose().rotate((float)Math.toRadians(f15));
                        render8(graphics, "spinner", -6.0F * obj, -6.0F * obj, 12.0F * obj, 12.0F * obj, invoke1(i, f3));
                    } finally {
                        graphics.pose().popMatrix();
                    }
                } else {
                    dot(graphics, frame2, obj5, f17 - 4.0F, 8.0F, invoke1(-1, 0.25F * f3));
                }

                float obj6 = obj5 + (obj4 ? 14 : (flag2 ? 12 : 8)) + 6.0F;
                int i5 = flag2 ? i : (obj4 ? invoke1(-1, 0.7F) : invoke1(-1, 0.35F));
                render7(graphics, frame2, labelArray9[i4], obj6, f17 + 3.96F, invoke1(i5, f3));
                obj7 += f16 + 8.0F;
            }

            JsonObject obj8 = (JsonObject)table7.get("tip");
            if (obj8 != null) {
                render7(graphics, frame.around(960.0F, 1080.0F), "tip", 960.0F - obj8.get("w").getAsFloat() * 0.5F, 982.0F + f5 * 0.3F, invoke1(-1, f3));
            }

            render7(graphics, frame.around(0.0F, 1080.0F), "version", 28.0F, 1038.0F, invoke1(-1, f3));
            frame2 = frame.around(1920.0F, 1080.0F);
            obj = frame2.unit();
            Runtime runtime = Runtime.getRuntime();
            double d = (runtime.totalMemory() - runtime.freeMemory()) / 1.0737418E9F;
            double d2 = runtime.maxMemory() / 1.0737418E9F;
            String str2 = String.format(Locale.ROOT, "%.1f / %.1f ГБ", d, d2);
            float f18 = 20.0F + compute1(str2) + 8.0F + 60.0F;
            float f19 = 1892.0F - f18;
            render7(graphics, frame2, "icon_chip", f19, 1039.0F, invoke1(-1, 0.35F * f3));
            digits(graphics, frame2, str2, f19 + 20.0F, 1048.96F, invoke1(-1, 0.35F * f3), 11.0F);
            float f20 = f19 + 20.0F + compute1(str2) * 11.0F / 12.0F + 8.0F;
            render9(graphics, frame2.x(f20), frame2.y(1043.5F), 60.0F * obj, 3.0F * obj, invoke1(-1, 0.1F * f3));
            float f21 = (float)Math.max(0.05, Math.min(1.0, d / Math.max(0.1, d2)));
            render9(graphics, frame2.x(f20), frame2.y(1043.5F), 60.0F * f21 * obj, 3.0F * obj, invoke1(-1, 0.4F * f3));
        }
    }

    private static void render2(GuiGraphicsExtractor graphics, ClientSupportFrame frame, float f, float f2, float f3, float f4, int i, float f5) {
        float obj = frame.unit();
        float f6 = Math.max(2.0F, 3.0F * obj);
        render9(graphics, frame.x(f), frame.y(f2), f3 * obj, f6, invoke1(-1, 0.1F * f5));
        if (!(f4 <= 0.001F)) {
            float obj2 = Math.max(f6, f3 * f4 * obj);
            render9(
                graphics,
                frame.x(f) - 4.0F * obj,
                frame.y(f2) - 4.0F * obj + f6 * 0.5F - 1.5F * obj,
                obj2 + 8.0F * obj,
                3.0F * obj + 8.0F * obj,
                invoke1(i, 0.12F * f5)
            );
            render9(graphics, frame.x(f), frame.y(f2), obj2, f6, invoke1(i, f5));
            float f7 = 7.0F * obj;
            render3(graphics, frame.x(f) + obj2 - f7 * 0.5F, frame.y(f2) + f6 * 0.5F - f7 * 0.5F, f7, invoke1(-1, f5));
        }
    }

    private static float advance(String str) {
        JsonObject obj = (JsonObject)table7.get(str);
        return obj != null && obj.has("advance") ? obj.get("advance").getAsFloat() : 0.0F;
    }

    private static void render7(GuiGraphicsExtractor graphics, ClientSupportFrame frame, String str, float f, float f2, int i) {
        JsonObject obj = (JsonObject)table7.get(str);
        if (obj != null) {
            render8(
                graphics,
                str,
                frame.x(f + obj.get("x").getAsFloat()),
                frame.y(f2 + obj.get("y").getAsFloat()),
                obj.get("w").getAsFloat() * frame.unit(),
                obj.get("h").getAsFloat() * frame.unit(),
                i
            );
        }
    }

    private static void render8(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, float f4, int i) {
        JsonObject obj = (JsonObject)table7.get(str);
        if (obj != null) {
            JsonArray asJsonArray = obj.getAsJsonArray("px");
            render6(graphics, id(str), f, f2, f3, f4, new int[]{asJsonArray.get(0).getAsInt(), asJsonArray.get(1).getAsInt()}, i);
        }
    }

    private static void render10(GuiGraphicsExtractor graphics, String str, float f, float f2, int i) {
        render8(graphics, str, 0.0F, 0.0F, f, f2, i);
    }

    private static float compute1(String str) {
        JsonObject obj = (JsonObject)table7.get("digits");
        if (obj == null) {
            return 0.0F;
        }

        JsonObject asJsonObject = obj.getAsJsonObject("glyphs");
        float f = 0.0F;

        for (char ch : str.toCharArray()) {
            if (asJsonObject.has(String.valueOf(ch))) {
                f += asJsonObject.getAsJsonObject(String.valueOf(ch)).get("advance").getAsFloat();
            }
        }

        return f;
    }

    private static void digits(GuiGraphicsExtractor graphics, ClientSupportFrame frame, String str, float f, float f2, int i) {
        digits(graphics, frame, str, f, f2, i, 12.0F);
    }

    private static void digits(GuiGraphicsExtractor graphics, ClientSupportFrame frame, String str, float f, float f2, int i, float f3) {
        JsonObject obj = (JsonObject)table7.get("digits");
        if (obj != null) {
            JsonObject asJsonObject = obj.getAsJsonObject("glyphs");
            float f4 = f3 / 12.0F;
            float asFloat = obj.get("y").getAsFloat();
            float asFloat2 = obj.get("x").getAsFloat();
            float asFloat3 = obj.get("h").getAsFloat();
            JsonArray asJsonArray = obj.getAsJsonArray("px");
            int asInt = asJsonArray.get(0).getAsInt();
            int asInt2 = asJsonArray.get(1).getAsInt();
            float f5 = asInt / obj.get("w").getAsFloat();
            float f6 = f;

            for (char ch : str.toCharArray()) {
                JsonObject asJsonObject2 = asJsonObject.getAsJsonObject(String.valueOf(ch));
                if (asJsonObject2 != null) {
                    float asFloat4 = asJsonObject2.get("x").getAsFloat();
                    float asFloat5 = asJsonObject2.get("advance").getAsFloat();
                    int i2 = Math.round((asFloat4 - asFloat2 - 1.0F) * f5);
                    int i3 = Math.round((asFloat5 + 2.0F) * f5);
                    float f7 = frame.x(f6 - f4);
                    float f8 = frame.y(f2 + asFloat * f4);
                    graphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        id("digits"),
                        Math.round(f7),
                        Math.round(f8),
                        i2,
                        0.0F,
                        Math.round((asFloat5 + 2.0F) * f4 * frame.unit()),
                        Math.round(asFloat3 * f4 * frame.unit()),
                        i3,
                        asInt2,
                        asInt,
                        asInt2,
                        i
                    );
                    f6 += asFloat5 * f4;
                }
            }
        }
    }

    private static void dot(GuiGraphicsExtractor graphics, ClientSupportFrame frame, float f, float f2, float f3, int i) {
        render3(graphics, frame.x(f), frame.y(f2), f3 * frame.unit(), i);
    }

    private static void render3(GuiGraphicsExtractor graphics, float f, float f2, float f3, int i) {
        int obj = Math.max(1, Math.round(f3));
        graphics.blit(RenderPipelines.GUI_TEXTURED, resourceId2, Math.round(f), Math.round(f2), 0.0F, 0.0F, obj, obj, 64, 64, 64, 64, i);
    }

    private static void render6(GuiGraphicsExtractor graphics, Identifier id, float f, float f2, float f3, float f4, int[] ints, int i) {
        graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            id,
            Math.round(f),
            Math.round(f2),
            0.0F,
            0.0F,
            Math.round(f3),
            Math.round(f4),
            ints[0],
            ints[1],
            ints[0],
            ints[1],
            i
        );
    }

    private static void render9(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, int i) {
        int obj = Math.round(f);
        int i2 = Math.round(f2);
        int i3 = Math.max(1, Math.round(f4));
        int i4 = Math.max(i3, Math.round(f3));
        int i5 = i3 / 2;
        int i6 = i3 - i5;
        graphics.blit(RenderPipelines.GUI_TEXTURED, resourceId2, obj, i2, 0.0F, 0.0F, i5, i3, 32, 64, 64, 64, i);
        graphics.blit(RenderPipelines.GUI_TEXTURED, resourceId2, obj + i4 - i6, i2, 32.0F, 0.0F, i6, i3, 32, 64, 64, 64, i);
        if (i4 - i5 - i6 > 0) {
            graphics.fill(obj + i5, i2, obj + i4 - i6, i2 + i3, i);
        }
    }

    private static int accent() {
        try {
            return 0xFF000000 | ThemeManager.INSTANCE.primaryColor() & 16777215;
        } catch (LinkageError | RuntimeException failure) {
            return -9586689;
        }
    }

    private static int mix(int i, int i2, float f) {
        int obj = Math.round((i >> 16 & 0xFF) + ((i2 >> 16 & 0xFF) - (i >> 16 & 0xFF)) * f);
        int i3 = Math.round((i >> 8 & 0xFF) + ((i2 >> 8 & 0xFF) - (i >> 8 & 0xFF)) * f);
        int i4 = Math.round((i & 0xFF) + ((i2 & 0xFF) - (i & 0xFF)) * f);
        return 0xFF000000 | obj << 16 | i3 << 8 | i4;
    }

    private static int invoke1(int i, float f) {
        return Math.max(0, Math.min(255, Math.round((i >>> 24) * f))) << 24 | i & 16777215;
    }

    public static Identifier readValue987(String str) {
        return id(str);
    }

    static {
        float[] obj = new float[]{1.5F, 3.0F};
        ratioArray8 = obj;
        int[][] ints = new int[2][];
        int[] ints2 = new int[]{105, 105};
        ((Object[])ints)[0] = ints2;
        int[] ints3 = new int[]{209, 209};
        ((Object[])ints)[1] = ints3;
        countArray2 = ints;
        int[][] ints4 = new int[2][];
        int[] ints5 = new int[]{383, 130};
        ((Object[])ints4)[0] = ints5;
        int[] ints6 = new int[]{765, 259};
        ((Object[])ints4)[1] = ints6;
        countArray3 = ints4;
        Identifier[] idArr = new Identifier[2];
        Identifier id2 = id("moon_1");
        idArr[0] = id2;
        Identifier id3 = id("moon_2");
        idArr[1] = id3;
        resourceIdArray = idArr;
        Identifier[] idArr2 = new Identifier[2];
        Identifier id4 = id("wordmark_1");
        idArr2[0] = id4;
        Identifier id5 = id("wordmark_2");
        idArr2[1] = id5;
        resourceIdArray2 = idArr2;
        Identifier id6 = id("dot");
        resourceId2 = id6;
        String[] strings = new String[]{
            "status",
            "digits",
            "step_core",
            "step_modules",
            "step_resources",
            "step_menu",
            "icon_check",
            "icon_chip",
            "spinner",
            "tip",
            "version",
            "backdrop",
            "vignette"
        };
        labelArray8 = strings;
        String[] strings2 = new String[]{"step_core", "step_modules", "step_resources", "step_menu"};
        labelArray9 = strings2;
        HashMap hashMap = new HashMap();
        table7 = hashMap;
        long l = System.nanoTime();
        stamp11 = l;

        try (InputStream resourceAsStream = UiComponent3.class.getResourceAsStream("/assets/veylance/textures/gui/loading/layout.json")) {
            if (resourceAsStream != null) {
                Charset utf8 = StandardCharsets.UTF_8;
                JsonObject asJsonObject = JsonParser.parseReader(new InputStreamReader(resourceAsStream, utf8)).getAsJsonObject();

                for (Object obj2 : asJsonObject.keySet()) {
                    String obj3 = (String)obj2;
                    Map map = table7;
                    JsonObject asJsonObject2 = asJsonObject.getAsJsonObject(obj3);
                    map.put(obj3, asJsonObject2);
                }
            }
        } catch (Throwable failure3) {
            if (!(failure3 instanceof RuntimeException) && !(failure3 instanceof IOException)) {
                throw Exceptions.rethrow(failure3);
            }

            Exception failure = (Exception)failure3;
        }

        float[] obj4 = new float[]{0.33F, 0.47F, 0.8F, 0.999F};
        ratioArray9 = obj4;


    }
}
