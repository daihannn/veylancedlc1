package ru.veylance.client.module.combat.killaura;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.util.Mth;

public final class QuantizedAuraRotation {
    public static final long stamp168 = 80000000L;
    public static final long stamp169 = 170000000L;

    public void apply(AuraRotationController controller, String mode, float targetYaw, float targetPitch) {
        applyImpl(this, controller, mode, targetYaw, targetPitch);
    }

    public static void applyImpl(Object instance, Object controller, Object mode, float targetYaw, float targetPitch) {
        float rotationYawResult = AuraRotationController.rotationYawImpl(controller);
        float rotationPitchResult = AuraRotationController.rotationPitchImpl(controller);
        float f = Mth.wrapDegrees(targetYaw - rotationYawResult);
        float f2 = targetPitch - rotationPitchResult;
        if ("Random".equals(mode)) {
            ThreadLocalRandom obj = ThreadLocalRandom.current();
            float f3 = (float)obj.nextGaussian() * 0.45F;
            f += f3;
            float f4 = (float)obj.nextGaussian() * 0.3F;
            f2 += f4;
        }

        float obj2 = MouseRotationQuantizer.quantizeDelta(f);
        float f5 = rotationYawResult + obj2;
        float f6 = MouseRotationQuantizer.quantizeDelta(f2);
        float f7 = rotationPitchResult + f6;
        float f8 = -90.0F;
        float f9 = Mth.clamp(f7, f8, 90.0F);
        AuraRotationController.setRotationAnglesImpl(controller, f5, f9);
    }
}
