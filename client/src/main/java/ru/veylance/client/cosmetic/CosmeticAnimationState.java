package ru.veylance.client.cosmetic;

import java.time.Instant;
import java.time.ZoneId;
import org.joml.Matrix4f;

public final class CosmeticAnimationState {
    private static final float CLIP_TRANSITION_DURATION = 0.25F;
    private static final long CLOCK_ORIGIN_NANOS;
    private static int zoneOffsetSeconds;
    private static long lastZoneOffsetUpdateNanos;
    private String currentClipName = "idle";
    private String previousClipName;
    private float currentClipStartedAt;
    private float previousClipStartedAt;
    private float transitionStartedAt = -10.0F;
    private float[] bonePose = new float[0];
    private float[] springAngles = new float[0];
    private float[] springVelocities = new float[0];
    private final float[] clipSample = new float[9];
    private final float[] previousClipSample = new float[9];

    public float[] update(AnimatedCosmeticAsset asset, CosmeticAnimationState.Motion motion, float time) {
        String currentClipName = motion.enabled142
            ? "glide"
            : (motion.enabled141 ? "fly" : (motion.enabled140 ? "sneak" : (motion.ratio845 > 0.6F ? "run" : (motion.ratio845 > 0.15F ? "walk" : "idle"))));
        if (asset.clip(currentClipName) == null) {
            currentClipName = asset.clip("walk") != null && currentClipName.equals("run") ? "walk" : "idle";
        }

        if (!currentClipName.equals(this.currentClipName)) {
            this.previousClipName = this.currentClipName;
            this.previousClipStartedAt = this.currentClipStartedAt;
            this.currentClipName = currentClipName;
            this.currentClipStartedAt = time;
            this.transitionStartedAt = time;
        }

        float obj = !this.currentClipName.equals("walk") && !this.currentClipName.equals("run") ? 1.0F : 0.6F + Math.min(1.2F, motion.ratio845);
        return this.evaluate(
            asset,
            this.currentClipName,
            (time - this.currentClipStartedAt) * obj,
            this.previousClipName,
            (time - this.previousClipStartedAt) * obj,
            (time - this.transitionStartedAt) / 0.25F,
            motion,
            time
        );
    }

    public float[] evaluate(
        AnimatedCosmeticAsset asset,
        String clipName,
        float clipTime,
        String previousClipName,
        float previousClipTime,
        float transitionProgress,
        CosmeticAnimationState.Motion motion,
        float time
    ) {
        int boneCount = asset.boneCount;
        if (this.bonePose.length != boneCount * 9) {
            this.bonePose = new float[boneCount * 9];
            this.springAngles = new float[boneCount * 2];
            this.springVelocities = new float[boneCount * 2];
        }

        AnimatedCosmeticAsset.Clip obj = asset.clip(clipName);
        AnimatedCosmeticAsset.Clip clip2 = previousClipName == null ? null : asset.clip(previousClipName);
        float f = !(transitionProgress >= 1.0F) && clip2 != null ? compute93(Math.max(0.0F, transitionProgress)) : 1.0F;

        for (int i = 0; i < boneCount; i++) {
            if (obj != null) {
                obj.sample(i, obj.wrap(clipTime), this.clipSample);
            } else {
                process131(this.clipSample);
            }

            if (f < 1.0F) {
                clip2.sample(i, clip2.wrap(previousClipTime), this.previousClipSample);

                for (int i2 = 0; i2 < 9; i2++) {
                    this.clipSample[i2] = this.previousClipSample[i2] + (this.clipSample[i2] - this.previousClipSample[i2]) * f;
                }
            }

            int obj2 = i * 9;

            for (int i3 = 0; i3 < 3; i3++) {
                this.bonePose[obj2 + i3] = asset.ratioArray56[i * 3 + i3] + (float)Math.toRadians(this.clipSample[i3]);
            }

            System.arraycopy(this.clipSample, 3, this.bonePose, obj2 + 3, 6);
            if (asset.driverArray[i] == AnimatedCosmeticAsset.Driver.CLOCK) {
                this.clock(asset, i);
            } else if (motion != null) {
                this.applyDriver(asset, i, motion, time);
            }
        }

        return this.bonePose;
    }

    public void add(AnimatedCosmeticAsset animatedCosmeticAsset, String str, float f, float f2) {
        AnimatedCosmeticAsset.Clip obj = animatedCosmeticAsset.clip(str);
        if (obj != null && !(f2 <= 0.0F) && this.bonePose.length == animatedCosmeticAsset.boneCount * 9) {
            float obj2 = Math.max(0.0F, Math.min(1.0F, f)) * obj.length();

            for (int i = 0; i < animatedCosmeticAsset.boneCount; i++) {
                obj.sample(i, obj2, this.clipSample);
                int i2 = i * 9;

                for (int i3 = 0; i3 < 3; i3++) {
                    this.bonePose[i2 + i3] = this.bonePose[i2 + i3] + (float)Math.toRadians(this.clipSample[i3]) * f2;
                }

                for (int i4 = 3; i4 < 6; i4++) {
                    this.bonePose[i2 + i4] = this.bonePose[i2 + i4] + this.clipSample[i4] * f2;
                }

                for (int i5 = 6; i5 < 9; i5++) {
                    this.bonePose[i2 + i5] = this.bonePose[i2 + i5] * (1.0F + (this.clipSample[i5] - 1.0F) * f2);
                }
            }
        }
    }

