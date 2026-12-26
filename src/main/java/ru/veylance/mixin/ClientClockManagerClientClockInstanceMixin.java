package ru.veylance.mixin;

import net.minecraft.client.ClientClockManager.ClientClockInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.visuals.AmbienceModule;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(ClientClockInstance.class)
public abstract class ClientClockManagerClientClockInstanceMixin {
    private static AmbienceModule veylance$active() {
        return (AmbienceModule)ClientRuntimeAdapters.resolveObject755();
    }

    @Inject(method = "totalTicks", at = @At("HEAD"), cancellable = true)
    private void h35900(CallbackInfoReturnable<Long> cir) {
        AmbienceModule obj = veylance$active();
        if (obj != null) {
            cir.setReturnValue(obj.computeKey21());
        }

    }

    @Inject(method = "partialTick", at = @At("HEAD"), cancellable = true)
    private void h9683a(CallbackInfoReturnable<Float> cir) {
        AmbienceModule obj = veylance$active();
        if (obj != null) {
            cir.setReturnValue(obj.compute189());
        }

    }

    @Inject(method = "rate", at = @At("HEAD"), cancellable = true)
    private void h6a36b(CallbackInfoReturnable<Float> cir) {
        AmbienceModule obj = veylance$active();
        if (obj != null) {
            cir.setReturnValue(obj.compute190());
        }

    }

    @Inject(method = "isPaused", at = @At("HEAD"), cancellable = true)
    private void hbee42(CallbackInfoReturnable<Boolean> cir) {
        AmbienceModule obj = veylance$active();
        if (obj != null) {
            cir.setReturnValue(obj.check290());
        }

    }
}
