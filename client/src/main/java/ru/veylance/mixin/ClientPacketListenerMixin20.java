package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundSetCursorItemPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin20 {
    @Inject(method = "handleContainerContent", at = @At("HEAD"), cancellable = true)
    private void hfec3a(ClientboundContainerSetContentPacket clientboundContainerSetContentPacket, CallbackInfo ci) {
        if (clientboundContainerSetContentPacket.containerId() == 0 && Minecraft.getInstance().isSameThread()) {
            InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)ModuleRegistry.INSTANCE.getByClass(InventoryMoveModule.class);
            if (inventoryMoveModule != null && inventoryMoveModule.check226(clientboundContainerSetContentPacket)) {
                ci.cancel();
            }
        }

    }

    @Inject(method = "handleSetCursorItem", at = @At("HEAD"), cancellable = true)
    private void ha1755(ClientboundSetCursorItemPacket clientboundSetCursorItemPacket, CallbackInfo ci) {
        if (Minecraft.getInstance().isSameThread()) {
            InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)ModuleRegistry.INSTANCE.getByClass(InventoryMoveModule.class);
            if (inventoryMoveModule != null && inventoryMoveModule.check225(clientboundSetCursorItemPacket.contents())) {
                ci.cancel();
            }
        }

    }
}
