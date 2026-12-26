package ru.veylance.client.util;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.gui.IconRenderer;
import ru.veylance.client.gui.MenuTheme;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.resources.Identifier;

public final class VanillaWidgetSkin {
    private static final GuiShapeRenderer SHAPES;
    private static final int WIDGET_BACKGROUND_COLOR = -1039397100;
    private static final int WIDGET_BORDER_COLOR = 620756991;
    private static final int FIELD_BACKGROUND_COLOR = -653850355;
    private static final int TEXT_COLOR = -657672;
    private static final int CHECK_MARK_COLOR = -15852762;
    private static final Map sprites;
    private static final Map hoverStates;
    private static long lastHoverPruneNanos;
    private static int sliderX;
    private static int sliderY;
    private static int sliderWidth;
    private static int sliderHeight;
    public static boolean suppressed;
    private static final Map glideStates;
    private static float loadingProgress;
    private static long lastLoadingNanos;

    private VanillaWidgetSkin() {
    }

    private static void sprite(String path, VanillaWidgetSkin.Kind kind, boolean hover, boolean disabled, boolean selected) {
        sprites.put(Identifier.withDefaultNamespace(path), new VanillaWidgetSkin.Sprite(kind, hover, disabled, selected));
    }

    public static boolean sprite(GuiGraphicsExtractor graphics, Identifier spriteId, int x, int y, int width, int height, int argb, ScreenRectangle clip) {
        if (!suppressed && !ModuleSuspension.isSuspended()) {
            VanillaWidgetSkin.Sprite obj = (VanillaWidgetSkin.Sprite)sprites.get(spriteId);
            if (obj != null && width > 0 && height > 0) {
                float obj2 = (argb >>> 24) / 255.0F;
                ScreenRectangle screenRectangle = SHAPES.resolveScreenRectangle2();
                float f = SHAPES.opacity();
                SHAPES.draw40(clip);
                SHAPES.draw41(f * obj2);

                try {
                    draw(graphics, obj, x, y, width, height);
                } finally {
                    SHAPES.draw41(f);
                    SHAPES.draw40(screenRectangle);
                }

                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private static void draw(GuiGraphicsExtractor graphics, VanillaWidgetSkin.Sprite sprite, int x, int y, int width, int height) {
        int obj = MenuTheme.accent();
        float f = Math.min(height * 0.3F, 6.0F);
        switch (sprite.kind()) {
            case BUTTON:
                float obj8 = hover(x, y, width, height, sprite.hover());
                if (sprite.disabled()) {
                    SHAPES.render191(graphics, x, y, width, height, f, 1930170132);
                    SHAPES.outline(graphics, x, y, width, height, f, 318767103, 0.5F);
                } else {
                    SHAPES.render191(
                        graphics, x, y, width, height, f, MenuTheme.mix(-1039397100, MenuTheme.mix(-434495961, obj & 16777215 | -436207616, 0.32F), obj8)
                    );
                    SHAPES.outline(graphics, x, y, width, height, f, MenuTheme.mix(620756991, MenuTheme.computeIndex11(obj, 0.8F), obj8), 0.5F);
                }
                break;
            case SLIDER:
                float obj7 = hover(x, y, width, height, sprite.hover());
                sliderX = x;
                sliderY = y;
                sliderWidth = width;
                sliderHeight = height;
                SHAPES.render191(graphics, x, y, width, height, f, -1039397100);
                SHAPES.outline(graphics, x, y, width, height, f, MenuTheme.mix(620756991, MenuTheme.computeIndex11(obj, 0.8F), obj7), 0.5F);
                break;
            case HANDLE:
                float obj6 = x + width * 0.5F;
                float f5 = obj6;
                boolean flag = sliderHeight == height && sliderY == y && obj6 >= sliderX && obj6 <= sliderX + sliderWidth;
                if (flag) {
                    f5 = sliderX + glide(sliderX, sliderY, sliderWidth, sliderHeight, obj6 - sliderX);
                }

                float obj3 = hover(sliderX, sliderY, sliderWidth, sliderHeight + 1, sprite.hover());
                if (flag && f5 - sliderX > f) {
                    SHAPES.render191(graphics, sliderX, sliderY, f5 - sliderX, sliderHeight, f, MenuTheme.computeIndex11(obj, 0.24F + 0.1F * obj3));
                }

                float obj4 = 2.0F + obj3;
                float f4 = 5.0F - 2.0F * obj3;
                SHAPES.render191(graphics, f5 - obj4 * 0.5F, y + f4, obj4, height - f4 * 2.0F, obj4 * 0.5F, MenuTheme.mix(obj, -657672, obj3));
                break;
            case FIELD:
                SHAPES.render191(graphics, x, y, width, height, f, -653850355);
                SHAPES.outline(graphics, x, y, width, height, f, sprite.hover() ? MenuTheme.computeIndex11(obj, 0.9F) : 620756991, 0.5F);
                break;
            case CHECKBOX:
                float obj5 = hover(x, y, width, height, sprite.hover());
                float f2 = Math.min(width * 0.28F, 5.0F);
                if (sprite.selected()) {
                    SHAPES.render191(graphics, x, y, width, height, f2, MenuTheme.mix(obj, -1, 0.14F * obj5));
                    float f3 = width * 0.66F;
                    SHAPES.icon(graphics, IconRenderer.Set.CLIENT_2, 88, x + (width - f3) * 0.5F, y + (height - f3) * 0.5F, f3, -15852762);
                } else {
                    SHAPES.render191(graphics, x, y, width, height, f2, -1039397100);
                    SHAPES.outline(graphics, x, y, width, height, f2, MenuTheme.mix(620756991, MenuTheme.computeIndex11(obj, 0.8F), obj5), 0.5F);
                }
                break;
            case TAB:
                float obj2 = hover(x, y, width, height, sprite.hover());
                if (sprite.selected()) {
                    SHAPES.render191(graphics, x + 1, y + 1, width - 2, height - 2, 6.0F, MenuTheme.mix(536870911, MenuTheme.computeIndex11(obj, 0.22F), 0.5F));
                } else if (obj2 > 0.01F) {
                    SHAPES.render191(graphics, x + 1, y + 1, width - 2, height - 2, 6.0F, MenuTheme.computeIndex11(16777215, 0.08F * obj2));
                }
                break;
            case SCROLLER:
                SHAPES.render191(graphics, x + width * 0.5F - 1.5F, y, 3.0F, height, 1.5F, MenuTheme.computeIndex11(obj, 0.75F));
                break;
            case SCROLLER_TRACK:
                SHAPES.render191(graphics, x + width * 0.5F - 1.0F, y, 2.0F, height, 1.0F, 352321535);
                break;
            case TOOLTIP:
                SHAPES.render191(graphics, x + 9, y + 9, width - 18, height - 18, 4.0F, -234090732);
                SHAPES.outline(graphics, x + 9, y + 9, width - 18, height - 18, 4.0F, 704643071, 0.5F);
            case TOOLTIP_FRAME:
        }
    }

    private static float hover(int x, int y, int width, int height, boolean hovered) {
        long obj = (long)(x & 65535) << 48 | (long)(y & 65535) << 32 | (long)(width & 65535) << 16 | height & 65535;
        long lastHoverPruneNanos2 = System.nanoTime();
        VanillaWidgetSkin.Hover hover2 = (VanillaWidgetSkin.Hover)hoverStates.get(obj);
        float f;
        if (hover2 == null) {
            f = hovered ? 1.0F : 0.0F;
        } else {
            float obj2 = Math.min(0.1F, (float)(lastHoverPruneNanos2 - hover2.seen()) / 1.0E9F);
            f = MenuTheme.approach(hover2.value(), hovered ? 1.0F : 0.0F, obj2, 16.0F);
        }

        hoverStates.put(obj, new VanillaWidgetSkin.Hover(f, lastHoverPruneNanos2));
        if (lastHoverPruneNanos2 - lastHoverPruneNanos > 2000000000L) {
            lastHoverPruneNanos = lastHoverPruneNanos2;
            Iterator it = hoverStates.values().iterator();

            while (it.hasNext()) {
                if (lastHoverPruneNanos2 - ((VanillaWidgetSkin.Hover)it.next()).seen() > 1000000000L) {
                    it.remove();
                }
            }
        }

        return f;
    }

    private static float glide(int x, int y, int width, int height, float value) {
        long obj = (long)(x & 65535) << 48 | (long)(y & 65535) << 32 | (long)(width & 65535) << 16 | height & 65535;
        long l = System.nanoTime();
        VanillaWidgetSkin.Glide glide2 = (VanillaWidgetSkin.Glide)glideStates.get(obj);
        float f = glide2 != null && l - glide2.seen() <= 500000000L
            ? MenuTheme.approach(glide2.value(), value, Math.min(0.1F, (float)(l - glide2.seen()) / 1.0E9F), 20.0F)
            : value;
        glideStates.put(obj, new VanillaWidgetSkin.Glide(f, l));
        if (glideStates.size() > 256) {
            glideStates.values().removeIf(makePredicate3(l));
        }

        return f;
    }

    public static void backdrop(GuiGraphicsExtractor graphics) {
        float obj = SHAPES.opacity();
        SHAPES.draw41(1.0F);
        MenuTheme.background(graphics, 0.0F);
        SHAPES.draw41(obj);
    }

    public static void loadingScreen(GuiGraphicsExtractor graphics, boolean determinate, float progress) {
        long lastLoadingNanos2 = System.nanoTime();
        float f = lastLoadingNanos2 - lastLoadingNanos > 500000000L ? 0.0F : (float)(lastLoadingNanos2 - lastLoadingNanos) / 1.0E9F;
        if (f == 0.0F) {
            loadingProgress = progress;
        }

        lastLoadingNanos = lastLoadingNanos2;
        loadingProgress = MenuTheme.approach(loadingProgress, Math.max(0.0F, Math.min(1.0F, progress)), f, 6.0F);
        MenuTheme.Layout layout2 = MenuTheme.layout(graphics.guiWidth(), graphics.guiHeight());
        MenuTheme.begin(graphics, layout2);
        int i = MenuTheme.accent();
        float f2 = (float)lastLoadingNanos2 / 1.0E9F;
        float f3 = 0.5F + 0.5F * (float)Math.sin(f2 * 2.4F);
        SHAPES.render186(graphics, 800.0F, 310.0F, 320.0F, 320.0F, 0.0F, MenuTheme.computeIndex11(i, 0.1F + 0.06F * f3), 3);
        SHAPES.logo(graphics, 930.0F, 440.0F, 60.0F, 255);
        float f4 = MenuTheme.measure(FontRenderer.Face.SF_MEDIUM, "Загрузка мира", 20.0F);
        MenuTheme.text(graphics, FontRenderer.Face.SF_MEDIUM, "Загрузка мира", 960.0F - f4 * 0.5F, 548.0F, 20.0F, -657672);
        SHAPES.render191(graphics, 800.0F, 572.0F, 320.0F, 6.0F, 3.0F, 536870911);
        if (determinate) {
            SHAPES.render191(graphics, 800.0F, 572.0F, Math.max(6.0F, 320.0F * loadingProgress), 6.0F, 3.0F, i);
            MenuTheme.centeredText(graphics, Math.round(loadingProgress * 100.0F) + "%", 960.0F, 606.0F, 13.0F, -7432797);
        } else {
            float obj = f2 * 0.7F % 1.0F;
            float f5 = 710.0F + 410.0F * MenuTheme.smooth(obj);
            float f6 = Math.max(800.0F, f5);
            float f7 = Math.min(1120.0F, f5 + 90.0F);
            if (f7 > f6) {
                SHAPES.render191(graphics, f6, 572.0F, f7 - f6, 6.0F, 3.0F, i);
            }
        }

        MenuTheme.end(graphics);
    }

    public static void tint(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, -2147022579);
    }

    public static void fillListBackground(GuiGraphicsExtractor graphics, int left, int top, int right, int bottom) {
        graphics.fill(left, top, right, bottom, 1073741824);
    }

    public static void drawListBorders(GuiGraphicsExtractor graphics, int left, int top, int right, int bottom) {
        graphics.fill(left, top - 1, right, top, 536870911);
        graphics.fill(left, bottom, right, bottom + 1, 536870911);
    }

    private static boolean lmb_glide_0(long nowNanos, VanillaWidgetSkin.Glide glide) {
        return nowNanos - glide.seen() > 1000000000L;
    }

    public static Predicate<VanillaWidgetSkin.Glide> makePredicate3(long l) {
        return (_p0) -> VanillaWidgetSkin.readINSTANCE5(l, (VanillaWidgetSkin.Glide)_p0);
    }

    public static boolean readINSTANCE5(long l, VanillaWidgetSkin.Glide glide) {
        return lmb_glide_0(l, glide);
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        SHAPES = instance;
        HashMap sprites2 = new HashMap();
        sprites = sprites2;
        HashMap hoverStates2 = new HashMap();
        hoverStates = hoverStates2;
        VanillaWidgetSkin.Kind button = VanillaWidgetSkin.Kind.BUTTON;
        sprite("widget/button", button, false, false, false);
        VanillaWidgetSkin.Kind button2 = VanillaWidgetSkin.Kind.BUTTON;
        sprite("widget/button_highlighted", button2, true, false, false);
        VanillaWidgetSkin.Kind button3 = VanillaWidgetSkin.Kind.BUTTON;
        sprite("widget/button_disabled", button3, false, true, false);
        VanillaWidgetSkin.Kind slider = VanillaWidgetSkin.Kind.SLIDER;
        sprite("widget/slider", slider, false, false, false);
        VanillaWidgetSkin.Kind slider2 = VanillaWidgetSkin.Kind.SLIDER;
        sprite("widget/slider_highlighted", slider2, true, false, false);
        VanillaWidgetSkin.Kind handle = VanillaWidgetSkin.Kind.HANDLE;
        sprite("widget/slider_handle", handle, false, false, false);
        VanillaWidgetSkin.Kind handle2 = VanillaWidgetSkin.Kind.HANDLE;
        sprite("widget/slider_handle_highlighted", handle2, true, false, false);
        VanillaWidgetSkin.Kind field = VanillaWidgetSkin.Kind.FIELD;
        sprite("widget/text_field", field, false, false, false);
        VanillaWidgetSkin.Kind field2 = VanillaWidgetSkin.Kind.FIELD;
        sprite("widget/text_field_highlighted", field2, true, false, false);
        VanillaWidgetSkin.Kind checkbox = VanillaWidgetSkin.Kind.CHECKBOX;
        sprite("widget/checkbox", checkbox, false, false, false);
        VanillaWidgetSkin.Kind checkbox2 = VanillaWidgetSkin.Kind.CHECKBOX;
        sprite("widget/checkbox_highlighted", checkbox2, true, false, false);
        VanillaWidgetSkin.Kind checkbox3 = VanillaWidgetSkin.Kind.CHECKBOX;
        sprite("widget/checkbox_selected", checkbox3, false, false, true);
        VanillaWidgetSkin.Kind checkbox4 = VanillaWidgetSkin.Kind.CHECKBOX;
        sprite("widget/checkbox_selected_highlighted", checkbox4, true, false, true);
        VanillaWidgetSkin.Kind tab = VanillaWidgetSkin.Kind.TAB;
        sprite("widget/tab", tab, false, false, false);
        VanillaWidgetSkin.Kind tab2 = VanillaWidgetSkin.Kind.TAB;
        sprite("widget/tab_highlighted", tab2, true, false, false);
        VanillaWidgetSkin.Kind tab3 = VanillaWidgetSkin.Kind.TAB;
        sprite("widget/tab_selected", tab3, false, false, true);
        VanillaWidgetSkin.Kind tab4 = VanillaWidgetSkin.Kind.TAB;
        sprite("widget/tab_selected_highlighted", tab4, true, false, true);
        VanillaWidgetSkin.Kind scroller = VanillaWidgetSkin.Kind.SCROLLER;
        sprite("widget/scroller", scroller, false, false, false);
        VanillaWidgetSkin.Kind scrollerTrack = VanillaWidgetSkin.Kind.SCROLLER_TRACK;
        sprite("widget/scroller_background", scrollerTrack, false, false, false);
        Map sprites3 = sprites;
        Identifier id = Identifier.withDefaultNamespace("tooltip/background");
        VanillaWidgetSkin.Kind tooltip = VanillaWidgetSkin.Kind.TOOLTIP;
        VanillaWidgetSkin.Sprite sprite2 = new VanillaWidgetSkin.Sprite(tooltip, false, false, false);
        sprites3.put(id, sprite2);
        Map sprites4 = sprites;
        Identifier id2 = Identifier.withDefaultNamespace("tooltip/frame");
        VanillaWidgetSkin.Kind tooltipFrame = VanillaWidgetSkin.Kind.TOOLTIP_FRAME;
        VanillaWidgetSkin.Sprite sprite3 = new VanillaWidgetSkin.Sprite(tooltipFrame, false, false, false);
        sprites4.put(id2, sprite3);
        HashMap glideStates2 = new HashMap();
        glideStates = glideStates2;
    }

    public record Glide(float value, long seen) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, VanillaWidgetSkin.Glide.class, "value;seen", "1:value\n1:seen");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, VanillaWidgetSkin.Glide.class, "value;seen", "1:value\n1:seen");
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(this, other, VanillaWidgetSkin.Glide.class, "value;seen", "1:value\n1:seen");
        }
    }

    public record Hover(float value, long seen) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, VanillaWidgetSkin.Hover.class, "value;seen", "1:value\n1:seen");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, VanillaWidgetSkin.Hover.class, "value;seen", "1:value\n1:seen");
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(this, other, VanillaWidgetSkin.Hover.class, "value;seen", "1:value\n1:seen");
        }
    }

    public enum Kind {
        BUTTON,
        SLIDER,
        HANDLE,
        FIELD,
        CHECKBOX,
        TAB,
        SCROLLER,
        SCROLLER_TRACK,
        TOOLTIP,
        TOOLTIP_FRAME;

        private static VanillaWidgetSkin.Kind[] $values() {
            return new VanillaWidgetSkin.Kind[]{BUTTON, SLIDER, HANDLE, FIELD, CHECKBOX, TAB, SCROLLER, SCROLLER_TRACK, TOOLTIP, TOOLTIP_FRAME};
        }
    }

    public record Sprite(VanillaWidgetSkin.Kind kind, boolean hover, boolean disabled, boolean selected) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, VanillaWidgetSkin.Sprite.class, "kind;hover;disabled;selected", "1:kind\n1:hover\n1:disabled\n1:selected");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, VanillaWidgetSkin.Sprite.class, "kind;hover;disabled;selected", "1:kind\n1:hover\n1:disabled\n1:selected");
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(this, other, VanillaWidgetSkin.Sprite.class, "kind;hover;disabled;selected", "1:kind\n1:hover\n1:disabled\n1:selected");
        }
    }
}
