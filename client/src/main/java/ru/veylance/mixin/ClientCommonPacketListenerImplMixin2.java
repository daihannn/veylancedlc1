package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.player.ClickActionModule;
import ru.veylance.client.module.combat.killaura.InteractionRotationState;
import ru.veylance.client.module.combat.MaceHelperModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class ClientCommonPacketListenerImplMixin2 {
    @Inject(method = "send", at = @At("RETURN"))
    private void h3a40e(Packet<?> packet, CallbackInfo ci) {
        if ((Object)this instanceof ClientPacketListener clientPacketListener) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.isSameThread()) {
                InteractionRotationState.onOutboundPacket(minecraft, packet);
                ClickActionModule clickActionModule = (ClickActionModule)ModuleRegistry.INSTANCE.getByClass(ClickActionModule.class);
                if (clickActionModule != null) {
                    clickActionModule.update150(minecraft, clientPacketListener, packet);
                }

                MaceHelperModule maceHelperModule = (MaceHelperModule)ModuleRegistry.INSTANCE.getByClass(MaceHelperModule.class);
                if (maceHelperModule != null) {
                    maceHelperModule.update54(minecraft, packet);
                }
            }
        }
    }
}
