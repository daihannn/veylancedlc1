package ru.veylance.client.util;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.hud.NotificationsHudWidget;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.logging.LogUtils;
import java.lang.reflect.Type;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import org.slf4j.Logger;

public final class DirectMessageStore {
    private static final Object LOGGER;
    private static final Object HISTORY_FILE;
    private static final Object GSON;
    private static final int MAX_MESSAGES = 200;
    public static final String INVITE_PREFIX = "\u0001NXJOIN ";
    private static final Object dialogsByName;
    private static final Object blockedNames;
    private static volatile Object viewedDialog = "";
    private static boolean loadAttempted;
    private static final Object TIME_FORMAT;
    private static final Object DATE_FORMAT;
    private static final Object COORDINATES_PATTERN;

    private DirectMessageStore() {
    }

    public static synchronized DirectMessageStore.Dialog dialog(String name) {
        return (DirectMessageStore.Dialog)dialogImpl(name);
    }

    public static void incoming(String sender, String text) {
        incomingImpl(sender, text);
    }

    public static synchronized boolean send(String recipient, String text) {
        return sendImpl(recipient, text);
    }

    public static boolean invite(String recipient) {
        return inviteImpl(recipient);
    }

    public static synchronized void viewing(String name_arg) {
        Object name = name_arg;
        Object obj;
        if (name == null) {
            obj = "";
        } else {
            obj = resolveObject383(name);
        }

        viewedDialog = obj;
        if (name != null) {
            Object obj2 = dialogsByName;
            Object obj3 = resolveObject383(name);
            Object obj4 = ((Map)obj2).get(obj3);
            DirectMessageStore.Dialog dialog = (DirectMessageStore.Dialog)obj4;
            if (dialog != null && dialog.unread > 0) {
                dialog.unread = 0;
                execStep589();
            }
        }
        }

    public static synchronized List list() {
        return (List)listImpl();
    }

    public static synchronized List messages(String name_arg) {
        Object name = name_arg;
        Object obj = dialogsByName;
        Object obj2 = resolveObject383(name);
        Object obj3 = ((Map)obj).get(obj2);
        DirectMessageStore.Dialog dialog = (DirectMessageStore.Dialog)obj3;
        List list;
        if (dialog == null) {
            list = List.of();
        } else {
            list = List.copyOf(dialog.messages);
        }

        return (List)(list);
        }

    public static synchronized int unread() {
        execStep851();
        int i = 0;

        for (Object obj : ((Map)dialogsByName).values()) {
            int obj2 = ((DirectMessageStore.Dialog)obj).unread;
            i += obj2;
        }

        return i;
        }

    public static synchronized void togglePin(String name_arg) {
        Object name = name_arg;
        Object obj = dialogImpl(name);
        boolean flag = ((DirectMessageStore.Dialog)obj).pinned;
        boolean flag2 = !flag;
        ((DirectMessageStore.Dialog)obj).pinned = flag2;
        execStep589();
        }

    public static synchronized void toggleMute(String name_arg) {
        Object name = name_arg;
        Object obj = dialogImpl(name);
        boolean flag = ((DirectMessageStore.Dialog)obj).muted;
        boolean flag2 = !flag;
        ((DirectMessageStore.Dialog)obj).muted = flag2;
        execStep589();
        }

    public static synchronized boolean muted(String name_arg) {
        Object name = name_arg;
        Object obj = dialogsByName;
        Object obj2 = resolveObject383(name);
        Object obj3 = ((Map)obj).get(obj2);
        DirectMessageStore.Dialog dialog = (DirectMessageStore.Dialog)obj3;
        return dialog != null && dialog.muted;
        }

    public static synchronized boolean pinned(String name_arg) {
        Object name = name_arg;
        Object obj = dialogsByName;
        Object obj2 = resolveObject383(name);
        Object obj3 = ((Map)obj).get(obj2);
        DirectMessageStore.Dialog dialog = (DirectMessageStore.Dialog)obj3;
        return dialog != null && dialog.pinned;
        }

    public static synchronized void clear(String name) {
        clearImpl(name);
    }

