package ru.veylance.mixin;

import java.util.Map;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.telemetry.WorldSessionTelemetryManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientCommonPacketListenerImpl.class)
public interface ClientCommonPacketListenerImplAccessor {
    @Accessor("telemetryManager")
    WorldSessionTelemetryManager veylance$telemetryManager();

    @Accessor("postDisconnectScreen")
    Screen veylance$postDisconnectScreen();

    @Accessor("serverCookies")
    Map<Identifier, byte[]> veylance$serverCookies();

    @Accessor("customReportDetails")
    Map<String, String> veylance$customReportDetails();
}
