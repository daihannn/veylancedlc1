package zako.opt;

import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class Chat {
    public static boolean ready() {
        return Minecraft.getInstance().player != null;
    }

    public static void show(Component text) {
        Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(text);
    }

    @Generated
    private Chat() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
