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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.gui.EspOutlineRenderer;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin3 {
    @Shadow
    @Final
    private RenderTarget hud3DTarget;

    @Inject(method = "render3dHud", at = @At("HEAD"))
    private void h232bd(CameraRenderState cameraRenderState, PlayerRenderState playerRenderState, OptionsRenderState optionsRenderState, boolean flag, CallbackInfo ci) {
        EspOutlineRenderer.reset46(flag ? this.hud3DTarget : null);
    }
}
