package ru.veylance.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.player.GodModeModule;
import ru.veylance.client.module.player.KTLeaveModule;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin9 {
    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void hafa4b(CameraRenderState cameraRenderState, PoseStack poseStack, CallbackInfo ci) {
        if (KTLeaveModule.check258() || GodModeModule.check251()) {
            ci.cancel();
        }

    }
}
