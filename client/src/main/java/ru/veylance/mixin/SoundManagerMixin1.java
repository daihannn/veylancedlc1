package ru.veylance.mixin;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.SoundEngine.PlayResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(SoundManager.class)
public abstract class SoundManagerMixin1 {
    @Inject(method = "play", at = @At("HEAD"), cancellable = true)
    private void h20132(SoundInstance soundInstance, CallbackInfoReturnable<PlayResult> cir) {
        ClientRuntimeAdapters.execStep1024(this, soundInstance, cir);
    }
}