    public static synchronized void block(String name_arg) {
        Object name = name_arg;
        Object obj = blockedNames;
        Object obj2 = resolveObject383(name);
        ((Set)obj).add(obj2);
        Object obj3 = dialogsByName;
        Object obj4 = resolveObject383(name);
        ((Map)obj3).remove(obj4);
        execStep589();
        }

    public static String clock(long epochMillis) {
        return (String)clockImpl(epochMillis);
    }

    public static String when(long epochMillis) {
        Instant obj = Instant.ofEpochMilli(epochMillis);
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate localDate = obj.atZone(zoneId).toLocalDate();
        LocalDate localDate2 = LocalDate.now();
        if (localDate.equals(localDate2)) {
            return (String)(clockImpl(epochMillis));
        }

        LocalDate obj2 = localDate2.minusDays(1L);
        if (localDate.equals(obj2)) {
            return (String)("вчера");
        }

        Object obj3 = DATE_FORMAT;
        return (String)(localDate.format((DateTimeFormatter)obj3));
        }

    public static String day(long epochMillis) {
        Instant obj = Instant.ofEpochMilli(epochMillis);
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate localDate = obj.atZone(zoneId).toLocalDate();
        LocalDate localDate2 = LocalDate.now();
        if (localDate.equals(localDate2)) {
            return (String)("Сегодня");
        }

        LocalDate obj2 = localDate2.minusDays(1L);
        if (localDate.equals(obj2)) {
            return (String)("Вчера");
        }

        Object obj3 = DATE_FORMAT;
        return (String)(localDate.format((DateTimeFormatter)obj3));
        }

    public static LocalDate date(long epochMillis) {
        Instant obj = Instant.ofEpochMilli(epochMillis);
        ZoneId zoneId = ZoneId.systemDefault();
        return (LocalDate)(obj.atZone(zoneId).toLocalDate());
        }

    public static int[] coords(String text_arg) {
        Object text = text_arg;
        Matcher obj = ((Pattern)COORDINATES_PATTERN).matcher((CharSequence)text);
        if (!obj.find()) {
            return null;
        }

        try {
            int[] obj2 = new int[3];
            int i = Integer.parseInt(obj.group(1));
            obj2[0] = i;
            int i2 = Integer.parseInt(obj.group(2));
            obj2[1] = i2;
            int i3 = Integer.parseInt(obj.group(3));
            obj2[2] = i3;
            return (int[])(obj2);
        } catch (NumberFormatException numberFormatException) {
            return null;
        }

        }

    private static Long lmb_list_1(DirectMessageStore.Dialog var0_arg) {
        Object obj = var0_arg;
        return (Long)(-((DirectMessageStore.Dialog)obj).lastAt);
        }

    private static int lmb_list_0(DirectMessageStore.Dialog var0_arg) {
        Object obj = var0_arg;
        boolean flag = ((DirectMessageStore.Dialog)obj).pinned;
        byte b;
        if (flag) {
            b = 0;
        } else {
            b = 1;
        }

        return b;
        }

    private static void lmb_incoming_0(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        NotificationsHudWidget.process140((String)obj, "", (String)obj2, -9586689, "chat");
        }

    private static DirectMessageStore.Dialog lmb_dialog_0(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        DirectMessageStore.Dialog dialog = new DirectMessageStore.Dialog();
        dialog.peer = (String)obj;
        long l = System.currentTimeMillis();
        dialog.lastAt = l;
        return (DirectMessageStore.Dialog)(dialog);
        }

    private static Function<String, DirectMessageStore.Dialog> newDialogFactory(String name) {
        return makeReturn439(name);
    }

    private static Runnable incomingNotificationTask(String sender, String text) {
        return makeReturn440(sender, text);
    }

    private static ToIntFunction pinOrderFunction() {
        return ((ToIntFunction)((_p0) -> DirectMessageStore.readValue838((DirectMessageStore.Dialog)_p0)));
    }

