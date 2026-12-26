package ru.veylance.client.util;

public final class TargetHealthSmoother {
    private Object targetIdentity;
    private float currentValue;

    public float update(Object targetIdentity, float targetValue, float deltaSeconds) {
        float currentValue = Float.isFinite(targetValue) ? Math.max(0.0F, Math.min(1.0F, targetValue)) : 0.0F;
        if (targetIdentity == null) {
            this.targetIdentity = null;
            this.currentValue = 0.0F;
        } else if (this.targetIdentity != targetIdentity) {
            this.targetIdentity = targetIdentity;
            this.currentValue = currentValue;
        } else if (Float.isFinite(deltaSeconds) && deltaSeconds > 0.0F) {
            this.currentValue = this.currentValue + (currentValue - this.currentValue) * (1.0F - (float)Math.exp(-deltaSeconds * 11.0F));
            if (Math.abs(currentValue - this.currentValue) < 1.0E-4F) {
                this.currentValue = currentValue;
            }
        }

        return this.currentValue;
    }

    public float value() {
        return this.currentValue;
    }
}
