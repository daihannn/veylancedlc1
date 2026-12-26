package ru.veylance.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.movement.FlyModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(Gui.class)
public abstract class GuiMixin2 {
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void h375d1(Screen screen, CallbackInfo ci) {
        if (screen instanceof AbstractSignEditScreen) {
            FlyModule flyModule = (FlyModule)ModuleRegistry.INSTANCE.getByClass(FlyModule.class);
            if (flyModule != null && flyModule.check221()) {
                ci.cancel();
            }
        }

    }
}
