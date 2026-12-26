package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.ParticlesModule;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin3 {
    @Inject(method = "handleEntityEvent", at = @At("TAIL"))
    private void he19ce(ClientboundEntityEventPacket clientboundEntityEventPacket, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null) {
            ParticlesModule.process322(clientboundEntityEventPacket.getEntity(minecraft.level), clientboundEntityEventPacket.getEventId());
        }
    }

    @Inject(method = "handleDamageEvent", at = @At("TAIL"))
    private void h8516d(ClientboundDamageEventPacket clientboundDamageEventPacket, CallbackInfo ci) {
        ParticlesModule.process321(clientboundDamageEventPacket);
    }
}
