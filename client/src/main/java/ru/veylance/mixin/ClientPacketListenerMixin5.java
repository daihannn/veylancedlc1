package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ServerActionCooldown;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin5 {
    @Inject(method = {"handleContainerSetSlot", "handleContainerContent", "handleSetPlayerInventory"}, at = @At("TAIL"))
    private void hf302e(CallbackInfo ci) {
        ServerActionCooldown.markAction();
    }
}
