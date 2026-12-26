package dev.veylance.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(com.mojang.blaze3d.platform.Window.class)
public class DoubleJoinerWindowMixin {
    @Shadow private boolean shouldClose;

    @Inject(method = "shouldClose", at = @At("HEAD"), cancellable = true)
    private void doublejoin$handoffInsteadOfClose(CallbackInfoReturnable<Boolean> cir) {
        if (shouldClose && dev.veylance.misc.DoubleJoiner.RemoteBridge.hasConnectedGuest()
                && !dev.veylance.misc.DoubleJoiner.RemoteBridge.allowExit()) {
            shouldClose = false;
            dev.veylance.misc.DoubleJoiner.RemoteBridge.requestExitHandoff();
            cir.setReturnValue(false);
        }
    }
}
