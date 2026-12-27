package dev.veylance.misc.DoubleJoiner;

/** Commands entered on the guest belong to the game server, not owner-side client commands. */
public final class RemoteCommandContext {
    private static final ThreadLocal<Boolean> FORWARDING = ThreadLocal.withInitial(() -> false);
    private RemoteCommandContext() {}
    public static boolean forwarding() { return FORWARDING.get(); }
    public static void forward(Runnable sender) {
        boolean previous=FORWARDING.get();
        FORWARDING.set(true);
        try { sender.run(); }
        finally { if(previous)FORWARDING.set(true);else FORWARDING.remove(); }
    }
}
