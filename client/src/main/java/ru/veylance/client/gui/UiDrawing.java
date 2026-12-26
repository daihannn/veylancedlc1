package ru.veylance.client.gui;
import ru.veylance.client.util.BaseDataset;
import ru.veylance.client.module.misc.BaseFinderModule;
import ru.veylance.client.util.ContainerItemIcons;
import ru.veylance.client.module.combat.killaura.CustomRotationSettings;
import ru.veylance.client.util.ThemeManager;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.IntUnaryOperator;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;

public final class UiDrawing {
    public static final GuiShapeRenderer guiShapeRenderer20;
    public static final FontRenderer fontRenderer4;
    public static FontRenderer.Face face14;
    public static FontRenderer.Face face15;
    public static FontRenderer.Face face16;
    public static FontRenderer.Face face17;
    public static FontRenderer.Face face18;
    public static FontRenderer.Face face19;
    public static FontRenderer.Face face20;
    public static final int count146 = -955577068;
    public static final int count147 = -1727329004;
    public static final int count148 = 184549375;
    public static final int count149 = 234881023;
    public static final int count150 = 318767103;
    public static final int count151 = 268435455;
    public static final int count152 = -99346398;
    public static final int count153 = 352321535;
    public static final int count154 = -39296;
    public static final int count155 = -9508952;
    public static final int count156 = -11413;
    public static final int count157 = -16052972;
    private static final float ratio214 = 0.7F;
    public static boolean enabled49;
    private static int count158 = -1;
    private static int count159 = -1;
    private static int count160;
    private static int count161;
    private static int count162 = -1;
    private static int count163 = -1;
    private static long stamp25;
    private static long stamp26;
    private static float ratio215;
    private static FontRenderer.Face[] faceArray;
    private static FontRenderer.Face[] faceArray2;
    public static final int[] countArray5;
    public static final int[] countArray6;
    public static float ratio216 = 1.0F;
    public static float ratio217 = 1.0F;
    private static final Map table18;
    private static final Map table19;

    public static void draw5() {
        draw5(ThemeManager.INSTANCE.font());
    }

    public static void draw5(int font) {
        FontRenderer.Face[] obj = faces(font);
        face14 = obj[0];
        face15 = obj[1];
        face16 = obj[2];
        face17 = face16;
    }

    public static FontRenderer.Face[] faces(int i) {
        return switch (i) {
            case 1 -> new FontRenderer.Face[]{FontRenderer.Face.SF_REGULAR, FontRenderer.Face.SF_MEDIUM, FontRenderer.Face.SF_BOLD};
            case 2 -> new FontRenderer.Face[]{FontRenderer.Face.SUISSE_REGULAR, FontRenderer.Face.SUISSE_MEDIUM, FontRenderer.Face.SUISSE_SEMIBOLD};
            case 3 -> {
                String obj = ThemeManager.INSTANCE.customFont();
                CustomFontAtlasCache.requestFamilyAtlas(obj);
                yield CustomFontAtlasCache.ready(obj)
                    ? new FontRenderer.Face[]{FontRenderer.Face.CUSTOM_REGULAR, FontRenderer.Face.CUSTOM_MEDIUM, FontRenderer.Face.CUSTOM_SEMIBOLD}
                    : new FontRenderer.Face[]{FontRenderer.Face.GEIST_REGULAR, FontRenderer.Face.GEIST_MEDIUM, FontRenderer.Face.GEIST_SEMIBOLD};
            }
            default -> new FontRenderer.Face[]{FontRenderer.Face.GEIST_REGULAR, FontRenderer.Face.GEIST_MEDIUM, FontRenderer.Face.GEIST_SEMIBOLD};
        };
    }

    private UiDrawing() {
    }

    private static boolean check21() {
        return enabled49 && ThemeManager.INSTANCE.light();
    }

    public static int computeIndex31() {
        return !enabled49 ? 16777215 : computeIndex39(((IntUnaryOperator)((_p0) -> UiDrawing.readValue1052(_p0)))) & 16777215;
    }

    private static int computeIndex32(int i) {
        return switch (i) {
            case 0 -> -854792;
            case 1 -> -15657698;
            case 2 -> -723206;
            default -> -1;
            case 4 -> -1776409;
            case 5 -> -15066598;
        };
    }

    public static void process40(float f) {
        ThemeManager instance = ThemeManager.INSTANCE;
        long l = System.nanoTime();
        if (count159 < 0) {
            count158 = count159 = instance.preset();
            count160 = count161 = instance.accent();
            count162 = count163 = instance.font();
        }

        if (instance.preset() != count159 || instance.accent() != count161) {
            count158 = interpolate4() < 0.5F ? count158 : count159;
            count160 = interpolate4() < 0.5F ? count160 : count161;
            count159 = instance.preset();
            count161 = instance.accent();
            stamp25 = l;
        }

        FontRenderer.Face[] obj = faces(instance.font());
        if (faceArray2 == null) {
            faceArray2 = obj;
        }

        if (!Arrays.equals(obj, faceArray2)) {
            faceArray = faceArray2;
            faceArray2 = obj;
            stamp26 = l;
        }

        ratio215 = ratio215 < 0.0F ? instance.round() : approach(ratio215, instance.round(), f, 12.0F);
    }

    private static boolean check17() {
        return ThemeManager.INSTANCE.animations();
    }

    private static float interpolate4() {
        return !check17() ? 1.0F : smooth(Math.min(1.0F, (float)(System.nanoTime() - stamp25) / 3.5E8F));
    }

    public static float fontT() {
        return !check17() ? 1.0F : smooth(Math.min(1.0F, (float)(System.nanoTime() - stamp26) / 3.0E8F));
    }

