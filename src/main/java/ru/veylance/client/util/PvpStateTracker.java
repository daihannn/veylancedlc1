package ru.veylance.client.util;

import java.util.Iterator;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import ru.veylance.mixin.BossHealthOverlayAccessor;

public final class PvpStateTracker {
    private static final long COMBAT_WINDOW_MILLIS = 15000L;
    private static long lastCombatMillis;
    private static boolean previousInCombat;
    private static boolean combatEndedPending;
    private static long combatEndedAtMillis;
    private static int lastHurtTime;

    private PvpStateTracker() {
    }

    public static void markCombat() {
        long lastCombatMillis2 = System.currentTimeMillis();
        lastCombatMillis = lastCombatMillis2;
        }

    public static void update(Minecraft minecraft) {
        updateImpl(minecraft);
    }

    public static boolean isInCombat() {
        return isInCombatImpl();
    }

    public static boolean consumeCombatEnded() {
        boolean obj2;
        label12: {
            if (combatEndedPending) {
                long obj = System.currentTimeMillis();
                long combatEndedAtMillis2 = combatEndedAtMillis;
                if (Long.compare(obj - combatEndedAtMillis2, 3000L) < 0) {
                    obj2 = true;
                    break label12;
                }
            }

            obj2 = false;
        }

        combatEndedPending = false;
        return obj2;
        }

    public static boolean isInCombatImpl() {
        long obj = System.currentTimeMillis();
        long lastCombatMillis2 = lastCombatMillis;
        if (Long.compare(obj - lastCombatMillis2, 15000L) < 0) {
            return true;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui == null) {
            return false;
        }

        if (minecraft.gui.hud == null) {
            return false;
        }

        Iterator obj2 = ((BossHealthOverlayAccessor)minecraft.gui.hud.getBossOverlay()).veylance$events().values().iterator();

        boolean flag;
        do {
            if (!obj2.hasNext()) {
                return false;
            }

            Object obj3 = obj2.next();
            String string = ((LerpingBossEvent)obj3).getName().getString();
            Locale root = Locale.ROOT;
            String str = string.toLowerCase(root);
            if (str.contains("pvp")) {
                break;
            }

            flag = str.contains("пвп");
        } while (!flag);

        return true;
    }

    public static void updateImpl(Object minecraft) {
        LocalPlayer player = ((Minecraft)minecraft).player;
        if (player != null && ((Minecraft)minecraft).level != null) {
            int hurtTime = player.hurtTime;
            int lastHurtTime2 = lastHurtTime;
            if (hurtTime > lastHurtTime2 && player.hurtTime > 0) {
                for (Object obj : ((Minecraft)minecraft).level.players()) {
                    Player obj2 = (Player)obj;
                    if (obj2 != player && obj2.isAlive()) {
                        double obj3 = obj2.distanceToSqr(player);
                        int i = obj3 != 64.0 ? (!Double.isNaN(obj3) && !Double.isNaN(64.0) ? Double.compare(obj3, 64.0) : 1) : 0;
                        if (i < 0) {
                            long lastCombatMillis2 = System.currentTimeMillis();
                            lastCombatMillis = lastCombatMillis2;
                            break;
                        }
                    }
                }
            }

            int lastHurtTime3 = player.hurtTime;
            lastHurtTime = lastHurtTime3;
            boolean previousInCombat2 = isInCombatImpl();
            boolean flag = previousInCombat2;
            if (previousInCombat && !flag) {
                combatEndedPending = true;
                long combatEndedAtMillis2 = System.currentTimeMillis();
                combatEndedAtMillis = combatEndedAtMillis2;
            }

            previousInCombat = previousInCombat2;
        }
    }
}
