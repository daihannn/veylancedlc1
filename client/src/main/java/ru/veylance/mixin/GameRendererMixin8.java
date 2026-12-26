package ru.veylance.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.OptionsRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.gui.ShaderHandRenderer;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin8 {
    @Shadow
    @Final
    private RenderTarget mainRenderTarget;
    @Shadow
    @Final
    private RenderTarget hud3DTarget;

    @Inject(
        method = "render3dHud",
        at = @At(
            value = "INVOKE",
            shift = Shift.AFTER,
            target = "Lnet/minecraft/client/renderer/GameRenderer;renderItemInHand(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;Lcom/mojang/renderpearl/api/textures/GpuTextureView;)V"
        )
    )
    private void hf72a7(CameraRenderState cameraRenderState, PlayerRenderState playerRenderState, OptionsRenderState optionsRenderState, boolean flag, CallbackInfo ci) {
        RenderTarget obj = flag ? this.hud3DTarget : this.mainRenderTarget;
        ShaderHandRenderer.reset48(
            obj == null ? null : obj.getDepthTextureView(), this.mainRenderTarget == null ? null : this.mainRenderTarget.getColorTextureView()
        );
    }
}
