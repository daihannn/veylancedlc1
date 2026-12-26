package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ServerTickRate;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin6 {
    @Inject(method = "handleSetTime", at = @At("TAIL"))
    private void h13173(ClientboundSetTimePacket clientboundSetTimePacket, CallbackInfo ci) {
        ServerTickRate.onTimePacket();
    }
}
