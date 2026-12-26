package ru.veylance.client.gui;
import ru.veylance.client.hud.HudEditorControls;
import ru.veylance.client.hud.HudEditorScreen;
import ru.veylance.client.hud.HudSettings;
import ru.veylance.client.util.TextValueAnimator;
import ru.veylance.client.util.ThemeManager;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import org.joml.Vector2f;

public final class WidgetDrawing {
    private static final GuiShapeRenderer shapeRenderer;
    public static final FontRenderer.Face face23;
    public static final FontRenderer.Face face24;
    public static final FontRenderer.Face face25;
    public static final FontRenderer.Face face26;
    public static final FontRenderer.Face face27;
    public static final FontRenderer.Face face28;
    public static final float ratio899 = 212.0F;
    public static final float ratio900 = 24.0F;
    public static final float ratio901 = 30.0F;
    public static final float ratio902 = 35.0F;
    public static final float ratio903 = 33.0F;
    public static final int count407 = -619901164;
    private static final TextValueAnimator valueAnimator;
    private static long frameTimeNanos;
    public static HudSettings.Style styleOverride;
    public static boolean darkControls;
    private static final Set supportedIcons;
    public static final float ratio904 = 14.0F;
    private static final Map easedValues;

    public static int blendColor16() {
        return textArgb();
    }

    public static int blendColor14() {
        return invoke10();
    }

    public static int mute() {
        return dim();
    }

    public static int blendColor9() {
        return withOpacity(textArgb(), 0.08F);
    }

    public static float compute124() {
        return 212.0F;
    }

    private WidgetDrawing() {
    }

    public static long frameNanos() {
        return frameTimeNanos;
    }

    private static long animationTimeNanos() {
        long obj = System.nanoTime();
        return frameTimeNanos != 0L && obj - frameTimeNanos < 100000000L ? frameTimeNanos : obj;
    }

    public static void beginFrame(long timeNanos) {
        frameTimeNanos = timeNanos;
        if (Minecraft.getInstance().level != null) {
            WorldBlurRenderer.request();
        }
    }

    public static int mode() {
        if (darkControls) return 0;
        int obj = styleOverride == null ? -1 : styleOverride.mode;
        return obj >= 0 && obj <= 2 ? obj : ThemeManager.INSTANCE.mode();
    }

    public static boolean light() {
        return mode() == 1;
    }

    public static boolean blurMode() {
        return mode() == 2;
    }

    public static float pick(float f, float f2, float f3) {
        int obj = mode();
        return obj == 1 ? f2 : (obj == 2 ? f3 : f);
    }

    private static int pick(int i, int i2, int i3) {
        return switch (mode()) {
            case 1 -> i2;
            case 2 -> i3;
            default -> i;
        };
    }

    public static int withOpacity(int rgb, float opacity) {
        return Math.round(Math.max(0.0F, Math.min(1.0F, opacity)) * 255.0F) << 24 | rgb & 16777215;
    }

    public static int textRgb() {
        return pick(15922424, 1119518, 16054010);
    }

    public static int textArgb() {
        return 0xFF000000 | textRgb();
    }

    public static int invoke10() {
        return pick(-6643020, -11709082, -5853505);
    }

    public static int dim() {
        return pick(-10063998, -9011310, -5393726);
    }

    public static int computeIndex75() {
        return pick(-11746422, -15295646, -11350894);
    }

    public static int computeIndex76() {
        return pick(-1748141, -3066824, -1353126);
    }

    public static int blendColor8() {
        return pick(-1002412, -3637996, -738724);
    }

    public static int blendColor15() {
        return UiDrawing.accent();
    }

    public static int blendColor10() {
        return pick(318767103, 319755294, 352321535);
    }

    public static int track() {
        return withOpacity(textArgb(), 0.1F);
    }

    public static int track(float f) {
        return withOpacity(textArgb(), f);
    }

    public static int controlBackgroundArgb() {
        return pick(234881023, 219091998, 234881023);
    }

    public static int controlBorderArgb() {
        return 0;
    }

    public static int slotBackgroundArgb() {
        return pick(201326591, 185537566, 251658239);
    }

    public static int slotBorderArgb() {
        return pick(0, 0, 318767103);
    }

