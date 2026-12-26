package ru.veylance.client.util;

public final class CrystalFovPulse {
    private static final long DURATION_NANOS = 1800000000L;
    private static long startedNanos;
    private static float intensity;

    private CrystalFovPulse() {
    }

    public static void trigger(float strength) {
        long startedNanos2 = System.nanoTime();
        float f = current(startedNanos2);
        startedNanos = startedNanos2;
        intensity = Math.min(1.4F, Math.max(strength, f + strength * 0.5F));
    }

    private static float current(long nowNanos) {
        float obj = (float)(nowNanos - startedNanos) / 1.8E9F;
        return obj >= 1.0F ? 0.0F : intensity * (1.0F - obj);
    }

    public static float fovMultiplier() {
        if (intensity <= 0.0F) {
            return 1.0F;
        }

        float obj = (float)(System.nanoTime() - startedNanos) / 1.8E9F;
        if (obj >= 1.0F) {
            intensity = 0.0F;
            return 1.0F;
        }

        float obj2;
        if (obj < 0.16F) {
            float obj3 = obj / 0.16F;
            obj2 = -0.11F * obj3 * obj3 * (3.0F - 2.0F * obj3);
        } else {
            float obj4 = (obj - 0.16F) / 0.84F;
            obj2 = -0.11F
                + 0.11F * Math.min(1.0F, obj4 / 0.12F)
                + 0.16F * (float)Math.exp(-obj4 * 4.5F) * (float)Math.sin(Math.min(1.0F, obj4 / 0.12F) * Math.PI / 2.0 + obj4 * 9.0F);
        }

        return 1.0F + obj2 * intensity;
    }
}
