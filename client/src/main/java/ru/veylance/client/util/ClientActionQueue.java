package ru.veylance.client.util;

import java.util.HashSet;
import java.util.Set;

public final class ClientActionQueue {
    private static final Object queue;
    private static final Object activeLocks;

    private ClientActionQueue() {
    }

    public static TickTaskQueue queue() {
        return (TickTaskQueue)(queue);
        }

    public static boolean isEmpty() {
        return isEmptyImpl();
    }

    public static void runLocked(String var0_arg, Runnable var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object queue2 = queue;
        Runnable task = resolveRunnable90((String)obj);
        Object obj3 = TickTaskQueue.resolveObject358(queue2, task);
        Runnable task2 = resolveRunnable217((Runnable)obj2, (String)obj);
        TickTaskQueue.resolveObject358(obj3, task2);
        }

    public static void step() {
        stepImpl();
    }

    public static void acquire(String name) {
        acquireImpl(name);
    }

    public static void release(String name) {
        releaseImpl(name);
    }

    public static boolean hasActiveLocks() {
        boolean empty = ((Set)activeLocks).isEmpty();
        return !empty;
        }

    public static void reset() {
        resetImpl();
    }

    private static void lmb_runLocked_1(Runnable var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = obj;

        try {
            ((Runnable)obj3).run();
        } catch (Throwable failure) {
            releaseImpl(obj2);
            throw Exceptions.rethrow(failure);
        }

        releaseImpl(obj2);


        }

    private static void lmb_runLocked_0(String var0_arg) {
        Object obj = var0_arg;
        acquireImpl(obj);
        }

    private static Runnable resolveRunnable90(String str) {
        return makeReturn326(str);
    }

    private static Runnable resolveRunnable217(Runnable task, String str) {
        return makeReturn327(task, str);
    }

    public static void resetImpl() {
        TickTaskQueue.clearImpl(queue);
        ((Set)activeLocks).clear();
    }

    public static boolean isEmptyImpl() {
        return TickTaskQueue.isEmptyImpl(queue);
    }

    public static void acquireImpl(Object name) {
        ((Set)activeLocks).add(name);
    }

    public static void stepImpl() {
        if (!ModuleSuspension.isSuspended()) {
            TickTaskQueue.resetIfEmptyImpl(TickTaskQueue.stepImpl(queue));
        }
    }

    public static void releaseImpl(Object name) {
        ((Set)activeLocks).remove(name);
    }

    public static Runnable makeReturn326(String str) {
        return () -> { ClientActionQueue.writeValue452(str); };
    }

    public static Runnable makeReturn327(Runnable task, String str) {
        return () -> { ClientActionQueue.writeValue453(task, str); };
    }

    public static void writeValue452(String str) {
        lmb_runLocked_0(str);
    }

    public static void writeValue453(Runnable task, String str) {
        lmb_runLocked_1(task, str);
    }

    static {
        TickTaskQueue queue2 = new TickTaskQueue();
        queue = queue2;
        HashSet activeLocks2 = new HashSet();
        activeLocks = activeLocks2;
    }

}
