package ru.veylance.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.FreeLookModule;

@Mixin(Entity.class)
public abstract class EntityMixin3 {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void hedaf8(double d, double d2, CallbackInfo ci) {
        if ((Object)this instanceof LocalPlayer && FreeLookModule.isValid26(d, d2)) {
            ci.cancel();
        }

    }
}
