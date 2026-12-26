package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.veylance.client.util.SodiumShaderPatches;

@Mixin(ShaderManager.class)
public abstract class ShaderManagerMixin {
    @ModifyExpressionValue(
        method = "loadShader",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/resources/Resource;readAllAsString()Ljava/lang/String;")
    )
    private static String h412a0(String string, @Local(argsOnly = true) Identifier identifier) {
        return SodiumShaderPatches.patchSource(identifier, string);
    }

    @ModifyExpressionValue(
        method = "loadInclude",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/resources/Resource;readAllAsString()Ljava/lang/String;")
    )
    private static String h24f49(String string, @Local(argsOnly = true) Identifier identifier) {
        return SodiumShaderPatches.patchSource(identifier, string);
    }
}