    public static int blendColor13() {
        return pick(-1559754225, -1024790794, -1559754225);
    }

    public static int blendColor11() {
        return withOpacity(textArgb(), 0.08F);
    }

    public static int blendColor12() {
        return pick(1191774992, -1191642628, 1191774992);
    }

    public static float compute125() {
        return light() ? 0.56F : 0.44F;
    }

    public static int accent() {
        int obj = styleOverride == null ? 0 : HudSettings.Style.accentColors[styleOverride.accent];
        return obj != 0 ? obj : blendColor15();
    }

    public static int accent(float f) {
        return withOpacity(accent(), f);
    }

    public static int white(float f) {
        return withOpacity(textRgb(), f);
    }

    public static void drawPanel(GuiGraphicsExtractor graphics, float x, float y, float width, float height, float radius) {
        if (darkControls) {
            shapeRenderer.render191(graphics,x,y,width,height,radius,0xF512141B);
            return;
        }
        if (styleOverride == null || styleOverride.background) {
            int obj = mode();
            ThemeManager instance = ThemeManager.INSTANCE;
            float f = styleOverride == null ? 1.0F : styleOverride.blur / 100.0F;
            float f2 = obj == 0 ? f * instance.blurStrength() / 100.0F : f;
            boolean flag = obj == 2 && WorldBlurRenderer.ready() && Minecraft.getInstance().level != null && f2 > 0.01F;
            if (flag) {
                drawWorldBlurPanel(graphics, x, y, width, height, radius, Math.round(f2 * 255.0F) << 24 | 16777215);
            }
            int obj2 = switch (obj) {
                case 1 -> flag ? -520553988 : -168232452;
                case 2 -> flag ? -2060241344 : -432851392;
                default -> -619901164;
            };
            float f3 = Math.min(1.0F, instance.windowOpacity() / 96.0F) * (styleOverride == null ? 1.0F : styleOverride.opacity / 100.0F);
            if (obj == 0) obj2 = instance.preset() == 4 ? 0xFF24262B : 0xFF000000;
            else obj2 = Math.round((obj2 >>> 24) * f3) << 24 | obj2 & 16777215;
            shapeRenderer.render191(graphics, x, y, width, height, radius, obj2);
        }
    }

    public static void drawPanelVariant(GuiGraphicsExtractor graphics, float x, float y, float width, float height, float radius, boolean highlight) {
        if (!blurMode()) {
            drawPanel(graphics, x, y, width, height, radius);
        } else if (styleOverride == null || styleOverride.background) {
            boolean obj = WorldBlurRenderer.ready() && Minecraft.getInstance().level != null;
            if (obj) {
                drawWorldBlurPanel(graphics, x, y, width, height, radius, -1);
            }

            shapeRenderer.render191(graphics, x, y, width, height, radius, highlight ? 251658239 : (obj ? -2060241344 : -432851392));
        }
    }

    public static void drawControl(GuiGraphicsExtractor graphics, float x, float y, float width, float height, float radius) {
        shapeRenderer.render191(graphics, x, y, width, height, radius, controlBackgroundArgb());
        if (controlBorderArgb() >>> 24 != 0) {
            shapeRenderer.outline(graphics, x, y, width, height, radius, controlBorderArgb(), 1.0F);
        }
    }

    public static void drawOutlinedControl(GuiGraphicsExtractor graphics, float x, float y, float width, float height, float radius, int borderArgb) {
        shapeRenderer.render191(graphics, x, y, width, height, radius, controlBackgroundArgb());
        shapeRenderer.outline(graphics, x, y, width, height, radius, borderArgb, 1.0F);
    }

    public static void slot(GuiGraphicsExtractor graphics, float x, float y, float width, float height, float radius) {
        shapeRenderer.render191(graphics, x, y, width, height, radius, slotBackgroundArgb());
        if (slotBorderArgb() >>> 24 != 0) {
            shapeRenderer.outline(graphics, x, y, width, height, radius, slotBorderArgb(), 1.0F);
        }
    }

    public static void icon(GuiGraphicsExtractor graphics, String name, float x, float y, float size, int argb) {
        UiDrawing.icon(graphics, "f-" + name, x, y, size, argb);
    }

