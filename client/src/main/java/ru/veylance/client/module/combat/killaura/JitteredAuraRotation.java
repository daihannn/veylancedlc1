package ru.veylance.client.module.combat.killaura;

import java.util.Random;
import net.minecraft.util.Mth;

public final class JitteredAuraRotation {
    private final Random random;
    private float blendFactor;
    private float maxStepDegrees;
    private float yawJitter;
    private float pitchJitter;
    private float targetYawJitter;
    private float targetPitchJitter;
    private int blendTicksRemaining;
    private int jitterTicksRemaining;
    private boolean attackReady;

    public JitteredAuraRotation() {
        this.random = new Random();
    }

    public void setAttackReady(boolean ready) {
        setAttackReadyImpl(this, ready);
    }

    public void reset() {
        resetImpl(this);
    }

    public void apply(AuraRotationController controller, float targetYaw, float targetPitch) {
        applyImpl(this, controller, targetYaw, targetPitch);
    }

    public static void applyImpl(Object instance, Object controller, float targetYaw, float targetPitch) {
        AuraRotationController.clearSmoothVisualStateImpl(controller);
        int i = ((JitteredAuraRotation)instance).blendTicksRemaining - 1;
        ((JitteredAuraRotation)instance).blendTicksRemaining = i;
        if (i <= 0) {
            float obj = ((JitteredAuraRotation)instance).random.nextFloat() * 0.27F;
            float f = 0.38F + obj;
            ((JitteredAuraRotation)instance).blendFactor = f;
            float f2 = ((JitteredAuraRotation)instance).random.nextFloat() * 22.0F;
            float f3 = 26.0F + f2;
            ((JitteredAuraRotation)instance).maxStepDegrees = f3;
            int i2 = ((JitteredAuraRotation)instance).random.nextInt(6);
            int i3 = 3 + i2;
            ((JitteredAuraRotation)instance).blendTicksRemaining = i3;
        }

        int obj2 = ((JitteredAuraRotation)instance).jitterTicksRemaining - 1;
        ((JitteredAuraRotation)instance).jitterTicksRemaining = obj2;
        if (obj2 <= 0) {
            float obj3 = ((JitteredAuraRotation)instance).random.nextFloat();
            int i4 = obj3 != 0.15F ? (!Float.isNaN(obj3) && !Float.isNaN(0.15F) ? Float.compare(obj3, 0.15F) : 1) : 0;
            float f4;
            if (i4 < 0) {
                f4 = 2.0F;
            } else {
                f4 = 1.0F;
            }

            float obj4 = (float)((JitteredAuraRotation)instance).random.nextGaussian() * 2.6F * f4;
            ((JitteredAuraRotation)instance).targetYawJitter = obj4;
            float f5 = (float)((JitteredAuraRotation)instance).random.nextGaussian() * 1.6F * f4;
            ((JitteredAuraRotation)instance).targetPitchJitter = f5;
            int i5 = ((JitteredAuraRotation)instance).random.nextInt(3);
            int i6 = 1 + i5;
            ((JitteredAuraRotation)instance).jitterTicksRemaining = i6;
        }

        float obj5 = ((JitteredAuraRotation)instance).yawJitter;
        float f6 = ((JitteredAuraRotation)instance).targetYawJitter;
        float f7 = Mth.lerp(0.55F, obj5, f6);
        ((JitteredAuraRotation)instance).yawJitter = f7;
        float f8 = ((JitteredAuraRotation)instance).pitchJitter;
        float f9 = ((JitteredAuraRotation)instance).targetPitchJitter;
        float f10 = Mth.lerp(0.55F, f8, f9);
        ((JitteredAuraRotation)instance).pitchJitter = f10;
        float rotationYawResult = AuraRotationController.rotationYawImpl(controller);
        float rotationPitchResult = AuraRotationController.rotationPitchImpl(controller);
        float f11 = ((JitteredAuraRotation)instance).blendFactor;
        float f12 = ((JitteredAuraRotation)instance).random.nextFloat() * 0.3F;
        float f13 = 0.85F + f12;
        float f14 = f11 * f13;
        float f15 = ((JitteredAuraRotation)instance).maxStepDegrees;
        float f16 = 1.0F;
        if (((JitteredAuraRotation)instance).attackReady) {
            float obj6 = ((JitteredAuraRotation)instance).random.nextFloat() * 0.12F;
            f14 = 0.85F + obj6;
            f15 = 120.0F;
            f16 = 0.25F;
        }

        float obj7 = ((JitteredAuraRotation)instance).yawJitter * f16;
        float f17 = Mth.wrapDegrees(targetYaw + obj7 - rotationYawResult) * f14;
        float f18 = -f15;
        float f19 = Mth.clamp(f17, f18, f15);
        float f20 = ((JitteredAuraRotation)instance).pitchJitter * f16;
        float f21 = (targetPitch + f20 - rotationPitchResult) * f14;
        float f22 = -f15 * 0.7F;
        float f23 = f15 * 0.7F;
        float f24 = Mth.clamp(f21, f22, f23);
        float f25 = MouseRotationQuantizer.quantizeDelta(f19);
        float f26 = rotationYawResult + f25;
        float f27 = MouseRotationQuantizer.quantizeDelta(f24);
        float f28 = rotationPitchResult + f27;
        float f29 = -90.0F;
        float f30 = Mth.clamp(f28, f29, 90.0F);
        AuraRotationController.setRotationAnglesImpl(controller, f26, f30);
    }

    public static void resetImpl(Object instance) {
        ((JitteredAuraRotation)instance).blendTicksRemaining = 0;
        ((JitteredAuraRotation)instance).jitterTicksRemaining = 0;
        ((JitteredAuraRotation)instance).targetPitchJitter = 0.0F;
        ((JitteredAuraRotation)instance).targetYawJitter = 0.0F;
        ((JitteredAuraRotation)instance).pitchJitter = 0.0F;
        ((JitteredAuraRotation)instance).yawJitter = 0.0F;
    }

    public static void setAttackReadyImpl(Object instance, boolean ready) {
        ((JitteredAuraRotation)instance).attackReady = ready;
    }
}
