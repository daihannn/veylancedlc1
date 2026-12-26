package ru.veylance.client.util;


public final class ClientSupportLimiter {
    private long stamp296 = System.nanoTime();
    private int count908;

    public synchronized void reset() {
        resetImpl(this);
    }

    public synchronized void take(int i) throws InterruptedException {
        execStep419(this, i);

    }

    public synchronized void wake() {
        wakeImpl(this);
    }

    public static void resetImpl(Object instance) {
        long obj = System.nanoTime();
        ((ClientSupportLimiter)instance).stamp296 = obj;
        ((ClientSupportLimiter)instance).count908 = 0;
        instance.notifyAll();
    }

    public static void execStep419(Object obj, int i) throws InterruptedException {
        Object obj2 = obj;
        int i2 = i;

        while (i2 > 0 && NetHelper.readValue1003()) {
            long obj3 = System.nanoTime();
            long l = ((ClientSupportLimiter)obj2).stamp296;
            if (Long.compare(obj3 - l, 60000000000L) >= 0) {
                ((ClientSupportLimiter)obj2).stamp296 = obj3;
                ((ClientSupportLimiter)obj2).count908 = 0;
            }

            int obj4 = ((ClientSupportLimiter)obj2).count908;
            int i3 = 1024 - obj4;
            int i4 = Math.min(i2, i3);
            if (i4 > 0) {
                int obj5 = ((ClientSupportLimiter)obj2).count908 + i4;
                ((ClientSupportLimiter)obj2).count908 = obj5;
                i2 -= i4;
            } else {
                long obj6 = ((ClientSupportLimiter)obj2).stamp296;
                long l2 = obj3 - obj6;
                long l3 = (60000000000L - l2) / 1000000L;
                long l4 = Math.max(1L, l3);
                obj2.wait(l4);
            }
        }

    }

    public static void wakeImpl(Object instance) {
        instance.notifyAll();
    }
}