    private static int computeIndex39(IntUnaryOperator intUnaryOperator) {
        int obj = intUnaryOperator.applyAsInt(preset());
        float f = interpolate4();
        return !(f >= 1.0F) && count158 >= 0 && count158 != preset() ? computeIndex35(intUnaryOperator.applyAsInt(count158), obj, f) : obj;
    }

    private static int computeIndex35(int i, int i2, float f) {
        int obj = 0;

        for (int i3 = 0; i3 <= 24; i3 += 8) {
            int obj2 = i >>> i3 & 0xFF;
            int i4 = i2 >>> i3 & 0xFF;
            obj |= (Math.round(obj2 + (i4 - obj2) * f) & 0xFF) << i3;
        }

        return obj;
    }

    public static int computeIndex16() {
        int obj = computeIndex15(preset(), ThemeManager.INSTANCE.accent());
        float f = interpolate4();
        return !(f >= 1.0F) && count158 >= 0 ? computeIndex35(0xFF000000 | computeIndex15(count158, count160), 0xFF000000 | obj, f) & 16777215 : obj;
    }

    public static int computeIndex26(int i) {
        return switch (i) {
            case 1 -> 4937192;
            case 2 -> 9212927;
            default -> 8686591;
        };
    }

    private static boolean check19() {
        ThemeManager instance = ThemeManager.INSTANCE;
        return instance.accent() == 0 && instance.preset() > 2;
    }

    private static int computeIndex15(int i, int i2) {
        if (i2 == 0) {
            return i <= 2 ? computeIndex26(i) : computeIndex32(i) & 16777215;
        } else {
            return i2 == 5 ? ThemeManager.INSTANCE.customAccent() : (i != 1 && i != 5 ? countArray5 : countArray6)[Math.max(0, Math.min(4, i2))];
        }
    }

    public static int accent() {
        if (ThemeManager.INSTANCE.preset()==6) return 0xFFFFB4CF;
        return enabled49 ? 0xFF000000 | computeIndex16() : MenuTheme.accent();
    }

    public static int accent(float f) {
        return MenuTheme.computeIndex11(accent(), f);
    }

    public static int second() {
        return enabled49 ? 0xFF000000 | computeIndex31() : MenuTheme.second();
    }

    public static int second(float f) {
        return MenuTheme.computeIndex11(second(), f);
    }

    public static int computeIndex30(float f) {
        return enabled49 ? mix(accent(), -7697776, 0.18F * Math.max(0.0F, Math.min(1.0F, f))) : MenuTheme.computeIndex12(f);
    }

    public static int white(float f) {
        return MenuTheme.computeIndex11(enabled49 ? computeIndex31() : 16777215, f);
    }

    public static boolean check18() {
        int obj = accent();
        return (0.299F * (obj >> 16 & 0xFF) + 0.587F * (obj >> 8 & 0xFF) + 0.114F * (obj & 0xFF)) / 255.0F > 0.68F;
    }

    public static int computeIndex36() {
        if (check18()) {
            return -15658216;
        } else {
            return enabled49 ? (check19() && !check21() ? 0xFF000000 | computeIndex50() : -1) : -16052972;
        }
    }

    public static int computeIndex29() {
        return enabled49 ? 0xFF000000 | computeIndex31() : -9508952;
    }

    public static int computeIndex49() {
        return enabled49 ? MenuTheme.computeIndex11(computeIndex31(), 0.7F) : -11413;
    }

    public static int computeIndex25() {
        return enabled49 ? 0xFF000000 | computeIndex31() : -39296;
    }

    public static int computeIndex37() {
        if (!enabled49) {
            return -99346398;
        }

        int obj = preset() == 2 ? 230 : 250;
        return obj << 24 | computeIndex50();
    }

    public static int computeIndex38() {
        return enabled49 ? white(0.08F) : 352321535;
    }

    private static int mode() {
        return ThemeManager.INSTANCE.mode();
    }

    private static int preset() {
        return ThemeManager.INSTANCE.preset();
    }

    public static int computeIndex50() {
        return computeIndex39(((IntUnaryOperator)((_p0) -> UiDrawing.readValue1053(_p0))));
    }

    private static int computeIndex51(int i) {
        return switch (i) {
            case 1 -> 16316924;
            case 2 -> 3356224;
            case 3 -> 0;
            case 4 -> 1842207;
            case 5 -> 15921903;
            default -> 987415;
        };
    }

    public static float compute15() {
        return round() + 6.0F;
    }

    public static float compute14() {
        return Math.max(0.0F, round() - 2.0F);
    }

    public static float r(float f) {
        return Math.max(0.0F, f * round() / 14.0F);
    }

    private static float round() {
        return ratio215 < 0.0F ? ThemeManager.INSTANCE.round() : ratio215;
    }

    public static int computeIndex47() {
        return computeIndex39(((IntUnaryOperator)((_p0) -> UiDrawing.readValue1054(_p0))));
    }

    private static int computeIndex48(int i) {
        return switch (i) {
            case 0 -> -854792;
            case 1 -> -15657698;
            case 2 -> -723206;
            default -> -723723;
            case 4 -> -1776409;
            case 5 -> -15066598;
        };
    }

    public static int computeIndex43() {
        return computeIndex39(((IntUnaryOperator)((_p0) -> UiDrawing.readValue1055(_p0))));
    }

    private static int computeIndex44(int i) {
        return switch (i) {
            case 0 -> -6643020;
            case 1 -> -11709082;
            case 2 -> -5853505;
            default -> -7631982;
            case 4 -> -6645086;
            case 5 -> -9737370;
        };
    }

