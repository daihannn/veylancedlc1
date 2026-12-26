package ru.veylance.client.hud;


public final class HudVitalsAnimation {
    public static final HudVitalsAnimation INSTANCE;
    public static final float DURATION_SECONDS = 0.22F;
    private final HudVitalsAnimation.Value healthValue = new HudVitalsAnimation.Value();
    private final HudVitalsAnimation.Value maxHealthValue = new HudVitalsAnimation.Value();
    private final HudVitalsAnimation.Value absorptionValue = new HudVitalsAnimation.Value();
    private final HudVitalsAnimation.Value foodValue = new HudVitalsAnimation.Value();
    private final HudVitalsAnimation.Value saturationValue = new HudVitalsAnimation.Value();
    private Object playerIdentity;
    private Object levelIdentity;
    private boolean initialized;

    public void update(Object player, Object level, float health, float maxHealth, float absorption, float food, float saturation, float deltaSeconds) {
        if (player != null && level != null) {
            float obj = finiteNonNegative(health);
            float f = finiteNonNegative(maxHealth);
            float f2 = finiteNonNegative(absorption);
            float f3 = Math.min(20.0F, finiteNonNegative(food));
            float f4 = Math.min(20.0F, finiteNonNegative(saturation));
            if (this.initialized && this.playerIdentity == player && this.levelIdentity == level) {
                float obj2 = Float.isFinite(deltaSeconds) ? Math.max(0.0F, Math.min(deltaSeconds, 0.22F)) : 0.0F;
                HudVitalsAnimation.Value.writeValue482(this.healthValue, obj, obj2);
                HudVitalsAnimation.Value.writeValue482(this.maxHealthValue, f, obj2);
                HudVitalsAnimation.Value.writeValue482(this.absorptionValue, f2, obj2);
                HudVitalsAnimation.Value.writeValue482(this.foodValue, f3, obj2);
                HudVitalsAnimation.Value.writeValue482(this.saturationValue, f4, obj2);
            } else {
                this.playerIdentity = player;
                this.levelIdentity = level;
                this.initialized = true;
                HudVitalsAnimation.Value.writeValue479(this.healthValue, obj);
                HudVitalsAnimation.Value.writeValue479(this.maxHealthValue, f);
                HudVitalsAnimation.Value.writeValue479(this.absorptionValue, f2);
                HudVitalsAnimation.Value.writeValue479(this.foodValue, f3);
                HudVitalsAnimation.Value.writeValue479(this.saturationValue, f4);
            }
        } else {
            this.reset();
        }
    }

    public float health() {
        return HudVitalsAnimation.Value.readCurrent(this.healthValue);
    }

    public float maxHealth() {
        return HudVitalsAnimation.Value.readCurrent(this.maxHealthValue);
    }

    public float absorption() {
        return HudVitalsAnimation.Value.readCurrent(this.absorptionValue);
    }

    public float food() {
        return HudVitalsAnimation.Value.readCurrent(this.foodValue);
    }

    public float saturation() {
        return HudVitalsAnimation.Value.readCurrent(this.saturationValue);
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    public boolean isMoving() {
        return HudVitalsAnimation.Value.readValue742(this.healthValue)
            || HudVitalsAnimation.Value.readValue742(this.maxHealthValue)
            || HudVitalsAnimation.Value.readValue742(this.absorptionValue)
            || HudVitalsAnimation.Value.readValue742(this.foodValue)
            || HudVitalsAnimation.Value.readValue742(this.saturationValue);
    }

    public void reset() {
        this.playerIdentity = null;
        this.levelIdentity = null;
        this.initialized = false;
        HudVitalsAnimation.Value.writeValue479(this.healthValue, 0.0F);
        HudVitalsAnimation.Value.writeValue479(this.maxHealthValue, 0.0F);
        HudVitalsAnimation.Value.writeValue479(this.absorptionValue, 0.0F);
        HudVitalsAnimation.Value.writeValue479(this.foodValue, 0.0F);
        HudVitalsAnimation.Value.writeValue479(this.saturationValue, 0.0F);
    }

    public static float iconAmount(float value, int iconIndex) {
        return Math.max(0.0F, Math.min(2.0F, finiteNonNegative(value) - iconIndex * 2.0F));
    }

    private static float finiteNonNegative(float value) {
        return Float.isFinite(value) ? Math.max(0.0F, value) : 0.0F;
    }

    static {
        HudVitalsAnimation instance = new HudVitalsAnimation();
        INSTANCE = instance;
    }

    public static final class Value {
        private float start;
        private float target;
        private float current;
        private float elapsedSeconds = 0.22F;

        private void reset(float value) {
            this.start = this.target = this.current = value;
            this.elapsedSeconds = 0.22F;
        }

        private void update(float target, float deltaSeconds) {
            if (target != this.target) {
                this.start = this.current;
                this.target = target;
                this.elapsedSeconds = 0.0F;
            } else if (this.moving()) {
                this.elapsedSeconds = Math.min(0.22F, this.elapsedSeconds + deltaSeconds);
                float f = this.elapsedSeconds / 0.22F;
                float f2 = f * f * (3.0F - 2.0F * f);
                this.current = this.elapsedSeconds == 0.22F ? this.target : this.start + (this.target - this.start) * f2;
            }
        }

        private boolean moving() {
            return this.elapsedSeconds < 0.22F;
        }

        public static void writeValue479(HudVitalsAnimation.Value value, float f) {
            value.reset(f);
        }

        public static void writeValue482(HudVitalsAnimation.Value value, float f, float f2) {
            value.update(f, f2);
        }

        public static float readCurrent(HudVitalsAnimation.Value value) {
            return value.current;
        }

        public static boolean readValue742(HudVitalsAnimation.Value value) {
            return value.moving();
        }
    }
}
