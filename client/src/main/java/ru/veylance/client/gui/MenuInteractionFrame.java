package ru.veylance.client.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import ru.veylance.client.util.RecordSupport;

public final class MenuInteractionFrame {
    public static final GuiShapeRenderer SHAPES;
    public static final int count283 = -267382247;
    private final Map animationsByKey = new HashMap();
    private List previousRegions = List.of();
    private final List currentRegions = new ArrayList();
    private long lastFrameNanos;
    public final long createdNanos = System.nanoTime();
    public float mouseX;
    public float mouseY;
    public float deltaSeconds;
    public MenuTheme.Layout layout;

    public static int good() {
        return UiDrawing.computeIndex29();
    }

    public static int warn() {
        return UiDrawing.computeIndex49();
    }

    public static int danger() {
        return UiDrawing.computeIndex25();
    }

    public void begin(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        long lastFrameNanos = System.nanoTime();
        this.deltaSeconds = this.lastFrameNanos == 0L ? 0.016F : Math.min(0.05F, (float)(lastFrameNanos - this.lastFrameNanos) / 1.0E9F);
        this.lastFrameNanos = lastFrameNanos;
        this.layout = MenuTheme.layout(graphics.guiWidth(), graphics.guiHeight());
        MenuTheme.begin(graphics, this.layout);
        this.mouseX = this.layout.x(mouseX);
        this.mouseY = this.layout.y(mouseY);
        this.currentRegions.clear();
    }

    public void end(GuiGraphicsExtractor graphics) {
        this.previousRegions = List.copyOf(this.currentRegions);
        MenuTheme.end(graphics);
    }

    public float appear(float delay, float duration) {
        float obj = ((float)(System.nanoTime() - this.createdNanos) / 1.0E9F - delay) / duration;
        return MenuTheme.smooth(Math.max(0.0F, Math.min(1.0F, obj)));
    }

    public float anim(String key, float target, float speed) {
        float obj = MenuTheme.approach((Float)this.animationsByKey.getOrDefault(key, target), target, this.deltaSeconds, speed);
        this.animationsByKey.put(key, obj);
        return obj;
    }

    public boolean over(float x, float y, float width, float height) {
        return this.mouseX >= x && this.mouseX < x + width && this.mouseY >= y && this.mouseY < y + height;
    }

    public float hover(String key, float x, float y, float width, float height) {
        return this.anim("h." + key, this.over(x, y, width, height) ? 1.0F : 0.0F, 16.0F);
    }

    public void region(float x, float y, float width, float height, Runnable action) {
        this.currentRegions.add(new MenuInteractionFrame.Region(x, y, width, height, action));
    }

    public boolean click(double mouseX, double mouseY) {
        if (this.layout == null) {
            return false;
        }

        float obj = this.layout.x(mouseX);
        float f = this.layout.y(mouseY);

        for (int i = this.previousRegions.size() - 1; i >= 0; i--) {
            MenuInteractionFrame.Region obj2 = (MenuInteractionFrame.Region)this.previousRegions.get(i);
            if (obj >= obj2.x() && obj < obj2.x() + obj2.w() && f >= obj2.y() && f < obj2.y() + obj2.h()) {
                obj2.action().run();
                return true;
            }
        }

        return false;
    }

    public void button(
        GuiGraphicsExtractor graphics,
        String str,
        float f,
        float f2,
        float f3,
        float f4,
        String str2,
        String str3,
        int i,
        boolean flag,
        Runnable task
    ) {
        float obj = flag ? this.hover(str, f, f2, f3, f4) : 0.0F;
        float f5 = flag ? 1.0F : 0.45F;
        int i2;
        int i3;
        switch (i) {
            case 1:
                int obj2 = UiDrawing.accent();
                SHAPES.render186(graphics, f - 6.0F, f2 - 4.0F, f3 + 12.0F, f4 + 14.0F, 14.0F, MenuTheme.computeIndex11(obj2, (0.22F + 0.18F * obj) * f5), 3);
                i2 = UiDrawing.computeIndex30(obj);
                i3 = UiDrawing.computeIndex36();
                break;
            case 2:
                SHAPES.render186(graphics, f - 6.0F, f2 - 4.0F, f3 + 12.0F, f4 + 14.0F, 14.0F, MenuTheme.computeIndex11(danger(), (0.22F + 0.18F * obj) * f5), 3);
                i2 = UiDrawing.mix(danger(), -1, 0.12F * obj);
                i3 = UiDrawing.computeIndex36();
                break;
            default:
                i2 = UiDrawing.enabled49 ? UiDrawing.white(0.07F + 0.05F * obj) : UiDrawing.mix(-15000025, -14407629, obj);
                i3 = UiDrawing.white(0.9F);
        }

        float obj4 = SHAPES.opacity();
        SHAPES.draw41(obj4 * f5);
        SHAPES.render191(graphics, f, f2, f3, f4, 9.0F, i2);
        if (i == 0) {
            SHAPES.outline(graphics, f, f2, f3, f4, 9.0F, UiDrawing.white(0.06F + 0.04F * obj), 1.25F);
        }

        float obj3 = UiDrawing.width(i == 0 ? UiDrawing.face15 : UiDrawing.face16, str3, 13.5F);
        float f6 = str2 == null ? 0.0F : 20.0F;
        float f7 = f + (f3 - obj3 - f6) / 2.0F;
        if (str2 != null) {
            UiDrawing.icon(graphics, str2, f7, f2 + (f4 - 13.0F) / 2.0F, 13.0F, i3);
        }

        UiDrawing.text(graphics, i == 0 ? UiDrawing.face15 : UiDrawing.face16, str3, f7 + f6, f2 + f4 / 2.0F, 13.5F, i3);
        SHAPES.draw41(obj4);
        if (flag) {
            this.region(f, f2, f3, f4, task);
        }
    }

    public static void copy(String text) {
        Minecraft.getInstance().keyboardHandler.setClipboard(text);
    }

    static {
        GuiShapeRenderer shapes = GuiShapeRenderer.INSTANCE;
        SHAPES = shapes;
    }

    public record Region(float x, float y, float w, float h, Runnable action) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, MenuInteractionFrame.Region.class, "x;y;w;h;action", "1:x\n1:y\n1:w\n1:h\n1:action");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, MenuInteractionFrame.Region.class, "x;y;w;h;action", "1:x\n1:y\n1:w\n1:h\n1:action");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, MenuInteractionFrame.Region.class, "x;y;w;h;action", "1:x\n1:y\n1:w\n1:h\n1:action");
        }
    }
}
