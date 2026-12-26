package ru.veylance.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.api.BackgroundClientManager;

@Mixin(Gui.class)
public abstract class GuiMixin3 {
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void h2d6b1(Screen screen, CallbackInfo ci) {
        if (BackgroundClientManager.check6()) {
            ci.cancel();
        }

    }
}
