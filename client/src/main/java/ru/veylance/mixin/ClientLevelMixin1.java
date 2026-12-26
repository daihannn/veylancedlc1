package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.AtmosphereModule;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin1 {
    @Inject(method = "tickWeatherEffects", at = @At("HEAD"), cancellable = true)
    private void hdd34c(CallbackInfo ci) {
        if (AtmosphereModule.check297()) {
            ci.cancel();
        }

    }
}
