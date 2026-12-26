package ru.veylance.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin2 {
    @Unique
    public boolean veylance$dragging;
    @Unique
    public double veylance$mouseX;
    @Unique
    public double veylance$mouseY;
    @Unique
    public long veylance$lastClick;
    @Unique
    public int veylance$slot = -1;
    @Unique
    public boolean veylance$done;

    @Shadow
    protected abstract void slotClicked(Slot slot, int i, int i2, ContainerInput containerInput);

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void h85e0f(MouseButtonEvent mouseButtonEvent, boolean flag, CallbackInfoReturnable<Boolean> cir) {
        if (mouseButtonEvent.button() == 1 && this.veylance$active()) {
            this.veylance$dragging = true;
            this.veylance$slot = -1;
            this.veylance$mouseX = mouseButtonEvent.x();
            this.veylance$mouseY = mouseButtonEvent.y();
            if (this.veylance$quickMove(true)) {
                cir.setReturnValue(true);
            }
        }

    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void h101b1(MouseButtonEvent mouseButtonEvent, double d, double d2, CallbackInfoReturnable<Boolean> cir) {
        if (mouseButtonEvent.button() == 1 && this.veylance$dragging && this.veylance$active()) {
            this.veylance$mouseX = mouseButtonEvent.x();
            this.veylance$mouseY = mouseButtonEvent.y();
            this.veylance$quickMove(false);
            cir.setReturnValue(true);
        }

    }

    @Inject(method = "mouseReleased", at = @At("HEAD"))
    private void h9038c(MouseButtonEvent mouseButtonEvent, CallbackInfoReturnable<Boolean> cir) {
        ClientRuntimeAdapters.execStep999(this, mouseButtonEvent, cir);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void h2fbab(CallbackInfo ci) {
        if (this.veylance$dragging && this.veylance$active()) {
            this.veylance$quickMove(false);
        }
    }

    @Unique
    private boolean veylance$active() {
        return ClientRuntimeAdapters.evalCheck539(this);
    }

    @Unique
    private boolean veylance$quickMove(boolean flag) {
        return ClientRuntimeAdapters.evalCheck490(this, flag);
    }
}
