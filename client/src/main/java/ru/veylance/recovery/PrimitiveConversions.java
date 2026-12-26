package ru.veylance.recovery;

public final class PrimitiveConversions {
    public static boolean toBoolean(long l) {
        return (l & 1L) != 0L;
    }

    public static long fromBoolean(boolean flag) {
        return flag ? 1L : 0L;
    }
}
