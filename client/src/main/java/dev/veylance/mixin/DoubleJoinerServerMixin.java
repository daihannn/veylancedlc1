package dev.veylance.mixin;

import dev.veylance.misc.DoubleJoiner.DoubleJoiner;
import java.io.IOException;
import java.net.InetAddress;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.network.ServerConnectionListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(IntegratedServer.class)
public class DoubleJoinerServerMixin {
    @Redirect(method="publishServer(Lnet/minecraft/server/MinecraftServer$MultiplayerScope;I)Z", at=@At(value="INVOKE", target="Lnet/minecraft/server/network/ServerConnectionListener;startTcpServerListener(Ljava/net/InetAddress;I)V"))
    private void veylance$guestListener(ServerConnectionListener listener, InetAddress address, int port) throws IOException {
        DoubleJoiner.bind(listener, address, port);
    }
}
