package ru.veylance.client.hud;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Arrays;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;

public final class HudDragController {
    private final HudRenderer renderer;
    private final float[] animatedX;
    private final float[] animatedY;
    private final HudDragTrail trail = new HudDragTrail();
    private HudSettings.Widget draggedWidget;
    private HudSettings.Widget selectedWidget;
    private float dragOffsetX;
    private float dragOffsetY;
    private float trailOpacity;
    private HudSnapSolver.Result snapResult;
    private float lastViewWidth = Float.NaN;
    private float lastViewHeight = Float.NaN;
    private float originalX;
    private float originalY;
    private final float[] dragAmounts = new float[HudSettings.Widget.values().length];
    private final float[] tiltAmounts = new float[HudSettings.Widget.values().length];

    public HudDragController(HudRenderer renderer) {
        this.renderer = renderer;
        int length = HudSettings.Widget.values().length;
        this.animatedX = new float[length];
        this.animatedY = new float[length];
        Arrays.fill(this.animatedX, Float.NaN);
        Arrays.fill(this.animatedY, Float.NaN);
    }

    public HudSettings.Widget at(Minecraft minecraft, float mouseX, float mouseY) {
        HudSettings.Widget[] widgets = HudSettings.Widget.values();

        for (int widgetIndex = widgets.length - 1; widgetIndex >= 0; widgetIndex--) {
            HudSettings.Widget widget = widgets[widgetIndex];
            if (HudSettings.INSTANCE.active(widget)) {
                float x = this.x(widget);
                float y = this.y(widget);
                if (mouseX >= x && mouseX < x + this.renderer.width(minecraft, widget) && mouseY >= y && mouseY < y + this.renderer.height(minecraft, widget)) {
                    return widget;
                }
            }
        }

        return null;
    }

    public boolean isDragging(HudSettings.Widget widget) {
        return this.draggedWidget == widget;
    }

    public HudSettings.Widget selected() {
        return this.selectedWidget;
    }

    public void select(HudSettings.Widget widget) {
        this.selectedWidget = widget;
    }

    public void shift(HudSettings.Widget widget, float deltaX) {
        if (!Float.isNaN(this.animatedX[widget.ordinal()])) {
            this.animatedX[widget.ordinal()] += deltaX;
        }
    }

