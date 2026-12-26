package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;

public final class WardenAnarchySwitcher {
    public final MillisTimer millisTimer58;
    private final MillisTimer millisTimer59;
    private Object state534;
    private Object state535;
    private int targetAnarchy;
    private long generation;
    private boolean enabled433;
    private long stamp394;
    private long stamp395;
    private WardenAnarchySwitcher.Detour detour;
    private int count1079;
    private int count1080;
    private long stamp396;
    private long stamp397;
    private final Set tracked33;
    private List allowedAnarchies;

    public WardenAnarchySwitcher() {
        this.millisTimer58 = new MillisTimer();
        this.millisTimer59 = new MillisTimer();
        this.stamp394 = 150L;
        this.stamp395 = 900L;
        this.detour = WardenAnarchySwitcher.Detour.none;
        this.tracked33 = new HashSet();
        List allowedAnarchies = List.of();
        this.allowedAnarchies = allowedAnarchies;
    }

    public void update178(Minecraft mc) {
        execStep494(this, mc);
    }

    public void request(int anarchy) {
        requestImpl(this, anarchy);
    }

    public void process265(int i) {
        Object obj = this;
        requestImpl(obj, i);
        MillisTimer millisTimer = ((WardenAnarchySwitcher)obj).millisTimer59;
        long l = ((WardenAnarchySwitcher)obj).stamp395;
        MillisTimer.setElapsedMillisImpl(millisTimer, l);
        }

    public void cancel() {
        cancelImpl(this);
    }

    public boolean isSwitching() {
        Object instance = this;
        int targetAnarchy = ((WardenAnarchySwitcher)instance).targetAnarchy;
        return targetAnarchy != 0;
        }

    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public void setAllowedAnarchies(List anarchies) {
        setAllowedAnarchiesImpl(this, anarchies);
    }

    public int computeIndex143(String str) {
        return runStep186(this, str);
    }

    private void lmb_tick_3() {
        Object obj = this;
        ((WardenAnarchySwitcher)obj).enabled433 = true;
        }

    private boolean lmb_tick_2(long l, int i, Minecraft var4_arg, ClientLevel var5_arg) {
        Object obj = this;
        Object obj2 = var4_arg;
        Object obj3 = var5_arg;
        return Long.compare(((WardenAnarchySwitcher)obj).generation, l) == 0
            && ((WardenAnarchySwitcher)obj).targetAnarchy == i
            && ((Minecraft)obj2).level == obj3;
        }

    private void lmb_tick_1() {
        Object obj = this;
        ((WardenAnarchySwitcher)obj).enabled433 = true;
        }

    private boolean lmb_tick_0(long l, int i, Minecraft var4_arg, ClientLevel var5_arg) {
        Object obj = this;
        Object obj2 = var4_arg;
        Object obj3 = var5_arg;
        if (Long.compare(((WardenAnarchySwitcher)obj).generation, l) != 0) {
            return false;
        } else {
            WardenAnarchySwitcher.Detour detour = ((WardenAnarchySwitcher)obj).detour;
            WardenAnarchySwitcher.Detour other = WardenAnarchySwitcher.Detour.other;
            if (detour != other) {
                return false;
            } else {
                return ((WardenAnarchySwitcher)obj).count1079 != i ? false : ((Minecraft)obj2).level == obj3;
            }
        }
        }

    private static BooleanSupplier resolveBooleanSupplier71(WardenAnarchySwitcher wardenAnarchySwitcher, long l, int i, Minecraft mc, ClientLevel level) {
        return makeReturn529(wardenAnarchySwitcher, l, i, mc, level);
    }

    private static Runnable resolveRunnable130(WardenAnarchySwitcher wardenAnarchySwitcher) {
        return makeReturn530(wardenAnarchySwitcher);
    }

    private static BooleanSupplier resolveBooleanSupplier51(WardenAnarchySwitcher wardenAnarchySwitcher, long l, int i, Minecraft mc, ClientLevel level) {
        return makeReturn531(wardenAnarchySwitcher, l, i, mc, level);
    }

