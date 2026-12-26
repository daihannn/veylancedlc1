package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.TransferState;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(ConnectScreen.class)
public abstract class ConnectScreenMixin1 {
    @Inject(method = "startConnecting", at = @At("HEAD"), cancellable = true)
    private static void h5a4f1(Screen screen, Minecraft mc, ServerAddress serverAddress, ServerData serverData, boolean flag, TransferState transferState, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep971(screen, mc, serverAddress, serverData, flag, transferState, ci);
    }
}
