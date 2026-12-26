package ru.veylance.mixin;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.visuals.NoRenderModule;
import ru.veylance.client.util.Exceptions;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin1 {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void h495e0(
        ParticleOptions particleOptions, double d, double d2, double d3, double d4, double d5, double d6, CallbackInfoReturnable<Particle> cir
    ) {
        try {
            ParticleType type = particleOptions.getType();
            if ((
                    type == ParticleTypes.ENTITY_EFFECT
                        || type == ParticleTypes.EFFECT
                        || type == ParticleTypes.INSTANT_EFFECT
                        || type == ParticleTypes.WITCH
                        || type == ParticleTypes.ELDER_GUARDIAN
                        || type == ParticleTypes.RAID_OMEN
                        || type == ParticleTypes.TRIAL_OMEN
                )
                && NoRenderModule.hidden(NoRenderModule.Aspect.EFFECTS)) {
                cir.setReturnValue(null);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