    public static int mute() {
        return computeIndex39(((IntUnaryOperator)((_p0) -> UiDrawing.readValue1056(_p0))));
    }

    private static int blendColor6(int i) {
        return switch (i) {
            case 0 -> -10063998;
            case 1 -> -9011310;
            case 2 -> -5393726;
            default -> -11119012;
            case 4 -> -10066323;
            case 5 -> -6052964;
        };
    }

    private static int blendColor4(int i) {
        return ratio216 >= 0.999F ? i : Math.round((i >>> 24) * (0.3F + 0.7F * Math.max(0.0F, Math.min(1.0F, ratio216)))) << 24 | i & 16777215;
    }

    public static int computeIndex17() {
        return blendColor4(computeIndex39(((IntUnaryOperator)((_p0) -> UiDrawing.readValue1057(_p0)))));
    }

    private static int computeIndex21(int i) {
        return switch (i) {
            case 1 -> 168760350;
            case 2 -> 184549375;
            case 3 -> -15856114;
            case 4 -> -14474458;
            case 5 -> -526348;
            default -> 184549375;
        };
    }

    public static int computeIndex18() {
        return blendColor4(computeIndex39(((IntUnaryOperator)((_p0) -> UiDrawing.readValue1058(_p0)))));
    }

    private static int computeIndex19(int i) {
        return switch (i) {
            case 1 -> 336532510;
            case 2 -> 352321535;
            case 3 -> -15461356;
            case 4 -> -14013906;
            case 5 -> -1776417;
            default -> 352321535;
        };
    }

    public static int line() {
        return computeIndex39(((IntUnaryOperator)((_p0) -> UiDrawing.readValue1059(_p0))));
    }

    private static int computeIndex34(int i) {
        return switch (i) {
            case 0, 2 -> 268435455;
            case 1 -> 252646430;
            default -> 318767103;
            case 5 -> 335544320;
        };
    }

    public static int computeIndex41() {
        return computeIndex39(((IntUnaryOperator)((_p0) -> UiDrawing.readValue1060(_p0))));
    }

    private static int computeIndex42(int i) {
        return switch (i) {
            case 1 -> -526344;
            case 2 -> 150994943;
            case 3 -> -16448251;
            case 4 -> -14671837;
            case 5 -> -1315865;
            default -> -15790319;
        };
    }

    public static int computeIndex45() {
        return computeIndex39(((IntUnaryOperator)((_p0) -> UiDrawing.readValue1061(_p0))));
    }

    private static int computeIndex46(int i) {
        return switch (i) {
            case 0, 2 -> 452984831;
            case 1 -> 437195806;
            default -> -14013907;
            case 4 -> -12961217;
            case 5 -> -2302752;
        };
    }

    public static int computeIndex20() {
        return mode() == 1 ? 520751627 : 0;
    }

    public static int computeIndex22() {
        return blendColor4(computeIndex39(((IntUnaryOperator)((_p0) -> UiDrawing.readValue1062(_p0)))));
    }

    private static int computeIndex24(int i) {
        return switch (i) {
            case 0, 2 -> 268435455;
            case 1 -> 252646430;
            case 3 -> -15461356;
            case 4 -> -14013906;
            case 5 -> -1;
            default -> -14803423;
        };
    }

    public static int computeIndex23() {
        return mode() == 1 ? -1945499125 : 788529151;
    }

    public static int computeIndex27() {
        return blendColor4(computeIndex39(((IntUnaryOperator)((_p0) -> UiDrawing.readValue1063(_p0)))));
    }

    private static int computeIndex28(int i) {
        return switch (i) {
            case 0, 2 -> 234881023;
            case 1 -> 219091998;
            case 3 -> -15856114;
            case 4 -> -14474458;
            case 5 -> -1184278;
            default -> -15395561;
        };
    }

    public static int computeIndex33() {
        if (check18()) {
            return -15658216;
        } else {
            return check19() && mode() != 1 ? 0xFF000000 | computeIndex50() : -1;
        }
    }

    public static int blendColor5() {
        return switch (mode()) {
            case 1 -> -1;
            default -> -1929379841;
        };
    }

    public static int blendColor3(int i, float f) {
        return Math.round((i >>> 24 & 0xFF) * Math.max(0.0F, Math.min(1.0F, f))) << 24 | i & 16777215;
    }

    public static int mix(int i, int i2, float f) {
        return MenuTheme.mix(i, i2, f);
    }

    public static float approach(float f, float f2, float f3, float f4) {
        return MenuTheme.approach(f, f2, f3, f4);
    }

    public static float smooth(float f) {
        return MenuTheme.smooth(f);
    }

    public static boolean check20(float f, float f2, float f3, float f4, float f5, float f6) {
        return MenuTheme.inside(f, f2, f3, f4, f5, f6);
    }

    public static float width(FontRenderer.Face face, String str, float f) {
        return fontRenderer4.width(face, str, f * ratio217);
    }

    public static float text(GuiGraphicsExtractor graphics, FontRenderer.Face face, String str, float f, float f2, float f3, int i) {
        float obj = fontT();
        if (obj < 1.0F && faceArray != null) {
            int obj2 = face == face14 ? 0 : (face == face15 ? 1 : (face == face16 ? 2 : -1));
            if (obj2 >= 0 && faceArray[obj2] != face) {
                FontRenderer.Face obj3 = faceArray[obj2];
                float f4 = guiShapeRenderer20.opacity();
                guiShapeRenderer20.draw41(f4 * (1.0F - obj));
                MenuTheme.text(graphics, obj3, str, f, f2 + f3 * ratio217 * 0.7F * 0.5F, f3 * ratio217, i);
                guiShapeRenderer20.draw41(f4 * obj);
                MenuTheme.text(graphics, face, str, f, f2 + f3 * ratio217 * 0.7F * 0.5F, f3 * ratio217, i);
                guiShapeRenderer20.draw41(f4);
                return width(face, str, f3);
            }
        }

        MenuTheme.text(graphics, face, str, f, f2 + f3 * ratio217 * 0.7F * 0.5F, f3 * ratio217, i);
        return width(face, str, f3);
    }

