package ru.veylance.mixin;

import net.minecraft.client.renderer.CloudRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.FPSBoosterModule;

@Mixin(CloudRenderer.class)
public abstract class CloudRendererMixin1 {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void hd2650(CallbackInfo ci) {
        if (FPSBoosterModule.check133()) {
            ci.cancel();
        }

    }

    @Inject(method = "renderOit", at = @At("HEAD"), cancellable = true)
    private void h8c50a(CallbackInfo ci) {
        if (FPSBoosterModule.check133()) {
            ci.cancel();
        }

    }
}
