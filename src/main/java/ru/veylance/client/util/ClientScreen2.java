package ru.veylance.client.util;
import ru.veylance.client.gui.AccountScreen;
import ru.veylance.client.gui.AutoSwapScreen;
import ru.veylance.client.gui.BaseMenuScreen;
import ru.veylance.client.gui.ClickGuiScreen;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.gui.MainMenuScreen;
import ru.veylance.client.gui.MenuTheme;
import ru.veylance.client.module.misc.NameProtectModule;
import ru.veylance.client.gui.PotionSelectionScreen;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.ActiveTextCollector.Parameters;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.inventory.AbstractCommandBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.FormattedText.StyledContentConsumer;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.Util;
import org.joml.Matrix3x2fc;
import org.joml.Vector2f;

public final class ClientScreen2 {
    private static final GuiShapeRenderer guiShapeRenderer18;
    private static final FontRenderer fontRenderer2;
    public static final float ratio180 = 7.6F;
    private static final float ratio181 = 5.396F;
    private static GuiGraphicsExtractor guiGraphicsExtractor;
    private static boolean enabled41;
    private static int count136;
    private static boolean enabled42;
    private static GuiGraphicsExtractor guiGraphicsExtractor2;
    private static final Map table13;
    private static final long stamp21 = 190000000L;
    private static long stamp22;

    private ClientScreen2() {
    }

    public static void render30(Screen screen, GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        enabled41 = check16(screen) && fontRenderer2.hasGlyph(FontRenderer.Face.SF_REGULAR, 97);
        guiGraphicsExtractor = graphics;
    }

    public static boolean check16(Screen screen) {
        if (screen != null
            && !(screen instanceof BaseMenuScreen)
            && !(screen instanceof MainMenuScreen)
            && !(screen instanceof AccountScreen)
            && !(screen instanceof ClickGuiScreen)
            && !(screen instanceof AutoSwapScreen)
            && !(screen instanceof PotionSelectionScreen)) {
            return Minecraft.getInstance().level == null
                ? true
                : !(screen instanceof AbstractContainerScreen)
                    && !(screen instanceof ChatScreen)
                    && !(screen instanceof BookEditScreen)
                    && !(screen instanceof BookViewScreen)
                    && !(screen instanceof AbstractSignEditScreen)
                    && !(screen instanceof AbstractCommandBlockEditScreen);
        } else {
            return false;
        }
    }

    public static void end() {
        enabled41 = false;
        guiGraphicsExtractor = null;
    }

    public static void render31(GuiGraphicsExtractor graphics) {
        if (count136++ == 0) {
            enabled42 = enabled41;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
        }

        enabled41 = fontRenderer2.hasGlyph(FontRenderer.Face.SF_REGULAR, 97);
        guiGraphicsExtractor = graphics;
    }

    public static void reset1() {
        if (count136 != 0 && --count136 == 0) {
            enabled41 = enabled42;
            guiGraphicsExtractor = guiGraphicsExtractor2;
            guiGraphicsExtractor2 = null;
        }
    }

    public static boolean active() {
        Minecraft client = Minecraft.getInstance();
        if (!enabled41 || client.gui == null || ModuleSuspension.isSuspended()) return false;
        Screen screen = client.gui.screen();
        // Settings use SF Pro; unsupported glyphs still use draw4's vanilla fallback.
        // Keep the native text path on loading and other stock screens.
        return !check16(screen) || screen instanceof OptionsScreen || screen instanceof OptionsSubScreen
            || screen instanceof net.minecraft.client.gui.screens.ConnectScreen
            || screen instanceof net.minecraft.client.gui.screens.worldselection.SelectWorldScreen
            || screen instanceof net.minecraft.client.gui.screens.worldselection.CreateWorldScreen
            || (screen != null && screen.getClass().getName().startsWith("net.minecraft.client.gui.screens.multiplayer."));
    }

    public static GuiGraphicsExtractor resolveGuiGraphicsExtractor() {
        return guiGraphicsExtractor;
    }

    public static float measure2(float f) {
        return f + 3.5F + 2.698F;
    }

    public static float width(String str) {
        return fontRenderer2.width(FontRenderer.Face.SF_REGULAR, str, 7.6F);
    }

