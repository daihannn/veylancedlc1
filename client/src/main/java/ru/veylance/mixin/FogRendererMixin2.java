package ru.veylance.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.visuals.SkyShaderModule;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin2 {
    @Inject(method = "computeFogColor", at = @At("TAIL"))
    private void h2377b(Camera camera, float f, ClientLevel level, int i, float f2, Vector4f vector4f, CallbackInfo ci) {
        if (camera.getFluidInCamera() == FogType.NONE) {
            SkyShaderModule skyShaderModule = (SkyShaderModule)ModuleRegistry.INSTANCE.getByClass(SkyShaderModule.class);
            if (skyShaderModule != null) {
                skyShaderModule.process338(vector4f);
            }
        }
    }
}
