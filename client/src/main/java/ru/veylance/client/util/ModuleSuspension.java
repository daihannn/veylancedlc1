package ru.veylance.client.util;

public final class ModuleSuspension {
    private static volatile boolean suspended;

    private ModuleSuspension() {
    }

    public static boolean isSuspended() {
        return suspended;
    }

    public static void setSuspended(boolean flag) {
        suspended = flag;
    }
}
