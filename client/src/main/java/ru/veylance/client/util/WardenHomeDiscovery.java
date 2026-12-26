package ru.veylance.client.util;

import com.mojang.brigadier.suggestion.Suggestion;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import net.minecraft.world.phys.Vec3;

public final class WardenHomeDiscovery {
    private final WardenWorldState worldState;
    private final WardenAnarchySwitcher anarchySwitcher;
    private final Consumer onMessage;
    private final WardenHomeStore homeStore;
    private final Set tracked28;
    private final ArrayDeque arrayDeque8;
    private final MillisTimer millisTimer44;
    private final MillisTimer millisTimer45;
    private int count929;
    private int count930;
    private boolean enabled318;
    private boolean enabled319;
    private Object state447;
    private Object state448;
    private Object state449;
    private String label387;

    public WardenHomeDiscovery(WardenWorldState wardenWorldState, WardenAnarchySwitcher wardenAnarchySwitcher, Consumer consumer) {
        this.homeStore = new WardenHomeStore();
        this.tracked28 = new HashSet();
        this.arrayDeque8 = new ArrayDeque();
        this.millisTimer44 = new MillisTimer();
        this.millisTimer45 = new MillisTimer();
        this.count929 = -1;
        this.count930 = -1;
        this.label387 = "Чтение точек дома";
        this.worldState = wardenWorldState;
        this.anarchySwitcher = wardenAnarchySwitcher;
        this.onMessage = consumer;
    }

    public void update125(Minecraft mc) {
        execStep213(this, mc);
    }

    public void cancel() {
        cancelImpl(this);
    }

    public String status() {
        return (String)statusImpl(this);
    }

