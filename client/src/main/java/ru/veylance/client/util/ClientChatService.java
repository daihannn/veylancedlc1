package ru.veylance.client.util;
import ru.veylance.client.ClientProfile;
import ru.veylance.client.api.VeylanceApiClient;
import ru.veylance.client.hud.NotificationsHudWidget;

import java.lang.reflect.Array;
import java.net.URI;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;

public final class ClientChatService {
    public static final Object SERVER_HOST;
    public static final String[] CHANNELS;
    public static final String DIRECT_MESSAGE_CHANNEL = "dm";
    private static final Object TIME_FORMAT;
    private static final Object messagesByChannel;
    private static final Object unreadByChannel;
    private static volatile Object viewedChannel = "";

    private ClientChatService() {
    }

    public static ClientChatService.State state() {
        return (ClientChatService.State)stateImpl();
    }

    public static String error() {
        return (String)(VeylanceApiClient.error());
        }

    public static String nick() {
        return (String)nickImpl();
    }

    public static long ping() {
        return VeylanceApiClient.ping();
        }

    public static int unread() {
        int obj = DirectMessageStore.unread();

        for (Object obj2 : ((Map)unreadByChannel).values()) {
            int obj3 = (Integer)obj2;
            obj += obj3;
        }

        return obj;
        }

    public static int unread(String var0_arg) {
        Object obj = var0_arg;
        Object unreadByChannel2 = unreadByChannel;
        Integer i = 0;
        Object orDefault = ((Map)unreadByChannel2).getOrDefault(obj, i);
        return (Integer)orDefault;
        }

    public static void viewing(String channel_arg) {
        Object channel = channel_arg;
        viewedChannel = channel;
        if (channel != null) {
            ((Map)unreadByChannel).remove(channel);
        }
        }

    public static List messages(String channel_arg) {
        Object channel = channel_arg;
        Object obj = ((Map)messagesByChannel).get(channel);
        List list = (List)obj;
        if (list == null) {
            return (List)(List.of());
        }

        synchronized (list) {
            return (List)(List.copyOf(list));
        }
        }

    public static List users(String channel_arg) {
        Object channel = channel_arg;
        List list = VeylanceApiClient.resolveList15();
        ArrayList list2 = new ArrayList(list);
        Comparator caseInsensitiveOrder = String.CASE_INSENSITIVE_ORDER;
        list2.sort(caseInsensitiveOrder);
        return (List)(list2);
        }

    public static void connect() {
        VeylanceApiClient.process105();
        }

    public static void disconnect() {
        VeylanceApiClient.process106();
        }

    public static boolean say(String channel_arg, String text_arg) {
        Object channel = channel_arg;
        Object text = text_arg;
        Object stateResult = stateImpl();
        ClientChatService.State online = ClientChatService.State.ONLINE;
        if (stateResult != online) {
            return false;
        }

        if (((String)text).isBlank()) {
            return false;
        }

        if (VeylanceApiClient.computeIndex67() > 0) {
            return false;
        }

        String obj = ((String)text).strip();
        if (obj.startsWith("@") && obj.contains(" ")) {
            int obj2 = obj.indexOf(32);
            String str = obj.substring(1, obj2);
            int i = obj.indexOf(32) + 1;
            String str2 = obj.substring(i);
            return DirectMessageStore.send(str, str2);
        }

        if (((String)channel).equals("dm")) {
            return false;
        }

        VeylanceApiClient.process109((String)channel, obj);
        return true;
        }

    public static void privmsg(String recipient_arg, String text_arg) {
        Object recipient = recipient_arg;
        Object text = text_arg;
        VeylanceApiClient.process107((String)recipient, (String)text);
        }

    public static boolean online(String name_arg) {
        Object name = name_arg;
        return VeylanceApiClient.hasMatch8((String)name);
        }

    public static void measurePing() {
        }

    public static Map counts() {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        int i = VeylanceApiClient.resolveList15().size();
        String[] channels = CHANNELS;
        int length = Array.getLength(channels);

        for (int i2 = 0; i2 < length; i2++) {
            Object obj = channels[i2];
            Integer i3 = i;
            linkedHashMap.put(obj, i3);
        }

        return (Map)(linkedHashMap);

        }