    public static void drawCenteredIcon(GuiGraphicsExtractor graphics, String name, float centreX, float centreY, float size, int argb) {
        UiDrawing.icon(graphics, "f-" + name, centreX - size / 2.0F, centreY - size / 2.0F, size, argb);
    }

    public static void drawWidgetIcon(GuiGraphicsExtractor graphics, String name, float centreX, float centreY, float size, int argb) {
        String obj = switch (name) {
            case "heartf" -> "heart";
            case "spark", "staro" -> "star";
            case "power" -> "zap";
            case "chat" -> "bell";
            case "key" -> "keyboard";
            case "pack" -> "box";
            case "fps" -> "monitor";
            default -> name;
        };
        if (supportedIcons.contains(obj)) {
            drawCenteredIcon(graphics, obj, centreX, centreY, size, argb);
        } else {
            UiDrawing.render37(graphics, name, centreX, centreY, size, argb);
        }
    }

    public static void drawRoundedPanel(GuiGraphicsExtractor graphics, float x, float y, float width, float height) {
        drawPanel(graphics, x, y, width, height, 14.0F);
    }

    public static void drawWorldBlurPanel(GuiGraphicsExtractor graphics, float x, float y, float width, float height, float radius, int argb) {
        Vector2f obj = graphics.pose().transformPosition(x, y, new Vector2f());
        Vector2f vector2f = graphics.pose().transformPosition(x + width, y + height, new Vector2f());
        float f = graphics.guiWidth();
        float f2 = graphics.guiHeight();
        shapeRenderer.render190(
            graphics,
            WorldBlurRenderer.TEXTURE_ID,
            x,
            y,
            width,
            height,
            radius,
            obj.x / f,
            vector2f.x / f,
            1.0F - obj.y / f2,
            1.0F - vector2f.y / f2,
            argb,
            false
        );
    }

    public static boolean preview(Minecraft minecraft) {
        Screen obj = minecraft.gui.screen();
        return obj instanceof ChatScreen || obj instanceof HudEditorScreen;
    }

    public static int cycleIndex() {
        return (int)((frameTimeNanos == 0L ? System.nanoTime() : frameTimeNanos) / 2600000000L);
    }

    public static float animationSeconds() {
        return (float)((frameTimeNanos == 0L ? System.nanoTime() : frameTimeNanos) / 1.0E9 % 3600.0);
    }

    public static void drawEditorPanel(GuiGraphicsExtractor graphics, float x, float y, float width, float height, float radius) {
        HudSettings.Style styleOverride2 = styleOverride;
        styleOverride = null;
        drawPanel(graphics, x, y, width, height, radius);
        styleOverride = styleOverride2;
        shapeRenderer.render191(graphics, x, y, width, height, radius, 1712000276);
        shapeRenderer.outline(graphics, x, y, width, height, radius, white(0.07F), 1.0F);
    }

    public static void render148(GuiGraphicsExtractor graphics, float f, float f2, float f3, long l, int i) {
        HudEditorControls.render140(graphics, f, f2, f3, l, i);
    }

    public static void render147(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, float f6) {
        if (!(f6 >= 0.0F)) {
            UiDrawing.render38(graphics, f + (f3 - f5) / 2.0F, f2 + f4 - 1.0F, f5, 2.0F, f6);
        }
    }

    public static void list(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, String str, String str2, String str3) {
        drawPanel(graphics, f, f2, f3, f4, 14.0F);
        float f5 = Math.clamp((f4 - 33.0F) / 8.0F, 0.0F, 1.0F);
        float f6 = f2 + 16.5F + 2.5F * f5;
        if (str3 != null) {
            icon(graphics, str3, f + 12.0F, f6 - 7.0F, 14.0F, accent());
        }

        text(graphics, face24, str, f + 34.0F, f6, 12.5F, textArgb());
        if (str2 != null) {
            value(graphics, "list.count." + str, str2, f + f3 - 12.0F, f6, 11.0F, dim(), face26, true);
        }
    }

    public static float listHeight(float rowCount) {
        float obj = Math.max(0.0F, rowCount);
        float f = Math.min(1.0F, obj);
        return 33.0F + obj * 30.0F + 8.0F * f;
    }

    public static float listEndY(float y, float rowCount) {
        return y + 35.0F + rowCount * 30.0F;
    }

