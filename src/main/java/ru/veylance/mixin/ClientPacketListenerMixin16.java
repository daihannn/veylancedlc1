package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.combat.TriggerBotModule;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin16 {
    @Unique
    public boolean veylance$sprintBeforeData;

    @Inject(
        method = "handleSetEntityData",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/network/syncher/SynchedEntityData;assignValues(Ljava/util/List;)V")
    )
    private void hb8661(ClientboundSetEntityDataPacket clientboundSetEntityDataPacket, CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        this.veylance$sprintBeforeData = player != null && clientboundSetEntityDataPacket.id() == player.getId() && player.isSprinting();
    }

    @Inject(
        method = "handleSetEntityData",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/network/syncher/SynchedEntityData;assignValues(Ljava/util/List;)V", shift = Shift.AFTER)
    )
    private void hd34c0(ClientboundSetEntityDataPacket clientboundSetEntityDataPacket, CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && clientboundSetEntityDataPacket.id() == player.getId() && !this.veylance$sprintBeforeData && player.isSprinting()) {
            AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
            if (attackAuraModule != null && attackAuraModule.check71(player) || TriggerBotModule.check88(player)) {
                player.setSprinting(false);
            }
        }
    }
}
