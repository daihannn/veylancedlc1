package ru.veylance.client.util;

public final class MillisTimer {
    private volatile long timestampMillis = System.currentTimeMillis();

    public void reset() {
        resetImpl(this);
    }

    public void setElapsedMillis(long elapsedMillis) {
        setElapsedMillisImpl(this, elapsedMillis);
    }

    public void setTimestampMillis(long newTimestampMillis) {
        setTimestampMillisImpl(this, newTimestampMillis);
    }

    public long timestampMillis() {
        return timestampMillisImpl(this);
    }

    public boolean hasElapsed(long durationMillis) {
        return hasElapsedImpl(this, durationMillis);
    }

    public int elapsedMillisCapped() {
        return elapsedMillisCappedImpl(this);
    }

    public boolean poll(long durationMillis) {
        return pollImpl(this, durationMillis);
    }

    public boolean isDue() {
        return isDueImpl(this);
    }

    public static void resetImpl(Object instance) {
        long timestampMillis = System.currentTimeMillis();
        ((MillisTimer)instance).timestampMillis = timestampMillis;
    }

    public static boolean pollImpl(Object instance, long durationMillis) {
        if (!hasElapsedImpl(instance, durationMillis)) {
            return false;
        }

        resetImpl(instance);
        return true;
    }

    public static boolean hasElapsedImpl(Object instance, long durationMillis) {
        int elapsedComparison = Long.compare(elapsedMillisCappedImpl(instance), durationMillis);
        return elapsedComparison >= 0;
    }

    public static int elapsedMillisCappedImpl(Object instance) {
        long nowMillis = System.currentTimeMillis();
        long timestampMillis = ((MillisTimer)instance).timestampMillis;
        return Math.toIntExact(Math.min(nowMillis - timestampMillis, 999999999L));
    }

    public static long timestampMillisImpl(Object instance) {
        return ((MillisTimer)instance).timestampMillis;
    }

    public static boolean isDueImpl(Object instance) {
        long timestampMillis = ((MillisTimer)instance).timestampMillis;
        long nowMillis = System.currentTimeMillis();
        int timeComparison = Long.compare(timestampMillis, nowMillis);
        return timeComparison <= 0;
    }

    public static void setElapsedMillisImpl(Object instance, long elapsedMillis) {
        long timestampMillis = System.currentTimeMillis() - elapsedMillis;
        ((MillisTimer)instance).timestampMillis = timestampMillis;
    }

    public static void setTimestampMillisImpl(Object instance, long newTimestampMillis) {
        ((MillisTimer)instance).timestampMillis = newTimestampMillis;
    }
}
