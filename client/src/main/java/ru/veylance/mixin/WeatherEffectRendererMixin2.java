package ru.veylance.mixin;

import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.AtmosphereModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.Exceptions;

@Mixin(WeatherEffectRenderer.class)
public abstract class WeatherEffectRendererMixin2 {
    @Inject(
        method = "render(Lnet/minecraft/client/renderer/state/level/WeatherRenderState;Lcom/mojang/renderpearl/api/commands/RenderPass;Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void h5b02f(WeatherRenderState weatherRenderState, RenderPass renderPass, RenderPipeline renderPipeline, CallbackInfo ci) {
        try {
            AtmosphereModule atmosphereModule = (AtmosphereModule)ModuleRegistry.INSTANCE.getByClass(AtmosphereModule.class);
            if (atmosphereModule != null && atmosphereModule.check296()) {
                ci.cancel();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
