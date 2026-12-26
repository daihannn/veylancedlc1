package ru.veylance.mixin;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.player.GodModeModule;
import ru.veylance.client.module.visuals.NoRenderModule;

@Mixin(Camera.class)
public abstract class CameraMixin9 {
    @Inject(method = "getMaxZoom", at = @At("HEAD"), cancellable = true)
    private void h32e19(float f, CallbackInfoReturnable<Float> cir) {
        if (NoRenderModule.hidden(NoRenderModule.Aspect.WALLS) || GodModeModule.check250()) {
            cir.setReturnValue(f);
        }

    }
}
