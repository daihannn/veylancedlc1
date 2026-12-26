package ru.veylance.client.util;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.gui.MenuTheme;

import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;

public final class TooltipAnimation {
    private static final GuiShapeRenderer SHAPES;
    private static final long ENTER_DURATION_NANOS = 180000000L;
    private static final long EXIT_DURATION_NANOS = 130000000L;
    private static final long CONTENT_RESET_NANOS = 200000000L;
    private static int contentHash;
    private static long enterStartedNanos;
    private static long lastDrawNanos;
    private static boolean drawnThisFrame;
    private static boolean replayingExit;
    private static boolean drawing;
    private static float enterProgress;
    private static float savedOpacity;
    private static float enterElapsedMillis;
    private static int componentIndex;
    private static Font cachedFont;
    private static List cachedComponents;
    private static int cachedX;
    private static int cachedY;
    private static ClientTooltipPositioner cachedPositioner;
    private static Identifier cachedTexture;
    private static boolean enabled48;

    private TooltipAnimation() {
    }

    public static boolean begin(
        GuiGraphicsExtractor graphics, Font font, List components, int x, int y, ClientTooltipPositioner positioner, Identifier texture, boolean tooltipFlag
    ) {
        if (!drawing && (ClientScreen2.active() || replayingExit)) {
            long obj = System.nanoTime();
            float f;
            if (!replayingExit) {
                int obj2 = 0;
                int i = 0;

                for (ClientTooltipComponent clientTooltipComponent : (Iterable<ClientTooltipComponent>)(Object)(components)) {
                    obj2 += clientTooltipComponent.getWidth(font);
                    i += clientTooltipComponent.getHeight(font);
                }

                int contentHash2 = Objects.hash(components.size(), obj2, i, texture);
                if (contentHash2 != contentHash || obj - lastDrawNanos > 200000000L) {
                    contentHash = contentHash2;
                    enterStartedNanos = obj;
                }

                lastDrawNanos = obj;
                drawnThisFrame = true;
                cachedFont = font;
                cachedComponents = components;
                cachedX = x;
                cachedY = y;
                cachedPositioner = positioner;
                cachedTexture = texture;
                enabled48 = tooltipFlag;
                enterProgress = Math.min(1.0F, (float)(obj - enterStartedNanos) / 1.8E8F);
                enterElapsedMillis = (float)(obj - enterStartedNanos) / 1000000.0F;
                f = MenuTheme.smooth(enterProgress);
            } else {
                enterProgress = 1.0F;
                enterElapsedMillis = Float.MAX_VALUE;
                f = MenuTheme.smooth(1.0F - (float)(obj - lastDrawNanos) / 1.3E8F);
            }

            graphics.pose().pushMatrix();
            float f2 = 0.95F + 0.05F * f;
            graphics.pose().translate(x, y + (1.0F - f) * 5.0F);
            graphics.pose().scale(f2, f2);
            graphics.pose().translate(-x, -y);
            savedOpacity = SHAPES.opacity();
            SHAPES.draw41(savedOpacity * f);
            componentIndex = 0;
            drawing = true;
            return true;
        } else {
            return false;
        }
    }

    public static void end(GuiGraphicsExtractor graphics) {
        if (drawing) {
            drawing = false;
            SHAPES.draw41(savedOpacity);
            graphics.pose().popMatrix();
        }
    }

    public static boolean isDrawing() {
        return drawing;
    }

    public static float nextComponentOpacity() {
        float obj = 40 + Math.min(componentIndex++, 8) * 35;
        return MenuTheme.smooth((enterElapsedMillis - obj) / 130.0F);
    }

    public static void finishFrame(GuiGraphicsExtractor graphics) {
        if (!drawnThisFrame && cachedComponents != null && System.nanoTime() - lastDrawNanos < 130000000L && ClientScreen2.active()) {
            replayingExit = true;

            try {
                graphics.nextStratum();
                graphics.tooltip(cachedFont, cachedComponents, cachedX, cachedY, cachedPositioner, cachedTexture, enabled48);
            } finally {
                replayingExit = false;
            }
        } else if (!drawnThisFrame && System.nanoTime() - lastDrawNanos >= 130000000L) {
            cachedComponents = null;
        }

        drawnThisFrame = false;
    }

    static {
        GuiShapeRenderer shapes = GuiShapeRenderer.INSTANCE;
        SHAPES = shapes;
    }
}
