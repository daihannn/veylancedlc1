package ru.veylance.client.util;
import ru.veylance.client.cosmetic.CosmeticManager;
import ru.veylance.client.api.VeylanceApiClient;

import java.util.List;

public final class ClientOnlineServices {
    private ClientOnlineServices() {
    }

    public static void initialize() {
        ClientChatService.state();
        VeylanceApiClient.process105();
        }

    public static List sharedCosmeticIds() {
        return (List)(CosmeticManager.INSTANCE.resolveList9());
        }

}
