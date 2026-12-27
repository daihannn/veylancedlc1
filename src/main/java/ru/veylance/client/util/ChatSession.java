package ru.veylance.client.util;

import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import ru.veylance.client.api.VeylanceApiClient;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.util.ClientChatService.State;

final class ChatSession {
    static volatile State state = State.OFF;
    static volatile String error = "";
    static volatile String nick = "";
    static volatile List<String> users = List.of();
    static volatile java.util.Map<String,IrcPresence.Info> profiles = java.util.Map.of();
    static volatile long ping;
    static volatile long joined;
    private static final ArrayBlockingQueue<ChatConnection.Request> outgoing = new ArrayBlockingQueue<>(8);
    private static volatile Thread worker;
    private static long latest;
    private static volatile long nextSendNanos;

    static String identity(Minecraft mc) {
        String alias = System.getProperty("veylance.ircNick", "").strip();
        if (alias.matches("[a-zA-Z0-9_.-]{1,32}")) return alias;
        return mc.player == null ? mc.getUser().getName() : mc.player.getGameProfile().name();
    }

    static synchronized void refresh(Minecraft mc) {
        if (worker != null && !nick.equals(identity(mc))) {
            disconnect();
            connect();
        }
    }

    static synchronized void connect() {
        if (worker != null) return;
        nick = identity(Minecraft.getInstance());
        state = State.CONNECTING;
        String login = nick;
        worker = Thread.ofPlatform().daemon().name("Veylance IRC").unstarted(() -> run(login));
        worker.start();
    }

    static synchronized void disconnect() {
        if (worker != null) worker.interrupt();
        worker = null;
        state = State.OFF;
        users = List.of();
        outgoing.clear();
    }

    static synchronized boolean send(String channel, String to, String text) {
        long now = System.nanoTime();
        if (now < nextSendNanos) return false;
        if (state != State.ONLINE || text.length() > 512) return false;
        nextSendNanos = now + 520_000_000L;
        return
            (to == null || users.stream().anyMatch(to::equalsIgnoreCase)) &&
            outgoing.offer(new ChatConnection.Request(null, channel, to, text));
    }

    private static void run(String login) {
        Thread current = Thread.currentThread();
        while (worker == current) {
            boolean sending = false;
            try (var connection = new ChatConnection()) {
                var request = new ChatConnection.Request(login, null, null, null);
                long start = System.currentTimeMillis();
                while (worker == current) {
                    sending = request.text() != null;
                    long before = System.nanoTime();
                    var reply = connection.exchange(new ChatConnection.Request(request.nick(), request.channel(), request.to(), request.text(), IrcPresence.current));
                    synchronized (ChatSession.class) {
                        if (worker != current) return;
                        ping = (System.nanoTime() - before) / 1_000_000;
                        joined = start;
                        users = List.copyOf(reply.users());
                        profiles = reply.profiles() == null ? java.util.Map.of() : java.util.Map.copyOf(reply.profiles());
                        state = State.ONLINE;
                        error = reply.error();
                    }
                    sending = false;
                    Minecraft.getInstance().execute(() -> {
                        if (current != worker) return;
                        if (!reply.error().isEmpty()) NotificationsHudWidget.push(reply.error(), "chat");
                        for (var event : reply.events()) deliver(event);
                    });
                    request = outgoing.poll(100, TimeUnit.MILLISECONDS);
                    if (request == null) request = new ChatConnection.Request(null, null, null, null);
                }
            } catch (InterruptedException interrupted) {
                return;
            } catch (Exception failure) {
                synchronized (ChatSession.class) {
                    if (worker != current) return;
                    state = State.FAILED;
                    users = List.of();
                    error = failure.toString();
                    if (sending || !outgoing.isEmpty()) Minecraft.getInstance().execute(
                        () -> NotificationsHudWidget.push("IRC: доставка не подтверждена", "chat"));
                    outgoing.clear();
                }
                try {
                    Thread.sleep(4000);
                } catch (InterruptedException interrupted) {
                    return;
                }
            }
        }
    }

    private static void deliver(ChatConnection.Event e) {
        if ("dm".equals(e.channel())) {
            ClientChatService.writeValue657(new VeylanceApiClient.Dm(e.sender(), e.to(), e.text(), e.at()));
        } else if (e.id() > latest) {
            ClientChatService.writeValue655(new VeylanceApiClient.IrcLine(
                e.id(), e.channel(), e.sender(), "user", "", e.text(), e.at()));
            latest = e.id();
        }
    }
}
