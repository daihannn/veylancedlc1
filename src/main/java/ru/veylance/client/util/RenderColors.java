package ru.veylance.client.util;

import net.minecraft.util.Mth;

public final class RenderColors {
    private RenderColors() {
    }

    public static int[] themeRgbPair() {
        return ThemeManager.INSTANCE.themes().isEmpty()
            ? new int[]{16777215, 16777215}
            : new int[]{ThemeManager.INSTANCE.primaryColor() & 16777215, ThemeManager.INSTANCE.secondColor() & 16777215};
    }

    public static int mix(int i, int i2, float f) {
        int obj = Math.round(Mth.lerp(f, i >> 16 & 0xFF, i2 >> 16 & 0xFF));
        int i3 = Math.round(Mth.lerp(f, i >> 8 & 0xFF, i2 >> 8 & 0xFF));
        int i4 = Math.round(Mth.lerp(f, i & 0xFF, i2 & 0xFF));
        return obj << 16 | i3 << 8 | i4;
    }

    public static int withOpacity(float opacity, int rgb) {
        return Math.round(Mth.clamp(opacity, 0.0F, 1.0F) * 255.0F) << 24 | rgb & 16777215;
    }

    public static int pastelRgb(float hue) {
        return Mth.hsvToRgb(Mth.frac(hue), 0.55F, 1.0F) & 16777215;
    }

    public static float timePhase(long timeNanos, double cyclesPerSecond) {
        double obj = timeNanos / 1.0E9 * cyclesPerSecond;
        return (float)(obj - Math.floor(obj));
    }
}
