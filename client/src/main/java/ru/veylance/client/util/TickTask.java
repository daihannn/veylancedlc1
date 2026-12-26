package ru.veylance.client.util;


public record TickTask(int tick, Runnable action) {
    @Override
    public final String toString() {
        Object instance = this;
        return (String)(recordString((TickTask)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return recordHash((TickTask)instance);
        }

    @Override
    public final boolean equals(Object other) {
        return equalsImpl(this, other);
    }

    public int tick() {
        return tickImpl(this);
    }

    public Runnable action() {
        return (Runnable)actionImpl(this);
    }

    private static String recordString(TickTask record) {
        return RecordSupport.toString(record, TickTask.class, "tick;action", "1:tick\n1:action");
    }

    private static int recordHash(TickTask record) {
        return RecordSupport.hashCode(record, TickTask.class, "tick;action", "1:tick\n1:action");
    }

    private static boolean recordEquals(TickTask record, Object other) {
        return RecordSupport.equals(record, other, TickTask.class, "tick;action", "1:tick\n1:action");
    }

    public static Object actionImpl(Object instance) {
        return ((TickTask)instance).action;
    }

    public static boolean equalsImpl(Object instance, Object other) {
        return recordEquals((TickTask)instance, other);
    }

    public static int tickImpl(Object instance) {
        return ((TickTask)instance).tick;
    }

}
