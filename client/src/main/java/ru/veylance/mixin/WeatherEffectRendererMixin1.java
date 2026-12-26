package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.FPSBoosterModule;
import ru.veylance.client.util.Exceptions;

@Mixin(WeatherEffectRenderer.class)
public abstract class WeatherEffectRendererMixin1 {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void h3f0a7(ClientLevel level, float f, Vec3 vec, WeatherRenderState weatherRenderState, CallbackInfo ci) {
        try {
            if (FPSBoosterModule.check135()) {
                weatherRenderState.reset();
                ci.cancel();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
