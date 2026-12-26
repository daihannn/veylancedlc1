package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(Connection.class)
public abstract class ConnectionMixin1 {
    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"), cancellable = true)
    private void h2af22(Packet<?> packet, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep986(this, packet, ci);
    }

    @WrapOperation(
        method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/Connection;sendPacket(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V"
        )
    )
    private void hb9cec(Connection connection, Packet<?> packet, ChannelFutureListener channelFutureListener, boolean flag, Operation<Void> operation) {
        ClientRuntimeAdapters.execStep1021(this, connection, packet, channelFutureListener, flag, operation);
    }

    @Inject(method = "genericsFtw", at = @At("HEAD"), cancellable = true)
    private static void h10782(Packet<?> packet, PacketListener packetListener, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep1006(packet, packetListener, ci);
    }
}
