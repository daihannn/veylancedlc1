package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(Screen.class)
public abstract class ScreenMixin3 {
    @Shadow
    @Final
    protected Minecraft minecraft;

    @Inject(method = "extractPanorama", at = @At("HEAD"), cancellable = true)
    private void h3ae52(GuiGraphicsExtractor graphics, float f, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep989(this, graphics, f, ci);
    }

    @Inject(method = "extractBlurredBackground", at = @At("HEAD"), cancellable = true)
    private void hcd8eb(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep1033(this, graphics, ci);
    }

    @Inject(method = "extractMenuBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIII)V", at = @At("HEAD"), cancellable = true)
    private void he8f81(GuiGraphicsExtractor graphics, int i, int i2, int i3, int i4, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep1010(this, graphics, i, i2, i3, i4, ci);
    }
}
