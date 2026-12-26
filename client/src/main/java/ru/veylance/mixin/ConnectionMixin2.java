package ru.veylance.mixin;

import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.combat.BackTrackModule;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.module.player.KTLeaveModule;

@Mixin(Connection.class)
public abstract class ConnectionMixin2 {
    @Unique
    private static final ThreadLocal<Boolean> VEYLANCE_PASSTHROUGH = ThreadLocal.withInitial(() -> Boolean.FALSE);

    @Shadow
    protected abstract void channelRead0(ChannelHandlerContext channelHandlerContext, Packet<?> packet);

    @Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"), cancellable = true)
    private void h20143(ChannelHandlerContext channelHandlerContext, Packet<?> packet, CallbackInfo ci) {
        if (!VEYLANCE_PASSTHROUGH.get() && !BackgroundClientManager.hasMatch2(this)) {
            KTLeaveModule.process262(packet);
            Packet packet2 = BackTrackModule.resolvePacket((Connection)(Object)this, packet);
            if (packet2 != packet) {
                ci.cancel();
                if (packet2 != null) {
                    VEYLANCE_PASSTHROUGH.set(Boolean.TRUE);

                    try {
                        this.channelRead0(channelHandlerContext, packet2);
                    } finally {
                        VEYLANCE_PASSTHROUGH.set(Boolean.FALSE);
                    }
                }
            }
        }

    }
}