    private static void lmb_add_1(ClientChatService.Message var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        NotificationsHudWidget.process140((String)ClientChatService.Message.fromImpl(obj), "", (String)obj2, -9586689, "chat");
        }

    private static List lmb_add_0(String var0_arg) {
        Object obj = var0_arg;
        return (List)(Collections.synchronizedList(new ArrayList()));
        }

    private static void lmb_static_3(VeylanceApiClient.Dm var0_arg) {
        Object obj = var0_arg;
        Object fromResult = VeylanceApiClient.Dm.fromImpl(obj);
        Object nickResult = nickImpl();
        if (!((String)fromResult).equalsIgnoreCase((String)nickResult)) {
            Minecraft minecraft = Minecraft.getInstance();
            Runnable task = incomingDmTask((VeylanceApiClient.Dm)obj);
            minecraft.execute(task);
        }
        }

    private static void lmb_static_4(VeylanceApiClient.Dm var0_arg) {
        Object obj = var0_arg;
        Object fromResult = VeylanceApiClient.Dm.fromImpl(obj);
        Object textResult = VeylanceApiClient.Dm.textImpl(obj);
        DirectMessageStore.incoming((String)fromResult, (String)textResult);
        }

    private static void lmb_static_1(Long var0_arg) {
        Object obj = var0_arg;
        Object obj2 = obj;

        for (Object obj3 : ((Map)messagesByChannel).values()) {
            List obj4 = (List)obj3;
            synchronized (obj4) {
                Predicate obj5 = messageIdPredicate((Long)obj2);
                obj4.removeIf(obj5);
            }
        }
        }

    private static boolean lmb_static_2(Long var0_arg, ClientChatService.Message var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        long l = ClientChatService.Message.runStep22(obj2);
        long l2 = (Long)obj;
        int i = Long.compare(l, l2);
        return i == 0;
        }

    private static void lmb_static_0(VeylanceApiClient.IrcLine var0_arg) {
        Object obj = var0_arg;
        Object channelResult = VeylanceApiClient.IrcLine.channelImpl(obj);
        List list = List.of(CHANNELS);
        if (list.contains(channelResult)) {
            boolean obj2;
            boolean flag;
            boolean flag2;
            label28: {
                Object fromResult = VeylanceApiClient.IrcLine.fromImpl(obj);
                Object nickResult = nickImpl();
                obj2 = ((String)fromResult).equalsIgnoreCase((String)nickResult);
                flag = obj2;
                if (!flag) {
                    Object textResult = VeylanceApiClient.IrcLine.textImpl(obj);
                    Locale root = Locale.ROOT;
                    String str = ((String)textResult).toLowerCase(root);
                    Object nickResult2 = nickImpl();
                    Locale root2 = Locale.ROOT;
                    String str2 = ((String)nickResult2).toLowerCase(root2);
                    if (str.contains(str2)) {
                        flag2 = true;
                        break label28;
                    }
                }

                flag2 = false;
            }

            long obj3 = VeylanceApiClient.IrcLine.runStep167(obj);
            long l = VeylanceApiClient.computeKey5() - 2000L;
            int i = Long.compare(obj3, l);
            boolean flag3 = i < 0;
            Object obj4 = resolveObject360(VeylanceApiClient.IrcLine.runStep167(obj));
            Object fromResult2 = VeylanceApiClient.IrcLine.fromImpl(obj);
            Object textResult2 = VeylanceApiClient.IrcLine.textImpl(obj);
            long l2 = VeylanceApiClient.IrcLine.runStep11(obj);
            ClientChatService.Message message = new ClientChatService.Message(
                (String)obj4, (String)fromResult2, (String)textResult2, false, obj2, flag2, l2
            );
            boolean flag4 = !flag && !flag3;
            execStep393(channelResult, message, flag4);
        }
        }

    private static Function<String, List> messageListFactory() {
        return ((Function)((_p0) -> ClientChatService.readValue1026((String)_p0)));
    }

    private static BiFunction<Integer, Integer, Integer> unreadMergeFunction() {
        return ((BiFunction)((_p0, _p1) -> new Integer(Integer.sum(((Integer)_p0).intValue(), ((Integer)_p1).intValue()))));
    }

