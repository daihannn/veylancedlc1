package ru.veylance.mixin;

import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.util.Exceptions;

@Mixin(Options.class)
public abstract class OptionsMixin {
    @Inject(method = "setServerRenderDistance", at = @At("HEAD"), cancellable = true)
    private void hfb58f(int i, CallbackInfo ci) {
        try {
            if (BackgroundClientManager.check6()) {
                ci.cancel();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
