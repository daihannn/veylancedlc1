package ru.veylance.mixin;

import io.netty.channel.Channel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(targets = "net.minecraft.network.Connection$1")
public abstract class Connection1Mixin {
    @Inject(method = "initChannel", at = @At("TAIL"))
    private void h27c9f(Channel channel, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep993(this, channel, ci);
    }
}