    public static float width(FormattedCharSequence formattedCharSequence, boolean flag) {
        formattedCharSequence = NameProtectModule.resolveFormattedCharSequence(formattedCharSequence);
        float[] floats = new float[]{0.0F};
        draw4(formattedCharSequence, -1, flag, makeCls_0345RunSink(floats), makeCls_0346VanillaSink(floats));
        return floats[0];
    }

    public static void text(GuiGraphicsExtractor graphics, FormattedCharSequence formattedCharSequence, int i, int i2, int i3, ScreenRectangle screenRectangle) {
        FormattedCharSequence obj2 = NameProtectModule.resolveFormattedCharSequence(formattedCharSequence);
        float f = measure3(graphics, graphics.pose(), obj2, i, i2);
        if (!TooltipAnimation.isDrawing()) {
            draw(graphics, obj2, f, measure2(i2), i3, false, screenRectangle);
        } else {
            float obj = TooltipAnimation.nextComponentOpacity();
            float f2 = guiShapeRenderer18.opacity();
            if (!(obj <= 0.01F)) {
                guiShapeRenderer18.draw41(f2 * obj);
                draw(graphics, obj2, f, measure2(i2) + (1.0F - obj) * 3.0F, i3, false, screenRectangle);
                guiShapeRenderer18.draw41(f2);
            }
        }
    }

    private static float measure3(GuiGraphicsExtractor graphics, Matrix3x2fc matrix, FormattedCharSequence formattedCharSequence, float f, float f2) {
        int obj = Minecraft.getInstance().font.width(formattedCharSequence);
        return Math.abs(matrix.transformPosition(f + obj * 0.5F, f2, new Vector2f()).x - graphics.guiWidth() * 0.5F) > 3.0F
            ? f
            : f + (obj - width(formattedCharSequence, false)) * 0.5F;
    }

    public static void render32(GuiGraphicsExtractor graphics, FormattedCharSequence formattedCharSequence, int i, int i2, int i3, ScreenRectangle screenRectangle) {
        formattedCharSequence = NameProtectModule.resolveFormattedCharSequence(formattedCharSequence);
        draw(graphics, formattedCharSequence, i - width(formattedCharSequence, false) * 0.5F, measure2(i2), i3, false, screenRectangle);
    }

    public static void process35(TextAlignment textAlignment, int i, int i2, Parameters parameters, FormattedCharSequence formattedCharSequence) {
        GuiGraphicsExtractor obj = guiGraphicsExtractor;
        if (obj != null) {
            FormattedCharSequence obj2 = NameProtectModule.resolveFormattedCharSequence(formattedCharSequence);
            float f = width(obj2, false);

            float f2 = switch (TextAlignmentSwitch.CASE_BY_ALIGNMENT[textAlignment.ordinal()]) {
                case 1 -> measure3(obj, parameters.pose(), obj2, i, i2);
                case 2 -> i - f * 0.5F;
                case 3 -> i - f;
                default -> throw new MatchException(null, null);
            };
            render34(obj, parameters, makeRunnable121(obj, obj2, f2, i2, parameters));
        }
    }

    public static void process36(Component component, int i, int i2, int i3, int i4, int i5, Parameters parameters) {
        GuiGraphicsExtractor obj = guiGraphicsExtractor;
        if (obj != null) {
            Component obj2 = NameProtectModule.resolveComponent3(component);
            FormattedCharSequence visualOrderText = obj2.getVisualOrderText();
            float f = width(visualOrderText, true);
            float f2 = i3 - i2;
            float f3 = (i4 + i5) * 0.5F + 2.698F;
            render34(obj, parameters, makeRunnable122(f, f2, obj, obj2, i, i2, i3, i4, i5, f3, parameters, visualOrderText));
        }
    }

