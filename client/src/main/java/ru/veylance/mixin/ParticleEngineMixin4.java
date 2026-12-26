package ru.veylance.mixin;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.visuals.ParticlesModule;
import ru.veylance.client.util.Exceptions;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin4 {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void h25dea(
        ParticleOptions particleOptions, double d, double d2, double d3, double d4, double d5, double d6, CallbackInfoReturnable<Particle> cir
    ) {
        try {
            if (ParticlesModule.check322(particleOptions, d, d2, d3, d4, d5, d6)) {
                cir.setReturnValue(null);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