    private static Runnable chatNotificationTask(ClientChatService.Message message, String text) {
        return makeReturn492(message, text);
    }

    private static Runnable incomingDmTask(VeylanceApiClient.Dm message) {
        return makeReturn493(message);
    }

    private static Predicate<ClientChatService.Message> messageIdPredicate(Long id) {
        return makeReturn494(id);
    }

    private static Consumer<VeylanceApiClient.IrcLine> channelMessageConsumer() {
        return ((Consumer)((_p0) -> { ClientChatService.writeValue655((VeylanceApiClient.IrcLine)_p0); }));
    }

    private static Consumer<Long> deletedMessageConsumer() {
        return ((Consumer)((_p0) -> { ClientChatService.writeValue656((Long)_p0); }));
    }

    private static Consumer<VeylanceApiClient.Dm> directMessageConsumer() {
        return ((Consumer)((_p0) -> { ClientChatService.writeValue657((VeylanceApiClient.Dm)_p0); }));
    }

    public static Object nickImpl() {
        return ClientProfile.name();
    }

    public static Object stateImpl() {
        int[] caseByApiState = MessagingApiStateSwitch.CASE_BY_API_STATE;
        int i = VeylanceApiClient.state().ordinal();
        int i2 = caseByApiState[i];

        return switch (i2) {
            case 1 -> ClientChatService.State.ONLINE;
            case 2 -> ClientChatService.State.CONNECTING;
            case 3 -> ClientChatService.State.FAILED;
            default -> ClientChatService.State.OFF;
        };
    }

    public static void execStep393(Object obj, Object obj2, boolean flag) {
        Object obj3 = obj2;
        boolean flag2 = flag;
        Object messagesByChannel2 = messagesByChannel;
        Function func = messageListFactory();
        Object obj4 = ((Map)messagesByChannel2).computeIfAbsent(obj, func);
        List list = (List)obj4;
        synchronized (list) {
            for (Object obj5 : list) {
                long obj6 = ClientChatService.Message.runStep22((ClientChatService.Message)obj5);
                long l = ClientChatService.Message.runStep22(obj3);
                if (Long.compare(obj6, l) == 0 && Long.compare(ClientChatService.Message.runStep22(obj3), 0L) != 0) {
                    return;
                }
            }

            list.add(obj3);

            while (list.size() > 300) {
                list.removeFirst();
            }
        }

        if (flag2) {
            Object viewedChannel2 = viewedChannel;
            if (!((String)obj).equals(viewedChannel2)) {
                Object unreadByChannel2 = unreadByChannel;
                Integer i = 1;
                BiFunction biFunction = unreadMergeFunction();
                ((Map)unreadByChannel2).merge(obj, i, biFunction);
            }
        }

        if (flag2 && !ClientChatService.Message.selfImpl(obj3) && Minecraft.getInstance().player != null) {
            Object textResult = ClientChatService.Message.textImpl(obj3);
            Minecraft minecraft = Minecraft.getInstance();
            Runnable task = chatNotificationTask((ClientChatService.Message)obj3, (String)textResult);
            minecraft.execute(task);
        }
    }

    public static Object resolveObject360(long l) {
        Instant obj = Instant.ofEpochMilli(l);
        ZoneId zoneId = ZoneId.systemDefault();
        LocalTime localTime = LocalTime.ofInstant(obj, zoneId);
        Object timeFormat = TIME_FORMAT;
        return localTime.format((DateTimeFormatter)timeFormat);
    }

    public static Runnable makeReturn492(ClientChatService.Message message, String str) {
        return () -> { ClientChatService.writeValue653(message, str); };
    }

    public static Runnable makeReturn493(VeylanceApiClient.Dm dm) {
        return () -> { ClientChatService.writeValue654(dm); };
    }

    public static Predicate<ClientChatService.Message> makeReturn494(Long l) {
        return (_p0) -> ClientChatService.readValue1027(l, (ClientChatService.Message)_p0);
    }

    public static List readValue1026(String str) {
        return lmb_add_0(str);
    }

    public static void writeValue653(ClientChatService.Message message, String str) {
        lmb_add_1(message, str);
    }