    public static float measure11(GuiGraphicsExtractor graphics, String str, FontRenderer.Face face, String str2, float f, float f2, float f3, int i) {
        UiDrawing.Swap obj = (Swap)(table18.computeIfAbsent(str, makeFunction4(str2)));
        long l = System.nanoTime();
        float f4 = width(face, str2, f3);
        if (obj.ratio212 < 0.0F) {
            obj.ratio212 = f4;
        }

        if (!obj.label159.equals(str2)) {
            obj.label160 = obj.label159;
            obj.ratio211 = obj.ratio212;
            obj.label159 = str2;
            obj.stamp23 = l;
        }

        float obj2 = !check17() ? 1.0F : Math.min(1.0F, (float)(l - obj.stamp23) / 4.2E8F);
        obj.ratio212 = !obj.label160.isEmpty() && !(obj2 >= 1.0F) ? obj.ratio211 + (f4 - obj.ratio211) * smooth(obj2) : f4;
        if (!(obj2 >= 1.0F) && !obj.label160.isEmpty()) {
            float obj3 = guiShapeRenderer20.opacity();
            render43(graphics, face, obj.label160, f, f2, f3, i, obj2, obj3, false);
            render43(graphics, face, str2, f, f2, f3, i, obj2, obj3, true);
            guiShapeRenderer20.draw41(obj3);
            return obj.ratio212;
        } else {
            text(graphics, face, str2, f, f2, f3, i);
            return obj.ratio212;
        }
    }

    public static float compute16(GuiGraphicsExtractor graphics, String str, FontRenderer.Face face, String str2, float f, float f2, float f3, int i) {
        UiDrawing.Typed obj = (UiDrawing.Typed)table19.get(str);
        long l = System.nanoTime();
        if (obj == null) {
            obj = new UiDrawing.Typed();
            obj.label162 = str2;
            obj.stampArray2 = new long[str2.length()];
            table19.put(str, obj);
        }

        if (!obj.label162.equals(str2)) {
            int obj2 = 0;
            int i2 = Math.min(obj.label162.length(), str2.length());

            while (obj2 < i2 && obj.label162.charAt(obj2) == str2.charAt(obj2)) {
                obj2++;
            }

            long[] obj3 = new long[str2.length()];

            for (int i3 = 0; i3 < str2.length(); i3++) {
                obj3[i3] = i3 < obj2 && i3 < obj.stampArray2.length ? obj.stampArray2[i3] : l + (i3 - obj2) * 28000000L;
            }

            if (obj.label162.length() > obj2) {
                obj.label163 = obj.label162.substring(obj2);
                obj.ratio213 = width(face, obj.label162.substring(0, obj2), f3);
                obj.stamp24 = l;
            }

            obj.label162 = str2;
            obj.stampArray2 = obj3;
        }

        float obj5 = guiShapeRenderer20.opacity();
        float f6 = f;
        boolean flag = check17();
        float f7 = flag ? (float)(l - obj.stamp24) / 2.0E8F : 1.0F;
        if (!obj.label163.isEmpty() && f7 < 1.0F) {
            guiShapeRenderer20.draw41(obj5 * (1.0F - f7) * 0.8F);
            text(graphics, face, obj.label163, f + obj.ratio213, f2 - f3 * 0.3F * f7, f3, i);
        } else {
            obj.label163 = "";
        }

        for (int i4 = 0; i4 < str2.length(); i4++) {
            String obj4 = String.valueOf(str2.charAt(i4));
            float f4 = flag && obj.stampArray2[i4] != 0L ? Math.max(0.0F, Math.min(1.0F, (float)(l - obj.stampArray2[i4]) / 2.4E8F)) : 1.0F;
            float f5 = 1.0F - (1.0F - f4) * (1.0F - f4) * (1.0F - f4);
            if (f5 > 0.01F) {
                guiShapeRenderer20.draw41(obj5 * f5);
                text(graphics, face, obj4, f6, f2 + f3 * 0.4F * (1.0F - f5), f3, i);
            }

            f6 += width(face, obj4, f3);
        }

        guiShapeRenderer20.draw41(obj5);
        return f6 - f;
    }

    private static void render43(
        GuiGraphicsExtractor graphics, FontRenderer.Face face, String str, float f, float f2, float f3, int i, float f4, float f5, boolean flag
    ) {
        int obj = Math.max(1, str.length());
        float f6 = f;

        for (int i2 = 0; i2 < str.length(); i2++) {
            String obj2 = String.valueOf(str.charAt(i2));
            float f7 = width(face, obj2, f3);
            float f8 = 0.4F * i2 / obj;
            float f9 = smooth(Math.max(0.0F, Math.min(1.0F, (f4 * (flag ? 1.15F : 1.6F) - f8 - (flag ? 0.12F : 0.0F)) / 0.6F)));
            float f10 = flag ? f9 : 1.0F - f9;
            if (f10 > 0.01F) {
                guiShapeRenderer20.draw41(f5 * f10);
                float f11 = flag ? f3 * 0.45F * (1.0F - f9) : -f3 * 0.45F * f9;
                text(graphics, face, obj2, f6, f2 + f11, f3, i);
            }

            f6 += f7;
        }
    }

