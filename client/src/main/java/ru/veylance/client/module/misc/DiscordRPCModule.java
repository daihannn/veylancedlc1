package ru.veylance.client.module.misc;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import ru.veylance.client.api.DiscordIpcConnection;
import ru.veylance.client.api.DiscordNicknameResolver;
import ru.veylance.client.gui.ClientOptionsScreen;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;

public final class DiscordRPCModule extends ClientModule {
    public static final String APPLICATION_ID = "1585716304482934846";
    private static final String DEFAULT_GIF = "https://i.imgur.com/HHcIhsc.gif";
    private static final String FESTIVE_GIF = "https://i.imgur.com/gzUGfGl.gif";
    private static volatile String discordUserId = "";
    private final ChoiceSetting appearance;
    private final Object wake = new Object();
    private final long startedAt = System.currentTimeMillis() / 1000L;
    private volatile Presence presence = new Presence(true, DEFAULT_GIF, "Главное меню");
    private volatile boolean running = true;
    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger("Veylance/RPC");
    private final Thread worker;

    private record Presence(boolean enabled, String image, String details) {}

    public DiscordRPCModule() {
        super("discordrpc", "DiscordRPC", ModuleCategory.MISC, "chat", 0, true);
        appearance = (ChoiceSetting)addSetting(new ChoiceSetting(
            "appearance", "Оформление", List.of("Дефолт", "Новогодний"), "Дефолт"));
        worker = new Thread(this::runPresence, "Veylance Discord RPC");
        worker.setDaemon(true);
        worker.start();
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown, "Veylance RPC shutdown"));
    }

    public boolean festive() {
        return "Новогодний".equals(appearance.getValue());
    }

    public static String resolveLabel45() {
        return discordUserId;
    }

    @Override
    public void tick(Minecraft client) {
        String details;
        if (client.gui != null && (client.gui.screen() instanceof OptionsScreen || client.gui.screen() instanceof OptionsSubScreen
            || client.gui.screen() instanceof ClientOptionsScreen)) {
            details = "Настройки";
        } else if (client.level == null) {
            details = "Главное меню";
        } else {
            details = client.hasSingleplayerServer() ? "Одиночный мир" : "Сетевая игра";
        }
        publish(new Presence(isEnabled(), festive() ? FESTIVE_GIF : DEFAULT_GIF, details));
    }

    @Override
    protected void onEnable() {
        tick(Minecraft.getInstance());
    }

    @Override
    protected void onDisable() {
        Presence current = presence;
        publish(new Presence(false, current.image(), current.details()));
    }

    private void publish(Presence next) {
        synchronized (wake) {
            if (!next.equals(presence)) {
                presence = next;
                wake.notifyAll();
            }
        }
    }

    private JsonObject activity(Presence current) {
        JsonObject activity = new JsonObject();
        activity.addProperty("details", current.details());
        activity.addProperty("state", "User: messisi");
        JsonObject timestamps = new JsonObject();
        timestamps.addProperty("start", startedAt);
        activity.add("timestamps", timestamps);
        JsonObject assets = new JsonObject();
        assets.addProperty("large_image", current.image());
        assets.addProperty("large_text", "Vibecore");
        activity.add("assets", assets);
        JsonObject telegram = new JsonObject();
        telegram.addProperty("label", "Telegram");
        telegram.addProperty("url", "https://t.me/vibecore");
        JsonArray buttons = new JsonArray();
        buttons.add(telegram);
        activity.add("buttons", buttons);
        return activity;
    }

    private void runPresence() {
        DiscordIpcConnection connection = null;
        Presence published = null;
        long lastPublished = 0L;
        boolean unavailableLogged = false;
        try {
            while (running) {
                Presence current = presence;
                try {
                    if (!current.enabled()) {
                        if (connection != null) {
                            connection.setActivity(null);
                            connection.close();
                            connection = null;
                            published = null;
                        }
                    } else {
                        if (connection == null) {
                            connection = DiscordIpcConnection.connect(APPLICATION_ID);
                            published = null;
                            if (connection == null && !unavailableLogged) {
                                LOG.warn("Discord IPC unavailable; retrying while RPC is enabled");
                                unavailableLogged = true;
                            }
                            if (connection != null) {
                                LOG.info("Discord IPC connected to application {}", APPLICATION_ID);
                                unavailableLogged = false;
                                String id = connection.resolveLabel25();
                                if (id != null && !id.isBlank() && !id.equals(discordUserId)) {
                                    discordUserId = id;
                                    DiscordNicknameResolver.process104(id);
                                }
                            }
                        }
                        if (connection != null && (!current.equals(published) || System.nanoTime() - lastPublished >= 15_000_000_000L)) {
                            if (connection.setActivity(activity(current))) {
                                if (!current.equals(published)) LOG.info("Discord activity accepted: {}; appearance={}", current.details(),
                                    current.image().equals(FESTIVE_GIF) ? "festive" : "default");
                                published = current;
                                lastPublished = System.nanoTime();
                            } else {
                                connection.close();
                                connection = null;
                                published = null;
                            }
                        }
                    }
                } catch (Exception failure) {
                    LOG.warn("Discord RPC connection failed: {}", failure.toString());
                    if (connection != null) {
                        connection.close();
                        connection = null;
                    }
                    published = null;
                }
                synchronized (wake) {
                    // Recheck under the lock so a setting change cannot lose its wake-up.
                    if (running && presence.equals(current)) {
                        wake.wait(connection == null && current.enabled() ? 15000L : 3000L);
                    }
                }
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } finally {
            if (connection != null) {
                connection.setActivity(null);
                connection.close();
            }
        }
    }

    private void shutdown() {
        synchronized (wake) {
            running = false;
            wake.notifyAll();
        }
        try {
            worker.join(1500L);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
