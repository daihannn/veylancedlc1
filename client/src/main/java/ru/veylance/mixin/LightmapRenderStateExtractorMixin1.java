package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.NoRenderModule;

@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapRenderStateExtractorMixin1 {
    @Inject(method = "extract", at = @At("RETURN"))
    private void h8101d(LightmapRenderState lightmapRenderState, float f, CallbackInfo ci) {
        if (NoRenderModule.hidden(NoRenderModule.Aspect.EFFECTS)) {
            float brightness = Math.max(0.0F, Minecraft.getInstance().options.gamma().get().floatValue());
            if (lightmapRenderState.darknessEffectScale != 0.0F || lightmapRenderState.brightness != brightness) {
                lightmapRenderState.darknessEffectScale = 0.0F;
                lightmapRenderState.brightness = brightness;
                lightmapRenderState.needsUpdate = true;
            }
        }
    }
}