    public static float text(GuiGraphicsExtractor graphics, FontRenderer.Face face, String text, float x, float y, float fontSize, int argb) {
        return UiDrawing.text(graphics, face, text, x, y, fontSize, argb);
    }

    public static float drawRightAlignedText(GuiGraphicsExtractor graphics, FontRenderer.Face face, String text, float right, float y, float fontSize, int argb) {
        return UiDrawing.measure10(graphics, face, text, right, y, fontSize, argb);
    }

    public static float width(FontRenderer.Face face, String text, float fontSize) {
        return UiDrawing.width(face, text, fontSize);
    }

    public static String ellipsize(FontRenderer.Face face, String text, float fontSize, float maxWidth) {
        return UiDrawing.resolveLabel5(face, text, fontSize, maxWidth);
    }

    private static float fade(float offset, float lineHeight) {
        float obj = Math.min(1.0F, Math.abs(offset) / (lineHeight * 0.6F));
        return 1.0F - obj * obj;
    }

    public static float value(
        GuiGraphicsExtractor graphics, String key, String text, float x, float y, float fontSize, int argb, FontRenderer.Face face, boolean rightAligned
    ) {
        TextValueAnimator.Measure obj = makeMeasure(face);
        TextValueAnimator.Snapshot snapshot = valueAnimator.sample(key, text, animationTimeNanos());
        TextValueAnimator.TextLayout textLayout = valueAnimator.layout(key, fontSize, obj);
        float f = rightAligned ? x - textLayout.valueWidth() : x;
        if (!snapshot.transitioning()) {
            text(graphics, face, snapshot.value(), f, y, fontSize, argb);
            return textLayout.valueWidth();
        }

        float obj2 = fontSize * 1.3F;
        float f2 = shapeRenderer.opacity();
        float f3 = rightAligned ? x - textLayout.width() : x;
        ScreenRectangle screenRectangle = shapeRenderer.resolveScreenRectangle2();
        shapeRenderer.render185(graphics, f3 - 2.0F, y - fontSize * 0.5F, textLayout.width() + 4.0F, fontSize);
        float f4 = rightAligned ? x - textLayout.previousWidth() : x;
        float f5 = snapshot.outgoingOffset(obj2);
        float f6 = snapshot.incomingOffset(obj2);
        if (!textLayout.runs().isEmpty()) {
            for (TextValueAnimator.Run run : textLayout.runs()) {
                if (!run.changed()) {
                    text(graphics, face, run.value(), f + run.offset(), y, fontSize, argb);
                } else {
                    shapeRenderer.draw41(f2 * fade(f5, obj2));
                    text(graphics, face, run.previous(), f4 + run.previousOffset(), y + f5, fontSize, argb);
                    shapeRenderer.draw41(f2 * fade(f6, obj2));
                    text(graphics, face, run.value(), f + run.offset(), y + f6, fontSize, argb);
                    shapeRenderer.draw41(f2);
                }
            }
        } else {
            shapeRenderer.draw41(f2 * fade(f5, obj2));
            text(graphics, face, snapshot.previous(), f4, y + f5, fontSize, argb);
            shapeRenderer.draw41(f2 * fade(f6, obj2));
            text(graphics, face, snapshot.value(), f, y + f6, fontSize, argb);
        }

        shapeRenderer.draw41(f2);
        shapeRenderer.draw40(screenRectangle);
        return TextValueAnimator.animatedWidth(snapshot, textLayout);
    }

    public static float animatedValueWidth(String key, String text, float fontSize, FontRenderer.Face face) {
        return TextValueAnimator.animatedWidth(
            valueAnimator.sample(key, text, animationTimeNanos()), valueAnimator.layout(key, fontSize, makeMeasure2(face))
        );
    }

    public static float easeValue(String key, float target) {
        WidgetDrawing.Eased obj = (WidgetDrawing.Eased)easedValues.get(key);
        long frameTimeNanos2 = frameTimeNanos;
        if (obj == null) {
            obj = new WidgetDrawing.Eased();
            obj.value = target;
            obj.frameTimeNanos = frameTimeNanos2;
            easedValues.put(key, obj);
            return target;
        }

        if (obj.frameTimeNanos != frameTimeNanos2) {
            float obj2 = Math.min(0.05F, Math.max(0.0F, (float)(frameTimeNanos2 - obj.frameTimeNanos) / 1.0E9F));
            obj.frameTimeNanos = frameTimeNanos2;
            obj.value = obj.value + (target - obj.value) * (1.0F - (float)Math.exp(-obj2 * 14.0F));
            if (Math.abs(target - obj.value) < 0.05F) {
                obj.value = target;
            }
        }

        return obj.value;
    }