    private static boolean check15(GuiGraphicsExtractor graphics, Component component, int i, int i2, int i3, int i4, int i5, float f, Parameters parameters) {
        Vector2f obj = parameters.pose().transformPosition(i2, i4, new Vector2f());
        long l = (Math.round(obj.x) & 65535L) << 48 | (Math.round(obj.y) & 65535L) << 32 | (i3 - i2 & 65535L) << 16 | i5 - i4 & 65535L;
        long l2 = System.nanoTime();
        String string = component.getString();
        ClientSupportLabel label = (ClientSupportLabel)(table13.computeIfAbsent(l, ((Function)((_p0) -> ClientScreen2.readValue756((Long)_p0)))));
        if (label.label124 == null || l2 - label.stamp20 > 500000000L) {
            label.label124 = string;
            label.label141 = null;
        } else if (!string.equals(label.label124)) {
            label.label141 = label.label124;
            label.label124 = string;
            label.stamp19 = l2;
        }

        label.stamp20 = l2;
        if (l2 - stamp22 > 3000000000L) {
            stamp22 = l2;
            table13.values().removeIf(makePredicate30(l2));
        }

        if (label.label141 != null && l2 - label.stamp19 < 190000000L) {
            float obj2 = MenuTheme.smooth((float)(l2 - label.stamp19) / 1.9E8F);
            String str = label.label141;
            int i6 = 0;

            while (i6 < str.length() && i6 < string.length() && str.charAt(i6) == string.charAt(i6)) {
                i6++;
            }

            if (i6 > 0 && Character.isHighSurrogate(string.charAt(i6 - 1))) {
                i6--;
            }

            FontRenderer.Face sfMedium = FontRenderer.Face.SF_MEDIUM;
            String str2 = string.substring(0, i6);
            String str3 = str.substring(i6);
            String str4 = string.substring(i6);
            float f2 = fontRenderer2.width(sfMedium, str2, 7.6F);
            float f3 = fontRenderer2.width(sfMedium, str3, 7.6F);
            float f4 = fontRenderer2.width(sfMedium, str4, 7.6F);
            float f5 = f2 + f3 + (f4 - f3) * obj2;
            if (Math.max(f2 + f3, f2 + f4) > i3 - i2) {
                return false;
            }

            float obj3 = Math.max(i2, Math.min(i3 - f5, i - f5 * 0.5F));
            int i7 = computeIndex13(component);
            float f6 = fontRenderer2.ascender(sfMedium, 7.6F);
            float f7 = guiShapeRenderer18.opacity();
            ScreenRectangle screenRectangle = guiShapeRenderer18.resolveScreenRectangle2();
            guiShapeRenderer18.draw40(parameters.scissor());

            try {
                if (!str2.isEmpty()) {
                    guiShapeRenderer18.text(graphics, sfMedium, str2, obj3, f - f6, 7.6F, i7);
                }

                guiShapeRenderer18.draw41(f7 * (1.0F - obj2));
                if (!str3.isEmpty()) {
                    guiShapeRenderer18.text(graphics, sfMedium, str3, obj3 + f2, f - f6 - 4.0F * obj2, 7.6F, i7);
                }

                guiShapeRenderer18.draw41(f7 * obj2);
                if (!str4.isEmpty()) {
                    guiShapeRenderer18.text(graphics, sfMedium, str4, obj3 + f2, f - f6 + 4.0F * (1.0F - obj2), 7.6F, i7);
                }
            } finally {
                guiShapeRenderer18.draw41(f7);
                guiShapeRenderer18.draw40(screenRectangle);
            }

            return true;
        } else {
            return false;
        }
    }

    private static int computeIndex13(Component component) {
        int[] obj = new int[]{-1};
        component.visit(makeStyledContentConsumer3(obj), Style.EMPTY);
        return obj[0];
    }

    private static ScreenRectangle resolveScreenRectangle(ScreenRectangle screenRectangle, ScreenRectangle screenRectangle2) {
        if (screenRectangle == null) {
            return screenRectangle2;
        }

        if (screenRectangle2 == null) {
            return screenRectangle;
        }

        ScreenRectangle obj = screenRectangle.intersection(screenRectangle2);
        return obj != null ? obj : new ScreenRectangle(0, 0, 0, 0);
    }

    private static void render34(GuiGraphicsExtractor graphics, Parameters parameters, Runnable task) {
        float obj = guiShapeRenderer18.opacity();
        graphics.pose().pushMatrix();
        graphics.pose().set(parameters.pose());
        guiShapeRenderer18.draw41(obj * parameters.opacity());

        try {
            task.run();
        } finally {
            guiShapeRenderer18.draw41(obj);
            graphics.pose().popMatrix();
        }
    }

