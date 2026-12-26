package ru.veylance.client.util;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.account.AccountManager;
import ru.veylance.client.gui.CreateWorldScreen;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.gui.MenuTheme;
import ru.veylance.client.gui.UiDrawing;
import ru.veylance.client.gui.WidgetDrawing;
import ru.veylance.client.gui.WorldBlurRenderer;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.resources.Identifier;

public final class UiComponent2 {
    private static final GuiShapeRenderer guiShapeRenderer22;
    private static final int count279 = -11870592;
    private static float ratio547;
    private static float ratio548;
    private static float ratio549;
    private static long stamp94;
    private static long stamp95;
    private static long stamp96;
    private static int count280 = -1;
    private static float[] ratioArray35;
    private static final String[] labelArray35;
    private static float ratio550;
    private static final long[] stampArray3;
    private static int count281 = -1;
    private static float ratio551;
    public static ServerData serverData4;
    private static Identifier resourceId6;
    private static byte[] rawByteArray;
    private static int count282;
    private static final float[] ratioArray36;

    private UiComponent2() {
    }

    private static float compute74(int i) {
        long obj = System.nanoTime();
        float f = obj - stamp94 > 500000000L ? 0.0F : Math.min(0.05F, (float)(obj - stamp94) / 1.0E9F);
        if (f == 0.0F) {
            stamp95 = obj;
            stamp96 = obj;
            count280 = i;
            Arrays.fill(ratioArray36, 0.0F);
            Arrays.fill(stampArray3, 0L);
        }

        if (i != count280) {
            count280 = i;
            stamp96 = obj;
        }

        stamp94 = obj;
        ratio549 = f;
        return f;
    }

    private static float interpolate7() {
        return MenuTheme.smooth(Math.min(1.0F, (float)(System.nanoTime() - stamp96) / 4.5E8F));
    }

    private static float interpolate11() {
        return MenuTheme.smooth(Math.min(1.0F, (float)(System.nanoTime() - stamp95) / 3.0E8F));
    }

    public static void dim(GuiGraphicsExtractor graphics) {
        dim(graphics, 1.0F);
    }

    public static void dim(GuiGraphicsExtractor graphics, float f) {
        dim(graphics, f, false);
    }

