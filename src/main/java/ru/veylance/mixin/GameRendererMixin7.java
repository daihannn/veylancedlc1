package ru.veylance.mixin;

import net.minecraft.client.CameraType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.GameRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ModulePreviewAnimator;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin7 {
    @Shadow
    @Final
    private GameRenderState gameRenderState;

    @Inject(method = "extractOptions", at = @At("TAIL"))
    private void h7b9cc(CallbackInfo ci) {
        if (!ModulePreviewAnimator.INSTANCE.isCameraInactive() && this.gameRenderState.optionsRenderState.cameraType.isFirstPerson()) {
            this.gameRenderState.optionsRenderState.cameraType = CameraType.THIRD_PERSON_BACK;
        }
    }
}
