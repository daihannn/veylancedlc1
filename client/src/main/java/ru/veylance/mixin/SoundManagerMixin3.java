package ru.veylance.mixin;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.SoundEngine.PlayResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.util.Exceptions;

@Mixin(SoundManager.class)
public abstract class SoundManagerMixin3 {
    @Inject(method = "play", at = @At("HEAD"), cancellable = true)
    private void hdfcba(SoundInstance soundInstance, CallbackInfoReturnable<PlayResult> cir) {
        try {
            if (BackgroundClientManager.check6()) {
                cir.setReturnValue(PlayResult.NOT_STARTED);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Inject(method = "playDelayed", at = @At("HEAD"), cancellable = true)
    private void he5f19(SoundInstance soundInstance, int i, CallbackInfo ci) {
        try {
            if (BackgroundClientManager.check6()) {
                ci.cancel();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
