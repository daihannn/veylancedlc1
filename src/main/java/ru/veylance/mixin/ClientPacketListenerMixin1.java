package ru.veylance.mixin;

import net.minecraft.client.gui.screens.LevelLoadingScreen.Reason;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.api.BackgroundClientManager;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin1 {
    @Inject(method = "startWaitingForNewLevel", at = @At("HEAD"), cancellable = true)
    private void hdfe3a(LocalPlayer player, ClientLevel level, Reason reason, CallbackInfo ci) {
        if (BackgroundClientManager.check6()) {
            ci.cancel();
        }

    }

    @Inject(method = "prepareKeyPair", at = @At("HEAD"), cancellable = true)
    private void h59e95(CallbackInfo ci) {
        if (BackgroundClientManager.check6()) {
            ci.cancel();
        }

    }
}
