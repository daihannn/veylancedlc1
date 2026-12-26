package ru.veylance.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.ToastManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ClientScreen2;

@Mixin(ToastManager.class)
public abstract class ToastManagerMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void h2a3d6(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ClientScreen2.render31(graphics);
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void h5c61b(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ClientScreen2.reset1();
    }
}
