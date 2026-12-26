package ru.veylance.mixin;

import net.minecraft.client.renderer.CloudRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.visuals.SkyShaderModule;

@Mixin(CloudRenderer.class)
public abstract class CloudRendererMixin2 {
    private static boolean veylance$replaced() {
        SkyShaderModule skyShaderModule = (SkyShaderModule)ModuleRegistry.INSTANCE.getByClass(SkyShaderModule.class);
        return skyShaderModule != null && skyShaderModule.isValid32();
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void h7438a(CallbackInfo ci) {
        if (veylance$replaced()) {
            ci.cancel();
        }

    }

    @Inject(method = "renderOit", at = @At("HEAD"), cancellable = true)
    private void h3b956(CallbackInfo ci) {
        if (veylance$replaced()) {
            ci.cancel();
        }

    }
}