    public static float chipWidth(String text, boolean hasSpinner) {
        return Math.max(20.0F, 10 + (hasSpinner ? 13 : 0) + UiDrawing.width(face23, text, 9.5F));
    }

    public static float chip(GuiGraphicsExtractor graphics, String key, float right, float y, String text, float progress, int argb) {
        boolean obj = !Float.isNaN(progress);
        float f = Math.max(20.0F, 10 + (obj ? 13 : 0) + (key == null ? UiDrawing.width(face23, text, 9.5F) : animatedValueWidth(key, text, 9.5F, face23)));
        float f2 = right - f;
        shapeRenderer.render191(graphics, f2, y - 7.0F, f, 14.0F, 4.0F, withOpacity(argb, 0.15F));
        float f3 = f2 + 5.0F;
        if (obj) {
            spinner(graphics, f3, y - 4.5F, 9.0F, progress);
            f3 += 13.0F;
        }

        if (key == null) {
            float obj2 = UiDrawing.width(face23, text, 9.5F);
            text(graphics, face23, text, obj ? f3 : f2 + (f - obj2) / 2.0F, y, 9.5F, argb);
        } else {
            float obj3 = animatedValueWidth(key, text, 9.5F, face23);
            value(graphics, key, text, obj ? f3 : f2 + (f - obj3) / 2.0F, y, 9.5F, argb, face23, false);
        }

        return f;
    }

    public static void drawDashedBorder(GuiGraphicsExtractor graphics, float x, float y, float width, float height, float cornerInset, int argb) {
        float[] obj = new float[64];
        int i = 0;

        for (float f = x + cornerInset; f < x + width - cornerInset - 1.0F; f += 7.0F) {
            float obj2 = Math.min(4.0F, x + width - cornerInset - f);
            obj = rect(obj, i++, f, y, obj2, 1.0F);
            obj = rect(obj, i++, f, y + height - 1.0F, obj2, 1.0F);
        }

        for (float f2 = y + cornerInset; f2 < y + height - cornerInset - 1.0F; f2 += 7.0F) {
            float obj3 = Math.min(4.0F, y + height - cornerInset - f2);
            obj = rect(obj, i++, x, f2, 1.0F, obj3);
            obj = rect(obj, i++, x + width - 1.0F, f2, 1.0F, obj3);
        }

        shapeRenderer.render192(graphics, obj, i, 0.0F, argb);
    }

    private static float[] rect(float[] rectangles, int index, float x, float y, float width, float height) {
        if (index * 4 + 4 > rectangles.length) {
            rectangles = Arrays.copyOf(rectangles, rectangles.length * 2);
        }

        rectangles[index * 4] = x;
        rectangles[index * 4 + 1] = y;
        rectangles[index * 4 + 2] = width;
        rectangles[index * 4 + 3] = height;
        return rectangles;
    }

    public static float drawCaption(GuiGraphicsExtractor graphics, float right, float y, String text) {
        return drawRightAlignedText(graphics, face23, text, right, y, 11.5F, dim());
    }

    public static void spinner(GuiGraphicsExtractor graphics, float x, float y, float size, float progress) {
        shapeRenderer.render186(graphics, x, y, size, size, size * 0.5F, white(1.0F), 1000 + Math.round(Math.max(0.0F, Math.min(1.0F, progress)) * 1000.0F));
    }