    private static Function<DirectMessageStore.Dialog, Long> lastActivityOrderFunction() {
        return ((Function)((_p0) -> DirectMessageStore.readValue839((DirectMessageStore.Dialog)_p0)));
    }

    public static void clearImpl(Object name) {
        Object obj = dialogsByName;
        Object obj2 = resolveObject383(name);
        Object obj3 = ((Map)obj).get(obj2);
        DirectMessageStore.Dialog dialog = (DirectMessageStore.Dialog)obj3;
        if (dialog != null) {
            dialog.messages.clear();
            dialog.unread = 0;
            execStep589();
        }
    }

    public static Object clockImpl(long epochMillis) {
        Instant obj = Instant.ofEpochMilli(epochMillis);
        ZoneId zoneId = ZoneId.systemDefault();
        ZonedDateTime zonedDateTime = obj.atZone(zoneId);
        Object obj2 = TIME_FORMAT;
        return zonedDateTime.format((DateTimeFormatter)obj2);
    }

    public static Object dialogImpl(Object name) {
        execStep851();
        Object obj = dialogsByName;
        Object obj2 = resolveObject383(name);
        Function func = newDialogFactory((String)name);
        Object obj3 = ((Map)obj).computeIfAbsent(obj2, func);
        return (DirectMessageStore.Dialog)obj3;
    }

    public static void incomingImpl(Object sender, Object text) {
        Object obj = sender;
        Object obj2 = text;
        boolean flag2;
        synchronized (DirectMessageStore.class) {
            execStep851();
            Object obj3 = blockedNames;
            Object obj4 = resolveObject383(obj);
            if (((Set)obj3).contains(obj4)) {
                return;
            }

            Object obj5 = dialogImpl(obj);
            long l = System.currentTimeMillis();
            DirectMessageStore.Msg msg = new DirectMessageStore.Msg(l, false, (String)obj2);
            DirectMessageStore.Dialog.execStep452(obj5, msg);
            Object obj6 = resolveObject383(obj);
            Object obj7 = viewedDialog;
            boolean flag = ((String)obj6).equals(obj7);
            if (!flag) {
                int obj8 = ((DirectMessageStore.Dialog)obj5).unread + 1;
                ((DirectMessageStore.Dialog)obj5).unread = obj8;
            }

            if (!flag && !((DirectMessageStore.Dialog)obj5).muted) {
                flag2 = true;
            } else {
                flag2 = false;
            }

            execStep589();
        }

        if (flag2 && Minecraft.getInstance().player != null) {
            if (((String)text).startsWith("\u0001NXJOIN ")) {
                obj2 = "зовёт на сервер";
            }

            Minecraft obj9 = Minecraft.getInstance();
            Runnable task = incomingNotificationTask((String)sender, (String)obj2);
            obj9.execute(task);
        }
    }

    public static boolean inviteImpl(Object recipient) {
        ServerData obj = Minecraft.getInstance().getCurrentServer();
        if (obj == null) {
            return false;
        }

        String obj2 = obj.ip;
        String str = ("\u0001NXJOIN " + obj2 + "\u0001");
        return sendImpl(recipient, str);
    }

    public static Object listImpl() {
        execStep851();
        Collection col = ((Map)dialogsByName).values();
        ArrayList list = new ArrayList(col);
        Comparator comparator = Comparator.comparingInt(pinOrderFunction());
        Function func = lastActivityOrderFunction();
        Comparator comparator2 = comparator.thenComparing(func);
        list.sort(comparator2);
        return list;
    }

    public static boolean sendImpl(Object recipient, Object text) {
        ClientChatService.State obj = ClientChatService.state();
        ClientChatService.State state2 = ClientChatService.State.ONLINE;
        if (obj != state2) {
            return false;
        }

        if (((String)text).isBlank()) {
            return false;
        }

        if (((String)recipient).isBlank()) {
            return false;
        }

        if (!ClientChatService.privmsg((String)recipient, (String)text)) return false;
        Object obj2 = dialogImpl(recipient);
        long l = System.currentTimeMillis();
        DirectMessageStore.Msg msg = new DirectMessageStore.Msg(l, true, (String)text);
        DirectMessageStore.Dialog.execStep452(obj2, msg);
        execStep589();
        return true;
    }

