package ru.veylance.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(FishingHook.class)
public abstract class FishingHookMixin {
    @Inject(method = "pullEntity", at = @At("HEAD"), cancellable = true)
    private void h26d6c(Entity entity, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep1031(this, entity, ci);
    }
}