    public boolean prepare(Minecraft var1_arg, List var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        Object obj3 = instance;
        WardenHomeStore homeStore = ((WardenHomeDiscovery)instance).homeStore;
        WardenWorldState worldState = ((WardenHomeDiscovery)instance).worldState;
        if (WardenHomeStore.loadImpl(homeStore, obj, worldState)) {
            cancelImpl(instance);
            ((WardenHomeDiscovery)instance).tracked28.clear();
        }

        Set obj4 = ((WardenHomeDiscovery)instance).tracked28;
        Predicate pred = resolvePredicate19((WardenHomeDiscovery)instance);
        obj4.removeIf(pred);

        for (Object obj5 : (List)obj2) {
            int obj6 = (Integer)obj5;
            int i = ((WardenHomeDiscovery)obj3).count930;
            if (obj6 != i && !((List)WardenWorldState.homesImpl(((WardenHomeDiscovery)obj3).worldState, obj6)).isEmpty()) {
                Set obj7 = ((WardenHomeDiscovery)obj3).tracked28;
                Integer i2 = obj6;
                obj7.add(i2);
            }
        }

        Stream obj8 = ((List)obj2).stream();
        Predicate pred2 = resolvePredicate75((WardenHomeDiscovery)obj3);
        Object obj9 = obj8.filter(pred2).findFirst().orElse(null);
        Integer i3 = (Integer)obj9;
        if (i3 == null) {
            return true;
        }

        int obj10 = ((WardenHomeDiscovery)obj3).count930;
        int i4 = i3;
        if (obj10 != i4) {
            cancelImpl(obj3);
            int i5 = i3;
            ((WardenHomeDiscovery)obj3).count930 = i5;
        }

        int obj11 = AnarchyServerContext.anarchy();
        int i6 = ((WardenHomeDiscovery)obj3).count930;
        if (obj11 != i6) {
            WardenAnarchySwitcher anarchySwitcher = ((WardenHomeDiscovery)obj3).anarchySwitcher;
            int i7 = ((WardenHomeDiscovery)obj3).count930;
            WardenAnarchySwitcher.requestImpl(anarchySwitcher, i7);
            int i8 = ((WardenHomeDiscovery)obj3).count930;
            String str = ("Загрузка домов: переход на анархию " + i8);
            ((WardenHomeDiscovery)obj3).label387 = str;
            return false;
        }

        if (!MillisTimer.hasElapsedImpl(((WardenHomeDiscovery)obj3).anarchySwitcher.millisTimer58, 500L)) {
            return false;
        }

        if (((WardenHomeDiscovery)obj3).count929 >= 0) {
            if (MillisTimer.hasElapsedImpl(((WardenHomeDiscovery)obj3).millisTimer44, 3000L)) {
                if (!((WardenHomeDiscovery)obj3).enabled319) {
                    ((WardenHomeDiscovery)obj3).enabled319 = true;
                    execStep61(obj3, obj, "home ");
                } else {
                    execStep18(obj3, "Сервер не ответил на запрос точек warden*");
                }
            }

            return false;
        } else if (((WardenHomeDiscovery)obj3).state447 == null) {
            if (!((WardenHomeDiscovery)obj3).arrayDeque8.isEmpty()) {
                Object obj15 = ((WardenHomeDiscovery)obj3).arrayDeque8.removeFirst();
                String str3 = (String)obj15;
                ((WardenHomeDiscovery)obj3).state447 = str3;
                ((WardenHomeDiscovery)obj3).state448 = null;
                MillisTimer.resetImpl(((WardenHomeDiscovery)obj3).millisTimer44);
                Object obj16 = ((WardenHomeDiscovery)obj3).state447;
                String str4 = ("home " + obj16);
                WardenCommandSender.send((Minecraft)obj, str4);
                Object obj17 = ((WardenHomeDiscovery)obj3).state447;
                String str5 = ("Загрузка координат: " + obj17);
                ((WardenHomeDiscovery)obj3).label387 = str5;
                return false;
            } else if (!((WardenHomeDiscovery)obj3).enabled318) {
                execStep61(obj3, obj, "home warden");
                return false;
            } else {
                WardenWorldState worldState2 = ((WardenHomeDiscovery)obj3).worldState;
                int i10 = ((WardenHomeDiscovery)obj3).count930;
                if (((List)WardenWorldState.homesImpl(worldState2, i10)).isEmpty()) {
                    int obj18 = ((WardenHomeDiscovery)obj3).count930;
                    String str6 = ("Сервер не вернул точки warden* для анархии " + obj18);
                    execStep18(obj3, str6);
                    return false;
                } else {
                    Set obj19 = ((WardenHomeDiscovery)obj3).tracked28;
                    Integer i11 = ((WardenHomeDiscovery)obj3).count930;
                    obj19.add(i11);
                    return false;
                }
            }
        } else {
            if (((WardenHomeDiscovery)obj3).state448 != null && MillisTimer.hasElapsedImpl(((WardenHomeDiscovery)obj3).millisTimer45, 150L)) {
                WardenWorldState worldState3 = ((WardenHomeDiscovery)obj3).worldState;
                Object obj12 = ((WardenHomeDiscovery)obj3).state447;
                Object obj13 = ((WardenHomeDiscovery)obj3).state448;
                int i9 = ((WardenHomeDiscovery)obj3).count930;
                MillisTimer millisTimer = new MillisTimer();
                WardenHome wardenHome = new WardenHome((String)obj12, (Vec3)obj13, i9, millisTimer);
                WardenWorldState.register_homeImpl(worldState3, wardenHome);
                ((WardenHomeDiscovery)obj3).state447 = null;
                ((WardenHomeDiscovery)obj3).state448 = null;
                return false;
            }

            if (MillisTimer.hasElapsedImpl(((WardenHomeDiscovery)obj3).millisTimer44, 15000L)) {
                Object obj14 = ((WardenHomeDiscovery)obj3).state447;
                String str2 = ("Не получены координаты дома " + obj14);
                execStep18(obj3, str2);
            }

            return false;
        }
        }

    public void suggestions(Minecraft mc, ClientboundCommandSuggestionsPacket clientboundCommandSuggestionsPacket) {
        suggestionsImpl(this, mc, clientboundCommandSuggestionsPacket);
    }

    public boolean check189(int i) {
        Object obj = this;
        int i2 = ((WardenHomeDiscovery)obj).count930;
        return i == i2 && ((WardenHomeDiscovery)obj).count929 >= 0 && ((WardenHomeDiscovery)obj).state447 == null && ((WardenHomeDiscovery)obj).arrayDeque8.isEmpty();
        }