    public static void ring(
        GuiGraphicsExtractor graphics, float centreX, float centreY, float radius, float innerRadiusRatio, float progress, int backgroundArgb, int progressArgb
    ) {
        shapeRenderer.render189(graphics, centreX, centreY, radius, innerRadiusRatio, 1, 0, 0.0F, backgroundArgb, false);
        float f = Math.max(0.0F, Math.min(1.0F, progress));
        if (!(f <= 0.001F)) {
            float obj = radius * (1.0F - innerRadiusRatio);
            float f2 = radius - obj / 2.0F;
            int i = Math.max(8, Math.round((float)((Math.PI * 2) * f2 * f) / Math.max(0.5F, obj * 0.35F)));
            shapeRenderer.render192(graphics, arcRectangles(centreX, centreY, f2, obj, f, i), i + 1, obj / 2.0F, progressArgb);
        }
    }

    public static float[] arcRectangles(float centreX, float centreY, float radius, float thickness, float progress, int segments) {
        float[] obj = new float[(segments + 1) * 4];

        for (int i = 0; i <= segments; i++) {
            double obj2 = (-Math.PI / 2) + (Math.PI * 2) * progress * i / segments;
            float f = centreX + (float)Math.cos(obj2) * radius;
            float f2 = centreY + (float)Math.sin(obj2) * radius;
            obj[i * 4] = f - thickness / 2.0F;
            obj[i * 4 + 1] = f2 - thickness / 2.0F;
            obj[i * 4 + 2] = thickness;
            obj[i * 4 + 3] = thickness;
        }

        return obj;
    }

    public static void drawProgressBar(GuiGraphicsExtractor graphics, float x, float centreY, float width, float height, float progress, int argb) {
        shapeRenderer.render191(graphics, x, centreY - height / 2.0F, width, height, height / 2.0F, track(0.12F));
        float f = Math.max(0.0F, Math.min(1.0F, progress));
        if (f > 0.001F) {
            shapeRenderer.render191(graphics, x, centreY - height / 2.0F, Math.max(height, width * f), height, height / 2.0F, argb);
        }
    }

    private static float lmb_valueWidth_0(FontRenderer.Face face, String str, float f) {
        return UiDrawing.width(face, str, f);
    }

    private static float lmb_value_0(FontRenderer.Face face, String str, float f) {
        return UiDrawing.width(face, str, f);
    }

    public static TextValueAnimator.Measure makeMeasure(FontRenderer.Face face) {
        return (_p0, _p1) -> WidgetDrawing.readValue898(face, _p0, _p1);
    }

    public static TextValueAnimator.Measure makeMeasure2(FontRenderer.Face face) {
        return (_p0, _p1) -> WidgetDrawing.readINSTANCE16(face, _p0, _p1);
    }

    public static float readValue898(FontRenderer.Face face, String str, float f) {
        return lmb_value_0(face, str, f);
    }

    public static float readINSTANCE16(FontRenderer.Face face, String str, float f) {
        return lmb_valueWidth_0(face, str, f);
    }

    static {
        GuiShapeRenderer shapeRenderer2 = GuiShapeRenderer.INSTANCE;
        shapeRenderer = shapeRenderer2;
        FontRenderer.Face face = UiDrawing.face15;
        face23 = face;
        FontRenderer.Face face2 = UiDrawing.face16;
        face24 = face2;
        FontRenderer.Face face3 = UiDrawing.face17;
        face25 = face3;
        FontRenderer.Face face4 = UiDrawing.face14;
        face26 = face4;
        FontRenderer.Face face5 = UiDrawing.face18;
        face27 = face5;
        FontRenderer.Face face6 = UiDrawing.face20;
        face28 = face6;
        TextValueAnimator valueAnimator2 = new TextValueAnimator();
        valueAnimator = valueAnimator2;
        String[] strings = new String[]{
            "user",
            "users",
            "box",
            "flask",
            "timer",
            "shield",
            "target",
            "sword",
            "wind",
            "eye",
            "eye-off",
            "moon",
            "monitor",
            "wifi",
            "server",
            "pin",
            "gauge",
            "zap",
            "crown",
            "check",
            "x",
            "repeat",
            "play",
            "pause",
            "prev",
            "next",
            "heart",
            "keyboard",
            "music",
            "clock",
            "layout",
            "food",
            "cloud",
            "bell",
            "alert",
            "mouse",
            "star"
        };
        Set supportedIcons2 = Set.of(strings);
        supportedIcons = supportedIcons2;
        HashMap easedValues2 = new HashMap();
        easedValues = easedValues2;
    }

    public static final class Eased {
        public float value;
        public long frameTimeNanos;
    }

}