    public static void left(GuiGraphicsExtractor graphics, FormattedCharSequence formattedCharSequence, float f, int i, int i2) {
        draw(graphics, formattedCharSequence, f, measure2(i), i2, false, graphics.scissorStack.peek());
    }

    public static int accent(float f) {
        return MenuTheme.computeIndex11(MenuTheme.accent(), f);
    }

    public static void render33(GuiGraphicsExtractor graphics, String str, float f, float f2, int i) {
        if (!str.isEmpty()) {
            guiShapeRenderer18.text(graphics, FontRenderer.Face.SF_REGULAR, str, f, f2 - fontRenderer2.ascender(FontRenderer.Face.SF_REGULAR, 7.6F), 7.6F, i);
        }
    }

    private static void draw3(FormattedCharSequence formattedCharSequence, int i, boolean flag, ClientContractRunSink runSink) {
        draw4(formattedCharSequence, i, flag, runSink, null);
    }

    private static void draw4(FormattedCharSequence formattedCharSequence, int i, boolean flag, ClientContractRunSink runSink, ClientContractVanillaSink vanillaSink) {
        StringBuilder stringBuilder = new StringBuilder();
        int[] ints = new int[]{i};
        FontRenderer.Face[] faceArr = new FontRenderer.Face[]{flag ? FontRenderer.Face.SF_MEDIUM : FontRenderer.Face.SF_REGULAR};
        Style[] styleArr = new Style[]{null};
        formattedCharSequence.accept(makeFormattedCharSink4(i, flag, vanillaSink, ints, faceArr, styleArr, stringBuilder, runSink));
        if (!stringBuilder.isEmpty()) {
            if (styleArr[0] != null) {
                vanillaSink.accept(stringBuilder.toString(), styleArr[0], ints[0]);
            } else {
                runSink.accept(faceArr[0], stringBuilder.toString(), ints[0]);
            }
        }
    }

    private static int blendColor2(String str, Style style) {
        return Minecraft.getInstance().font.width(FormattedCharSequence.forward(str, style));
    }

    private static void draw(GuiGraphicsExtractor graphics, FormattedCharSequence formattedCharSequence, float f, float f2, int i, boolean flag, ScreenRectangle screenRectangle) {
        if (i >>> 24 != 0) {
            ScreenRectangle obj = guiShapeRenderer18.resolveScreenRectangle2();
            guiShapeRenderer18.draw40(screenRectangle);
            float[] floats = new float[]{f};

            try {
                draw4(formattedCharSequence, i, flag, makeCls_0345RunSink2(graphics, floats, f2), makeCls_0346VanillaSink2(graphics, floats, f2));
            } finally {
                guiShapeRenderer18.draw40(obj);
            }
        }
    }

    private static void lmb_draw_1(GuiGraphicsExtractor graphics, float[] floats, float f, String str, Style style, int i) {
        boolean obj = enabled41;
        enabled41 = false;
        graphics.pose().pushMatrix();
        graphics.pose().translate(floats[0], f - 7.0F);

        try {
            int obj2 = Math.round(guiShapeRenderer18.opacity() * (i >>> 24));
            if (obj2 > 3) {
                graphics.text(Minecraft.getInstance().font, FormattedCharSequence.forward(str, style), 0, 0, obj2 << 24 | i & 16777215, false);
            }
        } finally {
            graphics.pose().popMatrix();
            enabled41 = obj;
        }

        floats[0] += blendColor2(str, style);
    }

    private static void lmb_draw_0(GuiGraphicsExtractor graphics, float[] floats, float f, FontRenderer.Face face, String str, int i) {
        guiShapeRenderer18.text(graphics, face, str, floats[0], f - fontRenderer2.ascender(face, 7.6F), 7.6F, i);
        floats[0] += fontRenderer2.width(face, str, 7.6F);
    }

