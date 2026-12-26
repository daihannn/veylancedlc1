package ru.veylance.client.gui;
import ru.veylance.client.util.InlineTextField;

import java.awt.Color;
import java.util.Locale;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

public final class ClickGuiColorPicker {
    public static final float ratio455 = 220.0F;
    public static final float ratio456 = 183.0F;
    private final ClickGuiScreen screen;
    private final InlineTextField hexInput = new InlineTextField("#RRGGBB", 7, ((Runnable)(() -> { ClickGuiColorPicker.writeValue147(); })));
    private float hue;
    private float saturation;
    private float brightness;
    private IntConsumer colorListener;
    private float x;
    private float y;
    private float openProgress;
    private int dragControl = -1;
    public boolean open;

    public ClickGuiColorPicker(ClickGuiScreen clickGuiScreen) {
        this.screen = clickGuiScreen;
    }

    public void open(int i, float f, float f2, IntConsumer intConsumer) {
        float[] obj = Color.RGBtoHSB(i >> 16 & 0xFF, i >> 8 & 0xFF, i & 0xFF, null);
        this.hue = obj[0];
        this.saturation = obj[1];
        this.brightness = obj[2];
        this.colorListener = intConsumer;
        this.x = f;
        this.y = f2;
        this.open = true;
        this.hexInput.set(hex(i));
    }

    public void close() {
        this.open = false;
        this.hexInput.focused = false;
        this.dragControl = -1;
    }

    public int color() {
        return 0xFF000000 | Color.HSBtoRGB(this.hue, this.saturation, this.brightness) & 16777215;
    }

    public boolean contains(float f, float f2) {
        return this.open && UiDrawing.check20(f, f2, this.x, this.y, 220.0F, 183.0F);
    }

    public void draw(GuiGraphicsExtractor graphics, float f, long l) {
        this.openProgress = UiDrawing.approach(this.openProgress, this.open ? 1.0F : 0.0F, f, 18.0F);
        if (!(this.openProgress < 0.01F)) {
            float obj = UiDrawing.guiShapeRenderer20.opacity();
            float f2 = UiDrawing.smooth(this.openProgress);
            UiDrawing.guiShapeRenderer20.draw41(obj * f2);
            float f3 = this.y - (1.0F - f2) * 4.0F;
            this.screen.floatPanel(graphics, this.x, f3, 220.0F, 183.0F, 12.0F);
            float f4 = this.x + 10.0F;
            float f5 = f3 + 10.0F;
            int i = Color.HSBtoRGB(this.hue, 1.0F, 1.0F);
            byte b = 96;

            for (int i2 = 0; i2 < b; i2++) {
                float obj2 = (i2 + 0.5F) / b;
                int i3 = UiDrawing.mix(-1, 0xFF000000 | i, obj2);
                UiDrawing.guiShapeRenderer20.render191(graphics, f4 + 200.0F * i2 / b, f5, 200.0F / b + 0.6F, 110.0F, 0.0F, i3);
            }

            graphics.pose().pushMatrix();
            graphics.pose().translate(f4, f5 + 110.0F);
            graphics.pose().scale(1.0F, -1.0F);
            UiDrawing.guiShapeRenderer20.render186(graphics, 0.0F, 0.0F, 200.0F, 110.0F, 0.0F, -16777216, 1);
            graphics.pose().popMatrix();
            UiDrawing.guiShapeRenderer20.outline(graphics, f4, f5, 200.0F, 110.0F, 4.0F, UiDrawing.line(), 1.0F);
            float f6 = f4 + 200.0F * this.saturation;
            float f7 = f5 + 110.0F * (1.0F - this.brightness);
            UiDrawing.guiShapeRenderer20.render191(graphics, f6 - 5.0F, f7 - 5.0F, 10.0F, 10.0F, 5.0F, -1);
            UiDrawing.guiShapeRenderer20.render191(graphics, f6 - 3.5F, f7 - 3.5F, 7.0F, 7.0F, 3.5F, this.color());
            float f8 = f5 + 110.0F + 8.0F;

            for (int i4 = 0; i4 < b; i4++) {
                float obj3 = (i4 + 0.5F) / b;
                UiDrawing.guiShapeRenderer20.render191(graphics, f4 + 200.0F * i4 / b, f8, 200.0F / b + 0.6F, 11.0F, 0.0F, 0xFF000000 | Color.HSBtoRGB(obj3, 1.0F, 1.0F));
            }

            UiDrawing.guiShapeRenderer20.outline(graphics, f4, f8, 200.0F, 11.0F, 5.5F, UiDrawing.line(), 1.0F);
            float f9 = f4 + 200.0F * this.hue;
            UiDrawing.guiShapeRenderer20.render191(graphics, f9 - 3.0F, f8 - 2.0F, 6.0F, 15.0F, 3.0F, -1);
            float f10 = f8 + 11.0F + 8.0F;
            UiDrawing.render40(
                graphics,
                f4,
                f10,
                200.0F,
                26.0F,
                7.0F,
                UiDrawing.computeIndex18(),
                this.hexInput.focused ? UiDrawing.mix(UiDrawing.line(), UiDrawing.computeIndex47(), 0.45F) : UiDrawing.line()
            );
            this.hexInput.draw(graphics, f4 + 9.0F, f10 + 13.0F, 140.0F, 10.5F, UiDrawing.computeIndex47(), UiDrawing.mute(), f, l);
            UiDrawing.guiShapeRenderer20.render191(graphics, f4 + 200.0F - 22.0F, f10 + 7.0F, 12.0F, 12.0F, 6.0F, this.color());
            UiDrawing.guiShapeRenderer20.draw41(obj);
            if (this.open) {
                this.screen.clickable(this.x, f3, 220.0F, 183.0F, ((Runnable)(() -> { ClickGuiColorPicker.writeValue148(); })), null);
                this.screen.clickable(f4, f5, 200.0F, 110.0F, makeRunnable8(this), null);
                this.screen.clickable(f4, f8 - 3.0F, 200.0F, 17.0F, makeRunnable9(this), null);
                this.screen.clickable(f4, f10, 200.0F, 26.0F, makeRunnable10(this), null);
            }
        }
    }

