package ru.veylance.mixin;

import net.minecraft.client.renderer.GlobalSettingsUniform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import ru.veylance.client.module.visuals.FogBlurModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(GlobalSettingsUniform.class)
public abstract class GlobalSettingsUniformMixin2 {
    @ModifyArg(
        method = "update",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putInt(I)Lcom/mojang/blaze3d/buffers/Std140Builder;", ordinal = 0),
        index = 0
    )
    private int h98e8a(int i) {
        FogBlurModule fogBlurModule = (FogBlurModule)ModuleRegistry.INSTANCE.getByClass(FogBlurModule.class);
        return fogBlurModule == null ? i : fogBlurModule.pack(i);
    }
}
