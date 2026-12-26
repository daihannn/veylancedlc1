package ru.veylance.mixin;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.util.CrystalFovPulse;

@Mixin(Camera.class)
public abstract class CameraMixin5 {
    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void h5a354(float f, CallbackInfoReturnable<Float> cir) {
        float obj = CrystalFovPulse.fovMultiplier();
        if (obj != 1.0F) {
            cir.setReturnValue(cir.getReturnValueF() * obj);
        }

    }
}