    public static Object resolveObject383(Object obj) {
        Locale obj2 = Locale.ROOT;
        return ((String)obj).toLowerCase(obj2);
    }

    public static void execStep589() {
        DirectMessageStore.Saved obj = new DirectMessageStore.Saved();
        List list = obj.dialogs;
        Collection col = ((Map)dialogsByName).values();
        list.addAll(col);
        Set set = obj.blocked;
        Object obj2 = blockedNames;
        set.addAll((Collection)obj2);
        String str = ((Gson)GSON).toJson(obj);

        try {
            Object obj3 = HISTORY_FILE;
            Charset charset = StandardCharsets.UTF_8;
            OpenOption[] openOptionArr = new OpenOption[0];
            Files.writeString((Path)obj3, str, charset, openOptionArr);
        } catch (Throwable $recoveredCaught18397) {
            if (!($recoveredCaught18397 instanceof Exception ex)) {
                throw Exceptions.rethrow($recoveredCaught18397);
            }

            Object obj4 = LOGGER;
            Object obj5 = HISTORY_FILE;
            ((Logger)obj4).warn("Could not write {}", obj5, ex);
        }

    }

    public static void execStep851() {
        if (!loadAttempted) {
            loadAttempted = true;

            try {
                Object obj = HISTORY_FILE;
                LinkOption[] linkOptionArr = new LinkOption[0];
                if (!Files.exists((Path)obj, linkOptionArr)) {
                    return;
                }

                Object obj2 = GSON;
                Object obj3 = HISTORY_FILE;
                Charset charset = StandardCharsets.UTF_8;
                String str = Files.readString((Path)obj3, charset);
                Type type = new DialogSavedTypeToken().getType();
                Object obj4 = ((Gson)obj2).fromJson(str, type);
                DirectMessageStore.Saved saved = (DirectMessageStore.Saved)obj4;
                if (saved == null) {
                    return;
                }

                for (Object obj5 : saved.dialogs) {
                    DirectMessageStore.Dialog obj6 = (DirectMessageStore.Dialog)obj5;
                    if (obj6 != null && obj6.peer != null) {
                        if (obj6.messages == null) {
                            ArrayList obj7 = new ArrayList();
                            obj6.messages = obj7;
                        }

                        Object obj8 = dialogsByName;
                        Object obj9 = resolveObject383(obj6.peer);
                        ((Map)obj8).put(obj9, obj6);
                    }
                }

                if (saved.blocked != null) {
                    Object obj10 = blockedNames;
                    Set set = saved.blocked;
                    ((Set)obj10).addAll(set);
                }
            } catch (Throwable $recoveredCaught19008) {
                if (!($recoveredCaught19008 instanceof Exception ex)) {
                    throw Exceptions.rethrow($recoveredCaught19008);
                }

                Object obj11 = LOGGER;
                Object obj12 = HISTORY_FILE;
                ((Logger)obj11).warn("Could not read {}", obj12, ex);
            }
        }

    }

    public static Function<String, DirectMessageStore.Dialog> makeReturn439(String str) {
        return (_p0) -> DirectMessageStore.readValue837(str, (String)_p0);
    }

    public static Runnable makeReturn440(String str, String str2) {
        return () -> { DirectMessageStore.writeValue518(str, str2); };
    }

    public static DirectMessageStore.Dialog readValue837(String str, String str2) {
        return lmb_dialog_0(str, str2);
    }

    public static void writeValue518(String str, String str2) {
        lmb_incoming_0(str, str2);
    }

    public static int readValue838(DirectMessageStore.Dialog dialog) {
        return lmb_list_0(dialog);
    }

    public static Long readValue839(DirectMessageStore.Dialog dialog) {
        return lmb_list_1(dialog);
    }

