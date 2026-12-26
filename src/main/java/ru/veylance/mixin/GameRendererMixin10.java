package ru.veylance.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.NoRenderModule;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin10 {
    @Inject(method = {"bobHurt", "bobView"}, at = @At("HEAD"), cancellable = true)
    private void hc04cc(CameraRenderState cameraRenderState, PoseStack poseStack, CallbackInfo ci) {
        if (NoRenderModule.hidden(NoRenderModule.Aspect.SHAKE)) {
            ci.cancel();
        }

    }
}
