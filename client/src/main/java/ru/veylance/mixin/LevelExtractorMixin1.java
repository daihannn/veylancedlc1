package ru.veylance.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.NoRenderModule;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin1 {
    @Inject(method = "extractPlayerState", at = @At("RETURN"))
    private void hebf5b(Camera camera, DeltaTracker deltaTracker, float f, PlayerRenderState playerRenderState, CallbackInfo ci) {
        if (NoRenderModule.hidden(NoRenderModule.Aspect.EFFECTS)) {
            playerRenderState.nauseaEffectIntensity = 0.0F;
        }
    }
}
