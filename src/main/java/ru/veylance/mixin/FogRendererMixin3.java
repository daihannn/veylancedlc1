package ru.veylance.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.visuals.NoRenderModule;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin3 {
    @Inject(method = "getFogType", at = @At("RETURN"), cancellable = true)
    private void he6b78(Camera camera, CallbackInfoReturnable<FogType> cir) {
        if (cir.getReturnValue() == FogType.LAVA && NoRenderModule.hidden(NoRenderModule.Aspect.LAVA)) {
            cir.setReturnValue(FogType.ATMOSPHERIC);
        }

    }
}
