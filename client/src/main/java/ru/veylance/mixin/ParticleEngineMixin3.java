package ru.veylance.mixin;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.util.Exceptions;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin3 {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void h447ee(CallbackInfoReturnable<Particle> cir) {
        try {
            if (BackgroundClientManager.check6()) {
                cir.setReturnValue(null);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void ha0cd8(Particle particle, CallbackInfo ci) {
        try {
            if (BackgroundClientManager.check6()) {
                ci.cancel();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
