package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.player.AutoBrewModule;
import ru.veylance.client.module.misc.ChestTrackerModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin2 {
    @Inject(method = "handleContainerContent", at = @At("TAIL"))
    private void hc8967(ClientboundContainerSetContentPacket clientboundContainerSetContentPacket, CallbackInfo ci) {
        AutoBrewModule autoBrewModule = (AutoBrewModule)ModuleRegistry.INSTANCE.getByClass(AutoBrewModule.class);
        if (autoBrewModule != null) {
            autoBrewModule.onMenuItems(clientboundContainerSetContentPacket.containerId());
        }

        ChestTrackerModule chestTrackerModule = (ChestTrackerModule)ModuleRegistry.INSTANCE.getByClass(ChestTrackerModule.class);
        if (chestTrackerModule != null) {
            chestTrackerModule.process181(clientboundContainerSetContentPacket.containerId());
        }
    }

    @Inject(method = "handleContainerSetData", at = @At("TAIL"))
    private void h27a2a(ClientboundContainerSetDataPacket clientboundContainerSetDataPacket, CallbackInfo ci) {
        AutoBrewModule autoBrewModule = (AutoBrewModule)ModuleRegistry.INSTANCE.getByClass(AutoBrewModule.class);
        if (autoBrewModule != null) {
            autoBrewModule.onMenuData(clientboundContainerSetDataPacket.getContainerId());
        }
    }
}