    public static void writeValue654(VeylanceApiClient.Dm dm) {
        lmb_static_4(dm);
    }

    public static boolean readValue1027(Long l, ClientChatService.Message message) {
        return lmb_static_2(l, message);
    }

    public static void writeValue655(VeylanceApiClient.IrcLine ircLine) {
        lmb_static_0(ircLine);
    }

    public static void writeValue656(Long l) {
        lmb_static_1(l);
    }

    public static void writeValue657(VeylanceApiClient.Dm dm) {
        lmb_static_3(dm);
    }

    static {
        String host = URI.create(VeylanceApiClient.url()).getHost();
        SERVER_HOST = host;
        String[] channels = new String[]{"global", "ru", "trade"};
        CHANNELS = channels;
        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm");
        TIME_FORMAT = timeFormat;
        ConcurrentHashMap concurrentHashMap = new ConcurrentHashMap();
        messagesByChannel = concurrentHashMap;
        ConcurrentHashMap concurrentHashMap2 = new ConcurrentHashMap();
        unreadByChannel = concurrentHashMap2;
        VeylanceApiClient.apply13(channelMessageConsumer());
        VeylanceApiClient.apply11(deletedMessageConsumer());
        VeylanceApiClient.apply12(directMessageConsumer());
    }

    public record Message(String time, String from, String text, boolean system, boolean self, boolean mention, long id) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText33((ClientChatService.Message)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum256((ClientChatService.Message)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public String time() {
            return (String)timeImpl(this);
        }

        public String from() {
            return (String)fromImpl(this);
        }

        public String text() {
            return (String)textImpl(this);
        }

        public boolean system() {
            Object instance = this;
            return ((ClientChatService.Message)instance).system;
                }

        public boolean self() {
            return selfImpl(this);
        }

        public boolean mention() {
            Object instance = this;
            return ((ClientChatService.Message)instance).mention;
                }

        public long id() {
            return runStep22(this);
        }

        private static String buildText33(ClientChatService.Message message) {
            return RecordSupport.toString(
                message, ClientChatService.Message.class, "time;from;text;system;self;mention;id", "1:time\n1:from\n1:text\n1:system\n1:self\n1:mention\n1:id"
            );
        }

        private static int calcNum256(ClientChatService.Message message) {
            return RecordSupport.hashCode(
                message, ClientChatService.Message.class, "time;from;text;system;self;mention;id", "1:time\n1:from\n1:text\n1:system\n1:self\n1:mention\n1:id"
            );
        }

        private static boolean evalCheck564(ClientChatService.Message message, Object obj) {
            return RecordSupport.equals(
                message,
                obj,
                ClientChatService.Message.class,
                "time;from;text;system;self;mention;id",
                "1:time\n1:from\n1:text\n1:system\n1:self\n1:mention\n1:id"
            );
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck564((ClientChatService.Message)instance, obj);
        }

        public static Object fromImpl(Object instance) {
            return ((ClientChatService.Message)instance).from;
        }

        public static long runStep22(Object obj) {
            return ((ClientChatService.Message)obj).id;
        }

        public static boolean selfImpl(Object instance) {
            return ((ClientChatService.Message)instance).self;
        }

        public static Object textImpl(Object instance) {
            return ((ClientChatService.Message)instance).text;
        }

        public static Object timeImpl(Object instance) {
            return ((ClientChatService.Message)instance).time;
        }

    }

    public enum State {
        OFF,
        CONNECTING,
        ONLINE,
        FAILED;

        public static Object resolveObject693(Object obj) {
            Enum obj2 = Enum.valueOf(ClientChatService.State.class, (String)obj);
            return (ClientChatService.State)obj2;
        }

        public static Object resolveObject279() {
            return (ClientChatService.State[])values().clone();
        }

        public static Object resolveObject79() {
            ClientChatService.State[] obj = new ClientChatService.State[4];
            ClientChatService.State off = OFF;
            obj[0] = off;
            ClientChatService.State connecting = CONNECTING;
            obj[1] = connecting;
            ClientChatService.State online = ONLINE;
            obj[2] = online;
            ClientChatService.State failed = FAILED;
            obj[3] = failed;
            return obj;
        }
    }
}
