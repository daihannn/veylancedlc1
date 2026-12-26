package ru.veylance.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;

public interface BackgroundModule {
    default boolean canRunInBackground(LocalPlayer player) {
        return true;
    }

    default void toBackground() {
    }

    default void parkedPacket(Minecraft mc, Packet packet) {
    }

    default void parkedChat(Minecraft mc, String str) {
    }

    default void beforeParkedTick(Minecraft mc) {
    }

    default void afterParkedTick(Minecraft mc) {
    }

    default boolean opensContainer() {
        return false;
    }
}
