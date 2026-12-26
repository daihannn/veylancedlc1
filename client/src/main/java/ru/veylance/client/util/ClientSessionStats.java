package ru.veylance.client.util;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class ClientSessionStats {
    private static Object serverData;
    private static Object serverAddress;
    private static boolean sessionStarted;
    private static Object lastLevel;
    private static long sessionStartedAtMillis;
    private static long lastWorldSeenAtMillis;
    private static int kills;
    private static int deaths;
    private static boolean wasDead;
    private static int[] lastBlockPosition;
    private static final Object attackTimesByEntityId;
    private static final Object deadStateByEntityId;

    private ClientSessionStats() {
    }

    public static void beginConnection(ServerAddress address_arg, ServerData var1_arg) {
        Object address = address_arg;
        Object obj = var1_arg;
        serverAddress = address;
        serverData = obj;
        sessionStarted = false;
        kills = 0;
        deaths = 0;
        wasDead = false;
        ((Map)attackTimesByEntityId).clear();
        ((Map)deadStateByEntityId).clear();
        }

    public static void recordAttack(Entity entity) {
        recordAttackImpl(entity);
    }

    public static void tick(Minecraft minecraft) {
        tickImpl(minecraft);
    }

    public static ServerData server() {
        return (ServerData)serverImpl();
    }

    public static ServerAddress serverAddress() {
        return (ServerAddress)(serverAddress);
        }

    public static boolean hasSession() {
        return sessionStarted;
        }

    public static int kills() {
        return kills;
        }

    public static int deaths() {
        return deaths;
        }

    public static int[] lastBlockPosition() {
        return (int[])((int[])lastBlockPosition.clone());
        }

    public static long sessionSeconds() {
        if (!sessionStarted) {
            return 0L;
        }

        ClientLevel level = Minecraft.getInstance().level;
        long l;
        if (level != null) {
            l = System.currentTimeMillis();
        } else {
            l = lastWorldSeenAtMillis;
        }

        long sessionStartedAtMillis = ClientSessionStats.sessionStartedAtMillis;
        long l2 = (l - sessionStartedAtMillis) / 1000L;
        return Math.max(0L, l2);
        }

    public static String time(long seconds) {
        return (String)timeImpl(seconds);
    }

    public static String name(ServerData server) {
        return (String)nameImpl(server);
    }

    private static boolean lmb_tick_0(long nowMillis, Long attackTimeMillis_arg) {
        Object attackTimeMillis = attackTimeMillis_arg;
        long l = (Long)attackTimeMillis;
        int i = Long.compare(nowMillis - l, 10000L);
        return i > 0;
        }

    private static Predicate<Long> expiredAttackPredicate(long nowMillis) {
        return makeReturn206(nowMillis);
    }

    public static Object nameImpl(Object obj) {
        if (obj == null) {
            return "сервер";
        }

        boolean obj2;
        label20: {
            if (!((ServerData)obj).name.isBlank()) {
                String name = ((ServerData)obj).name;
                Object[] args = new Object[0];
                String str = I18n.get("selectServer.defaultName", args);
                if (!name.equals(str)) {
                    obj2 = false;
                    break label20;
                }
            }

            obj2 = true;
        }

        String obj3;
        if (obj2) {
            obj3 = ((ServerData)obj).ip;
        } else {
            obj3 = ((ServerData)obj).name;
        }

        return obj3;
    }

    public static Object serverImpl() {
        return serverData;
    }

    public static Object timeImpl(long seconds) {
        int obj = Long.compare(seconds, 3600L);
        String str;
        if (obj >= 0) {
            Object[] obj2 = new Object[3];
            Long l = seconds / 3600L;
            obj2[0] = l;
            Long l2 = seconds / 60L % 60L;
            obj2[1] = l2;
            Long l3 = seconds % 60L;
            obj2[2] = l3;
            str = String.format("%d:%02d:%02d", obj2);
        } else {
            Object[] obj3 = new Object[2];
            Long l4 = seconds / 60L;
            obj3[0] = l4;
            Long l5 = seconds % 60L;
            obj3[1] = l5;
            str = String.format("%d:%02d", obj3);
        }

        return str;
    }

    public static void recordAttackImpl(Object entity) {
        boolean obj = entity instanceof Player;
        if (obj) {
            Object attackTimesByEntityId = ClientSessionStats.attackTimesByEntityId;
            Integer id = ((Entity)entity).getId();
            Long l = System.currentTimeMillis();
            ((Map)attackTimesByEntityId).put(id, l);
        }
    }

    public static void tickImpl(Object minecraft) {
        if (((Minecraft)minecraft).level != null && ((Minecraft)minecraft).player != null) {
            ClientLevel level = ((Minecraft)minecraft).level;
            Object lastLevel = ClientSessionStats.lastLevel;
            if (level != lastLevel) {
                if (!sessionStarted) {
                    long sessionStartedAtMillis = System.currentTimeMillis();
                    ClientSessionStats.sessionStartedAtMillis = sessionStartedAtMillis;
                }

                ClientLevel level2 = ((Minecraft)minecraft).level;
                ClientSessionStats.lastLevel = level2;
                sessionStarted = true;
            }

            long lastWorldSeenAtMillis = System.currentTimeMillis();
            ClientSessionStats.lastWorldSeenAtMillis = lastWorldSeenAtMillis;
            LocalPlayer player = ((Minecraft)minecraft).player;
            boolean deadOrDying = player.isDeadOrDying();
            if (deadOrDying && !wasDead) {
                int deaths = ClientSessionStats.deaths + 1;
                ClientSessionStats.deaths = deaths;
            }

            wasDead = deadOrDying;
            int[] lastBlockPosition = new int[3];
            int blockX = player.getBlockX();
            lastBlockPosition[0] = blockX;
            int blockY = player.getBlockY();
            lastBlockPosition[1] = blockY;
            int blockZ = player.getBlockZ();
            lastBlockPosition[2] = blockZ;
            ClientSessionStats.lastBlockPosition = lastBlockPosition;
            long l = System.currentTimeMillis();

            for (Object obj : ((Minecraft)minecraft).level.players()) {
                Player obj2 = (Player)obj;
                if (obj2 != player) {
                    deadOrDying = obj2.isDeadOrDying();
                    boolean flag = deadOrDying;
                    Object deadStateByEntityId = ClientSessionStats.deadStateByEntityId;
                    Integer id = obj2.getId();
                    Boolean flag2 = deadOrDying;
                    Object obj3 = ((Map)deadStateByEntityId).put(id, flag2);
                    Boolean flag3 = (Boolean)obj3;
                    Object attackTimesByEntityId = ClientSessionStats.attackTimesByEntityId;
                    Integer id2 = obj2.getId();
                    Object obj4 = ((Map)attackTimesByEntityId).get(id2);
                    Long l2 = (Long)obj4;
                    if (flag && Boolean.FALSE.equals(flag3) && l2 != null) {
                        long obj5 = l2;
                        if (Long.compare(l - obj5, 5000L) < 0) {
                            int kills = ClientSessionStats.kills + 1;
                            ClientSessionStats.kills = kills;
                        }
                    }
                }
            }

            Collection obj6 = ((Map)ClientSessionStats.attackTimesByEntityId).values();
            Predicate pred = expiredAttackPredicate(l);
            obj6.removeIf(pred);
            if (((Map)ClientSessionStats.deadStateByEntityId).size() > 512) {
                ((Map)ClientSessionStats.deadStateByEntityId).clear();
            }
        }
    }

    public static Predicate<Long> makeReturn206(long l) {
        return (_p0) -> ClientSessionStats.readValue457(l, (Long)_p0);
    }

    public static boolean readValue457(long l, Long l2) {
        return lmb_tick_0(l, l2);
    }

    static {
        int[] lastBlockPosition = new int[3];
        ClientSessionStats.lastBlockPosition = lastBlockPosition;
        HashMap attackTimesByEntityId2 = new HashMap();
        attackTimesByEntityId = attackTimesByEntityId2;
        HashMap deadStateByEntityId2 = new HashMap();
        deadStateByEntityId = deadStateByEntityId2;
    }

}