    private static Runnable resolveRunnable93(WardenAnarchySwitcher wardenAnarchySwitcher) {
        return makeReturn532(wardenAnarchySwitcher);
    }

    public static void cancelImpl(Object instance) {
        execStep423(instance);
        ((WardenAnarchySwitcher)instance).targetAnarchy = 0;
        long generation = ((WardenAnarchySwitcher)instance).generation + 1L;
        ((WardenAnarchySwitcher)instance).generation = generation;
        ((WardenAnarchySwitcher)instance).enabled433 = false;
    }

    public static int runStep186(Object obj, Object obj2) {
        String obj3 = ((String)obj2).strip();
        Locale root = Locale.ROOT;
        String str = obj3.toLowerCase(root);
        if (((WardenAnarchySwitcher)obj).targetAnarchy != 0 && evalCheck123(str)) {
            long obj4 = System.currentTimeMillis();
            WardenAnarchySwitcher.Detour detour = ((WardenAnarchySwitcher)obj).detour;
            WardenAnarchySwitcher.Detour other = WardenAnarchySwitcher.Detour.other;
            if (detour == other) {
                int obj5 = calcNum52(obj);
                ((WardenAnarchySwitcher)obj).count1079 = obj5;
                long l = calcNum82(1000L, 2000L);
                long l2 = obj4 + l;
                ((WardenAnarchySwitcher)obj).stamp397 = l2;
            } else {
                label35: {
                    WardenAnarchySwitcher.Detour detour2 = ((WardenAnarchySwitcher)obj).detour;
                    WardenAnarchySwitcher.Detour none = WardenAnarchySwitcher.Detour.none;
                    if (detour2 == none && ((WardenAnarchySwitcher)obj).count1080 > 0) {
                        long obj6 = ((WardenAnarchySwitcher)obj).stamp396;
                        if (Long.compare(obj4 - obj6, 60000L) < 0) {
                            WardenAnarchySwitcher.Detour detour3 = WardenAnarchySwitcher.Detour.other;
                            ((WardenAnarchySwitcher)obj).detour = detour3;
                            ((WardenAnarchySwitcher)obj).count1080 = 0;
                            int i = calcNum52(obj);
                            ((WardenAnarchySwitcher)obj).count1079 = i;
                            long l3 = calcNum82(1000L, 2000L);
                            long l4 = obj4 + l3;
                            ((WardenAnarchySwitcher)obj).stamp397 = l4;
                            break label35;
                        }
                    }

                    WardenAnarchySwitcher.Detour detour4 = ((WardenAnarchySwitcher)obj).detour;
                    WardenAnarchySwitcher.Detour none2 = WardenAnarchySwitcher.Detour.none;
                    if (detour4 == none2) {
                        ((WardenAnarchySwitcher)obj).count1080 = 1;
                        ((WardenAnarchySwitcher)obj).stamp396 = obj4;
                        long l5 = obj4 + 5000L;
                        ((WardenAnarchySwitcher)obj).stamp397 = l5;
                    }
                }
            }

            ((WardenAnarchySwitcher)obj).enabled433 = false;
            MillisTimer millisTimer = ((WardenAnarchySwitcher)obj).millisTimer59;
            long l6 = ((WardenAnarchySwitcher)obj).stamp395;
            MillisTimer.setElapsedMillisImpl(millisTimer, l6);
            return 0;
        } else {
            if (((WardenAnarchySwitcher)obj).targetAnarchy == 0 || !((WardenAnarchySwitcher)obj).enabled433) {
                return 0;
            }

            if (!str.contains("[⚠] данной команды не существует!")
                && !str.equals("данной анархии не существует")
                && !str.equals("данной анархии не существует!")) {
                return 0;
            }

            int targetAnarchy = ((WardenAnarchySwitcher)obj).targetAnarchy;
            cancelImpl(obj);
            return targetAnarchy;
        }
    }

