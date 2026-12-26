package ru.veylance.mixin;

import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.FullBrightModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapRenderStateExtractorMixin2 {
    @Inject(method = "extract", at = @At("RETURN"))
    private void h5e8e1(LightmapRenderState lightmapRenderState, float f, CallbackInfo ci) {
        if (lightmapRenderState.needsUpdate) {
            FullBrightModule fullBrightModule = (FullBrightModule)ModuleRegistry.INSTANCE.getByClass(FullBrightModule.class);
            if (fullBrightModule != null) {
                float nightVisionEffectIntensity = fullBrightModule.compute220(lightmapRenderState.skyFactor);
                if (nightVisionEffectIntensity > lightmapRenderState.nightVisionEffectIntensity) {
                    lightmapRenderState.nightVisionEffectIntensity = nightVisionEffectIntensity;
                }
            }
        }
    }
}