    public boolean dragging() {
        return this.dragControl >= 0;
    }

    public void drag(float f, float f2) {
        float obj = this.x + 10.0F;
        float f3 = this.y + 10.0F;
        if (this.dragControl == 0) {
            this.saturation = compute29((f - obj) / 200.0F);
            this.brightness = 1.0F - compute29((f2 - f3) / 110.0F);
        } else {
            if (this.dragControl != 1) {
                return;
            }

            this.hue = compute29((f - obj) / 200.0F);
        }

        this.apply();
    }

    public void release() {
        this.dragControl = -1;
    }

    private void apply() {
        int obj = this.color();
        if (!this.hexInput.focused) {
            this.hexInput.set(hex(obj));
        }

        if (this.colorListener != null) {
            this.colorListener.accept(obj);
        }
    }

    public boolean keyPressed(KeyEvent keyEvent) {
        if (!this.hexInput.focused) {
            return false;
        } else if (keyEvent.key() == 40 || keyEvent.key() == 88) {
            this.process49();
            this.hexInput.focused = false;
            return true;
        } else if (keyEvent.key() == 41) {
            this.hexInput.focused = false;
            return true;
        } else {
            boolean obj = this.hexInput.keyPressed(keyEvent, Minecraft.getInstance());
            this.process49();
            return obj;
        }
    }

    public boolean charTyped(CharacterEvent characterEvent) {
        if (!this.hexInput.charTyped(characterEvent)) {
            return false;
        }

        this.process49();
        return true;
    }

    public boolean typing() {
        return this.open && this.hexInput.focused;
    }

    public void blur() {
        this.hexInput.focused = false;
    }

    private void process49() {
        String obj = this.hexInput.text.strip();
        if (obj.startsWith("#")) {
            obj = obj.substring(1);
        }

        if (obj.matches("[0-9a-fA-F]{6}")) {
            int obj2 = Integer.parseInt(obj, 16);
            float[] floats = Color.RGBtoHSB(obj2 >> 16 & 0xFF, obj2 >> 8 & 0xFF, obj2 & 0xFF, null);
            this.hue = floats[0];
            this.saturation = floats[1];
            this.brightness = floats[2];
            if (this.colorListener != null) {
                this.colorListener.accept(0xFF000000 | obj2);
            }
        }

    }

    public static String hex(int i) {
        return String.format(Locale.ROOT, "#%06X", i & 16777215);
    }

    private static float compute29(float f) {
        return Math.max(0.0F, Math.min(1.0F, f));
    }

    private void lmb_draw_3() {
        this.hexInput.focused = true;
        this.hexInput.press(this.screen.ratio376);
    }

    private void lmb_draw_2() {
        this.dragControl = 1;
        this.drag(this.screen.ratio376, this.screen.ratio377);
    }

    private void lmb_draw_1() {
        this.dragControl = 0;
        this.drag(this.screen.ratio376, this.screen.ratio377);
    }

    private static void lmb_draw_0() {
    }

    private static void lmb_new_0() {
    }

    public static Runnable makeRunnable8(ClickGuiColorPicker clickGuiColorPicker) {
        return () -> { ClickGuiColorPicker.writeValue149(clickGuiColorPicker); };
    }

    public static Runnable makeRunnable9(ClickGuiColorPicker clickGuiColorPicker) {
        return () -> { ClickGuiColorPicker.writeValue150(clickGuiColorPicker); };
    }

    public static Runnable makeRunnable10(ClickGuiColorPicker clickGuiColorPicker) {
        return () -> { ClickGuiColorPicker.writeValue151(clickGuiColorPicker); };
    }

    public static void writeValue147() {
        lmb_new_0();
    }

    public static void writeValue148() {
        lmb_draw_0();
    }

    public static void writeValue149(ClickGuiColorPicker clickGuiColorPicker) {
        clickGuiColorPicker.lmb_draw_1();
    }

    public static void writeValue150(ClickGuiColorPicker clickGuiColorPicker) {
        clickGuiColorPicker.lmb_draw_2();
    }

    public static void writeValue151(ClickGuiColorPicker clickGuiColorPicker) {
        clickGuiColorPicker.lmb_draw_3();
    }

}
