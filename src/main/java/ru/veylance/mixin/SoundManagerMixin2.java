package ru.veylance.mixin;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.SoundEngine.PlayResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.player.KTLeaveModule;
import ru.veylance.client.util.Exceptions;

@Mixin(SoundManager.class)
public abstract class SoundManagerMixin2 {
    @Inject(method = "play", at = @At("HEAD"), cancellable = true)
    private void h37028(SoundInstance soundInstance, CallbackInfoReturnable<PlayResult> cir) {
        try {
            if (KTLeaveModule.check260(soundInstance.getIdentifier())) {
                cir.setReturnValue(PlayResult.NOT_STARTED);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
