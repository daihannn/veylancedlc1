package ru.veylance.mixin;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.FPSBoosterModule;
import ru.veylance.client.util.Exceptions;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin2 {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void h0042f(Particle particle, CallbackInfo ci) {
        try {
            if (!FPSBoosterModule.check131(particle)) {
                ci.cancel();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
