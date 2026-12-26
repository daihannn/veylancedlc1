package ru.veylance.client.util;

import java.util.Random;

public final class SpinBurstAnimation {
    private static final int TURNS_PER_BURST = 3;
    private final Random random;
    private boolean armed;
    private float direction;
    private int turnsRemaining;
    private int stepsRemaining;
    private float remainingDegrees;

    public SpinBurstAnimation() {
        this.random = new Random();
        this.armed = true;
        this.direction = 1.0F;
    }

    public void reset() {
        resetImpl(this);
    }

    public void update(boolean trigger) {
        updateImpl(this, trigger);
    }

    public boolean active() {
        return activeImpl(this);
    }

    public float step() {
        return stepImpl(this);
    }

    public static boolean activeImpl(Object instance) {
        int turnsRemaining = ((SpinBurstAnimation)instance).turnsRemaining;
        return turnsRemaining > 0;
    }

    public static void resetImpl(Object instance) {
        ((SpinBurstAnimation)instance).armed = true;
        ((SpinBurstAnimation)instance).stepsRemaining = 0;
        ((SpinBurstAnimation)instance).turnsRemaining = 0;
        ((SpinBurstAnimation)instance).remainingDegrees = 0.0F;
    }

    public static float stepImpl(Object instance) {
        int stepsRemaining = ((SpinBurstAnimation)instance).stepsRemaining;
        float f;
        if (stepsRemaining == 1) {
            f = ((SpinBurstAnimation)instance).remainingDegrees;
        } else {
            float remainingDegrees = ((SpinBurstAnimation)instance).remainingDegrees;
            float stepsRemaining2 = ((SpinBurstAnimation)instance).stepsRemaining;
            float f2 = remainingDegrees / stepsRemaining2;
            float f3 = ((SpinBurstAnimation)instance).random.nextFloat() * 0.9F;
            float f4 = 0.55F + f3;
            f = f2 * f4;
        }

        float remainingDegrees2 = ((SpinBurstAnimation)instance).remainingDegrees - f;
        ((SpinBurstAnimation)instance).remainingDegrees = remainingDegrees2;
        int stepsRemaining3 = ((SpinBurstAnimation)instance).stepsRemaining - 1;
        ((SpinBurstAnimation)instance).stepsRemaining = stepsRemaining3;
        if (stepsRemaining3 <= 0) {
            int turnsRemaining = ((SpinBurstAnimation)instance).turnsRemaining - 1;
            ((SpinBurstAnimation)instance).turnsRemaining = turnsRemaining;
            if (turnsRemaining > 0) {
                execStep368(instance);
            }
        }

        return f;
    }

    public static void updateImpl(Object instance, boolean trigger) {
        boolean obj = trigger;
        if (obj && ((SpinBurstAnimation)instance).armed && ((SpinBurstAnimation)instance).turnsRemaining == 0) {
            ((SpinBurstAnimation)instance).armed = false;
            boolean flag = ((SpinBurstAnimation)instance).random.nextBoolean();
            float direction;
            if (flag) {
                direction = 1.0F;
            } else {
                direction = -1.0F;
            }

            ((SpinBurstAnimation)instance).direction = direction;
            ((SpinBurstAnimation)instance).turnsRemaining = 3;
            execStep368(instance);
        }

        if (!obj && ((SpinBurstAnimation)instance).turnsRemaining == 0) {
            ((SpinBurstAnimation)instance).armed = true;
        }
    }

    public static void execStep368(Object obj) {
        float direction = ((SpinBurstAnimation)obj).direction;
        float remainingDegrees = 360.0F * direction;
        ((SpinBurstAnimation)obj).remainingDegrees = remainingDegrees;
        int i = ((SpinBurstAnimation)obj).random.nextInt(6);
        int stepsRemaining = 2 + i;
        ((SpinBurstAnimation)obj).stepsRemaining = stepsRemaining;
    }
}
