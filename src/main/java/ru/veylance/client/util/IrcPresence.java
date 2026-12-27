package ru.veylance.client.util;

import java.nio.file.*;
import java.util.Locale;
import java.util.concurrent.Executors;
import net.minecraft.client.Minecraft;
import ru.veylance.client.config.ClientPaths;

final class IrcPresence {
    record Info(String place, long total, long session) {}
    static volatile Info current = new Info("Скрыто",0,0);
    private static final long START = System.nanoTime();
    private static final Path TOTAL = ClientPaths.resolvePath("irc-playtime.txt");
    private static final Path SHARE = ClientPaths.resolvePath("irc-show-server.txt");
    private static final java.util.concurrent.Executor WRITER = Executors.newSingleThreadExecutor(
        Thread.ofPlatform().name("IRC stats").daemon().factory());
    private static long last = -1;
    private static final long previous = previous();
    static boolean share = Files.exists(SHARE);

    private static long previous() {
        try { return Math.clamp(Long.parseLong(Files.readString(TOTAL).strip()),0L,3000000000L); }
        catch (Exception ignored) { return 0; }
    }

    static void toggle() {
        try {
            if (share) Files.deleteIfExists(SHARE);
            else Files.createFile(SHARE);
            share = !share;
            last = -1;
        } catch (java.io.IOException error) {
            ru.veylance.client.hud.NotificationsHudWidget.push("Не удалось сохранить видимость", "chat");
        }
    }

    static void tick(Minecraft mc) {
        long session = (System.nanoTime()-START)/1_000_000_000L;
        if (last == session) return;
        last = session;
        String place = "Скрыто";
        if (share) {
            var server = mc.getCurrentServer();
            place = mc.level == null ? "В меню" : server == null ? "Одиночная игра" : "Сетевая игра";
            if (server != null && mc.level != null && server.ip != null) {
                String host = server.ip.toLowerCase(Locale.ROOT).split(":",2)[0];
                if (host.matches("[a-z0-9.-]{1,47}\\.[a-z]{2,12}") &&
                        !host.matches(".*\\.(local|internal|lan|localhost|home|arpa)")) {
                    int n = AnarchyServerContext.calcNum28();
                    place = host + (n>0 ? " · АН " + n : "");
                }
            }
        }
        current = new Info(place,previous+session,session);
        if (session > 0 && session % 10 == 0) WRITER.execute(() -> {
            try {
                Path tmp = Files.createTempFile(TOTAL.getParent(),"playtime",".tmp");
                Files.writeString(tmp,Long.toString(previous+session));
                Files.move(tmp,TOTAL,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            } catch (java.io.IOException ignored) {}
        });
    }

    static String duration(long seconds) {
        if (seconds < 60) return seconds + " с";
        return (seconds >= 3600 ? seconds/3600 + " ч " : "") + (seconds/60)%60 + " мин";
    }
}
