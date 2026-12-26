package ru.veylance.client.util;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;

public final class QueuedCommandScheduler {
    private static final Object scheduler;
    private static final Object queue;
    private static long interceptResumeAtMillis;
    private static boolean sendingDirect;
    private static Object activeText;
    private static Object activeConnection;
    private static int typedLength;
    private static int pendingCompletionEnd;
    private static boolean enabled432;
    private static Object activeCommand;

    private QueuedCommandScheduler() {
    }

    public static void setInterceptCooldown(boolean enabled) {
        boolean obj = enabled;
        long interceptResumeAtMillis2;
        if (obj) {
            interceptResumeAtMillis2 = System.currentTimeMillis() + 100L;
        } else {
            interceptResumeAtMillis2 = 0L;
        }

        interceptResumeAtMillis = interceptResumeAtMillis2;
        }

    public static boolean intercept(ClientPacketListener var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Minecraft minecraft = Minecraft.getInstance();
        long l = System.currentTimeMillis();
        long interceptResumeAtMillis2 = interceptResumeAtMillis;
        if (Long.compare(l, interceptResumeAtMillis2) < 0) {
            return false;
        }

        if (sendingDirect || obj2 == null) {
            return false;
        }

        if (((String)obj2).isBlank()) {
            return false;
        }

        if (minecraft.getConnection() != obj) {
            return false;
        }

        if (!minecraft.isSameThread()) {
            return false;
        }

        Object activeText2 = activeText;
        if (!((String)obj2).equals(activeText2)) {
            Stream obj3 = ((Deque)queue).stream();
            Predicate pred = resolvePredicate205((String)obj2);
            if (obj3.noneMatch(pred)) {
                Object queue2 = queue;
                QueuedCommandScheduler.QueuedCommand queuedCommand = new QueuedCommandScheduler.QueuedCommand(
                    (String)obj2, false, (BooleanSupplier)null, (Runnable)null
                );
                ((Deque)queue2).addLast(queuedCommand);
            }
        }

        if (activeText == null) {
            execStep889();
        }

        return true;
        }

    public static void enqueue(ClientPacketListener connection, String text, BooleanSupplier valid, Runnable onSent) {
        enqueueImpl(connection, text, valid, onSent);
    }

    public static void sendDirect(ClientPacketListener connection_arg, String text_arg, Runnable onSent_arg) {
        Object connection = connection_arg;
        Object text = text_arg;
        Object onSent = onSent_arg;
        Object obj = connection;
        Object obj2 = text;
        Object obj3 = onSent;
        if (text != null && !((String)text).isBlank() && Minecraft.getInstance().getConnection() == connection) {
            sendingDirect = true;

            try {
                ((ClientPacketListener)obj).sendCommand((String)obj2);
                if (obj3 != null) {
                    ((Runnable)obj3).run();
                }
            } catch (Throwable failure) {
                sendingDirect = false;
                throw Exceptions.rethrow(failure);
            }

            sendingDirect = false;
        }

        }