    public static float measure10(GuiGraphicsExtractor graphics, FontRenderer.Face face, String str, float f, float f2, float f3, int i) {
        float obj = width(face, str, f3);
        text(graphics, face, str, f - obj, f2, f3, i);
        return obj;
    }

    public static float measure8(GuiGraphicsExtractor graphics, FontRenderer.Face face, String str, float f, float f2, float f3, int i) {
        float obj = width(face, str, f3);
        text(graphics, face, str, f - obj * 0.5F, f2, f3, i);
        return obj;
    }

    public static float measure9(GuiGraphicsExtractor graphics, FontRenderer.Face face, String str, float f, float f2, float f3, int i, float f4) {
        float obj = width(face, str, f3);
        if (!(obj <= f4) && !(f4 <= 8.0F)) {
            float obj2 = obj - f4 + 4.0F;
            double d = obj2 / 28.0;
            double d2 = 2.0 * (d + 1.4);
            double d3 = (System.nanoTime() / 1.0E9 + (str.hashCode() & 0xFF) * 0.05) % d2;
            double d4 = d3 < 1.4
                ? 0.0
                : (d3 < 1.4 + d ? (d3 - 1.4) / d : (d3 < 2.8 + d ? 1.0 : 1.0 - (d3 - 2.8 - d) / d));
            float f5 = (float)(d4 * d4 * (3.0 - 2.0 * d4));
            ScreenRectangle screenRectangle = guiShapeRenderer20.resolveScreenRectangle2();
            guiShapeRenderer20.render185(graphics, f, f2 - f3, f4, f3 * 2.0F);
            text(graphics, face, str, f - obj2 * f5, f2, f3, i);
            guiShapeRenderer20.draw40(screenRectangle);
            return f4;
        } else {
            return text(graphics, face, obj <= f4 ? str : resolveLabel5(face, str, f3, f4), f, f2, f3, i);
        }
    }

    public static String resolveLabel5(FontRenderer.Face face, String str, float f, float f2) {
        if (width(face, str, f) <= f2) {
            return str;
        }

        String obj = str;

        while (!obj.isEmpty() && width(face, obj + "…", f) > f2) {
            obj = obj.substring(0, obj.length() - 1);
        }

        return obj + "…";
    }

    public static void icon(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, int i) {
        guiShapeRenderer20.icon(graphics, "nx-" + str, f, f2, f3, i);
    }

    public static void render37(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, int i) {
        icon(graphics, str, f - f3 * 0.5F, f2 - f3 * 0.5F, f3, i);
    }

    public static void fill(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, int i) {
        guiShapeRenderer20.render191(graphics, f, f2, f3, f4, 0.0F, i);
    }

    public static void render42(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, int i) {
        guiShapeRenderer20.render191(graphics, f, f2, f3, f4, f5, i);
    }

    public static void render40(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, int i, int i2) {
        guiShapeRenderer20.render191(graphics, f, f2, f3, f4, f5, i);
        if (i2 >>> 24 != 0) {
            guiShapeRenderer20.outline(graphics, f, f2, f3, f4, f5, i2, 1.0F);
        }
    }

    public static void glass(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, int i) {
        MenuTheme.frostedGlass(graphics, f, f2, f3, f4, f5, i, -1, false);
    }

    public static void render38(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5) {
        if (!(f5 <= 0.01F)) {
            if (ThemeManager.INSTANCE.glow()) {
                guiShapeRenderer20.render186(graphics, f - 6.0F, f2 - 6.0F, f3 + 12.0F, f4 + 12.0F, 6.0F, accent(0.55F * f5), 3);
            }

            guiShapeRenderer20.render191(graphics, f, f2, f3, f4, Math.min(f3, f4) * 0.5F, accent(f5));
        }
    }

    public static float chip(GuiGraphicsExtractor graphics, float f, float f2, float f3, String str, String str2, float f4, float f5, float f6) {
        float obj = str == null ? 0.0F : 13.0F;
        float f7 = f5 > 0.0F ? f5 : 12.0F + obj + width(face15, str2, 9.5F);
        int i = mix(mix(white(0.06F), second(0.1F), f6), accent(0.16F), f4);
        guiShapeRenderer20.render191(graphics, f, f2, f7, f3, 4.0F, i);
        int i2 = mix(white(0.6F), accent(), f4);
        float f8 = obj + width(face15, str2, 9.5F);
        float f9 = f + (f7 - f8) * 0.5F;
        if (str != null) {
            icon(graphics, str, f9, f2 + (f3 - 9.0F) * 0.5F, 9.0F, i2);
        }

        text(graphics, face15, str2, f9 + obj, f2 + f3 * 0.5F, 9.5F, i2);
        return f7;
    }

