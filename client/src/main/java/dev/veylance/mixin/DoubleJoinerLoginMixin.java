package dev.veylance.mixin;

import dev.veylance.misc.DoubleJoiner.DoubleJoiner;
import java.net.SocketAddress;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerList.class)
public class DoubleJoinerLoginMixin {
    @Shadow @Final private MinecraftServer server;
    @Inject(method="canPlayerLogin", at=@At("HEAD"), cancellable=true)
    private void veylance$guestLogin(SocketAddress address, NameAndId profile, CallbackInfoReturnable<Component> ci) {
        var reason = DoubleJoiner.loginError(server, profile);
        if (reason != null) ci.setReturnValue(reason);
    }
}
