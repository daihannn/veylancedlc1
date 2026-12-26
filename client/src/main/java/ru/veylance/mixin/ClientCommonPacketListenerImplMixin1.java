package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class ClientCommonPacketListenerImplMixin1 {
    @Inject(method = "send", at = @At("HEAD"), cancellable = true)
    private void hf5166(Packet<?> packet, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.isSameThread() && (Object)this instanceof ClientPacketListener clientPacketListener) {
            InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)ModuleRegistry.INSTANCE.getByClass(InventoryMoveModule.class);
            if (inventoryMoveModule != null && inventoryMoveModule.isValid12(minecraft, clientPacketListener, packet)) {
                ci.cancel();
            }
        }

    }

    @Inject(method = "send", at = @At("TAIL"))
    private void hf678e(Packet<?> packet, CallbackInfo ci) {
        if (Minecraft.getInstance().isSameThread() && (Object)this instanceof ClientPacketListener) {
            InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)ModuleRegistry.INSTANCE.getByClass(InventoryMoveModule.class);
            if (inventoryMoveModule != null) {
                inventoryMoveModule.reset30(packet);
            }
        }
    }
}