    public static float interpolate3(
        GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, String str2, String str3, float f4, float f5, float f6
    ) {
        UiDrawing.Swap obj = (Swap)(table18.computeIfAbsent(str, makeFunction5(str3)));
        long l = System.nanoTime();
        if (!obj.label159.equals(str3)) {
            obj.label160 = obj.label159;
            obj.label159 = str3;
            obj.stamp23 = l;
        }

        float obj2 = smooth(Math.min(1.0F, (float)(l - obj.stamp23) / 2.6E8F));
        float f7 = str2 == null ? 0.0F : 13.0F;
        float f8 = obj.label160.isEmpty() ? width(face15, str3, 9.5F) : width(face15, obj.label160, 9.5F);
        float f9 = f7 + f8 + (width(face15, str3, 9.5F) - f8) * obj2;
        float f10 = f + (f5 - f9) * 0.5F;
        guiShapeRenderer20.render191(graphics, f, f2, f5, f3, 4.0F, mix(mix(white(0.06F), second(0.1F), f6), accent(0.16F), f4));
        int i = mix(white(0.6F), accent(), f4);
        if (str2 != null) {
            icon(graphics, str2, f10, f2 + (f3 - 9.0F) * 0.5F, 9.0F, i);
        }

        ScreenRectangle obj3 = guiShapeRenderer20.resolveScreenRectangle2();
        guiShapeRenderer20.render185(graphics, f, f2, f5, f3);
        measure11(graphics, str + ".t", face15, str3, f10 + f7, f2 + f3 * 0.5F, 9.5F, i);
        guiShapeRenderer20.draw40(obj3);
        return f5;
    }

    public static void toggle(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, float f6) {
        float obj = smooth(f5);
        float f7 = f4 - 4.0F;
        if (enabled49) {
            guiShapeRenderer20.render191(graphics, f, f2, f3, f4, f4 * 0.5F, mix(mix(computeIndex45(), white(0.3F), 0.25F * f6), accent(), obj));
            guiShapeRenderer20.render191(graphics, f + 2.0F + (f3 - f7 - 4.0F) * obj, f2 + 2.0F, f7, f7, f7 * 0.5F, mix(blendColor5(), computeIndex33(), obj));
        } else {
            guiShapeRenderer20.render191(graphics, f, f2, f3, f4, f4 * 0.5F, mix(mix(white(0.12F), second(0.45F), f6), accent(), obj));
            guiShapeRenderer20.render191(graphics, f + 2.0F + (f3 - f7 - 4.0F) * obj, f2 + 2.0F, f7, f7, f7 * 0.5F, mix(white(0.7F), check18() ? -15658216 : -1, obj));
        }
    }

    public static void slider(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        float obj = Math.max(0.0F, Math.min(1.0F, f4));
        if (enabled49) {
            guiShapeRenderer20.render191(graphics, f, f2 - f6 * 0.5F, f3, f6, f6 * 0.5F, computeIndex45());
            guiShapeRenderer20.render191(graphics, f, f2 - f6 * 0.5F, Math.max(f6, f3 * obj), f6, f6 * 0.5F, accent());
            render39(graphics, f + f3 * obj, f2, Math.max(f7, 12.0F) + 1.5F * f5);
        } else {
            guiShapeRenderer20.render191(graphics, f, f2 - f6 * 0.5F, f3, f6, f6 * 0.5F, white(0.1F));
            if (ThemeManager.INSTANCE.gradient()) {
                guiShapeRenderer20.render186(graphics, f, f2 - f6 * 0.5F, Math.max(f6, f3 * obj), f6, f6 * 0.5F, accent(), 0);
            } else {
                guiShapeRenderer20.render191(graphics, f, f2 - f6 * 0.5F, Math.max(f6, f3 * obj), f6, f6 * 0.5F, accent());
            }

            float obj2 = f7 + 2.0F * f5;
            guiShapeRenderer20.render191(graphics, f + f3 * obj - obj2 * 0.5F, f2 - obj2 * 0.5F, obj2, obj2, obj2 * 0.5F, enabled49 ? accent() : -1);
        }
    }

    public static void render39(GuiGraphicsExtractor graphics, float f, float f2, float f3) {
        guiShapeRenderer20.render191(graphics, f - f3 * 0.5F, f2 - f3 * 0.5F, f3, f3, f3 * 0.5F, accent());
        guiShapeRenderer20.render191(graphics, f - f3 * 0.5F + 3.0F, f2 - f3 * 0.5F + 3.0F, f3 - 6.0F, f3 - 6.0F, (f3 - 6.0F) * 0.5F, check18() ? -15658216 : -1);
    }

    public static void render36(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4) {
        float obj = smooth(f4);
        guiShapeRenderer20.render191(graphics, f, f2, f3, f3, 3.0F, mix(white(0.06F), accent(), obj));
        if (obj < 0.99F) {
            guiShapeRenderer20.outline(graphics, f, f2, f3, f3, 3.0F, white(0.12F * (1.0F - obj)), 1.0F);
        }

        if (obj > 0.01F) {
            render37(graphics, "check", f + f3 * 0.5F, f2 + f3 * 0.5F, f3 * 0.75F, MenuTheme.computeIndex11(computeIndex36(), obj));
        }
    }

    public static float measure6(
        GuiGraphicsExtractor graphics, float f, float f2, float f3, String str, String str2, int i, float f4, float f5, float f6
    ) {
        float obj = str == null ? 0.0F : 20.0F;
        float f7 = width(i == 1 ? face16 : face15, str2, f6);
        float f8 = f4 > 0.0F ? f4 : 28.0F + obj + f7;
        int i2;
        int i3;
        switch (i) {
            case 1:
                i2 = computeIndex30(f5);
                i3 = computeIndex36();
                break;
            case 2:
                i2 = mix(MenuTheme.computeIndex11(computeIndex25(), 0.1F), MenuTheme.computeIndex11(computeIndex25(), 0.18F), f5);
                i3 = MenuTheme.computeIndex11(computeIndex25(), 0.88F);
                break;
            default:
                i2 = mix(white(0.07F), white(0.12F), f5);
                i3 = white(0.88F);
        }

        guiShapeRenderer20.render191(graphics, f, f2, f8, f3, 8.0F, i2);
        if (i != 1) {
            guiShapeRenderer20.outline(graphics, f, f2, f8, f3, 8.0F, white(0.07F), 1.0F);
        }

        float obj2 = f + (f8 - obj - f7) * 0.5F;
        if (str != null) {
            icon(graphics, str, obj2, f2 + (f3 - 13.0F) * 0.5F, 13.0F, i3);
        }

        text(graphics, i == 1 ? face16 : face15, str2, obj2 + obj, f2 + f3 * 0.5F, f6, i3);
        return f8;
    }