    private static void stepTyping() {
        Minecraft minecraft = Minecraft.getInstance();
        if (activeText != null) {
            ClientPacketListener connection = minecraft.getConnection();
            Object activeConnection2 = activeConnection;
            if (connection == activeConnection2 && minecraft.player != null) {
                if (!QueuedCommandScheduler.QueuedCommand.isValidImpl(activeCommand)) {
                    activeText = null;
                    execStep889();
                    return;
                }

                ThreadLocalRandom obj = ThreadLocalRandom.current();
                int pendingCompletionEnd2 = pendingCompletionEnd;
                int typedLength2 = typedLength;
                if (pendingCompletionEnd2 > typedLength2) {
                    int typedLength3 = pendingCompletionEnd;
                    typedLength = typedLength3;
                    pendingCompletionEnd = 0;
                    Object activeConnection3 = activeConnection;
                    Object activeText2 = activeText;
                    int typedLength4 = typedLength;
                    execStep674(activeConnection3, activeText2, typedLength4);
                    execStep481(obj.nextLong(70L, 180L));
                    return;
                }

                int typedLength5 = typedLength;
                int i = ((String)activeText).length();
                if (typedLength5 < i) {
                    int typedLength6 = typedLength + 1;
                    typedLength = typedLength6;
                    if (enabled432) {
                        Object activeConnection4 = activeConnection;
                        Object activeText3 = activeText;
                        int typedLength7 = typedLength;
                        String str = ((String)activeText3).substring(0, typedLength7);
                        CommandSuggestionRequests.sendWithId((ClientPacketListener)activeConnection4, str);
                        execStep481(obj.nextLong(16L, 29L));
                        return;
                    }

                    Object activeConnection5 = activeConnection;
                    Object activeText4 = activeText;
                    int typedLength8 = typedLength;
                    execStep674(activeConnection5, activeText4, typedLength8);
                    Object activeText5 = activeText;
                    int i2 = typedLength - 1;
                    char ch = ((String)activeText5).charAt(i2);
                    long l;
                    if (ch == ' ') {
                        l = obj.nextLong(70L, 160L);
                    } else {
                        l = obj.nextLong(30L, 95L);
                    }

                    execStep481(l);
                    return;
                }

                Object activeText6 = activeText;
                sendingDirect = true;

                try {
                    ((ClientPacketListener)activeConnection).sendCommand((String)activeText6);
                    if (QueuedCommandScheduler.QueuedCommand.onSentImpl(activeCommand) != null) {
                        ((Runnable)QueuedCommandScheduler.QueuedCommand.onSentImpl(activeCommand)).run();
                    }
                } catch (Throwable failure) {
                    sendingDirect = false;
                    throw Exceptions.rethrow(failure);
                }

                sendingDirect = false;
                activeText = null;
                activeCommand = null;
                if (!((Deque)queue).isEmpty()) {
                    Object scheduler2 = scheduler;
                    Runnable task = resolveRunnable132();
                    Object obj2 = ((Deque)queue).peekFirst();
                    boolean fastResult = QueuedCommandScheduler.QueuedCommand.fastImpl((QueuedCommandScheduler.QueuedCommand)obj2);
                    long l2;
                    if (fastResult) {
                        l2 = 0L;
                    } else {
                        l2 = obj.nextLong(120L, 320L);
                    }

                    TimeUnit milliseconds = TimeUnit.MILLISECONDS;
                    ((ScheduledExecutorService)scheduler2).schedule(task, l2, milliseconds);
                }

                return;
            }

            ((Deque)queue).clear();
            activeText = null;
            activeCommand = null;
        }

        }

    private static void lmb_complete_0(String var0_arg, int i, Suggestions var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var2_arg;
        Minecraft minecraft = Minecraft.getInstance();
        Runnable task = resolveRunnable251((String)obj, i, (Suggestions)obj2);
        minecraft.execute(task);
        }

    private static void lmb_complete_1(String var0_arg, int i, Suggestions var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var2_arg;
        Object activeText2 = activeText;
        if (((String)obj).equals(activeText2) && typedLength >= i && !((Suggestions)obj2).isEmpty()) {
            int obj3 = ((Suggestions)obj2).getRange().getStart() - 1;
            int i2 = Math.max(0, obj3);
            int pendingCompletionEnd2 = ((String)obj).indexOf(32, i2);
            if (pendingCompletionEnd2 < 0) {
                pendingCompletionEnd2 = ((String)obj).length();
            }

            if (obj3 >= 0 && obj3 < pendingCompletionEnd2 && i - obj3 >= 1 && typedLength < pendingCompletionEnd2) {
                String obj4 = ((String)obj).substring(obj3, pendingCompletionEnd2);

                for (Object obj5 : ((Suggestions)obj2).getList()) {
                    if (((Suggestion)obj5).getText().equals(obj4)) {
                        double obj6 = ThreadLocalRandom.current().nextDouble();
                        int i3 = obj6 != 0.75 ? (!Double.isNaN(obj6) && !Double.isNaN(0.75) ? Double.compare(obj6, 0.75) : 1) : 0;
                        if (i3 < 0) {
                            pendingCompletionEnd = pendingCompletionEnd2;
                            return;
                        }
                    }
                }
            }
        }
        }

    private static void lmb_step_0() {
        Minecraft minecraft = Minecraft.getInstance();
        Runnable task = resolveRunnable106();
        minecraft.execute(task);
        }

    private static void lmb_step_1() {
        if (activeText == null) {
            execStep889();
        }
        }

    private static void lmb_schedule_0() {
        Minecraft minecraft = Minecraft.getInstance();
        Runnable task = resolveRunnable216();
        minecraft.execute(task);
        }

