package ru.veylance.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.AutoWardenModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(Gui.class)
public abstract class GuiMixin1 {
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void h8bbbc(Screen screen, CallbackInfo ci) {
        if (screen instanceof ContainerScreen containerScreen) {
            AutoWardenModule autoWardenModule = (AutoWardenModule)ModuleRegistry.INSTANCE.getByClass(AutoWardenModule.class);
            if (autoWardenModule != null && autoWardenModule.hide_loot_screen(containerScreen)) {
                ci.cancel();
            }
        }

    }
}
