package ru.veylance.client.util;

public final class AudioPlaybackActivity {
    private static volatile long lastPlaybackNanos;

    private AudioPlaybackActivity() {
    }

    public static void playing() {
        long lastPlaybackNanos2 = System.nanoTime();
        lastPlaybackNanos = lastPlaybackNanos2;
        }

    public static boolean active() {
        return activeImpl();
    }

    public static boolean activeImpl() {
        if (Long.compare(lastPlaybackNanos, 0L) == 0) {
            return false;
        }

        long obj = System.nanoTime();
        long lastPlaybackNanos2 = lastPlaybackNanos;
        return Long.compare(obj - lastPlaybackNanos2, 500000000L) < 0;
    }

}
