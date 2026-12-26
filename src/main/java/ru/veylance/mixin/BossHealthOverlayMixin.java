package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BossHealthOverlay.class)
public abstract class BossHealthOverlayMixin {
    @WrapMethod(method = "update")
    private void veylance$ignoreUnknown(ClientboundBossEventPacket clientboundBossEventPacket, Operation<Void> operation) {
        try {
            operation.call(clientboundBossEventPacket);
        } catch (NullPointerException nullPointerException) {
        }
    }
}
