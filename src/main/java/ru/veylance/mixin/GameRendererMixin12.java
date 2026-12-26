package ru.veylance.mixin;

import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ClientSupport2;
import ru.veylance.client.util.ClientSupport13;
import ru.veylance.client.gui.EspOutlineRenderer;
import ru.veylance.client.gui.ShaderHandRenderer;
import ru.veylance.client.gui.WorldBlurRenderer;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin12 {
    @Inject(method = "render3dHud", at = @At("HEAD"))
    private void hbabad(CallbackInfo ci) {
        ClientSupport2.apply();
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel()V", shift = Shift.AFTER))
    private void h6c9a5(CallbackInfo ci) {
        EspOutlineRenderer.reset45();
        WorldBlurRenderer.renderRequested();
        ClientSupport13.process411();
        ShaderHandRenderer.draw();
    }
}
