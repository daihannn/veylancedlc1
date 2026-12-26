package ru.veylance.mixin;

import net.minecraft.client.renderer.SkyRenderer;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.CustomFogModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.visuals.SkyShaderModule;
import ru.veylance.client.util.Exceptions;

@Mixin(SkyRenderer.class)
public abstract class SkyRendererMixin {
    private static boolean veylance$replaced() {
        SkyShaderModule skyShaderModule = (SkyShaderModule)ModuleRegistry.INSTANCE.getByClass(SkyShaderModule.class);
        return skyShaderModule != null && skyShaderModule.isValid32();
    }

    @ModifyVariable(method = "renderSkyDisc", at = @At("HEAD"), argsOnly = true)
    private Vector3fc h21167(Vector3fc vector3fc) {
        SkyShaderModule skyShaderModule = (SkyShaderModule)ModuleRegistry.INSTANCE.getByClass(SkyShaderModule.class);
        Vector3fc vector3fc2 = skyShaderModule == null ? null : skyShaderModule.resolveVector3fc2(vector3fc);
        if (vector3fc2 == null) {
            vector3fc2 = vector3fc;
        }

        CustomFogModule customFogModule = (CustomFogModule)ModuleRegistry.INSTANCE.getByClass(CustomFogModule.class);
        Vector3fc vector3fc3 = customFogModule == null ? null : customFogModule.resolveVector3fc(vector3fc2);
        return vector3fc3 == null ? vector3fc2 : vector3fc3;
    }

    @Inject(method = "renderSunriseAndSunset", at = @At("HEAD"), cancellable = true)
    private void h48b4e(CallbackInfo ci) {
        try {
            if (veylance$replaced()) {
                ci.cancel();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Inject(method = "renderSunMoonAndStars", at = @At("HEAD"), cancellable = true)
    private void h580b4(CallbackInfo ci) {
        try {
            if (veylance$replaced()) {
                ci.cancel();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
