package ru.veylance.client.util;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class InventoryActionSequence {
    private final Deque actions;
    private final Object finalAction;
    private final InventoryActionSequence.Mode mode;
    private final long beforeDelayNanos;
    private final long afterDelayNanos;
    private InventoryActionSequence.Phase phase;
    private long deadlineNanos;

    public InventoryActionSequence(Collection col, Object obj, InventoryActionSequence.Mode mode2, boolean flag, boolean flag2) {
        boolean obj2 = flag;
        boolean flag3 = flag2;
        this.phase = InventoryActionSequence.Phase.NEW;
        if (col.isEmpty()) {
            throw Exceptions.rethrow(new IllegalArgumentException("An inventory sequence needs an action"));
        }

        this.actions = new ArrayDeque(col);
        this.finalAction = obj;
        this.mode = mode2;
        int i = mode2.ordinal();

        this.beforeDelayNanos = switch (i) {
            case 0 -> 20L;
            case 1 -> 5L;
            case 2 -> {
                if (flag3) {
                    yield 150L;
                } else if (obj2) {
                    yield 35L;
                } else {
                    yield 100L;
                }
            }
            case 3 -> 50L;
            case 4 -> {
                if (flag3) {
                    yield 120L;
                } else if (obj2) {
                    yield 60L;
                } else {
                    yield 150L;
                }
            }
            default -> {
                throw Exceptions.rethrow(new MatchException((String)null, (Throwable)null));
            }
        } * 1000000L;
        int i2 = mode2.ordinal();

        this.afterDelayNanos = switch (i2) {
            case 0 -> 20L;
            default -> 0L;
            case 3 -> 50L;
            case 4 -> 50L;
        } * 1000000L;


    }

    public InventoryActionSequence.Mode mode() {
        return (InventoryActionSequence.Mode)modeImpl(this);
    }

    public boolean hasStarted() {
        return hasStartedImpl(this);
    }

    public boolean isBeforeSending() {
        return isBeforeSendingImpl(this);
    }

    public boolean isDone() {
        return isDoneImpl(this);
    }

    public boolean hasFinishedSending() {
        return hasFinishedSendingImpl(this);
    }

    public void start(long nowNanos) {
        startImpl(this, nowNanos);
    }

    public void advance(long l, Consumer var3_arg) {
        Object obj = this;
        Object obj2 = var3_arg;
        Predicate pred = resolvePredicate60();
        execStep704(obj, l, obj2, pred);
        }

    public void advance(long nowNanos, Consumer sendAction, Predicate canSend) {
        execStep704(this, nowNanos, sendAction, canSend);
    }

    public void drain(Consumer sendAction) {
        drainImpl(this, sendAction);
    }

    private static boolean lmb_advance_0(Object obj) {
        return true;
        }

    private static Predicate<Object> resolvePredicate60() {
        return ((Predicate)((_p0) -> InventoryActionSequence.readValue917(_p0)));
    }

    public static void execStep704(Object obj, long l, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        InventoryActionSequence.Phase phase = ((InventoryActionSequence)obj).phase;
        InventoryActionSequence.Phase phase7 = InventoryActionSequence.Phase.NEW;
        if (phase != phase7) {
            InventoryActionSequence.Phase phase2 = ((InventoryActionSequence)obj).phase;
            InventoryActionSequence.Phase done = InventoryActionSequence.Phase.DONE;
            if (phase2 != done) {
                long deadlineNanos = ((InventoryActionSequence)obj).deadlineNanos;
                if (Long.compare(l - deadlineNanos, 0L) >= 0) {
                    InventoryActionSequence.Phase phase3 = ((InventoryActionSequence)obj).phase;
                    InventoryActionSequence.Phase after = InventoryActionSequence.Phase.AFTER;
                    if (phase3 == after) {
                        InventoryActionSequence.Phase phase4 = InventoryActionSequence.Phase.DONE;
                        ((InventoryActionSequence)obj).phase = phase4;
                        return;
                    }

                    InventoryActionSequence.Phase phase5 = InventoryActionSequence.Phase.SENDING;
                    ((InventoryActionSequence)obj).phase = phase5;
                    if (!((InventoryActionSequence)obj).actions.isEmpty()) {
                        Object obj7 = ((InventoryActionSequence)obj).actions.peekFirst();
                        if (!((Predicate)obj3).test(obj7)) {
                            return;
                        }
                    }

                    InventoryActionSequence.Mode mode = ((InventoryActionSequence)obj).mode;
                    InventoryActionSequence.Mode grim = InventoryActionSequence.Mode.GRIM;
                    if (mode == grim) {
                        Object obj8 = ((InventoryActionSequence)obj).actions.removeFirst();
                        ((Consumer)obj2).accept(obj8);
                        if (!((InventoryActionSequence)obj).actions.isEmpty()) {
                            long deadlineNanos2 = l + 50000000L;
                            ((InventoryActionSequence)obj).deadlineNanos = deadlineNanos2;
                            return;
                        }
                    } else {
                        while (!((InventoryActionSequence)obj4).actions.isEmpty()) {
                            Object obj9 = ((InventoryActionSequence)obj4).actions.peekFirst();
                            if (!((Predicate)obj6).test(obj9)) {
                                return;
                            }

                            Object obj10 = ((InventoryActionSequence)obj4).actions.removeFirst();
                            ((Consumer)obj5).accept(obj10);
                        }
                    }

                    if (((InventoryActionSequence)obj4).finalAction != null) {
                        Object finalAction = ((InventoryActionSequence)obj4).finalAction;
                        ((Consumer)obj5).accept(finalAction);
                    }

                    int obj11 = Long.compare(((InventoryActionSequence)obj4).afterDelayNanos, 0L);
                    InventoryActionSequence.Phase phase6;
                    if (obj11 == 0) {
                        phase6 = InventoryActionSequence.Phase.DONE;
                    } else {
                        phase6 = InventoryActionSequence.Phase.AFTER;
                    }

                    ((InventoryActionSequence)obj4).phase = phase6;
                    long afterDelayNanos = ((InventoryActionSequence)obj4).afterDelayNanos;
                    long deadlineNanos3 = l + afterDelayNanos;
                    ((InventoryActionSequence)obj4).deadlineNanos = deadlineNanos3;
                    return;
                }
            }
        }
    }

    public static Object modeImpl(Object instance) {
        return ((InventoryActionSequence)instance).mode;
    }

    public static void startImpl(Object instance, long nowNanos) {
        InventoryActionSequence.Phase phase = ((InventoryActionSequence)instance).phase;
        InventoryActionSequence.Phase phase3 = InventoryActionSequence.Phase.NEW;
        if (phase == phase3) {
            InventoryActionSequence.Phase phase2 = InventoryActionSequence.Phase.BEFORE;
            ((InventoryActionSequence)instance).phase = phase2;
            long beforeDelayNanos = ((InventoryActionSequence)instance).beforeDelayNanos;
            long deadlineNanos = nowNanos + beforeDelayNanos;
            ((InventoryActionSequence)instance).deadlineNanos = deadlineNanos;
        }
    }

    public static void drainImpl(Object instance, Object sendAction) {
        Object obj = instance;
        Object obj2 = sendAction;

        while (!((InventoryActionSequence)obj).actions.isEmpty()) {
            Object obj3 = ((InventoryActionSequence)obj).actions.removeFirst();
            ((Consumer)obj2).accept(obj3);
        }

        InventoryActionSequence.Phase phase = ((InventoryActionSequence)obj).phase;
        InventoryActionSequence.Phase after = InventoryActionSequence.Phase.AFTER;
        if (phase != after) {
            InventoryActionSequence.Phase phase2 = ((InventoryActionSequence)obj).phase;
            InventoryActionSequence.Phase done = InventoryActionSequence.Phase.DONE;
            if (phase2 != done && ((InventoryActionSequence)obj).finalAction != null) {
                Object finalAction = ((InventoryActionSequence)obj).finalAction;
                ((Consumer)obj2).accept(finalAction);
            }
        }

        InventoryActionSequence.Phase phase3 = InventoryActionSequence.Phase.DONE;
        ((InventoryActionSequence)obj).phase = phase3;
    }

    public static boolean isDoneImpl(Object instance) {
        InventoryActionSequence.Phase phase = ((InventoryActionSequence)instance).phase;
        InventoryActionSequence.Phase done = InventoryActionSequence.Phase.DONE;
        return phase == done;
    }

    public static boolean hasFinishedSendingImpl(Object instance) {
        InventoryActionSequence.Phase phase = ((InventoryActionSequence)instance).phase;
        InventoryActionSequence.Phase after = InventoryActionSequence.Phase.AFTER;
        if (phase == after) {
            return true;
        }

        InventoryActionSequence.Phase phase2 = ((InventoryActionSequence)instance).phase;
        InventoryActionSequence.Phase done = InventoryActionSequence.Phase.DONE;
        return phase2 == done;
    }

    public static boolean hasStartedImpl(Object instance) {
        InventoryActionSequence.Phase phase = ((InventoryActionSequence)instance).phase;
        InventoryActionSequence.Phase phase2 = InventoryActionSequence.Phase.NEW;
        return phase != phase2;
    }

    public static boolean isBeforeSendingImpl(Object instance) {
        InventoryActionSequence.Phase phase = ((InventoryActionSequence)instance).phase;
        InventoryActionSequence.Phase phase3 = InventoryActionSequence.Phase.NEW;
        if (phase == phase3) {
            return true;
        }

        InventoryActionSequence.Phase phase2 = ((InventoryActionSequence)instance).phase;
        InventoryActionSequence.Phase before = InventoryActionSequence.Phase.BEFORE;
        return phase2 == before;
    }

    public static boolean readValue917(Object obj) {
        return lmb_advance_0(obj);
    }

    public enum Mode {
        FUNTIME,
        HOLYWORLD,
        SPOOKY,
        GRIM,
        DONUT;

        public static Object resolveObject21(Object obj) {
            Enum obj2 = Enum.valueOf(InventoryActionSequence.Mode.class, (String)obj);
            return (InventoryActionSequence.Mode)obj2;
        }

        public static Object resolveObject135() {
            return (InventoryActionSequence.Mode[])values().clone();
        }

        public static Object resolveObject46() {
            InventoryActionSequence.Mode[] obj = new InventoryActionSequence.Mode[5];
            InventoryActionSequence.Mode funtime = FUNTIME;
            obj[0] = funtime;
            InventoryActionSequence.Mode holyworld = HOLYWORLD;
            obj[1] = holyworld;
            InventoryActionSequence.Mode spooky = SPOOKY;
            obj[2] = spooky;
            InventoryActionSequence.Mode grim = GRIM;
            obj[3] = grim;
            InventoryActionSequence.Mode donut = DONUT;
            obj[4] = donut;
            return obj;
        }
    }

    public enum Phase {
        NEW,
        BEFORE,
        SENDING,
        AFTER,
        DONE;

        public static Object resolveObject704(Object obj) {
            Enum obj2 = Enum.valueOf(InventoryActionSequence.Phase.class, (String)obj);
            return (InventoryActionSequence.Phase)obj2;
        }

        public static Object resolveObject214() {
            return (InventoryActionSequence.Phase[])values().clone();
        }

        public static Object resolveObject388() {
            InventoryActionSequence.Phase[] obj = new InventoryActionSequence.Phase[5];
            InventoryActionSequence.Phase phase2 = NEW;
            obj[0] = phase2;
            InventoryActionSequence.Phase before = BEFORE;
            obj[1] = before;
            InventoryActionSequence.Phase sending = SENDING;
            obj[2] = sending;
            InventoryActionSequence.Phase after = AFTER;
            obj[3] = after;
            InventoryActionSequence.Phase done = DONE;
            obj[4] = done;
            return obj;
        }
    }

}
