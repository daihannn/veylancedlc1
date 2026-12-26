package ru.veylance.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.gui.AuctionHelperOverlay;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin3 {
    @Inject(method = "extractSlots", at = @At("HEAD"))
    private void h654e2(GuiGraphicsExtractor graphics, int i, int i2, CallbackInfo ci) {
        AuctionHelperOverlay.render159((Screen)(Object)this, graphics);
    }

    @Inject(method = "getHoveredSlot", at = @At("HEAD"), cancellable = true)
    private void hf1e8e(double d, double d2, CallbackInfoReturnable<Slot> cir) {
        ClientRuntimeAdapters.execStep1020(this, d, d2, cir);
    }
}
