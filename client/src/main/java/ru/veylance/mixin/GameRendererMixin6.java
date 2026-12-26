package ru.veylance.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ClientSupport13;
import ru.veylance.client.gui.LightningImpactRenderer;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.gui.ScreenDistortionRenderer;
import ru.veylance.client.gui.TargetScanRenderer;
import ru.veylance.client.gui.WorldScanRenderer;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin6 {
    @Inject(
        method = "renderLevel",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;setProjectionMatrix(Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/ProjectionType;)V"
        )
    )
    private void hd1b69(CallbackInfo ci2, @Local(ordinal = 0) Matrix4f matrix4f) {
        LightningImpactRenderer.process387(matrix4f);
    }

    @Inject(
        method = "renderLevel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;render3dHud(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;Lnet/minecraft/client/renderer/state/OptionsRenderState;Z)V"
        )
    )
    private void h337f5(CallbackInfo ci) {
        LightningImpactRenderer.reset50();
        if (!ModuleSuspension.isSuspended()) {
            ru.veylance.client.module.visuals.AtmosphereModule.renderImported();
            ClientSupport13.process417();
            WorldScanRenderer.render();
            TargetScanRenderer.renderRequested();
            ScreenDistortionRenderer.flush();
        }
    }

    @Inject(method = "close()V", at = @At("HEAD"))
    private void hc02ff(CallbackInfo ci) {
        LightningImpactRenderer.reset49();
    }
}
