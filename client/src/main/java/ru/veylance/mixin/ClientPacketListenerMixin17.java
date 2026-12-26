package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.movement.AirStuckModule;
import ru.veylance.client.module.movement.ElytraMotionModule;
import ru.veylance.client.module.visuals.FreeCameraModule;
import ru.veylance.client.module.combat.MaceExploitModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin17 {
    @Inject(method = "handleMovePlayer", at = @At("HEAD"))
    private void h858de(ClientboundPlayerPositionPacket clientboundPlayerPositionPacket, CallbackInfo ci) {
        AirStuckModule obj = module();
        if (obj != null) {
            obj.correction();
        }

        MaceExploitModule obj2 = mace();
        if (obj2 != null) {
            obj2.correction();
        }

        release();
    }

    @Inject(method = "handleMovePlayer", at = @At("RETURN"))
    private void hdbd92(ClientboundPlayerPositionPacket clientboundPlayerPositionPacket, CallbackInfo ci) {
        AirStuckModule obj = module();
        if (obj != null) {
            obj.process237();
        }

        MaceExploitModule obj2 = mace();
        if (obj2 != null) {
            obj2.process157();
        }
    }

    @Inject(method = "handleSetEntityMotion", at = @At("HEAD"))
    private void h0f53b(ClientboundSetEntityMotionPacket clientboundSetEntityMotionPacket, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        ElytraMotionModule elytraMotionModule = minecraft.isSameThread() ? ElytraMotionModule.active() : null;
        if (elytraMotionModule != null && minecraft.player != null && clientboundSetEntityMotionPacket.id() == minecraft.player.getId()) {
            elytraMotionModule.apply17(clientboundSetEntityMotionPacket.movement());
        }

        FreeCameraModule obj = minecraft.isSameThread() ? FreeCameraModule.resolveFreeCameraModule() : null;
        if (obj != null && minecraft.player != null && clientboundSetEntityMotionPacket.id() == minecraft.player.getId()) {
            obj.apply22(clientboundSetEntityMotionPacket.movement());
        }
    }

    @Inject(method = "handleExplosion", at = @At("HEAD"))
    private void hcf363(ClientboundExplodePacket clientboundExplodePacket, CallbackInfo ci) {
        ElytraMotionModule obj = Minecraft.getInstance().isSameThread() ? ElytraMotionModule.active() : null;
        if (obj != null) {
            clientboundExplodePacket.playerKnockback().ifPresent(obj::push);
        }

        FreeCameraModule obj2 = Minecraft.getInstance().isSameThread() ? FreeCameraModule.resolveFreeCameraModule() : null;
        if (obj2 != null) {
            clientboundExplodePacket.playerKnockback().ifPresent(obj2::push);
        }
    }

    private static void release() {
        ElytraMotionModule obj = Minecraft.getInstance().isSameThread() ? ElytraMotionModule.active() : null;
        if (obj != null) {
            obj.release();
        }

        FreeCameraModule obj2 = Minecraft.getInstance().isSameThread() ? FreeCameraModule.resolveFreeCameraModule() : null;
        if (obj2 != null) {
            obj2.release();
        }
    }

    private static MaceExploitModule mace() {
        return Minecraft.getInstance().isSameThread() ? (MaceExploitModule)ModuleRegistry.INSTANCE.getByClass(MaceExploitModule.class) : null;
    }

    private static AirStuckModule module() {
        return Minecraft.getInstance().isSameThread() ? (AirStuckModule)ModuleRegistry.INSTANCE.getByClass(AirStuckModule.class) : null;
    }
}