    public static void execStep494(Object obj, Object obj2) {
        Object obj3 = ((WardenAnarchySwitcher)obj).state534;
        LocalPlayer player = ((Minecraft)obj2).player;
        if (obj3 == player) {
            Object obj4 = ((WardenAnarchySwitcher)obj).state535;
            ClientLevel level = ((Minecraft)obj2).level;
            if (obj4 == level) {
                return;
            }
        }

        LocalPlayer player2 = ((Minecraft)obj2).player;
        ((WardenAnarchySwitcher)obj).state534 = player2;
        ClientLevel level2 = ((Minecraft)obj2).level;
        ((WardenAnarchySwitcher)obj).state535 = level2;
        ((WardenAnarchySwitcher)obj).enabled433 = false;
        MillisTimer.resetImpl(((WardenAnarchySwitcher)obj).millisTimer58);
    }

    public static void requestImpl(Object instance, int anarchy) {
        if (((WardenAnarchySwitcher)instance).targetAnarchy != anarchy) {
            execStep423(instance);
            ((WardenAnarchySwitcher)instance).targetAnarchy = anarchy;
            long generation = ((WardenAnarchySwitcher)instance).generation + 1L;
            ((WardenAnarchySwitcher)instance).generation = generation;
            ((WardenAnarchySwitcher)instance).enabled433 = false;
            MillisTimer millisTimer = ((WardenAnarchySwitcher)instance).millisTimer59;
            long l = ((WardenAnarchySwitcher)instance).stamp395;
            MillisTimer.setElapsedMillisImpl(millisTimer, l);
        }
    }

    public static void setAllowedAnarchiesImpl(Object instance, Object anarchies) {
        ((WardenAnarchySwitcher)instance).allowedAnarchies = (List)anarchies;
    }