    public static void dim(GuiGraphicsExtractor graphics, float f, boolean flag) {
        if (!(f <= 0.003F)) {
            if (flag && Minecraft.getInstance().level != null) {
                WorldBlurRenderer.request();
                if (WorldBlurRenderer.ready()) {
                    guiShapeRenderer22.render190(
                        graphics,
                        WorldBlurRenderer.TEXTURE_ID,
                        0.0F,
                        0.0F,
                        graphics.guiWidth(),
                        graphics.guiHeight(),
                        0.0F,
                        0.0F,
                        1.0F,
                        1.0F,
                        0.0F,
                        Math.round(f * 255.0F) << 24 | 16777215,
                        false
                    );
                }
            }

            graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), Math.round(115.0F * f) << 24 | 329743);
        }
    }

    private static float compute73(GuiGraphicsExtractor graphics, float f, float f2, String str, String str2) {
        f += UiDrawing.text(graphics, UiDrawing.face15, str, f, f2, 10.5F, UiDrawing.white(0.4F)) + 5.0F;
        return f + UiDrawing.text(graphics, UiDrawing.face16, str2, f, f2, 10.5F, UiDrawing.white(0.75F));
    }

    private static String resolveLabel20(Minecraft mc) {
        String obj = SharedConstants.getCurrentVersion().name();
        ServerData currentServer = mc.getCurrentServer();
        if (currentServer != null) {
            return currentServer.name + " · Сервер · " + ClientSupport17.targetName();
        }

        IntegratedServer singleplayerServer = mc.getSingleplayerServer();
        return singleplayerServer != null ? singleplayerServer.getWorldData().getLevelName() + " · Одиночная · " + obj : "Veylance · " + obj;
    }

    public static void render87(GuiGraphicsExtractor graphics) {
        compute74(2);
        MenuTheme.Layout layout2 = MenuTheme.layout(graphics.guiWidth(), graphics.guiHeight());
        MenuTheme.begin(graphics, layout2);
        float f = interpolate7();
        float f2 = guiShapeRenderer22.opacity();
        guiShapeRenderer22.draw41(f2 * f);
        int i = ru.veylance.client.gui.VeylanceMenuStyle.ACCENT;
        float f3 = (float)System.nanoTime() / 1.0E9F;
        float f4 = 434.0F + (1.0F - f) * 12.0F;
        UiDrawing.glass(graphics, 770.0F, f4, 380.0F, 211.0F, 16.0F, -435483372);
        float f5 = f4 + 26.0F + 27.0F;
        WidgetDrawing.spinner(graphics, 933.0F, f5 - 27.0F, 54.0F, f3 * 0.9F % 1.0F);
        UiDrawing.icon(graphics, "moon", 952.0F, f5 - 8.0F, 16.0F, i);
        float f6 = f4 + 26.0F + 54.0F + 14.0F;
        UiDrawing.measure8(graphics, UiDrawing.face16, "Подготовка к созданию мира…", 960.0F, f6 + 10.0F, 15.0F, UiDrawing.white(0.95F));
        f6 += 34.0F;
        String str = CreateWorldScreen.label234;
        String str2 = CreateWorldScreen.label236;
        float f7 = UiDrawing.width(UiDrawing.face15, str, 11.5F);
        float f8 = UiDrawing.width(UiDrawing.face15, str2, 11.5F);
        UiDrawing.text(graphics, UiDrawing.face15, str, 960.0F - (f7 + f8) / 2.0F, f6 + 7.5F, 11.5F, UiDrawing.white(0.6F));
        UiDrawing.text(graphics, UiDrawing.face15, str2, 960.0F - (f7 + f8) / 2.0F + f7, f6 + 7.5F, 11.5F, UiDrawing.white(0.4F));
        f6 += 29.0F;
        guiShapeRenderer22.render191(graphics, 820.0F, f6, 280.0F, 3.0F, 1.5F, UiDrawing.white(0.08F));
        float f9 = f3 * 0.6F % 1.0F;
        float f10 = 730.0F + 370.0F * MenuTheme.smooth(f9);
        ScreenRectangle screenRectangle = guiShapeRenderer22.resolveScreenRectangle2();
        guiShapeRenderer22.render185(graphics, 820.0F, f6 - 2.0F, 280.0F, 7.0F);
        guiShapeRenderer22.render186(graphics, f10 - 6.0F, f6 - 6.0F, 102.0F, 15.0F, 8.0F, MenuTheme.computeIndex11(i, 0.35F), 3);
        guiShapeRenderer22.render191(graphics, f10, f6, 90.0F, 3.0F, 1.5F, i);
        guiShapeRenderer22.draw40(screenRectangle);
        f6 += 17.0F;
        UiDrawing.measure8(graphics, UiDrawing.face14, "Загрузка датапаков · minecraft:vanilla", 960.0F, f6 + 6.5F, 10.0F, UiDrawing.white(0.3F));
        guiShapeRenderer22.draw41(f2);
        MenuTheme.end(graphics);
    }

    private static float interpolate8(float f) {
        return Math.max(0.0F, Math.min(1.0F, f));
    }

    private static float interpolate9(float f, float f2) {
        return MenuTheme.smooth(interpolate8((ratio550 - f) / f2));
    }

    private static float compute69(float f) {
        float obj = 2.70158F;
        float f2 = interpolate8(f) - 1.0F;
        return 1.0F + obj * f2 * f2 * f2 + 1.70158F * f2 * f2;
    }

    private static float compute71(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, float f6) {
        float obj = guiShapeRenderer22.opacity();
        guiShapeRenderer22.draw41(obj * interpolate8(f));
        float f7 = f4 + (1.0F - f4) * f;
        graphics.pose().pushMatrix();
        graphics.pose().translate((1.0F - f) * f2 + f5, (1.0F - f) * f3 + f6);
        graphics.pose().scale(f7, f7);
        graphics.pose().translate(-f5, -f6);
        return obj;
    }

    private static float compute72(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4) {
        float obj = guiShapeRenderer22.opacity();
        guiShapeRenderer22.draw41(obj * interpolate8(f));
        graphics.pose().pushMatrix();
        graphics.pose().translate(f3, f4);
        graphics.pose().scale(f2, f2);
        graphics.pose().translate(-f3, -f4);
        return obj;
    }

    private static void render86(GuiGraphicsExtractor graphics, float f) {
        graphics.pose().popMatrix();
        guiShapeRenderer22.draw41(f);
    }

    public static float[] compute70(GuiGraphicsExtractor graphics, int i, float f, float f2) {
        float obj = compute74(0);
        long l = System.nanoTime();
        if (obj == 0.0F) {
            count281 = -1;
            ratio551 = 0.0F;
        }

        if (i != count281) {
            for (int i2 = Math.max(0, count281 + 1); i2 <= i; i2++) {
                if (stampArray3[i2] == 0L) {
                    stampArray3[i2] = l;
                }
            }

            count281 = i;
        }

        Minecraft minecraft = Minecraft.getInstance();
        dim(graphics, interpolate11(), false);
        MenuTheme.Layout layout2 = MenuTheme.layout(graphics.guiWidth(), graphics.guiHeight());
        MenuTheme.begin(graphics, layout2);
        float f3 = guiShapeRenderer22.opacity();
        ratio550 = (float)(l - stamp96) / 1.0E9F;
        float f4 = (float)l / 1.0E9F;
        ServerData serverData = serverData4 != null ? serverData4 : minecraft.getCurrentServer();
        String str = serverData != null ? serverData.ip : "";
        String str2 = serverData != null && !serverData.name.isBlank() && !serverData.name.equals(I18n.get("selectServer.defaultName"))
            ? serverData.name
            : (str.isEmpty() ? "сервер" : str);
        float f5 = 680.0F;
        float f6 = 260.0F;
        float f7 = interpolate9(0.0F, 0.45F);
        float f8 = compute71(graphics, f7, 0.0F, 24.0F, 0.92F, 960.0F, 540.0F);
        UiDrawing.glass(graphics, f5, f6, 560.0F, 560.0F, 5.0F, 0xA013141B);
        guiShapeRenderer22.render191(graphics,f5,f6,4.0F,560.0F,0.0F,ru.veylance.client.gui.VeylanceMenuStyle.ACCENT);

        float f9 = f6 + 32.0F + 32.0F;
        float f10 = interpolate8((ratio550 - 0.12F) / 0.5F);
        float f11 = compute72(graphics, MenuTheme.smooth(Math.min(1.0F, f10 * 1.6F)), 0.4F + 0.6F * compute69(f10), 960.0F, f9);
        render86(graphics, f11);
        float f13 = f9 + 32.0F + 24.0F + 13.0F;
        float f14 = compute71(graphics, interpolate9(0.22F, 0.4F), 0.0F, 12.0F, 1.0F, 960.0F, f13);
        float f15 = UiDrawing.width(UiDrawing.face15, "Подключение к ", 20.0F);
        float f16 = UiDrawing.width(UiDrawing.face16, str2, 20.0F);
        UiDrawing.text(graphics, UiDrawing.face15, "Подключение к ", 960.0F - (f15 + f16) / 2.0F, f13, 20.0F, -6645086);
        UiDrawing.text(graphics, UiDrawing.face16, str2, 960.0F - (f15 + f16) / 2.0F + f15, f13, 20.0F, -723723);
        render86(graphics, f14);
        AccountManager.Account account = AccountManager.INSTANCE.active();
        String[] strings = new String[]{
            ClientSupport17.targetName() + " · ViaFabric", account == null ? "без аккаунта" : account.name() + (account.microsoft() ? " · Microsoft" : " · пиратский")
        };
        float f17 = -8.0F;

        for (String str3 : strings) {
            f17 += UiDrawing.width(UiDrawing.face18, str3, 11.0F) + 16.0F + 8.0F;
        }

        float obj6 = 960.0F - f17 / 2.0F;
        float f34 = f13 + 26.0F;

        for (int i4 = 0; i4 < strings.length; i4++) {
            String obj8 = strings[i4];
            float f18 = UiDrawing.width(UiDrawing.face18, obj8, 11.0F) + 16.0F;
            float f19 = compute71(graphics, interpolate9(0.3F + i4 * 0.07F, 0.35F), 0.0F, 8.0F, 0.9F, obj6 + f18 / 2.0F, f34);
            guiShapeRenderer22.render191(graphics, obj6, f34 - 10.0F, f18, 20.0F, 6.0F, 352321535);
            UiDrawing.text(graphics, UiDrawing.face18, obj8, obj6 + 8.0F, f34, 11.0F, -6645086);
            render86(graphics, f19);
            obj6 += f18 + 8.0F;
        }

        String[] obj7 = new String[]{"Соединение", "Шифрование", "Авторизация", "Вход в мир"};
        String[] strings2 = new String[]{
            str.isEmpty() ? "Поиск сервера" : str,
            "Обмен ключами сессии",
            account == null ? "Без проверки сессии" : (account.microsoft() ? "Сессия Microsoft · " : "Пиратский вход · ") + account.name(),
            "Загрузка мира с сервера"
        };
        float f35 = 1.0F - (float)Math.exp(-(l - stampArray3[Math.min(3, i)]) / 1.0E9 * 0.8);
        float f36 = Math.min(0.98F, (i + 0.85F * f35) / obj7.length);
        ratio551 = MenuTheme.approach(ratio551, f36, obj, 6.0F);
        float f20 = f5 + 32.0F;
        float f21 = 496.0F;
        float f22 = f34 + 34.0F;
        float f23 = interpolate9(0.4F, 0.5F);
        float f24 = compute71(graphics, interpolate9(0.4F, 0.3F), 0.0F, 6.0F, 1.0F, 960.0F, f22);
        UiDrawing.text(graphics, UiDrawing.face16, obj7[Math.min(3, i)], f20, f22, 12.5F, -723723);
        UiDrawing.measure10(graphics, UiDrawing.face18, Math.round(ratio551 * 100.0F) + "%", f20 + f21, f22, 12.5F, -6645086);
        guiShapeRenderer22.render191(graphics, f20, f22 + 14.0F, Math.max(4.0F, f21 * f23), 4.0F, 2.0F, 452984831);
        guiShapeRenderer22.render191(graphics, f20, f22 + 14.0F, Math.max(4.0F, f21 * ratio551 * f23), 4.0F, 1.0F, ru.veylance.client.gui.VeylanceMenuStyle.ACCENT);
        render86(graphics, f24);
        float f25 = f22 + 14.0F + 4.0F + 24.0F;
        float f26 = compute71(graphics, interpolate9(0.44F, 0.35F), 0.0F, 10.0F, 0.98F, 960.0F, f25 + 112.0F);
        guiShapeRenderer22.render191(graphics, f20, f25, f21, 56.0F * obj7.length, 0.0F, 0x08FFFFFF);

        render86(graphics, f26);

        for (int i3 = 0; i3 < obj7.length; i3++) {
            float obj2 = f25 + i3 * 56.0F;
            float f27 = obj2 + 28.0F;
            float f28 = compute71(graphics, interpolate9(0.5F + i3 * 0.07F, 0.4F), -18.0F, 0.0F, 1.0F, f20, f27);
            if (i3 < obj7.length - 1) {
                guiShapeRenderer22.render191(graphics, f20 + 1.0F, obj2 + 56.0F - 1.0F, f21 - 2.0F, 1.0F, 0.0F, 268435455);
            }

            float obj3 = interpolate10(i3, i > i3 ? 1.0F : 0.0F);
            float f29 = interpolate10(i3 + 10, i == i3 ? 1.0F : 0.0F);
            float f30 = f20 + 16.0F;
            if (obj3 > 0.01F) {
                float obj4 = 1.0F + 0.35F * (float)Math.sin(Math.PI * obj3) * (obj3 < 0.999F ? 1 : 0);
                float f31 = 18.0F * obj4;
                UiDrawing.icon(graphics, "check", f30 + 11.0F - f31 / 2.0F, f27 - f31 / 2.0F, f31, MenuTheme.computeIndex11(-11870592, obj3));
            }

            if (f29 > 0.01F) {
                float obj10 = guiShapeRenderer22.opacity();
                guiShapeRenderer22.draw41(obj10 * f29);
                WidgetDrawing.spinner(graphics, f30 + 2.0F, f27 - 9.0F, 18.0F, f4 * 1.2F % 1.0F);
                guiShapeRenderer22.draw41(obj10);
            }

            if (obj3 < 0.5F && f29 < 0.5F) {
                guiShapeRenderer22.outline(graphics, f30 + 2.0F, f27 - 9.0F, 18.0F, 18.0F, 9.0F, 620756991, 1.5F);
            }

            boolean obj11 = i < i3;
            UiDrawing.text(graphics, UiDrawing.face16, obj7[i3], f30 + 34.0F, f27 - 8.0F, 13.0F, obj11 ? -6645086 : -723723);
            UiDrawing.text(
                graphics,
                UiDrawing.face15,
                UiDrawing.resolveLabel5(UiDrawing.face15, strings2[i3], 11.5F, f21 - 34.0F - 16.0F - 80.0F),
                f30 + 34.0F,
                f27 + 9.0F,
                11.5F,
                -10592666
            );
            long l2 = stampArray3[i3];
            if (l2 != 0L) {
                long obj5 = i > i3 && stampArray3[i3 + 1] != 0L ? stampArray3[i3 + 1] : l;
                String str4 = String.format(Locale.ROOT, "%.2f s", (obj5 - l2) / 1.0E9);
                UiDrawing.measure10(graphics, UiDrawing.face18, str4, f20 + f21 - 16.0F, f27, 11.0F, i == i3 ? -6645086 : -10592666);
            }

            render86(graphics, f28);
        }

        float obj9 = layout2.x(f);
        float f37 = layout2.y(f2);
        float f38 = UiDrawing.width(UiDrawing.face16, "Отмена", 12.5F) + 32.0F;
        float f39 = 20.0F + UiDrawing.width(UiDrawing.face15, "Скопировать IP", 12.5F) + 32.0F;
        float f40 = f25 + 56.0F * obj7.length + 24.0F;
        float f41 = 960.0F - (f38 + 10.0F + f39) / 2.0F;
        float f42 = compute71(graphics, interpolate9(0.82F, 0.4F), 0.0F, 10.0F, 0.96F, 960.0F, f40 + 17.0F);
        boolean flag = obj9 >= f41 && obj9 < f41 + f38 && f37 >= f40 && f37 < f40 + 34.0F;
        guiShapeRenderer22.render191(graphics, f41, f40, f38, 34.0F, 9.0F, flag ? 620756991 : 268435455);
        guiShapeRenderer22.outline(graphics, f41, f40, f38, 34.0F, 9.0F, 352321535, 1.0F);
        UiDrawing.measure8(graphics, UiDrawing.face16, "Отмена", f41 + f38 / 2.0F, f40 + 17.0F, 12.5F, -723723);
        float f32 = f41 + f38 + 10.0F;
        boolean flag2 = obj9 >= f32 && obj9 < f32 + f39 && f37 >= f40 && f37 < f40 + 34.0F;
        guiShapeRenderer22.render191(graphics, f32, f40, f39, 34.0F, 9.0F, flag2 ? 620756991 : 268435455);
        guiShapeRenderer22.outline(graphics, f32, f40, f39, 34.0F, 9.0F, 352321535, 1.0F);
        UiDrawing.icon(graphics, "copy", f32 + 16.0F, f40 + 17.0F - 6.5F, 13.0F, flag2 ? -723723 : -6645086);
        UiDrawing.text(graphics, UiDrawing.face15, "Скопировать IP", f32 + 36.0F, f40 + 17.0F, 12.5F, flag2 ? -723723 : -6645086);
        render86(graphics, f42);
        render86(graphics, f8);
        guiShapeRenderer22.draw41(f3);
        MenuTheme.end(graphics);
        float f33 = layout2.scale();
        return new float[]{
            layout2.left() + f41 * f33,
            layout2.top() + f40 * f33,
            f38 * f33,
            34.0F * f33,
            layout2.left() + f32 * f33,
            layout2.top() + f40 * f33,
            f39 * f33,
            34.0F * f33
        };
    }

    private static Identifier icon(ServerData serverData) {
        if (serverData != null && serverData.getIconBytes() != null) {
            byte[] iconBytes = serverData.getIconBytes();
            if (Arrays.equals(iconBytes, rawByteArray)) {
                return resourceId6;
            }

            TextureManager textureManager = Minecraft.getInstance().getTextureManager();

            try {
                NativeImage obj = NativeImage.read(iconBytes);
                if (obj.getWidth() > 0 && obj.getHeight() > 0 && obj.getWidth() <= 512 && obj.getHeight() <= 512) {
                    Identifier obj2 = Identifier.fromNamespaceAndPath("veylance", "status/favicon_" + count282++);
                    textureManager.register(obj2, new DynamicTexture(((Supplier)(() -> UiComponent2.readINSTANCE2())), obj));
                    if (resourceId6 != null) {
                        textureManager.release(resourceId6);
                    }

                    resourceId6 = obj2;
                    rawByteArray = iconBytes;
                    return obj2;
                } else {
                    obj.close();
                    return null;
                }
            } catch (Throwable failure) {
                rawByteArray = iconBytes;
                resourceId6 = null;
                return null;
            }
        } else {
            return null;
        }

    }

    public static void serverBadge(GuiGraphicsExtractor graphics, ServerData serverData, float f, float f2, float f3) {
        Identifier obj = icon(serverData);
        float f4 = f3 / 4.0F;
        if (obj != null) {
            guiShapeRenderer22.render190(graphics, obj, f - f3 / 2.0F, f2 - f3 / 2.0F, f3, f3, f4, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
        } else {
            guiShapeRenderer22.render191(graphics, f - f3 / 2.0F, f2 - f3 / 2.0F, f3, f3, f4, ru.veylance.client.gui.VeylanceMenuStyle.ACCENT);
            guiShapeRenderer22.render186(graphics, f - f3 / 2.0F, f2 - f3 / 2.0F, f3, f3, f4, UiDrawing.white(0.25F), 1);
            UiDrawing.measure8(graphics, UiDrawing.face17, formatText8(ClientSessionStats.name(serverData)), f, f2, f3 * 0.34F, -1);
        }
    }

    private static float interpolate10(int i, float f) {
        ratioArray36[i] = MenuTheme.approach(ratioArray36[i], f, ratio549, 9.0F);
        return ratioArray36[i];
    }

    private static String formatText8(String str) {
        StringBuilder stringBuilder = new StringBuilder();

        for (String str2 : str.strip().split("[\\s_\\-.]+")) {
            if (!str2.isEmpty() && stringBuilder.length() < 2) {
                stringBuilder.appendCodePoint(Character.toUpperCase(str2.codePointAt(0)));
            }
        }

        if (stringBuilder.length() == 1 && str.strip().length() > 1) {
            stringBuilder.appendCodePoint(Character.toUpperCase(str.strip().codePointAt(1)));
        }

        return stringBuilder.isEmpty() ? "?" : stringBuilder.toString();
    }

    private static String lmb_icon_0() {
        return "Veylance server icon";
    }

    public static String readINSTANCE2() {
        return lmb_icon_0();
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer22 = instance;
        String[] strings = new String[]{
            "Совет: Right Shift открывает меню модулей",
            "Совет: темы и шрифты — во вкладке «Темы»",
            "Совет: «.help» в чате покажет все команды",
            "Совет: конфиг можно залить в облако и поделиться кодом",
            "Совет: в IRC можно писать всем, кто сейчас в Veylance"
        };
        labelArray35 = strings;
        long[] longs = new long[5];
        stampArray3 = longs;
        float[] floats = new float[20];
        ratioArray36 = floats;
    }
}

