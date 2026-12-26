package ru.veylance.client.util;

import net.minecraft.util.Mth;

public final class FadeTransition {
    private final MillisTimer timer;
    private final int durationMillis;
    private boolean showing;

    public FadeTransition(int i) {
        this.timer = new MillisTimer();
        this.showing = true;
        this.durationMillis = i;
    }

    public float value() {
        return valueImpl(this);
    }

    public void hide() {
        hideImpl(this);
    }

    public boolean isHidden() {
        Object instance = this;
        if (((FadeTransition)instance).showing) {
            return false;
        }

        MillisTimer timer = ((FadeTransition)instance).timer;
        long durationMillis = ((FadeTransition)instance).durationMillis;
        return MillisTimer.hasElapsedImpl(timer, durationMillis);
        }

    public static void hideImpl(Object instance) {
        if (((FadeTransition)instance).showing) {
            ((FadeTransition)instance).showing = false;
            MillisTimer timer = ((FadeTransition)instance).timer;
            long durationMillis = ((FadeTransition)instance).durationMillis;
            if (MillisTimer.hasElapsedImpl(timer, durationMillis)) {
                MillisTimer.resetImpl(((FadeTransition)instance).timer);
            } else {
                MillisTimer timer2 = ((FadeTransition)instance).timer;
                double durationMillis2 = ((FadeTransition)instance).durationMillis;
                double durationMillis3 = ((FadeTransition)instance).durationMillis;
                double elapsedMillisCappedResult = MillisTimer.elapsedMillisCappedImpl(((FadeTransition)instance).timer);
                double d = calcScalar43(instance, elapsedMillisCappedResult);
                double d2 = durationMillis3 * d;
                long l = (int)(durationMillis2 - d2);
                MillisTimer.setElapsedMillisImpl(timer2, l);
            }
        }
    }

    public static float valueImpl(Object instance) {
        MillisTimer timer = ((FadeTransition)instance).timer;
        long durationMillis = ((FadeTransition)instance).durationMillis;
        if (MillisTimer.hasElapsedImpl(timer, durationMillis)) {
            boolean showing = ((FadeTransition)instance).showing;
            float f;
            if (showing) {
                f = 1.0F;
            } else {
                f = 0.0F;
            }

            return f;
        } else {
            double elapsedMillisCappedResult = MillisTimer.elapsedMillisCappedImpl(((FadeTransition)instance).timer);
            double d = calcScalar43(instance, elapsedMillisCappedResult);
            if (!((FadeTransition)instance).showing) {
                d = 1.0 - d;
            }

            return (float)d;
        }
    }

    public static double calcScalar43(Object obj, double d) {
        double durationMillis = ((FadeTransition)obj).durationMillis;
        double d2 = d / durationMillis - 1.0;
        double d3 = d2 * d2;
        return Mth.clamp(1.0 - d3, 0.0, 1.0);
    }
}
