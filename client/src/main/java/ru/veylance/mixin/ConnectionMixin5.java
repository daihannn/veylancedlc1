package ru.veylance.mixin;

import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.api.BackgroundClientManager;

@Mixin(Connection.class)
public abstract class ConnectionMixin5 {
    @Inject(method = "disconnect(Lnet/minecraft/network/DisconnectionDetails;)V", at = @At("HEAD"), cancellable = true)
    private void hf289a(DisconnectionDetails disconnectionDetails, CallbackInfo ci) {
        if (BackgroundClientManager.hasMatch(this)) {
            ci.cancel();
        }

    }
}
