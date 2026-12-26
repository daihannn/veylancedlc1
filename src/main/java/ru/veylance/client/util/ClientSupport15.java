package ru.veylance.client.util;

import java.util.HashSet;
import java.util.Set;

public final class ClientSupport15 {
    private static final Object state533;

    private ClientSupport15() {
    }

    public static void apply19(String var0_arg) {
        Object obj = var0_arg;
        ((Set)state533).add(obj);
        }

    public static void release(String str) {
        releaseImpl(str);
    }

    public static boolean check289() {
        boolean empty = ((Set)state533).isEmpty();
        return !empty;
        }

    public static void releaseImpl(Object obj) {
        ((Set)state533).remove(obj);
    }

    static {
        HashSet obj = new HashSet();
        state533 = obj;
    }
}
