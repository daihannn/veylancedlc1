package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.player.GodModeModule;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin11 {
    @Inject(method = "handleMovePlayer", at = @At("HEAD"))
    private void h5580b(ClientboundPlayerPositionPacket clientboundPlayerPositionPacket, CallbackInfo ci) {
        GodModeModule.process261();
    }

    @Inject(method = "handleMovePlayer", at = @At("RETURN"))
    private void h8b502(ClientboundPlayerPositionPacket clientboundPlayerPositionPacket, CallbackInfo ci) {
        GodModeModule.process259();
    }
}