    private void applyDriver(AnimatedCosmeticAsset asset, int boneIndex, CosmeticAnimationState.Motion motion, float time) {
        float obj = asset.ratioArray57[boneIndex * 4];
        float f = asset.ratioArray57[boneIndex * 4 + 1];
        float f2 = asset.ratioArray57[boneIndex * 4 + 2];
        float f3 = asset.ratioArray57[boneIndex * 4 + 3];
        int i = boneIndex * 9;
        float f4 = (float) (Math.PI / 180.0);
        switch (CosmeticAnimationDriverSwitch.CASE_BY_DRIVER[asset.driverArray[boneIndex].ordinal()]) {
            case 1:
                float obj4 = obj == 0.0F ? 1.0F : obj;
                this.bonePose[i] = this.bonePose[i] + (6.0F + motion.ratio841 / 2.0F + motion.ratio840) * f4 * obj4;
                this.bonePose[i + 2] = this.bonePose[i + 2] + motion.ratio842 / 2.0F * f4 * obj4;
                this.bonePose[i + 1] = this.bonePose[i + 1] - motion.ratio842 / 2.0F * f4 * obj4 * 0.5F;
                break;
            case 2:
                this.bonePose[i] = this.bonePose[i] + Math.min(0.0F, Math.min(motion.ratio843, motion.ratio844)) * (obj == 0.0F ? 1.0F : obj);
                break;
            case 3:
                this.bonePose[i] = this.bonePose[i] + Math.max(0.0F, Math.max(motion.ratio843, motion.ratio844)) * (obj == 0.0F ? 1.0F : obj);
                break;
            case 4:
                this.updateSpring(
                    boneIndex, motion, obj == 0.0F ? 70.0F : obj, f == 0.0F ? 9.0F : f, f2 == 0.0F ? 1.0F : f2, f3 == 0.0F ? 35.0F : f3
                );
                break;
            case 5:
                float obj3 = obj == 0.0F ? 6.0F : obj;
                float f10 = f == 0.0F ? 0.5F : f;
                int i2 = Math.max(0, Math.min(2, (int)f2));
                this.bonePose[i + i2] = this.bonePose[i + i2] + (float)Math.sin((time * f10 + f3) * Math.PI * 2.0) * obj3 * f4;
                break;
            case 6:
                float obj2 = obj == 0.0F ? 0.35F : obj;
                float f5 = f == 0.0F ? 5.0F : f;
                float f6 = f2 == 0.0F ? 0.9F : f2;
                float f7 = Math.min(1.5F, motion.ratio845 + (motion.enabled141 ? 0.6F : 0.0F));
                float f8 = (float)Math.sin((time * f6 * (1.0F + f7 * 1.6F) - f3) * Math.PI * 2.0);
                float f9 = (float)Math.sin((time * f6 * 2.3F * (1.0F + f7) - f3 * 1.7F) * Math.PI * 2.0);
                this.bonePose[i] = this.bonePose[i] + ((6.0F + motion.ratio841 / 2.0F + motion.ratio840) * obj2 + f8 * f5 * (0.35F + f7)) * f4;
                this.bonePose[i + 2] = this.bonePose[i + 2] + (motion.ratio842 / 2.0F * obj2 + f9 * f5 * 0.25F * (0.2F + f7)) * f4;
        }
    }

    private void updateSpring(int boneIndex, CosmeticAnimationState.Motion motion, float stiffness, float damping, float motionScale, float maxAngle) {
        float obj = Math.min(Math.max(motion.ratio847, 0.0F), 0.05F);
        float[] floats = new float[]{
            compute92(motion.ratio841 * 0.35F * motionScale + (motion.enabled141 ? -8.0F * motionScale : 0.0F), maxAngle), compute92(-motion.ratio846 * 0.04F * motionScale, maxAngle)
        };
        int i = boneIndex * 2;
        if (obj > 0.0F) {
            for (int i2 = 0; i2 < 2; i2++) {
                float obj2 = stiffness * (floats[i2] - this.springAngles[i + i2]) - damping * this.springVelocities[i + i2];
                this.springVelocities[i + i2] = this.springVelocities[i + i2] + obj2 * obj;
                this.springAngles[i + i2] = compute92(this.springAngles[i + i2] + this.springVelocities[i + i2] * obj, maxAngle * 1.4F);
            }
        }

        this.bonePose[boneIndex * 9] = this.bonePose[boneIndex * 9] + this.springAngles[i] * (float) (Math.PI / 180.0);
        this.bonePose[boneIndex * 9 + 2] = this.bonePose[boneIndex * 9 + 2] + this.springAngles[i + 1] * (float) (Math.PI / 180.0);
    }

