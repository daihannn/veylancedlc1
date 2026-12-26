package ru.veylance.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.FreeCameraModule;

@Mixin(Camera.class)
public abstract class CameraMixin2 {
    @Shadow
    private boolean detached;

    @Shadow
    protected abstract void setRotation(float f, float f2);

    @Shadow
    protected abstract void setPosition(Vec3 vec);

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void h0b423(float f, CallbackInfo ci) {
        if (FreeCameraModule.invoke11()) {
            this.setRotation(FreeCameraModule.compute217(), FreeCameraModule.interpolate28());
            this.setPosition(FreeCameraModule.position(f));
            this.detached = true;
        }
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void h270b4(CameraRenderState cameraRenderState, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (FreeCameraModule.invoke11()) {
            cameraRenderState.isFirstPerson = false;
            cameraRenderState.smartCull = false;
        }
    }
}
