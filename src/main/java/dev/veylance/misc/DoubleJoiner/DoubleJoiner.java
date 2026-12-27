package dev.veylance.misc.DoubleJoiner;

import java.util.UUID;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.network.chat.Component;
import ru.veylance.client.util.SensitiveTraceScrubber;

public final class DoubleJoiner {
    public static final int DEFAULT_PORT = 38473;
    private static boolean enabled, generatedName;
    private static boolean backgroundControl, bridgeInventory = true;
    private static int controlSeconds;
    private static KeyMapping reclaim;
    private static final VdsTunnel vds = new VdsTunnel();
    private static long vdsGeneration, vdsWaitUntil;
    private static boolean vdsRequested;
    private static String vdsAddress = "";
    private static String vdsState = "VDS: туннель закрыт";
    private static VdsTunnel.Config vdsConfig;
    private static volatile String diagnostic = "Войди в мир и нажми «Подключить второй ПК».";

    private DoubleJoiner() {}
    public static String diagnostic() { return diagnostic; }
    public static boolean enabled() { return enabled; }
    public static void toggleEnabled() { enabled = !enabled; if (!enabled) stop(); }
    public static boolean backgroundControl() { return backgroundControl; }
    public static void toggleBackground() { backgroundControl = !backgroundControl; reclaim(); }
    public static boolean bridgeInventory() { return bridgeInventory; }
    public static void toggleBridgeInventory() { bridgeInventory = !bridgeInventory; reclaim(); }
    public static boolean controlActive() { return RemoteBridge.controlling(); }
    public static void generatedName(boolean value) { generatedName = value; }
    public static void controlSeconds(int value) { controlSeconds = value == 120 ? 120 : 0; }
    public static int controlSeconds() { return controlSeconds; }
    public static void inventoryControl(boolean value) { bridgeInventory = value; reclaim(); }
    public static void armControl() {
        if (vds.ready() && RemoteBridge.hasConnectedGuest()) RemoteBridge.arm();
        else status("Сначала подключи второй компьютер к адресу VDS.");
    }
    public static void reportStatus() { status(vdsState + "; " + RemoteBridge.status()); }
    public static String tunnelSummary() { return vdsState; }
    public static void reclaim() { RemoteBridge.revokeControl(); }
    public static void unhookForSecondPc() {
        if (!RemoteBridge.requestExitHandoff()) {
            status("Сначала подключи второй ПК и дождись готового моста.");
            return;
        }
        status("Анхук передан второму ПК; основной клиент скрыт.");
    }
    public static boolean applyInput(ClientInput target) { return RemoteBridge.applyInput(target); }
    public static void tick(Minecraft client) {
        updateVds();
        while (reclaim.consumeClick()) reclaim();
        if (RemoteBridge.active()) RemoteBridge.tick(client, backgroundControl, bridgeInventory);
    }
    public static void register() {
        if (reclaim != null) return;
        reclaim = KeyMappingHelper.registerKeyMapping(new KeyMapping("DoubleJoiner: вернуть управление",
            com.mojang.blaze3d.platform.InputConstants.KEY_F10, KeyMapping.Category.MISC));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> { stop(); SensitiveTraceScrubber.scrubAll(); });
        net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.GAME.register(RemoteBridge::forwardMessage);
        net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.CHAT.register(
            (message, signed, sender, bound, time) -> RemoteBridge.forwardMessage(message, false));
    }
    private static void openBridge() {
        var client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.getConnection() == null) {
            status("Сначала войди в игровой мир на основном ПК."); return;
        }
        String name = generatedName ? "DJ_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12)
            : client.player.getGameProfile().name();
        RemoteBridge.start(client, DEFAULT_PORT, name, false);
    }
    public static void stop() {
        stopVds();
        RemoteBridge.stop();
    }
    private static void copy(String value) {
        Minecraft.getInstance().keyboardHandler.setClipboard(value);
        status("Скопировано в буфер обмена.");
    }
    public static void notice(String text) { diagnostic = text; }
    private static void status(String text) {
        notice(text);
        System.getLogger("DoubleJoiner").log(System.Logger.Level.INFO, text);
        Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(Component.literal("[DoubleJoiner] " + text));
    }
    private static java.nio.file.Path vdsConfigFile() {
        var game = Minecraft.getInstance().gameDirectory.toPath();
        var normal = game.resolve("config/veylance/doublejoin-vds.properties");
        var migrated = game.resolve(".cache/data/veylance/doublejoin-vds.properties");
        return !java.nio.file.Files.isRegularFile(normal) && java.nio.file.Files.isRegularFile(migrated)
            ? migrated : normal;
    }
    public static String vdsStatus() { return vdsState; }
    public static String vdsAddress() { return vds.ready() && RemoteBridge.ready() ? vdsAddress : ""; }
    public static String vdsGuestName() {
        return RemoteBridge.active() && !RemoteBridge.invitation().equals("--any-name") ? RemoteBridge.invitation() : "";
    }
    public static void startVds() {
        if (vdsRequested || vds.active()) { status(vdsState); return; }
        try {
            var configFile = vdsConfigFile();
            if (!java.nio.file.Files.isRegularFile(configFile)) {
                status("Нет VDS-настроек: " + configFile.toAbsolutePath());
                return;
            }
            vdsConfig = VdsTunnel.Config.load(configFile);
            vdsConfig.command(DEFAULT_PORT);
        }
        catch (Exception e) { vdsState = "VDS: " + e.getMessage(); status(vdsState); return; }
        if (!enabled) toggleEnabled();
        if (!RemoteBridge.active()) openBridge();
        if (!RemoteBridge.active()) return;
        if (RemoteBridge.invitation().equals("--any-name")) {
            status("Закрой вход и открой заново, чтобы применить режим ника."); return;
        }
        vdsRequested = true;
        vdsWaitUntil = System.nanoTime() + 30_000_000_000L;
        vdsState = "VDS: ожидает локальный мост";
        status(vdsState);
    }
    public static void regenerateVds() {
        if (vdsRequested) { status("Дождись завершения текущей генерации."); return; }
        stopVds();
        startVds();
    }
    private static void updateVds() {
        if (!RemoteBridge.active()) {
            if (vdsRequested || vds.active()) stopVds();
            return;
        }
        if (!vdsRequested) return;
        if (!RemoteBridge.ready() || !vds.idle()) {
            if (System.nanoTime() > vdsWaitUntil) {
                vdsRequested = false;
                vdsState = "VDS: локальный мост не открылся за 30 секунд";
                status(vdsState);
            }
            return;
        }
        vdsRequested = false;
        vdsState = "VDS: подключается по SSH";
        var client = Minecraft.getInstance();
        try {
            vdsGeneration = vds.start(vdsConfig, RemoteBridge.port(), event -> client.execute(() -> {
                if (event.generation() != vdsGeneration) return;
                if (event.type().equals("ready")) {
                    vdsAddress = event.address();
                    vdsState = "VDS: " + vdsAddress;
                    status("Вход со второго устройства: " + vdsAddress + ". Ник: " + vdsGuestName());
                } else if (event.type().equals("error")) {
                    vdsAddress = "";
                    vdsState = "VDS: " + event.message();
                    reclaim();
                    status(vdsState);
                } else if (event.type().equals("stopped")) {
                    vdsAddress = "";
                    vdsGeneration = 0;
                    if (vdsState.startsWith("VDS: " + vdsConfig.host())) vdsState = "VDS: туннель закрыт";
                }
            }));
        } catch (RuntimeException e) { vdsState = "VDS: " + e.getMessage(); status(vdsState); }
    }
    public static void stopVds() {
        vdsGeneration = 0;
        vdsRequested = false;
        vdsAddress = "";
        vds.stop();
        reclaim();
        vdsState = "VDS: туннель закрыт";
    }
    public static void copyVdsAddress() {
        String address = vdsAddress();
        if (address.isEmpty()) status("Адрес ещё не создан. " + vdsState);
        else copy(address);
    }
    public static void copyDiagnostic() {
        Minecraft.getInstance().keyboardHandler.setClipboard(diagnostic);
    }
    public static void copyVdsGuestName() {
        String name = vdsGuestName();
        if (name.isEmpty()) status("Сначала открой вход: ник создаётся для каждого открытия.");
        else copy(name);
    }
    public static void copyVdsCommand() {
        try {
            var config = VdsTunnel.Config.load(vdsConfigFile());
            copy(config.cmdCommand(RemoteBridge.active() ? RemoteBridge.port() : DEFAULT_PORT));
            status("CMD-команда скопирована для диагностики основного ПК. Второй компьютер подключается к VDS_IP:port, не выполняет SSH-команду.");
        } catch (Exception e) { status("Не удалось создать CMD-команду: " + e.getMessage()); }
    }


}