    private void clock(AnimatedCosmeticAsset animatedCosmeticAsset, int i) {
        int obj = (int)animatedCosmeticAsset.ratioArray57[i * 4];
        double d;
        if (obj >= 3) {
            double obj2 = (System.nanoTime() - CLOCK_ORIGIN_NANOS) / 1.0E9;
            float f = animatedCosmeticAsset.ratioArray57[i * 4 + 1];
            float f2 = animatedCosmeticAsset.ratioArray57[i * 4 + 2];
            float f3 = animatedCosmeticAsset.ratioArray57[i * 4 + 3];
            d = obj == 3 ? obj2 * f + f2 : Math.sin((obj2 * f3 + f2) * Math.PI * 2.0) * f;
        } else {
            Instant obj3 = Instant.now();
            long lastZoneOffsetUpdateNanos2 = System.nanoTime();
            if (lastZoneOffsetUpdateNanos2 - lastZoneOffsetUpdateNanos > 1000000000L || lastZoneOffsetUpdateNanos == 0L) {
                zoneOffsetSeconds = ZoneId.systemDefault().getRules().getOffset(obj3).getTotalSeconds();
                lastZoneOffsetUpdateNanos = lastZoneOffsetUpdateNanos2;
            }

            long obj4 = Math.floorMod(obj3.getEpochSecond() + zoneOffsetSeconds, 86400L);
            int i2 = (int)(obj4 / 3600L);
            int i3 = (int)(obj4 / 60L % 60L);
            double d2 = obj4 % 60L + obj3.getNano() / 1.0E9;

            d = switch (obj) {
                case 0 -> d2 * 6.0;
                case 1 -> (i3 + d2 / 60.0) * 6.0;
                default -> (i2 % 12 + i3 / 60.0 + d2 / 3600.0) * 30.0;
            };
        }

        this.bonePose[i * 9] = (float)Math.toRadians(d % 360.0);
    }

    public static Matrix4f[] resolveMatrix4f(AnimatedCosmeticAsset animatedCosmeticAsset, float[] floats, boolean flag) {
        Matrix4f[] obj = new Matrix4f[animatedCosmeticAsset.boneCount];

        for (int i = 0; i < animatedCosmeticAsset.boneCount; i++) {
            Matrix4f obj2 = animatedCosmeticAsset.boneParents[i] >= 0 ? new Matrix4f(obj[animatedCosmeticAsset.boneParents[i]]) : new Matrix4f();
            boolean flag2 = animatedCosmeticAsset.boneParents[i] < 0 && animatedCosmeticAsset.countArray22[i] >= 0;
            float f;
            float f2;
            float f3;
            if (flag2) {
                float[] obj3 = flag ? AnimatedCosmeticAsset.ratioArray53[animatedCosmeticAsset.countArray22[i]] : new float[3];
                f = obj3[0];
                f2 = obj3[1];
                f3 = obj3[2];
            } else {
                f = animatedCosmeticAsset.ratioArray55[i * 3];
                f2 = animatedCosmeticAsset.ratioArray55[i * 3 + 1];
                f3 = animatedCosmeticAsset.ratioArray55[i * 3 + 2];
            }

            int obj4 = i * 9;
            float f4 = floats == null ? animatedCosmeticAsset.ratioArray56[i * 3] : floats[obj4];
            float f5 = floats == null ? animatedCosmeticAsset.ratioArray56[i * 3 + 1] : floats[obj4 + 1];
            float f6 = floats == null ? animatedCosmeticAsset.ratioArray56[i * 3 + 2] : floats[obj4 + 2];
            obj2.translate(
                f + (floats == null ? 0.0F : floats[obj4 + 3]), f2 + (floats == null ? 0.0F : floats[obj4 + 4]), f3 + (floats == null ? 0.0F : floats[obj4 + 5])
            );
            obj2.rotateZYX(f6, f5, f4);
            if (floats != null) {
                obj2.scale(floats[obj4 + 6], floats[obj4 + 7], floats[obj4 + 8]);
            }

            obj[i] = obj2;
        }

        return obj;
    }

    private static float compute93(float f) {
        return f * f * f * (f * (f * 6.0F - 15.0F) + 10.0F);
    }

    private static float compute92(float f, float f2) {
        return Math.max(-f2, Math.min(f2, f));
    }

    private static void process131(float[] floats) {
        floats[0] = floats[1] = floats[2] = floats[3] = floats[4] = floats[5] = 0.0F;
        floats[6] = floats[7] = floats[8] = 1.0F;
    }

    static {
        long clockOriginNanos = System.nanoTime();
        CLOCK_ORIGIN_NANOS = clockOriginNanos;
    }

    public static final class Motion {
        public float ratio840;
        public float ratio841;
        public float ratio842;
        public float ratio843;
        public float ratio844;
        public float ratio845;
        public float ratio846;
        public float ratio847;
        public boolean enabled140;
        public boolean enabled141;
        public boolean enabled142;
    }
}
