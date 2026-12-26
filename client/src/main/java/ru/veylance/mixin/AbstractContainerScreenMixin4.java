package ru.veylance.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin4 {
    @Shadow
    protected Slot hoveredSlot;

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void hd3e12(KeyEvent keyEvent, CallbackInfoReturnable<Boolean> cir) {
        ClientRuntimeAdapters.execStep1018(this, keyEvent, cir);
    }
}