    public static float measure7(GuiGraphicsExtractor graphics, float f, float f2, String[] strings, float[] floats, float[] floats2, float f3) {
        float obj = 6 + (strings.length - 1) * 2;
        float[] floats3 = new float[strings.length];

        for (int i = 0; i < strings.length; i++) {
            floats3[i] = 22.0F + width(face15, strings[i], f3);
            obj += floats3[i];
        }

        guiShapeRenderer20.render191(graphics, f, f2, obj, 30.0F, 8.0F, white(0.05F));
        float f5 = f + 3.0F;

        for (int i2 = 0; i2 < strings.length; i2++) {
            float obj2 = floats[i2];
            float f4 = floats2 == null ? 0.0F : floats2[i2];
            if (obj2 > 0.01F) {
                guiShapeRenderer20.render191(graphics, f5, f2 + 3.0F, floats3[i2], 24.0F, 6.0F, accent(0.16F * obj2));
                guiShapeRenderer20.outline(graphics, f5, f2 + 3.0F, floats3[i2], 24.0F, 6.0F, accent(0.4F * obj2), 1.0F);
            } else if (f4 > 0.01F) {
                guiShapeRenderer20.render191(graphics, f5, f2 + 3.0F, floats3[i2], 24.0F, 6.0F, white(0.05F * f4));
            }

            measure8(graphics, obj2 > 0.5F ? face16 : face15, strings[i2], f5 + floats3[i2] * 0.5F, f2 + 15.0F, f3, mix(white(0.55F), accent(), obj2));
            f5 += floats3[i2] + 2.0F;
        }

        return obj;
    }

    public static void render41(GuiGraphicsExtractor graphics, float f, float f2, float f3, float[] floats, int i) {
        int obj = i < 0 ? white(0.25F) : (i < 80 ? computeIndex29() : (i < 150 ? computeIndex49() : computeIndex25()));
        int i2 = i < 0 ? 0 : (i < 80 ? 4 : (i < 150 ? 3 : (i < 300 ? 2 : 1)));

        for (int i3 = 0; i3 < floats.length; i3++) {
            int obj2 = i3 < i2 ? obj : MenuTheme.computeIndex11(obj, 0.2F);
            guiShapeRenderer20.render191(graphics, f + i3 * (f3 + 2.0F), f2 - floats[i3], f3, floats[i3], 1.0F, obj2);
        }
    }

    public static int computeIndex40(int i) {
        return i < 0 ? white(0.4F) : (i < 80 ? computeIndex29() : (i < 150 ? computeIndex49() : computeIndex25()));
    }

    private static UiDrawing.Swap lmb_chipSwap_0(String str, String str2) {
        UiDrawing.Swap swap = new UiDrawing.Swap();
        swap.label159 = str;
        return swap;
    }

    private static UiDrawing.Swap lmb_textSwap_0(String str, String str2) {
        UiDrawing.Swap swap = new UiDrawing.Swap();
        swap.label159 = str;
        return swap;
    }

    public static boolean evalCheck40(float f, float f2, float f3, float f4, boolean flag, Object obj) {
        boolean obj2 = flag;
        boolean flag2;
        if (obj2) {
            float obj3 = f3 - 2.0F;
            float f5 = f4 - 2.0F;
            float f6 = calcScalar5(obj) + 4.0F;
            flag2 = check20(f, f2, obj3, f5, f6, 24.0F);
        } else {
            flag2 = check20(f, f2, f3, f4, 20.0F, 20.0F);
        }

        return flag2;
    }

    public static float calcScalar5(Object obj) {
        float obj2 = width(face15, (String)obj, 7.5F);
        return 20.0F + obj2 + 9.0F;
    }

    public static float calcScalar13(Object obj) {
        if (ContainerItemIcons.icon((String)BaseDataset.Content.nameImpl(obj)).isEmpty()) {
            FontRenderer.Face obj2 = face15;
            Object obj3 = BaseFinderModule.resolveObject721(obj);
            return width(obj2, (String)obj3, 10.0F);
        }

        int countResult = BaseDataset.Content.countImpl(obj);
        float f;
        if (countResult > 0) {
            FontRenderer.Face obj4 = face15;
            String str = Integer.toString(BaseDataset.Content.countImpl(obj));
            f = width(obj4, str, 10.0F);
        } else {
            f = 0.0F;
        }

        return 16.0F + f;
    }

    public static void execStep267(Object obj, float f, float f2, Object obj2, Object obj3, int i) {
        GuiShapeRenderer shapes = MenuInteractionFrame.SHAPES;
        int i2 = white(0.04F);
        shapes.render191((GuiGraphicsExtractor)obj, f, f2, 181.0F, 45.0F, 9.0F, i2);
        FontRenderer.Face face = face15;
        float f3 = f + 10.0F;
        float f4 = f2 + 13.5F;
        int i3 = white(0.45F);
        text((GuiGraphicsExtractor)obj, face, (String)obj2, f3, f4, 10.5F, i3);
        FontRenderer.Face face2 = face16;
        float f5 = f + 10.0F;
        float f6 = f2 + 30.0F;
        text((GuiGraphicsExtractor)obj, face2, (String)obj3, f5, f6, 13.0F, i);
    }