    private static boolean lmb_intercept_0(String var0_arg, QueuedCommandScheduler.QueuedCommand var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((String)QueuedCommandScheduler.QueuedCommand.textImpl(obj2)).equals(obj);
        }

    private static Thread lmb_static_0(Runnable var0_arg) {
        Object obj = var0_arg;
        Thread thread = new Thread((Runnable)obj, "Veylance command typing");
        thread.setDaemon(true);
        return (Thread)(thread);
        }

    private static Predicate<QueuedCommandScheduler.QueuedCommand> resolvePredicate205(String str) {
        return makeReturn89(str);
    }

    private static Runnable resolveRunnable163() {
        return ((Runnable)(() -> { QueuedCommandScheduler.writeValue210(); }));
    }

    private static Runnable resolveRunnable132() {
        return ((Runnable)(() -> { QueuedCommandScheduler.writeValue211(); }));
    }

    private static Consumer<Suggestions> resolveConsumer7(String str, int i) {
        return makeReturn90(str, i);
    }

    private static Runnable resolveRunnable251(String str, int i, Suggestions suggestions) {
        return makeReturn91(str, i, suggestions);
    }

    private static Runnable resolveRunnable106() {
        return ((Runnable)(() -> { QueuedCommandScheduler.writeValue214(); }));
    }

    private static Runnable resolveRunnable216() {
        return ((Runnable)(() -> { QueuedCommandScheduler.writeValue215(); }));
    }

    private static ThreadFactory resolveThreadFactory() {
        return ((ThreadFactory)((_p0) -> QueuedCommandScheduler.readValue329(_p0)));
    }

    public static void enqueueImpl(Object connection, Object text, Object valid, Object onSent) {
        if (text != null && !((String)text).isBlank() && Minecraft.getInstance().getConnection() == connection) {
            Object queue2 = queue;
            QueuedCommandScheduler.QueuedCommand queuedCommand = new QueuedCommandScheduler.QueuedCommand(
                (String)text, true, (BooleanSupplier)valid, (Runnable)onSent
            );
            ((Deque)queue2).addLast(queuedCommand);
            if (activeText == null) {
                execStep889();
            }
        }
    }

    public static void execStep481(long l) {
        Object scheduler2 = scheduler;
        Runnable task = resolveRunnable163();
        TimeUnit milliseconds = TimeUnit.MILLISECONDS;
        ((ScheduledExecutorService)scheduler2).schedule(task, l, milliseconds);
    }

    public static void execStep674(Object obj, Object obj2, int i) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int i2 = i;
        String str = ((String)obj2).substring(0, i);

