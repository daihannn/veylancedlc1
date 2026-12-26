package ru.veylance.mixin;

import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.FogBlurModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.PostFogVisuals;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin1 {
    @Shadow
    @Final
    private List<Identifier> requestedPostEffects;

    @Inject(method = "update", at = @At("TAIL"))
    private void hdb341(DeltaTracker deltaTracker, CallbackInfo ci) {
        FogBlurModule fogBlurModule = (FogBlurModule)ModuleRegistry.INSTANCE.getByClass(FogBlurModule.class);
        if (fogBlurModule != null && fogBlurModule.isActiveOrFading()) {
            this.requestedPostEffects.add(Identifier.fromNamespaceAndPath("veylance", "fog_blur"));
        }
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;applyPostEffects()V", shift = Shift.AFTER))
    private void h40c40(CallbackInfo ci) {
        PostFogVisuals.draw();
    }
}