    public static void execStep563(Object obj, Object obj2, Object obj3, float f, float f2) {
        FontRenderer.Face obj4 = face15;
        float f3 = f2 + 7.5F;
        int i = MenuTheme.mute();
        text((GuiGraphicsExtractor)obj2, obj4, (String)obj3, f, f3, 11.5F, i);
    }

    public static float calcScalar36(Object obj) {
        float obj2 = 0.0F;
        Object optionsResult = CustomRotationSettings.Def.optionsImpl(obj);
        int length = Array.getLength(optionsResult);

        for (int i = 0; i < length; i++) {
            Object obj3 = ((Object[])optionsResult)[i];
            float f = width(face16, (String)obj3, 12.0F);
            obj2 = Math.max(obj2, f);
        }

        float obj4 = obj2 + 44.0F;
        return Math.max(130.0F, obj4);

    }

    public static void execStep578(
        Object obj, Object obj2, Object obj3, float f, float f2, float f3, float f4, Object obj4, float f5, float f6
    ) {
        String obj5 = (obj3 + ".v");
        float f7 = RotationEditorScreen.calcScalar122(f4, 0.0F, 1.0F);
        float f8 = ((RotationEditorScreen)obj).animate(obj5, f7, f6, 22.0F);
        slider((GuiGraphicsExtractor)obj2, f, f2, f3, f8, 0.0F, 4.0F, 14.0F);
        float f9 = f + f3 + 12.0F;
        GuiShapeRenderer guiShapeRenderer = RotationEditorScreen.guiShapeRenderer16;
        float f10 = f2 - 12.0F;
        int i = RotationEditorScreen.tint(0.1F);
        guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, f9, f10, f5, 24.0F, 6.0F, i);
        String str = (obj3 + ".val");
        FontRenderer.Face face = face18;
        float f11 = f5 / 2.0F;
        float f12 = f9 + f11;
        float f13 = width(face18, (String)obj4, 11.0F) / 2.0F;
        float f14 = f12 - f13;
        int i2 = computeIndex47();
        measure11((GuiGraphicsExtractor)obj2, str, face, (String)obj4, f14, f2, 11.0F, i2);
    }

    public static Function<String, UiDrawing.Swap> makeFunction4(String str) {
        return (_p0) -> UiDrawing.readValue1064(str, (String)_p0);
    }

    public static Function<String, UiDrawing.Swap> makeFunction5(String str) {
        return (_p0) -> UiDrawing.readINSTANCE18(str, (String)_p0);
    }

    public static int readValue1052(int i) {
        return computeIndex32(i);
    }

    public static int readValue1053(int i) {
        return computeIndex51(i);
    }

    public static int readValue1054(int i) {
        return computeIndex48(i);
    }

    public static int readValue1055(int i) {
        return computeIndex44(i);
    }

    public static int readValue1056(int i) {
        return blendColor6(i);
    }

    public static int readValue1057(int i) {
        return computeIndex21(i);
    }

    public static int readValue1058(int i) {
        return computeIndex19(i);
    }

    public static int readValue1059(int i) {
        return computeIndex34(i);
    }

    public static int readValue1060(int i) {
        return computeIndex42(i);
    }

    public static int readValue1061(int i) {
        return computeIndex46(i);
    }

    public static int readValue1062(int i) {
        return computeIndex24(i);
    }

    public static int readValue1063(int i) {
        return computeIndex28(i);
    }

    public static UiDrawing.Swap readValue1064(String str, String str2) {
        return lmb_textSwap_0(str, str2);
    }

    public static UiDrawing.Swap readINSTANCE18(String str, String str2) {
        return lmb_chipSwap_0(str, str2);
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer20 = instance;
        FontRenderer instance2 = FontRenderer.INSTANCE;
        fontRenderer4 = instance2;
        FontRenderer.Face geistRegular = FontRenderer.Face.GEIST_REGULAR;
        face14 = geistRegular;
        FontRenderer.Face geistMedium = FontRenderer.Face.GEIST_MEDIUM;
        face15 = geistMedium;
        FontRenderer.Face geistSemibold = FontRenderer.Face.GEIST_SEMIBOLD;
        face16 = geistSemibold;
        FontRenderer.Face geistSemibold2 = FontRenderer.Face.GEIST_SEMIBOLD;
        face17 = geistSemibold2;
        FontRenderer.Face geistMonoMedium = FontRenderer.Face.GEIST_MONO_MEDIUM;
        face18 = geistMonoMedium;
        FontRenderer.Face geistMonoRegular = FontRenderer.Face.GEIST_MONO_REGULAR;
        face19 = geistMonoRegular;
        FontRenderer.Face geistMonoSemibold = FontRenderer.Face.GEIST_MONO_SEMIBOLD;
        face20 = geistMonoSemibold;
        float f = -1.0F;
        ratio215 = f;
        int[] ints = new int[]{0, 13948120, 10592682, 7434618, 4144966};
        countArray5 = ints;
        int[] ints2 = new int[]{0, 4144966, 5395035, 7434618, 10592682};
        countArray6 = ints2;
        HashMap hashMap = new HashMap();
        table18 = hashMap;
        HashMap hashMap2 = new HashMap();
        table19 = hashMap2;
    }

    public static final class Swap {
        public String label159 = "";
        public String label160 = "";
        public long stamp23;
        public float ratio211;
        public float ratio212 = -1.0F;
    }

    public static final class Typed {
        public String label162;
        public long[] stampArray2 = new long[0];
        public String label163 = "";
        public float ratio213;
        public long stamp24;
    }
}
