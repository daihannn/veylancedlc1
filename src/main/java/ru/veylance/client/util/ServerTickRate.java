package ru.veylance.client.util;

public final class ServerTickRate {
    private static long lastTimePacketNanos;
    private static float smoothedTps = 20.0F;

    private ServerTickRate() {
    }

    public static void onTimePacket() {
        long lastTimePacketNanos2 = System.nanoTime();
        if (lastTimePacketNanos != 0L) {
            float obj = (float)(lastTimePacketNanos2 - lastTimePacketNanos) / 1.0E9F;
            if (obj > 0.05F && obj < 10.0F) {
                float obj2 = Math.max(0.0F, Math.min(20.0F, 20.0F / obj));
                smoothedTps = smoothedTps + (obj2 - smoothedTps) * 0.35F;
            }
        }

        lastTimePacketNanos = lastTimePacketNanos2;
    }

    public static void reset() {
        lastTimePacketNanos = 0L;
        smoothedTps = 20.0F;
    }

    public static float tps() {
        return smoothedTps;
    }
}
