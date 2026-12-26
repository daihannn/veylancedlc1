package ru.veylance.client.util;

public final class Exceptions {
    private Exceptions() {
    }

    public static Object erase(Object value) {
        return value;
    }

    @SuppressWarnings("unchecked")
    public static <T extends Throwable> RuntimeException rethrow(Throwable failure) throws T {
        throw (T)failure;
    }
}