    private static boolean lmb_runs_0(
        int i,
        boolean flag,
        ClientContractVanillaSink vanillaSink,
        int[] ints,
        FontRenderer.Face[] faceArr,
        Style[] styleArr,
        StringBuilder sb,
        ClientContractRunSink runSink,
        int i2,
        Style style,
        int i3
    ) {
        int obj = style.getColor() != null ? i & 0xFF000000 | style.getColor().getValue() : i;
        FontRenderer.Face face = style.isBold() ? FontRenderer.Face.SF_BOLD : (flag ? FontRenderer.Face.SF_MEDIUM : FontRenderer.Face.SF_REGULAR);
        Style style2 = vanillaSink == null || style.getFont().equals(FontDescription.DEFAULT) && (Character.isWhitespace(i3) || fontRenderer2.hasGlyph(face, i3))
            ? null
            : style;
        if ((obj != ints[0] || face != faceArr[0] || !Objects.equals(style2, styleArr[0])) && !sb.isEmpty()) {
            if (styleArr[0] != null) {
                vanillaSink.accept(sb.toString(), styleArr[0], ints[0]);
            } else {
                runSink.accept(faceArr[0], sb.toString(), ints[0]);
            }

            sb.setLength(0);
        }

        ints[0] = obj;
        faceArr[0] = face;
        styleArr[0] = style2;
        sb.appendCodePoint(i3);
        return true;
    }

    private static Optional lmb_colorOf_0(int[] ints, Style style, String str) {
        if (style.getColor() != null && !str.isEmpty()) {
            ints[0] = 0xFF000000 | style.getColor().getValue();
            return Optional.of(Boolean.TRUE);
        } else {
            return Optional.empty();
        }
    }

    private static boolean lmb_changing_1(long l, ClientSupportLabel label) {
        return l - label.stamp20 > 2000000000L;
    }

    private static ClientSupportLabel lmb_changing_0(Long l) {
        return new ClientSupportLabel();
    }

    private static void lmb_scrolling_0(
        float f,
        float f2,
        GuiGraphicsExtractor graphics,
        Component component,
        int i,
        int i2,
        int i3,
        int i4,
        int i5,
        float f3,
        Parameters parameters,
        FormattedCharSequence formattedCharSequence
    ) {
        if (f <= f2) {
            if (!check15(graphics, component, i, i2, i3, i4, i5, f3, parameters)) {
                float obj2 = Math.max(i2, Math.min(i3 - f, i - f * 0.5F));
                draw(graphics, formattedCharSequence, obj2, f3, -1, true, parameters.scissor());
            }
        } else {
            float obj = f - f2;
            double d = Util.getMillis() / 1000.0;
            double d2 = Math.max(obj * 0.5, 3.0);
            float f4 = (float)((Math.sin((Math.PI / 2) * Math.cos((Math.PI * 2) * d / d2)) / 2.0 + 0.5) * obj);
            ScreenRectangle screenRectangle = guiShapeRenderer18.resolveScreenRectangle2();
            guiShapeRenderer18.draw40(parameters.scissor());
            guiShapeRenderer18.render184(graphics, i2, i4, f2, i5 - i4);
            ScreenRectangle screenRectangle2 = resolveScreenRectangle(guiShapeRenderer18.resolveScreenRectangle2(), parameters.scissor());
            guiShapeRenderer18.draw40(screenRectangle);
            draw(graphics, formattedCharSequence, i2 - f4, f3, -1, true, screenRectangle2);
        }
    }

    private static void lmb_aligned_0(GuiGraphicsExtractor graphics, FormattedCharSequence formattedCharSequence, float f, int i, Parameters parameters) {
        draw(graphics, formattedCharSequence, f, measure2(i), -1, false, parameters.scissor());
    }

    private static void lmb_width_1(float[] floats, String str, Style style, int i) {
        floats[0] += blendColor2(str, style);
    }

    private static void lmb_width_0(float[] floats, FontRenderer.Face face, String str, int i) {
        floats[0] += fontRenderer2.width(face, str, 7.6F);
    }

    public static ClientContractRunSink makeCls_0345RunSink(float[] floats) {
        return (_p0, _p1, _p2) -> { ClientScreen2.writeValue491(floats, _p0, _p1, _p2); };
    }

    public static ClientContractVanillaSink makeCls_0346VanillaSink(float[] floats) {
        return (_p0, _p1, _p2) -> { ClientScreen2.writeValue492(floats, _p0, _p1, _p2); };
    }

    public static Runnable makeRunnable121(GuiGraphicsExtractor graphics, FormattedCharSequence formattedCharSequence, float f, int i, Parameters parameters) {
        return () -> { ClientScreen2.writeValue493(graphics, formattedCharSequence, f, i, parameters); };
    }

