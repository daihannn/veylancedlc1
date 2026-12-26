package ru.veylance.mixin;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ParticleEngine.class) public class PerformanceParticlesMixin {
 @Inject(method="add(Lnet/minecraft/client/particle/Particle;)V",at=@At("HEAD"),cancellable=true)
 private void veylance$disableParticles(Particle particle,CallbackInfo ci){
  if(Boolean.getBoolean("veylance.disableParticles"))ci.cancel();
 }
}
