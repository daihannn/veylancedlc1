package ru.veylance.client.hud;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.gui.GuiShapeRenderer;

import java.util.Objects;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class HudEditorScreen extends Screen {
    private final Screen parent;
    private HudSettings.Widget dragged;
    private HudSettings.Widget outlined;
    private float offsetX;
    private float offsetY;
    private HudSnapSolver.Result alignment;
    private final HudDragTrail trail = new HudDragTrail();

    public HudEditorScreen(Screen screen) {
        super(Component.literal("Редактор интерфейса Veylance"));
        this.parent = screen;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int i, int i2, float f) {
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        int i3 = graphics.guiWidth();
        int i4 = graphics.guiHeight();
        instance.box(graphics, 0.0F, 0.0F, i3, i4, 0.0F, GuiShapeRenderer.Style.ACCENT_DIM, 28, 0);
        float f2 = HudRenderer.scale(i3, i4);
        graphics.pose().pushMatrix();
        graphics.pose().scale(f2, f2);
        this.recordTrail();
        this.trail.draw(graphics);
        instance.box(graphics, 772.0F, 1016.0F, 377.0F, 43.0F, 13.0F, GuiShapeRenderer.Style.BACKGROUND, 240, 1);
        instance.text(graphics, FontRenderer.Face.SUISSE_MEDIUM, "Перетаскивайте • Esc — сохранить и выйти", 796.0F, 1029.0F, 15.0F, -1073741825);

        for (HudSettings.Widget widget : HudSettings.Widget.values()) {
            if (HudSettings.INSTANCE.active(widget)) {
                float obj = HudRenderer.INSTANCE.widgetX(widget);
                float f3 = HudRenderer.INSTANCE.widgetY(widget);
                float f4 = HudRenderer.INSTANCE.widgetWidth(this.minecraft, widget);
                float f5 = HudRenderer.widgetHeight(this.minecraft, widget);
                float f6 = widget == this.outlined ? this.trail.opacity(System.nanoTime()) : 0.0F;
                HudSnapGuideRenderer.draw(graphics, widget == this.outlined ? this.alignment : null, obj, f3, f4, f5, 0.45F + 0.55F * f6, f6);
            }
        }

        graphics.pose().popMatrix();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean flag) {
        if (mouseButtonEvent.button() != 1) {
            return false;
        }

        float obj = HudRenderer.scale(this.width, this.height);
        float f = (float)mouseButtonEvent.x() / obj;
        float f2 = (float)mouseButtonEvent.y() / obj;
        HudSettings.Widget[] widgetArr = HudSettings.Widget.values();

        for (int i = widgetArr.length - 1; i >= 0; i--) {
            HudSettings.Widget obj2 = widgetArr[i];
            if (HudSettings.INSTANCE.active(obj2)) {
                float obj3 = HudRenderer.INSTANCE.widgetX(obj2);
                float f3 = HudRenderer.INSTANCE.widgetY(obj2);
                if (f >= obj3
                    && f <= obj3 + HudRenderer.INSTANCE.widgetWidth(this.minecraft, obj2)
                    && f2 >= f3
                    && f2 <= f3 + HudRenderer.widgetHeight(this.minecraft, obj2)) {
                    this.dragged = obj2;
                    this.outlined = obj2;
                    this.alignment = null;
                    this.offsetX = f - obj3;
                    this.offsetY = f2 - f3;
                    this.trail.begin(obj3, f3, HudRenderer.INSTANCE.widgetWidth(this.minecraft, obj2), HudRenderer.widgetHeight(this.minecraft, obj2));
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent mouseButtonEvent, double d, double d2) {
        if (this.dragged == null) {
            return false;
        }

        float obj = HudRenderer.scale(this.width, this.height);
        float f = (float)mouseButtonEvent.x() / obj;
        float f2 = (float)mouseButtonEvent.y() / obj;
        Minecraft minecraft = this.minecraft;
        HudSettings.Widget dragged = this.dragged;
        float f3 = f - this.offsetX;
        float f4 = f2 - this.offsetY;
        int width = this.width;
        int height = this.height;
        HudRenderer instance = HudRenderer.INSTANCE;
        Objects.requireNonNull(HudRenderer.INSTANCE);
        ToDoubleFunction toDoubleFunction = makeToDoubleFunction4(instance);
        HudRenderer instance2 = HudRenderer.INSTANCE;
        Objects.requireNonNull(HudRenderer.INSTANCE);
        this.alignment = HudSnapGuideRenderer.snap(minecraft, dragged, f3, f4, width, height, toDoubleFunction, makeToDoubleFunction5(instance2));
        HudSettings.INSTANCE.move(this.dragged, this.alignment.x(), this.alignment.y());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
        if (this.dragged != null && mouseButtonEvent.button() == 1) {
            HudSettings.INSTANCE.save();
            this.recordTrail();
            this.trail.end();
            this.dragged = null;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void onClose() {
        if (this.dragged != null) {
            HudSettings.INSTANCE.save();
            this.recordTrail();
            this.trail.end();
            this.dragged = null;
            this.alignment = null;
        }

        this.minecraft.gui.setScreen(this.parent);
    }

    private void recordTrail() {
        if (this.dragged != null) {
            this.trail
                .record(
                    HudRenderer.INSTANCE.widgetX(this.dragged),
                    HudRenderer.INSTANCE.widgetY(this.dragged),
                    HudRenderer.INSTANCE.widgetWidth(this.minecraft, this.dragged),
                    HudRenderer.widgetHeight(this.minecraft, this.dragged)
                );
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    public static ToDoubleFunction makeToDoubleFunction4(HudRenderer hudRenderer) {
        return (_p0) -> hudRenderer.widgetX((HudSettings.Widget)_p0);
    }

    public static ToDoubleFunction makeToDoubleFunction5(HudRenderer hudRenderer) {
        return (_p0) -> hudRenderer.widgetY((HudSettings.Widget)_p0);
    }

}
