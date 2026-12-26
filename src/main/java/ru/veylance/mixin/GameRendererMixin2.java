package ru.veylance.mixin;

import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import ru.veylance.client.module.visuals.CameraSettingsModule;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin2 {
    @ModifyArgs(method = "render3dHud", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Projection;setupPerspective(FFFFF)V"))
    private void ha1cde(Args args) {
        float obj = args.<Float>get(3);
        float f = args.<Float>get(4);
        args.set(3, CameraSettingsModule.compute201(obj, f));
    }
}
