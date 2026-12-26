package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.AutoDuelModule;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin9 {
    @Inject(
        method = "handleOpenScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/MenuScreens;create(Lnet/minecraft/world/inventory/MenuType;Lnet/minecraft/client/Minecraft;ILnet/minecraft/network/chat/Component;)V"
        )
    )
    private void hb2de0(ClientboundOpenScreenPacket clientboundOpenScreenPacket, CallbackInfo ci) {
        AutoDuelModule obj = AutoDuelModule.active();
        if (obj != null) {
            obj.apply15(clientboundOpenScreenPacket.getContainerId(), clientboundOpenScreenPacket.getTitle().getString());
        }
    }
}
