package ru.veylance.client.util;
import ru.veylance.client.module.misc.AutoWardenModule;
import ru.veylance.client.module.ModuleRegistry;

import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class WardenCommandSender {
    private WardenCommandSender() {
    }

    public static void send(Minecraft var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier81();
        execStep764(obj, obj2, booleanSupplier, null);
        }

    public static void send(Minecraft mc, String str, BooleanSupplier booleanSupplier, Runnable task) {
        execStep764(mc, str, booleanSupplier, task);
    }

    private static boolean lmb_send_0() {
        return true;
        }

    private static BooleanSupplier resolveBooleanSupplier81() {
        return ((BooleanSupplier)(() -> WardenCommandSender.readValue620()));
    }

    public static void execStep764(Object obj, Object obj2, Object obj3, Object obj4) {
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null) {
            ModuleRegistry instance = ModuleRegistry.INSTANCE;
            Class<AutoWardenModule> clazz = AutoWardenModule.class;
            AutoWardenModule autoWardenModule = (AutoWardenModule)instance.getByClass(clazz);
            if (autoWardenModule != null && autoWardenModule.isEnabled()) {
                if (obj3 != null && !((BooleanSupplier)obj3).getAsBoolean()) {
                    return;
                }

                QueuedCommandScheduler.sendDirect(player.connection, (String)obj2, (Runnable)obj4);
                return;
            }
        }
    }

    public static boolean readValue620() {
        return lmb_send_0();
    }

}