        try {
            CommandDispatcher commands = ((ClientPacketListener)obj3).getCommands();
            String str2 = ("/" + str);
            StringReader stringReader = new StringReader(str2);
            stringReader.skip();
            ClientSuggestionProvider suggestionsProvider = ((ClientPacketListener)obj3).getSuggestionsProvider();
            ParseResults parseResults = commands.parse(stringReader, suggestionsProvider);
            int i3 = str.length() + 1;
            CompletableFuture completionSuggestions = commands.getCompletionSuggestions(parseResults, i3);
            Consumer consumer = resolveConsumer7((String)obj4, i2);
            completionSuggestions.thenAccept(consumer);
        } catch (RuntimeException runtimeException) {
        }
    }

    public static void execStep889() {
        do {
            Object obj = ((Deque)queue).pollFirst();
            QueuedCommandScheduler.QueuedCommand activeCommand2 = (QueuedCommandScheduler.QueuedCommand)obj;
            activeCommand = activeCommand2;
        } while (activeCommand != null && !QueuedCommandScheduler.QueuedCommand.isValidImpl(activeCommand));

        Object activeCommand3 = activeCommand;
        Object activeText2;
        if (activeCommand3 == null) {
            activeText2 = null;
        } else {
            activeText2 = QueuedCommandScheduler.QueuedCommand.textImpl(activeCommand);
        }

        activeText = activeText2;
        boolean flag;
        if (activeCommand != null && QueuedCommandScheduler.QueuedCommand.fastImpl(activeCommand)) {
            flag = true;
        } else {
            flag = false;
        }

        enabled432 = flag;
        ClientPacketListener activeConnection2 = Minecraft.getInstance().getConnection();
        activeConnection = activeConnection2;
        typedLength = 0;
        pendingCompletionEnd = 0;
        if (activeText != null) {
            boolean obj2 = enabled432;
            long l;
            if (obj2) {
                l = 0L;
            } else {
                l = ThreadLocalRandom.current().nextLong(60L, 180L);
            }

            execStep481(l);
        }
    }

    public static Predicate<QueuedCommandScheduler.QueuedCommand> makeReturn89(String str) {
        return (_p0) -> QueuedCommandScheduler.readValue328(str, (QueuedCommandScheduler.QueuedCommand)_p0);
    }

    public static Consumer<Suggestions> makeReturn90(String str, int i) {
        return (_p0) -> { QueuedCommandScheduler.writeValue212(str, i, (Suggestions)_p0); };
    }

    public static Runnable makeReturn91(String str, int i, Suggestions suggestions) {
        return () -> { QueuedCommandScheduler.writeValue213(str, i, suggestions); };
    }

    public static boolean readValue328(String str, QueuedCommandScheduler.QueuedCommand queuedCommand) {
        return lmb_intercept_0(str, queuedCommand);
    }

    public static void writeValue210() {
        lmb_schedule_0();
    }

    public static void writeValue211() {
        lmb_step_0();
    }

    public static void writeValue212(String str, int i, Suggestions suggestions) {
        lmb_complete_0(str, i, suggestions);
    }

    public static void writeValue213(String str, int i, Suggestions suggestions) {
        lmb_complete_1(str, i, suggestions);
    }

    public static void writeValue214() {
        lmb_step_1();
    }

    public static void writeValue215() {
        stepTyping();
    }

    public static Thread readValue329(Runnable task) {
        return lmb_static_0(task);
    }

    static {
        ScheduledExecutorService scheduler2 = Executors.newSingleThreadScheduledExecutor(resolveThreadFactory());
        scheduler = scheduler2;
        ArrayDeque queue2 = new ArrayDeque();
        queue = queue2;
    }

    public record QueuedCommand(String text, boolean fast, BooleanSupplier valid, Runnable onSent) {
        public boolean isValid() {
            return isValidImpl(this);
        }

        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText6((QueuedCommandScheduler.QueuedCommand)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum220((QueuedCommandScheduler.QueuedCommand)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public String text() {
            return (String)textImpl(this);
        }

        public boolean fast() {
            return fastImpl(this);
        }

        public BooleanSupplier valid() {
            return (BooleanSupplier)validImpl(this);
        }

        public Runnable onSent() {
            return (Runnable)onSentImpl(this);
        }

        private static String buildText6(QueuedCommandScheduler.QueuedCommand queuedCommand) {
            return RecordSupport.toString(queuedCommand, QueuedCommandScheduler.QueuedCommand.class, "text;fast;valid;onSent", "1:text\n1:fast\n1:valid\n1:onSent");
        }

        private static int calcNum220(QueuedCommandScheduler.QueuedCommand queuedCommand) {
            return RecordSupport.hashCode(queuedCommand, QueuedCommandScheduler.QueuedCommand.class, "text;fast;valid;onSent", "1:text\n1:fast\n1:valid\n1:onSent");
        }

        private static boolean evalCheck555(QueuedCommandScheduler.QueuedCommand queuedCommand, Object obj) {
            return RecordSupport.equals(queuedCommand, obj, QueuedCommandScheduler.QueuedCommand.class, "text;fast;valid;onSent", "1:text\n1:fast\n1:valid\n1:onSent");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck555((QueuedCommandScheduler.QueuedCommand)instance, obj);
        }

        public static boolean fastImpl(Object instance) {
            return ((QueuedCommandScheduler.QueuedCommand)instance).fast;
        }

        public static boolean isValidImpl(Object instance) {
            return ((QueuedCommandScheduler.QueuedCommand)instance).valid == null || ((QueuedCommandScheduler.QueuedCommand)instance).valid.getAsBoolean();
        }

        public static Object onSentImpl(Object instance) {
            return ((QueuedCommandScheduler.QueuedCommand)instance).onSent;
        }

        public static Object textImpl(Object instance) {
            return ((QueuedCommandScheduler.QueuedCommand)instance).text;
        }

        public static Object validImpl(Object instance) {
            return ((QueuedCommandScheduler.QueuedCommand)instance).valid;
        }
    }

}
