package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.EnemyCooldownsModule;
import ru.veylance.client.module.visuals.KillEffectModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.visuals.ScanWorldModule;
import ru.veylance.client.module.visuals.TotemSpiritModule;
import ru.veylance.client.module.misc.UseTrackerModule;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin4 {
    @Inject(method = "handleEntityEvent", at = @At("TAIL"))
    private void hd9619(ClientboundEntityEventPacket clientboundEntityEventPacket, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        ScanWorldModule scanWorldModule = (ScanWorldModule)ModuleRegistry.INSTANCE.getByClass(ScanWorldModule.class);
        if (scanWorldModule != null && minecraft.level != null) {
            scanWorldModule.process336(clientboundEntityEventPacket.getEntity(minecraft.level), clientboundEntityEventPacket.getEventId());
        }

        TotemSpiritModule totemSpiritModule = (TotemSpiritModule)ModuleRegistry.INSTANCE.getByClass(TotemSpiritModule.class);
        if (totemSpiritModule != null && minecraft.level != null) {
            totemSpiritModule.process353(clientboundEntityEventPacket.getEntity(minecraft.level), clientboundEntityEventPacket.getEventId());
        }

        EnemyCooldownsModule enemyCooldownsModule = (EnemyCooldownsModule)ModuleRegistry.INSTANCE.getByClass(EnemyCooldownsModule.class);
        if (enemyCooldownsModule != null && minecraft.level != null) {
            enemyCooldownsModule.onEntityEvent(clientboundEntityEventPacket.getEntity(minecraft.level), clientboundEntityEventPacket.getEventId());
        }

        KillEffectModule killEffectModule = (KillEffectModule)ModuleRegistry.INSTANCE.getByClass(KillEffectModule.class);
        if (killEffectModule != null && minecraft.level != null) {
            killEffectModule.onEntityEvent(clientboundEntityEventPacket.getEntity(minecraft.level), clientboundEntityEventPacket.getEventId());
        }

        UseTrackerModule useTrackerModule = (UseTrackerModule)ModuleRegistry.INSTANCE.getByClass(UseTrackerModule.class);
        if (useTrackerModule != null && minecraft.level != null) {
            useTrackerModule.process204(clientboundEntityEventPacket.getEntity(minecraft.level), clientboundEntityEventPacket.getEventId());
        }
    }
}
