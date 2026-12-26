package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.combat.NoSlotChangeModule;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin7 {
    @Inject(
        method = "handleSetHeldSlot",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;isHotbarSlot(I)Z"),
        cancellable = true
    )
    private void hb7e7f(ClientboundSetHeldSlotPacket clientboundSetHeldSlotPacket, CallbackInfo ci) {
        if (NoSlotChangeModule.blocks(clientboundSetHeldSlotPacket.slot())) {
            ci.cancel();
        }

    }
}