    public boolean check190(Minecraft mc) {
        return runStep10(this, mc);
    }

    private static boolean lmb_suggestions_0(String var0_arg, WardenHome var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((String)WardenHome.nameImpl(obj2)).equals(obj);
        }

    private boolean lmb_prepare_1(Integer var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        boolean flag = ((WardenHomeDiscovery)obj).tracked28.contains(obj2);
        return !flag;
        }

    private boolean lmb_prepare_0(Integer var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        WardenWorldState worldState = ((WardenHomeDiscovery)obj).worldState;
        int i = (Integer)obj2;
        return ((List)WardenWorldState.homesImpl(worldState, i)).isEmpty();
        }

    private static Predicate<Integer> resolvePredicate19(WardenHomeDiscovery wardenHomeDiscovery) {
        return makeReturn102(wardenHomeDiscovery);
    }

    private static Predicate<Integer> resolvePredicate75(WardenHomeDiscovery wardenHomeDiscovery) {
        return makeReturn103(wardenHomeDiscovery);
    }

    private static IntPredicate resolveIntPredicate3() {
        return ((IntPredicate)((_p0) -> Character.isWhitespace(_p0)));
    }

    private static Predicate<WardenHome> resolvePredicate98(String str) {
        return makeReturn104(str);
    }

    public static void cancelImpl(Object instance) {
        ((WardenHomeDiscovery)instance).count929 = -1;
        ((WardenHomeDiscovery)instance).count930 = -1;
        ((WardenHomeDiscovery)instance).enabled318 = false;
        ((WardenHomeDiscovery)instance).enabled319 = false;
        ((WardenHomeDiscovery)instance).state447 = null;
        ((WardenHomeDiscovery)instance).state448 = null;
        ((WardenHomeDiscovery)instance).arrayDeque8.clear();
    }

    public static Object statusImpl(Object instance) {
        return ((WardenHomeDiscovery)instance).label387;
    }

    public static void execStep213(Object obj, Object obj2) {
        cancelImpl(obj);
        ((WardenHomeDiscovery)obj).tracked28.clear();
        WardenHomeStore homeStore = ((WardenHomeDiscovery)obj).homeStore;
        WardenWorldState worldState = ((WardenHomeDiscovery)obj).worldState;
        WardenHomeStore.loadImpl(homeStore, obj2, worldState);
    }

    public static void suggestionsImpl(Object instance, Object obj, Object obj2) {
        Object obj3 = instance;
        if (((WardenHomeDiscovery)instance).count929 >= 0) {
            int obj4 = ((ClientboundCommandSuggestionsPacket)obj2).id();
            int i = ((WardenHomeDiscovery)instance).count929;
            if (obj4 == i) {
                int obj5 = AnarchyServerContext.anarchy();
                int i2 = ((WardenHomeDiscovery)instance).count930;
                if (obj5 == i2) {
                    ((WardenHomeDiscovery)instance).count929 = -1;
                    LinkedHashSet linkedHashSet = new LinkedHashSet();

                    for (Object obj6 : ((ClientboundCommandSuggestionsPacket)obj2).toSuggestions().getList()) {
                        Suggestion obj7 = (Suggestion)obj6;
                        Object obj8 = ((WardenHomeDiscovery)obj3).state449;
                        String str = ("/" + obj8);
                        String str2 = obj7.apply(str);
                        if (str2.startsWith("/home ")) {
                            int obj9 = "/home ".length();
                            String str3 = str2.substring(obj9).trim();
                            Locale root = Locale.ROOT;
                            if (str3.toLowerCase(root).startsWith("warden")) {
                                IntStream obj10 = str3.chars();
                                IntPredicate intPredicate = resolveIntPredicate3();
                                if (obj10.noneMatch(intPredicate)) {
                                    linkedHashSet.add(str3);
                                }
                            }
                        }
                    }

                    if (linkedHashSet.isEmpty() && !((WardenHomeDiscovery)obj3).enabled319) {
                        ((WardenHomeDiscovery)obj3).enabled319 = true;
                        execStep61(obj3, obj, "home ");
                        return;
                    }

                    ((WardenHomeDiscovery)obj3).enabled318 = true;

                    for (Object obj11 : linkedHashSet) {
                        String obj12 = (String)obj11;
                        WardenWorldState worldState = ((WardenHomeDiscovery)obj3).worldState;
                        int i3 = ((WardenHomeDiscovery)obj3).count930;
                        Stream stream2 = ((List)WardenWorldState.homesImpl(worldState, i3)).stream();
                        Predicate pred = resolvePredicate98(obj12);
                        if (stream2.noneMatch(pred)) {
                            ((WardenHomeDiscovery)obj3).arrayDeque8.addLast(obj12);
                        }
                    }

                    return;
                }
            }
        }
    }

