package ru.veylance.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(Gui.class)
public abstract class GuiMixin6 {
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void h5e321(Screen screen, CallbackInfo ci) {
        if (screen instanceof InventoryScreen) {
            InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)ModuleRegistry.INSTANCE.getByClass(InventoryMoveModule.class);
            if (inventoryMoveModule != null && inventoryMoveModule.check227()) {
                ci.cancel();
            }
        }

    }
}
