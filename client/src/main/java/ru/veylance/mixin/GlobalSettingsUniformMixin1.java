package ru.veylance.mixin;

import net.minecraft.client.renderer.GlobalSettingsUniform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import ru.veylance.client.util.GlobalRenderFlags;

@Mixin(GlobalSettingsUniform.class)
public abstract class GlobalSettingsUniformMixin1 {
    @ModifyArg(
        method = "update",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putInt(I)Lcom/mojang/blaze3d/buffers/Std140Builder;", ordinal = 1),
        index = 0
    )
    private int ha6dd5(int i) {
        return i | GlobalRenderFlags.current();
    }
}