    public static boolean runStep10(Object obj, Object obj2) {
        int obj3 = AnarchyServerContext.anarchy();
        if (((WardenHomeDiscovery)obj).state447 != null) {
            if (obj3 >= 0) {
                int obj4 = ((WardenHomeDiscovery)obj).count930;
                if (obj3 != obj4) {
                    return false;
                }
            }

            Vec3 obj5 = ((Minecraft)obj2).player.position();
            Vec3 vec3 = new Vec3(0.5, 90.0, 0.5);
            if (!obj5.equals(vec3)) {
                ((WardenHomeDiscovery)obj).state448 = obj5;
                MillisTimer.resetImpl(((WardenHomeDiscovery)obj).millisTimer45);
            }

            return true;
        } else {
            return false;
        }
    }

    public static void execStep18(Object obj, Object obj2) {
        WardenWorldState worldState = ((WardenHomeDiscovery)obj).worldState;
        int i = ((WardenHomeDiscovery)obj).count930;
        if (!((List)WardenWorldState.homesImpl(worldState, i)).isEmpty()) {
            Set obj3 = ((WardenHomeDiscovery)obj).tracked28;
            Integer i2 = ((WardenHomeDiscovery)obj).count930;
            obj3.add(i2);
            cancelImpl(obj);
        } else {
            cancelImpl(obj);
            ((WardenHomeDiscovery)obj).onMessage.accept(obj2);
        }
    }

    public static void execStep61(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        ((WardenHomeDiscovery)obj).state449 = obj3;
        int i = 1;

        while (true) {
            int obj7 = ((String)obj6).length();
            if (i > obj7) {
                MillisTimer.resetImpl(((WardenHomeDiscovery)obj4).millisTimer44);
                int i3 = ((WardenHomeDiscovery)obj4).count930;
                String str2 = ("Чтение точек warden*: анархия " + i3);
                ((WardenHomeDiscovery)obj4).label387 = str2;
                return;
            }

            ClientPacketListener connection = ((Minecraft)obj5).player.connection;
            String str = ((String)obj6).substring(0, i);
            int i2 = CommandSuggestionRequests.sendWithId(connection, str);
            ((WardenHomeDiscovery)obj4).count929 = i2;
            i++;
        }
    }

    public static Predicate<Integer> makeReturn102(WardenHomeDiscovery wardenHomeDiscovery) {
        return (_p0) -> WardenHomeDiscovery.readValue342(wardenHomeDiscovery, (Integer)_p0);
    }

    public static Predicate<Integer> makeReturn103(WardenHomeDiscovery wardenHomeDiscovery) {
        return (_p0) -> WardenHomeDiscovery.readValue343(wardenHomeDiscovery, (Integer)_p0);
    }

    public static Predicate<WardenHome> makeReturn104(String str) {
        return (_p0) -> WardenHomeDiscovery.readValue344(str, (WardenHome)_p0);
    }

    public static boolean readValue342(WardenHomeDiscovery wardenHomeDiscovery, Integer i) {
        return wardenHomeDiscovery.lmb_prepare_0(i);
    }

    public static boolean readValue343(WardenHomeDiscovery wardenHomeDiscovery, Integer i) {
        return wardenHomeDiscovery.lmb_prepare_1(i);
    }

    public static boolean readValue344(String str, WardenHome wardenHome) {
        return lmb_suggestions_0(str, wardenHome);
    }

}
