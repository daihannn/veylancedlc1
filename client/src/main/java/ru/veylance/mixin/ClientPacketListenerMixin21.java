package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.movement.BaggerModule;
import ru.veylance.client.module.movement.FlyModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.movement.NoFallModule;
import ru.veylance.client.module.movement.SpiderModule;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin21 {
    @Inject(method = "handleMovePlayer", at = @At("HEAD"))
    private void h3b1c9(ClientboundPlayerPositionPacket clientboundPlayerPositionPacket, CallbackInfo ci) {
        if (Minecraft.getInstance().isSameThread()) {
            FlyModule flyModule = (FlyModule)ModuleRegistry.INSTANCE.getByClass(FlyModule.class);
            if (flyModule != null) {
                flyModule.update133(Minecraft.getInstance(), clientboundPlayerPositionPacket);
            }

            SpiderModule spiderModule = (SpiderModule)ModuleRegistry.INSTANCE.getByClass(SpiderModule.class);
            if (spiderModule != null) {
                spiderModule.process253(clientboundPlayerPositionPacket);
            }

            NoFallModule noFallModule = (NoFallModule)ModuleRegistry.INSTANCE.getByClass(NoFallModule.class);
            if (noFallModule != null) {
                noFallModule.process249(clientboundPlayerPositionPacket);
            }

            BaggerModule baggerModule = (BaggerModule)ModuleRegistry.INSTANCE.getByClass(BaggerModule.class);
            if (baggerModule != null) {
                baggerModule.process243();
            }
        }
    }

    @Inject(method = "handleSetEntityMotion", at = @At("HEAD"))
    private void h1b0f9(ClientboundSetEntityMotionPacket clientboundSetEntityMotionPacket, CallbackInfo ci) {
        if (Minecraft.getInstance().isSameThread()) {
            NoFallModule noFallModule = (NoFallModule)ModuleRegistry.INSTANCE.getByClass(NoFallModule.class);
            if (noFallModule != null) {
                noFallModule.process248(clientboundSetEntityMotionPacket);
            }
        }
    }
}
