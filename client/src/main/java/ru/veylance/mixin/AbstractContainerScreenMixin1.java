package ru.veylance.mixin;

import java.util.Set;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin1 {
    @Shadow
    protected Slot hoveredSlot;
    @Shadow
    protected boolean isQuickCrafting;
    @Shadow
    @Final
    protected Set<Slot> quickCraftSlots;

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void hb63ca(MouseButtonEvent mouseButtonEvent, boolean flag, CallbackInfoReturnable<Boolean> cir) {
        ClientRuntimeAdapters.execStep1015(this, mouseButtonEvent, flag, cir);
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void h0bb7f(double d, double d2, double d3, double d4, CallbackInfoReturnable<Boolean> cir) {
        ClientRuntimeAdapters.execStep1002(this, d, d2, d3, d4, cir);
    }

    @Inject(method = "extractSlots", at = @At("HEAD"))
    private void h00b05(GuiGraphicsExtractor graphics, int i, int i2, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep1023(this, graphics, i, i2, ci);
    }

    @Inject(method = "extractSlots", at = @At("TAIL"))
    private void he9f9a(GuiGraphicsExtractor graphics, int i, int i2, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep1017(this, graphics, i, i2, ci);
    }

    @Inject(method = "extractTooltip", at = @At("TAIL"))
    private void hd307a(GuiGraphicsExtractor graphics, int i, int i2, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep977(this, graphics, i, i2, ci);
    }
}
