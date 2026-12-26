package ru.veylance.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.WeakResetCallbacks;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin3 {
    @Inject(method = "handleAccumulatedMovement", at = @At("HEAD"))
    private void he6003(CallbackInfo ci) {
        WeakResetCallbacks.runAll();
    }
}
