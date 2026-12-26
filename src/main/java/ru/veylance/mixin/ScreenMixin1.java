package ru.veylance.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(Screen.class)
public abstract class ScreenMixin1 {
    @Inject(method = "extractTransparentBackground", at = @At("HEAD"), cancellable = true)
    private void h5e099(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep983(this, graphics, ci);
    }
}