    public static Runnable makeRunnable122(
        float f,
        float f2,
        GuiGraphicsExtractor graphics,
        Component component,
        int i,
        int i2,
        int i3,
        int i4,
        int i5,
        float f3,
        Parameters parameters,
        FormattedCharSequence formattedCharSequence
    ) {
        return () -> {
            ClientScreen2.writeValue494(
            f,
            f2,
            graphics,
            component,
            i,
            i2,
            i3,
            i4,
            i5,
            f3,
            parameters,
            formattedCharSequence
            );
        };
    }

    public static Predicate<ClientSupportLabel> makePredicate30(long l) {
        return (_p0) -> ClientScreen2.readValue757(l, (ClientSupportLabel)_p0);
    }

    public static StyledContentConsumer makeStyledContentConsumer3(int[] ints) {
        return (_p0, _p1) -> ClientScreen2.readValue758(ints, _p0, _p1);
    }

    public static FormattedCharSink makeFormattedCharSink4(
        int i, boolean flag, ClientContractVanillaSink vanillaSink, int[] ints, FontRenderer.Face[] faceArr, Style[] styleArr, StringBuilder sb, ClientContractRunSink runSink
    ) {
        return (_p0, _p1, _p2) -> {
            return ClientScreen2.readValue759(
            i, flag, vanillaSink, ints, faceArr, styleArr, sb, runSink, _p0, _p1, _p2
            );
        };
    }

    public static ClientContractRunSink makeCls_0345RunSink2(GuiGraphicsExtractor graphics, float[] floats, float f) {
        return (_p0, _p1, _p2) -> { ClientScreen2.writeValue495(graphics, floats, f, _p0, _p1, _p2); };
    }

    public static ClientContractVanillaSink makeCls_0346VanillaSink2(GuiGraphicsExtractor graphics, float[] floats, float f) {
        return (_p0, _p1, _p2) -> { ClientScreen2.writeValue496(graphics, floats, f, _p0, _p1, _p2); };
    }

    public static void writeValue491(float[] floats, FontRenderer.Face face, String str, int i) {
        lmb_width_0(floats, face, str, i);
    }

    public static void writeValue492(float[] floats, String str, Style style, int i) {
        lmb_width_1(floats, str, style, i);
    }

    public static void writeValue493(GuiGraphicsExtractor graphics, FormattedCharSequence formattedCharSequence, float f, int i, Parameters parameters) {
        lmb_aligned_0(graphics, formattedCharSequence, f, i, parameters);
    }

    public static void writeValue494(
        float f,
        float f2,
        GuiGraphicsExtractor graphics,
        Component component,
        int i,
        int i2,
        int i3,
        int i4,
        int i5,
        float f3,
        Parameters parameters,
        FormattedCharSequence formattedCharSequence
    ) {
        lmb_scrolling_0(f, f2, graphics, component, i, i2, i3, i4, i5, f3, parameters, formattedCharSequence);
    }

    public static ClientSupportLabel readValue756(Long l) {
        return lmb_changing_0(l);
    }

    public static boolean readValue757(long l, ClientSupportLabel label) {
        return lmb_changing_1(l, label);
    }

    public static Optional readValue758(int[] ints, Style style, String str) {
        return lmb_colorOf_0(ints, style, str);
    }

    public static boolean readValue759(
        int i,
        boolean flag,
        ClientContractVanillaSink vanillaSink,
        int[] ints,
        FontRenderer.Face[] faceArr,
        Style[] styleArr,
        StringBuilder sb,
        ClientContractRunSink runSink,
        int i2,
        Style style,
        int i3
    ) {
        return lmb_runs_0(i, flag, vanillaSink, ints, faceArr, styleArr, sb, runSink, i2, style, i3);
    }

    public static void writeValue495(GuiGraphicsExtractor graphics, float[] floats, float f, FontRenderer.Face face, String str, int i) {
        lmb_draw_0(graphics, floats, f, face, str, i);
    }

    public static void writeValue496(GuiGraphicsExtractor graphics, float[] floats, float f, String str, Style style, int i) {
        lmb_draw_1(graphics, floats, f, str, style, i);
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer18 = instance;
        FontRenderer instance2 = FontRenderer.INSTANCE;
        fontRenderer2 = instance2;
        HashMap hashMap = new HashMap();
        table13 = hashMap;
    }
}
