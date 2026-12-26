package ru.veylance.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.NoRenderModule;

@Mixin(Camera.class)
public abstract class CameraMixin6 {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void h1182c(CameraRenderState cameraRenderState, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (NoRenderModule.hidden(NoRenderModule.Aspect.EFFECTS)) {
            cameraRenderState.entityRenderState.doesMobEffectBlockSky = false;
        }
    }
}
