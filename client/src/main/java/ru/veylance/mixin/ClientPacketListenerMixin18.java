package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.AncientBotModule;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin18 {
    @Inject(method = "handleExplosion", at = @At("TAIL"))
    private void hb2ea6(ClientboundExplodePacket clientboundExplodePacket, CallbackInfo ci) {
        if (Minecraft.getInstance().getConnection() == (Object)this) {
            AncientBotModule.onExplosion(clientboundExplodePacket);
        }
    }
}
