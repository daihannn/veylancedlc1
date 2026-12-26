package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.movement.BaggerModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin13 {
    @Inject(method = "handleSystemChat", at = @At("HEAD"), cancellable = true)
    private void h69902(ClientboundSystemChatPacket clientboundSystemChatPacket, CallbackInfo ci) {
        if (Minecraft.getInstance().isSameThread()) {
            BaggerModule baggerModule = (BaggerModule)ModuleRegistry.INSTANCE.getByClass(BaggerModule.class);
            if (baggerModule != null && baggerModule.isValid11(clientboundSystemChatPacket.content())) {
                ci.cancel();
            }
        }

    }
}
