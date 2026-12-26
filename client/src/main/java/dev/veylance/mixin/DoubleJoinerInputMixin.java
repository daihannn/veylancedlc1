package dev.veylance.mixin;

import dev.veylance.misc.DoubleJoiner.DoubleJoiner;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public class DoubleJoinerInputMixin {
    @Shadow public ServerPlayer player;
    @Inject(method="handlePlayerInput", at=@At("TAIL"))
    private void veylance$guestMovement(ServerboundPlayerInputPacket packet, CallbackInfo ci) {
        DoubleJoiner.receiveInput(player.getUUID(), packet.input());
    }
    @Inject(method="handleMovePlayer", at=@At(value="INVOKE", target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/server/level/ServerLevel;)V", shift=At.Shift.AFTER))
    private void veylance$guestLook(ServerboundMovePlayerPacket packet, CallbackInfo ci) {
        if (packet.hasRotation())
            DoubleJoiner.receiveLook(player.getUUID(), packet.getYRot(player.getYRot()), packet.getXRot(player.getXRot()));
    }
    @Inject(method="handleContainerClick", at=@At("HEAD"), cancellable=true)
    private void veylance$readOnlyInventory(ServerboundContainerClickPacket packet, CallbackInfo ci) {
        if (DoubleJoiner.isSharedGuest(player.getUUID())) {
            player.level().getServer().execute(() -> player.containerMenu.broadcastFullState());
            ci.cancel();
        }
    }
}
