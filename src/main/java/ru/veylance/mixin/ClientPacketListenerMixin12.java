package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ClientCommandManager;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.module.misc.UnhookModule;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin12 {
    @Inject(method = "sendChat", at = @At("HEAD"), cancellable = true)
    private void hcc68d(String str, CallbackInfo ci) {
        if (ModuleSuspension.isSuspended() && UnhookModule.check151(str)) {
            ci.cancel();
        } else if (!ModuleSuspension.isSuspended() && ClientCommandManager.isLocal(str)) {
            ci.cancel();
            ClientCommandManager.INSTANCE.execute(str);
        }

    }
}
