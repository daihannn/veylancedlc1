package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.List;

public final class TickTaskQueue {
    private final List tasks;
    private int currentTick;
    private int scheduledTick;

    public TickTaskQueue() {
        this.tasks = new ArrayList();
    }

    public boolean isEmpty() {
        return isEmptyImpl(this);
    }

    public TickTaskQueue add(Runnable task) {
        return (TickTaskQueue)resolveObject358(this, task);
    }

    public TickTaskQueue add(int i, Runnable task) {
        return (TickTaskQueue)resolveObject420(this, i, task);
    }

    public TickTaskQueue clear() {
        return (TickTaskQueue)clearImpl(this);
    }

    public TickTaskQueue step() {
        return (TickTaskQueue)stepImpl(this);
    }

    public TickTaskQueue resetIfEmpty() {
        return (TickTaskQueue)resetIfEmptyImpl(this);
    }

    public static Object resolveObject420(Object obj, int i, Object obj2) {
        int scheduledTick = ((TickTaskQueue)obj).scheduledTick + i;
        ((TickTaskQueue)obj).scheduledTick = scheduledTick;
        List tasks = ((TickTaskQueue)obj).tasks;
        int scheduledTick2 = ((TickTaskQueue)obj).scheduledTick;
        TickTaskQueue.Task task = new TickTaskQueue.Task(scheduledTick2, (Runnable)obj2);
        tasks.add(task);
        return obj;
    }

    public static Object resolveObject358(Object obj, Object obj2) {
        boolean empty = ((TickTaskQueue)obj).tasks.isEmpty();
        byte b;
        if (empty) {
            b = 0;
        } else {
            b = 1;
        }

        return resolveObject420(obj, b, obj2);
    }

    public static Object clearImpl(Object instance) {
        ((TickTaskQueue)instance).currentTick = 0;
        ((TickTaskQueue)instance).scheduledTick = 0;
        ((TickTaskQueue)instance).tasks.clear();
        return instance;
    }

    public static boolean isEmptyImpl(Object instance) {
        return ((TickTaskQueue)instance).tasks.isEmpty();
    }

    public static Object resetIfEmptyImpl(Object instance) {
        if (((TickTaskQueue)instance).tasks.isEmpty()) {
            clearImpl(instance);
        }

        return instance;
    }

    public static Object stepImpl(Object instance) {
        Object obj = instance;
        if (((TickTaskQueue)instance).tasks.isEmpty()) {
            return instance;
        }

        ArrayList obj2 = new ArrayList();

        for (Object obj3 : ((TickTaskQueue)instance).tasks) {
            TickTaskQueue.Task obj4 = (TickTaskQueue.Task)obj3;
            int currentTick2 = ((TickTaskQueue)obj).currentTick;
            int tickResult = TickTaskQueue.Task.tickImpl(obj4);
            if (currentTick2 >= tickResult) {
                obj2.add(obj4);
            }
        }

        ((TickTaskQueue)obj).tasks.removeAll(obj2);

        for (Object obj5 : obj2) {
            ((Runnable)TickTaskQueue.Task.runnableImpl((TickTaskQueue.Task)obj5)).run();
        }

        int currentTick = ((TickTaskQueue)obj).currentTick + 1;
        ((TickTaskQueue)obj).currentTick = currentTick;
        return obj;
    }

    public record Task(int tick, Runnable runnable) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText3((TickTaskQueue.Task)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum294((TickTaskQueue.Task)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public int tick() {
            return tickImpl(this);
        }

        public Runnable runnable() {
            return (Runnable)runnableImpl(this);
        }

        private static String buildText3(TickTaskQueue.Task task) {
            return RecordSupport.toString(task, TickTaskQueue.Task.class, "tick;runnable", "1:tick\n1:runnable");
        }

        private static int calcNum294(TickTaskQueue.Task task) {
            return RecordSupport.hashCode(task, TickTaskQueue.Task.class, "tick;runnable", "1:tick\n1:runnable");
        }

        private static boolean evalCheck489(TickTaskQueue.Task task, Object obj) {
            return RecordSupport.equals(task, obj, TickTaskQueue.Task.class, "tick;runnable", "1:tick\n1:runnable");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck489((TickTaskQueue.Task)instance, obj);
        }

        public static Object runnableImpl(Object instance) {
            return ((TickTaskQueue.Task)instance).runnable;
        }

        public static int tickImpl(Object instance) {
            return ((TickTaskQueue.Task)instance).tick;
        }

    }
}