    static {
        Logger obj = LogUtils.getLogger();
        LOGGER = obj;
        String[] strings = new String[0];
        Path path = ClientPaths.resolvePath("veylance-dms.json", strings);
        HISTORY_FILE = path;
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        GSON = gson;
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        dialogsByName = linkedHashMap;
        HashSet hashSet = new HashSet();
        blockedNames = hashSet;
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        TIME_FORMAT = dateTimeFormatter;
        DateTimeFormatter dateTimeFormatter2 = DateTimeFormatter.ofPattern("dd.MM");
        DATE_FORMAT = dateTimeFormatter2;
        Pattern pattern = Pattern.compile("(-?\\d{1,8})[ ,;]+(-?\\d{1,3})[ ,;]+(-?\\d{1,8})");
        COORDINATES_PATTERN = pattern;
    }

    public static final class Dialog {
        public String peer;
        public List<DirectMessageStore.Msg> messages;
        public int unread;
        public boolean pinned;
        public boolean muted;
        public long lastAt;

        public Dialog() {
            this.messages = new ArrayList<>();
        }

        public DirectMessageStore.Msg last() {
            Object instance = this;
            boolean flag = ((DirectMessageStore.Dialog)instance).messages.isEmpty();
            DirectMessageStore.Msg msg;
            if (flag) {
                msg = null;
            } else {
                List obj = ((DirectMessageStore.Dialog)instance).messages;
                int i = ((DirectMessageStore.Dialog)instance).messages.size() - 1;
                Object obj2 = obj.get(i);
                msg = (DirectMessageStore.Msg)obj2;
            }

            return (DirectMessageStore.Msg)(msg);
                }

        public static void execStep452(Object obj, Object obj2) {
            Object obj3 = obj;
            ((DirectMessageStore.Dialog)obj).messages.add((DirectMessageStore.Msg)obj2);

            while (((DirectMessageStore.Dialog)obj3).messages.size() > 200) {
                ((DirectMessageStore.Dialog)obj3).messages.remove(0);
            }

            long obj4 = DirectMessageStore.Msg.runStep6(obj2);
            ((DirectMessageStore.Dialog)obj3).lastAt = obj4;
        }
    }

    public record Msg(long at, boolean self, String text) {
        public boolean invite() {
            return inviteImpl(this);
        }

        public String inviteAddress() {
            Object instance = this;
            String str = ((DirectMessageStore.Msg)instance).text;
            int i = "\u0001NXJOIN ".length();
            return (String)(str.substring(i).replace("\u0001", "").strip());
                }

        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText10((DirectMessageStore.Msg)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum277((DirectMessageStore.Msg)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public long at() {
            return runStep6(this);
        }

        public boolean self() {
            return selfImpl(this);
        }

        public String text() {
            return (String)textImpl(this);
        }

        private static String buildText10(DirectMessageStore.Msg msg) {
            return RecordSupport.toString(msg, DirectMessageStore.Msg.class, "at;self;text", "1:at\n1:self\n1:text");
        }

        private static int calcNum277(DirectMessageStore.Msg msg) {
            return RecordSupport.hashCode(msg, DirectMessageStore.Msg.class, "at;self;text", "1:at\n1:self\n1:text");
        }

        private static boolean evalCheck510(DirectMessageStore.Msg msg, Object obj) {
            return RecordSupport.equals(msg, obj, DirectMessageStore.Msg.class, "at;self;text", "1:at\n1:self\n1:text");
        }

        public static long runStep6(Object obj) {
            return ((DirectMessageStore.Msg)obj).at;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck510((DirectMessageStore.Msg)instance, obj);
        }

        public static boolean inviteImpl(Object instance) {
            return ((DirectMessageStore.Msg)instance).text.startsWith("\u0001NXJOIN ");
        }

        public static boolean selfImpl(Object instance) {
            return ((DirectMessageStore.Msg)instance).self;
        }

        public static Object textImpl(Object instance) {
            return ((DirectMessageStore.Msg)instance).text;
        }

    }

    public static final class Saved {
        public List<DirectMessageStore.Dialog> dialogs;
        public Set<String> blocked;

        public Saved() {
            this.dialogs = new ArrayList<>();
            this.blocked = new HashSet<>();
        }
    }
}
