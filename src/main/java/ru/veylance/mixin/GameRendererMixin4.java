package ru.veylance.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.BikeRideController;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin4 {
    @Inject(method = "update", at = @At("HEAD"))
    private void h3c808(DeltaTracker deltaTracker, CallbackInfo ci) {
        BikeRideController.INSTANCE.process122(deltaTracker);
    }

    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void h7292c(CameraRenderState cameraRenderState, PoseStack poseStack, CallbackInfo ci) {
        if (BikeRideController.INSTANCE.check50()) {
            ci.cancel();
        }

    }
}
