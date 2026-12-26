package ru.veylance.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ModulePreviewAnimator;

@Mixin(Camera.class)
public abstract class CameraMixin4 {
    @Shadow
    private Level level;
    @Shadow
    private Entity entity;
    @Shadow
    private boolean detached;
    @Shadow
    private float xRot;
    @Shadow
    private float yRot;

    @Shadow
    public abstract Vec3 position();

    @Shadow
    protected abstract void setRotation(float f, float f2);

    @Shadow
    protected abstract void setPosition(Vec3 vec);

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void h1f9ff(float f, CallbackInfo ci) {
        ModulePreviewAnimator.Pose obj = ModulePreviewAnimator.INSTANCE.camera(this.entity, this.level, this.position(), this.yRot, this.xRot, f);
        if (obj != null) {
            this.setRotation(obj.yaw(), obj.pitch());
            this.setPosition(obj.position());
            this.detached = ModulePreviewAnimator.INSTANCE.isCameraOutsidePlayer();
        }
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void hac7de(CameraRenderState cameraRenderState, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (ModulePreviewAnimator.INSTANCE.isCameraActive()) {
            cameraRenderState.isFirstPerson = !ModulePreviewAnimator.INSTANCE.isCameraOutsidePlayer();
        }
    }
}