    public static void tickImpl(Object instance, Object obj) {
        if (((Minecraft)obj).player != null && AnarchyServerContext.isFuntime()) {
            int obj2 = AnarchyServerContext.anarchy();
            if (((WardenAnarchySwitcher)instance).targetAnarchy != 0) {
                int targetAnarchy = ((WardenAnarchySwitcher)instance).targetAnarchy;
                if (obj2 == targetAnarchy) {
                    cancelImpl(instance);
                } else {
                    MillisTimer obj3 = ((WardenAnarchySwitcher)instance).millisTimer58;
                    long l = ((WardenAnarchySwitcher)instance).stamp394;
                    if (MillisTimer.hasElapsedImpl(obj3, l)) {
                        long obj4 = System.currentTimeMillis();
                        long l2 = ((WardenAnarchySwitcher)instance).stamp397;
                        if (Long.compare(obj4, l2) >= 0) {
                            WardenAnarchySwitcher.Detour detour = ((WardenAnarchySwitcher)instance).detour;
                            WardenAnarchySwitcher.Detour other = WardenAnarchySwitcher.Detour.other;
                            if (detour == other) {
                                int obj5 = ((WardenAnarchySwitcher)instance).count1079;
                                if (obj2 == obj5) {
                                    WardenAnarchySwitcher.Detour detour2 = WardenAnarchySwitcher.Detour.hub;
                                    ((WardenAnarchySwitcher)instance).detour = detour2;
                                    long l3 = calcNum82(1000L, 2000L);
                                    long l4 = obj4 + l3;
                                    ((WardenAnarchySwitcher)instance).stamp397 = l4;
                                    MillisTimer.setElapsedMillisImpl(((WardenAnarchySwitcher)instance).millisTimer59, 2000L);
                                } else {
                                    MillisTimer obj6 = ((WardenAnarchySwitcher)instance).millisTimer59;
                                    long l5 = ((WardenAnarchySwitcher)instance).stamp395;
                                    if (!MillisTimer.pollImpl(obj6, l5)) {
                                        if (obj2 != -1) {
                                            return;
                                        }

                                        MillisTimer obj7 = ((WardenAnarchySwitcher)instance).millisTimer59;
                                        long l6 = ((WardenAnarchySwitcher)instance).stamp395 / 2L;
                                        if (!MillisTimer.pollImpl(obj7, l6)) {
                                            return;
                                        }
                                    }

                                    int obj8 = ((WardenAnarchySwitcher)instance).count1079;
                                    long generation = ((WardenAnarchySwitcher)instance).generation;
                                    ClientLevel level = ((Minecraft)obj).level;
                                    String str = ("an" + obj8);
                                    BooleanSupplier booleanSupplier = resolveBooleanSupplier71((WardenAnarchySwitcher)instance, generation, obj8, (Minecraft)obj, level);
                                    Runnable task = resolveRunnable130((WardenAnarchySwitcher)instance);
                                    WardenCommandSender.send((Minecraft)obj, str, booleanSupplier, task);
                                    ContainerClickPackets.closeContainer(((Minecraft)obj).player, 0);
                                }
                            } else {
                                WardenAnarchySwitcher.Detour detour3 = ((WardenAnarchySwitcher)instance).detour;
                                WardenAnarchySwitcher.Detour hub = WardenAnarchySwitcher.Detour.hub;
                                if (detour3 == hub) {
                                    if (obj2 != -1) {
                                        if (MillisTimer.pollImpl(((WardenAnarchySwitcher)instance).millisTimer59, 2000L)) {
                                            WardenCommandSender.send((Minecraft)obj, "hub");
                                            ContainerClickPackets.closeContainer(((Minecraft)obj).player, 0);
                                        }

                                        return;
                                    }

                                    WardenAnarchySwitcher.Detour detour4 = WardenAnarchySwitcher.Detour.none;
                                    ((WardenAnarchySwitcher)instance).detour = detour4;
                                    ((WardenAnarchySwitcher)instance).tracked33.clear();
                                    MillisTimer millisTimer = ((WardenAnarchySwitcher)instance).millisTimer59;
                                    long l7 = ((WardenAnarchySwitcher)instance).stamp395;
                                    MillisTimer.setElapsedMillisImpl(millisTimer, l7);
                                }

                                MillisTimer obj9 = ((WardenAnarchySwitcher)instance).millisTimer59;
                                long l8 = ((WardenAnarchySwitcher)instance).stamp395;
                                if (!MillisTimer.pollImpl(obj9, l8)) {
                                    if (obj2 != -1) {
                                        return;
                                    }

                                    MillisTimer obj10 = ((WardenAnarchySwitcher)instance).millisTimer59;
                                    long l9 = ((WardenAnarchySwitcher)instance).stamp395 / 2L;
                                    if (!MillisTimer.pollImpl(obj10, l9)) {
                                        return;
                                    }
                                }

                                int targetAnarchy2 = ((WardenAnarchySwitcher)instance).targetAnarchy;
                                long generation2 = ((WardenAnarchySwitcher)instance).generation;
                                ClientLevel level2 = ((Minecraft)obj).level;
                                String str2 = ("an" + targetAnarchy2);
                                BooleanSupplier booleanSupplier2 = resolveBooleanSupplier51((WardenAnarchySwitcher)instance, generation2, targetAnarchy2, (Minecraft)obj, level2);
                                Runnable task2 = resolveRunnable93((WardenAnarchySwitcher)instance);
                                WardenCommandSender.send((Minecraft)obj, str2, booleanSupplier2, task2);
                                ContainerClickPackets.closeContainer(((Minecraft)obj).player, 0);
                            }
                        }
                    }
                }
            }
        }
    }

    public static boolean evalCheck123(Object obj) {
        if (!((String)obj).contains("кикнут")) {
            return false;
        } else {
            return ((String)obj).contains("при подключении") ? true : ((String)obj).contains("привяжите");
        }
    }

    public static int calcNum52(Object obj) {
        Object obj2 = obj;
        ArrayList list = new ArrayList();

        for (Object obj3 : WardenAnarchyPresets.ANARCHIES) {
            int obj4 = (Integer)obj3;
            int targetAnarchy2 = ((WardenAnarchySwitcher)obj2).targetAnarchy;
            if (obj4 != targetAnarchy2) {
                List allowedAnarchies = ((WardenAnarchySwitcher)obj2).allowedAnarchies;
                Integer i = obj4;
                if (!allowedAnarchies.contains(i)) {
                    Set obj5 = ((WardenAnarchySwitcher)obj2).tracked33;
                    Integer i2 = obj4;
                    if (!obj5.contains(i2)) {
                        Integer obj6 = obj4;
                        list.add(obj6);
                    }
                }
            }
        }

        if (list.isEmpty()) {
            ((WardenAnarchySwitcher)obj2).tracked33.clear();

            for (Object obj7 : WardenAnarchyPresets.ANARCHIES) {
                int obj8 = (Integer)obj7;
                int targetAnarchy = ((WardenAnarchySwitcher)obj2).targetAnarchy;
                if (obj8 != targetAnarchy) {
                    Integer obj9 = obj8;
                    list.add(obj9);
                }
            }
        }

        ThreadLocalRandom obj10 = ThreadLocalRandom.current();
        int i3 = list.size();
        int i4 = obj10.nextInt(i3);
        Object obj11 = list.get(i4);
        int i5 = (Integer)obj11;
        Set set = ((WardenAnarchySwitcher)obj2).tracked33;
        Integer i6 = i5;
        set.add(i6);
        return i5;
    }

