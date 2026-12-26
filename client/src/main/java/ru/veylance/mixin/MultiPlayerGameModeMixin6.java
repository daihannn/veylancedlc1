package ru.veylance.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin6 {
    @Inject(method = "dropItem", at = @At("HEAD"), cancellable = true)
    private void hfac45(LocalPlayer player, boolean flag, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep1000(this, player, flag, ci);
    }
}
