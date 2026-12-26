package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.QueuedCommandScheduler;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin15 {
    @Inject(method = "sendCommand(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
    private void h8a4ca(String str, CallbackInfo ci) {
        if (QueuedCommandScheduler.intercept((ClientPacketListener)(Object)this, str)) {
            ci.cancel();
        }

    }
}
