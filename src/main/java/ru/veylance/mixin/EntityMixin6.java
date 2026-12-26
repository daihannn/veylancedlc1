package ru.veylance.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.ParticlesModule;

@Mixin(Entity.class)
public abstract class EntityMixin6 {
    @Inject(method = "spawnSprintParticle", at = @At("HEAD"), cancellable = true)
    private void h7df50(CallbackInfo ci) {
        if (ParticlesModule.check321((Entity)(Object)this)) {
            ci.cancel();
        }

    }
}
