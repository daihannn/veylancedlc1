package ru.veylance.client.hud;
import ru.veylance.client.gui.GuiShapeRenderer;

import java.util.ArrayList;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class HudSnapGuideRenderer {
    private HudSnapGuideRenderer() {
    }

    public static HudSnapSolver.Result snap(
        Minecraft minecraft, HudSettings.Widget widget, float x, float y, int screenWidth, int screenHeight, ToDoubleFunction widgetX, ToDoubleFunction widgetY
    ) {
        ArrayList otherWidgets = new ArrayList();

        for (HudSettings.Widget otherWidget : HudSettings.Widget.values()) {
            if (HudSettings.INSTANCE.active(otherWidget) && otherWidget != widget) {
                otherWidgets.add(
                    new HudSnapSolver.Rect(
                        otherWidget.ordinal(),
                        (float)widgetX.applyAsDouble(otherWidget),
                        (float)widgetY.applyAsDouble(otherWidget),
                        HudRenderer.INSTANCE.width(minecraft, otherWidget),
                        HudRenderer.INSTANCE.height(minecraft, otherWidget),
                        true
                    )
                );
            }
        }

        return HudSnapSolver.snap(
            new HudSnapSolver.Rect(widget.ordinal(), x, y, HudRenderer.INSTANCE.width(minecraft, widget), HudRenderer.INSTANCE.height(minecraft, widget), true),
            x,
            y,
            HudRenderer.viewWidth(screenWidth, screenHeight),
            HudRenderer.viewHeight(screenWidth, screenHeight),
            otherWidgets,
            6.0F,
            HudSettings.INSTANCE.snapToGrid()
        );
    }

    public static void draw(GuiGraphicsExtractor graphics, HudSnapSolver.Result result, float x, float y, float width, float height, float opacity) {
        draw(graphics, result, x, y, width, height, opacity, opacity);
    }

    public static void draw(
        GuiGraphicsExtractor graphics, HudSnapSolver.Result result, float x, float y, float width, float height, float boxOpacity, float guideOpacity
    ) {
        if (!(boxOpacity <= 0.005F) || !(guideOpacity <= 0.005F)) {
            GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
            float previousOpacity = instance.opacity();
            instance.draw41(previousOpacity * Math.min(1.0F, guideOpacity));
            float hudScale = HudRenderer.scale(graphics.guiWidth(), graphics.guiHeight());
            float viewWidth = graphics.guiWidth() / hudScale;
            float viewHeight = graphics.guiHeight() / hudScale;
            float guiScale = Minecraft.getInstance().getWindow().getGuiScale();
            float pixelScale = (float)Math.hypot(graphics.pose().m00(), graphics.pose().m01()) * guiScale;
            float pixelWidth = 1.0F / Math.max(0.001F, pixelScale);
            long nowNanos = System.nanoTime();
            if (guideOpacity > 0.005F) {
                for (HudSnapSolver.OverlayGuide guide : (Iterable<HudSnapSolver.OverlayGuide>)(Object)(HudSnapSolver.overlayGuides(result, x, y, width, height, pixelWidth))) {
                    int guideArgb = (guide.snapped() ? -805306368 : -1811939328) | HudDrawing.count397 & 16777215;
                    float pixelTranslation = (guide.vertical() ? graphics.pose().m20() : graphics.pose().m21()) * guiScale;
                    float alignedPosition = ((float)Math.floor(guide.position() * pixelScale + pixelTranslation) + 0.5F - pixelTranslation) / pixelScale;
                    float extent = guide.vertical() ? viewWidth : viewHeight;
                    float clampedPosition = Math.max(pixelWidth / 2.0F, Math.min(extent - pixelWidth / 2.0F, alignedPosition));
                    float thickness = Math.max(pixelWidth * 5.0F, 4.0F);
                    if (guide.vertical()) {
                        HudDragTrail.line(graphics, clampedPosition, 0.0F, clampedPosition, viewHeight, thickness, guideArgb, nowNanos);
                    } else {
                        HudDragTrail.line(graphics, 0.0F, clampedPosition, viewWidth, clampedPosition, thickness, guideArgb, nowNanos);
                    }
                }
            }

            instance.draw41(previousOpacity * Math.min(1.0F, boxOpacity));
            instance.render186(graphics, x, y, width, height, 12.0F, 452984831, 716);
            HudDrawing.render135(graphics, x, y, width, height);
            instance.draw41(previousOpacity);
        }
    }
}