    public static void execStep423(Object obj) {
        WardenAnarchySwitcher.Detour detour = WardenAnarchySwitcher.Detour.none;
        ((WardenAnarchySwitcher)obj).detour = detour;
        ((WardenAnarchySwitcher)obj).count1079 = 0;
        ((WardenAnarchySwitcher)obj).tracked33.clear();
        ((WardenAnarchySwitcher)obj).count1080 = 0;
        ((WardenAnarchySwitcher)obj).stamp397 = 0L;
    }

    public static long calcNum82(long l, long l2) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        long l3 = l2 + 1L;
        return obj.nextLong(l, l3);
    }

    public static BooleanSupplier makeReturn529(WardenAnarchySwitcher wardenAnarchySwitcher, long l, int i, Minecraft mc, ClientLevel level) {
        return () -> WardenAnarchySwitcher.readValue1194(wardenAnarchySwitcher, l, i, mc, level);
    }

    public static Runnable makeReturn530(WardenAnarchySwitcher wardenAnarchySwitcher) {
        return () -> { WardenAnarchySwitcher.writeValue896(wardenAnarchySwitcher); };
    }

    public static BooleanSupplier makeReturn531(WardenAnarchySwitcher wardenAnarchySwitcher, long l, int i, Minecraft mc, ClientLevel level) {
        return () -> WardenAnarchySwitcher.readValue1195(wardenAnarchySwitcher, l, i, mc, level);
    }

    public static Runnable makeReturn532(WardenAnarchySwitcher wardenAnarchySwitcher) {
        return () -> { WardenAnarchySwitcher.writeValue897(wardenAnarchySwitcher); };
    }

    public static boolean readValue1194(WardenAnarchySwitcher wardenAnarchySwitcher, long l, int i, Minecraft mc, ClientLevel level) {
        return wardenAnarchySwitcher.lmb_tick_0(l, i, mc, level);
    }

    public static void writeValue896(WardenAnarchySwitcher wardenAnarchySwitcher) {
        wardenAnarchySwitcher.lmb_tick_1();
    }

    public static boolean readValue1195(WardenAnarchySwitcher wardenAnarchySwitcher, long l, int i, Minecraft mc, ClientLevel level) {
        return wardenAnarchySwitcher.lmb_tick_2(l, i, mc, level);
    }

    public static void writeValue897(WardenAnarchySwitcher wardenAnarchySwitcher) {
        wardenAnarchySwitcher.lmb_tick_3();
    }

    public enum Detour {
        none,
        other,
        hub;

        public static Object resolveObject593(Object obj) {
            Enum obj2 = Enum.valueOf(WardenAnarchySwitcher.Detour.class, (String)obj);
            return (WardenAnarchySwitcher.Detour)obj2;
        }

        public static Object resolveObject486() {
            return (WardenAnarchySwitcher.Detour[])values().clone();
        }

        public static Object resolveObject154() {
            WardenAnarchySwitcher.Detour[] obj = new WardenAnarchySwitcher.Detour[3];
            WardenAnarchySwitcher.Detour none2 = none;
            obj[0] = none2;
            WardenAnarchySwitcher.Detour other2 = other;
            obj[1] = other2;
            WardenAnarchySwitcher.Detour hub2 = hub;
            obj[2] = hub2;
            return obj;
        }
    }

}
