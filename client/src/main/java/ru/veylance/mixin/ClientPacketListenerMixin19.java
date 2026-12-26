package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.AncientBotModule;
import ru.veylance.client.module.misc.AutoGlowstoneModule;
import ru.veylance.client.module.misc.AutoSellModule;
import ru.veylance.client.module.misc.AutoWardenModule;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin19 {
    @Inject(method = "handleOpenScreen", at = @At("RETURN"))
    private void h8253c(ClientboundOpenScreenPacket clientboundOpenScreenPacket, CallbackInfo ci) {
        this.observe(clientboundOpenScreenPacket);
    }

    @Inject(method = "handleContainerContent", at = @At("RETURN"))
    private void h5c528(ClientboundContainerSetContentPacket clientboundContainerSetContentPacket, CallbackInfo ci) {
        this.observe(clientboundContainerSetContentPacket);
        if (Minecraft.getInstance().getConnection() == (Object)this && !BackgroundClientManager.check6()) {
            AutoSellModule autoSellModule = (AutoSellModule)ModuleRegistry.INSTANCE.getByClass(AutoSellModule.class);
            if (autoSellModule != null) {
                autoSellModule.process177(clientboundContainerSetContentPacket.containerId());
            }
        }
    }

    @Inject(method = "handleContainerSetSlot", at = @At("RETURN"))
    private void h31aa7(ClientboundContainerSetSlotPacket clientboundContainerSetSlotPacket, CallbackInfo ci) {
        this.observe(clientboundContainerSetSlotPacket);
    }

    @Inject(method = "handleSetPlayerInventory", at = @At("RETURN"))
    private void he8054(ClientboundSetPlayerInventoryPacket clientboundSetPlayerInventoryPacket, CallbackInfo ci) {
        this.observe(clientboundSetPlayerInventoryPacket);
    }

    @Inject(method = "handleMovePlayer", at = @At("RETURN"))
    private void h4bedb(ClientboundPlayerPositionPacket clientboundPlayerPositionPacket, CallbackInfo ci) {
        this.observe(clientboundPlayerPositionPacket);
    }

    @Inject(method = "handleSetEntityData", at = @At("RETURN"))
    private void h0dc9a(ClientboundSetEntityDataPacket clientboundSetEntityDataPacket, CallbackInfo ci) {
        this.observe(clientboundSetEntityDataPacket);
    }

    @Inject(method = "handlePlayerAbilities", at = @At("RETURN"))
    private void had242(ClientboundPlayerAbilitiesPacket clientboundPlayerAbilitiesPacket, CallbackInfo ci) {
        this.observe(clientboundPlayerAbilitiesPacket);
    }

    @Inject(method = "handleRespawn", at = @At("RETURN"))
    private void ha8ec4(ClientboundRespawnPacket clientboundRespawnPacket, CallbackInfo ci) {
        this.observe(clientboundRespawnPacket);
    }

    @Inject(method = "handleSetHealth", at = @At("RETURN"))
    private void h64a28(ClientboundSetHealthPacket clientboundSetHealthPacket, CallbackInfo ci) {
        this.observe(clientboundSetHealthPacket);
    }

    @Inject(method = "handlePlayerCombatKill", at = @At("RETURN"))
    private void h4835a(ClientboundPlayerCombatKillPacket clientboundPlayerCombatKillPacket, CallbackInfo ci) {
        this.observe(clientboundPlayerCombatKillPacket);
    }

    @Inject(method = "handleTakeItemEntity", at = @At("RETURN"))
    private void h4a88d(ClientboundTakeItemEntityPacket clientboundTakeItemEntityPacket, CallbackInfo ci) {
        this.observe(clientboundTakeItemEntityPacket);
    }

    @Inject(method = "handleCommandSuggestions", at = @At("RETURN"))
    private void he0428(ClientboundCommandSuggestionsPacket clientboundCommandSuggestionsPacket, CallbackInfo ci) {
        this.observe(clientboundCommandSuggestionsPacket);
    }

    private void observe(Packet<?> packet) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getConnection() == (Object)this) {
            AutoWardenModule autoWardenModule = (AutoWardenModule)ModuleRegistry.INSTANCE.getByClass(AutoWardenModule.class);
            if (autoWardenModule != null) {
                autoWardenModule.packet_applied(minecraft, packet);
            }

            AutoGlowstoneModule autoGlowstoneModule = (AutoGlowstoneModule)ModuleRegistry.INSTANCE.getByClass(AutoGlowstoneModule.class);
            if (autoGlowstoneModule != null) {
                autoGlowstoneModule.packet_applied(minecraft, packet);
            }

            AncientBotModule ancientBotModule = (AncientBotModule)ModuleRegistry.INSTANCE.getByClass(AncientBotModule.class);
            if (ancientBotModule != null) {
                ancientBotModule.packet_applied(minecraft, packet);
            }
        }
    }
}
