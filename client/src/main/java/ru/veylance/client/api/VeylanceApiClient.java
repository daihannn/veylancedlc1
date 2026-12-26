package ru.veylance.client.api;
import ru.veylance.client.util.BikeRideController;
import ru.veylance.client.util.ClientHardwareId;
import ru.veylance.client.util.ClientOnlineServices;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.ClientProfile;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.cosmetic.RemoteCosmeticResolver;
import ru.veylance.client.util.VehicleState;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.reflect.Array;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class VeylanceApiClient {
    private static final Object state152;
    private static final Object state153;
    private static final Object state154;
    public static final String label284 = "https://veylance.fun";
    public static final String label285 = "";
    private static volatile Object state155;
    private static volatile Object state156;
    private static volatile Object state157;
    private static volatile Object state158;
    private static volatile Object state159;
    private static volatile long stamp114;
    private static volatile Object state160;
    private static volatile Object state161;
    private static final Object state162;
    private static final Object state163;
    private static volatile Object state164;
    private static volatile Object state165;
    private static final Object state166;
    public static final long stamp115 = 6000L;
    private static final Object state167;
    private static final Object state168;
    private static final Object state169;
    private static final Object state170;
    private static final Object state171;
    private static final Object state172;
    private static volatile int count315;
    private static volatile int count316;
    private static volatile int count317;
    private static volatile Object state173;
    private static volatile Object state174;
    private static volatile Object state175;
    private static volatile long stamp116;
    private static volatile long stamp117;
    private static final Object state176;
    private static final Object state177;
    private static final Object state178;
    private static final int count318 = 16;
    private static int count319;
    private static volatile Object state179;
    private static volatile long stamp118;
    public static volatile String label287;
    public static volatile long stamp119;

    public static void apply11(Consumer var0_arg) {
        Object obj = var0_arg;
        ((List)state170).add(obj);
        }

    public static String avatar(String str) {
        return (String)avatarImpl(str);
    }

    public static int computeIndex67() {
        return runStep168();
    }

    public static boolean check43() {
        long obj = stamp117;
        long l = System.currentTimeMillis();
        int i = Long.compare(obj, l);
        return i > 0;
        }

    public static String normalizeText3(String var0_arg) {
        Object obj = var0_arg;
        if (obj != null && !((String)obj).isBlank()) {
            Object obj2 = resolveObject193(obj);
            Locale locale = Locale.ROOT;
            String str = ((String)obj).toLowerCase(locale).replace('ё', 'е');
            Iterator it = ((List)state173).iterator();

            while (true) {
                if (it.hasNext()) {
                    Object obj3 = it.next();
                    Object obj4 = resolveObject617((String)obj3);
                    if (!((String)obj2).contains((CharSequence)obj4)) {
                        continue;
                    }

                    Stream obj5 = ((List)state175).stream();
                    Objects.requireNonNull(str);
                    Predicate pred = resolvePredicate89(str);
                    if (obj5.anyMatch(pred)) {
                        break;
                    }

                    Stream obj6 = ((List)state174).stream();
                    Objects.requireNonNull(str);
                    Predicate pred2 = resolvePredicate126(str);
                    if (!obj6.anyMatch(pred2)) {
                        break;
                    }
                }

                if (!((String)obj2).isEmpty()) {
                    int obj8 = ((List)state176).size();
                    int i = count317 - 1;
                    if (obj8 >= i) {
                        Object obj9 = state176;
                        int i2 = ((List)state176).size();
                        int i3 = count317 - 1;
                        int i4 = i2 - i3;
                        int i5 = ((List)state176).size();
                        Stream stream2 = ((List)obj9).subList(i4, i5).stream();
                        Objects.requireNonNull(obj2);
                        Predicate pred3 = resolvePredicate87((String)obj2);
                        if (stream2.allMatch(pred3)) {
                            int obj10 = count317;
                            int i6 = count316;
                            return (String)(("Одно и то же " + obj10 + " раза подряд: повторы удалятся, мут на " + i6 + " с"));
                        }
                    }
                }

                return null;
            }

            int obj7 = count316;
            return (String)(("Реклама других клиентов: сообщение удалится, мут на " + obj7 + " с"));
        } else {
            return null;
        }
        }

    private VeylanceApiClient() {
    }

    public static VeylanceApiClient.State state() {
        return (VeylanceApiClient.State)stateImpl();
    }

    public static String error() {
        return (String)(state156);
        }

    public static long ping() {
        return stamp114;
        }

    public static String url() {
        return (String)urlImpl();
    }

    public static String key() {
        return (String)keyImpl();
    }

    public static List channels() {
        return (List)(state161);
        }

    public static VeylanceApiClient.Party party() {
        return (VeylanceApiClient.Party)(state160);
        }

    public static List marks() {
        return (List)(List.copyOf((Collection)state166));
        }

    public static boolean online() {
        return onlineImpl();
    }

    public static boolean user(String str) {
        return userImpl(str);
    }

    public static String role(String str) {
        return (String)roleImpl(str);
    }

    public static List users() {
        return (List)(List.copyOf(((Map)state162).keySet()));
        }

    public static boolean hasMatch8(String var0_arg) {
        Object obj = var0_arg;
        if (obj == null) {
            return false;
        }

        Object obj2 = state163;
        Locale locale = Locale.ROOT;
        String str = ((String)obj).toLowerCase(locale);
        return ((Map)obj2).containsKey(str);
        }

    public static List resolveList15() {
        return (List)(List.copyOf(((Map)state163).values()));
        }

    public static RemoteCosmeticResolver.Remote cosmetics(String var0_arg) {
        Object obj = var0_arg;
        RemoteCosmeticResolver.Remote remote;
        if (obj == null) {
            remote = RemoteCosmeticResolver.EMPTY_REMOTE;
        } else {
            Object obj2 = state164;
            Locale locale = Locale.ROOT;
            String str = ((String)obj).toLowerCase(locale);
            RemoteCosmeticResolver.Remote remote2 = RemoteCosmeticResolver.EMPTY_REMOTE;
            Object obj3 = ((Map)obj2).getOrDefault(str, remote2);
            remote = (RemoteCosmeticResolver.Remote)obj3;
        }

        return (RemoteCosmeticResolver.Remote)(remote);
        }

    public static VehicleState resolveVehicleState(String var0_arg, int i, long l) {
        Object obj = var0_arg;
        if (obj == null) {
            return null;
        }

        Object obj2 = state165;
        Locale locale = Locale.ROOT;
        String str = ((String)obj).toLowerCase(locale);
        Object obj3 = ((Map)obj2).get(str);
        VeylanceApiClient.RemoteVehicle remoteVehicle = (VeylanceApiClient.RemoteVehicle)obj3;
        if (remoteVehicle != null && ((VehicleState)VeylanceApiClient.RemoteVehicle.snapshotImpl(remoteVehicle)).dimension() == i) {
            long obj4 = VeylanceApiClient.RemoteVehicle.receivedAtImpl(remoteVehicle);
            long l2 = l - obj4;
            long l3 = TimeUnit.SECONDS.toNanos(3L);
            if (Long.compare(l2, l3) <= 0) {
                return (VehicleState)(VeylanceApiClient.RemoteVehicle.snapshotImpl(remoteVehicle));
            }
        }

        return null;
        }

    public static void process111() {
        Object obj = state155;
        VeylanceApiClient.State state = VeylanceApiClient.State.ONLINE;
        if (obj == state && ((Semaphore)state178).availablePermits() == 0) {
            ((Semaphore)state178).release();
        }
        }

    public static long computeKey5() {
        return stamp118;
        }

    public static void apply13(Consumer var0_arg) {
        Object obj = var0_arg;
        ((List)state168).add(obj);
        }

    public static void apply12(Consumer var0_arg) {
        Object obj = var0_arg;
        ((List)state169).add(obj);
        }

    public static synchronized void process105() {
        execStep209();
    }

    public static synchronized void process106() {
        execStep256();
    }

    public static void reconnect() {
        state157 = "";
        VeylanceApiRoutes.startOver();
        execStep256();
        execStep209();
        }

    public static void process110(String var0_arg) {
        Object obj = var0_arg;
        if (obj != null && !((String)obj).isBlank()) {
            Object obj2 = resolveObject41(obj);
            state158 = obj2;
            execStep113();
            execStep256();
            execStep209();
        }
        }

    private static void run() {
        runImpl();
    }

    public static void call(String str, JsonObject jsonObject, Consumer consumer, Consumer consumer2) {
        callImpl(str, jsonObject, consumer, consumer2);
    }

    private static void refused(String var0_arg) {
        Object obj = var0_arg;
        try {
            label287 = (String)obj;
            long l = System.currentTimeMillis();
            stamp119 = l;
            Matcher matcher2 = Pattern.compile("(\\d+) с").matcher((CharSequence)obj);
            if (((String)obj).contains("заблокирован") && matcher2.find()) {
                long obj2 = System.currentTimeMillis();
                long l2 = Long.parseLong(matcher2.group(1)) * 1000L;
                long l3 = obj2 + l2;
                stamp117 = l3;
            }

            NotificationsHudWidget.push((String)obj, "chat");
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    public static void process109(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        if (runStep168() <= 0) {
            JsonObject obj3 = new JsonObject();
            obj3.addProperty("channel", (String)obj);
            obj3.addProperty("text", (String)obj2);
            execStep387(obj2);
            Consumer consumer = resolveConsumer26();
            callImpl("/api/irc/send", obj3, null, consumer);
        }
        }

    public static void process107(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        boolean flag = ((String)obj2).startsWith("\u0001NXJOIN");
        if (flag || runStep168() <= 0) {
            JsonObject obj3 = new JsonObject();
            obj3.addProperty("to", (String)obj);
            obj3.addProperty("text", (String)obj2);
            if (!flag) {
                long obj4 = System.currentTimeMillis();
                long l = count315 * 1000L;
                long l2 = obj4 + l;
                stamp116 = l2;
            }

            Consumer obj5 = resolveConsumer29();
            callImpl("/api/dm/send", obj3, null, obj5);
        }
        }

    public static void partyCreate(Consumer var0_arg, Consumer var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Consumer consumer = resolveConsumer12((Consumer)obj);
        callImpl("/api/party/create", null, consumer, obj2);
        }

    public static void partyJoin(String var0_arg, Consumer var1_arg, Consumer var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("code", (String)obj);
        Consumer consumer = resolveConsumer30((Consumer)obj2);
        callImpl("/api/party/join", jsonObject, consumer, obj3);
        }

    public static void reset19() {
        state160 = null;
        ((List)state166).clear();
        callImpl("/api/party/leave", null, null, null);
        }

    public static void mark(double d, double d2, double d3, String var6_arg, String var7_arg, Consumer var8_arg) {
        Object obj = var6_arg;
        Object obj2 = var7_arg;
        Object obj3 = var8_arg;
        JsonObject jsonObject = new JsonObject();
        Double d4 = d;
        jsonObject.addProperty("x", d4);
        Double d5 = d2;
        jsonObject.addProperty("y", d5);
        Double d6 = d3;
        jsonObject.addProperty("z", d6);
        jsonObject.addProperty("dim", (String)obj);
        jsonObject.addProperty("label", (String)obj2);
        callImpl("/api/party/mark", jsonObject, null, obj3);
        }

    public static void uploadConfig(String var0_arg, String var1_arg, Consumer var2_arg, Consumer var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("name", (String)obj);
        jsonObject.addProperty("data", (String)obj2);
        Consumer consumer = resolveConsumer36((Consumer)obj3);
        callImpl("/api/configs/upload", jsonObject, consumer, obj4);
        }

    public static void process108(String var0_arg, Consumer var1_arg, Consumer var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("code", (String)obj);
        callImpl("/api/configs/get", jsonObject, obj2, obj3);
        }

    public static void deleteConfig(String var0_arg, Runnable var1_arg, Consumer var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("code", (String)obj);
        Consumer consumer = resolveConsumer3((Runnable)obj2);
        callImpl("/api/configs/delete", jsonObject, consumer, obj3);
        }

    public static void myConfigs(Consumer var0_arg, Consumer var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Consumer consumer = resolveConsumer5((Consumer)obj);
        callImpl("/api/configs/mine", null, consumer, obj2);
        }

    private static void lmb_myConfigs_0(Consumer var0_arg, JsonObject var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        ArrayList list = new ArrayList();

        for (Object obj3 : ((JsonObject)obj2).getAsJsonArray("configs")) {
            JsonObject obj4 = ((JsonElement)obj3).getAsJsonObject();
            String str = obj4.get("code").getAsString();
            String str2 = obj4.get("name").getAsString();
            long l = obj4.get("created").getAsLong();
            int i = obj4.get("downloads").getAsInt();
            VeylanceApiClient.CloudConfig cloudConfig = new VeylanceApiClient.CloudConfig(str, str2, l, i);
            list.add(cloudConfig);
        }

        ((Consumer)obj).accept(list);
        }

    private static void lmb_deleteConfig_0(Runnable var0_arg, JsonObject var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        ((Runnable)obj).run();
        }

    private static void lmb_uploadConfig_0(Consumer var0_arg, JsonObject var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        String str = ((JsonObject)obj2).get("code").getAsString();
        ((Consumer)obj).accept(str);
        }

    private static void lmb_partyJoin_0(Consumer var0_arg, JsonObject var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        execStep167(obj2, obj);
        }

    private static void lmb_partyCreate_0(Consumer var0_arg, JsonObject var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        execStep167(obj2, obj);
        }

    private static void lmb_call_0(String var0_arg, JsonObject var1_arg, Consumer var2_arg, Consumer var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        try {
            try {
                Object obj5 = obj;
                Object obj6 = obj2;
                Object obj7 = obj3;

                try {
                    if (((String)state157).isEmpty()) {
                        Object obj8 = state155;
                        VeylanceApiClient.State state = VeylanceApiClient.State.FAILED;
                        Object obj9;
                        if (obj8 == state) {
                            obj9 = state156;
                        } else {
                            obj9 = "нет связи с сервером Veylance";
                        }

                        throw Exceptions.rethrow(new IOException((String)obj9));
                    }

                    if (obj6 == null) {
                        obj6 = new JsonObject();
                    }

                    Object obj10 = resolveObject138(obj5, obj6);
                    if (obj7 != null) {
                        Minecraft obj11 = Minecraft.getInstance();
                        Runnable task = resolveRunnable1((Consumer)obj7, (JsonObject)obj10);
                        obj11.execute(task);
                    }
                } catch (Throwable $recoveredCaught23341) {
                    if (!($recoveredCaught23341 instanceof Exception ex)) {
                        throw Exceptions.rethrow($recoveredCaught23341);
                    }

                    String obj12 = ex.getMessage();
                    String str;
                    if (obj12 == null) {
                        str = ex.getClass().getSimpleName();
                    } else {
                        str = ex.getMessage();
                    }

                    if (obj4 != null) {
                        Minecraft obj13 = Minecraft.getInstance();
                        Runnable task2 = resolveRunnable71((Consumer)obj4, str);
                        obj13.execute(task2);
                    }
                }
            } catch (Throwable $normalizedFailure) {
                throw Exceptions.rethrow($normalizedFailure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    private static void lmb_call_2(Consumer var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        ((Consumer)obj).accept(obj2);
        }

    private static void lmb_call_1(Consumer var0_arg, JsonObject var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        ((Consumer)obj).accept(obj2);
        }

    private static void lmb_addPartyFriends_2(VeylanceApiClient.Party var0_arg, List var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = state160;
        if (obj3 != null) {
            Object obj4 = VeylanceApiClient.Party.codeImpl(obj3);
            Object obj5 = VeylanceApiClient.Party.codeImpl(obj);
            if (((String)obj4).equals(obj5)) {
                Object obj6 = resolveObject144();
                FriendsManager friendsManager = FriendsManager.INSTANCE;
                Stream stream2 = ((List)obj2).stream();
                Predicate pred = resolvePredicate159((String)obj6);
                Stream stream3 = stream2.filter(pred);
                Predicate pred2 = resolvePredicate172((VeylanceApiClient.Party)obj3);
                List list = stream3.filter(pred2).toList();
                friendsManager.addAll(list);
                return;
            }
        }
        }

    private static boolean lmb_addPartyFriends_4(VeylanceApiClient.Party var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Stream stream2 = ((List)VeylanceApiClient.Party.membersImpl(obj)).stream();
        Predicate pred = resolvePredicate178((String)obj2);
        return stream2.anyMatch(pred);
        }

    private static boolean lmb_addPartyFriends_5(String var0_arg, VeylanceApiClient.Member var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((String)VeylanceApiClient.Member.nameImpl(obj2)).equalsIgnoreCase((String)obj);
        }

    private static boolean lmb_addPartyFriends_3(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        boolean flag = ((String)obj2).equalsIgnoreCase((String)obj);
        return !flag;
        }

    private static boolean lmb_addPartyFriends_0(List var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Stream stream2 = ((List)obj).stream();
        Predicate pred = resolvePredicate26((String)obj2);
        return stream2.noneMatch(pred);
        }

    private static boolean lmb_addPartyFriends_1(String var0_arg, VeylanceApiClient.Member var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((String)VeylanceApiClient.Member.nameImpl(obj2)).equalsIgnoreCase((String)obj);
        }

    private static boolean lmb_poll_6(long l, Long var2_arg) {
        Object obj = var2_arg;
        long l2 = (Long)obj;
        int i = Long.compare(l - l2, 600000L);
        return i > 0;
        }

    private static boolean lmb_poll_5(long l, VeylanceApiClient.Mark var2_arg) {
        Object obj = var2_arg;
        long l2 = VeylanceApiClient.Mark.runStep224(obj);
        int i = Long.compare(l - l2, 6000L);
        return i > 0;
        }

    private static void lmb_poll_4(VeylanceApiClient.Mark var0_arg) {
        Object obj = var0_arg;
        NotificationsHudWidget.push((VeylanceApiClient.Mark.fromImpl(obj) + " поставил метку"), "pin");
        }

    private static boolean lmb_poll_3(VeylanceApiClient.Mark var0_arg, VeylanceApiClient.Mark var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = VeylanceApiClient.Mark.fromImpl(obj2);
        Object obj4 = VeylanceApiClient.Mark.fromImpl(obj);
        return ((String)obj3).equalsIgnoreCase((String)obj4);
        }

    private static void lmb_poll_2(Consumer var0_arg, VeylanceApiClient.Dm var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        ((Consumer)obj).accept(obj2);
        }

    private static void lmb_poll_1(Consumer var0_arg, VeylanceApiClient.IrcLine var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        ((Consumer)obj).accept(obj2);
        }

    private static void lmb_poll_0(Consumer var0_arg, long l) {
        Object obj = var0_arg;
        Long l2 = l;
        ((Consumer)obj).accept(l2);
        }

    private static Predicate<String> resolvePredicate89(String str) {
        return makeReturn533(str);
    }

    private static Predicate<String> resolvePredicate126(String str) {
        return makeReturn534(str);
    }

    private static Predicate<String> resolvePredicate87(String str) {
        return makeReturn535(str);
    }

    private static Runnable resolveRunnable63() {
        return ((Runnable)(() -> { VeylanceApiClient.writeValue898(); }));
    }

    private static Runnable resolveRunnable77(Consumer consumer, long l) {
        return makeReturn536(consumer, l);
    }

    private static Runnable resolveRunnable259(Consumer consumer, VeylanceApiClient.IrcLine ircLine) {
        return makeReturn537(consumer, ircLine);
    }

    private static Runnable resolveRunnable202(Consumer consumer, VeylanceApiClient.Dm dm) {
        return makeReturn538(consumer, dm);
    }

    private static Predicate<VeylanceApiClient.Mark> resolvePredicate151(VeylanceApiClient.Mark mark) {
        return makeReturn539(mark);
    }

    private static Runnable resolveRunnable119(VeylanceApiClient.Mark mark) {
        return makeReturn540(mark);
    }

    private static Predicate<VeylanceApiClient.Mark> resolvePredicate218(long l) {
        return makeReturn541(l);
    }

    private static Predicate<Long> resolvePredicate226(long l) {
        return makeReturn542(l);
    }

    private static Function<VeylanceApiClient.Member, String> resolveFunction76() {
        return ((Function)((_p0) -> ((VeylanceApiClient.Member)_p0).name()));
    }

    private static Predicate<String> resolvePredicate186(List list) {
        return makeReturn543(list);
    }

    private static Runnable resolveRunnable208(VeylanceApiClient.Party party, List list) {
        return makeReturn544(party, list);
    }

    private static Runnable resolveRunnable55(String str, JsonObject jsonObject, Consumer consumer, Consumer consumer2) {
        return makeReturn545(str, jsonObject, consumer, consumer2);
    }

    private static Consumer<String> resolveConsumer26() {
        return ((Consumer)((_p0) -> { VeylanceApiClient.writeValue905((String)_p0); }));
    }

    private static Consumer<String> resolveConsumer29() {
        return ((Consumer)((_p0) -> { VeylanceApiClient.writeValue905((String)_p0); }));
    }

    private static Consumer<JsonObject> resolveConsumer12(Consumer consumer) {
        return makeReturn546(consumer);
    }

    private static Consumer<JsonObject> resolveConsumer30(Consumer consumer) {
        return makeReturn547(consumer);
    }

    private static Consumer<JsonObject> resolveConsumer36(Consumer consumer) {
        return makeReturn548(consumer);
    }

    private static Consumer<JsonObject> resolveConsumer3(Runnable task) {
        return makeReturn549(task);
    }

    private static Consumer<JsonObject> resolveConsumer5(Consumer consumer) {
        return makeReturn550(consumer);
    }

    private static Runnable resolveRunnable1(Consumer consumer, JsonObject jsonObject) {
        return makeReturn551(consumer, jsonObject);
    }

    private static Runnable resolveRunnable71(Consumer consumer, String str) {
        return makeReturn552(consumer, str);
    }

    private static Predicate<String> resolvePredicate159(String str) {
        return makeReturn553(str);
    }

    private static Predicate<String> resolvePredicate172(VeylanceApiClient.Party party) {
        return makeReturn554(party);
    }

    private static Predicate<VeylanceApiClient.Member> resolvePredicate178(String str) {
        return makeReturn555(str);
    }

    private static Predicate<VeylanceApiClient.Member> resolvePredicate26(String str) {
        return makeReturn556(str);
    }

    public static Object avatarImpl(Object obj) {
        String obj2;
        if (obj == null) {
            obj2 = null;
        } else {
            Object obj3 = state172;
            Locale locale = Locale.ROOT;
            String str = ((String)obj).toLowerCase(locale);
            Object obj4 = ((Map)obj3).get(str);
            obj2 = (String)obj4;
        }

        return obj2;
    }

    public static Object keyImpl() {
        return state159;
    }

    public static boolean onlineImpl() {
        Object obj = state155;
        VeylanceApiClient.State state = VeylanceApiClient.State.ONLINE;
        return obj == state;
    }

    public static Object roleImpl(Object obj) {
        String obj2;
        if (obj == null) {
            obj2 = null;
        } else {
            Object obj3 = state162;
            Locale locale = Locale.ROOT;
            String str = ((String)obj).toLowerCase(locale);
            Object obj4 = ((Map)obj3).get(str);
            obj2 = (String)obj4;
        }

        return obj2;
    }

    public static void runImpl() {
        try {
            Thread obj = Thread.currentThread();
            long l = 2000L;
            long l2 = 0L;
            long l3 = 0L;
            long l4 = 0L;

            while (state179 == obj) {
                try {
                    if (((String)state157).isEmpty()) {
                        if (Long.compare(l3, 0L) != 0) {
                            int obj2 = Long.compare(l2, 0L);
                            long l5;
                            if (obj2 == 0) {
                                l5 = 5000L;
                            } else {
                                long obj3 = l2 * 2L;
                                l5 = Math.min(120000L, obj3);
                            }

                            l2 = l5;
                            Thread.sleep(l5);
                            l3 = 0L;
                        }

                        execStep690();
                        l4 = System.currentTimeMillis();
                    }

                    execStep328();
                    l = 2000L;
                    boolean flag = BikeRideController.INSTANCE.check47();
                    long l6;
                    if (flag) {
                        l6 = 250L;
                    } else if (state160 != null) {
                        l6 = 500L;
                    } else {
                        l6 = 1000L;
                    }

                    Object obj4 = state178;
                    TimeUnit timeUnit = TimeUnit.MILLISECONDS;
                    ((Semaphore)obj4).tryAcquire(l6, timeUnit);
                } catch (Throwable $recoveredCaught32718) {
                    if ($recoveredCaught32718 instanceof InterruptedException interruptedException2) {
                        return;
                    }

                    if (!($recoveredCaught32718 instanceof Exception ex)) {
                        throw Exceptions.rethrow($recoveredCaught32718);
                    }

                    if (state179 != obj) {
                        return;
                    }

                    VeylanceApiClient.State obj5 = VeylanceApiClient.State.FAILED;
                    state155 = obj5;
                    String str = ex.getMessage();
                    String str2;
                    if (str == null) {
                        str2 = ex.getClass().getSimpleName();
                    } else {
                        str2 = ex.getMessage();
                    }

                    state156 = str2;
                    boolean flag2 = ex instanceof VeylanceApiClient.SessionLost;
                    if (flag2) {
                        state157 = "";
                        l3 = System.currentTimeMillis();
                        if (Long.compare(l3 - l4, 300000L) > 0) {
                            l2 = 0L;
                        }
                    }

                    try {
                        Thread.sleep(l);
                    } catch (Throwable $recoveredCaught34611) {
                        if ($recoveredCaught34611 instanceof InterruptedException interruptedException) {
                            return;
                        }

                        throw Exceptions.rethrow($recoveredCaught34611);
                    }

                    long obj6 = l * 2L;
                    l = Math.min(30000L, obj6);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object stateImpl() {
        return state155;
    }

    public static Object urlImpl() {
        boolean obj = "".isEmpty();
        Object obj2;
        if (obj) {
            obj2 = state158;
        } else {
            obj2 = "";
        }

        return obj2;
    }

    public static boolean userImpl(Object obj) {
        if (obj == null) {
            return false;
        }

        Object obj2 = state162;
        Locale locale = Locale.ROOT;
        String str = ((String)obj).toLowerCase(locale);
        return ((Map)obj2).containsKey(str);
    }

    public static void callImpl(Object obj, Object obj2, Object obj3, Object obj4) {
        Runnable obj5 = resolveRunnable55((String)obj, (JsonObject)obj2, (Consumer)obj3, (Consumer)obj4);
        Thread thread = new Thread(obj5, "Veylance cloud call");
        thread.setDaemon(true);
        thread.start();
    }

    public static int runStep168() {
        long obj = stamp117;
        long l = stamp116;
        long l2 = Math.max(obj, l);
        long l3 = System.currentTimeMillis();
        long l4 = l2 - l3;
        int i = Long.compare(l4, 0L);
        int i2;
        if (i <= 0) {
            i2 = 0;
        } else {
            i2 = (int)((l4 + 999L) / 1000L);
        }

        return i2;
    }

    public static void execStep209() {
        if (state179 == null || !((Thread)state179).isAlive()) {
            VeylanceApiClient.State obj = VeylanceApiClient.State.CONNECTING;
            state155 = obj;
            state156 = "";
            Runnable task = resolveRunnable63();
            Thread thread = new Thread(task, "Veylance cloud");
            state179 = thread;
            ((Thread)state179).setDaemon(true);
            ((Thread)state179).start();
        }
    }

    public static void execStep256() {
        Object obj = state179;
        state179 = null;
        if (obj != null) {
            ((Thread)obj).interrupt();
        }

        VeylanceApiClient.State obj2 = VeylanceApiClient.State.OFF;
        state155 = obj2;
        state157 = "";
        state160 = null;
        ((Map)state162).clear();
        ((Map)state163).clear();
        Map map = Map.of();
        state164 = map;
        Map map2 = Map.of();
        state165 = map2;
        ((List)state166).clear();
        ((Semaphore)state178).drainPermits();
    }

    public static Object resolveObject41(Object obj) {
        if (obj != null && !((String)obj).isBlank()) {
            String obj2 = ((String)obj).strip();

            while (obj2.endsWith("/")) {
                int obj3 = obj2.length() - 1;
                obj2 = obj2.substring(0, obj3);
            }

            Locale obj4 = Locale.ROOT;
            String str = obj2.toLowerCase(obj4);
            return !str.equals("http://veylance.fun:8765")
                    && !str.equals("https://veylance.fun:8765")
                    && !str.equals("http://93.88.206.31:8765")
                    && !str.equals("https://93.88.206.31:8765")
                    && !str.equals("http://veylance.fun")
                ? obj2
                : "https://veylance.fun";
        } else {
            return "https://veylance.fun";
        }
    }

    public static void execStep113() {
        try {
            try {
                Properties obj = new Properties();
                Object obj2 = state158;
                obj.setProperty("url", (String)obj2);
                Object obj3 = state159;
                obj.setProperty("key", (String)obj3);

                try {
                    Path obj4 = ((Path)state154).getParent();
                    FileAttribute[] fileAttributeArr = new FileAttribute[0];
                    Files.createDirectories(obj4, fileAttributeArr);
                    Object obj5 = state154;
                    OpenOption[] openOptionArr = new OpenOption[0];

                    try (BufferedWriter bufferedWriter = Files.newBufferedWriter((Path)obj5, openOptionArr)) {
                        obj.store(bufferedWriter, "Veylance cloud: server address and your key");
                    }
                } catch (Throwable $recoveredCaught51261) {
                    if (!($recoveredCaught51261 instanceof IOException ioEx)) {
                        throw Exceptions.rethrow($recoveredCaught51261);
                    }

                    ((Logger)state152).warn("Unable to save the cloud settings", ioEx);
                }
            } catch (Throwable $normalizedFailure) {
                throw Exceptions.rethrow($normalizedFailure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject138(Object obj, Object obj2) {
        try {
            try {
                boolean obj3;
                if (!((String)obj).equals("/api/login") && !((String)obj).equals("/api/heartbeat")) {
                    obj3 = false;
                } else {
                    obj3 = true;
                }

                long obj4 = System.nanoTime();
                Object obj5 = urlImpl();
                String str = ((Gson)state153).toJson((JsonElement)obj2);
                Object obj6 = state157;
                HttpResponse httpResponse = VeylanceApiRoutes.send((String)obj5, (String)obj, str, (String)obj6, obj3);
                long l = (System.nanoTime() - obj4) / 1000000L;
                stamp114 = l;
                if (httpResponse.statusCode() == 401) {
                    throw Exceptions.rethrow(new VeylanceApiClient.SessionLost());
                }

                Object obj7 = state153;
                Object obj8 = httpResponse.body();
                String str2 = (String)obj8;
                Class<JsonObject> clazz = JsonObject.class;
                Object obj9 = ((Gson)obj7).fromJson(str2, clazz);
                JsonObject jsonObject = (JsonObject)obj9;
                if (jsonObject == null) {
                    jsonObject = new JsonObject();
                }

                if (httpResponse.statusCode() >= 400) {
                    boolean obj10 = jsonObject.has("error");
                    String str3;
                    if (obj10) {
                        str3 = jsonObject.get("error").getAsString();
                    } else {
                        int obj11 = httpResponse.statusCode();
                        str3 = ("HTTP " + obj11);
                    }

                    throw Exceptions.rethrow(new IOException(str3));
                } else {
                    return jsonObject;
                }
            } catch (Throwable $normalizedFailure) {
                throw Exceptions.rethrow($normalizedFailure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject144() {
        Minecraft obj = Minecraft.getInstance();
        LocalPlayer player2 = obj.player;
        String str;
        if (player2 == null) {
            str = obj.getUser().getName();
        } else {
            str = player2.getGameProfile().name();
        }

        return str;
    }

    public static void execStep167(Object obj, Object obj2) {
        ((Semaphore)state178).release();
        String str = ((JsonObject)obj).get("code").getAsString();
        ((Consumer)obj2).accept(str);
    }

    public static Object resolveObject193(Object obj) {
        try {
            StringBuilder obj2 = new StringBuilder();
            Locale locale = Locale.ROOT;
            char[] chars = ((String)obj).toLowerCase(locale).toCharArray();
            int i = Array.getLength(chars);

            for (int i2 = 0; i2 < i; i2++) {
                char obj3 = chars[i2];
                switch (obj3) {
                    case '$':
                    case '5':
                        obj3 = 's';
                        break;
                    case '0':
                        obj3 = 'o';
                        break;
                    case '1':
                    case '|':
                        obj3 = 'l';
                        break;
                    case '3':
                        obj3 = 'e';
                        break;
                    case '4':
                    case '@':
                        obj3 = 'a';
                        break;
                    case '7':
                        obj3 = 't';
                        break;
                    case 'ё':
                        obj3 = 1077;
                        break;
                    case 'і':
                    case 'ї':
                        obj3 = 1080;
                }

                if (Character.isLetterOrDigit(obj3)) {
                    if (!obj2.isEmpty()) {
                        int obj4 = obj2.length() - 1;
                        if (obj2.charAt(obj4) == obj3) {
                            continue;
                        }
                    }

                    obj2.append(obj3);
                }
            }

            return obj2.toString();
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep328() {
        try {
            Minecraft obj = Minecraft.getInstance();
            JsonObject jsonObject = new JsonObject();
            Object obj2 = resolveObject144();
            jsonObject.addProperty("mc", (String)obj2);
            ServerData serverData = obj.getCurrentServer();
            String str;
            if (serverData == null) {
                if (obj.hasSingleplayerServer()) {
                    str = "singleplayer";
                } else {
                    str = "";
                }
            } else {
                String obj3 = serverData.ip;
                Locale locale = Locale.ROOT;
                str = obj3.toLowerCase(locale);
            }

            jsonObject.addProperty("server", str);
            LocalPlayer player2 = obj.player;
            if (player2 != null && obj.level != null) {
                JsonObject obj4 = new JsonObject();
                Double d = player2.getX();
                obj4.addProperty("x", d);
                Double d2 = player2.getY();
                obj4.addProperty("y", d2);
                Double d3 = player2.getZ();
                obj4.addProperty("z", d3);
                String str2 = obj.level.dimension().identifier().toString();
                obj4.addProperty("dim", str2);
                Float f = player2.getHealth();
                obj4.addProperty("hp", f);
                Float f2 = player2.getMaxHealth();
                obj4.addProperty("maxHp", f2);
                Float f3 = player2.getAbsorptionAmount();
                obj4.addProperty("absorption", f3);
                int i = 0;
                InteractionHand[] interactionHandArr = InteractionHand.values();
                int i2 = Array.getLength(interactionHandArr);

                for (int i3 = 0; i3 < i2; i3++) {
                    Object obj5 = interactionHandArr[i3];
                    ItemStack stack = player2.getItemInHand((InteractionHand)obj5);
                    Item item = Items.TOTEM_OF_UNDYING;
                    if (stack.is(item)) {
                        i++;
                    }
                }

                Integer obj6 = i;
                obj4.addProperty("totems", obj6);
                jsonObject.add("pos", obj4);
            }

            JsonArray obj7 = new JsonArray();
            List list = ClientOnlineServices.sharedCosmeticIds();
            VehicleState vehicleState;
            if (player2 == null) {
                vehicleState = null;
            } else {
                vehicleState = BikeRideController.INSTANCE.resolveVehicleState2();
            }

            String obj10;
            label302: {
                if (vehicleState != null) {
                    String obj8 = vehicleState.type().id;
                    if (list.contains(obj8)) {
                        int obj9 = count319 + 1;
                        count319 = obj9;
                        obj10 = vehicleState.encode(obj9);
                        break label302;
                    }
                }

                obj10 = null;
            }

            int obj11;
            if (obj10 == null) {
                obj11 = -1;
            } else {
                String obj12 = vehicleState.type().id;
                obj11 = list.indexOf(obj12);
            }

            boolean obj13 = obj11 >= 16;
            if (obj10 != null && list.size() < 16) {
                obj7.add(obj10);
            }

            int obj14 = list.size();
            byte b;
            if (obj13) {
                b = 1;
            } else {
                b = 0;
            }

            int obj15 = 16 - b;
            int i4 = Math.min(obj14, obj15);

            for (int i5 = 0; i5 < i4; i5++) {
                String obj16;
                if (i5 == obj11 && list.size() >= 16) {
                    obj16 = obj10;
                } else {
                    Object obj17 = list.get(i5);
                    obj16 = (String)obj17;
                }

                obj7.add(obj16);
            }

            if (obj13) {
                obj7.add(obj10);
            }

            jsonObject.add("cosmetics", obj7);
            JsonObject jsonObject2 = ((JsonObject)state177).deepCopy();
            jsonObject.add("cursor", jsonObject2);
            Object obj18 = resolveObject138("/api/heartbeat", jsonObject);
            Object obj19 = state179;
            Thread thread = Thread.currentThread();
            if (obj19 == thread) {
                VeylanceApiClient.State obj20 = VeylanceApiClient.State.ONLINE;
                state155 = obj20;
                ((Map)state162).clear();
                ((Map)state163).clear();
                HashMap map = new HashMap();
                HashMap map2 = new HashMap();
                Object obj21 = state165;
                long l = System.nanoTime();
                long l2 = System.currentTimeMillis();
                if (((JsonObject)obj18).has("mute")) {
                    long obj22 = stamp117;
                    long l3 = ((JsonObject)obj18).get("mute").getAsLong() * 1000L;
                    long l4 = l2 + l3;
                    long l5 = Math.max(obj22, l4);
                    stamp117 = l5;
                }

                if (((JsonObject)obj18).has("wait") && Long.compare(((JsonObject)obj18).get("wait").getAsLong(), 0L) > 0) {
                    long obj23 = stamp116;
                    long l6 = ((JsonObject)obj18).get("wait").getAsLong() * 1000L;
                    long l7 = l2 + l6;
                    long l8 = Math.max(obj23, l7);
                    stamp116 = l8;
                }

                if (((JsonObject)obj18).has("deleted")) {
                    for (Object obj24 : ((JsonObject)obj18).getAsJsonArray("deleted")) {
                        long obj25 = ((JsonElement)obj24).getAsLong();
                        Object obj26 = state171;
                        Long l9 = obj25;
                        if (((Set)obj26).add(l9)) {
                            for (Object obj27 : (List)state170) {
                                execStep930(resolveRunnable77((Consumer)obj27, obj25));
                            }
                        }
                    }
                }

                for (Object obj28 : ((JsonObject)obj18).getAsJsonObject("users").entrySet()) {
                    Entry obj29 = (Entry)obj28;
                    Object obj30 = obj29.getValue();
                    JsonObject jsonObject3 = ((JsonElement)obj30).getAsJsonObject();
                    Object obj31 = obj29.getKey();
                    String str3 = (String)obj31;
                    Locale locale2 = Locale.ROOT;
                    String str4 = str3.toLowerCase(locale2);
                    Object obj32 = state162;
                    String str5 = jsonObject3.get("role").getAsString();
                    ((Map)obj32).put(str4, str5);
                    boolean flag = jsonObject3.has("name");
                    String str6;
                    if (flag) {
                        str6 = jsonObject3.get("name").getAsString();
                    } else {
                        Object obj33 = obj29.getKey();
                        str6 = (String)obj33;
                    }

                    Object obj34 = state163;
                    Locale locale3 = Locale.ROOT;
                    String str7 = str6.toLowerCase(locale3);
                    ((Map)obj34).put(str7, str6);
                    if (jsonObject3.has("avatar") && !jsonObject3.get("avatar").getAsString().isEmpty()) {
                        Object obj35 = state172;
                        String str8 = jsonObject3.get("avatar").getAsString();
                        ((Map)obj35).put(str4, str8);
                    }

                    JsonElement obj36 = jsonObject3.get("cosmetics");
                    boolean flag2 = obj36 instanceof JsonArray;
                    if (flag2) {
                        JsonArray obj37 = (JsonArray)obj36;
                        ArrayList list2 = new ArrayList();

                        for (Object obj38 : obj37) {
                            JsonElement obj39 = (JsonElement)obj38;
                            if (obj39.isJsonPrimitive() && obj39.getAsJsonPrimitive().isString()) {
                                String obj40 = obj39.getAsString();
                                VehicleState vehicleState2 = VehicleState.decode(obj40);
                                if (vehicleState2 != null && jsonObject3.has("server")) {
                                    String obj41;
                                    long l10;
                                    label253: {
                                        obj41 = jsonObject3.get("server").getAsString();
                                        Object obj42 = ((Map)obj21).get(str4);
                                        VeylanceApiClient.RemoteVehicle remoteVehicle = (VeylanceApiClient.RemoteVehicle)obj42;
                                        if (remoteVehicle != null && ((String)VeylanceApiClient.RemoteVehicle.serverImpl(remoteVehicle)).equals(obj41)) {
                                            int obj43 = ((VehicleState)VeylanceApiClient.RemoteVehicle.snapshotImpl(remoteVehicle)).sequence();
                                            int i6 = vehicleState2.sequence();
                                            if (obj43 == i6) {
                                                l10 = VeylanceApiClient.RemoteVehicle.receivedAtImpl(remoteVehicle);
                                                break label253;
                                            }
                                        }

                                        l10 = l;
                                    }

                                    VeylanceApiClient.RemoteVehicle obj44 = new VeylanceApiClient.RemoteVehicle(obj41, vehicleState2, l10);
                                    map2.put(str4, obj44);
                                    String str9 = vehicleState2.type().id;
                                    list2.add(str9);
                                } else {
                                    list2.add(obj40);
                                }
                            }
                        }

                        if (!list2.isEmpty()) {
                            RemoteCosmeticResolver.Remote obj45 = RemoteCosmeticResolver.parseRemote(list2);
                            map.put(str4, obj45);
                        }
                    }
                }

                Map obj46 = Map.copyOf(map);
                state164 = obj46;
                Map map3 = Map.copyOf(map2);
                state165 = map3;

                for (Object obj47 : ((JsonObject)obj18).getAsJsonArray("irc")) {
                    JsonObject obj48 = ((JsonElement)obj47).getAsJsonObject();
                    long l11 = obj48.get("id").getAsLong();
                    String str10 = obj48.get("ch").getAsString();
                    String str11 = obj48.get("from").getAsString();
                    boolean flag3 = obj48.has("role");
                    String str12;
                    if (flag3) {
                        str12 = obj48.get("role").getAsString();
                    } else {
                        str12 = "";
                    }

                    boolean obj49 = obj48.has("avatar");
                    String str13;
                    if (obj49) {
                        str13 = obj48.get("avatar").getAsString();
                    } else {
                        str13 = "";
                    }

                    String obj50 = obj48.get("text").getAsString();
                    long l12 = obj48.get("at").getAsLong();
                    VeylanceApiClient.IrcLine ircLine = new VeylanceApiClient.IrcLine(l11, str10, str11, str12, str13, obj50, l12);

                    for (Object obj51 : (List)state168) {
                        execStep930(resolveRunnable259((Consumer)obj51, ircLine));
                    }
                }

                for (Object obj52 : ((JsonObject)obj18).getAsJsonArray("dms")) {
                    JsonObject obj53 = ((JsonElement)obj52).getAsJsonObject();
                    String str14 = obj53.get("from").getAsString();
                    String str15 = obj53.get("to").getAsString();
                    String str16 = obj53.get("text").getAsString();
                    long l13 = obj53.get("at").getAsLong();
                    VeylanceApiClient.Dm dm = new VeylanceApiClient.Dm(str14, str15, str16, l13);

                    for (Object obj54 : (List)state169) {
                        execStep930(resolveRunnable202((Consumer)obj54, dm));
                    }
                }

                JsonElement obj55 = ((JsonObject)obj18).get("party");
                if (obj55 != null && !obj55.isJsonNull()) {
                    JsonObject obj56 = obj55.getAsJsonObject();
                    ArrayList list3 = new ArrayList();

                    for (Object obj57 : obj56.getAsJsonArray("members")) {
                        JsonObject obj58 = ((JsonElement)obj57).getAsJsonObject();
                        double[] doubles = null;
                        if (obj58.has("pos") && obj58.get("pos").isJsonObject()) {
                            JsonObject obj59 = obj58.getAsJsonObject("pos");
                            doubles = new double[7];
                            double d4 = obj59.get("x").getAsDouble();
                            doubles[0] = d4;
                            double d5 = obj59.get("y").getAsDouble();
                            doubles[1] = d5;
                            double d6 = obj59.get("z").getAsDouble();
                            doubles[2] = d6;
                            boolean flag4 = obj59.has("hp");
                            double d7;
                            if (flag4) {
                                d7 = obj59.get("hp").getAsDouble();
                            } else {
                                d7 = -1.0;
                            }

                            doubles[3] = d7;
                            boolean flag5 = obj59.has("maxHp");
                            double d8;
                            if (flag5) {
                                d8 = obj59.get("maxHp").getAsDouble();
                            } else {
                                d8 = 20.0;
                            }

                            doubles[4] = d8;
                            boolean flag6 = obj59.has("absorption");
                            double d9;
                            if (flag6) {
                                d9 = obj59.get("absorption").getAsDouble();
                            } else {
                                d9 = 0.0;
                            }

                            doubles[5] = d9;
                            boolean flag7 = obj59.has("totems");
                            double d10;
                            if (flag7) {
                                d10 = obj59.get("totems").getAsDouble();
                            } else {
                                d10 = -1.0;
                            }

                            doubles[6] = d10;
                            if (player2 != null && obj.level != null && obj59.has("dim")) {
                                String obj60 = obj59.get("dim").getAsString();
                                String str17 = obj.level.dimension().identifier().toString();
                                if (!obj60.equals(str17)) {
                                    doubles = null;
                                }
                            }
                        }

                        String obj61 = obj58.get("mc").getAsString();
                        boolean flag8 = obj58.get("leader").getAsBoolean();
                        boolean flag9 = obj58.get("online").getAsBoolean();
                        String str18 = obj58.get("server").getAsString();
                        VeylanceApiClient.Member member = new VeylanceApiClient.Member(obj61, flag8, flag9, str18, doubles);
                        list3.add(member);
                    }

                    String obj62 = obj56.get("code").getAsString();
                    Object obj63 = state160;
                    if (obj63 == null || !((String)VeylanceApiClient.Party.codeImpl(obj63)).equals(obj62)) {
                        ((List)state166).clear();
                    }

                    boolean obj64 = obj56.get("leader").getAsBoolean();
                    List list4 = List.copyOf(list3);
                    VeylanceApiClient.Party party = new VeylanceApiClient.Party(obj62, obj64, list4);
                    state160 = party;
                    execStep225(obj, obj63, party);

                    for (Object obj65 : obj56.getAsJsonArray("marks")) {
                        JsonObject obj66 = ((JsonElement)obj65).getAsJsonObject();
                        String str19 = obj66.get("from").getAsString();
                        double d11 = obj66.get("x").getAsDouble();
                        double d12 = obj66.get("y").getAsDouble();
                        double d13 = obj66.get("z").getAsDouble();
                        String str20 = obj66.get("dim").getAsString();
                        String str21 = obj66.get("label").getAsString();
                        long l14 = System.currentTimeMillis();
                        VeylanceApiClient.Mark mark = new VeylanceApiClient.Mark(str19, d11, d12, d13, str20, str21, l14);
                        Object obj67 = VeylanceApiClient.Mark.fromImpl(mark);
                        Locale locale4 = Locale.ROOT;
                        String str22 = ((String)obj67).toLowerCase(locale4);
                        double d14 = VeylanceApiClient.Mark.runStep47(mark);
                        double d15 = VeylanceApiClient.Mark.runStep247(mark);
                        double d16 = VeylanceApiClient.Mark.runStep169(mark);
                        Object obj68 = VeylanceApiClient.Mark.dimImpl(mark);
                        Object obj69 = VeylanceApiClient.Mark.labelImpl(mark);
                        String str23 = (str22 + "|" + d14 + "|" + d15 + "|" + d16 + "|" + obj68 + "|" + obj69);
                        Object obj70 = state167;
                        Long l15 = VeylanceApiClient.Mark.runStep224(mark);
                        Object obj71 = ((Map)obj70).putIfAbsent(str23, l15);
                        if (obj71 == null) {
                            Object obj72 = state166;
                            Predicate pred = resolvePredicate151(mark);
                            ((List)obj72).removeIf(pred);
                            ((List)state166).add(mark);
                            Object obj73 = VeylanceApiClient.Mark.fromImpl(mark);
                            Object obj74 = resolveObject144();
                            if (!((String)obj73).equalsIgnoreCase((String)obj74)) {
                                Runnable obj75 = resolveRunnable119(mark);
                                obj.execute(obj75);
                            }
                        }
                    }
                } else {
                    state160 = null;
                    ((List)state166).clear();
                }

                long obj76 = System.currentTimeMillis();
                Object obj77 = state166;
                Predicate pred2 = resolvePredicate218(obj76);
                ((List)obj77).removeIf(pred2);
                Collection col = ((Map)state167).values();
                Predicate pred3 = resolvePredicate226(obj76);
                col.removeIf(pred3);

                for (Object obj78 : ((JsonObject)obj18).getAsJsonObject("cursor").entrySet()) {
                    Entry obj79 = (Entry)obj78;
                    Object obj80 = state177;
                    Object obj81 = obj79.getKey();
                    String str24 = (String)obj81;
                    Object obj82 = obj79.getValue();
                    JsonElement jsonElement = (JsonElement)obj82;
                    ((JsonObject)obj80).add(str24, jsonElement);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep387(Object obj) {
        long obj2 = System.currentTimeMillis();
        long l = count315 * 1000L;
        long l2 = obj2 + l;
        stamp116 = l2;
        Object obj3 = state176;
        Object obj4 = resolveObject193(obj);
        ((List)obj3).add(obj4);

        while (true) {
            int obj5 = ((List)state176).size();
            int i = count317;
            if (obj5 <= i) {
                return;
            }

            ((List)state176).removeFirst();
        }
    }

    public static void execStep690() {
        VeylanceApiClient.State obj = VeylanceApiClient.State.CONNECTING;
        state155 = obj;
        JsonObject jsonObject = new JsonObject();
        String str = ClientHardwareId.get();
        jsonObject.addProperty("hwid", str);
        Object obj2 = resolveObject144();
        jsonObject.addProperty("mc", (String)obj2);
        String str2 = ClientProfile.resolveLabel26();
        if (!str2.isEmpty()) {
            jsonObject.addProperty("login", str2);
        }

        String obj3 = System.getenv("NX_HWID");
        if (obj3 != null && !obj3.isBlank()) {
            String obj4 = obj3.strip();
            jsonObject.addProperty("launcherHwid", obj4);
        }

        String obj5 = DiscordNicknameResolver.nick();
        if (obj5 != null) {
            jsonObject.addProperty("dev", obj5);
        }

        Object obj6 = resolveObject138("/api/login", jsonObject);
        String str3 = ((JsonObject)obj6).get("token").getAsString();
        state157 = str3;
        String str4 = ((JsonObject)obj6).get("name").getAsString();
        String str5 = ((JsonObject)obj6).get("role").getAsString();
        String str6;
        if (((JsonObject)obj6).has("uid") && ((JsonObject)obj6).get("uid").isJsonPrimitive()) {
            str6 = ((JsonObject)obj6).get("uid").getAsString();
        } else {
            str6 = "";
        }

        boolean obj7;
        if (!str6.isBlank() && !str6.equals("?") && !str6.equals("—")) {
            obj7 = true;
        } else {
            obj7 = false;
        }

        if (obj5 != null && FabricLoader.getInstance().isDevelopmentEnvironment() && !obj5.equalsIgnoreCase(str4)) {
            str4 = obj5;
            str5 = "Developer";
        } else if (!obj7) {
            if (!ClientProfile.resolveLabel26().isEmpty()) {
                str4 = ClientProfile.resolveLabel26();
            }

            if (!ClientProfile.resolveLabel27().isEmpty()) {
                str5 = ClientProfile.resolveLabel27();
            }
        }

        ClientProfile.process100(str4, str5);
        String str7 = ((JsonObject)obj6).get("registered").getAsString();
        ClientProfile.process103(str6, str7);
        if (((JsonObject)obj6).has("avatar") && ((JsonObject)obj6).get("avatar").isJsonPrimitive()) {
            ClientProfile.process101(((JsonObject)obj6).get("avatar").getAsString());
        }

        if (((JsonObject)obj6).has("build") && ((JsonObject)obj6).get("build").isJsonPrimitive()) {
            ClientProfile.process102(((JsonObject)obj6).get("build").getAsString());
        }

        if (((JsonObject)obj6).has("channels")) {
            ArrayList obj8 = new ArrayList();

            for (Object obj9 : ((JsonObject)obj6).getAsJsonArray("channels")) {
                String obj10 = ((JsonElement)obj9).getAsString();
                obj8.add(obj10);
            }

            List obj11 = List.copyOf(obj8);
            state161 = obj11;
        }

        if (((JsonObject)obj6).has("cursor")) {
            for (Object obj12 : ((JsonObject)obj6).getAsJsonObject("cursor").entrySet()) {
                Entry obj13 = (Entry)obj12;
                Object obj14 = obj13.getKey();
                if (!((String)obj14).equals("irc") || ((JsonObject)state177).has("irc")) {
                    Object obj15 = state177;
                    Object obj16 = obj13.getKey();
                    String str8 = (String)obj16;
                    Object obj17 = obj13.getValue();
                    JsonElement jsonElement = (JsonElement)obj17;
                    ((JsonObject)obj15).add(str8, jsonElement);
                }
            }
        }

        if (!((JsonObject)state177).has("irc")) {
            Object obj18 = state177;
            Integer i = 0;
            ((JsonObject)obj18).addProperty("irc", i);
        }

        long obj19 = System.currentTimeMillis();
        stamp118 = obj19;
        if (((JsonObject)obj6).has("rules")) {
            JsonObject obj20 = ((JsonObject)obj6).getAsJsonObject("rules");
            int i2 = obj20.get("cooldown").getAsInt();
            count315 = i2;
            int i3 = obj20.get("mute").getAsInt();
            count316 = i3;
            int i4 = obj20.get("repeat").getAsInt();
            count317 = i4;
            Object obj21 = resolveObject669(obj20.getAsJsonArray("clients"));
            state173 = obj21;
            Object obj22 = resolveObject669(obj20.getAsJsonArray("negative"));
            state174 = obj22;
            Object obj23 = resolveObject669(obj20.getAsJsonArray("positive"));
            state175 = obj23;
        }

        VeylanceApiClient.State obj24 = VeylanceApiClient.State.ONLINE;
        state155 = obj24;
    }

    public static Object resolveObject617(Object obj) {
        try {
            StringBuilder obj2 = new StringBuilder();
            char[] chars = ((String)obj).toCharArray();
            int i = Array.getLength(chars);

            for (int i2 = 0; i2 < i; i2++) {
                char obj3 = chars[i2];
                if (!obj2.isEmpty()) {
                    int obj4 = obj2.length() - 1;
                    if (obj2.charAt(obj4) == obj3) {
                        continue;
                    }
                }

                obj2.append(obj3);
            }

            return obj2.toString();
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep225(Object obj, Object obj2, Object obj3) {
        Object obj6;
        label16: {
            if (obj2 != null) {
                Object obj4 = VeylanceApiClient.Party.codeImpl(obj2);
                Object obj5 = VeylanceApiClient.Party.codeImpl(obj3);
                if (((String)obj4).equals(obj5)) {
                    obj6 = VeylanceApiClient.Party.membersImpl(obj2);
                    break label16;
                }
            }

            obj6 = List.of();
        }

        Stream obj7 = ((List)VeylanceApiClient.Party.membersImpl(obj3)).stream();
        Function func = resolveFunction76();
        Stream stream2 = obj7.map(func);
        Predicate pred = resolvePredicate186((List)obj6);
        List list = stream2.filter(pred).toList();
        if (!list.isEmpty()) {
            Runnable obj8 = resolveRunnable208((VeylanceApiClient.Party)obj3, list);
            ((Minecraft)obj).execute(obj8);
        }
    }

    public static Object resolveObject669(Object obj) {
        ArrayList obj2 = new ArrayList();

        for (Object obj3 : (JsonArray)obj) {
            String obj4 = ((JsonElement)obj3).getAsString();
            obj2.add(obj4);
        }

        return List.copyOf(obj2);
    }

    public static void execStep930(Object obj) {
        Object obj2 = obj;

        try {
            ((Runnable)obj2).run();
        } catch (RuntimeException runtimeException) {
            ((Logger)state152).debug("cloud listener", runtimeException);
        }
    }

    public static Predicate<String> makeReturn533(String str) {
        return (_p0) -> str.contains((String & CharSequence)_p0);
    }

    public static Predicate<String> makeReturn534(String str) {
        return (_p0) -> str.contains((String & CharSequence)_p0);
    }

    public static Predicate<String> makeReturn535(String str) {
        return (_p0) -> str.equals((String)_p0);
    }

    public static Runnable makeReturn536(Consumer consumer, long l) {
        return () -> { VeylanceApiClient.writeValue899(consumer, l); };
    }

    public static Runnable makeReturn537(Consumer consumer, VeylanceApiClient.IrcLine ircLine) {
        return () -> { VeylanceApiClient.writeValue900(consumer, ircLine); };
    }

    public static Runnable makeReturn538(Consumer consumer, VeylanceApiClient.Dm dm) {
        return () -> { VeylanceApiClient.writeValue901(consumer, dm); };
    }

    public static Predicate<VeylanceApiClient.Mark> makeReturn539(VeylanceApiClient.Mark mark) {
        return (_p0) -> VeylanceApiClient.readValue1198(mark, (VeylanceApiClient.Mark)_p0);
    }

    public static Runnable makeReturn540(VeylanceApiClient.Mark mark) {
        return () -> { VeylanceApiClient.writeValue902(mark); };
    }

    public static Predicate<VeylanceApiClient.Mark> makeReturn541(long l) {
        return (_p0) -> VeylanceApiClient.readValue1199(l, (VeylanceApiClient.Mark)_p0);
    }

    public static Predicate<Long> makeReturn542(long l) {
        return (_p0) -> VeylanceApiClient.readValue1200(l, (Long)_p0);
    }

    public static Predicate<String> makeReturn543(List list) {
        return (_p0) -> VeylanceApiClient.readValue1201(list, (String)_p0);
    }

    public static Runnable makeReturn544(VeylanceApiClient.Party party, List list) {
        return () -> { VeylanceApiClient.writeValue903(party, list); };
    }

    public static Runnable makeReturn545(String str, JsonObject jsonObject, Consumer consumer, Consumer consumer2) {
        return () -> { VeylanceApiClient.writeValue904(str, jsonObject, consumer, consumer2); };
    }

    public static Consumer<JsonObject> makeReturn546(Consumer consumer) {
        return (_p0) -> { VeylanceApiClient.writeValue906(consumer, (JsonObject)_p0); };
    }

    public static Consumer<JsonObject> makeReturn547(Consumer consumer) {
        return (_p0) -> { VeylanceApiClient.writeValue907(consumer, (JsonObject)_p0); };
    }

    public static Consumer<JsonObject> makeReturn548(Consumer consumer) {
        return (_p0) -> { VeylanceApiClient.writeValue908(consumer, (JsonObject)_p0); };
    }

    public static Consumer<JsonObject> makeReturn549(Runnable task) {
        return (_p0) -> { VeylanceApiClient.writeValue909(task, (JsonObject)_p0); };
    }

    public static Consumer<JsonObject> makeReturn550(Consumer consumer) {
        return (_p0) -> { VeylanceApiClient.writeValue910(consumer, (JsonObject)_p0); };
    }

    public static Runnable makeReturn551(Consumer consumer, JsonObject jsonObject) {
        return () -> { VeylanceApiClient.writeValue911(consumer, jsonObject); };
    }

    public static Runnable makeReturn552(Consumer consumer, String str) {
        return () -> { VeylanceApiClient.writeValue912(consumer, str); };
    }

    public static Predicate<String> makeReturn553(String str) {
        return (_p0) -> VeylanceApiClient.readValue1202(str, (String)_p0);
    }

    public static Predicate<String> makeReturn554(VeylanceApiClient.Party party) {
        return (_p0) -> VeylanceApiClient.readValue1203(party, (String)_p0);
    }

    public static Predicate<VeylanceApiClient.Member> makeReturn555(String str) {
        return (_p0) -> VeylanceApiClient.readValue1204(str, (VeylanceApiClient.Member)_p0);
    }

    public static Predicate<VeylanceApiClient.Member> makeReturn556(String str) {
        return (_p0) -> VeylanceApiClient.readValue1205(str, (VeylanceApiClient.Member)_p0);
    }

    public static void writeValue898() {
        run();
    }

    public static void writeValue899(Consumer consumer, long l) {
        lmb_poll_0(consumer, l);
    }

    public static void writeValue900(Consumer consumer, VeylanceApiClient.IrcLine ircLine) {
        lmb_poll_1(consumer, ircLine);
    }

    public static void writeValue901(Consumer consumer, VeylanceApiClient.Dm dm) {
        lmb_poll_2(consumer, dm);
    }

    public static boolean readValue1198(VeylanceApiClient.Mark mark, VeylanceApiClient.Mark mark2) {
        return lmb_poll_3(mark, mark2);
    }

    public static void writeValue902(VeylanceApiClient.Mark mark) {
        lmb_poll_4(mark);
    }

    public static boolean readValue1199(long l, VeylanceApiClient.Mark mark) {
        return lmb_poll_5(l, mark);
    }

    public static boolean readValue1200(long l, Long l2) {
        return lmb_poll_6(l, l2);
    }

    public static boolean readValue1201(List list, String str) {
        return lmb_addPartyFriends_0(list, str);
    }

    public static void writeValue903(VeylanceApiClient.Party party, List list) {
        lmb_addPartyFriends_2(party, list);
    }

    public static void writeValue904(String str, JsonObject jsonObject, Consumer consumer, Consumer consumer2) {
        lmb_call_0(str, jsonObject, consumer, consumer2);
    }

    public static void writeValue905(String str) {
        refused(str);
    }

    public static void writeValue906(Consumer consumer, JsonObject jsonObject) {
        lmb_partyCreate_0(consumer, jsonObject);
    }

    public static void writeValue907(Consumer consumer, JsonObject jsonObject) {
        lmb_partyJoin_0(consumer, jsonObject);
    }

    public static void writeValue908(Consumer consumer, JsonObject jsonObject) {
        lmb_uploadConfig_0(consumer, jsonObject);
    }

    public static void writeValue909(Runnable task, JsonObject jsonObject) {
        lmb_deleteConfig_0(task, jsonObject);
    }

    public static void writeValue910(Consumer consumer, JsonObject jsonObject) {
        lmb_myConfigs_0(consumer, jsonObject);
    }

    public static void writeValue911(Consumer consumer, JsonObject jsonObject) {
        lmb_call_1(consumer, jsonObject);
    }

    public static void writeValue912(Consumer consumer, String str) {
        lmb_call_2(consumer, str);
    }

    public static boolean readValue1202(String str, String str2) {
        return lmb_addPartyFriends_3(str, str2);
    }

    public static boolean readValue1203(VeylanceApiClient.Party party, String str) {
        return lmb_addPartyFriends_4(party, str);
    }

    public static boolean readValue1204(String str, VeylanceApiClient.Member member) {
        return lmb_addPartyFriends_5(str, member);
    }

    public static boolean readValue1205(String str, VeylanceApiClient.Member member) {
        return lmb_addPartyFriends_1(str, member);
    }

    static {
        try {
            try {
                Logger obj = LogUtils.getLogger();
                state152 = obj;
                Gson gson = new Gson();
                state153 = gson;
                String[] strings = new String[0];
                Path path = ClientPaths.resolvePath("veylance-cloud.properties", strings);
                state154 = path;
                VeylanceApiClient.State state = VeylanceApiClient.State.OFF;
                state155 = state;
                state156 = "";
                state157 = "";
                state158 = "https://veylance.fun";
                state159 = "";
                stamp114 = -1L;
                List list = List.of("global", "ru", "trade");
                state161 = list;
                ConcurrentHashMap concurrentHashMap = new ConcurrentHashMap();
                state162 = concurrentHashMap;
                ConcurrentHashMap concurrentHashMap2 = new ConcurrentHashMap();
                state163 = concurrentHashMap2;
                Map map = Map.of();
                state164 = map;
                Map map2 = Map.of();
                state165 = map2;
                CopyOnWriteArrayList copyOnWriteArrayList = new CopyOnWriteArrayList();
                state166 = copyOnWriteArrayList;
                ConcurrentHashMap concurrentHashMap3 = new ConcurrentHashMap();
                state167 = concurrentHashMap3;
                CopyOnWriteArrayList copyOnWriteArrayList2 = new CopyOnWriteArrayList();
                state168 = copyOnWriteArrayList2;
                CopyOnWriteArrayList copyOnWriteArrayList3 = new CopyOnWriteArrayList();
                state169 = copyOnWriteArrayList3;
                CopyOnWriteArrayList copyOnWriteArrayList4 = new CopyOnWriteArrayList();
                state170 = copyOnWriteArrayList4;
                KeySetView keySetView = ConcurrentHashMap.newKeySet();
                state171 = keySetView;
                ConcurrentHashMap concurrentHashMap4 = new ConcurrentHashMap();
                state172 = concurrentHashMap4;
                count315 = 10;
                count316 = 30;
                count317 = 3;
                List list2 = List.of();
                state173 = list2;
                List list3 = List.of();
                state174 = list3;
                List list4 = List.of();
                state175 = list4;
                CopyOnWriteArrayList copyOnWriteArrayList5 = new CopyOnWriteArrayList();
                state176 = copyOnWriteArrayList5;
                JsonObject jsonObject = new JsonObject();
                state177 = jsonObject;
                Semaphore semaphore = new Semaphore(0);
                state178 = semaphore;
                int i = (int)System.nanoTime();
                count319 = i;
                Properties properties = new Properties();

                try {
                    Object obj2 = state154;
                    LinkOption[] linkOptionArr = new LinkOption[0];
                    if (Files.exists((Path)obj2, linkOptionArr)) {
                        try (BufferedReader bufferedReader = Files.newBufferedReader((Path)state154)) {
                            properties.load(bufferedReader);
                        }
                    }
                } catch (Throwable $recoveredCaught18255) {
                    if (!($recoveredCaught18255 instanceof IOException var26x)) {
                        throw Exceptions.rethrow($recoveredCaught18255);
                    }
                }

                String obj3 = properties.getProperty("url", "https://veylance.fun").strip();
                Object obj4 = resolveObject41(obj3);
                state158 = obj4;
                String str = properties.getProperty("key", "").strip();
                state159 = str;
                Object obj5 = state158;
                if (!obj3.equals(obj5)) {
                    Object obj6 = state154;
                    LinkOption[] linkOptionArr2 = new LinkOption[0];
                    if (Files.exists((Path)obj6, linkOptionArr2)) {
                        execStep113();
                    }
                }

                label287 = "";
            } catch (Throwable $normalizedFailure) {
                throw Exceptions.rethrow($normalizedFailure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public record CloudConfig(String code, String name, long created, int downloads) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public String code() {
            return (String)codeImpl(this);
        }

        public String name() {
            return (String)nameImpl(this);
        }

        public long created() {
            Object instance = this;
            return ((VeylanceApiClient.CloudConfig)instance).created;
                }

        public int downloads() {
            Object instance = this;
            return ((VeylanceApiClient.CloudConfig)instance).downloads;
                }

        private static String buildText84(VeylanceApiClient.CloudConfig cloudConfig) {
            return RecordSupport.toString(cloudConfig, VeylanceApiClient.CloudConfig.class, "code;name;created;downloads", "1:code\n1:name\n1:created\n1:downloads");
        }

        private static int calcNum250(VeylanceApiClient.CloudConfig cloudConfig) {
            return RecordSupport.hashCode(cloudConfig, VeylanceApiClient.CloudConfig.class, "code;name;created;downloads", "1:code\n1:name\n1:created\n1:downloads");
        }

        private static boolean evalCheck473(VeylanceApiClient.CloudConfig cloudConfig, Object obj) {
            return RecordSupport.equals(cloudConfig, obj, VeylanceApiClient.CloudConfig.class, "code;name;created;downloads", "1:code\n1:name\n1:created\n1:downloads");
        }

        public static Object codeImpl(Object instance) {
            return ((VeylanceApiClient.CloudConfig)instance).code;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck473((VeylanceApiClient.CloudConfig)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum250((VeylanceApiClient.CloudConfig)instance);
        }

        public static Object nameImpl(Object instance) {
            return ((VeylanceApiClient.CloudConfig)instance).name;
        }

        public static Object toStringImpl(Object instance) {
            return buildText84((VeylanceApiClient.CloudConfig)instance);
        }
    }

    public record Dm(String from, String to, String text, long at) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public String from() {
            return (String)fromImpl(this);
        }

        public String to() {
            Object obj = this;
            return (String)(((VeylanceApiClient.Dm)obj).to);
                }

        public String text() {
            return (String)textImpl(this);
        }

        public long at() {
            Object obj = this;
            return ((VeylanceApiClient.Dm)obj).at;
                }

        private static String buildText111(VeylanceApiClient.Dm dm) {
            return RecordSupport.toString(dm, VeylanceApiClient.Dm.class, "from;to;text;at", "1:from\n1:to\n1:text\n1:at");
        }

        private static int calcNum235(VeylanceApiClient.Dm dm) {
            return RecordSupport.hashCode(dm, VeylanceApiClient.Dm.class, "from;to;text;at", "1:from\n1:to\n1:text\n1:at");
        }

        private static boolean evalCheck461(VeylanceApiClient.Dm dm, Object obj) {
            return RecordSupport.equals(dm, obj, VeylanceApiClient.Dm.class, "from;to;text;at", "1:from\n1:to\n1:text\n1:at");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck461((VeylanceApiClient.Dm)instance, obj);
        }

        public static Object fromImpl(Object instance) {
            return ((VeylanceApiClient.Dm)instance).from;
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum235((VeylanceApiClient.Dm)instance);
        }

        public static Object textImpl(Object instance) {
            return ((VeylanceApiClient.Dm)instance).text;
        }

        public static Object toStringImpl(Object instance) {
            return buildText111((VeylanceApiClient.Dm)instance);
        }
    }

    public record IrcLine(long id, String channel, String from, String role, String avatar, String text, long at) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public long id() {
            return runStep11(this);
        }

        public String channel() {
            return (String)channelImpl(this);
        }

        public String from() {
            return (String)fromImpl(this);
        }

        public String role() {
            return (String)roleImpl(this);
        }

        public String avatar() {
            return (String)avatarImpl(this);
        }

        public String text() {
            return (String)textImpl(this);
        }

        public long at() {
            return runStep167(this);
        }

        private static String buildText128(VeylanceApiClient.IrcLine ircLine) {
            return RecordSupport.toString(
                ircLine, VeylanceApiClient.IrcLine.class, "id;channel;from;role;avatar;text;at", "1:id\n1:channel\n1:from\n1:role\n1:avatar\n1:text\n1:at"
            );
        }

        private static int calcNum281(VeylanceApiClient.IrcLine ircLine) {
            return RecordSupport.hashCode(
                ircLine, VeylanceApiClient.IrcLine.class, "id;channel;from;role;avatar;text;at", "1:id\n1:channel\n1:from\n1:role\n1:avatar\n1:text\n1:at"
            );
        }

        private static boolean evalCheck548(VeylanceApiClient.IrcLine ircLine, Object obj) {
            return RecordSupport.equals(
                ircLine, obj, VeylanceApiClient.IrcLine.class, "id;channel;from;role;avatar;text;at", "1:id\n1:channel\n1:from\n1:role\n1:avatar\n1:text\n1:at"
            );
        }

        public static long runStep167(Object obj) {
            return ((VeylanceApiClient.IrcLine)obj).at;
        }

        public static Object avatarImpl(Object instance) {
            return ((VeylanceApiClient.IrcLine)instance).avatar;
        }

        public static Object channelImpl(Object instance) {
            return ((VeylanceApiClient.IrcLine)instance).channel;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck548((VeylanceApiClient.IrcLine)instance, obj);
        }

        public static Object fromImpl(Object instance) {
            return ((VeylanceApiClient.IrcLine)instance).from;
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum281((VeylanceApiClient.IrcLine)instance);
        }

        public static long runStep11(Object obj) {
            return ((VeylanceApiClient.IrcLine)obj).id;
        }

        public static Object roleImpl(Object instance) {
            return ((VeylanceApiClient.IrcLine)instance).role;
        }

        public static Object textImpl(Object instance) {
            return ((VeylanceApiClient.IrcLine)instance).text;
        }

        public static Object toStringImpl(Object instance) {
            return buildText128((VeylanceApiClient.IrcLine)instance);
        }
    }

    public record Mark(String from, double x, double y, double z, String dim, String label, long at) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public String from() {
            return (String)fromImpl(this);
        }

        public double x() {
            return runStep47(this);
        }

        public double y() {
            return runStep247(this);
        }

        public double z() {
            return runStep169(this);
        }

        public String dim() {
            return (String)dimImpl(this);
        }

        public String label() {
            return (String)labelImpl(this);
        }

        public long at() {
            return runStep224(this);
        }

        private static String buildText63(VeylanceApiClient.Mark mark) {
            return RecordSupport.toString(mark, VeylanceApiClient.Mark.class, "from;x;y;z;dim;label;at", "1:from\n1:x\n1:y\n1:z\n1:dim\n1:label\n1:at");
        }

        private static int calcNum192(VeylanceApiClient.Mark mark) {
            return RecordSupport.hashCode(mark, VeylanceApiClient.Mark.class, "from;x;y;z;dim;label;at", "1:from\n1:x\n1:y\n1:z\n1:dim\n1:label\n1:at");
        }

        private static boolean evalCheck533(VeylanceApiClient.Mark mark, Object obj) {
            return RecordSupport.equals(mark, obj, VeylanceApiClient.Mark.class, "from;x;y;z;dim;label;at", "1:from\n1:x\n1:y\n1:z\n1:dim\n1:label\n1:at");
        }

        public static long runStep224(Object obj) {
            return ((VeylanceApiClient.Mark)obj).at;
        }

        public static Object dimImpl(Object instance) {
            return ((VeylanceApiClient.Mark)instance).dim;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck533((VeylanceApiClient.Mark)instance, obj);
        }

        public static Object fromImpl(Object instance) {
            return ((VeylanceApiClient.Mark)instance).from;
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum192((VeylanceApiClient.Mark)instance);
        }

        public static Object labelImpl(Object instance) {
            return ((VeylanceApiClient.Mark)instance).label;
        }

        public static Object toStringImpl(Object instance) {
            return buildText63((VeylanceApiClient.Mark)instance);
        }

        public static double runStep47(Object obj) {
            return ((VeylanceApiClient.Mark)obj).x;
        }

        public static double runStep247(Object obj) {
            return ((VeylanceApiClient.Mark)obj).y;
        }

        public static double runStep169(Object obj) {
            return ((VeylanceApiClient.Mark)obj).z;
        }
    }

    public record Member(String name, boolean leader, boolean online, String server, double[] pos) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public String name() {
            return (String)nameImpl(this);
        }

        public boolean leader() {
            return leaderImpl(this);
        }

        public boolean online() {
            return onlineImpl(this);
        }

        public String server() {
            return (String)serverImpl(this);
        }

        public double[] pos() {
            return (double[])posImpl(this);
        }

        private static String buildText116(VeylanceApiClient.Member member) {
            return RecordSupport.toString(member, VeylanceApiClient.Member.class, "name;leader;online;server;pos", "1:name\n1:leader\n1:online\n1:server\n1:pos");
        }

        private static int calcNum201(VeylanceApiClient.Member member) {
            return RecordSupport.hashCode(member, VeylanceApiClient.Member.class, "name;leader;online;server;pos", "1:name\n1:leader\n1:online\n1:server\n1:pos");
        }

        private static boolean evalCheck561(VeylanceApiClient.Member member, Object obj) {
            return RecordSupport.equals(
                member, obj, VeylanceApiClient.Member.class, "name;leader;online;server;pos", "1:name\n1:leader\n1:online\n1:server\n1:pos"
            );
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck561((VeylanceApiClient.Member)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum201((VeylanceApiClient.Member)instance);
        }

        public static boolean leaderImpl(Object instance) {
            return ((VeylanceApiClient.Member)instance).leader;
        }

        public static Object nameImpl(Object instance) {
            return ((VeylanceApiClient.Member)instance).name;
        }

        public static boolean onlineImpl(Object instance) {
            return ((VeylanceApiClient.Member)instance).online;
        }

        public static Object posImpl(Object instance) {
            return ((VeylanceApiClient.Member)instance).pos;
        }

        public static Object serverImpl(Object instance) {
            return ((VeylanceApiClient.Member)instance).server;
        }

        public static Object toStringImpl(Object instance) {
            return buildText116((VeylanceApiClient.Member)instance);
        }
    }

    public record Party(String code, boolean leader, List<VeylanceApiClient.Member> members) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public String code() {
            return (String)codeImpl(this);
        }

        public boolean leader() {
            return leaderImpl(this);
        }

        public List<VeylanceApiClient.Member> members() {
            return (List<VeylanceApiClient.Member>)membersImpl(this);
        }

        private static String buildText79(VeylanceApiClient.Party party) {
            return RecordSupport.toString(party, VeylanceApiClient.Party.class, "code;leader;members", "1:code\n1:leader\n1:members");
        }

        private static int calcNum177(VeylanceApiClient.Party party) {
            return RecordSupport.hashCode(party, VeylanceApiClient.Party.class, "code;leader;members", "1:code\n1:leader\n1:members");
        }

        private static boolean evalCheck534(VeylanceApiClient.Party party, Object obj) {
            return RecordSupport.equals(party, obj, VeylanceApiClient.Party.class, "code;leader;members", "1:code\n1:leader\n1:members");
        }

        public static Object codeImpl(Object instance) {
            return ((VeylanceApiClient.Party)instance).code;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck534((VeylanceApiClient.Party)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum177((VeylanceApiClient.Party)instance);
        }

        public static boolean leaderImpl(Object instance) {
            return ((VeylanceApiClient.Party)instance).leader;
        }

        public static Object membersImpl(Object instance) {
            return ((VeylanceApiClient.Party)instance).members;
        }

        public static Object toStringImpl(Object instance) {
            return buildText79((VeylanceApiClient.Party)instance);
        }
    }

    public record RemoteVehicle(String server, VehicleState snapshot, long receivedAt) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public String server() {
            return (String)serverImpl(this);
        }

        public VehicleState snapshot() {
            return (VehicleState)snapshotImpl(this);
        }

        public long receivedAt() {
            return receivedAtImpl(this);
        }

        private static String buildText22(VeylanceApiClient.RemoteVehicle remoteVehicle) {
            return RecordSupport.toString(remoteVehicle, VeylanceApiClient.RemoteVehicle.class, "server;snapshot;receivedAt", "1:server\n1:snapshot\n1:receivedAt");
        }

        private static int calcNum231(VeylanceApiClient.RemoteVehicle remoteVehicle) {
            return RecordSupport.hashCode(remoteVehicle, VeylanceApiClient.RemoteVehicle.class, "server;snapshot;receivedAt", "1:server\n1:snapshot\n1:receivedAt");
        }

        private static boolean evalCheck497(VeylanceApiClient.RemoteVehicle remoteVehicle, Object obj) {
            return RecordSupport.equals(remoteVehicle, obj, VeylanceApiClient.RemoteVehicle.class, "server;snapshot;receivedAt", "1:server\n1:snapshot\n1:receivedAt");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck497((VeylanceApiClient.RemoteVehicle)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum231((VeylanceApiClient.RemoteVehicle)instance);
        }

        public static long receivedAtImpl(Object instance) {
            return ((VeylanceApiClient.RemoteVehicle)instance).receivedAt;
        }

        public static Object serverImpl(Object instance) {
            return ((VeylanceApiClient.RemoteVehicle)instance).server;
        }

        public static Object snapshotImpl(Object instance) {
            return ((VeylanceApiClient.RemoteVehicle)instance).snapshot;
        }

        public static Object toStringImpl(Object instance) {
            return buildText22((VeylanceApiClient.RemoteVehicle)instance);
        }
    }

    public static final class SessionLost extends IOException {
        public SessionLost() {
            super("сессия истекла");
        }
    }

    public enum State {
        OFF,
        CONNECTING,
        ONLINE,
        FAILED;

        public static Object resolveObject57(Object obj) {
            Enum obj2 = Enum.valueOf(VeylanceApiClient.State.class, (String)obj);
            return (VeylanceApiClient.State)obj2;
        }

        public static Object resolveObject30() {
            return (VeylanceApiClient.State[])values().clone();
        }

        public static Object resolveObject312() {
            VeylanceApiClient.State[] obj = new VeylanceApiClient.State[4];
            VeylanceApiClient.State state = OFF;
            obj[0] = state;
            VeylanceApiClient.State state2 = CONNECTING;
            obj[1] = state2;
            VeylanceApiClient.State state3 = ONLINE;
            obj[2] = state3;
            VeylanceApiClient.State state4 = FAILED;
            obj[3] = state4;
            return obj;
        }
    }
}
