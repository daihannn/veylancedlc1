package ru.veylance.client.gui;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class AccountSwitchOverlay {
    private static final float HOLD_SECONDS = 0.12F;
    private static final float FADE_SECONDS = 0.55F;
    private static volatile long startedNanos;
    private static volatile Object accountName = "";

    private AccountSwitchOverlay() {
    }

    public static void start(String accountName) {
        startImpl(accountName);
    }

    public static void draw(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        drawImpl(graphics, deltaTracker);
    }

    public static void drawImpl(Object graphics, Object deltaTracker) {
        if (Long.compare(startedNanos, 0L) != 0) {
            long obj = System.nanoTime();
            long startedNanos2 = startedNanos;
            float f = (float)(obj - startedNanos2) / 1.0E9F;
            int i = f != 0.67F ? (!Float.isNaN(f) && !Float.isNaN(0.67F) ? Float.compare(f, 0.67F) : -1) : 0;
            if (i > 0) {
                startedNanos = 0L;
            } else if (Minecraft.getInstance().level != null) {
                int obj2 = f != 0.12F ? (!Float.isNaN(f) && !Float.isNaN(0.12F) ? Float.compare(f, 0.12F) : 1) : 0;
                float f2;
                if (obj2 <= 0) {
                    f2 = 1.0F;
                } else {
                    float obj3 = (f - 0.12F) / 0.55F;
                    f2 = 1.0F - obj3;
                }

                float obj4 = f2 * f2;
                float f3 = 2.0F * f2;
                float f4 = 3.0F - f3;
                float f5 = obj4 * f4;
                int i2 = ((GuiGraphicsExtractor)graphics).guiWidth();
                int i3 = ((GuiGraphicsExtractor)graphics).guiHeight();
                int i4 = (int)(f5 * 235.0F) << 24 | 723984;
                ((GuiGraphicsExtractor)graphics).fill(0, 0, i2, i3, i4);
                if (!((String)accountName).isEmpty()) {
                    float obj5 = 1.0F - f5;
                    float f6 = 6.0F * obj5;
                    FontRenderer.Face face = UiDrawing.face16;
                    Object accountName2 = accountName;
                    float f7 = i2 / 2.0F;
                    float f8 = i3 / 2.0F - 4.0F - f6;
                    int i5 = UiDrawing.blendColor3(-854792, f5);
                    UiDrawing.measure8((GuiGraphicsExtractor)graphics, face, (String)accountName2, f7, f8, 14.0F, i5);
                    FontRenderer.Face face2 = UiDrawing.face14;
                    float f9 = i2 / 2.0F;
                    float f10 = i3 / 2.0F + 12.0F - f6;
                    int i6 = UiDrawing.blendColor3(-6642763, f5);
                    UiDrawing.measure8((GuiGraphicsExtractor)graphics, face2, "аккаунт сменён", f9, f10, 9.0F, i6);
                }
            }
        }
    }

    public static void startImpl(Object obj) {
        Object accountName2 = obj;
        if (obj == null) {
            accountName2 = "";
        }

        accountName = accountName2;
        long startedNanos2 = System.nanoTime();
        startedNanos = startedNanos2;
    }
}
