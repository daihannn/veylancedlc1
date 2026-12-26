package ru.veylance.client.util;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ServerboundCommandSuggestionPacket;
import ru.veylance.mixin.ClientSuggestionProviderAccessor;

public final class CommandSuggestionRequests {
    private CommandSuggestionRequests() {
    }

    public static void send(ClientPacketListener connection, String command) {
        sendImpl(connection, command);
    }

    public static int sendWithId(ClientPacketListener connection, String command) {
        return sendWithIdImpl(connection, command);
    }

    public static void sendImpl(Object connection, Object command) {
        sendWithIdImpl(connection, command);
    }

    public static int sendWithIdImpl(Object obj, Object obj2) {
        ClientSuggestionProviderAccessor suggestionsProvider = (ClientSuggestionProviderAccessor)((ClientPacketListener)obj).getSuggestionsProvider();
        int i = suggestionsProvider.sequence();
        int i2 = Math.max(0, i);
        int i3 = i2 + 1;
        suggestionsProvider.sequence(i3);
        String str = ("/" + obj2);
        ServerboundCommandSuggestionPacket serverboundCommandSuggestionPacket = new ServerboundCommandSuggestionPacket(i2, str);
        ((ClientPacketListener)obj).send(serverboundCommandSuggestionPacket);
        return i2;
    }
}
