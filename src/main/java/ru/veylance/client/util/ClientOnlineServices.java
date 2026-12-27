package ru.veylance.client.util;
import ru.veylance.client.cosmetic.CosmeticManager;
import ru.veylance.client.api.VeylanceApiClient;

import java.util.List;

public final class ClientOnlineServices {
    private ClientOnlineServices() {
    }

    public static void initialize() {
        ClientChatService.connect();
        VeylanceApiClient.process105();
        }

    public static void tick(net.minecraft.client.Minecraft mc) {
        IrcPresence.tick(mc);
        ChatSession.refresh(mc);
        ClientMcpSnapshot.tick(mc);
    }

    public static List sharedCosmeticIds() {
        return (List)(CosmeticManager.INSTANCE.resolveList9());
        }

}
