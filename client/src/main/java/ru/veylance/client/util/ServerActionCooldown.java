package ru.veylance.client.util;
import ru.veylance.client.module.player.ClickActionModule;
import ru.veylance.client.module.ModuleRegistry;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;

public final class ServerActionCooldown {
    private static final long MIN_POST_ACTION_NANOS = 80000000L;
    private static long lastActionNanos;

    private ServerActionCooldown() {
    }

    public static void markAction() {
        long lastActionNanos2 = System.nanoTime();
        lastActionNanos = lastActionNanos2;
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<ClickActionModule> clazz = ClickActionModule.class;
        ClickActionModule clickActionModule = (ClickActionModule)instance.getByClass(clazz);
        if (clickActionModule != null) {
            if (!ClickActionModule.runStep208(clickActionModule) && !ClickActionModule.runStep358(clickActionModule)) {
                return;
            }

            Minecraft minecraft = Minecraft.getInstance();
            ClickActionModule.execStep720(clickActionModule, minecraft);
        }
        }

    public static boolean isReady(Minecraft minecraft, long startedNanos) {
        return isReadyImpl(minecraft, startedNanos);
    }

    public static boolean isReadyImpl(Object minecraft, long startedNanos) {
        long obj = System.nanoTime();
        if (Long.compare(lastActionNanos - startedNanos, 0L) > 0) {
            long lastActionNanos2 = lastActionNanos;
            int i = Long.compare(obj - lastActionNanos2, 80000000L);
            return i >= 0;
        } else {
            long obj2 = obj - startedNanos;
            long l = calcNum172(minecraft);
            int i2 = Long.compare(obj2, l);
            return i2 >= 0;
        }
    }

    public static long calcNum172(Object obj) {
        int obj2 = 0;
        if (((Minecraft)obj).player != null && ((Minecraft)obj).getConnection() != null) {
            ClientPacketListener connection = ((Minecraft)obj).getConnection();
            UUID uuid = ((Minecraft)obj).player.getUUID();
            PlayerInfo playerInfo = connection.getPlayerInfo(uuid);
            if (playerInfo != null) {
                obj2 = playerInfo.getLatency();
            }
        }

        int obj3 = obj2 + 120;
        int i = Math.min(500, obj3);
        return Math.max(200, i) * 1000000L;
    }

    static {
        long lastActionNanos2 = System.nanoTime() - 10000000000L;
        lastActionNanos = lastActionNanos2;
    }
}
