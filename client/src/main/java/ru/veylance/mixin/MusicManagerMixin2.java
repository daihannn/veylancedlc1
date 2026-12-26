package ru.veylance.mixin;

import net.minecraft.client.sounds.MusicManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.util.Exceptions;

@Mixin(MusicManager.class)
public abstract class MusicManagerMixin2 {
    @Inject(method = "stopPlaying()V", at = @At("HEAD"), cancellable = true)
    private void h0276c(CallbackInfo ci) {
        try {
            if (BackgroundClientManager.check6()) {
                ci.cancel();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
