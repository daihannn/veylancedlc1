package ru.veylance.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.visuals.CustomFogModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin1 {
    @Inject(method = "setupFog", at = @At("RETURN"))
    private void h76498(Camera camera, int i, DeltaTracker deltaTracker, float f, ClientLevel level, CallbackInfoReturnable<FogData> cir) {
        if (!ModuleSuspension.isSuspended()) {
            CustomFogModule customFogModule = (CustomFogModule)ModuleRegistry.INSTANCE.getByClass(CustomFogModule.class);
            if (customFogModule != null) {
                customFogModule.apply(cir.getReturnValue(), camera, level, i * 16.0F);
            }
        }
    }
}
