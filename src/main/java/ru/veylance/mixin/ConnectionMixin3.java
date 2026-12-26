package ru.veylance.mixin;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;
import ru.veylance.client.util.ConnectionLookState;
import ru.veylance.client.module.combat.killaura.LookRotation;

@Mixin(Connection.class)
public abstract class ConnectionMixin3 implements ConnectionLookState {
    @Unique
    public volatile ConnectionLookState.Glide veylance$sentLook;

    @Override
    public LookRotation veylance$lastSentLook() {
        return (LookRotation)ClientRuntimeAdapters.resolveObject750(this);
    }

    @Override
    public LookRotation veylance$renderedLook(long l) {
        return (LookRotation)ClientRuntimeAdapters.resolveObject751(this, l);
    }

    @Inject(method = "doSendPacket(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V", at = @At("TAIL"))
    private void h023a8(Packet<?> packet, ChannelFutureListener channelFutureListener, boolean flag, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep979(this, packet, channelFutureListener, flag, ci);
    }

    @Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"))
    private void h9b49b(ChannelHandlerContext channelHandlerContext, Packet<?> packet, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep988(this, channelHandlerContext, packet, ci);
    }

    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V", at = @At("RETURN"))
    private void hdadd5(Packet<?> packet, ChannelFutureListener channelFutureListener, boolean flag, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep1030(this, packet, channelFutureListener, flag, ci);
    }
}