    public boolean beginDrag(double mouseX, double mouseY) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && minecraft.gui.screen() instanceof ChatScreen) {
            float scale = HudRenderer.scale(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
            float hudMouseX = (float)mouseX / scale;
            float hudMouseY = (float)mouseY / scale;
            HudSettings.Widget widget = this.at(minecraft, hudMouseX, hudMouseY);
            if (widget != null) {
                this.selectedWidget = widget;
                if (HudSettings.INSTANCE.style(widget).pinned) {
                    return true;
                }

                float widgetX = this.x(widget);
                float widgetY = this.y(widget);
                this.originalX = HudSettings.INSTANCE.x(widget);
                this.originalY = HudSettings.INSTANCE.y(widget);
                this.draggedWidget = widget;
                this.selectedWidget = widget;
                this.snapResult = null;
                this.dragOffsetX = hudMouseX - widgetX;
                this.dragOffsetY = hudMouseY - widgetY;
                this.trail.begin(widgetX, widgetY, this.renderer.width(minecraft, widget), this.renderer.height(minecraft, widget));
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public void cancel() {
        if (this.draggedWidget != null) {
            HudSettings.INSTANCE.move(this.draggedWidget, this.originalX, this.originalY);
            this.trail.end();
            this.draggedWidget = null;
            this.snapResult = null;
        }
    }

    public void end() {
        if (this.draggedWidget != null) {
            Minecraft minecraft = Minecraft.getInstance();
            this.move(minecraft);
            this.recordTrail(minecraft);
            this.trail.end();
            this.draggedWidget = null;
            HudSettings.INSTANCE.save();
        }
    }

    public void update(Minecraft minecraft, float deltaSeconds) {
        if (this.draggedWidget != null) {
            if (minecraft.gui.screen() instanceof ChatScreen) {
                this.move(minecraft);
            } else {
                this.end();
            }
        }

        float positionBlend = 1.0F - (float)Math.exp(-deltaSeconds * 28.0F);
        float motionBlend = 1.0F - (float)Math.exp(-deltaSeconds * 14.0F);
        float viewWidth = HudRenderer.viewWidth(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
        float viewHeight = HudRenderer.viewHeight(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
        if (Math.abs(viewWidth - this.lastViewWidth) > 0.5F || Math.abs(viewHeight - this.lastViewHeight) > 0.5F) {
            if (!Float.isNaN(this.lastViewWidth)) {
                Arrays.fill(this.animatedX, Float.NaN);
                Arrays.fill(this.animatedY, Float.NaN);
            }

            this.lastViewWidth = viewWidth;
            this.lastViewHeight = viewHeight;
        }

        for (HudSettings.Widget widget : HudSettings.Widget.values()) {
            int widgetIndex = widget.ordinal();
            float targetX = HudSettings.INSTANCE.x(widget);
            float targetY = HudSettings.INSTANCE.y(widget);
            if (this.draggedWidget != widget) {
                float availableWidth = HudRenderer.viewWidth(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
                float availableHeight = HudRenderer.viewHeight(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
                targetX = Math.max(0.0F, Math.min(targetX, availableWidth - this.renderer.width(minecraft, widget)));
                float widgetHeight = widget == HudSettings.Widget.NOTIFICATIONS
                    ? 40.0F * this.renderer.scaleOf(widget)
                    : this.renderer.height(minecraft, widget);
                targetY = Math.max(0.0F, Math.min(targetY, availableHeight - widgetHeight));
            }

            float previousX = Float.isNaN(this.animatedX[widgetIndex]) ? targetX : this.animatedX[widgetIndex];
            float previousY = Float.isNaN(this.animatedY[widgetIndex]) ? targetY : this.animatedY[widgetIndex];
            this.animatedX[widgetIndex] = previousX + (targetX - previousX) * positionBlend;
            this.animatedY[widgetIndex] = previousY + (targetY - previousY) * positionBlend;
            this.dragAmounts[widgetIndex] = this.dragAmounts[widgetIndex]
                + ((this.draggedWidget == widget ? 1 : 0) - this.dragAmounts[widgetIndex]) * motionBlend;
            float targetTilt = deltaSeconds > 0.0F ? Math.max(-12.0F, Math.min(12.0F, (targetX - previousX) * 0.35F)) : 0.0F;
            this.tiltAmounts[widgetIndex] = this.tiltAmounts[widgetIndex] + (targetTilt - this.tiltAmounts[widgetIndex]) * motionBlend;
        }

        this.trailOpacity = this.trail.opacity(System.nanoTime());
        this.recordTrail(minecraft);
    }

    private void recordTrail(Minecraft minecraft) {
        if (this.draggedWidget != null) {
            this.trail
                .record(
                    this.x(this.draggedWidget),
                    this.y(this.draggedWidget),
                    this.renderer.width(minecraft, this.draggedWidget),
                    this.renderer.height(minecraft, this.draggedWidget)
                );
        }
    }

    public float dragAmount(HudSettings.Widget widget) {
        return this.dragAmounts[widget.ordinal()];
    }

    public float tiltAmount(HudSettings.Widget widget) {
        return this.tiltAmounts[widget.ordinal()];
    }

    public float x(HudSettings.Widget widget) {
        float animatedPosition = this.animatedX[widget.ordinal()];
        return Float.isNaN(animatedPosition) ? HudSettings.INSTANCE.x(widget) : animatedPosition;
    }

    public float y(HudSettings.Widget widget) {
        float animatedPosition = this.animatedY[widget.ordinal()];
        return Float.isNaN(animatedPosition) ? HudSettings.INSTANCE.y(widget) : animatedPosition;
    }

    public void drawUnderlay(GuiGraphicsExtractor graphics) {
    }

    public void drawGuides(GuiGraphicsExtractor graphics) {
        if (this.selectedWidget != null && !(this.trailOpacity <= 0.005F) && Minecraft.getInstance().gui.screen() instanceof ChatScreen) {
            Minecraft minecraft = Minecraft.getInstance();
            HudSnapGuideRenderer.draw(
                graphics,
                this.snapResult,
                this.x(this.selectedWidget),
                this.y(this.selectedWidget),
                this.renderer.width(minecraft, this.selectedWidget),
                this.renderer.height(minecraft, this.selectedWidget),
                this.trailOpacity
            );
        }
    }

    public void drawTrail(GuiGraphicsExtractor graphics) {
        this.trail.draw(graphics);
    }

    private void move(Minecraft minecraft) {
        if (this.draggedWidget != null) {
            float scale = HudRenderer.scale(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
            float hudMouseX = (float)minecraft.mouseHandler.getScaledXPos(minecraft.getWindow()) / scale;
            float hudMouseY = (float)minecraft.mouseHandler.getScaledYPos(minecraft.getWindow()) / scale;
            int guiScaledWidth = minecraft.getWindow().getGuiScaledWidth();
            int guiScaledHeight = minecraft.getWindow().getGuiScaledHeight();
            if (!InputConstants.isKeyDown(225) && !InputConstants.isKeyDown(229)) {
                this.snapResult = HudSnapGuideRenderer.snap(
                    minecraft,
                    this.draggedWidget,
                    hudMouseX - this.dragOffsetX,
                    hudMouseY - this.dragOffsetY,
                    guiScaledWidth,
                    guiScaledHeight,
                    makeGuiScaledHeight(this),
                    makeToDoubleFunction2(this)
                );
                HudSettings.INSTANCE.move(this.draggedWidget, this.snapResult.x(), this.snapResult.y());
            } else {
                this.snapResult = null;
                HudSettings.INSTANCE.move(this.draggedWidget, hudMouseX - this.dragOffsetX, hudMouseY - this.dragOffsetY);
            }
        }
    }

    public static ToDoubleFunction makeGuiScaledHeight(HudDragController hudDragController) {
        return (_p0) -> hudDragController.x((HudSettings.Widget)_p0);
    }

    public static ToDoubleFunction makeToDoubleFunction2(HudDragController hudDragController) {
        return (_p0) -> hudDragController.y((HudSettings.Widget)_p0);
    }

}
